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

import com.google.gson.Gson;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Hitsplat;
import net.runelite.api.HitsplatID;
import net.runelite.api.NPC;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.HitsplatApplied;
import net.runelite.api.events.VarbitChanged;
import net.runelite.api.gameval.VarbitID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.PluginMessage;
import net.runelite.client.events.ClientShutdown;
import net.runelite.client.events.RuneScapeProfileChanged;
import net.runelite.client.events.ServerNpcLoot;
import net.runelite.client.game.ItemStack;
import net.runelite.client.plugins.loottracker.LootReceived;
import net.runelite.http.api.loottracker.LootRecordType;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

/**
 * Drop luck through the plugin's own subscriptions, not {@link LootLog}'s methods: which chat type,
 * which text and which event fields reach the log. Every LootLog test calls the log directly, so a
 * wrong message type or an uncleaned line would pass all of them.
 */
public class DropLuckWiringTest
{
	private static final int BONES = 526;
	private static final char NBSP = (char) 0xA0;

	private final TestGame game = new TestGame();
	private final TestStore store = new TestStore();
	private final LootLog log = new LootLog(game.client(), store, new Gson(), LootLog.NotableItems.NONE);
	private final List<String> said = new ArrayList<>();
	/** OSRS Map Companion beside this plugin: its settings as RuneLite wrote them down, and whether it is on. */
	private final Map<String, String> companion = new HashMap<>();
	private boolean companionRuns;
	/** What every setting of this plugin's answers. */
	private boolean settings;
	/* Keeps each chat line: a real one needs a chat manager, which a test has none of. */
	private final DropLuckPlugin plugin = new DropLuckPlugin()
	{
		@Override
		void say(String line)
		{
			said.add(line);
		}

		@Override
		String companionSetting(String setting)
		{
			return companion.get(setting);
		}

		@Override
		boolean companionRuns()
		{
			return companionRuns;
		}
	};
	private final EventBus bus = new EventBus();
	private int readings;

	@Subscribe
	public void onPluginMessage(PluginMessage message)
	{
		if (CompanionBridge.NAMESPACE.equals(message.getNamespace()) && CompanionBridge.LOOT.equals(message.getName()))
		{
			readings++;
		}
	}

	public DropLuckWiringTest() throws ReflectiveOperationException
	{
		game.login("Example", 444, 3222, 3218, 0);
		game.nameItem(BONES, "Bones");
		DropLuckConfig config = (DropLuckConfig) Proxy.newProxyInstance(DropLuckConfig.class.getClassLoader(),
			new Class<?>[] {DropLuckConfig.class}, (proxy, method, args) -> settings);
		set("client", game.client());
		set("clientThread", new ClientThread()
		{
			@Override
			public void invoke(Runnable now)
			{
				now.run();
			}
		});
		set("config", config);
		set("lootLog", log);
		set("catalog", new CollectionItemCatalog(game.client()));
		set("rewards", new RewardReaders(log));
		set("history", new CompanionHistory(store, new TestStore()));
		set("bridge", new CompanionBridge(bus, log, new Gson()));
	}

	@Test
	public void aQuietRewardReaderDoesNotRebuildTheLogEveryTick()
	{
		bus.register(this);
		plugin.onPluginMessage(new PluginMessage(CompanionBridge.COMPANION, CompanionBridge.HELLO));
		log.record(new ServerNpcLoot(game.npc("Abyssal demon"), Collections.singletonList(new ItemStack(BONES, 1))), null);
		for (int i = 0; i < CompanionBridge.EVERY_TICKS; i++)
		{
			game.tick();
			plugin.onGameTick(null);
		}
		assertEquals("no change, only the first reading", 1, readings);
		game.tick();
		plugin.onGameTick(null);
		assertEquals("the next heartbeat still goes out", 2, readings);
	}

	/** The plugin's injected fields, which RuneLite's injector fills in a running client. */
	private void set(String field, Object value) throws ReflectiveOperationException
	{
		Field f = DropLuckPlugin.class.getDeclaredField(field);
		f.setAccessible(true);
		f.set(plugin, value);
	}

	/**
	 * The four monsters whose loot can be given up, each with what still falls when it is, as the kill
	 * log held them in its source; LootLogDropLuckTest holds what a kill of each then counts.
	 */
	@Test
	public void theLootThatCanBeGivenUpIsFourMonstersAndWhatStillFalls()
	{
		assertEquals(Arrays.asList(
			"araxxor|clue scroll (elite),coagulated venom,brimstone key",
			"royal titans|clue scroll (hard),clue scroll (elite)",
			"branda the fire queen|clue scroll (hard),clue scroll (elite),desiccated page",
			"eldric the ice king|clue scroll (hard),clue scroll (elite),desiccated page"), Resources.lines("/loot-forfeits.txt"));
	}

	/** Closing the client skips shutdown. The last kill must still make it to the character’s log. */
	@Test
	public void closingRuneLiteWritesWhatTheSaveWindowHeld()
	{
		kill("Abyssal demon");
		log.flush();
		kill("Abyssal demon");
		assertTrue(store.get(LootLog.STORE_KEY).contains("\"kills\":1"));
		plugin.onClientShutdown(new ClientShutdown());
		assertTrue(store.get(LootLog.STORE_KEY).contains("\"kills\":2"));
	}

	private void kill(String npc)
	{
		plugin.onServerNpcLoot(new ServerNpcLoot(game.npc(npc), Collections.singletonList(new ItemStack(BONES, 1))));
	}

	private void chat(String text)
	{
		plugin.onChatMessage(new ChatMessage(null, ChatMessageType.GAMEMESSAGE, "", text, "", 0));
	}

	private LootLog.Drop drop(String npc, String item)
	{
		LootLog.Monster monster = DropLuckView.find(log.monsters(), npc);
		assertNotNull(npc, monster);
		return monster.drops.stream().filter(d -> d.item.equals(item)).findFirst().orElse(null);
	}

	/** The game's line may carry its colour, or a non-breaking space; the pet is counted either way. */
	@Test
	public void aPetLineIsReadWithoutItsTags()
	{
		kill("Cerberus");
		chat("<col=ef1020>You have a funny feeling like you're being followed.</col>");
		assertEquals(1, drop("Cerberus", "Hellpuppy").obtained);
		game.tick();
		game.tick();
		kill("Cerberus");
		/* Said in public chat beside a kill no line has taken yet, so only the message type stops it. */
		plugin.onChatMessage(new ChatMessage(null, ChatMessageType.PUBLICCHAT, "Someone",
			"You have a funny feeling like you're being followed.", "", 0));
		assertEquals("another player saying it is no pet", 1, drop("Cerberus", "Hellpuppy").obtained);
		chat("You have a funny feeling like you're" + NBSP + "being followed.");
		assertEquals(2, drop("Cerberus", "Hellpuppy").obtained);
		chat("You have a funny feeling like you're being followed.");
		assertEquals("one line, one pet", 2, drop("Cerberus", "Hellpuppy").obtained);
	}

	@Test
	public void bothGauntletsCountUnderTheirOwnHunllef()
	{
		for (String npc : new String[]{"Crystalline Hunllef", "Corrupted Hunllef"})
		{
			kill(npc);
			LootLog.Monster monster = DropLuckView.find(log.monsters(), npc);
			assertNotNull(npc, monster);
			assertEquals(1, monster.kills);
			assertNotNull(drop(npc, "Enhanced crystal weapon seed"));
		}
	}

	/**
	 * Loot handed over on the tick a pocket was picked is thieving, which the game sends the way it
	 * sends a drop; the next tick's is a kill again. The line arrives as spam, not a game message.
	 */
	@Test
	public void aPickedPocketIsNotAKill()
	{
		plugin.onChatMessage(new ChatMessage(null, ChatMessageType.SPAM, "", "You pick the man's pocket.", "", 0));
		kill("Man");
		assertNull(DropLuckView.find(log.monsters(), "Man"));
		game.tick();
		kill("Man");
		assertEquals(1, DropLuckView.find(log.monsters(), "Man").kills);
	}

	/** The MVP line with a non-breaking space in it still restores Nex's 10%. */
	@Test
	public void theMvpLineIsReadWithoutItsTags()
	{
		log.onHitsplat("Nex", true, false, 50, game.client().getTickCount());
		log.onHitsplat("Nex", false, true, 50, game.client().getTickCount());
		kill("Nex");
		chat("<col=ff0000>You were the MVP for" + NBSP + "this fight.</col>");
		assertEquals(0.5, drop("Nex", "Ancient hilt").shareWatched, 1e-9);
	}

	/** A hitsplat on an NPC, read as the game marks it: the player's own, or another player's. */
	private void hit(String npc, int type, int amount)
	{
		HitsplatApplied event = new HitsplatApplied();
		event.setActor((NPC) Proxy.newProxyInstance(NPC.class.getClassLoader(), new Class<?>[] {NPC.class},
			(proxy, method, args) -> "getName".equals(method.getName()) ? npc : null));
		event.setHitsplat(new Hitsplat()
		{
			@Override
			public int getHitsplatType()
			{
				return type;
			}

			@Override
			public int getAmount()
			{
				return amount;
			}

			@Override
			public int getDisappearsOnGameCycle()
			{
				return 0;
			}
		});
		plugin.onHitsplatApplied(event);
	}

	/** Callisto's hits arrive as the game's own types, and a share is read from them in the right order. */
	@Test
	public void hitsplatsGiveASharedKillItsShare()
	{
		hit("Callisto", HitsplatID.DAMAGE_ME, 30);
		hit("Callisto", HitsplatID.DAMAGE_OTHER, 70);
		hit("Callisto", HitsplatID.POISON, 50);
		kill("Callisto");
		assertEquals("a poison is nobody's share", 0.3, drop("Callisto", "Claws of Callisto").shareWatched, 1e-9);
	}

	private void reward(String name, Object metadata)
	{
		plugin.onLootReceived(new LootReceived(name, -1, LootRecordType.EVENT,
			Collections.singletonList(new ItemStack(BONES, 1)), 1, metadata));
	}

	/** The chest counts only once the game says all six brothers died; five is fewer rolls. */
	@Test
	public void aBarrowsChestReadsTheSixBrothersFromTheGame()
	{
		int[] brothers = {VarbitID.BARROWS_KILLED_AHRIM, VarbitID.BARROWS_KILLED_DHAROK, VarbitID.BARROWS_KILLED_GUTHAN,
			VarbitID.BARROWS_KILLED_KARIL, VarbitID.BARROWS_KILLED_TORAG, VarbitID.BARROWS_KILLED_VERAC};
		for (int i = 0; i < 5; i++)
		{
			game.setVarbit(brothers[i], 1);
		}
		reward("Barrows", null);
		assertNull("five brothers", DropLuckView.find(log.monsters(), "Barrows"));
		game.setVarbit(brothers[5], 1);
		reward("Barrows", null);
		assertEquals(1, DropLuckView.find(log.monsters(), "Barrows").kills);
	}

	@Test
	public void chambersCombinesTheEndMessageAndTheChestOnce()
	{
		game.setVarbit(VarbitID.RAIDS_CLIENT_PARTYSCORE, 60_000);
		game.setVarp(VarPlayerID.RAIDS_PLAYERSCORE, 30_000);
		plugin.onChatMessage(new ChatMessage(null, ChatMessageType.FRIENDSCHATNOTIFICATION, "",
			RewardReaders.XERIC_COMPLETE, "", 0));
		chat("Your completed Chambers of Xeric count is: 1.");
		reward(RaidOdds.XERIC, null);
		reward(RaidOdds.XERIC, null);
		LootLog.Monster raid = DropLuckView.find(log.monsters(), RaidOdds.XERIC);
		assertNotNull(raid);
		assertEquals(1, raid.kills);
		assertEquals("raid", raid.unit);
		assertEquals("1 in 29", DropLuckView.rowDetail(raid, drop(raid.npc, "Any unique"), false));
	}

	/**
	 * The completion count is a kill count, which the game's <em>Filter out boss kill-count with
	 * spam-filter</em> can send as a filtered line. The chest is priced by the mode that line names, so a
	 * raid whose line was passed over was never counted. Every type is tried: only the two the game alone
	 * sends may count one, and the same words typed in any chat may not.
	 */
	@Test
	public void aFilteredCompletionCountStillCountsTheRaid()
	{
		game.setVarbit(VarbitID.RAIDS_CLIENT_PARTYSCORE, 60_000);
		game.setVarp(VarPlayerID.RAIDS_PLAYERSCORE, 30_000);
		for (ChatMessageType type : ChatMessageType.values())
		{
			int before = raids();
			plugin.onChatMessage(new ChatMessage(null, ChatMessageType.FRIENDSCHATNOTIFICATION, "",
				RewardReaders.XERIC_COMPLETE, "", 0));
			plugin.onChatMessage(new ChatMessage(null, type, "",
				"Your completed Chambers of Xeric count is: <col=ff0000>12</col>.", "", 0));
			reward(RaidOdds.XERIC, null);
			boolean fromTheGame = type == ChatMessageType.GAMEMESSAGE || type == ChatMessageType.SPAM;
			assertEquals(type.name(), fromTheGame ? 1 : 0, raids() - before);
		}
	}

	private void counter(int id, int value)
	{
		VarbitChanged event = new VarbitChanged();
		event.setVarbitId(id);
		event.setValue(value);
		plugin.onVarbitChanged(event);
	}

	private void tick()
	{
		game.tick();
		plugin.onGameTick(null);
	}

	/** Tempoross's counter falls before its receipt here and Wintertodt's after: either order is one tick's. */
	@Test
	public void receiptsCountSearchesInEitherEventOrder()
	{
		counter(VarbitID.TEMPOROSS_REWARDPERMITS, 8);
		counter(VarbitID.WINT_REWARD_POOL, 9);
		counter(VarbitID.TEMPOROSS_REWARDPERMITS, 3);
		reward(RewardReaders.TEMPOROSS_RECEIPT, null);
		reward(RewardReaders.WINTERTODT_RECEIPT, null);
		counter(VarbitID.WINT_REWARD_POOL, 7);
		tick();
		tick();
		assertEquals(5, DropLuckView.find(log.monsters(), RewardReaders.TEMPOROSS).kills);
		assertEquals(2, DropLuckView.find(log.monsters(), RewardReaders.WINTERTODT).kills);
	}

	@Test
	public void changingCharactersDropsUnmatchedRewardReceipts()
	{
		counter(VarbitID.WINT_REWARD_POOL, 3);
		reward(RewardReaders.WINTERTODT_RECEIPT, null);
		plugin.onRuneScapeProfileChanged(new RuneScapeProfileChanged(null, "next"));
		counter(VarbitID.WINT_REWARD_POOL, 1);
		tick();
		assertNull(DropLuckView.find(log.monsters(), RewardReaders.WINTERTODT));
	}

	/** A team raid that could not be priced says how to have it counted: once, and again to the next character. */
	@Test
	public void aTeamTombsRaidNotCountedSaysSoOnceToEachCharacter()
	{
		teamTombs();
		teamTombs();
		assertEquals(Arrays.asList(Words.of("luck.teamTombs")), said);
		plugin.onRuneScapeProfileChanged(new RuneScapeProfileChanged(null, "next"));
		teamTombs();
		assertEquals(Arrays.asList(Words.of("luck.teamTombs"), Words.of("luck.teamTombs")), said);
	}

	/** Both plugins count the same kill, so a player running both would read everything twice. */
	@Test
	public void theCompanionsOwnLineAndBoxStandForTheseOnes()
	{
		settings = true;
		companion.put("dropLuckChat", "true");
		companion.put("dropLuckBox", "true");
		whip();
		assertEquals("its settings stay behind when it is turned off", 1, said.size());
		assertNotNull(plugin.glance());
		companionRuns = true;
		whip();
		teamTombs();
		assertEquals("one line, and it is the companion's", 1, said.size());
		assertNull(plugin.glance());
		companion.put("dropLuckChat", "false");
		companion.put("dropLuckBox", "false");
		whip();
		assertEquals("what it was told not to show is shown here", 2, said.size());
		assertNotNull(plugin.glance());
	}

	/** A companion from before it had a box, or read the raids, has no such setting written down. */
	@Test
	public void anOlderCompanionLeavesTheBoxAndTheTombsLineHere()
	{
		settings = true;
		companion.put("dropLuckChat", "true");
		companionRuns = true;
		whip();
		assertTrue("the line is the companion's", said.isEmpty());
		assertNotNull(plugin.glance());
		teamTombs();
		assertEquals(Arrays.asList(Words.of("luck.teamTombs")), said);
	}

	private void whip()
	{
		game.nameItem(4151, "Abyssal whip");
		plugin.onServerNpcLoot(new ServerNpcLoot(game.npc("Abyssal demon"), Collections.singletonList(new ItemStack(4151, 1))));
	}

	private void teamTombs()
	{
		VarbitChanged points = new VarbitChanged();
		points.setVarpId(VarPlayerID.TOA_PERSONAL_CONTRIBUTION);
		points.setValue(20_000);
		plugin.onVarbitChanged(points);
		reward(RaidOdds.AMASCUT, new int[] {400, 3});
	}

	/** With the Tombs of Amascut plugin on, the same raid is priced from its message and the player's own score. */
	@Test
	public void tombsCombinesThePersonalScoreWithTheTeamMessage()
	{
		plugin.onPluginMessage(new PluginMessage("tombs-of-amascut", "raidCompletedPoints",
			Map.of("totalPoints", 60_000, "personalPoints", 20_000)));
		teamTombs();
		assertEquals(1, drop(RaidOdds.AMASCUT, "Any unique").sharedWatched);
		assertTrue(said.isEmpty());
	}

	private int raids()
	{
		LootLog.Monster raid = DropLuckView.find(log.monsters(), RaidOdds.XERIC);
		return raid == null ? 0 : raid.kills;
	}

	/** The Doom's run is counted at the delve the loot tracker's event carries, and not without one. */
	@Test
	public void aDoomRunIsCountedAtTheDelveItsEventCarries()
	{
		reward("Doom of Mokhaiotl", null);
		assertNull(DropLuckView.find(log.monsters(), "Doom of Mokhaiotl"));
		reward("Doom of Mokhaiotl", 3);
		double per = Math.log1p(-1 / 540.0);
		assertEquals((Math.log1p(-1 / 2500.0) + Math.log1p(-1 / 2000.0)) / per,
			drop("Doom of Mokhaiotl", "Mokhaiotl cloth").shareWatched, 1e-9);
	}
}
