# Plan: raids and reward chests

**Built, except the Theatre of Blood and Guardians of the Rift.** Investigated on 9 December 2026;
each finding has its sources, links and quotes in `research/`. Every source waits on its line in
`live-checks.md` before a release says it works.

## What is counted, and how

| Source | Counted as | How |
| --- | --- | --- |
| Gauntlet, Corrupted Gauntlet | a kill of *Crystalline Hunllef* or *Corrupted Hunllef* | The chest's loot arrives as `ServerNpcLoot` under the Hunllef's name, which tells the two apart. Rate rows only. |
| Grotesque Guardians | a kill of *Grotesque Guardians* | The loot arrives as Dusk's; the row's `loot: "Dusk"` counts it under the Guardians. The uniques' two rolls are folded into one rate. |
| Tempoross | searches | One search is one roll. The fall in `TEMPOROSS_REWARDPERMITS` beside a receipt is how many, so a Big-search counts five (runelite#19994 reports it as one). |
| Wintertodt (reward cart) | searches | As Tempoross, from `WINT_REWARD_POOL`. Supply crates stay out: their event cannot tell an old crate from Ignisia's. |
| Chambers of Xeric | raids, each priced by its points | Team chance from the team's points (1% per 8,676, a roll per 570,000, six at most), the player's share their points over the team's. Points read on the raid's end, Challenge Mode from the completion count. |
| Tombs of Amascut | raids, each priced by its points | Alone: the player's points and the raid level. A team: only with the Tombs of Amascut plugin's `raidCompletedPoints`, since the game never sends a team's total; otherwise not counted. |

### A raid's row

A raid has no one rate, so its row's `oneIn` is a reference raid's: one whose unique chance is 1 in
10 and wholly the player's. Each raid is worth the reference raids that leave the same chance of
still waiting (`RaidOdds.worth`), as a Doom run is worth its delves, which keeps the wait exact over
raids of any points. The card reads the row as *Depends on points* until a raid is counted, then as
the average rate of the raids counted. The 1 in 10 keeps the most a raid can be worth, about 51, under
the map's 100.

*Any unique* is a row of its own rather than the items added up: a raid hands out one unique a roll,
and the sum overstates a raid with a high chance — at the Tombs' 55%, by nearly half. It counts any
of the items, as a set counts its pieces, and the items are not marked `unique`.

## What stays out, and why

- **Theatre of Blood.** The team's chance needs its deaths, which the client sees only if someone
  reads the strategy table, and the player's share needs points that never reach the client. Pricing
  either would be a guess.
- **Guardians of the Rift.** No counter of searches, and RuneLite's loot event counts a Big-search of
  five as one (runelite#19994). Waits for that fix or a counter.
- **Pets at the chests.** Youngllef, Olmlet and Tumeken's guardian are left out: a pet is counted
  from its chat line against the kill beside it, and no line has been seen beside a chest. Tiny
  tempor and Noon are in, their lines expected with the search and the kill.
- **Items that stop falling.** The fish barrel and tackle box, replaced by pages once owned; warm
  gloves and bruma torches, a magic seed once three are owned; the phoenix, fifteen times likelier at
  200 million experience.
