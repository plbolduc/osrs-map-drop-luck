# How Gauntlet / Corrupted Gauntlet and Grotesque Guardians loot reaches a RuneLite plugin

Researched 2026-12-09. Everything below is read from source, history, issues or the wiki; where the
evidence stops, it says so. Short quotes are verbatim.

Pinned revisions used:

- runelite/runelite master `6402791f22aefd575b4534f4fe6452700cef4714`
- pajlads/DinkPlugin master `580dbe6e37854b64fd4386fde3790b0611ff1315`
- joelhalen/droptracker-plugin `26396c5cc9279c37e9302c175e05fefbec023a4f`
- TheStonedTurtle/Loot-Logger `c9639e75cdec5fc20d28aef9c31b0b20feca6530`
- MRobertEvers/oldschool-clientc `59db3571a305febc480de82f9e124be432616408` (RSProx transcript analysis)
- OSRS Wiki revisions: Reward Chest (The Gauntlet) 15372255, The Gauntlet 15401270, Grotesque Guardians 15413265,
  Dawn 15422957, Dusk 15352439, Crystalline Hunllef 15373456, Corrupted Hunllef 15404193

---

## How the pipeline works today (background, re-verified)

- `LootManager.onScriptPreFired` reads `LOOTTRACKER_ADD_LOOT` args `[1]` npc id, `[2]` event id, `[3]` item, `[4]` qty,
  resolves the name with `client.getNpcDefinition(npcId)`, and posts `ServerNpcLoot(scriptNpc, scriptItems)`.
  https://github.com/runelite/runelite/blob/6402791f22aefd575b4534f4fe6452700cef4714/runelite-client/src/main/java/net/runelite/client/game/LootManager.java#L282-L317
  > `eventBus.post(new ServerNpcLoot(scriptNpc, scriptItems));`
- `ServerNpcLoot` is documented as "NPC loot received from the in-game loot tracker."
  (runelite-client/src/main/java/net/runelite/client/events/ServerNpcLoot.java). It is posted by `LootManager`, a core
  service, so it arrives whether or not RuneLite's Loot Tracker plugin is on.
- `LootTrackerPlugin.onServerNpcLoot` turns it into `addLoot(name, combat, LootRecordType.NPC, ...)`, which posts
  `LootReceived(name, combatLevel, type, ...)`. So `LootReceived` exists **only if the Loot Tracker plugin is enabled**.
  https://github.com/runelite/runelite/blob/6402791f22aefd575b4534f4fe6452700cef4714/runelite-client/src/main/java/net/runelite/client/plugins/loottracker/LootTrackerPlugin.java#L778-L797
  > `addLoot(name, combat, LootRecordType.NPC, buildNpcMetadata(npc), items);`
- `LootTrackerPlugin` no longer subscribes to `NpcLootReceived` at all (grep finds no handler). `NpcLootReceived` is still
  posted by `LootManager` from ground-item spawns at a dying/despawning NPC (`processNpcLoot`, L341-L348).
- Commit 420eabc733 (Adam, 2025-05-08) "loottracker: use loottracker_add_loot script event for tracking npc loot"
  introduced this. https://github.com/runelite/runelite/commit/420eabc733baae87876466e4b0ec3e3e64f5669f
- Commit 936f72b7d4 (2025-06-02): one event can mix NPC sources, so LootManager will "Use the last npc which has a name
  as the source." https://github.com/runelite/runelite/commit/936f72b7d48ef6ff50407833ef56a9f7c35b9277

---

## 1. Gauntlet reward chest: which event, which name

**Answer:** opening the chest makes the server run the loot-tracker clientscript, so the plugin gets
**`ServerNpcLoot`** whose `NPCComposition` is the Hunllef's death form: **"Crystalline Hunllef"** (normal, combat 674)
or **"Corrupted Hunllef"** (corrupted, combat 894). If Loot Tracker is on, that becomes **`LootReceived` with type
`NPC`** and the same name. **No `NpcLootReceived`** is fired: the loot goes from the chest into the inventory, and no
NPC dies on the player's scene. Since May 2025 RuneLite no longer emits "The Gauntlet". Saved loot-tracker history from
before then still uses that `EVENT` name.

Evidence:

1. **RuneLite removed its own Gauntlet handling when server loot arrived.** Commit 6f05eb5ac1, "loottracker: remove the
   gauntlet" (2025-05-15, a week after 420eabc733), deletes the chest mapping:
   https://github.com/runelite/runelite/commit/6f05eb5ac149d2b7062db085529ce209ef442cd2
   > `-		put(12127, "The Gauntlet").`
   Before that, e852ba8194 (2020) had keyed it as a chest event on region 12127:
   https://github.com/runelite/runelite/commit/e852ba819434cb1075226854473cc14d37d65b53
   Current `LootTrackerPlugin.java` contains no "gauntlet", "hunllef" or "corrupt" anywhere.

2. **Dink issue #744 documents the name change.** A player who reset their tracker reports:
   https://github.com/pajlads/DinkPlugin/issues/744
   > "Corrupted Hunllef" only recently became something that was tracked
   Dink's maintainer (iProdigy) traced it to 6f05eb5ac1, "which effectively changed the loot type from `EVENT` to `NPC`".

3. **Dink's fix (PR #746, merged 2025-06-07) keys on the NPC names.** https://github.com/pajlads/DinkPlugin/pull/746
   The maintainer's review comment says "you'd also want `Crystalline Hunllef` for normal gauntlet".
   Current code:
   https://github.com/pajlads/DinkPlugin/blob/580dbe6e37854b64fd4386fde3790b0611ff1315/src/main/java/dinkplugin/util/KillCountService.java#L49-L50
   > `GAUNTLET_BOSS = "Crystalline Hunllef", THE_GAUNTLET = "The Gauntlet";`
   > `CG_NAME = "Corrupted Gauntlet", CG_BOSS = "Corrupted Hunllef";`
   L62-L67: `SPECIAL_LOOT_NPC_NAMES` includes `GAUNTLET_BOSS, CG_BOSS`. The comment at L112 says these arrive as
   `LootReceived` "rather than NpcLootReceived".
   LootNotifier handles them in `onLootReceived` with `lootReceived.getType() == LootRecordType.NPC` (around L187-L191).

4. **Dink test fixtures** (what Dink expects RuneLite to send):
   https://github.com/pajlads/DinkPlugin/blob/580dbe6e37854b64fd4386fde3790b0611ff1315/src/test/java/dinkplugin/notifiers/LootNotifierTest.java#L712-L760
   > `plugin.onLootReceived(new LootReceived(source, 674, LootRecordType.NPC, items, 1, null));`  (source "Crystalline Hunllef")
   > `plugin.onLootReceived(new LootReceived(source, 894, LootRecordType.NPC, items, 1, null));`  (source "Corrupted Hunllef")
   The combat levels match the wiki infoboxes: Crystalline Hunllef `|combat = 674`, Corrupted Hunllef `|combat = 894`.

5. **DropTracker plugin**, commit 00bdadbfe0 (2026-02-07) "Implement proper handling of loot events from gauntlet chest
   (processed through onlootreceived)":
   https://github.com/joelhalen/droptracker-plugin/commit/00bdadbfe0f08e94d2fab6486aba408941fd8bd1
   > `if(npcName.equals("Corrupted Hunllef")) {`
   Current NpcUtilities maps `"Corrupted Hunllef"` to "The Corrupted Gauntlet" and `"Crystalline Hunllef"` to "The Gauntlet":
   https://github.com/joelhalen/droptracker-plugin/blob/26396c5cc9279c37e9302c175e05fefbec023a4f/src/main/java/io/droptracker/util/NpcUtilities.java#L157-L162

6. **Loot-Logger** names its tabs after the NPCs, with the old event name kept as an alias:
   https://github.com/TheStonedTurtle/Loot-Logger/blob/c9639e75cdec5fc20d28aef9c31b0b20feca6530/src/main/java/thestonedturtle/lootlogger/data/BossTab.java#L117-L118
   > `THE_GAUNTLET("Crystalline Hunllef", ItemID.GAUNTLETPET, "Other", LootRecordType.EVENT, "The Gauntlet"),`
   > `CORRUPTED_GAUNTLET("Corrupted Hunllef", ItemID.GAUNTLETPET_CORRUPT, "Other", LootRecordType.EVENT),`
   Its declared type is still `EVENT`, which is now wrong; that plugin is not evidence for the type.

7. **Wire capture (RSProx transcripts, seasonal worlds only).** The chest-open tick, as described in a third-party
   analysis of recordings of Jagex's server:
   https://github.com/MRobertEvers/oldschool-clientc/blob/59db3571a305febc480de82f9e124be432616408/docs/rsprox-analysis/gauntlet/README.md#L103-L108
   > `clientscript 7192 (loot tracker) per item, with npc `crystal_hunllef_death`.`
   In RuneLite gameval, `CRYSTAL_HUNLLEF_DEATH = 9024` is "Crystalline Hunllef" and
   `CRYSTAL_HUNLLEF_DEATH_HM = 9038` is "Corrupted Hunllef" (NpcID.java L40756-L40759 and L40822-L40825 at the pinned SHA).
   The two recorded chest openings (session 3268 [1448], [2503]) appear to be normal-mode chests. **No corrupted chest
   opening was recorded**, so the `_hm` id for the corrupted chest is inferred from items 2-4, not seen on the wire.

Confidence: **high** for `ServerNpcLoot` → `LootReceived(NPC)` named "Crystalline Hunllef" / "Corrupted Hunllef": two
independent plugins rely on it, a user reported the corrupted name, and a wire capture shows the normal one. **High** that no
`NpcLootReceived` fires: Dink says so in code, and nothing in LootManager could produce one from a chest. **Not found**:
any RuneLite test fixture or upstream RuneLite issue showing a Gauntlet loot record.

Caveat (from the wiki chest page): "If you have a space free and you receive multiple items, the extra items will be
dropped on the ground." Whether the loot-tracker script still reports those items was not found. Presumably it does, since
the script fires per item awarded and not per item placed.

---

## 2. Normal vs corrupted: is the event enough, and is GAUNTLET_CORRUPTED still set?

**Answer:** **the event alone is enough**. The NPC name, its id (9024 vs 9038) and its combat level (674 vs 894) all
differ, and Dink and DropTracker both split the two modes on the name alone. The varbit is not needed.

Whether `GAUNTLET_CORRUPTED` (9292) is still set when the chest is opened: **not established**. The only evidence is
indirect:

- The varbit is set on entry: "E+3: `gauntlet_corrupted` (CG), `gauntlet_start` = the start room" (MRE README L120).
- The completion sequence lists what the server resets at K+7: "`player_in_gauntlet` 0, `holding_inventory_location` 0,
  ... `gauntlet_boss_started` 0". `gauntlet_corrupted` is **not** in that list (README L325-L327). At the chest (L+3) only
  "`gauntlet_reward_available` 0" is listed (L107).
- So it was **probably not cleared** before the chest opens, but no recording shows its value at chest time for a
  corrupted run. RuneLite core never reads it for loot. The only public plugin found that reads it is
  MaeveMcT/combat-replay's `GauntletSignalDiagnostics`, which just logs it (`signals.put(VarbitID.GAUNTLET_CORRUPTED, ...)`)
  and records no finding.
- Region cannot tell the modes apart at the chest either: the chest is in the shared lobby, region 12127. RuneLite's
  Discord plugin splits CG only by its instance region 7768
  (https://github.com/runelite/runelite/commit/95f481a5ca55cb5f74095b94e9ec390024b10166).
- Before May 2025 Dink told the modes apart using the chat line "Your Corrupted Gauntlet completion count is: N"
  (PR #470, https://github.com/pajlads/DinkPlugin/pull/470). That line is still sent ("CG: Your Corrupted Gauntlet
  completion count is: ...", MRE README L320-L322) and is a usable fallback.

Confidence: **high** that the name is enough. **Low** on the varbit's value at reward time.

---

## 3. Grotesque Guardians: Dusk or Dawn?

**Answer:** **"Dusk."** The guardians' loot is Dusk's. Unlike the Gauntlet, a plugin can receive **two** events per kill:

- `ServerNpcLoot` / `LootReceived(NPC)` named "Dusk", from the server's loot-tracker script, and
- `NpcLootReceived` for the Dusk NPC, from LootManager's ground-item path. `onNpcDespawned` special-cases
  `GARGBOSS_DUSK_PHASE4` (7888) and `GARGBOSS_DUSK_DEATH` (7889), because these "die with >0 hp, so we just look for
  coincident item spawn with despawn" (LootManager.java L105-L151).

Evidence:

1. **Wiki, Dawn:** "Dawn does not give anything upon defeat; instead, Dusk does this."
   https://oldschool.runescape.wiki/w/Dawn?oldid=15422957
2. **DropTracker telemetry**, commit 5a7dbf8466 (2026-07-23):
   https://github.com/joelhalen/droptracker-plugin/commit/5a7dbf846625adeabe09c40ce0fb5be157e456c8
   > (e.g. NpcLootReceived as 'Dusk' AND a remapped LootReceived as 'Grotesque Guardians')
   The same message says Grotesque Guardians was "~99% of the duplicate drop rows (18.6k groups across 143 players in
   14d)". That is production evidence that both events fire, with the same items, for one kill.
   `SPECIAL_NPC_NAMES` includes `"Dusk"` (NpcUtilities.java L34-L35). `canonicalizeSpecialSource` maps
   `case "Dusk": return "Grotesque Guardians";` (L157-L158).
3. **Loot-Logger** aliases the boss tab to Dusk:
   https://github.com/TheStonedTurtle/Loot-Logger/blob/c9639e75cdec5fc20d28aef9c31b0b20feca6530/src/main/java/thestonedturtle/lootlogger/data/BossTab.java#L94
   > `GROTESQUE_GUARDIANS("Grotesque Guardians", ItemID.DAWNPET, "Slayer", LootRecordType.NPC, "Dusk"),`
4. Historical: runelite/runelite#4699 (2018) "Loot Tracker doesnt show every drop at Grotesque Guardians" was debugged
   on Dusk's ids: "He starts at 7888, during his death animation he turns into 7889."
   https://github.com/runelite/runelite/issues/4699

Confidence: **high** for "Dusk". The double-event behaviour is **high** too (production data). **Not found**: a RuneLite
test fixture or a shared loot-tracker record that literally shows "Dusk" on the server-loot path, and a public plugin
keyed on "Dawn" for loot. Huntmaster's `BossNpcAliases` accepts either name, but that is for kill matching, not loot.

Practical consequence: a counter should take **one** source per kill. Use `ServerNpcLoot` and ignore
`NpcLootReceived` for Dusk, or dedupe as DropTracker does. Otherwise every Guardians kill counts twice.

---

## 4. Unique rates (OSRS Wiki, re-checked 2026-12-09)

### The Gauntlet: Reward Chest (The Gauntlet), regular table (rev 15372255)
https://oldschool.runescape.wiki/w/Reward_Chest_(The_Gauntlet)?oldid=15372255

| Item | Rarity cell |
| --- | --- |
| Crystal weapon seed | `rarity=1/120` |
| Crystal armour seed | `rarity=1/120` |
| Enhanced crystal weapon seed | `rarity=1/2000` |
| Youngllef | `rarity=1/2000` |
| Elite clue | `rarity=1/25` |
| Crystal shard | `quantity=5-9|rarity=Always` |

The source is Mod Lenny's tweet of 25 October 2019. The page says "Each item on the tertiary tables is rolled
independently", so these are one roll each per chest, not per main-table roll.

### Corrupted Gauntlet: same page, corrupted table
(`Corrupted_Gauntlet` is a redirect to `The_Gauntlet#Corrupted_Gauntlet`.)

| Item | Rarity cell |
| --- | --- |
| Crystal weapon seed | `rarity=1/50` |
| Crystal armour seed | `rarity=1/50` |
| Enhanced crystal weapon seed | `rarity=1/400` |
| Youngllef | `rarity=1/800` |
| Elite clue | `rarity=1/20` |
| Gauntlet cape | `rarity=Always` (only "if the player does not already have a Gauntlet cape") |
| Crystal shard | `quantity=7-12|rarity=Always` |

The Gauntlet page (rev 15401270) repeats the same cells in "Unique Rewards (Normal Mode)" and "(Corrupted Mode)". The
22 July 2026 update changed preparation (demi-bosses, shard costs), not the chest rates.

### Grotesque Guardians (rev 15413265)
https://oldschool.runescape.wiki/w/Grotesque_Guardians?oldid=15413265

| Item | Rarity cell |
| --- | --- |
| Granite maul | `rarity=1/250|rolls=2` |
| Granite gloves | `rarity=1/500|rolls=2` |
| Granite ring | `rarity=1/500|rolls=2` |
| Granite hammer | `rarity=1/750|rolls=2` |
| Black tourmaline core | `rarity=1/1000|rolls=2` |
| Jar of Stone | `rarity=1/5000` (single roll) |
| Noon (pet) | `rarity=1/3000` |
| Elite clue | `rarity=1/230` |

Source: Mod Ash, 11 January 2018: "You get 2 rolls on the loot list, each with 1 / 1k for the core". The page adds:
"The chance of getting any unique from the Grotesque Guardians is 1/48", a figure that includes the granite maul.
The `rolls=2` rows are per roll, so a kill has two chances at each.
