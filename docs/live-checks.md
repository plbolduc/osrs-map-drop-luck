# Live checks

Every game reader here is unverified until it is seen in a logged-in client. A green build does not
prove an id, a varbit or an event order. These are the checks that remain, carried over from OSRS
Map Companion's own list with the Drop luck code, plus the ones this plugin adds. None has been run
against this plugin yet: the human performs every login and game action, with `./gradlew runClient`.

## This plugin's own

- [ ] Install this plugin beside a companion that has a kill log, log in, and open Drop luck: the
      card shows the companion's history, and the companion's sidebar still shows it too.
- [ ] Forget the kill log here, log out and in: it stays empty, and the companion's is unchanged.
- [ ] With the companion's *Drop luck in chat* on, a rated drop is announced once, by the companion.
      Turn the companion's off, and the next one is announced by this plugin.
- [ ] With the companion's *Drop luck on-screen box* on (1.13.0 and later), one box shows over the
      game, the companion's. Turn that setting off, and this plugin's takes its place.
- [ ] Disable the companion: the next rated drop is announced by this plugin.
- [ ] Open the sidebar with nothing counted: the empty line shows under the heading, and the forget
      button is hidden.
- [ ] On a world that does not count, such as a Leagues world, the sidebar says kills are not counted.
- [ ] Log out with the sidebar open: it asks you to log in, and the forget button goes. Hop and load
      a new area: it does not flicker to that line.
- [ ] In a window of RuneLite's own size, open a boss's card, then a table longer than ten rows and
      press **Show all**: the page scrolls to its last line, and the scroll bar covers no words.
- [ ] Kill something with several drops: the verdict, *Had*, *Since last drop*, the strip and *Next 100
      kills* are right under *Any unique*, or the first drop where the page lists no uniques, and the
      other drops follow. Press one lower down: the answer opens under it and closes above. Scroll until
      the open answer is off the top and press the first drop in view: that drop and its answer are both
      in the sidebar afterwards. *N kills counted* is under **All monsters** and not under a card.
- [ ] Kill a monster that is no boss, such as an abyssal demon: its picture is beside its name on the
      card and in **All monsters**, and matches the one in the Slayer skill guide. Cave krakens and smoke
      devils are worth a kill each: RuneLite names their two items after something else, so only the
      picture can show they are the right ones.
- [ ] Fold the card, restart RuneLite: it opens folded.
- [ ] Kill a monster with rated drops: the box appears with its count, and its tooltip reads as the
      card does. Stop for ten minutes, or kill something with no rated drops: it goes. Turn
      *On-screen box* off: it goes at once.
- [ ] Install beside a companion with a log: one chat line says the history came across, and only once.
- [ ] Install a companion that copies, for a character with a log here and none there: its card shows
      this plugin's kills, and this plugin's card is unchanged.

## Carried over from the companion

- [ ] Kill a few monsters and log out within thirty seconds; the kill log keeps them.
- [ ] Kill a monster and close RuneLite within thirty seconds; after a restart the kill is there.
- [ ] Drop luck's pets: on a boss kill that gives a pet (or "would have been followed"), the pet's
      row counts one, against that kill. The game's line and the loot come within a tick of each
      other in the companion's harness; until a real one is seen, which comes first is a guess.
- [ ] Drop luck's team bosses: kill Callisto with another player hitting it, then alone. The
      shared kill counts as your share of the damage and the solo one as a whole kill. Your hits
      are read as `isMine()` and other players' as `isOthers()`, amounts and all; no build has seen
      a shared boss yet, nor whether any of the other players' hits go unseen.
- [ ] Drop luck's shares with venom, poison and a thrall: at a shared boss, fight with a blowpipe or
      a serpentine helm and a thrall out. RuneLite's `isMine()` and `isOthers()` name only the
      damage hitsplat types, so venom and poison count for nobody. Whether a thrall's hits land as
      the player's, as another player's or as neither is not known; note which, and how far the
      share falls under the game's own contribution.
- [ ] Drop luck at the Hueycoatl: hit its tail and its body as well as its head. Its rows pool no
      other NPC (`fight`), so only hits on an NPC named *The Hueycoatl* make the share; note the
      names the segments' hitsplats land on, and whether the game counts their damage.
- [ ] Drop luck at Nex in a team: the kill counts your share, damage to Fumus, Umbra, Cruor, Glacies
      and the Blood Reavers included, and "You were the MVP for this fight" restores the 10% bonus
      whether it comes before the loot or just after.
- [ ] Drop luck at Scurrius with another player: the shared kill is not counted at all.
- [ ] Drop luck at Yama with a contract: the contract leaves the inventory when the fight starts,
      and that kill is not counted; the next one, without a contract, is.
- [ ] Drop luck at the Royal Titans: looting one counts it under that titan's name; "Take pages"
      and sacrificing do not. In a duo the crown counts your share of the damage to both titans.
      Every fight alone, looted at either titan or for its pages, is one kill of *Royal Titans* for
      Bran; a sacrifice hands over nothing or only a clue and is not counted. Unseen: whether a
      sacrifice posts a loot event at all, and whether the pet's line comes before or after it.
      After a few fights looted at one titan, with nothing being killed, the card opens on that
      titan and her crown, not on *Royal Titans* and its Bran row.
- [ ] Drop luck at Barrows: a chest after all six brothers counts; one after five does not. The
      six killed varbits must still be set when the chest's reward appears; no build has seen it.
      With *Drop luck in chat* on, a piece from the chest is announced after so many chests, not kills.
- [ ] Drop luck at the Doom of Mokhaiotl: claiming a run counts it once, at the delve the loot
      tracker reports (its event's metadata); a run lost to death counts nothing. The kill log's
      own `ServerNpcLoot` reader passes over the Doom, so NPC loot the game may post for it at a
      delve counts nothing: check the count after a run of several delves is one run's worth, and
      whether the game posts such loot at all.
      With *Drop luck in chat* on, a unique is announced after so many runs, not kills.
- [ ] Drop luck at Araxxor: destroy a corpse, then harvest one. The destroyed kill is not counted;
      the harvested one is, and a noxious piece counts under *Noxious halberd piece*.
- [ ] Drop luck at the Alchemical Hydra: a ring piece counts under *Brimstone ring piece*, drawn
      with the eye until one falls.
- [ ] Drop luck at a lizardman shaman: one in the canyon counts, with the warhammer row; one in the
      Chambers of Xeric does not.
- [ ] Drop luck at a Desert Treasure II boss: an ordinary kill counts under its name and an awakened
      one under *(awakened)*. Both are told apart by `getCombatLevel()` on the loot's NPC (784 and
      1136 for Vardorvis, from the wiki's infobox); no build has read an awakened one yet.
- [ ] Drop luck's vestige progress: a gold ring from a Desert Treasure II boss counts one step of
      its vestige's progress, as two gold rings and the vestige itself do.
- [ ] Drop luck at Zalcano: a kill alone counts, and its loot arrives as the NPC's loot (no build
      has seen Zalcano's yet); a kill where another player hit it does not.
- [ ] Drop luck at the Gauntlet: opening the reward chest counts one kill of *Crystalline Hunllef*,
      or *Corrupted Hunllef* after a corrupted run, with its seed rows. Unseen in a build: the
      chest's loot arriving as `ServerNpcLoot` under those names, which two Hub plugins rely on.
- [ ] Drop luck at the Grotesque Guardians: a kill counts once, under *Grotesque Guardians*, not
      under *Dusk* and not twice. Its loot arrives as Dusk's; whether Noon's chat line comes beside
      it, which is what counts the pet, no build has seen.
- [ ] Drop luck at Tempoross: one search of the reward pool counts one search; a Big-search counts
      five. Needs RuneLite's Loot Tracker on. Unseen: that `TEMPOROSS_REWARDPERMITS` falls by the
      searches spent in the same tick as the receipt, and whether Tiny tempor's line comes beside
      the search that rolled it.
- [ ] Drop luck at Wintertodt: the reward cart as at Tempoross, from `WINT_REWARD_POOL`. A supply
      crate counts nothing. A pyromancer piece counts under *Pyromancer outfit*.
- [ ] Drop luck at the Chambers of Xeric: a raid counts when the chest is searched, priced by the
      points read on *Congratulations - your raid is complete!* (a clan notification), and its mode
      by the completion count that follows. Check a Challenge Mode raid as a raider who is not the
      party's leader, and that a raid whose end was missed (the plugin turned on in the chest room)
      counts nothing. A unique counts under its own row and *Any unique*, and chat says it once.
      Turn on the game's *Filter out boss kill-count with spam-filter*, set the Game chat to
      filtered and finish one more: it counts too. RuneLite 1.13.4's kill count and screenshot
      readers take that line as `GAMEMESSAGE` or `SPAM`; which one the game sends has not been seen.
- [ ] Drop luck at the Tombs of Amascut: a solo raid counts, priced by `TOA_PERSONAL_CONTRIBUTION`
      and the raid level the loot tracker passes; a team raid counts only with the Tombs of Amascut
      plugin on, whose `raidCompletedPoints` message carries the team's total. Unseen: whether that
      total includes the 5,000 starting points (read from whether its personal figure matches the
      game's), and whether the points varp still holds its value when the chest is opened.
