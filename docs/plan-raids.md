# Plan: raids and reward chests

**Not built.** Drop luck prices monsters by a fixed rate per kill, plus two reward events (the
Barrows chest and the Doom of Mokhaiotl). Raids and minigame chests are the drops players talk
about most, and none are priced yet. This is what pricing them needs, from the wiki as read on
9 December 2026 ([research](research/raid-odds-2026-12-09.md), every number with its page and
quote). That research was gathered by a tool that summarises pages: check a number against its
page before it goes into the table.

## Fixed rate per event: next

| Source | Per | What is still unknown |
| --- | --- | --- |
| Gauntlet, Corrupted Gauntlet | completed chest | RuneLite's loot tracker has no event name for it, so how its loot arrives |
| Grotesque Guardians | kill (uniques roll twice) | which name the loot is credited to, Dusk or Dawn |
| Tempoross | reward roll | whether the wiki's unit is a permit or a roll |
| Guardians of the Rift | search | the pouch row depends on pouches owned; leave it out |
| Wintertodt | reward roll | rolls per game depend on points the loot event does not carry |

Each needs, in order:

1. **The game's answer.** Watch the loot arrive in a logged-in client: which event, which name, one
   event per chest or one per roll. `docs/live-checks.md` gets the check first.
2. **The rate table.** `unique-rates.json` must stay identical to osrs-map.com's, which builds its
   table from a harvest of the wiki with its own checks (`check:harvest`). New rows go into that
   harvest first and are copied here, never typed here alone.
3. **The reader.** `LootLog.recordEvent` already counts a reward event by name; a source joins it
   the way the Barrows chest did, with a test for its event.

## Points or team: a feature of its own

Theatre of Blood, Chambers of Xeric and Tombs of Amascut give the team a unique by a chance set by
points, deaths or raid level, and the receiver is chosen by share. RuneLite's loot event carries
none of that, and does not say whether a run was hard mode or Challenge Mode. Pricing them needs
the points read from the game at the chest, which is new game reading and its own plan.
