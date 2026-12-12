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
import java.util.Collections;
import javax.swing.SwingUtilities;
import net.runelite.client.events.ServerNpcLoot;
import net.runelite.client.game.ItemStack;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

/** A mistaken press must leave a character’s entire history intact. Exercise the real sidebar. */
public class ForgetKillLogTest
{
	private final TestGame game = new TestGame();
	private final TestStore store = new TestStore();
	private final LootLog log = new LootLog(game.client(), store, new Gson(), LootLog.NotableItems.NONE);

	public ForgetKillLogTest()
	{
		game.login("Example", 444, 3222, 3218, 0);
		game.nameItem(995, "Coins");
		log.record(new ServerNpcLoot(game.npc("Abyssal demon"), Collections.singletonList(new ItemStack(995, 1))), null);
	}

	private void press(boolean answer) throws Exception
	{
		SwingUtilities.invokeAndWait(() ->
		{
			DropLuckSidebar page = new DropLuckSidebar(log, null, store, () -> true, () -> answer);
			assertTrue(SidebarWords.press(page, "Forget kill log"));
		});
	}

	@Test
	public void onePressAloneDoesNotClearTheLog() throws Exception
	{
		assertTrue(log.hasLog());
		press(false);
		assertTrue("the press was not followed by a yes", log.hasLog());
		assertEquals(1, log.snapshot(true).npcs.get(0).kills);
	}

	@Test
	public void aYesClearsIt() throws Exception
	{
		press(true);
		assertFalse(log.hasLog());
	}
}
