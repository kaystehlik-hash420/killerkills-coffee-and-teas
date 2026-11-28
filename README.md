# Killerkill's coffee and tea's

Cozy tea for NeoForge and Fabric, on Minecraft 26.3. One codebase: shared logic in `common`, loader entrypoints in `neoforge` and `fabric`. Based on the [MultiLoader template](https://github.com/jaredlll08/MultiLoader-Template) (branch `26.3`).

Mappings are Mojang's official names (NeoForm for the common and NeoForge projects, Fabric Loom's default for Fabric). Parchment has no published 26.3 export.

Requires Java 25 to run Gradle (Loom and ModDevGradle will not configure on an older JVM).

```
./gradlew build
./gradlew :neoforge:runServer
./gradlew :fabric:runServer
./gradlew :neoforge:runClient
./gradlew :fabric:runClient
```
