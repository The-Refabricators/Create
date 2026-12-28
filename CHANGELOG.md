# Changelog

## 1.21.1-6.0.0.0

- Ported Create 6.0.0.0 to Fabric 1.21.1 and removed all temporary compile source exclusions, including compat layers, datagen, Ponder scenes and data fixers
- Added Fabric resource conditions and lazy `create:item_id` / `create:block_tag_ingredient` ingredients so optional-mod recipes load or skip correctly on Fabric
- Ported datagen to Fabric Data Generation API (`./gradlew runDatagen`) and regenerated recipes, advancements, tags, loot tables, models and blockstates
- Restored upstream 1.21.1 GameTest templates and tests, including potion brewing, spout crafting, nixie tube power, mixer remainders and deployer regression tests; all 67 GameTests pass
- Restored server, entity and client event hooks: wrenches, links, glue, symmetry wand, clipboard value settings, extendo grip, cardboard armor/sword, diving gear, deployers, contraption rendering, Ponder registration, minimap hooks and more
- Ported milk as a built-in virtual fluid with bucket storage, restored potion fluid components and runtime brewing recipes, and fixed fluid droplet/millibucket conversion in threshold switches, spouts and open pipes
- Fixed sequenced assembly first-step ingredients, deployer enchantment modifiers, legacy 1.20.1 fluid/item NBT parsing, and open-ended pipe placement and effects
- Restored Ponder plugin registration and scene/tag/shared-text loading on the Fabric client
- Added the automatic tiny-remapper distributable jar step for Loom's 1.21.1 `Container`/`RecipeInput` mapping conflict
- Updated project metadata, README, differences documentation, issue templates, CI workflows and Gradle wrapper validation for The Refabricators
- Verified clean build, datagen, 67 GameTests, development client startup and a standalone Fabric addon against the published Create artifact
