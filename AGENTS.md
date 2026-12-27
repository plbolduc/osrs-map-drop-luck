# Notes for coding agents

Read [`CONTRIBUTING.md`](CONTRIBUTING.md) before changing anything. Follow **Rules a change
must keep** and [Commits and pull requests](CONTRIBUTING.md#commits-and-pull-requests).

- **Done means** `./gradlew clean build -PruneLiteVersion=1.13.10` passes, and a test added for a
  fix fails when the fix is reverted.
- **This plugin talks to no server.** `OfflineTest` holds it to that. Anything that would need the
  network belongs in OSRS Map Companion.
- **It is OSRS Map Companion's Drop luck, on its own.** Both plugins keep the whole feature. The
  card, the odds and the log are the same code in two styles, and the map's `lib/drop-luck.ts`
  mirrors the arithmetic. A change to a rate, a threshold, a rule or a sentence is a change to all
  of them, with its test in both plugins.
- **The plugin's game readers are unverified until seen in a live client.** A green build does not
  prove an id, a varbit or an event order; [`docs/live-checks.md`](docs/live-checks.md) lists
  what still needs checking in game.
- **Write for the reviewer.** Read the staged diff before writing a commit and the full branch
  diff before drafting a PR. Use a concrete subject such as `Count each Royal Titans fight once`.
  Read the review thread before replying and answer the specific question. Keep prompts, session
  logs, private details and canned summaries out of public text. Preserve accurate attribution.
- **Clean up before the first push.** Fold local fixups into the change they belong to. Leave
  published history alone unless the owner explicitly authorizes a rewrite of that branch.
- **When asked to merge here, use Squash and merge.** Use the reviewed PR title as the subject
  and check the final message for copied commit lists and missing co-author credits. For a
  Plugin Hub update, use the [submission guide](docs/plugin-hub-submission.md#submit).
- **The README is the Plugin Hub page:** CONTRIBUTING's section of that name. When a change adds,
  removes or alters a player-facing feature, control or default, review the README and
  [`docs/features.md`](docs/features.md) in the same pull request.
- **Ask before** pushing, opening a Plugin Hub pull request, or anything else that leaves this
  checkout.
