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
import net.runelite.client.events.ServerNpcLoot;
import net.runelite.client.game.ItemStack;
import static org.junit.Assert.assertFalse;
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
		/* Mixed logs include activities such as chests. The footer uses the native unit when possible. */
		assertTrue(words(), words().contains("1 kill counted"));
		assertFalse(words().contains(Words.of("luck.empty")));
	}
	@Test
	public void mixedActivitiesHaveACommonUnit()
	{
		log.recordEvent("Barrows", Collections.singletonList(new ItemStack(995, 1)), null, true);
		assertTrue(words(), words().contains("1 chest counted"));
		log.record(new ServerNpcLoot(game.npc("Abyssal demon"), Collections.singletonList(new ItemStack(995, 1))), null);
		assertTrue(words(), words().contains("2 attempts across 2 sources"));
	}
}
