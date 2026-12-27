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
- Work entries store a UUID, player nickname, and local screenshot path.
- Project and tournament progress are persisted as JSON in `.minecraft/config/workrank/project.json`.
- Screenshot files are intended for `.minecraft/config/workrank/screenshots/`.
- The ranking engine runs one King-of-the-Hill pass per place. Each pass removes its winner before the next pass, so every unordered pair is compared at most once.
- A final remaining entry receives the last place by elimination.
- Places with skipped/previously compared pairs are marked undetermined; unfinished entries are also shown as undetermined.
- JUnit tests cover pair-key symmetry and the no-repeat ranking flow.

## Development status
The data model, local JSON store, ranking engine, and initial tests are in place. The Minecraft screens, in-game screenshot capture, and full interaction flow are the next implementation steps. A successful CI build has not yet been observed.
