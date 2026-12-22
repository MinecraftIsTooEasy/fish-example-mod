# Fish Example Mod

A starter mod for MITE R195 and R196 using FishLoader and Fish Loom. It includes common, client, and dedicated server entry points, example Mixins, and an access widener.

## Build and run

Install **JDK 25** and run these commands from the project root. The first build requires an internet connection. On Windows, use `gradlew.bat` in place of `./gradlew`.

```sh
./gradlew build
./gradlew runClient
```

The default build targets **MITE R196** with MCP mappings and produces `build/libs/examplemod-1.0.0.jar`.

## Make it your own

1. Set your mod ID, name, version, Maven group, and archive name in [gradle.properties](gradle.properties).
2. Rename the [Java package](src/main/java/com/example) and update the entry points in [fish.mod.json](src/main/resources/fish.mod.json) and the package in [the Mixin configuration](src/main/resources/examplemod.mixins.json).
3. Rename the `examplemod` assets directory, Mixin configuration, and access widener to match your mod ID. Update their paths, author, and description in `fish.mod.json`.
4. Update `ExampleMod.MOD_ID` and replace the `examplemod` prefix in both Java translation keys and language files.

To target **MITE R195**, change both settings in `gradle.properties` and reload Gradle.

```properties
minecraft_version=195
mcp_mappings=195+build.1
```

## License

[CC0 1.0](LICENSE)
