# Pricing luck on Wintertodt, Tempoross and Guardians of the Rift uniques

Researched 2026-12-09. Read-only. Sources pinned:

- RuneLite master `6402791f22aefd575b4534f4fe6452700cef4714`
  - `LTP` = https://github.com/runelite/runelite/blob/6402791f22aefd575b4534f4fe6452700cef4714/runelite-client/src/main/java/net/runelite/client/plugins/loottracker/LootTrackerPlugin.java
  - `LTPT` = https://github.com/runelite/runelite/blob/6402791f22aefd575b4534f4fe6452700cef4714/runelite-client/src/test/java/net/runelite/client/plugins/loottracker/LootTrackerPluginTest.java
- OSRS Wiki revisions (revid is the permalink: `https://oldschool.runescape.wiki/w/?oldid=<revid>`):
  Reward Cart 15388221, Wintertodt 15423746, Supply crate (discontinued) 15387697, Extra supply crate 15317787, Phoenix 15352736,
  Tempoross 15424375, Reward pool 15208420, Template:Reward pool/Rewards unique 15310837,
  Rewards Guardian 15394896, Guardians of the Rift 15419130, Abyssal protector 15375083.
- Joshua-F/osrs-dumps `3744a6e25912a2802d3f98cbe1caecac66aa4687` (`config/dump.varbit`) for varbit bit layouts.

---

## Bottom line

| Source | Unit of one unique roll | One `LootReceived` = one roll? | Exact count available from |
| --- | --- | --- | --- |
| Wintertodt (Reward cart) | one reward taken from the cart (one "Search") | **Only for Search.** Big-search = 5 rolls in one event with `amount == 1`. Pet-only search may produce no event (inferred). | `VarbitID.WINT_REWARD_POOL` decreasing (one per reward taken) |
| Tempoross (Reward pool) | one reward permit spent | **Only for Search.** Big-search = 5 rolls in one event with `amount == 1`. | `VarbitID.TEMPOROSS_REWARDPERMITS` decreasing |
| Guardians of the Rift (Rewards Guardian) | one search (1 elemental + 1 catalytic point, or 25 pearls) | **Only for Search.** Big-search = 5 rolls in one event. | **No reward-count varbit found.** `GOTR_REWARDS_PERM` is not a points/search counter. Count the `SPAM` "You found some loot:" lines instead. |

`Supply crate (Wintertodt)` and `Casket (Tempoross)` are not unique rolls for the pets and main uniques (details below). Neither is RuneLite's separate `Intricate pouch` opening.

---

## 1. Wiki: what one roll is, and the rates

### Wintertodt: Reward cart (since 9 Oct 2024)

- Unit. A finished game owes rewards, and the cart pays them one at a time. Reward Cart: *"Rewards are collected from the reward cart at a rate of 1 reward for every 3 ticks"*, and *"collect their rewards in batches of 5 per click with the "Big-search" option."*
- One reward is one pass down a fixed chain. Reward Cart: *"When the cart is searched, a drop will be rolled for until the roll results in a success"*. The pet roll comes first: *"If that roll is successful, they will receive the phoenix and the drop rolls end there."*
- Old crates were converted into searches. Wintertodt changes, 9 Oct 2024: *"Every previous crate and its number of searches will now be a search in the reward pile"*.
- Rates per reward, from the Reward Cart "Reward rolls" table (Roll / Successful roll / Effective rate):

| Roll | Item | Per-roll | Effective (after earlier failures) |
| --- | --- | --- | --- |
| 1 | Phoenix | 1/5,000 | 1/5,000 |
| 2 | Dragon axe | 1/10,000 | 1/10,000.2 |
| 3 | Tome of Fire | 1/1,000 | 1/1,000.3 |
| 4 | Warm gloves | 1/150 | 1/150.2 |
| 5 | Bruma torch | 1/150 | 1/151.2 |
| 6 | Pyromancer outfit (one piece) | 1/150 | 1/152.2 |
| 7 | Burnt page | 1/45 | 1/45.30 |

  - Pyromancer: *"The piece given is the piece the player has least of"*. A plugin should price the outfit as one 1/150 slot, not four slots at 1/150 each.
  - Gloves and torches: *"if the game's thinking of giving you gloves, and you already have 3+ pairs, it'll give you a magic seed instead"* (Mod Ash, quoted on the page).
  - Phoenix: *"fifteen times more common at 200 million Firemaking experience"* (Phoenix page; change dated 21 June 2023).
  - Source for these rates: the page cites the "Loot from 1,000 Wintertodt Supply Crates!" video, in which Mod Kieren and Mod Ronan list the rarities.
- Not unique rolls:
  - **Extra supply crate**, from trading uniques to Ignisia: *"players cannot receive these items from the exchanged crates, nor can they receive burnt pages or the Phoenix"*. Only the dragon axe (1/10000) is possible. It usually gives one roll, and a full pyromancer set gives five.
  - **Supply crate (discontinued)**, item 20703: *"Opening it will give players two rolls on the reward table"*, plus one per further 500 points, up to 28. These are leftover pre-2024 crates and do roll uniques.

### Tempoross: Reward pool

- Unit. Tempoross page: *"A permit allows one search of the reward pool"*. Reward pool page: *"up to 8,000 reward rolls can be stored"*, collected *"1 reward for every 3 ticks"*, and Big-search takes *"batches of 5 per click"*.
- Rates per permit (Template:Reward pool/Rewards unique, and the Tempoross page's "Unique rewards" table):

| Item | Rate per permit |
| --- | --- |
| Spirit flakes (32-64) | 1/4 (40/160) |
| Casket (Reward pool) | 1/20 (8/160) |
| Soaked page (5-9) | 149/8000 |
| Fish barrel | 1/400 (25 soaked pages if already owned) |
| Tackle box | 1/400 (25 soaked pages if already owned) |
| Big harpoonfish | 1/1600 |
| Tome of Water (empty) | 1/1600 |
| Dragon harpoon | 1/8000 |
| Tiny tempor | 1/8000, cited to Mod Zuko, 11 May 2021 |

- Fish sub-table: *"There is about a 45/80 chance to roll the fish sub-table."*
- Casket (Tempoross). Its contents (rune armour, jewellery and so on) include no Tempoross unique. A grep of the casket wikitext for tempor, harpoon, barrel, tackle, tome or soaked matched nothing in the drop lists. Opening a casket is therefore not a unique roll.

### Guardians of the Rift: Rewards Guardian

- Unit. *"One elemental and catalytic point are needed to search the Rewards Guardian."* There is also *"25 abyssal pearls can be consumed instead of points ... including uniques such as the pet."* Rewards come *"1 reward for every 3 ticks"*, and Big-search takes 5 per click.
- Each search makes three independent draws:
  1. A rare table, which is *"rolled separately from the main reward table"*.
  2. The main table.
  3. A tertiary pet roll.

| Item | Table | Rate per search |
| --- | --- | --- |
| Atlax's diary | rare | 1/20 (*"Only rolled if the player hasn't received one before"*) |
| Catalytic talisman | rare | 1/200 |
| Abyssal needle | rare | 1/300 (only until first) |
| Abyssal lantern | rare | 1/700 |
| Abyssal red / green / blue dye | rare | 1/1200 each (*"There is a 1/400 chance of receiving a dye"*) |
| Abyssal pearls (14-16) | main "Other" | 18/140, or 18/125 with all pouches or colossal pouch |
| Intricate pouch | main "Other" | 5/140 or 5/125 |
| Tarnished locket / Lost bag | via intricate pouch | 1/1120 / 1/1680, or 1/1000 / 1/1500 with pouches; only until first |
| Abyssal protector | tertiary | 1/4000 |

- The essence pouches (15/140 each, only ones not owned) change the main-table denominator from 140 to 125 once all pouches are owned. This does not affect the rare table or the pet.

---

## 2. RuneLite `LootTrackerPlugin`: when each event fires and what it carries

### Event names and triggers

Event names (LTP#L306-L332):
```java
private static final String WINTERTODT_SUPPLY_CRATE_EVENT = "Supply crate (Wintertodt)";
private static final String WINTERTODT_REWARD_CART_EVENT = "Reward cart (Wintertodt)";
private static final String TEMPOROSS_EVENT = "Reward pool (Tempoross)";
private static final String TEMPOROSS_CASKET_EVENT = "Casket (Tempoross)";
private static final String GUARDIANS_OF_THE_RIFT_EVENT = "Guardians of the Rift";
```

Reward cart, reward pool and Guardians of the Rift are all armed by a chat line, gated by region (LTP#L1252-L1268):
```java
if (regionID == TEMPOROSS_REGION && message.startsWith(TEMPOROSS_LOOT_STRING))
    onInvChange(collectInvItems(LootRecordType.EVENT, TEMPOROSS_EVENT, client.getBoostedSkillLevel(Skill.FISHING)));
if (regionID == GUARDIANS_OF_THE_RIFT_REGION && message.startsWith(GUARDIANS_OF_THE_RIFT_LOOT_STRING))
    onInvChange(collectInvItems(LootRecordType.EVENT, GUARDIANS_OF_THE_RIFT_EVENT, client.getBoostedSkillLevel(Skill.RUNECRAFT)));
if (regionID == WINTERTODT_REGION && message.contains(WINTERTODT_LOOT_STRING))
    onInvChange(collectInvItems(LootRecordType.EVENT, WINTERTODT_REWARD_CART_EVENT, client.getBoostedSkillLevel(Skill.FIREMAKING)));
```
- The loot string is `"You found some loot: "`. The regions are 12588 (Tempoross), 14484 (Guardians of the Rift) and 6461 (Wintertodt).
- Accepted chat types are `GAMEMESSAGE`, `SPAM` and `MESBOX` (LTP#L1030-L1034).
- Wintertodt uses `contains` because unique lines are coloured before the text. Commit 2a570c8f4b, "capture unique wintertodt rewards", has the test line `"<col=ef1020>You found some loot: 17 x Burnt page"`.

The two item-opening events are armed by a menu click, `Open` (LTP#L1409-L1419):
```java
case ItemID.WINT_REWARD_BOX:      // 20703 "Supply crate" (discontinued)
case ItemID.WINT_REROLL_BOX:      // 20791 "Extra supply crate"
    onInvChange(collectInvAndGroundItems(LootRecordType.EVENT, WINTERTODT_SUPPLY_CRATE_EVENT));
case ItemID.TEMPOROSS_REWARD_CASKET:
    onInvChange(collectInvAndGroundItems(LootRecordType.EVENT, TEMPOROSS_CASKET_EVENT));
```
The item ids are from gameval `ItemID`, where the javadoc names are "Supply crate" and "Extra supply crate". This makes `Supply crate (Wintertodt)` ambiguous: an old crate holds 2 to 28 unique-capable rolls, while an extra crate holds 1 or 5 rolls that can only give the dragon axe. The event does not say which was opened.

### What the event carries

The event is built from an inventory diff, not from the chat text. `onInvChange` snapshots the inventory and stores one callback, replacing any earlier one (LTP#L1643-L1648):
```java
inventoryId = inv;
inventorySnapshot = HashMultiset.create();
inventorySnapshotCb = cb;
inventoryTimeout = timeout * Constants.GAME_TICK_LENGTH / Constants.CLIENT_TICK_LENGTH;
```
- The next inventory change fires the callback with the diff, then `resetEvent()` (LTP#L1351-L1364).
- If nothing changes within `INVCHANGE_TIMEOUT = 10; // server ticks` (LTP#L138), the snapshot is dropped: `log.debug("Inventory snapshot: Loot timeout")` (LTP#L736).
- The event always has `amount` 1 (LTP#L694-L716):
  ```java
  addLoot(name, combatLevel, type, metadata, items, 1);
  ...
  eventBus.post(new LootReceived(name, combatLevel, type, items, amount, metadata));
  ```
- Its `metadata` is the boosted skill level: Firemaking, Fishing or Runecraft. Its `items` is the inventory diff, and for crates and caskets the ground items too.

---

## 3. Does one `LootReceived` equal one roll?

### Single Search: yes, one event per roll

RuneLite's tests post one chat line, then one inventory change, then expect one `addLoot`:
- Wintertodt: LTPT `testWintertodtRewardCart`, with `"You found some loot: 4,694 x Coins"`.
- Tempoross: LTPT#L405-L451, with `"You found some loot: 30 x Raw tuna"`.

A Tempoross unique arrives as a second line in the same tick, alongside the normal loot. PR #20034 (open) logs:
`Chat message type GAMEMESSAGE: You found some loot: <col=ef1020>5 x Soaked page</col>`.
Its author says: *"uniques other than spirit flakes and caskets ... are awarded as a "bonus" loot roll along with the regular loot."* Both lines arm the same callback, so a single search with a unique is still one event.

### Big-search: no, five rolls collapse into one event

RuneLite issue #19994 (open, 2026-03-21) is titled *"Loot Tracker Big-search for Tempoross Reward Pool miscount"*. It says the tracker *"should increment loot tracker by 5 but only increments by 1"*.

The diagnosis comes from contributor BBeeaarr in the same issue:
> "Each chat message overwrites `inventorySnapshotCb` to a single pending callback"
> "The player is awarded the loot for all 5 rolls at the same tick."

The PR #20034 log shows five `SPAM` lines in tick 3573, then one `Inv change` holding all five rewards.

Commenter Kelvets reports the same for the other two sources (2026-11-23):
> "you can also do "big-search" at Guardians of the Rift and Wintertodt, and these suffer from the same issue"

The fix, PR #20034 (open, Tempoross only), counts the `SPAM` lines and passes `amount`. On master today, `LootReceived.getAmount()` is 1 for a Big-search.

### Pets: probably absent from the event (inferred from code, not tested in game)

- The pet usually becomes a follower. The Abyssal protector page says: *"it will automatically try to appear as their follower"*. Only if a follower is already out does it go *"into their inventory"*.
- Because `items` is an inventory diff, a follower pet would not be in the event.
- At Wintertodt a successful phoenix roll *"ends there"*. So that search may print no loot line and change no inventory, and then no event fires.
- I did not find in-game confirmation of either case.

### Can a plugin tell how many rolls an event covers?

**Not from `LootReceived` alone.** `amount` is 1, and the items cannot be split back into rolls without guessing.

**Tempoross and Wintertodt: yes, from varbits.**

| Varbit | Base var | Bits | Notes |
| --- | --- | --- | --- |
| `WINT_REWARD_POOL` (11435) | `wint_int` (`VarPlayerID.WINT_INT` 4487, LTP-repo VarPlayerID#L2038) | 10-22 | dump.varbit#L68606-L68609 |
| `TEMPOROSS_REWARDPERMITS` (11936) | `roving_elves_bits` | 13-25 | dump.varbit#L71612-L71615 |

- 13 bits allow up to 8191, which fits the wiki's 8,000 cap.
- The fall in either varbit is the number of rewards taken, so a Big-search should read as 5.
- The Plugin Hub plugin On Rate does exactly this (see section 4). Its code comment is *"When it drops, each reward collected is one roll"*.
- These are reward counters, not roll counters on uniques. Each reward taken is still one unique-chain roll.
- `TEMPOROSS_CURRENT_POINTS` (11897) is in-game points, not a reward count. I found no source that uses it for counting rewards.

**Guardians of the Rift: no reward-count varbit found.**
- `VarPlayerID.GOTR_REWARDS_PERM` (3402) is a packed flags/charges varp. dump.varbit lists these varbits on it:
  - `ring_of_the_elements_charges` (bits 0-13)
  - `ring_of_elements_last_destination` (14-16)
  - `rc_outfit_tiara_attuned` (17-21)
  - `gotr_book_obtained` (22)
  - `gotr_bag_obtained` (23)
  - `gotr_locket_obtained` (24)
  - `gotr_amulet_of_the_eye_obtained` (25)
  - `gotr_amulet_colour` (28-29)
  - `gotr_bag_colour` (30-31)
- None of these is points or searches.
- `GOTR_ELEMENTAL_EARNED_THIS_GAME` (13686) and `GOTR_CATALYTIC_EARNED_THIS_GAME` (13685) are per game only, on `gotr_temp_0`.
- Banked points: not found as a varbit. Hub plugins parse the chat line `"Total elemental energy: X. Total catalytic energy: Y."` instead:
  - DatBear Guardians-of-the-Rift-Helper, `REWARD_POINT_REGEX`
  - gotr-goals, which decrements per loot line with the comment *"'Big-search' sends one of these per roll."*
- For Guardians of the Rift, the exact per-roll count is therefore the number of `SPAM` "You found some loot:" lines in region 14484. Unknowns:
  - Whether a search that rolls the pet (or a rare-table item) adds a second line, as Tempoross uniques do, is **not found**. This matters because counting lines could double-count such a search.
  - Pearl-paid searches (25 pearls) also roll uniques and also print loot lines, but they do not spend points.
  - The collection log's "Rifts searches" count is an alternative (used by collection-log-luck).

---

## 4. Existing public plugins (Plugin Hub `plugins/` at master, commits as pinned there)

| Plugin | Unit counted | How |
| --- | --- | --- |
| **On Rate** (`on-rate`, Pyrocrad/On-Rate @8c41937) | **Reward rolls**, exact for Tempoross and Wintertodt | `RollCounters.java`: `{"Tempoross", VarbitID.TEMPOROSS_REWARDPERMITS, ...}`, `{"Wintertodt", VarbitID.WINT_REWARD_POOL, ...}`, `tracker.onRewardRolls(boss, before - held, ...)`. Earlier rolls are estimated: docs/RATES.md says *"estimated as 4 per subdue minus the permits you hadn't spent yet"* (Tempoross) and *"3 per subdue (a 1,000-point game)"* (Wintertodt). No Guardians of the Rift. |
| **Collection Log Luck** (`collection-log-luck`, peanubnutter @dff2857) | Collection-log counts | `LogItemInfo.java`: Phoenix `REWARDS_CLAIMED, 1.0 / 5000`; Tiny tempor `REWARD_PERMITS_CLAIMED, 1.0 / 8000`; Abyssal protector `RIFTS_SEARCHES, 1.0 / 4000`; Pyromancer `1.0 / 152.2 / 4.0`; Tome of fire `1.0 / 1000.3`. |
| **Collection Log Dryness** (`collection-log-dryness`, michieldegz @e49eea7) | `LootReceived.getAmount()`, one roll per event | `DrynessTracker.handleLoot`: `int rolls = Math.max(1, amount);`. Its sources.json says *"Rolls come from the Loot Tracker reward events, one per reward."* Covers all three sources, so it **undercounts Big-search by 4 per click**. Its notes already suggest region-gated "You found some loot" lines as the better unit. |
| **Drop Luck Ledger** (`drop-luck-ledger`, timbo1359 @2477943) | Tempoross **games** (kill-count message), rolls estimated from a points setting | data.json: `"rolls":"1+max(0,points-2000)/700"`, and *"the rewards you take from the reward pool are added to your latest game"*. Wintertodt is excluded, and Guardians of the Rift is absent. |
| dry-rate-tracker, dry-streak, dryness-calculator, dryness-tracker | none | No Wintertodt, Tempoross or Guardians of the Rift references in their source. |

---

## Uncertain or not found

- Whether a Wintertodt search that rolls the Phoenix prints any "You found some loot:" line: **not found**.
- Whether a Guardians of the Rift pet or rare-table hit prints an extra line in the same tick: **not found**.
- What happens to cart or pool rewards when the inventory is full: **not found**.
- Whether `WINT_REWARD_POOL` and `TEMPOROSS_REWARDPERMITS` fall by exactly 5 on Big-search. This follows from their meaning and from On Rate's use, but I found no in-game log showing it.
- A varbit for banked Guardians of the Rift points or total searches: **not found**. Unnamed varps 3396, 3398 and 3401 sit beside the Guardians of the Rift varps, but their meaning is not documented.
- The Wintertodt unique rates come from a 2016 Jagex video and were carried over to the 2024 cart. No newer Jagex statement was found.
