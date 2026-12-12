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
import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.events.PluginMessage;

/**
 * Hands the kill log's totals to OSRS Map Companion, inside the client, so osrs-map.com can show
 * them.
 *
 * <p>This plugin sends nothing over the network. Drop luck began inside the companion, and the map
 * shows a player's luck to their group from what the companion sends; with the log moved here, the
 * companion has nothing to send unless something hands it the totals. RuneLite's
 * {@link PluginMessage} is that hand-off: an event on the client's own event bus, which only other
 * plugins in the same client can hear. The companion then applies its own sharing settings, as it
 * always did, and is the only one of the two that talks to a server.
 *
 * <p>Nothing is built until the companion says it is listening ({@link #HELLO}), so a player without
 * it pays nothing. This plugin says {@link #READY} when it starts, and a companion already running
 * answers with its hello; one that starts later says hello on its own. A companion old enough to
 * keep its own log never says hello, and is left alone.
 *
 * <p>The message carries the totals twice, with pet rows and without, as JSON in the companion's wire
 * shape ({@link DropLuckWire}). Which one goes out is the companion's sharing choice, not this
 * plugin's, and building both here keeps that choice entirely on its side. JSON rather than objects,
 * because each plugin has its own class loader and a class of this plugin's means nothing to the
 * companion's code. {@code docs/companion-bridge.md} is the contract both sides keep.
 */
@Singleton
final class CompanionBridge
{
	/** This plugin's messages. */
	static final String NAMESPACE = "mapdropluck";
	/** The totals: {@link #message}'s map. */
	static final String LOOT = "loot";
	/** Posted at startup, asking a running companion to say whether it listens. */
	static final String READY = "ready";
	/** The companion's messages. */
	static final String COMPANION = "mapcompanion";
	/** The companion takes its loot from here, and keeps no log of its own. */
	static final String HELLO = "hello";
	/** The companion has stopped; nothing more is built for it. */
	static final String BYE = "bye";
	/** Bumped only for a change an older companion would misread; adding a key is not one. */
	static final int VERSION = 1;
	/**
	 * Ten game ticks, six seconds: the companion's own heartbeat when nothing changes. Nothing
	 * changing still moves the ages and "being killed now", so the totals go again at that pace.
	 */
	static final int EVERY_TICKS = 10;

	private final EventBus eventBus;
	private final LootLog log;
	private final Gson gson;

	/** Set by the companion's hello on whichever thread posted it; read on the client thread. */
	private volatile boolean listening;
	/** A hello can arrive between ticks. The revision itself is read only on the client thread. */
	private volatile boolean changed = true;
	private long sentRevision;
	private int sentTick = Integer.MIN_VALUE / 2;

	@Inject
	CompanionBridge(EventBus eventBus, LootLog log, Gson gson)
	{
		this.eventBus = eventBus;
		this.log = log;
		this.gson = gson;
	}

	/** Ask a companion that is already running to say whether it listens. */
	void start()
	{
		eventBus.post(new PluginMessage(NAMESPACE, READY));
	}

	void stop()
	{
		listening = false;
	}

	/** The companion's messages; anything else on the bus is another plugin's business. */
	void onPluginMessage(PluginMessage message)
	{
		if (!COMPANION.equals(message.getNamespace()))
		{
			return;
		}
		if (HELLO.equals(message.getName()))
		{
			listening = true;
			changed = true;
		}
		else if (BYE.equals(message.getName()))
		{
			listening = false;
		}
	}

	/** Whether a companion has said it takes its loot from here, and so keeps no log of its own. */
	boolean companionListens()
	{
		return listening;
	}

	/** Ask for a fresh reading on the first tick of the new character. */
	void changed()
	{
		changed = true;
	}

	/** Client thread, once a tick: the totals, when there is a listener and something to say. */
	void tick(int tick)
	{
		if (!listening)
		{
			return;
		}
		long revision = log.revision();
		if (!changed && sentRevision == revision && tick - sentTick < EVERY_TICKS)
		{
			return;
		}
		changed = false;
		sentRevision = revision;
		sentTick = tick;
		eventBus.post(new PluginMessage(NAMESPACE, LOOT, message(System.currentTimeMillis())));
	}

	/**
	 * What the companion is handed. {@code builtAtMs} lets it age {@code lastKillMsAgo} to the moment
	 * it sends. An absent pair means there is nothing to send: no kills yet, no character, or a world
	 * the log does not count; the companion then sends no loot, as it did with its own log empty.
	 */
	Map<String, Object> message(long nowMs)
	{
		Map<String, Object> data = new HashMap<>();
		data.put("version", VERSION);
		data.put("filteredPins", true);
		data.put("builtAtMs", nowMs);
		String withPets = json(log.snapshot(true));
		if (withPets != null)
		{
			data.put("withPets", withPets);
			data.put("withoutPets", json(log.snapshot(false)));
		}
		return data;
	}

	@Nullable
	private String json(@Nullable DropLuckWire.Loot loot)
	{
		return loot == null ? null : gson.toJson(loot);
	}
}
