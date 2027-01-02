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

import java.awt.image.BufferedImage;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import net.runelite.api.gameval.ItemID;
import net.runelite.client.util.AsyncBufferedImage;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

/** The game's picture for the log's names: a boss's hiscore icon, or the item drawn of any other monster. */
public class MonsterIconsTest
{
	@Test
	public void aBossHasTheHiscoresIcon()
	{
		assertEquals(Integer.valueOf(4291), MonsterIcons.spriteFor("Nex"));
		assertEquals(Integer.valueOf(4288), MonsterIcons.spriteFor("Chambers of Xeric"));
		assertEquals("the Theatre's own 'the' is not an article", Integer.valueOf(4290), MonsterIcons.spriteFor("Theatre of Blood"));
	}

	@Test
	public void theLogsOwnNamesFindTheirBoss()
	{
		assertEquals(MonsterIcons.spriteFor("Barrows Chests"), MonsterIcons.spriteFor("Barrows"));
		assertEquals(MonsterIcons.spriteFor("The Gauntlet"), MonsterIcons.spriteFor("Crystalline Hunllef"));
		assertEquals(MonsterIcons.spriteFor("The Corrupted Gauntlet"), MonsterIcons.spriteFor("Corrupted Hunllef"));
		assertEquals(MonsterIcons.spriteFor("Vardorvis"), MonsterIcons.spriteFor("Vardorvis (awakened)"));
		assertEquals(MonsterIcons.spriteFor("The Royal Titans"), MonsterIcons.spriteFor("Royal Titans"));
		assertEquals(MonsterIcons.spriteFor("The Royal Titans"), MonsterIcons.spriteFor("Branda the Fire Queen"));
	}

	@Test
	public void aMonsterTheHiscoresDoNotNameHasNone()
	{
		assertNull(MonsterIcons.spriteFor("Abyssal demon"));
		assertNull(MonsterIcons.spriteFor("Chicken"));
	}

	@Test
	public void anyOtherMonsterHasTheItemTheGameDrawsOfIt()
	{
		DropLuckPanel.Pictures pictures = DropLuckPanel.Pictures.of(null, null);
		assertEquals(ItemID.SLAYERGUIDE_ABYSSALDEMON, MonsterIcons.itemFor("Abyssal demon"));
		assertEquals(ItemID.SLAYERGUIDE_FOSSILWYVERN, MonsterIcons.itemFor("Long-tailed Wyvern"));
		assertTrue("its room is held beside the name", pictures.hasMonster("Abyssal demon"));
		assertTrue("a boss keeps its icon", pictures.hasMonster("Nex"));
		assertEquals("the game has no picture of one, so none", 0, MonsterIcons.itemFor("Fire giant"));
		assertFalse("and no gap is left for it", pictures.hasMonster("Fire giant"));
	}

	/**
	 * Each number is the constant named beside it. A name written as it is not looked up, twice, or over
	 * a boss's own icon would never be drawn.
	 */
	@Test
	public void everyRowNamesItsItemAndMonstersWithNoBossIcon() throws Exception
	{
		List<String> rows = Resources.lines("/monster-pictures.txt");
		assertTrue("the table was read", rows.size() > 80);
		Set<String> names = new HashSet<>();
		for (String line : rows)
		{
			String[] row = line.split("\\|");
			String[] item = row[1].split("=");
			int id = ItemID.class.getField(item[0]).getInt(null);
			assertEquals(line, id, Integer.parseInt(item[1]));
			for (String name : row[0].split(","))
			{
				assertEquals(MonsterIcons.key(name), name);
				assertTrue(name + " twice", names.add(name));
				assertNull(name + " has a boss icon", MonsterIcons.spriteFor(name));
				assertEquals(name, id, MonsterIcons.itemFor(name));
			}
		}
	}

	/**
	 * The client hands an item's image out blank and draws on it later, so the picture is taken when it is
	 * drawn. An item is wider than it is tall; the room held for a picture is a boss icon's square.
	 */
	@Test
	public void anItemIsTakenOnceDrawnAndFillsABossIconsSquare() throws Exception
	{
		JLabel name = new JLabel();
		AsyncBufferedImage image = new AsyncBufferedImage(null, 36, 32, BufferedImage.TYPE_INT_ARGB);
		DropLuckPanel.drawItem(image, name);
		SwingUtilities.invokeAndWait(() -> { });
		assertNull("nothing to show yet", name.getIcon());

		for (int x = 0; x < image.getWidth(); x++)
		{
			for (int y = 0; y < image.getHeight(); y++)
			{
				image.setRGB(x, y, 0xffff0000);
			}
		}
		image.loaded();
		SwingUtilities.invokeAndWait(() -> { });
		ImageIcon icon = (ImageIcon) name.getIcon();
		assertEquals(DropLuckPanel.MONSTER_ICON, icon.getIconWidth());
		assertEquals(DropLuckPanel.MONSTER_ICON, icon.getIconHeight());
		BufferedImage drawn = (BufferedImage) icon.getImage();
		assertEquals("drawn", 0xffff0000, drawn.getRGB(12, 12));
		assertEquals("centred, clear above", 0, drawn.getRGB(12, 0) >>> 24);
		assertEquals("and below", 0, drawn.getRGB(12, 24) >>> 24);
	}
}
