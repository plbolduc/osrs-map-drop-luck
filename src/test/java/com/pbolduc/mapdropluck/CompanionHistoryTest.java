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
import net.runelite.client.events.ServerNpcLoot;
import net.runelite.client.game.ItemStack;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

/** A character's log comes across from the companion once, and a cleared log stays cleared. */
public class CompanionHistoryTest
{
	private static final String DEMONS = "{\"Abyssal demon\":{\"kills\":500,\"obtained\":{\"Abyssal whip\":1},"
		+ "\"killsAtLast\":{\"Abyssal whip\":300},\"trackedSince\":{\"Abyssal whip\":0}}}";

	private final TestGame game = new TestGame();
	private final TestStore own = new TestStore();
	private final TestStore companion = new TestStore();
	private final LootLog log = new LootLog(game.client(), new CompanionHistory(own, companion), new Gson(), LootLog.NotableItems.NONE);

	public CompanionHistoryTest()
	{
		game.login("Example", 444, 3222, 3218, 0);
	}

	/** The kills the log holds for {@code npc}, read as the companion would be handed them; null for none. */
	private Integer kills(String npc)
	{
		DropLuckWire.Loot loot = log.snapshot(true);
		DropLuckWire.Npc row = loot == null ? null : DropLuckViewTestSupport.npc(loot, npc);
		return row == null ? null : row.kills;
	}

	@Test
	public void theCompanionsLogIsWhereThisOneStarts()
	{
		companion.set(LootLog.STORE_KEY, DEMONS);
		companion.set(LootLog.PIN_KEY, "Abyssal demon\nAbyssal whip");

		assertEquals(Integer.valueOf(500), kills("Abyssal demon"));
		/* Kept here now; the log may have tidied it on load, so its count is what is checked. */
		assertTrue(own.get(LootLog.STORE_KEY).contains("\"kills\":500"));
		assertEquals("Abyssal demon", log.pin()[0]);
		assertEquals("only read: the companion keeps its own", DEMONS, companion.get(LootLog.STORE_KEY));
	}

	/** The player is told once that their history came across, and not for a character with none. */
	@Test
	public void aCopyIsMentionedOnce()
	{
		CompanionHistory history = new CompanionHistory(own, companion);
		companion.set(LootLog.STORE_KEY, DEMONS);
		history.getScoped(TestStore.SCOPE, LootLog.STORE_KEY);
		assertTrue(history.takeCopied());
		assertFalse(history.takeCopied());

		TestStore empty = new TestStore();
		CompanionHistory none = new CompanionHistory(empty, new TestStore());
		none.getScoped(TestStore.SCOPE, LootLog.STORE_KEY);
		assertFalse(none.takeCopied());
	}

	/** Copied once: a kill after it is this plugin's, and the companion's later count is not read again. */
	@Test
	public void theCopyIsTheHistoryAndNotAMirror()
	{
		companion.set(LootLog.STORE_KEY, DEMONS);
		log.record(new ServerNpcLoot(game.npc("Abyssal demon"), Collections.singletonList(new ItemStack(995, 1))), null);
		log.flush();
		companion.set(LootLog.STORE_KEY, DEMONS.replace("500", "900"));

		log.reload();
		assertEquals(Integer.valueOf(501), kills("Abyssal demon"));
	}

	/** Forgetting the log empties it here, and the import does not hand it straight back. */
	@Test
	public void aClearedLogStaysCleared()
	{
		companion.set(LootLog.STORE_KEY, DEMONS);
		assertTrue(log.hasLog());

		log.clear();
		log.reload();
		assertNull(kills("Abyssal demon"));
		assertNull(own.get(LootLog.STORE_KEY));
	}

	/** A character the companion never saw is looked for once, and starts empty. */
	@Test
	public void aCharacterTheCompanionNeverSawStartsEmpty()
	{
		assertNull(kills("Abyssal demon"));
		assertEquals("true", own.get(CompanionHistory.IMPORTED_KEY));
		companion.set(LootLog.STORE_KEY, DEMONS);
		log.reload();
		assertNull("looked for once, at the first load", kills("Abyssal demon"));
	}
}
