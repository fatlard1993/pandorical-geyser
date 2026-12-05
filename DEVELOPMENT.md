# Pandorical Geyser - Development Guide

For what the mod is and how it plays, see [README.md](README.md).

## Building

Pandorical builds as part of this one, from `../pandorical` beside it (see `settings.gradle`). `./gradlew runServer` starts a dev server; put Geyser-Fabric and Floodgate in `run/mods` first.

`./gradlew verify` builds and runs the gametests on a headless server (`./gradlew runGameTest` runs them alone; `-Ptest.level=full` is the thorough run). They run with Geyser's API and no Geyser, as a server whose Geyser didn't start: the mod loads, its registry sync hack binds, a Bedrock check that fails takes the player as Java, and the vanilla models and Bedrock texture names are in the jar. What needs Geyser running and a Bedrock client isn't covered.

## Checking how blocks come out

`tools/bedrock-check` draws every block this mod converts beside the Java model it came from, in [Blockbench](https://www.blockbench.net)'s web build, and reports any that differ. Blockbench draws Bedrock geometry the way Bedrock does, so this checks the conversion without a Bedrock client.

1. Start the dev server once with the export on, with the mods to check in `run/mods`:
   `JAVA_TOOL_OPTIONS=-Dpandorical-geyser.export=true ./gradlew runServer`. It writes `run/pandorical-geyser/export`.
2. In `tools/bedrock-check`, `npm install`, then
   `node check.cjs ../../run/pandorical-geyser/export <minecraft client jar> out`. The client jar (Loom keeps one under `~/.gradle/caches/fabric-loom/<version>/minecraft-client-only.jar`) supplies vanilla textures.
3. `out/report.md` lists each drawing compared; any that differ get an image, Java on the left, Bedrock on the right. The exit status is the number that differ. Looks that differ only in which textures fill the same faces (a door in every wood) are drawn once, so a large suite takes hours rather than days; the optional last argument checks only states whose name contains it, such as a mod's namespace.

The Java side is turned by Blockbench's own quarter turns, piece by piece, and under uvlock given the UVs Java's uvlock gives, worked out in the check: never by this mod's code, so a mistake in its rotations can't copy itself into the reference. Skipped and listed: z turns, uvlock on a face whose UVs aren't its position's, and a quarter turn of an element angled on two axes. Headless Chrome needs a few system libraries (on Ubuntu: `libatk1.0-0t64 libatk-bridge2.0-0t64 libcups2t64 libxkbcommon0 libxcomposite1 libxdamage1 libxfixes3 libxrandr2 libgbm1 libpango-1.0-0 libasound2t64 libnss3`).
