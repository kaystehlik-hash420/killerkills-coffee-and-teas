# Killerkill's coffee and tea's

Cozy tea for Fabric on Minecraft 26.3. Shared logic is in `common`. `fabric` holds the entrypoint, grass-seed loot, and game tests.

Based on the [MultiLoader template](https://github.com/jaredlll08/MultiLoader-Template) branch `26.3`.

Mappings are Mojang's official names, which Fabric Loom uses by default. Parchment has no published 26.3 export.

Gradle itself must run on Java 25.

```
./gradlew build
./gradlew :fabric:runServer
./gradlew :fabric:runGametest
./gradlew :fabric:runClient
```

Fabric's dedicated server writes `eula=false` on the first launch. Set `eula=true` in `fabric/runs/server/eula.txt` (and `fabric/runs/gametest/eula.txt` for game tests) and run the task again.

Kettle recipe: 6 iron ingots around a bucket (`I I` / `IBI` / `III`). Three bricks in a U make 4 mugs. Effect lengths live in `TeaEffects`.
