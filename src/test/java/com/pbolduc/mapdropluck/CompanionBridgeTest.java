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
import com.google.gson.JsonObject;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import net.runelite.api.WorldType;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.PluginMessage;
import net.runelite.client.events.ServerNpcLoot;
import net.runelite.client.game.ItemStack;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

/**
 * The hand-off to the companion, as the companion hears it: through RuneLite's own event bus, with
 * nothing built until it says hello and the totals in the shape its wire already has.
 */
public class CompanionBridgeTest
{
	private final TestGame game = new TestGame();
	private final LootLog log = new LootLog(game.client(), new TestStore(), new Gson(), LootLog.NotableItems.NONE);
	private final EventBus eventBus = new EventBus();
	private final CompanionBridge bridge = new CompanionBridge(eventBus, log, new Gson());
	/** What a companion listening on the bus would have heard from this plugin. */
	private final List<PluginMessage> heard = new ArrayList<>();

	public CompanionBridgeTest()
	{
		game.login("Example", 444, 3222, 3218, 0);
		eventBus.register(this);
	}

	@Subscribe
	public void onPluginMessage(PluginMessage message)
	{
		if (CompanionBridge.NAMESPACE.equals(message.getNamespace()))
		{
			heard.add(message);
		}
	}

	/** As the plugin hands it on: its own subscription passes every message to the bridge. */
	private void companionSays(String name)
	{
		bridge.onPluginMessage(new PluginMessage(CompanionBridge.COMPANION, name));
	}

	private void kill(String npc)
	{
		log.record(new ServerNpcLoot(game.npc(npc), Collections.singletonList(new ItemStack(995, 1))), null);
	}

	private List<PluginMessage> loot()
	{
		List<PluginMessage> out = new ArrayList<>();
		heard.stream().filter(m -> CompanionBridge.LOOT.equals(m.getName())).forEach(out::add);
		return out;
	}

	@Test
	public void pinsAndClearsReachAListenerWithoutWaitingForTheHeartbeat()
	{
		kill("Abyssal demon");
		companionSays(CompanionBridge.HELLO);
		bridge.tick(1);
		log.pin("Abyssal demon", "Abyssal whip");
		bridge.tick(2);
		assertEquals(2, loot().size());
		assertTrue(loot().get(1).getData().get("withPets").toString().contains("Abyssal whip"));
		log.clear();
		bridge.tick(3);
		assertEquals(3, loot().size());
		assertNull(loot().get(2).getData().get("withPets"));
	}

	@Test
	public void changingToAWorldThatDoesNotCountClearsTheReadingOnTheNextTick()
	{
		kill("Abyssal demon");
		companionSays(CompanionBridge.HELLO);
		bridge.tick(1);
		game.worldTypes(EnumSet.of(WorldType.MEMBERS, WorldType.SEASONAL));
		log.onTick(2, 0, 0);
		bridge.tick(2);
		assertEquals(2, loot().size());
		assertNull(loot().get(1).getData().get("withPets"));
		assertNull(loot().get(1).getData().get("withoutPets"));
		game.worldTypes(EnumSet.of(WorldType.MEMBERS));
		log.onTick(3, 0, 0);
		bridge.tick(3);
		assertEquals(3, loot().size());
		assertTrue(loot().get(2).getData().get("withoutPets").toString().contains("Abyssal demon"));
	}

	/** A player without the companion pays nothing: no hello, nothing built. */
	@Test
	public void nothingIsBuiltUntilTheCompanionSaysHello()
	{
		bridge.start();
		kill("Abyssal demon");
		bridge.tick(1);
		assertEquals("only the start-up question", 1, heard.size());
		assertEquals(CompanionBridge.READY, heard.get(0).getName());
		assertFalse(bridge.companionListens());
	}

	@Test
	public void theTotalsGoInTheCompanionsShape()
	{
		kill("Abyssal demon");
		companionSays(CompanionBridge.HELLO);
		bridge.tick(1);

		assertEquals(1, loot().size());
		Map<String, Object> data = loot().get(0).getData();
		assertEquals(CompanionBridge.VERSION, data.get("version"));
		assertTrue(data.get("builtAtMs") instanceof Long);
		JsonObject loot = new Gson().fromJson((String) data.get("withPets"), JsonObject.class);
		JsonObject npc = loot.getAsJsonArray("npcs").get(0).getAsJsonObject();
		assertEquals("Abyssal demon", npc.get("npc").getAsString());
		assertEquals(1, npc.get("kills").getAsInt());
		assertTrue(npc.has("ratedKey"));
		assertTrue(npc.has("dropsComplete"));
		assertTrue(data.get("withoutPets") instanceof String);
	}

	/** Again on a change, and otherwise at the companion's own heartbeat, never every tick. */
	@Test
	public void theTotalsGoOnAChangeAndAtTheHeartbeat()
	{
		kill("Abyssal demon");
		companionSays(CompanionBridge.HELLO);
		bridge.tick(1);
		bridge.tick(2);
		assertEquals("nothing changed", 1, loot().size());
		kill("Abyssal demon");
		bridge.tick(3);
		assertEquals("a kill", 2, loot().size());
		bridge.tick(3 + CompanionBridge.EVERY_TICKS - 1);
		assertEquals(2, loot().size());
		bridge.tick(3 + CompanionBridge.EVERY_TICKS);
		assertEquals("the ages still move", 3, loot().size());
	}

	/** With nothing counted there is nothing to send, and the companion sends no loot either. */
	@Test
	public void anEmptyLogSendsNoTotals()
	{
		companionSays(CompanionBridge.HELLO);
		bridge.tick(1);
		Map<String, Object> data = loot().get(0).getData();
		assertNull(data.get("withPets"));
		assertNull(data.get("withoutPets"));
	}

	/** Pets go only where the companion's player shares them, so both are built and the companion picks. */
	@Test
	public void aPetIsOnlyInTheTotalsThatCarryPets()
	{
		game.nameItem(13247, "Hellpuppy");
		kill("Cerberus");
		log.onPetMessage(game.client().getTickCount());
		log.pin("Cerberus", "Hellpuppy");
		companionSays(CompanionBridge.HELLO);
		bridge.tick(1);
		Map<String, Object> data = loot().get(0).getData();
		assertTrue(((String) data.get("withPets")).contains("Hellpuppy"));
		assertFalse(((String) data.get("withoutPets")).contains("Hellpuppy"));
		assertNull(new Gson().fromJson((String) data.get("withoutPets"), JsonObject.class).get("pinned"));
		assertEquals("Hellpuppy", log.pin()[1]);
	}

	/** The same payload drives Companion's consent test and its map story. Fix the clock, not the JSON. */
	@Test
	public void theMapAndCompanionReadTheRealBridge() throws Exception
	{
		game.nameItem(995, "Coins");
		log.clock(() -> 950);
		game.nameItem(4151, "Abyssal whip");
		game.nameItem(13247, "Hellpuppy");
		List<LootLog.Notable> notable = log.record(new ServerNpcLoot(game.npc("Abyssal demon"),
			Collections.singletonList(new ItemStack(4151, 1))), null);
		assertEquals("Abyssal whip", notable.get(0).item);
		log.clock(() -> 980);
		kill("Cerberus");
		log.onPetMessage(game.client().getTickCount());
		log.pin("Abyssal demon", "Abyssal whip");
		log.clock(() -> 1000);
		Map<String, Object> reading = bridge.message(1000);
		Gson gson = new Gson();
		JsonObject pair = new JsonObject();
		for (String kind : List.of("withPets", "withoutPets"))
		{
			pair.add(kind, gson.fromJson((String) reading.get(kind), JsonObject.class));
		}
		assertEquals(Boolean.TRUE, reading.get("filteredPins"));
		assertEquals(gson.fromJson(Files.readString(Path.of("src/test/resources/contract/bridge.json")), JsonObject.class), pair);
	}

	@Test
	public void aCompanionThatStopsIsNotBuiltFor()
	{
		kill("Abyssal demon");
		companionSays(CompanionBridge.HELLO);
		companionSays(CompanionBridge.BYE);
		bridge.tick(1);
		assertTrue(loot().isEmpty());
		assertFalse(bridge.companionListens());
	}

	/** Another plugin's hello is its own business. */
	@Test
	public void onlyTheCompanionsHelloCounts()
	{
		bridge.onPluginMessage(new PluginMessage("someotherplugin", CompanionBridge.HELLO));
		assertFalse(bridge.companionListens());
	}
}
