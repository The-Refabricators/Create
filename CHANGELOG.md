# Changelog

## 1.21.1-6.0.10.0

- Updated to upstream Create 6.0.10, including its recipes, datagen API, fluid/item transfer, InventoryIdentifier API, ClientContraption, logistics, ComputerCraft peripheral and recipe viewer/map compatibility changes
- Updated the bundled Flywheel to 1.0.6 and Ponder to 1.0.69
- Restored the issue9334 belt funnel interaction regression GameTest
- Removed the broken Porting Lib effect mixin from the bundled jar and restored Create's custom armor texture lookup
- Updated README, DIFFERENCES, CONTRIBUTING, release metadata, issue templates and the production-jar E2E version check for 6.0.10.0

## 1.21.1-6.0.0.0

- Ported Create 6.0.0.0 to Fabric 1.21.1 and removed all temporary compile source exclusions, including compat layers, datagen, Ponder scenes and data fixers
- Added Fabric resource conditions and lazy `create:item_id` / `create:block_tag_ingredient` ingredients so optional-mod recipes load or skip correctly on Fabric
- Ported datagen to Fabric Data Generation API (`./gradlew runDatagen`) and regenerated recipes, advancements, tags, loot tables, models and blockstates
- Restored upstream 1.21.1 GameTest templates and tests, including potion brewing, spout crafting, nixie tube power, mixer remainders and deployer regression tests; all 67 GameTests pass
- Restored server, entity and client event hooks: wrenches, links, glue, symmetry wand, clipboard value settings, extendo grip, cardboard armor/sword, diving gear, deployers, contraption rendering, Ponder registration, minimap hooks and more
- Ported milk as a built-in virtual fluid with bucket storage, restored potion fluid components and runtime brewing recipes, and fixed fluid droplet/millibucket conversion in threshold switches, spouts and open pipes
- Fixed sequenced assembly first-step ingredients, deployer enchantment modifiers, legacy 1.20.1 fluid/item NBT parsing, and open-ended pipe placement and effects
- Restored Ponder plugin registration and scene/tag/shared-text loading on the Fabric client
- Fixed production packaging for dedicated servers: Flywheel's nested jar is enabled on both sides, the unused nested Porting Lib GameTest module is stripped, and the datagen loot-table mixin is remapped correctly in production jars
- Raised the minimum Fabric API version to `0.116.1+1.21.1` to match the bundled Porting Lib modules
- Removed the obsolete tiny-remapper workaround after resolving the `Container`/`RecipeInput` conflict in `LegacyRecipeWrapper`, restoring Loom's mixin-aware jar remapping
- Added a production-jar E2E test (`./scripts/run_e2e.sh`) that boots a clean Fabric dedicated server with the distributable jar and runs all 67 GameTests; wired it into Build and Release workflows
- Updated project metadata, README, differences documentation, issue templates, CI workflows and Gradle wrapper validation for The Refabricators
- Verified clean build, datagen, 67 dev GameTests, 67 production-jar E2E GameTests, production and development client startup, and a standalone Fabric addon against the published Create artifact
