# Chambers of Xeric: pricing a player's luck on uniques, per raid

Research done 2026-12-09. Wiki revisions are pinned with `oldid`. GitHub links are pinned to a commit: RuneLite master `6402791f`, and each Plugin Hub plugin at the commit the hub pins.

---

## 1. The unique formula (OSRS Wiki)

Sources:
- Ancient chest, rev 15387491: https://oldschool.runescape.wiki/w/Ancient_chest?oldid=15387491
- Chambers of Xeric, rev 15424012: https://oldschool.runescape.wiki/w/Chambers_of_Xeric?oldid=15424012
- Strategies, rev 15410559: https://oldschool.runescape.wiki/w/Chambers_of_Xeric/Strategies?oldid=15410559
- Olmlet, rev 15398482: https://oldschool.runescape.wiki/w/Olmlet?oldid=15398482
- The wiki's calculator module, rev 15293646 (edited 2026-08-12): https://oldschool.runescape.wiki/w/Module:Chambers_of_Xeric_calculator?oldid=15293646

### Points per percent
- Ancient chest: "For every 8,676 total points obtained, a 1% chance".
- Strategies says **8,675**: "For every 8,675 total points obtained, a 1% chance".
- The wiki calculator divides by 8,675: `relevantPoints/8675` and `expectedRolls = math.min(570000*6, relevantPoints) / 867500`.
- The cap pins the constant: 570,000 / 0.657 = 867,580 points per 100%. That value falls between the two wiki figures. The exact constant Jagex uses was **not found**.

### The cap, and the second unique
- "This chance is capped at 65.7% (570,000 points)". The rest is "sent to roll for a second unique loot".
- Worked example: 855,000 points give 65.7% and then "a 32.85% chance to obtain a second unique loot". That is (855,000 − 570,000) / 8,676.
- "Up to six unique rewards can be obtained per raid". The calculator caps the rolls the same way: `math.min(6, math.ceil(relevantPoints / 570000))`.
- Source given for the cap is Mod Ash, 15 Jan 2019 (cited on Ancient chest): "every 570k points gets the party a 65.7% chance of a unique."

### Per-player point cap (131,071)
- Chambers of Xeric: "Common loot awarded at the end of the raid scales up to 131,071 points."
- And: "Additional points earned by a player after this point are still included when rolling for uniques."
- Changes entry, 22 Jan 2025: "Personal points are no longer capped at 131,071 during the raid". Regular loot rolls "are still capped".
- So 131,071 caps **only common loot**. It does not cap unique chance.

### How the receiver is chosen
- Ancient chest: "the player's points will also determine who is more likely to obtain the unique drop". Also: "higher points giving a greater chance at it."
- No exact formula is stated (**not found**). The wiki calculator assumes the receiver is proportional to personal points: `local personalRatio = args.personalPoints / args.groupPoints`.
- Not found: whether the receiver is drawn independently for each of the six rolls, and whether one player can receive two uniques in one raid.
- Players who leave: since 8 Jan 2025, they are "eligible to receive unique items". If one is picked, "the reward is discarded instead".

### Unique weights (12 August 2026 onward)
Source: Jagex news post "Summer Sweep Up - Agility & Chambers of Xeric Changes", https://secure.runescape.com/m=news/summer-sweep-up---agility--chambers-of-xeric-changes?oldschool=1. Its table gives old total 69, new regular total 60, new CM total 56. The wiki's `DropsLineReward` rows and the calculator's `regCoxItemWeights` / `cmItemWeights` match it.

| Item | Normal /60 | CM /56 |
|---|---|---|
| Dexterous prayer scroll | 14 | 12 |
| Arcane prayer scroll | 14 | 12 |
| Twisted buckler | 4 | 4 |
| Dragon hunter crossbow | 4 | 4 |
| Dinh's bulwark | 3 | 3 |
| Ancestral hat | 4 | 4 |
| Ancestral robe top | 4 | 4 |
| Ancestral robe bottom | 4 | 4 |
| Dragon claws | 3 | 3 |
| Elder maul | 2 | 2 |
| Kodai insignia | 2 | 2 |
| Twisted bow | 2 | 2 |

Changes entry: "Reduced the total weight value from 69 to 60" (Normal). "Reduced total weight value from 69 to 56" (CM). "The weighting of ancestral pieces increased from 3 to 4."

### Olmlet
- Ancient chest note: "Olmlet is only rolled when the player gets a broadcasted unique reward". The table rarity is `rarity=1/53`.
- Olmlet page: "Players have a 1/53 chance of receiving the pet when they receive an item from the unique drop table".
- Mod Ash (2019): "Pets changed from 1/65 to 1/53 for a player who got a unique."
- Worked figure: "with 26,025 points per raid, the Olmlet rate is ~1/1,765". This is 3% × 1/53.
- Not found: whether a player who gets two uniques in one raid rolls the pet twice.

### Other tertiary drops
- Elite clue (1/12) "is only rolled when the player does not get a broadcasted unique".
- Dark journal is "Always" when not already owned.

---

## 2. Does Challenge Mode change the chance, or only the weights?

**Only the weights.** The points-to-chance rule is the same in both modes.
- CM page, rev 15391859 (https://oldschool.runescape.wiki/w/Chambers_of_Xeric/Challenge_Mode?oldid=15391859): the loot is "the same as that of a normal mode raid". CM earns more points, which "increases the chances of a unique item".
- The calculator changes only `weights = cmItemWeights` / `totalWeight = 56`. `expectedRolls` is the same in both modes.

Other differences in CM:
- **Scrolls are 12/56 instead of 14/60.** Every non-scroll unique is therefore 60/56 more likely per purple.
- **Time bonus.** A CM finished within the time limit adds "an additional 5,000 points per player for the total team points count". It goes to the team total, not to anyone's personal points (28 Feb 2019 change: "added to the team's reward rather than individual party members").
- **Kit and dust.** A timed CM finish rolls the twisted ancestral colour kit (1/75) and metamorphic dust (1/400), "Only obtainable in Challenge Mode and if the raid was completed within a certain time." These rolls are separate from the unique roll (the chest light alternates when both hit). The time limit is not defined on the wiki (**not found**).

---

## 3. When `LootReceived` "Chambers of Xeric" fires, relative to the points

**RaidsPlugin** reads the points on the completion chat message. That message arrives when Olm dies, before the chest is opened. [RaidsPlugin.java L311–L322](https://github.com/runelite/runelite/blob/6402791f22aefd575b4534f4fe6452700cef4714/runelite-client/src/main/java/net/runelite/client/plugins/raids/RaidsPlugin.java#L311-L322):
```java
if (message.startsWith(RAID_COMPLETE_MESSAGE))   // "Congratulations - your raid is complete!"
  int totalPoints = client.getVarbitValue(VarbitID.RAIDS_CLIENT_PARTYSCORE);
  int personalPoints = client.getVarpValue(VarPlayerID.RAIDS_PLAYERSCORE);
```
- Its `reset()` (L898–L903) clears only `raid = null` and posts `RaidReset`. It never touches the points. The points vars are set by the server.
- `reset()` runs on party dissolution, or when `RAIDS_CLIENT_INDUNGEON` goes to 0 with no party (L249–L288).

**LootTrackerPlugin** posts the event when the reward interface opens, which happens when the player searches the chest inside the raid. [LootTrackerPlugin.java L846–L853](https://github.com/runelite/runelite/blob/6402791f22aefd575b4534f4fe6452700cef4714/runelite-client/src/main/java/net/runelite/client/plugins/loottracker/LootTrackerPlugin.java#L846-L853):
```java
case InterfaceID.RAIDS_REWARDS:
    if (chestLooted) { return; }
    event = CHAMBERS_OF_XERIC;
    container = client.getItemContainer(InventoryID.RAIDS_REWARDS);
```
- CoX gets `metadata = null`. Tombs of Amascut, by contrast, packs level, team size and damage (L870–L883).
- The event is sent through `addLoot(event, -1, LootRecordType.EVENT, metadata, items)` (L971 → L716).
- `chestLooted` resets on each instance load (L664–L672), so the event fires once per raid.

**Are the points still readable then?** RuneLite has no code that reads them at that moment, but two plugins do:
- raids-dry-meter reads both inside `onLootReceived` for "Chambers of Xeric" ([RaidsDryMeterPlugin.java L140–L152 @ff6e1214](https://github.com/RydawgRS/raids-dry-meter/blob/ff6e12141235629619ffdaa18b3fe90879937f2a/src/main/java/com/raidsdrymeter/RaidsDryMeterPlugin.java#L140-L152)): `int totalPoints = client.getVar(Varbits.TOTAL_POINTS);`. It is marked `disabled=true` on the hub, so this is weak evidence.
- osrs-luck-tracker reads them "a couple of ticks after the completion message, while the raid's varbits still hold its points" (LuckTrackerPlugin.java @4cba4295, L201–L204). It also guards against "Zero points or party size (the varbits already cleared)" ([RaidCompletionTracker.java @7305888d](https://github.com/nreaver1/osrs-luck-tracker-plugin/blob/7305888d3503c40c0e9208146cc350cdea477a0f/src/main/java/com/osrslucktracker/RaidCompletionTracker.java)).

**Recommendation:** capture both values on `"Congratulations - your raid is complete!"`, as RaidsPlugin and cox-dry do. Then pair that capture with the `LootReceived` that follows. Do not rely on reading the points at loot time. No source states when the server clears them.

**Bit widths**, from Joshua-F/osrs-dumps `config/dump.varbit` @3744a6e2:
- `raids_client_partyscore` covers `startbit=0 endbit=30` (31 bits), so it does not saturate at 131,071.
- `RAIDS_PLAYERSCORE` is a full varp. The game's own overlay shows "Lots!" at `%raids_playerscore < 2000000000` (`[proc,raids_overlay_databox]`).

---

## 4. How public plugins compute personal purple chance

| Plugin (hub commit) | Values read | Formula |
|---|---|---|
| **cox-dry** ([CoxDryCalcPlugin.java @2cce6aa8 L92–L95, L475–L479](https://github.com/xtahjhd/cox-dry/blob/2cce6aa8fd061b4cc94f3876c4bca4f05d6feda6/src/main/java/com/coxdrycalc/CoxDryCalcPlugin.java#L92-L95)) | `RAIDS_CLIENT_PARTYSCORE`, `RAIDS_PLAYERSCORE`, `RAIDS_CLIENT_PARTYSIZE`, mode from `RAIDS_CHALLENGE_MODE == 1` | `teamChance = Math.min(team, POINT_CAP) / POINTS_PER_PURPLE` (867,600, cap 570,000); `myChance = teamChance * Math.min(1d, personal / team)`. **Ignores the 2nd–6th rolls.** |
| **chambers-fomo** ([LootSimulator.java @64329f3e](https://github.com/Wimanaconda/chambers-fomo/blob/64329f3e2af9c9b0eb7ac0802eb71020a46d9491/src/main/java/com/chambersfomo/LootSimulator.java)) | personal and team points; `RAIDS_CHALLENGE_MODE != 0` | `POINTS_PER_PERCENT = 8676.0`, `POINTS_CAP_PER_ROLL = 570_000`, up to 6 rolls. `none *= 1.0 - uniqueChance(left) * share; left -= 570000`. Olmlet `OLMLET_RATE = 53` per unique. The only plugin found that models the extra rolls. |
| **raid-points-overlay** (Trevor159, [RaidsPointsOverlay.java @189b086a L122–L125](https://github.com/Trevor159/runelite-external-plugins/blob/189b086af42404a12f052d223765eab1cef23243/src/main/java/trevor/raidpointsoverlay/RaidsPointsOverlay.java#L122-L125)) | `Varbits.TOTAL_POINTS`, `VarPlayer.RAIDS_PERSONAL_POINTS` | `Math.min((double) personalPoints / 867500, 0.657)`. Personal points divided by 867,500, which equals personal/team × team chance below the cap. |
| **collection-log-luck** ([AbstractDrop.java @dff28573 L300–L304](https://github.com/peanubnutter/collection-log-luck/blob/dff2857377b49343fb15f098eef9c9aedd0592c0/src/main/java/com/peanubnutter/collectionlogluck/luck/drop/AbstractDrop.java#L300-L304)) | user-configured points | `Math.min(570_000, points)` then `effectivePoints / 867_600.0` |
| **raids-dry-meter** (disabled; [RaidsPanel.java @ff6e1214 L103–L115](https://github.com/RydawgRS/raids-dry-meter/blob/ff6e12141235629619ffdaa18b3fe90879937f2a/src/main/java/com/raidsdrymeter/ui/RaidsPanel.java#L103-L115)) | points at `LootReceived` | `personalRaidsOdds = 867600/(double)(personalPointsDry/personalRaidsDry)` |
| **cox-mega-scale** ([CoxMegaScalePlugin.java @0edd61f9 L394–L395](https://github.com/FadedAshen/cox-mega-scale/blob/0edd61f949fc8fc87afd32d30ea31641cc37858a/src/main/java/com/coxmegascale/CoxMegaScalePlugin.java#L394-L395)) | varbit 5431 | `int singleChance = 570000; int maxPoints = 867600;`, team-level rolls |
| **spoon-meter** (Dberko, [SpoonMeterConfig.java @a1492ff4 L116–L134](https://github.com/Dberko/spoon-meter/blob/a1492ff43d08c97513011fad7010a6bcec06ea17/src/main/java/com/spoonmeter/SpoonMeterConfig.java#L116-L134)) | none (a config value) | "your points over 8,675 gives the percent" |
| **RuneLite core** (removed in 2019, `fbd3ea6202` "Remove raids points overlay") | (a later fork, Dirro/osrs-plugins) | `double uniqueChance = totalPoints / 867500f;` |

Summary: the divisor appears as 867,500, 867,600 and 8,676 × 100. Everyone uses personal/team as the receiver weight. Only chambers-fomo models the rolls above 570k.

**Detecting your own purple.** Varbit 5456 `RAIDS_CLIENT_REWARDINDICATOR` (VarbitID.java L3886) is the chest light. cox-light-colors ([CoxLightColorsPlugin.java @01d10d1e L94–L98](https://github.com/AnkouOSRS/cox-light-colors/blob/01d10d1ec55a8b6d379e77085659d5d5f8e49210/src/main/java/com/coxlightcolors/CoxLightColorsPlugin.java#L94-L98)) decodes it:
- `// Default (null), No Light (0), Standard loot (1), Unique (2), Dust (3), Twisted Kit (4)`
- The dump gives `startbit=7 endbit=9` (3 bits).
- Not found: how it encodes several lights at once (for example unique plus kit). osrs-luck-tracker sends it raw because "Purples aren't detected yet".

---

## 5. Is `RAIDS_CHALLENGE_MODE` reliable?

**No. It is not reliable for a non-leader.**
- GuimGod/combat-check ([CoxChallengeMode.java @b640c8a9](https://github.com/GuimGod/combat-check/blob/b640c8a973ae32c7d664b141fc2bd1ed564d4ec1/src/main/java/com/combatcheck/CoxChallengeMode.java)) says: "The varbit RAIDS_CHALLENGE_MODE read 0 inside every Challenge Mode raid measured (14 raids of 2026-10-14 to 2026-10-16, the player not the party's leader)". That plugin keys on the start message "Map Layout: Challenge Mode" instead.
- The dump supports this. `[raids_challenge_mode] basevar=raids_perm_transmit startbit=15 endbit=15` shares its base var with account-persistent flags (`prayer_rigour_unlocked`, teleport warnings).
- The only CS2 reader found is the lobby checkbox, `[proc,raids_challenge_checkbox]`: `else if (%raids_challenge_mode = 1)` (runelite/cs2-scripts). That points to the party leader's lobby setting, not to the raid's state. This is an inference.
- Plugins that trust the varbit anyway: cox-dry (`== 1 ? RaidMode.CM`), chambers-fomo (`!= 0`), dey0 CoxVanguardsPlugin L174 (`boolean cm = client.getVarbitValue(VarbitID.RAIDS_CHALLENGE_MODE) != 0;`). None of them cites a measurement.

**Reliable alternatives:**
- The completion-count message. RuneLite's ChatCommandsPlugin maps it to `"Chambers of Xeric Challenge Mode"` (ChatCommandsPlugin.java L2370–L2378). osrs-luck-tracker keys its mode on the same message: `m.put("Chambers of Xeric Challenge Mode", new String[]{COX, "challenge"});`.
- The varps `TOTAL_COMPLETED_XERICCHAMBERS_CHALLENGE` (1735) vs `TOTAL_COMPLETED_XERICCHAMBERS` (1532). Whichever one ticks up says the mode.
- Caveat on "Map Layout: Challenge Mode": since Poll 84, a regular raid can use a "full" layout ("challenge mode style layout for a regular ... raid"). Whether that raid's message differs was **not found**.

---

## Values to read at completion
| What | ID | Notes |
|---|---|---|
| Team points | `VarbitID.RAIDS_CLIENT_PARTYSCORE` 5431 | 31-bit; read on the "Congratulations" message |
| Personal points | `VarPlayerID.RAIDS_PLAYERSCORE` 4609 | uncapped since Jan 2025 |
| Party size | `VarbitID.RAIDS_CLIENT_PARTYSIZE` 5424 | context only; not used by the formula |
| Own chest light | `VarbitID.RAIDS_CLIENT_REWARDINDICATOR` 5456 | 2 = unique (per cox-light-colors) |
| Mode | completion message / `TOTAL_COMPLETED_XERICCHAMBERS_CHALLENGE` 1735 | not `RAIDS_CHALLENGE_MODE` |
| Items | `LootReceived` "Chambers of Xeric" | fires when the chest is searched, after the points read; metadata null |

**Formula, as the wiki and chambers-fomo state it:**

For i = 0..5, with T = team points and P = personal points:
- p_i = min(max(T − 570,000·i, 0), 570,000) / 867,600 (or / 867,500)
- P(no unique for me) = ∏ (1 − p_i · P/T)
- Expected uniques for me = (min(T, 3,420,000) / 867,600) · P/T
- Per-item share = weight / 60 (normal) or weight / 56 (CM)
- Olmlet = 1/53 per unique received

Uncertain: the divisor (about ±0.01%), the receiver formula (stated only qualitatively), independence across the six rolls, the Olmlet roll on a second unique, the CM time limit, and a time-bonus raid whose +5,000 per player is already in T.
