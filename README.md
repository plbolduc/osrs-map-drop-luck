# OSRS Map Drop Luck

See how lucky or dry you are on the monster you are killing. Everything stays on your computer.

<p>
  <img src="docs/mockups/sidebar-drop-luck.png" width="225" alt="Drop luck for Nex after 212 recorded kills: Any unique first, 1 in 43 plus 10% as MVP, three had and marked Dry, then each unique with its wiki rate and how many you have had. Under them: Dry, overall and now; had 3 where about 5.4 is usual; 75 kills since the last, drier than 86% of players; a 93% chance in the next 100 kills. At the bottom, 2,972 kills of 5 monsters counted, and Forget kill log.">
</p>

## The card

The card opens on the monster you are killing. Each drop shows its wiki rate and how many you have
had. **Any unique** adds up a boss's uniques. Under them: how your luck compares with other
players, and your chance in the next 100 kills. Press the monster's name to fold the card.

<p>
  <img src="docs/mockups/sidebar-drop-luck-folded.png" width="225" alt="The Nex card folded to one line: Dry, overall and now.">
</p>

## All monsters

Every monster you have killed, by most recent, most killed or driest. **Dry now** marks the ones you
are dry on right now. Pin a drop to keep it on the card.

<p>
  <img src="docs/mockups/sidebar-drop-luck-list.png" width="225" alt="All monsters: Nex marked Dry now, the Abyssal demon with its whip, Barrows and Cerberus marked Very dry now, and Vorkath with nothing yet.">
</p>

## While you kill

A small box shows the kills since your last drop, in amber when you are dry and red when very dry.
Hover it for the details. It shows only while you are killing a monster with rare drops.

<p>
  <img src="docs/mockups/infobox-drop-luck.png" width="253" alt="The box over the game: the vambraces picture with 75 in amber, and its tooltip: Nex, Any unique, 75 kills since the last, drier than 86% of players.">
</p>

When a rare drop lands, a chat line says how lucky it was:

<p>
  <img src="docs/mockups/chat-drop-luck.png" width="455" alt="Drop luck: Abyssal whip after 780 recorded kills, drier than 78% of players.">
</p>

## Coming from OSRS Map Companion

Drop luck used to be part of [OSRS Map Companion](https://github.com/plbolduc/osrs-map-companion).
This plugin copies your kill history from it the first time you log in.

If you share loot on [osrs-map.com](https://osrs-map.com), keep both plugins on. This plugin passes
its counts to the companion inside RuneLite, and the companion shares them as before.

## Good to know

- Only normal members worlds count.
- Pets count, a group boss counts your share of each kill, and Slayer-boosted drops use both rates.
  The full rules are in [docs/features.md](docs/features.md).
- **Forget kill log** clears the character you are logged in as. It cannot be undone.
- The Gauntlet, Tempoross and Wintertodt count too. The Chambers of Xeric and the Tombs of Amascut
  count each raid by its points; a Tombs team raid needs the Tombs of Amascut plugin on. Tempoross,
  Wintertodt, Barrows and the raids need RuneLite's Loot Tracker on. Theatre of Blood is not counted.

## Help and feedback

Found a bug, or have an idea? [Open an issue](https://github.com/plbolduc/osrs-map-drop-luck/issues).

## Licence

BSD 2-Clause; see [LICENSE](LICENSE) and [NOTICE](NOTICE). Drop rates are from the OSRS Wiki,
CC BY-NC-SA 3.0.
