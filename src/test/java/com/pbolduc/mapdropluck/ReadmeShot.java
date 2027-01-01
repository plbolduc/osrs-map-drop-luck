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
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.*;
import net.runelite.client.events.ServerNpcLoot;
import net.runelite.client.game.ItemStack;
import net.runelite.client.ui.FontManager;

/**
 * Paints the README's pictures from the plugin's real Swing classes, not from a drawing of them.
 *
 * <p>Not a test: {@code ./gradlew readmeShots} runs it (see build.gradle and
 * docs/review-evidence/readme-2026-12-09.md). The kill log is real, fed made-up kills through the
 * fake client; the item pictures are osrs-map.com's copies of the game's, kept beside the record so
 * a later paint does not depend on the website checkout. The chat line and the box over the game are
 * the plugin's own words and numbers drawn in RuneLite's fonts, because there is no game here to
 * draw them; the record says which pictures those are.
 */
public final class ReadmeShot
{
	/** Every item the scenes name, given a made-up id; only the name and its picture matter. */
	private static final String[] ITEMS = {"Zaryte vambraces", "Nihil horn", "Torva full helm (damaged)",
		"Torva platebody (damaged)", "Torva platelegs (damaged)", "Ancient hilt", "Nexling", "Abyssal whip",
		"Abyssal head", "Abyssal dagger", "Primordial crystal", "Pegasian crystal", "Eternal crystal",
		"Smouldering stone", "Hellpuppy", "Jar of Souls", "Draconic visage", "Skeletal visage", "Vorki",
		"Jar of Decay", "Ahrim's hood", "Coins"};
	private static final Map<String, Integer> IDS = new HashMap<>();
	private static final Map<Integer, String> NAMES = new HashMap<>();

	private final File sprites;
	private final TestGame game = new TestGame();
	private final TestStore store = new TestStore();
	private final LootLog log;
	private long now = 1_800_000_000_000L;

	private ReadmeShot(File sprites)
	{
		this.sprites = sprites;
		game.login("Example", 444, 3222, 3218, 0);
		for (int i = 0; i < ITEMS.length; i++)
		{
			IDS.put(ITEMS[i], 90_000 + i);
			NAMES.put(90_000 + i, ITEMS[i]);
			game.nameItem(90_000 + i, ITEMS[i]);
		}
		/* A catalog that knows only these names, as the game's answers Nex's table by name. */
		LootLog.NotableItems catalog = new LootLog.NotableItems()
		{
			@Override
			public boolean ready()
			{
				return true;
			}

			@Override
			public Integer idFor(String name)
			{
				return IDS.get(name);
			}
		};
		log = new LootLog(game.client(), store, new Gson(), catalog);
		log.clock(() -> now);
		log.onTick(1, 0, 0);
	}

	private BufferedImage sprite(int itemId)
	{
		String name = NAMES.get(itemId);
		if (name == null)
		{
			return null;
		}
		String slug = name.toLowerCase(Locale.ROOT).replace("'", "").replace("(", "").replace(")", "").replace(' ', '-');
		try
		{
			return ImageIO.read(new File(sprites, slug + ".png"));
		}
		catch (Exception e)
		{
			throw new IllegalStateException("no picture for " + name + " (" + slug + ".png)", e);
		}
	}

	/**
	 * Item pictures from the kept sprites, and a monster's from the game's own, exported from a game cache
	 * by what {@link MonsterIcons} names and kept beside them: a boss's icon as {@code boss-<sprite>.png},
	 * another monster's item as {@code item-<id>.png}. Which monsters have one is the plugin's real answer.
	 */
	private DropLuckPanel.Pictures pictures()
	{
		return new DropLuckPanel.Pictures()
		{
			@Override
			public BufferedImage image(int itemId, Runnable loaded)
			{
				return sprite(itemId);
			}

			@Override
			public boolean hasMonster(String npc)
			{
				return DropLuckPanel.Pictures.of(null, null).hasMonster(npc);
			}

			@Override
			public void monster(String npc, JLabel label)
			{
				Integer boss = MonsterIcons.spriteFor(npc);
				File file = new File(sprites, boss != null ? "boss-" + boss + ".png" : "item-" + MonsterIcons.itemFor(npc) + ".png");
				try
				{
					BufferedImage image = ImageIO.read(file);
					label.setIcon(boss != null ? new ImageIcon(image) : DropLuckPanel.itemIcon(image));
				}
				catch (Exception e)
				{
					throw new IllegalStateException("no icon for " + npc + " (" + file.getName() + ")", e);
				}
			}
		};
	}

	/** {@code n} kills of {@code npc}, each a minute apart, with {@code drops} landing on the kills named. */
	private void kill(String npc, int n, Object... drops)
	{
		Map<Integer, String> at = new HashMap<>();
		for (int i = 0; i < drops.length; i += 2)
		{
			at.put((Integer) drops[i], (String) drops[i + 1]);
		}
		for (int k = 1; k <= n; k++)
		{
			now += 60_000;
			String item = at.getOrDefault(k, "Coins");
			log.record(new ServerNpcLoot(game.npc(npc), Collections.singletonList(new ItemStack(IDS.get(item), 1))), null);
		}
	}

	private void barrows(int chests, Object... drops)
	{
		Map<Integer, String> at = new HashMap<>();
		for (int i = 0; i < drops.length; i += 2)
		{
			at.put((Integer) drops[i], (String) drops[i + 1]);
		}
		for (int k = 1; k <= chests; k++)
		{
			now += 60_000;
			log.recordEvent("Barrows", Collections.singletonList(new ItemStack(IDS.get(at.getOrDefault(k, "Coins")), 1)), null, true);
		}
	}

	private static void lay(Container c)
	{
		c.doLayout();
		for (Component k : c.getComponents())
		{
			if (k instanceof Container)
			{
				lay((Container) k);
			}
		}
	}

	/** At the sidebar's width, painted twice over so the README can show it as sharp as its others. */
	private static void paint(JComponent component, int width, File out) throws Exception
	{
		BufferedImage[] image = new BufferedImage[1];
		SwingUtilities.invokeAndWait(() ->
		{
			component.setSize(width, 2000);
			lay(component);
			int height = component.getPreferredSize().height;
			component.setSize(width, height);
			lay(component);
			image[0] = new BufferedImage(width * 2, height * 2, BufferedImage.TYPE_INT_RGB);
			Graphics2D g = image[0].createGraphics();
			g.scale(2, 2);
			component.printAll(g);
			g.dispose();
		});
		ImageIO.write(image[0], "png", out);
		System.out.println(out.getName() + " " + image[0].getWidth() + "x" + image[0].getHeight());
	}

	private DropLuckSidebar page(boolean folded)
	{
		TestStore fold = new TestStore();
		fold.folded(folded);
		return new DropLuckSidebar(log, pictures(), fold, () -> true, () -> false);
	}

	public static void main(String[] args) throws Exception
	{
		File out = new File(args[0]);
		ReadmeShot shot = new ReadmeShot(new File(args[1]));

		/* The rest of the log first, so Nex is the monster being killed when the card is painted. */
		shot.kill("Cerberus", 1460, 300, "Pegasian crystal");
		shot.kill("Vorkath", 120);
		shot.barrows(400, 90, "Ahrim's hood");
		shot.kill("Abyssal demon", 780, 780, "Abyssal whip");
		/* Nex alone, 212 kills: the platelegs at 64, the horn at 120, the vambraces at 137. */
		shot.kill("Nex", 212, 64, "Torva platelegs (damaged)", 120, "Nihil horn", 137, "Zaryte vambraces");

		paint(shot.page(false), net.runelite.client.ui.PluginPanel.PANEL_WIDTH, new File(out, "sidebar-drop-luck.png"));
		paint(shot.page(true), net.runelite.client.ui.PluginPanel.PANEL_WIDTH, new File(out, "sidebar-drop-luck-folded.png"));

		DropLuckSidebar list = shot.page(false);
		SwingUtilities.invokeAndWait(() ->
		{
			list.refresh();
			SidebarWords.press(list, "All monsters ›");
		});
		paint(list, net.runelite.client.ui.PluginPanel.PANEL_WIDTH, new File(out, "sidebar-drop-luck-list.png"));

		/* The chat line the whip at kill 780 earned, as the plugin words it. */
		ReadmeShot chat = new ReadmeShot(new File(args[1]));
		chat.kill("Abyssal demon", 779);
		List<LootLog.Notable> drops = chat.log.record(new ServerNpcLoot(chat.game.npc("Abyssal demon"),
			Collections.singletonList(new ItemStack(IDS.get("Abyssal whip"), 1))), null);
		chatLine(DropLuckView.chatLine(drops.get(0)), new File(out, "chat-drop-luck.png"));

		/* The box over the game for Nex, with its tooltip open. */
		DropLuckInfoBox.Glance glance = DropLuckInfoBox.glance(DropLuckView.find(shot.log.monsters(), "Nex"), shot.log.pin());
		infoBox(glance, shot.sprite(glance.itemId), new File(out, "infobox-drop-luck.png"));
	}

	/** One game message as an opaque chatbox draws it: the head in red, the rest in black. */
	private static void chatLine(String line, File out) throws Exception
	{
		Font font = FontManager.getRunescapeFont();
		BufferedImage probe = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
		FontMetrics metrics = probe.createGraphics().getFontMetrics(font);
		String head = "Drop luck: ";
		int width = 12 + metrics.stringWidth(head + line) + 12, height = 24;
		BufferedImage image = new BufferedImage(width * 2, height * 2, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = image.createGraphics();
		g.scale(2, 2);
		g.setColor(new Color(0xcfc08f));
		g.fillRect(0, 0, width, height);
		g.setFont(font);
		g.setColor(new Color(0xef1020));
		g.drawString(head, 12, 16);
		g.setColor(Color.BLACK);
		g.drawString(line, 12 + metrics.stringWidth(head), 16);
		g.dispose();
		ImageIO.write(image, "png", out);
		System.out.println(out.getName() + " " + image.getWidth() + "x" + image.getHeight() + ": " + head + line);
	}

	/** RuneLite's infobox — its background, its picture, its count — with the tooltip beside it. */
	private static void infoBox(DropLuckInfoBox.Glance glance, BufferedImage picture, File out) throws Exception
	{
		Font small = FontManager.getRunescapeSmallFont(), font = FontManager.getRunescapeFont();
		String[] tip = glance.tooltip.split("</br>");
		BufferedImage probe = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
		FontMetrics metrics = probe.createGraphics().getFontMetrics(font);
		int tipWidth = 0;
		for (String line : tip)
		{
			tipWidth = Math.max(tipWidth, metrics.stringWidth(line));
		}
		int width = 8 + 35 + 6 + tipWidth + 16, height = 8 + Math.max(35, tip.length * 15 + 8) + 8;
		BufferedImage image = new BufferedImage(width * 2, height * 2, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = image.createGraphics();
		g.scale(2, 2);
		g.setColor(new Color(0x3e4a2f));
		g.fillRect(0, 0, width, height);
		g.setColor(new Color(70, 61, 50, 156));
		g.fillRect(8, 8, 35, 35);
		g.setColor(new Color(56, 48, 35));
		g.drawRect(8, 8, 34, 34);
		g.drawImage(picture, 8 + (35 - picture.getWidth()) / 2, 8 + (35 - picture.getHeight()) / 2, null);
		g.setFont(small);
		FontMetrics sm = g.getFontMetrics();
		g.setColor(Color.BLACK);
		g.drawString(glance.text, 8 + 35 - 2 - sm.stringWidth(glance.text) + 1, 8 + 35 - 3 + 1);
		g.setColor(glance.color);
		g.drawString(glance.text, 8 + 35 - 2 - sm.stringWidth(glance.text), 8 + 35 - 3);
		int tx = 8 + 35 + 6;
		g.setColor(new Color(70, 61, 50, 220));
		g.fillRect(tx, 8, tipWidth + 10, tip.length * 15 + 8);
		g.setColor(new Color(56, 48, 35));
		g.drawRect(tx, 8, tipWidth + 9, tip.length * 15 + 7);
		g.setFont(font);
		for (int i = 0; i < tip.length; i++)
		{
			g.setColor(Color.BLACK);
			g.drawString(tip[i], tx + 6, 8 + 16 + i * 15);
			g.setColor(Color.WHITE);
			g.drawString(tip[i], tx + 5, 8 + 15 + i * 15);
		}
		g.dispose();
		ImageIO.write(image, "png", out);
		System.out.println(out.getName() + " " + image.getWidth() + "x" + image.getHeight() + ": " + String.join(" / ", tip));
	}
}
