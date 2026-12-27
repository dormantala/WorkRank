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

## Current implementation
- A configurable **R** key opens the WorkRank client screen (the key can be changed in Controls).
- Create a named list and add work entries with a player nickname.
- The add-entry screen closes before capture; after a clean world frame is rendered, the current game view is saved as a PNG.
- Images are stored locally in `.minecraft/config/workrank/screenshots/`.
- Project and tournament progress are persisted as JSON in `.minecraft/config/workrank/project.json`.
- The ranking screen lets the user choose the better work in each pair and proceed through places.
- Each unordered pair is compared at most once.
- Places with skipped/previously compared pairs are marked undetermined; uncertainty propagates to lower places.
- Clearing a list requires confirmation.
- JUnit tests cover pair-key symmetry and the no-repeat ranking flow.

## Development status
The first client screens, key binding, local screenshot capture, JSON persistence, ranking engine, and basic tests are committed. Screenshot thumbnails in comparison screens and a verified successful CI build are still outstanding.
