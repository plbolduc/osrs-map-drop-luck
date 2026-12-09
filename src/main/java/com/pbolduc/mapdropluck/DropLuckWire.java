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

import java.util.List;

/**
 * The kill log's totals in the shape OSRS Map Companion sends them to osrs-map.com.
 *
 * <p>This plugin sends nothing anywhere. These classes exist because a player who also runs the
 * companion, and has chosen to share their loot there, should see the same Drop luck on the map that
 * they see in this sidebar; {@link CompanionBridge} hands these totals to the companion inside the
 * client, and the companion decides whether they leave the machine. So the field names are the
 * map's wire format, owned by the companion's {@code CompanionSnapshot}, and a rename here is a
 * rename there: change them only together.
 *
 * <p>Every monster is tracked; a monster with no supported rate carries its kills and the
 * collection items actually seen, and the map gives it no odds. These counts are never backfilled
 * or called lifetime game KC, and a newly catalogued item does not inherit earlier kills as dry
 * evidence.
 */
final class DropLuckWire
{
	/**
	 * The most monsters the map takes, in {@link LootLog#snapshot}'s order. One more row than this
	 * tells the companion the list was cut, which is all it needs to say so; a long log has hundreds.
	 */
	static final int MAX_NPCS = 40;
	/**
	 * The most drops the companion keeps per monster. Every rated table must fit under it with room
	 * for collection rows, or an honest log is cut and its absent rated rows read as unknowns on the
	 * map; LootLogRatesTest holds the bundled table to it.
	 */
	static final int MAX_DROPS = 32;

	private DropLuckWire()
	{
	}

	static class Loot
	{
		List<Npc> npcs;
		/** The monster being killed now, when the last kill was recent. Absent between grinds. */
		String current;
		/**
		 * Whether {@link #current} is the slayer task: true only where the task's own counter was
		 * seen to fall with one of its kills. Absent is unknown, never "no".
		 */
		Boolean currentOnTask;
		/** The drop the player pinned in the sidebar, so the map can show the same one. */
		Pin pinned;
	}

	static class Pin
	{
		String npc;
		String item;
	}

	static class Npc
	{
		String npc;
		int kills;
		/**
		 * How long ago it was last killed, when the totals were built. The companion adds the time
		 * since {@link CompanionBridge} handed them over, so the age it sends is the age when it sends.
		 */
		Long lastKillMsAgo;
		/** Which rated drops this plugin watches for it; see {@code LootLog.ratedKey}. Absent with none. */
		String ratedKey;
		List<Drop> drops;
		/**
		 * True only while every rated item history is present. A collection row may be cut under it,
		 * since nothing reads that row's absence as "never dropped".
		 */
		Boolean dropsComplete;
	}

	static class Drop
	{
		/**
		 * True when no rate prices this row. The companion's size trimmer cuts these rows first and
		 * keeps {@link Npc#dropsComplete} true while it cut only those, so it travels to the companion;
		 * the companion does not pass it on to the map.
		 */
		boolean collection;
		String item;
		int obtained;
		/** The kill count when it last fell. Null means never, which is a different thing from zero. */
		Integer killsAtLast;
		/** First observed opportunity for this item's current history, not an assumed install date. */
		Integer trackedSinceKill;
		/**
		 * For a drop with a better rate under a condition — on a slayer task, with a diary — how many
		 * kills since its last reset, and since its watching began, were under it. Absent for a drop
		 * with one rate. The map prices the wait by both rates from these.
		 */
		Integer boostedSinceLast;
		Integer boostedWatched;
		/**
		 * Of the same two windows, the kills shared with other players and the player's share of
		 * them, to the thousandth. Sent only where there were any; absent means every kill was the
		 * player's own.
		 */
		Integer sharedSinceLast;
		Double shareSinceLast;
		Integer sharedWatched;
		Double shareWatched;
		/**
		 * On a unique row watched for longer than its monster's newest unique row, how many of
		 * {@link #obtained} had fallen when that newest row's watching began. Any unique is priced over
		 * the kills since, and this counts an older row's drops inside them. Absent where nobody kept it.
		 */
		Integer obtainedAtWindow;
	}
}
