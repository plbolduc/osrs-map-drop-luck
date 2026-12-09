# Plan: raids and reward chests

**Not built.** Drop luck prices monsters by a fixed rate per kill, plus two reward events (the
Barrows chest and the Doom of Mokhaiotl). This is what each raid and minigame chest would take, as
investigated on 9 December 2026. Each finding has its sources, links and quotes in `research/`.
A number goes into the rate table only after it has been checked against its page.

## The verdicts, in build order

| Source | Priceable? | How |
| --- | --- | --- |
| Gauntlet, Corrupted Gauntlet | **Exactly** | The chest's loot arrives as `ServerNpcLoot` named *Crystalline Hunllef* or *Corrupted Hunllef*, which tells the two apart. Only rate rows are needed. |
| Grotesque Guardians | **Exactly** | `ServerNpcLoot` named *Dusk*; the uniques' two rolls are folded into one rate per kill, as the table already does. |
| Tempoross | **Exactly** | One permit is one roll; the fall in `TEMPOROSS_REWARDPERMITS` counts them, including a Big-search. |
| Chambers of Xeric | **Yes, with one estimate** | Team chance per raid from the team's points (1% per 8,676, a roll per 570,000); your share is your points over the team's, which every calculator and the wiki's own uses but Jagex never stated. Points are read on the completion message. Challenge Mode from that message, not its varbit. |
| Wintertodt (reward cart) | **Exactly** | One reward is one roll; the fall in `WINT_REWARD_POOL` counts them. Supply crates stay out: their event cannot tell an old crate from Ignisia's. |
| Tombs of Amascut | **Solo exactly; teams only with help** | Solo: your points and raid level give the chance. The game never sends a team's total, so a team raid is priced only when another plugin shares it (LlemonDuck's posts `raidCompletedPoints`), and otherwise counted without odds. |
| Theatre of Blood | **The team's luck, not yours** | Whether the team got a purple, and whether it was yours, is exact from `TOB_TREASUREROOM_CHEST_n`; the team's chance comes from Mod Kieren's death rule. Points never reach the client, so a personal share would be a guess: price team purples, and count personal ones without odds. |
| Guardians of the Rift | **Not yet** | No counter, and RuneLite's loot event counts a Big-search of five as one (runelite#19994). Waits for that fix or a counter. |

## What each needs, in order

1. **The rate table first.** `unique-rates.json` must stay identical to osrs-map.com's, which is
   built by a wiki harvest with its own checks. The Gauntlet's, the Guardians' and the per-roll rates
   go into that harvest and are copied here, never typed here alone.
2. **One check in the game per source**, listed in `live-checks.md` before the reader ships: the
   name the loot arrives under, and for counters, that the value falls by the rolls spent.
3. **A reader with a test** per source. A raid's chance varies by raid, which the log already
   prices for group bosses as a kill worth part of one; a raid is the same, worth its chance.

The Gauntlet and the Guardians need only step 1: their loot already reaches the log by name.
