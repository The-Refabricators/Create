# Differences from upstream Create 6.0.10.0

This document records how Create Refabricated differs from upstream Create 6.0.10.0 for NeoForge
1.21.1. It is an unofficial Fabric port; fresh Fabric worlds and datapacks are the supported use
case.

## Platform and packaging

- **Loader and API:** NeoForge is replaced by Fabric Loader 0.16.10+ and Fabric API 0.116.1+ on
  Minecraft 1.21.1 and Java 21. Create's mod id, block/item/fluid/entity ids, recipes, advancements,
  config names and translation keys stay unchanged.
- **Bundled libraries:** Porting Lib 3.1.0-beta.54 modules (with Porting Lib Transfer on
  `3.1.0-beta.65+1.21.1`), Ponder 1.0.69, Flywheel 1.0.6, Registrate 1.3.77, Forge Config API Port
  21.1.3, Night Config 3.6.3 and jsr305 are Jar-in-Jar inside the distributable mod jar. Fabric API
  is the only external mod dependency.
- **Mappings and packaging:** Official Mojang mappings with Parchment `2024.11.17` and Loom's
  mixin-aware remapper. `LegacyRecipeWrapper` implements only `Container` (the unused `RecipeInput`
  side was removed) so the 1.21.1 `Container`/`RecipeInput` `getItem`/`isEmpty` mapping conflict does
  not affect the remapped jar. After `remapJar`, a Gradle step adjusts bundled dependency metadata:
  Flywheel's nested jar is exposed in all environments because Create's common code references its
  API classes on dedicated servers, and Porting Lib's unused nested GameTest module is stripped
  because its self-test structure is not loadable by Fabric GameTest API. `./gradlew build` and
  `./gradlew remapJar` apply these adjustments automatically.
- **Mod metadata:** The project is named **Create Refabricated** and publishes
  `create-fabric-1.21.1-6.0.10.0+mc1.21.1.jar`. The mod id remains `create`, the package remains
  `com.simibubi.create`, and the Fabric mod version follows the upstream Create version
  (`6.0.10.0+mc1.21.1`) so existing `create` version constraints continue to resolve.

## Fluids and item data

- **Fabric transfer units:** Fabric's transfer API uses droplets (`81 droplets = 1 mB`). Recipes,
  tanks, pipes, pumps, spouts, open-ended pipes and threshold switch thresholds are converted at the
  boundaries. Threshold switches still display and store values in millibuckets.
- **Legacy NBT compatibility:** `FluidStack.parseOptional` reads both modern component NBT and
  legacy 1.20.1/Forge forms (`FluidName`/`Amount`, `Fluid{id,amount}`, and `Fluid{FluidName,Amount}`)
  and converts millibucket amounts to droplets. Deployer inventory/hand item NBT from 1.20.5-era
  templates (`Count`) is normalized to the component format.
- **Milk:** Vanilla 1.21.1 has no milk fluid and `milk-lib` is not compatible with this runtime.
  Create Refabricated registers minimal virtual `minecraft:milk` / `minecraft:flowing_milk` fluids,
  tags them as `c:fluid/milk`, adds milk bucket fluid storage and applies milk's effect-clearing
  open-pipe behavior. Milk does not place a block.
- **Hose pulleys:** The internal tank holds 3 buckets instead of upstream's 1.5 bucket behavior;
  placed fluids can differ slightly because Fabric does not have NeoForge's fluid interaction API.
- **Potion fluids:** Potion fluids keep `minecraft:potion_contents` and
  `create:potion_fluid_bottle_type` components. Vanilla potion mixing recipes are generated at
  runtime from `PotionBrewing`; NeoForge-only modded brewing recipe classes are not available.

## Data generation and data conditions

- **Datagen entrypoint:** `com.simibubi.create.infrastructure.data.CreateDatagen` is registered under
  `fabric-datagen`. `./gradlew runDatagen` writes to `src/generated/resources`; the generator cache
  under `.cache/` is ignored by Git.
- **Conditions:** NeoForge conditions are replaced by Fabric `fabric:load_conditions`
  (`all_mods_loaded`, `not`, `tags_populated`, etc.). Optional-mod item ingredients use
  `create:item_id` and `create:block_tag_ingredient` custom ingredients so unresolved optional items
  do not fail recipe loading.
- **Generated content:** Recipe, advancement, tag, loot table, blockstate and model output is
  generated from the 1.21.1 ported generators and committed to the repository. Differences from
  upstream JSON are limited to Fabric's condition format, canonical ordering and the port's
  optional-mod conditions.

## Gameplay and integration

- **Optional integrations:** JEI, EMI and REI are supported on Fabric as recipe viewers. CC:Tweaked,
  FTB Chunks/Teams/Library, JourneyMap, Xaero's World Map, Mod Menu, Trinkets and Sodium integrations
  are ported to their Fabric APIs. Forge-only integrations such as Curios are replaced by Trinkets
  where applicable. The NeoForge generic `ItemStackHandler` mounted-storage fallback is omitted
  because Fabric has no equivalent shared handler class; blocks opt in through the mounted-storage
  tags or a registered `ItemStorage.SIDED` provider.
- **Events and hooks:** NeoForge events are bridged through Porting Lib and Fabric API callbacks.
  Porting Lib covers entity/living events, client hand/arm rendering, item behaviors and transfer
  hooks; Create registers the remaining server/client lifecycle, tooltip, fog, selection and screen
  callbacks itself.
- **Ponder:** Ponder Fabric 1.0.56 is bundled and all Create scene and tag registrations are active.
  The legacy Forge structure-processing path is replaced by the port's NBT compatibility parser.
- **Commands and debug:** `/create debuginfo` and Create commands are registered through Fabric's
  command registration API; NeoForge-specific commands (for example lighting fixes) are not
  available.

## Addon compatibility

- **Public API:** Create's public API packages (`com.simibubi.create.api.*`, `AllBlocks`,
  `AllItems`, `AllRecipeTypes`, `CreateRegistrate`, etc.) remain available and are compiled against
  Fabric/Porting Lib types where the upstream API exposed NeoForge capability objects.
- **Migration note:** Addons written for 1.20.1 Fabric Create or NeoForge 1.21.1 need to compile
  against Create 6.0.10.0 on Fabric 1.21.1 and use Fabric or Porting Lib transfer/event types where
  their old API touched NeoForge capabilities.
- **Verified addon flow:** A standalone Fabric addon using `CreateRegistrate.create`, registering a
  block/item and calling public registry APIs compiles against the built artifact and boots
  alongside Create on a dedicated server.

## Known limitations

- NeoForge-only optional mods and APIs (Curios, NeoForge capability objects, NeoForge fluid
  interaction types, NeoForge-only recipe viewers/plugins) are not loaded directly.
- Legacy 1.20.1 saves are not migrated by NeoForge data fixers; fresh Fabric worlds are supported,
  while legacy structure/schematic NBT used by the port's templates is read through compatibility
  parsing.
- The production jar is covered by a clean dedicated-server E2E run (`scripts/run_e2e.sh`) executing
  all 78 Create GameTests, and the production client jar has been smoke-tested headlessly through
  startup, Ponder scene/tag registration, resource reload and shader loading. Full manual gameplay
  parity testing across every optional mod combination is outside automated CI.
