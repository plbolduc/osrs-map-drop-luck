<!-- Copyright (c) 2026, pbolduc. All rights reserved. SPDX-License-Identifier: BSD-2-Clause -->
# Contributing

## Building and running

```sh
./gradlew clean build -PruneLiteVersion=1.13.10
./gradlew runClient
```

On Windows use `gradlew.bat`; PowerShell needs `'-PruneLiteVersion=1.13.10'` quoted. The build
fetches a Java 11 toolchain, and the Plugin Hub uses its own standard build and client version.
Do not compile with a newer JDK yourself: Lombok fails on it with an error about javac internals
rather than the version. `.github/workflows/ci.yml` runs the same build on every push, and on a
pull request from a fork.

`./gradlew runClient` starts RuneLite with this plugin loaded and assertions enabled. Log in and
perform game actions yourself. IntelliJ also has checked-in Run client, Run client (Gradle) and
All tests configurations under `.run`. All tests is headless; the client configurations are not.

## Changing the plugin

This repository keeps OSRS Map Companion's conventions, so a change can move between the two.
Follow [RuneLite's code conventions](https://github.com/runelite/runelite/wiki/Code-Conventions):
tabs, braces on the next line, braces around conditional bodies, one logical import block, and
one extra tab inside multiline annotations. Keep annotations on their own lines. `.editorconfig`
records the indentation and line endings. New source files carry this repository's BSD notice from
`LICENSE` before the package declaration.

For the brace and whitespace pass, Artistic Style 3.6.18 accepts the checked-in options:

```sh
astyle --options=.astylerc --recursive 'src/*.java'
```

Do not put source-format changes into the same commit as a behaviour change.

Non-obvious files open with a comment explaining their purpose and constraints. Inline comments
explain decisions, not mechanics. Keep measurements and bug history in a commit or the matching
document; keep the comment about the current rule.

## Rules a change must keep

**Nothing leaves the machine.** The plugin makes no network request, and the README says so to
players choosing it. `OfflineTest` reads the source for anything that could open a connection. A
feature that needs the network belongs in OSRS Map Companion, which has the consent, the sharing
settings and the Hub warning for it.

**What the Plugin Hub allows.** No reflection, `Thread.sleep`, `Thread.interrupt`, threads of the
plugin's own, `KeyboardFocusManager`, or new `Gson` instances. Nothing automates input, and the
plugin takes no game action. It uses none of RuneLite's restricted APIs either, because a single
use puts every future update under manual review. See RuneLite's
[rejected and restricted features](https://github.com/runelite/runelite/wiki/Rejected-or-Rolled-Back-Features).

**Threads.** Game state is read and changed on the client thread, Swing on the EDT. `shutDown`
runs on the EDT while a game tick may still be running, so anything a tick owns is reset through
`clientThread.invoke`. A field written on one thread and read on another needs a lock, `volatile`
or a hand-off.

**Answers with confidence.** For a moment after a login every varbit reads zero. A reader that
cannot know yet answers "unknown", never "not done"; `DropLuckPlugin.SETTLE_TICKS` is that window.

**Game ids.** Every game id the plugin reads is the client's own `net.runelite.api.gameval`
constant where the client has one. The collection log's enum and param ids, which it has none for,
are named constants in `CollectionItemCatalog`, whose count floors refuse a reading that collapses.

**Saved state.** RuneLite syncs config and announces every write to every plugin, so the kill log
is written at most every thirty seconds. Every way a session ends must write what is pending:
logout, a character switch, `shutDown`, and `ClientShutdown`, because closing RuneLite does not
call `shutDown`. The config group, `mapdropluck`, and the keys in `LootLog` are where every
player's log lives: renaming one loses every log. OSRS Map Companion also reads the log, the pin and
the diary reading there by those names, to start a character it has no log for from this one's.

**The companion's copy.** OSRS Map Companion keeps the whole feature too, so a change to a rule here
is made there as well, with its test, and the other way round. `monster-pictures.txt` is the
companion's list of monster pictures, row for row. `unique-rates.json`, `DropOdds` and
`DropLuckView` also have twins in the map's `lib/drop-luck.ts`, and changes to them ship together.
`DropLuckWire`'s field names are the map's wire format: [the bridge](docs/companion-bridge.md) is the
contract for them, `CompanionBridgeTest` holds this side of it, and its fixture also lives in the
companion's tests. Refresh both copies in the same change.

**Tests.** A test for a fix must fail when the fix is reverted, so revert it once and check. Do
not delete, skip or loosen a test to make it pass. Rewrite one only when the behaviour changed on
purpose, and say why in the test.

**The README is the Plugin Hub page.** RuneLite publishes it at the pinned commit, so it is the
first thing a player reads about the plugin. Keep it short and plain: what the plugin does in a
sentence, pictures before paragraphs, and the details in `docs/`. A change that alters what a
player sees updates its picture in the same pull request, and pictures use made-up characters.
`./gradlew readmeShots` paints them; `docs/review-evidence/` records how each was made.

## Commits and pull requests

**Before pushing.** Name the branch after the change, for example `fix/raid-counts`. Give
each commit one purpose and keep formatting separate from behaviour. Fold local fixes into the
commit they correct before the first push. Each commit should build and pass on its own. Use
your GitHub noreply address. Get the owner's explicit approval before rewriting a pushed branch.

**Commit subjects and PR titles.** Start with an imperative verb, name the affected feature and
describe the result. Skip `feat:` and `fix:` prefixes. A reader scanning the log should be able to
tell the changes apart. Use a body when the reason or a trade-off would be hard to see in the diff.

- `Show each raid reward with its own drop count`
- `Keep search focused when a kill updates the list`
- `Count each Royal Titans fight once`

**PR descriptions.** Group related commits, tests and documentation in one PR. Say what changed
in a sentence or a few bullets. Flag anything a reviewer needs to check, such as a change to
saved kill logs, drop rates or the Companion bridge. Keep test results and outstanding live checks
out of the PR description. For `runelite/plugin-hub`, follow the
[submission guide](docs/plugin-hub-submission.md#submit). Read the title and description once
more before opening the PR.

**Review comments and replies.** Point to the specific behaviour and its effect. Answer the
question directly, link the relevant code or commit when useful, and say what remains open.
For example, “Both bosses used to count towards the total. The log now counts the fight once.”
Only claim checks you actually ran.

**Attribution.** Keep co-author credits accurate when combining commits. Describe AI assistance
honestly when asked or when a project requires disclosure. Keep prompts, chat transcripts,
private paths and credentials out of commits, PRs and comments.

**Merging here.** Use **Squash and merge** with the reviewed PR title as the subject. Start with
an empty body, add any essential rationale and preserve credit for contributors. Check the
preview before merging. The original branch commits and discussion can still be read in the PR.
