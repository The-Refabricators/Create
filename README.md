<h1 align="center">
  <img src=".github/logo.png" alt="Create Refabricated" width="220">
</h1>

<div align="center">

[![github](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/available/github_vector.svg)](https://github.com/The-Refabricators/Create)

![fabric](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/supported/fabric_vector.svg)

![minecraft](https://img.shields.io/badge/Minecraft-1.21.1-62b47a?style=flat-square)
![java](https://img.shields.io/badge/Java-21-orange?style=flat-square)

</div>

**Create Refabricated** is an unofficial Fabric 1.21.1 port of
[Create](https://github.com/Creators-of-Create/Create) 6.0.0.0, bringing its kinetic contraptions,
fluid logistics, trains, automation and visual in-game documentation to Fabric.

## What is Create Refabricated?

Create is a mod about building tools, contraptions and aesthetic automation. Instead of burying
mechanics in menus, it lets you build machines out of shafts, cogwheels, belts, pumps, deployers,
trains and more, then explains them in-game with **Ponder**.

Refabricated keeps the full 6.0.0.0 content set and runs it on Fabric API and the bundled Fabric
ports of Porting Lib, Ponder, Flywheel and Registrate.

## How do I use it?

1. Install **Minecraft 1.21.1**, **Fabric Loader 0.16.10+**, **Java 21** and **Fabric API 0.116.1+**.
2. Download the latest jar from the
   [releases page](https://github.com/The-Refabricators/Create/releases) and put it in your `mods`
   folder. Porting Lib, Ponder, Flywheel, Registrate, Forge Config API Port and the other runtime
   libraries are bundled inside the jar.
3. Optionally add any of the supported integrations below. The mod works without them.
4. Existing Create blocks, items, fluids and recipes keep their `create:` ids. The port also reads
   legacy Create fluid NBT and old deployer item NBT from 1.20.1 structures and schematics.

## Supported versions

| Minecraft | Fabric | Quilt |
| --- | :---: | :---: |
| 1.21.1 | ✅ | not tested |

Required mods: [Fabric API](https://modrinth.com/mod/fabric-api) `0.116.1+`. Everything else the mod needs is
bundled inside the mod jar. Fresh Fabric worlds and datapacks are supported; see
[DIFFERENCES.md](DIFFERENCES.md) for the full list of port details.

## Optional integrations

| Mod | Version used in development | What it adds |
|---|---|---|
| JEI (Fabric) | 19.21.0.247 | Recipe categories for Create machines and sequenced assembly |
| EMI (Fabric) | 1.1.20+1.21.1 | Recipe categories and recipe tree support |
| REI (Fabric) | 16.0.799 | Recipe categories for Create machines |
| CC:Tweaked | 1.115.1 | Computer and turtle integration for displays, boards and sequencers |
| FTB Chunks / Teams / Library | 2001.3.1 / 2001.3.0 / 2001.2.4 | Claim-protected Create interactions |
| Mod Menu | 11.0.3 | In-game Create config entry point |
| Trinkets (+ CCA) | 3.10.0 (+ 6.1.2) | Goggles in the Trinkets head slot |
| Sodium | mc1.21.1-0.6.9-fabric | Rendering compatibility |

Other optional-mod recipes and compatibility hooks are gated with Fabric resource conditions and
activate only when the matching Fabric mod and resources are present.

## Building from source

Requires JDK 21. The Gradle wrapper is included.

```bash
./gradlew build
```

The ready-to-use mod jar is written to
`build/libs/create-fabric-1.21.1-6.0.0.0+mc1.21.1.jar`. It includes the bundled libraries in
`META-INF/jars/`, so Fabric API is the only external mod dependency.

`remapJar` runs Loom's mixin-aware remapper normally and then adjusts bundled dependency metadata
automatically: Flywheel's nested jar is exposed in all environments so Create's common code can
reference its API on dedicated servers, and Porting Lib's unused nested GameTest module is stripped
so production GameTest runs only execute Create's tests. No extra command is needed when using
`./gradlew build`.

Other useful Gradle tasks:

```bash
./gradlew compileJava       # compile without any source exclusions
./gradlew remapJar          # build the distributable jar (applies bundled jar adjustments)
./gradlew runDatagen        # regenerate recipes, tags, loot tables and other data
./gradlew runGametestServer # headless Fabric GameTests
./gradlew runClient         # development client
./gradlew runServer         # development dedicated server
```

The dev run directory is `run/`, which is ignored by Git.

### Data generation

Datagen uses Fabric's data generation API (`fabric-data-generation-api-v1`). The entrypoint is
`com.simibubi.create.infrastructure.data.CreateDatagen` (registered under `fabric-datagen` in
`fabric.mod.json`).

```bash
./gradlew runDatagen
```

Generated recipes, advancements, tags, loot tables, blockstates and models are written to
`src/generated/resources`, which is on the main resource path. Recipe and tag conditions are emitted
as Fabric `fabric:load_conditions`; optional-mod ingredients use Create's `create:block_tag_ingredient`
and `create:item_id` custom ingredients so missing optional items remain lazy at match time. The
datagen cache under `src/generated/resources/.cache/` is ignored by Git.

## Testing and verification

```bash
./gradlew clean build          # compile, datagen resources, remap and package the jar
./gradlew runDatagen           # regenerate and verify generated resources
./gradlew runGametestServer    # run all Fabric GameTests headlessly (dev environment)
./scripts/run_gametests.sh     # convenience wrapper for the GameTests
./scripts/run_e2e.sh           # production-jar E2E: clean Fabric server + all 67 GameTests
./gradlew runClient            # development client smoke test
```

The GameTest suite covers 67 tests across contraptions, fluids, item logistics, processing, redstone
and regression scenarios. `scripts/run_e2e.sh` installs only the built distributable jar, Fabric API
and Fabric Loader into a clean dedicated server, then runs all 67 tests through the production
artifact to verify remapping, bundled Jar-in-Jar dependencies and resources end to end. The
production client jar has also been smoke-tested headlessly through startup, Ponder scene/tag
registration, resource reload and shader loading. A standalone Fabric addon that registers Create
blocks and items through `CreateRegistrate` was compiled against the built artifact and booted
alongside Create in a dedicated server.

## Differences from upstream

See [DIFFERENCES.md](DIFFERENCES.md) for the complete list of platform, fluid-unit, datagen,
compatibility and addon differences from upstream Create 6.0.0.0.

## Licensing + Credit

Create Refabricated is an unofficial community port. Create is Copyright simibubi and contributors
and released under the MIT License (see [LICENSE](LICENSE)).

Bundled or depended-on components:

| Component | License | Credit |
|---|---|---|
| Create (upstream) / this port | MIT | Creators of Create |
| Fabricators of Create / Porting Lib | MIT / LGPL-3.0 | Fabricators of Create, Porting Lib contributors |
| Ponder / Catnip | MIT | Creators of Create / CreateMod |
| Flywheel | MIT | Engine Room / CreateMod |
| Registrate (Fabric port) | MIT | tterrag, Fabricators of Create |
| Forge Config API Port | MPL-2.0 | Fuzs |

- [Create](https://github.com/Creators-of-Create/Create) by simibubi and contributors — the original
  mod, content, textures, recipes and API.
- [Create Fabric](https://github.com/Fabricators-of-Create/Create) and
  [Porting Lib](https://github.com/Fabricators-of-Create/Porting-Lib) by the Fabricators of Create
  team — the Fabric platform work this port builds on.
- [Ponder](https://github.com/Creators-of-Create/Ponder) and
  [Flywheel](https://github.com/Creators-of-Create/Flywheel) by the CreateMod team.
- [Industrial Foregoing Refabricated](https://github.com/The-Refabricators/Industrial-Foregoing)
  by The Refabricators — sibling port and layout reference for this repository.

Refabricated is an unofficial port and is not affiliated with or endorsed by the Create maintainers.
