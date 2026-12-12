# Drop Luck

Are you lucky or dry? See it for every boss, raid and monster you kill.

<p>
  <img src="docs/mockups/sidebar-drop-luck.png" width="225" alt="Drop luck for Nex after 212 recorded kills: Any unique first, 1 in 43 plus 10% as MVP, three had and marked Dry, then each unique with its wiki rate and how many you have had. Under them: Dry, overall and now; had 3 where about 5.4 is usual; 75 kills since the last, drier than 86% of players; a 93% chance in the next 100 kills.">
  <img src="docs/mockups/sidebar-drop-luck-list.png" width="225" alt="All monsters, each boss with its icon: Nex marked Dry now, the Abyssal demon with its whip, Barrows and Cerberus marked Very dry now, and Vorkath with nothing yet. Mixed totals count attempts across five sources.">
</p>

- **Bosses**, team ones too: at Nex, Yama, the Hueycoatl, Callisto, Venenatis and Vet'ion, a kill you
  share counts as your share of the damage.
- **Raids and minigames**: the Chambers of Xeric and the Tombs of Amascut, priced by your points,
  plus Barrows, the Gauntlet, Tempoross and Wintertodt.
- **Slayer**: on a task, your chance over the kills you have left, and task-boosted drops at their
  better rate.
- **Pets** count too.

For each rare drop: how many you have had against how many is usual, how you compare with other
players, and your chance in the next 100 kills. While you kill, a small box shows the kills
since your last drop, and when a rare drop lands, a chat line says how lucky it was.

<p>
  <img src="docs/mockups/infobox-drop-luck.png" width="253" alt="The box over the game: the vambraces picture with 75 in amber, and its tooltip: Nex, Any unique, 75 kills since the last, drier than 86% of players.">
</p>
<p>
  <img src="docs/mockups/chat-drop-luck.png" width="455" alt="Drop luck: Abyssal whip after 780 recorded kills, drier than 78% of players.">
</p>

## Works with osrs-map.com

[OSRS Map Companion](https://github.com/plbolduc/osrs-map-companion) can show your kill totals
on [osrs-map.com](https://osrs-map.com) when you share loot. Companion 1.12.0 shares its own
log. With that version, kills recorded only in Drop Luck stay in RuneLite.

A Companion version that receives Drop Luck totals uses your existing sharing choices.
Keep pet sharing off to keep pets private, including a pet you pin. Only Companion
connects to the website.

<p>
  <img src="docs/mockups/osrs-map-drop-luck.png" width="600" alt="osrs-map.com with the companion connected: the Drop luck panel on Nex beside the world map, with each unique's rate, how many were had, and a 57% chance in the next 100 kills.">
</p>

## Good to know

- Counting starts when you install it, on normal members worlds. Kill history from OSRS Map
  Companion comes across the first time you log in.
- Tempoross, Wintertodt, Barrows and the raids need RuneLite's Loot Tracker plugin on. A Tombs of
  Amascut team raid needs the Tombs of Amascut plugin on. The Theatre of Blood is not counted.
- **Forget kill log** clears this plugin's counts and pin for one character. Switching characters
  or logging out while the question is open cancels it. There is no undo.
- The full rules are in [docs/features.md](docs/features.md).

## Help and feedback

Found a bug, or have an idea? [Open an issue](https://github.com/plbolduc/osrs-map-drop-luck/issues).

## Licence

BSD 2-Clause; see [LICENSE](LICENSE) and [NOTICE](NOTICE). Drop rates are from the OSRS Wiki,
CC BY-NC-SA 3.0.
