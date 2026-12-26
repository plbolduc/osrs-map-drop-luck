/*
 * Copyright (c) 2026, pbolduc
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 *
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE
 * FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
 * SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
 * CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
 * OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.pbolduc.mapdropluck;

import com.google.inject.Provides;
import java.awt.image.BufferedImage;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import javax.inject.Inject;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.NPC;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.HitsplatApplied;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.events.VarbitChanged;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.chat.ChatColorType;
import net.runelite.client.chat.ChatMessageBuilder;
import net.runelite.client.chat.ChatMessageManager;
import net.runelite.client.chat.QueuedMessage;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ClientShutdown;
import net.runelite.client.events.PluginMessage;
import net.runelite.client.events.RuneScapeProfileChanged;
import net.runelite.client.events.ServerNpcLoot;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.SpriteManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.plugins.PluginManager;
import net.runelite.client.plugins.loottracker.LootReceived;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.infobox.InfoBoxManager;
import net.runelite.client.util.ImageUtil;

/**
 * Drop luck: how lucky or dry a player is on each monster, from a kill log kept on this machine.
 *
 * <p>This class only routes the client's events to {@link LootLog}, which does the counting, and
 * puts the answer in the sidebar and the chat. It sends nothing over the network. A player who also
 * runs OSRS Map Companion can see the same card on osrs-map.com; {@link CompanionBridge} hands the
 * companion the totals, and the companion's own sharing settings decide the rest.
 */
@PluginDescriptor(
	name = "Drop Luck",
	description = "How lucky or dry you are on every boss, raid and monster you kill, with your chance over the next kills and a chat line when a rare drop lands",
	tags = {"loot", "drops", "luck", "dry", "dryness", "boss", "pet", "collection log", "slayer", "raids"}
)
public class DropLuckPlugin extends Plugin
{
	/** OSRS Map Companion, which has Drop luck too: its own log, chat line and box; see {@link #companionShows}. */
	static final String COMPANION_PLUGIN = "com.pbolduc.mapcompanion.MapCompanionPlugin";
	static final String COMPANION_CHAT = "dropLuckChat";
	static final String COMPANION_BOX = "dropLuckBox";
	/**
	 * RuneLite's own reading of a successful pickpocket. NPC loot arriving on that tick is thieving,
	 * not a kill: the game sends it the way it sends a drop.
	 */
	static final Pattern PICKPOCKET = Pattern.compile("You pick (the )?(?<target>.+)'s? pocket.*");
	/** The six brothers' killed flags: a chest opened with all six dead is priced as Barrows. */
	static final int[] BARROWS = {VarbitID.BARROWS_KILLED_AHRIM, VarbitID.BARROWS_KILLED_DHAROK,
		VarbitID.BARROWS_KILLED_GUTHAN, VarbitID.BARROWS_KILLED_KARIL, VarbitID.BARROWS_KILLED_TORAG,
		VarbitID.BARROWS_KILLED_VERAC};
	/** The game's lines for a pet arriving, or one that would have. */
	private static final Set<String> PET_MESSAGES = new HashSet<>(Resources.lines("/pet-messages.txt"));
	/**
	 * For this many ticks after a login every varbit reads zero, so a diary read then would say "not
	 * done" of a diary that is. Inside it the answer is unknown, which the log prices by both rates.
	 */
	static final int SETTLE_TICKS = 6;

	@Inject
	private Client client;
	@Inject
	private ClientThread clientThread;
	@Inject
	private ClientToolbar clientToolbar;
	@Inject
	private ConfigManager configManager;
	@Inject
	private ChatMessageManager chatMessageManager;
	@Inject
	private ItemManager itemManager;
	@Inject
	private SpriteManager spriteManager;
	@Inject
	private PluginManager pluginManager;
	@Inject
	private DropLuckConfig config;
	@Inject
	private LootLog lootLog;
	@Inject
	private CollectionItemCatalog catalog;
	@Inject
	private CompanionBridge bridge;
	@Inject
	private CompanionHistory history;
	@Inject
	private RewardReaders rewards;
	@Inject
	private InfoBoxManager infoBoxManager;

	private DropLuckSidebar panel;
	private NavigationButton navButton;
	/** The box over the game, or null while there is nothing to say. Client thread. */
	@Nullable
	private DropLuckInfoBox box;
	/** The tick a pickpocket succeeded on; below every real tick, so a first kill is not one. Client thread. */
	private int pickpocketTick = -1;
	/** Whether a character is logged in, for the sidebar on Swing's thread. */
	private volatile boolean loggedIn;
	/** Whether this character's session has said how team Tombs raids are counted. Client thread. */
	private boolean toldTeamTombs;
	/** The tick the player last logged in on. Client thread. */
	private int loginTick = Integer.MIN_VALUE / 2;

	@Provides
	DropLuckConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(DropLuckConfig.class);
	}

	@Override
	protected void startUp()
	{
		DropLuckPanel.Fold fold = new DropLuckPanel.Fold()
		{
			@Override
			public boolean folded()
			{
				return Boolean.parseBoolean(configManager.getConfiguration(DropLuckConfig.GROUP, DropLuckPanel.FOLDED));
			}

			@Override
			public void folded(boolean folded)
			{
				configManager.setConfiguration(DropLuckConfig.GROUP, DropLuckPanel.FOLDED, folded);
			}
		};
		panel = new DropLuckSidebar(lootLog, DropLuckPanel.Pictures.of(itemManager, spriteManager), fold, () -> loggedIn, this::confirmForget);
		BufferedImage icon = ImageUtil.loadImageResource(getClass(), "/icon.png");
		navButton = NavigationButton.builder()
			.tooltip("Drop luck")
			.icon(icon)
			.priority(8)
			.panel(panel)
			.build();
		clientToolbar.addNavigation(navButton);
		clientThread.invokeLater(() ->
		{
			loggedIn = client.getGameState() == GameState.LOGGED_IN;
			lootLog.reload();
			catalog.initialize();
		});
		bridge.start();
	}

	/**
	 * The panel goes at once; the log's pending kills are written on the client thread, after any
	 * tick still running, since {@code shutDown} runs on Swing's thread while one may be.
	 */
	@Override
	protected void shutDown()
	{
		bridge.stop();
		panel.onDeactivate();
		clientToolbar.removeNavigation(navButton);
		clientThread.invoke(() ->
		{
			lootLog.flush();
			showBox(null);
		});
	}

	@Subscribe
	public void onServerNpcLoot(ServerNpcLoot event)
	{
		if (pickpocketTick == client.getTickCount())
		{
			return;
		}
		/* Read only for a monster with a drop the diary boosts: most kills need no diary at all. */
		String npc = event.getComposition() == null ? null : event.getComposition().getName();
		List<LootLog.Notable> drops = lootLog.record(event,
			npc != null && lootLog.boosts(npc, LootLog.KOUREND_EASY_DIARY) ? kourendEasyDone() : null);
		announce(drops);
	}

	/**
	 * The reward events the loot tracker reports: the Barrows chest with all six brothers dead, read
	 * from the game's own killed flags; the Doom of Mokhaiotl's claimed run, whose delve the tracker
	 * passes; the Tempoross and Wintertodt pools and the two raids' chests, which {@link RewardReaders}
	 * prices from what the game showed before them.
	 */
	@Subscribe
	public void onLootReceived(LootReceived event)
	{
		String name = event.getName();
		if (name == null || event.getItems() == null)
		{
			return;
		}
		switch (name)
		{
			case "Barrows":
			case "Doom of Mokhaiotl":
				announce(lootLog.recordEvent(name, event.getItems(),
					event.getMetadata() instanceof Integer ? (Integer) event.getMetadata() : null,
					"Barrows".equals(name) && IntStream.of(BARROWS).allMatch(v -> client.getVarbitValue(v) > 0)));
				break;
			case RewardReaders.TEMPOROSS_RECEIPT:
				rewards.searched(RewardReaders.TEMPOROSS, event.getItems());
				break;
			case RewardReaders.WINTERTODT_RECEIPT:
				rewards.searched(RewardReaders.WINTERTODT, event.getItems());
				break;
			case RaidOdds.XERIC:
				announce(rewards.xericChest(event.getItems()));
				break;
			case RaidOdds.AMASCUT:
				announce(rewards.amascutChest(event.getItems(), event.getMetadata()));
				/*
				 * Once a session: a team raid not counted says how to have it counted, where nothing else would.
				 * The companion that has a box, on or off, reads the raids as well and says this itself.
				 */
				if (rewards.takeTeamUncounted() && !toldTeamTombs && (companionSetting(COMPANION_BOX) == null || !companionRuns()))
				{
					toldTeamTombs = true;
					say(Words.of("luck.teamTombs"));
				}
				break;
			default:
		}
	}

	/** The pools' counts of rewards left, and the Tombs' points the game sends as a raid ends. */
	@Subscribe
	public void onVarbitChanged(VarbitChanged event)
	{
		int tick = client.getTickCount();
		if (event.getVarbitId() == VarbitID.TEMPOROSS_REWARDPERMITS)
		{
			rewards.counter(RewardReaders.TEMPOROSS, event.getValue(), tick);
		}
		else if (event.getVarbitId() == VarbitID.WINT_REWARD_POOL)
		{
			rewards.counter(RewardReaders.WINTERTODT, event.getValue(), tick);
		}
		else if (event.getVarpId() == VarPlayerID.TOA_PERSONAL_CONTRIBUTION)
		{
			rewards.amascutPoints(event.getValue());
		}
	}

	/**
	 * Chat is read, never sent: the pickpocket line, the MVP line, the pet lines, and the Chambers'
	 * end and completion count. The raid's end is a clan notification, as RuneLite's raids plugin
	 * reads it; the points are the ones it reads there too.
	 *
	 * <p>That completion count is a kill count, which the game's Filter out boss kill-count with
	 * spam-filter can send as SPAM. RuneLite's own kill count reader takes both types, and only the
	 * game sends either.
	 */
	@Subscribe
	public void onChatMessage(ChatMessage event)
	{
		ChatMessageType type = event.getType();
		if (type == ChatMessageType.FRIENDSCHATNOTIFICATION)
		{
			String line = CollectionItemCatalog.clean(event.getMessage());
			if (line != null && line.startsWith(RewardReaders.XERIC_COMPLETE))
			{
				rewards.xericComplete(client.getVarbitValue(VarbitID.RAIDS_CLIENT_PARTYSCORE),
					client.getVarpValue(VarPlayerID.RAIDS_PLAYERSCORE));
			}
			return;
		}
		if (type != ChatMessageType.GAMEMESSAGE && type != ChatMessageType.SPAM)
		{
			return;
		}
		if (event.getMessage() != null && PICKPOCKET.matcher(event.getMessage()).matches())
		{
			pickpocketTick = client.getTickCount();
		}
		/* Read without its tags, so a colour or a non-breaking space cannot hide a known line. */
		String message = CollectionItemCatalog.clean(event.getMessage());
		if (message == null)
		{
			return;
		}
		if (message.startsWith("Your completed Chambers of Xeric"))
		{
			rewards.xericMode(message.startsWith("Your completed Chambers of Xeric Challenge Mode count is"));
		}
		/* No setting filters the lines below. */
		if (type == ChatMessageType.SPAM)
		{
			return;
		}
		if (message.contains("You were the MVP for this fight"))
		{
			lootLog.onMvpMessage(client.getTickCount());
		}
		if (PET_MESSAGES.contains(message))
		{
			announce(lootLog.onPetMessage(client.getTickCount()));
		}
	}

	/**
	 * Whose hits land on a monster, and how hard: a team boss hands its drop out by damage, so a kill
	 * others shared is the player's share of one; see {@link LootLog#onHitsplat}.
	 */
	@Subscribe
	public void onHitsplatApplied(HitsplatApplied event)
	{
		if (event.getActor() instanceof NPC && event.getHitsplat() != null)
		{
			lootLog.onHitsplat(event.getActor().getName(), event.getHitsplat().isMine(), event.getHitsplat().isOthers(),
				event.getHitsplat().getAmount(), client.getTickCount());
		}
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event)
	{
		if (client.getGameState() == GameState.LOGGED_IN && event.getContainerId() == InventoryID.INV)
		{
			lootLog.onInventory(event.getItemContainer() == null ? null : event.getItemContainer().getItems());
		}
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		int tick = client.getTickCount();
		/* The task counter, so a kill can be matched to the counter it moved; see TaskKills. */
		lootLog.onTick(tick, client.getVarpValue(VarPlayerID.SLAYER_TARGET), client.getVarpValue(VarPlayerID.SLAYER_COUNT));
		lootLog.saveIfDue();
		catalog.onGameTick(tick);
		announce(rewards.tick(tick));
		bridge.tick(tick);
		if (history.takeCopied())
		{
			say(Words.of("luck.copied"));
		}
		showBox(glance());
	}

	/** What the box over the game says now: nothing while the companion has its own there. */
	@Nullable
	DropLuckInfoBox.Glance glance()
	{
		DropLuckInfoBox.Glance glance = config.infoBox() ? lootLog.glance() : null;
		return glance == null || companionShows(COMPANION_BOX) ? null : glance;
	}

	/** The box over the game for {@code glance}, made anew when its picture changes. Client thread. */
	private void showBox(@Nullable DropLuckInfoBox.Glance glance)
	{
		if (box != null && (glance == null || box.current.itemId != glance.itemId))
		{
			infoBoxManager.removeInfoBox(box);
			box = null;
		}
		if (glance == null)
		{
			return;
		}
		if (box == null)
		{
			box = new DropLuckInfoBox(DropLuckInfoBox.picture(glance, itemManager::getImage, navButton.getIcon()), this, glance);
			infoBoxManager.addInfoBox(box);
		}
		box.current = glance;
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		GameState state = event.getGameState();
		/* Loading a region and hopping pass through other states; only the login screen is logged out. */
		if (state == GameState.LOGGED_IN || state == GameState.LOGIN_SCREEN || state == GameState.LOGIN_SCREEN_AUTHENTICATOR)
		{
			loggedIn = state == GameState.LOGGED_IN;
		}
		if (state == GameState.LOGGING_IN || state == GameState.HOPPING)
		{
			loginTick = Integer.MAX_VALUE / 2;
		}
		else if (state == GameState.LOGGED_IN && loginTick == Integer.MAX_VALUE / 2)
		{
			loginTick = client.getTickCount();
		}
		else if (state == GameState.LOGIN_SCREEN)
		{
			/* Kills inside the save window are written as the session ends, not left for the next. */
			lootLog.flush();
			pickpocketTick = -1;
		}
	}

	/** Another character, or the same one on a world with its own save: the log follows it. */
	@Subscribe
	public void onRuneScapeProfileChanged(RuneScapeProfileChanged event)
	{
		clientThread.invoke(() ->
		{
			lootLog.reload();
			rewards.reset();
			toldTeamTombs = false;
			showBox(null);
			bridge.changed();
		});
	}

	/**
	 * Closing RuneLite does not call {@link #shutDown}: it posts this, and ConfigManager writes the
	 * settings to disk in its own handler after every plugin's. So kills still inside the save
	 * window are written here or not at all.
	 */
	@Subscribe
	public void onClientShutdown(ClientShutdown event)
	{
		lootLog.flush();
	}

	@Subscribe
	public void onPluginMessage(PluginMessage event)
	{
		bridge.onPluginMessage(event);
		if (RewardReaders.AMASCUT_PLUGIN.equals(event.getNamespace()) && RewardReaders.AMASCUT_POINTS.equals(event.getName())
			&& event.getData() != null)
		{
			rewards.amascutShared(event.getData());
		}
	}

	/**
	 * Whether the easy Kourend &amp; Kebos diary is done, for the drops it boosts; null while the
	 * login's varbits are still settling, when "not done" would be a guess.
	 */
	@Nullable
	private Boolean kourendEasyDone()
	{
		if (client.getTickCount() - loginTick < SETTLE_TICKS)
		{
			return null;
		}
		return client.getVarbitValue(VarbitID.KOUREND_DIARY_EASY_COMPLETE) > 0;
	}

	/** Reward readers can finish a tick with nothing to announce. The log itself tracks changes. */
	private void announce(List<LootLog.Notable> drops)
	{
		if (!config.dropLuckChat() || drops.isEmpty() || companionShows(COMPANION_CHAT))
		{
			return;
		}
		for (LootLog.Notable drop : drops)
		{
			String line = DropLuckView.chatLine(drop);
			if (line != null)
			{
				say(line);
			}
		}
	}

	/** One line in the game chat, drawn by this client only: nothing is sent anywhere. */
	void say(String line)
	{
		chatMessageManager.queue(QueuedMessage.builder()
			.type(ChatMessageType.GAMEMESSAGE)
			.runeLiteFormattedMessage(new ChatMessageBuilder()
				.append(ChatColorType.HIGHLIGHT).append("Drop luck: ")
				.append(ChatColorType.NORMAL).append(line)
				.build())
			.build());
	}

	/**
	 * Whether OSRS Map Companion is running with this setting of its own on, and so shows a player the
	 * same thing. Two plugins counting the same kill is harmless; two identical lines in the chat for
	 * every drop, or two boxes over the game, are not. A companion that listens to this plugin keeps no
	 * log and shows nothing of its own.
	 */
	private boolean companionShows(String setting)
	{
		return !bridge.companionListens() && "true".equals(companionSetting(setting)) && companionRuns();
	}

	/**
	 * The companion's own setting. RuneLite writes down every setting a plugin has when it loads it, so
	 * null is a companion that was never installed, or one from before it had that setting.
	 */
	@Nullable
	String companionSetting(String setting)
	{
		return configManager.getConfiguration(CompanionHistory.COMPANION_GROUP, setting);
	}

	/** Its settings outlive it, so they say nothing of whether it is on. */
	boolean companionRuns()
	{
		return pluginManager.getPlugins().stream()
			.anyMatch(p -> COMPANION_PLUGIN.equals(p.getClass().getName()) && pluginManager.isPluginEnabled(p));
	}

	private boolean confirmForget()
	{
		return JOptionPane.showOptionDialog(SwingUtilities.getWindowAncestor(panel), Words.of("settings.forgetLoot"),
			"Forget kill log", JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE,
			null, new Object[]{"Forget kill log", "Cancel"}, "Cancel") == JOptionPane.OK_OPTION;
	}
}
