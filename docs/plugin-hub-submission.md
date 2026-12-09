# Plugin Hub submission

**Not submitted yet.** This plugin is Drop luck moved out of OSRS Map Companion, so the companion has
room to grow under the size the Hub reviews automatically. It goes to the Hub first; the companion's
release that stops keeping its own log follows only once this one is live, as
[Companion bridge](companion-bridge.md#release-order) explains.

## Submit

1. Push the reviewed plugin commit to the public repository `plbolduc/osrs-map-drop-luck`. Confirm a
   clean checkout and read its full SHA with `git rev-parse HEAD`.
2. Fork [runelite/plugin-hub](https://github.com/runelite/plugin-hub) and create a branch.
3. Add `plugins/osrs-map-drop-luck` (no extension):

   ```properties
   repository=https://github.com/plbolduc/osrs-map-drop-luck.git
   commit=<reviewed 40-character SHA>
   ```

   No `warning=`: the plugin makes no network request, which `OfflineTest` holds it to.
4. Open a PR titled **Add OSRS Map Drop Luck**. Its description is public, so keep it short: what the
   plugin does in a line, and that it is Drop luck moving out of OSRS Map Companion, which reads its
   history once and hands it totals through `PluginMessage`. Validation results and live checks stay
   in this repository.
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

Two things touch OSRS Map Companion, by the same author:

- `CompanionHistory` reads the companion's config group, `mapcompanion`, once per character, to copy
  the kill log that plugin kept before this one existed. It never writes there.
- `CompanionBridge` posts `PluginMessage`s in namespace `mapdropluck` and listens in `mapcompanion`,
  inside the client: after the companion says `hello`, the totals as JSON on a change and every ten
  ticks. The companion sends them to its map under its own sharing settings and Hub warning.
  `DropLuckPlugin` also asks `PluginManager` whether the companion is enabled, so a drop is not
  announced twice while an older companion prints its own line.

Saved state is written at most every thirty seconds, and on logout, character change, `shutDown` and
`ClientShutdown`. Game state is read on the client thread and Swing is touched on the EDT. No
reflection, threads, `Thread.sleep`, new `OkHttpClient` or new `Gson`: the injected `Gson` builds the
bridge's JSON. The standard Hub template compiles and packages `src/main` with Java 11; tests are
outside it.

## Before submission

- [ ] Read the description and tags as a player searching the Hub would: `description=` and `tags=`
      in `runelite-plugin.properties`, and the same on `DropLuckPlugin`'s `@PluginDescriptor`.
- [ ] Run `./gradlew clean build -PruneLiteVersion=1.13.4` from a clean checkout.
      Recheck the Hub's [current client version](https://github.com/runelite/plugin-hub/blob/master/runelite.version).
- [ ] Verify production sources against the Hub's
      [standard template](https://github.com/runelite/plugin-hub-tooling/blob/v4/package/src/main/resources/net/runelite/pluginhub/packager/standard-build.gradle).
- [ ] Run the checks under *This plugin's own* in [Live checks](live-checks.md) in a logged-in client.
- [ ] Make the repository public and pin the pushed SHA.
