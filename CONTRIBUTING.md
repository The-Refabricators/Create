# Contributing to Create Refabricated

Create Refabricated is an unofficial Fabric 1.21.1 port of Create 6.0.10.0. Contributions are
welcome.

## Issues and pull requests

- Report bugs and crashes at <https://github.com/The-Refabricators/Create/issues>.
- Open pull requests against `port/fabric/1.21.1`, the default branch of this fork.
- Keep changes focused on the Fabric port, upstream compatibility or documentation. Avoid
  unrelated refactors so upstream Create changes remain easy to follow.

## Development workflow

Requires JDK 21. The Gradle wrapper is included.

```bash
./gradlew build
./gradlew runDatagen
./gradlew runGametestServer
```

Before submitting a change:

- Compile and package with `./gradlew build`.
- Run `./gradlew runGametestServer` when touching gameplay logic.
- Run `./gradlew runDatagen` when changing recipes, tags, loot tables, models or data conditions,
  and commit the regenerated files under `src/generated/resources` (the `.cache` directory is
  ignored).
- Follow the existing code style and keep Fabric/Porting Lib API boundaries clean.
- Mention any manual game testing or addon testing in the pull request.

## Licensing

By contributing, you agree that your changes are made under the MIT License in [LICENSE](LICENSE),
consistent with upstream Create. Textures and other assets remain subject to the upstream Create
license and credits.
