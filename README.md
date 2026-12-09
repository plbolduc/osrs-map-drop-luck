# OSRS Map Drop Luck

How lucky or dry you are on the monster you are killing, with sourced drop odds and the chance
over your next kills. Everything is counted and kept on your computer; this plugin talks to no
server.

<p>
  <img src="docs/mockups/sidebar-drop-luck.png" width="273" alt="Drop luck for Nex after 212 recorded kills, with an arrow beside her name that folds the card: Any unique first, 1 in 43 plus 10% as MVP, three had and marked Dry, then each unique at the wiki's rate, the vambraces, the horn and the platelegs had once and each Normal, and the pet at 1 in 500; under them Dry, overall and now: had 3 where about 5.4 is usual, 75 kills since the last, drier than 86% of players, and a 93% chance in the next 100 kills">
</p>

## Drop luck

The card opens on the monster you are killing. Each drop shows its rate as the wiki prints it, how
many you have had against how many are usual, how many kills since the last one, and the chance of
another in your next 100 kills. **Any unique** adds up the drops the wiki lists as a boss's uniques,
since a dry spell at a boss is felt across its whole table. Press the monster's name to fold the
card down to its verdict.

**All monsters** lists everything you have killed, most recent or driest first, and a **Dry now**
chip marks the monsters you are dry on right now. Pin a drop to keep it on the card when you are
not killing anything. When a rated drop lands, a chat line says how lucky it was:
*Abyssal whip after 780 kills — drier than 78% of players.*

Pets count too, a boss fought in a group counts your share of each kill, a drop that is better on
a Slayer task is priced by both rates, and an awakened Desert Treasure II boss is its own monster.
Every rule, monster by monster, is in [docs/features.md](docs/features.md).

## Coming from OSRS Map Companion

Drop luck used to be part of [OSRS Map Companion](https://github.com/plbolduc/osrs-map-companion).
The first time you log in with this plugin, it copies each character's kill log from the
companion, so your history comes with you. The companion's copy is left as it was.

If you use the companion's map at [osrs-map.com](https://osrs-map.com) and share your loot there,
keep both plugins on: this one hands its totals to the companion inside RuneLite, and the companion
sends them under its own sharing settings, exactly as before. This plugin never sends anything
itself.

## Settings

- **Drop luck in chat**: the line in the game chat when a rated drop lands. On by default.
- **Forget kill log**, at the bottom of the sidebar, clears every kill and drop counted for the
  character you are logged in as. It asks first, and cannot be undone.

Kills are counted on normal members worlds only. Seasonal, Deadman, PvP arena and other special
worlds are not, and the sidebar says so while you are on one.

## Help and feedback

Found a bug, or have an idea? [Open an issue](https://github.com/plbolduc/osrs-map-drop-luck/issues)
with what you did and what you expected to happen.

## Licence

BSD 2-Clause; see [LICENSE](LICENSE) and [NOTICE](NOTICE) for bundled third-party notices.
The drop rates in `src/main/resources/unique-rates.json` are transcribed from the OSRS Wiki,
CC BY-NC-SA 3.0.
