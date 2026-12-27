# WorkRank

WorkRank is a client-side Fabric mod for Minecraft 26.3. It helps manually rank player-submitted builds using sequential King-of-the-Hill comparisons.

## Build
- Minecraft: 26.3
- Java: 25
- Fabric Loader: 0.19.5+
- Fabric API: 0.170.0+26.3
- Fabric Loom: 1.18.2
- Gradle: 9.7.1

Run `gradle build`. The distributable JAR is written to `build/libs/`.

Minecraft 26.x uses the unobfuscated/no-remap Loom setup: the project uses `net.fabricmc.fabric-loom`, plain `implementation` dependencies, and Java 25.

## Current implementation
- A configurable **R** key opens the WorkRank client screen (the key can be changed in Controls).
- Create a named list and add work entries with a player nickname.
- The add-entry screen closes before capture; after a clean world frame is rendered, the current game view is saved as a PNG.
- Images are stored locally in `.minecraft/config/workrank/screenshots/`.
- Captured images appear as thumbnails in the list, side-by-side during comparisons, and in the final ranking.
- Project and tournament progress are persisted as JSON in `.minecraft/config/workrank/project.json`.
- The ranking screen lets the user choose the better work in each pair and proceed through places.
- Each unordered pair is compared at most once.
- If evaluation is stopped mid-pass, the current provisional leader stays first in the unfinished group and all unfinished places are marked undetermined.
- Places with skipped/previously compared pairs are marked undetermined; uncertainty propagates to lower places.
- Clearing a list requires confirmation.
- JUnit tests cover pair-key symmetry, complete no-repeat ranking, and early stopping.

## Development status
The first client screens, key binding, local screenshot capture, screenshot previews, JSON persistence, ranking engine, and basic tests are committed. A successful CI build has not yet been observed; GitHub Actions has returned no workflow runs for recent pushes.
