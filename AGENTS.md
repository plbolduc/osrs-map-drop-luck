# Notes for coding agents

Read [`CONTRIBUTING.md`](CONTRIBUTING.md) before changing anything. Its section **Rules a
change must keep** applies to every change here: what the Plugin Hub allows, which thread owns
what, that nothing leaves the machine, and how to commit.

- **Done means** `./gradlew clean build -PruneLiteVersion=1.13.10` passes, and a test added for a
  fix fails when the fix is reverted.
- **This plugin talks to no server.** `OfflineTest` holds it to that. Anything that would need the
  network belongs in OSRS Map Companion, through [the bridge](docs/companion-bridge.md).
- **It is Drop luck, moved out of OSRS Map Companion.** The card, the odds and the log are that
  plugin's code, and the map's `lib/drop-luck.ts` mirrors the arithmetic. A change to a rate, a
  threshold or a sentence is a change to all of them while the companion keeps its own copy; a
  change to `DropLuckWire` or the bridge's messages is a change to the companion's receiver.
- **The plugin's game readers are unverified until seen in a live client.** A green build does not
  prove an id, a varbit or an event order; [`docs/live-checks.md`](docs/live-checks.md) lists
  what still needs checking in game.
- **The history is public, so a pull request made here is clean before it is pushed.** Commits
  follow CONTRIBUTING's *Commits*. Every commit is one change a reviewer can read in one sitting,
  and builds and passes on its own. Fixups are folded into the commit they fix before the first
  push. A pushed branch is not rewritten without the owner's say.
- **What a pull request says is public, here and in runelite/plugin-hub, so it is short.** Its
  title and description say what changed, in a line or a short list, plus only what a reviewer
  needs besides. Test runs, live-check status and what was not tested stay out of it.
- **The README is the Plugin Hub page:** CONTRIBUTING's section of that name. When a change adds,
  removes or alters a player-facing feature, control or default, review the README and
  [`docs/features.md`](docs/features.md) in the same pull request.
- **Ask before** pushing, opening a Plugin Hub pull request, or anything else that leaves this
  checkout.
