# Companion bridge

How this plugin can hand its kill-log totals to OSRS Map Companion, inside the client.
`CompanionBridge` is this side of it, and its tests are `CompanionBridgeTest`.

**No released companion listens.** It keeps a log of its own, as this plugin does, and that is the one
it shares on osrs-map.com. Its side of the bridge was written and then taken out on 20 December 2026,
before any release. Until a companion says `hello`, this plugin builds nothing for it.

## Why there is a bridge at all

Drop luck began inside the companion, which sends the log's totals to the map with every snapshot.
The plan was for the log to live only here, which would leave the companion nothing to send unless
something handed it the totals. This plugin must not send them itself: it promises to reach no server
(`OfflineTest`), and the companion already has the player's consent, sharing settings, size limits
and Hub warning for exactly this data. So the totals would travel inside the client.

## The messages

RuneLite's `PluginMessage`, on the client's own event bus. Only plugins in the same client hear it.
Data is JSON strings and plain numbers, never objects: each plugin has its own class loader, so a
class of one means nothing to the other.

| From | Namespace | Name | When | Data |
| --- | --- | --- | --- | --- |
| Drop luck | `mapdropluck` | `ready` | at start-up | none |
| Companion | `mapcompanion` | `hello` | at its start-up, and in answer to `ready` | none |
| Companion | `mapcompanion` | `bye` | at its shut-down | none |
| Drop luck | `mapdropluck` | `loot` | after `hello`: on a change, and every ten ticks | below |

`loot` carries:

- `version`: `1`. Raised only for a change an older companion would misread; adding a key is not one.
- **filteredPins** is true when the pet-free reading also omits pet pins. A companion reading an
  older message drops its pin while pets are private.
- `builtAtMs`: when the totals were built, in epoch milliseconds. The companion adds the time since
  to each `lastKillMsAgo`, so the age it sends is the age when it sends.
- `withPets` and `withoutPets`: the totals as JSON in the companion's `CompanionSnapshot.Loot`
  shape, with and without pet rows and pet fingerprints. The companion picks by its own pet sharing
  choice. Both are absent when there is nothing to send: no kills yet, no character, or a world the
  log does not count. The companion then sends no loot.

Each drop row also carries `collection`, true for a row no rate prices. The companion's trimmer cuts
those rows first and keeps `dropsComplete` true while it cut only those; it does not pass the field
on to the map. Monsters arrive in the order the map's cap keeps, with one row past
`DropLuckWire.MAX_NPCS` when there are more, which is how the companion learns the list was cut.

## What each side promises

This plugin builds nothing until it has heard `hello`, so a player without the companion pays
nothing for the bridge. With a listener, changed totals or a pin change go on the next tick.
An unchanged log is sent only at the ten-tick heartbeat. Chat announcements do not decide
when a message goes out. It never sends the totals over the network. It reads the companion's settings
only to copy a character's history once (`CompanionHistory`) and to see whether the companion shows
its own chat line and box.

A companion that listens keeps no kill log of its own: it says `hello`, keeps the latest `loot`, and
sends it under its `shareLoot` setting. It leaves its old `lootLogV2` values in place, so a player
who installs this plugin later still has a history to copy.
