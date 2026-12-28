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
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JViewport;
import javax.swing.SwingUtilities;
import net.runelite.client.events.ServerNpcLoot;
import net.runelite.client.game.ItemStack;
import net.runelite.client.ui.PluginPanel;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

/**
 * The page around the card says why it is empty: logged out is not "nothing counted", and nothing
 * counted is not a blank page under a heading. The forget button shows only beside a log.
 */
public class DropLuckSidebarTest
{
	private final TestGame game = new TestGame();
	private final TestStore store = new TestStore();
	private final LootLog log = new LootLog(game.client(), store, new Gson(), LootLog.NotableItems.NONE);
	private boolean loggedIn = true;
	private final DropLuckSidebar page = new DropLuckSidebar(log, null, store, () -> loggedIn, () -> false);

	public DropLuckSidebarTest()
	{
		game.login("Example", 444, 3222, 3218, 0);
		game.nameItem(995, "Coins");
		log.onTick(1, 0, 0);
	}

	/** The words a player can see: SidebarWords reads hidden rows too, and hiding is what is tested here. */
	private String words()
	{
		page.refresh();
		List<String> out = new ArrayList<>();
		shown(page, out);
		return String.join(" | ", out);
	}

	private static void shown(Component component, List<String> out)
	{
		if (!component.isVisible())
		{
			return;
		}
		if (component instanceof JLabel || component instanceof JButton)
		{
			out.addAll(SidebarWords.words(component));
		}
		if (component instanceof Container)
		{
			for (Component child : ((Container) component).getComponents())
			{
				shown(child, out);
			}
		}
	}

	@Test
	public void nothingCountedSaysSoAndOffersNothingToForget()
	{
		assertTrue(words(), words().contains(Words.of("luck.empty")));
		assertFalse(words().contains("Forget kill log"));
	}

	/** Logged out, the log has no character to read, so it reads as empty as a new one does. */
	@Test
	public void loggedOutIsNotNothingCounted()
	{
		loggedIn = false;
		assertTrue(words(), words().contains(Words.of("luck.loggedOut")));
		assertFalse(words().contains(Words.of("luck.empty")));
		assertFalse(words().contains("Forget kill log"));
	}

	@Test
	public void aLogShowsItsCardAndItsForgetButton()
	{
		log.record(new ServerNpcLoot(game.npc("Abyssal demon"), Collections.singletonList(new ItemStack(995, 1))), null);
		assertTrue(words(), words().contains("Abyssal demon"));
		assertTrue(words().contains("Forget kill log"));
		assertFalse(words().contains(Words.of("luck.empty")));
	}

	/**
	 * "1 kill counted" at the foot of a card said "1 recorded kill" from the top of the same card again,
	 * and under a Barrows card it counted monsters that were not on it. The foot had it on every view
	 * until 26 December 2026; it is under All monsters alone. Mixed logs include activities such as
	 * chests: the line uses the native unit when it can.
	 */
	@Test
	public void theTotalIsUnderAllMonstersAlone()
	{
		log.record(new ServerNpcLoot(game.npc("Abyssal demon"), Collections.singletonList(new ItemStack(995, 1))), null);
		assertFalse(words(), words().contains("counted"));
		assertTrue(SidebarWords.press(page, "All monsters ›"));
		assertTrue(words(), words().contains("1 kill counted | Forget kill log"));
		assertTrue(SidebarWords.press(page, "Abyssal demon"));
		assertFalse(words(), words().contains("counted"));
		assertTrue(words(), words().contains("Forget kill log"));
	}

	/**
	 * RuneLite puts a page in its sidebar as it is, and only the wrapper it builds for one scrolls. The
	 * page had asked for no wrapper, so in a window of RuneLite's own height the last drops of a boss,
	 * a table shown in full and the foot of the list were cut off with nothing to scroll them by.
	 */
	@Test
	public void aPageTallerThanTheSidebarScrolls() throws Exception
	{
		for (int i = 0; i < 120; i++)
		{
			log.recordEvent("Barrows", Collections.singletonList(new ItemStack(995, 1)), null, true);
		}
		SwingUtilities.invokeAndWait(() ->
		{
			page.refresh();
			JPanel wrapped = page.getWrappedPanel();
			wrapped.setSize(PluginPanel.PANEL_WIDTH + PluginPanel.SCROLLBAR_WIDTH, 503);
			layout(wrapped);
			JViewport view = (JViewport) SwingUtilities.getAncestorOfClass(JViewport.class, page);
			assertNotNull("nothing to scroll the page by", view);
			assertTrue("taller than the window: " + page.getHeight(), page.getHeight() > view.getHeight());
			assertEquals("as wide beside the scroll bar as without one", PluginPanel.PANEL_WIDTH, page.getWidth());
			page.scrollRectToVisible(new java.awt.Rectangle(0, page.getHeight() - 1, 1, 1));
			assertEquals("down to its foot", page.getHeight(), view.getViewRect().y + view.getHeight());
		});
	}

	private static void layout(Container parent)
	{
		parent.doLayout();
		for (Component child : parent.getComponents())
		{
			if (child instanceof Container)
			{
				layout((Container) child);
			}
		}
	}

	@Test
	public void mixedActivitiesHaveACommonUnit()
	{
		log.recordEvent("Barrows", Collections.singletonList(new ItemStack(995, 1)), null, true);
		page.refresh();
		assertTrue(SidebarWords.press(page, "All monsters ›"));
		assertTrue(words(), words().contains("1 chest counted"));
		log.record(new ServerNpcLoot(game.npc("Abyssal demon"), Collections.singletonList(new ItemStack(995, 1))), null);
		assertTrue(words(), words().contains("2 attempts across 2 sources"));
	}
}
