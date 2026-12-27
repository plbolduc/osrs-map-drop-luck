# Plugin Hub submission

**Submitted 10 December 2026** as [runelite/plugin-hub#22172](https://github.com/runelite/plugin-hub/pull/22172), at
`33fc029`; the Hub's build passed. It is OSRS Map Companion's Drop luck on its own, for a player who
does not use the map. It was first meant to take the feature out of the companion, which was near the
size the Hub reviews automatically. Since 20 December the companion keeps Drop luck too, so neither
plugin waits for the other.

## Submit

1. Identify the reviewed release commit on the public `plbolduc/osrs-map-drop-luck` master branch.
   After a squash merge, use the resulting commit on `master`. The PR branch tip has a different
   SHA. Check out the release commit in a clean worktree and read its full SHA with
   `git rev-parse HEAD`. Preserve the commits used by existing releases and pending submissions.
2. Fork [runelite/plugin-hub](https://github.com/runelite/plugin-hub) and create a branch.
3. Add `plugins/osrs-map-drop-luck` (no extension):

   ```properties
   repository=https://github.com/plbolduc/osrs-map-drop-luck.git
   commit=<reviewed 40-character SHA>
   ```

   No `warning=`: the plugin makes no network request, which `OfflineTest` holds it to.
4. Open a PR titled **Add Drop Luck**. Its description only describes the plugin, in a sentence, with
   the source link: the reviewers read the code, and the notes below are for them here.
5. Address reviewer feedback here, then update `commit=` in the same Hub PR.

The root `runelite-plugin.properties` declares `build=standard`. The root icon is the ring of
wealth's item picture, 32×32, inside the Hub's 48×72. See the Hub's
[submission instructions](https://github.com/runelite/plugin-hub#submitting-a-plugin).

## Reviewer notes

The plugin reads loot, chat and hitsplat events and three game values (the Slayer task's counter,
the six Barrows brothers' killed flags and the easy Kourend & Kebos diary), keeps a kill log in its
own RuneLite config group, `mapdropluck`, under the RuneScape profile, and draws a sidebar card and
one `InfoBox` while a monster with rated drops is being killed. It takes no game action and sends
nothing over the network.

Three things touch OSRS Map Companion, by the same author:

- `CompanionHistory` reads the companion's config group, `mapcompanion`, once per character, to copy
  the kill log that plugin kept before this one existed. It never writes there.
- `CompanionBridge` posts one `PluginMessage` at start-up, `ready` in namespace `mapdropluck`, and
  listens in `mapcompanion`. It would hand the totals to a companion that answers `hello`; no released
  one does. See [Companion bridge](companion-bridge.md).
- `DropLuckPlugin` asks `PluginManager` whether the companion is enabled and reads two of its settings,
  so a player running both gets one chat line and one box.

Saved state is written at most every thirty seconds, and on logout, character change, `shutDown` and
`ClientShutdown`. Game state is read on the client thread and Swing is touched on the EDT. No
reflection, threads, `Thread.sleep`, new `OkHttpClient` or new `Gson`: the injected `Gson` builds the
bridge's JSON. The standard Hub template compiles and packages `src/main` with Java 11; tests are
outside it.

## Before submission

- [x] Read the description and tags as a player searching the Hub would: `description=` and `tags=`
      in `runelite-plugin.properties`, and the same on `DropLuckPlugin`'s `@PluginDescriptor`.
- [x] Run `./gradlew clean build -PruneLiteVersion=1.13.10` from a clean checkout.
      Recheck the Hub's [current client version](https://github.com/runelite/plugin-hub/blob/master/runelite.version).
- [x] Verify production sources against the Hub's
      [standard template](https://github.com/runelite/plugin-hub-tooling/blob/v4/package/src/main/resources/net/runelite/pluginhub/packager/standard-build.gradle).
- [ ] Run the checks under *This plugin's own* in [Live checks](live-checks.md) in a logged-in client.
- [x] Make the repository public. Pin the SHA in the Hub file when submitting.

## Standard build rehearsal

On 10 December 2026, at `8620627`, against the Hub's `runelite.version` of 1.13.10 and
plugin-hub-tooling `v4`:

- `git archive` of the commit into a scratch folder, with the template's `standard-build.gradle` and
  `standard-settings.gradle` copied over this repository's own. An init script stood in for the
  Hub's `target_init.gradle`: the same pin of `client`, `runelite-api` and `http-api` to 1.13.10,
  and a Java 11 toolchain, since this Gradle cannot itself run on Java 11 as the Hub's 8.10 does.
  The Hub's API recorder was not run.
- It built: `client -> 1.13.10`, Lombok 1.18.30, bytecode version 55 (Java 11), a 136 KB jar with
  the same 64 entries as this repository's own build.
- The compiled classes call nothing on the Hub's `disallowed-apis.txt`, and no thread, reflection
  or network API: the only `java.lang.reflect` is the `Type` Gson reads the saved log by.
- `./gradlew clean build -PruneLiteVersion=1.13.10`: 184 tests, none failed or skipped.
- Every `.gradle` line is under 120 characters, and the icon is 1.8 KB.

CI builds at 1.13.10 since, the Hub's version that day. Recheck both before submitting a later commit.
