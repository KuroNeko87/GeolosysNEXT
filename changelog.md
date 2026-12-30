# Geolosys Unofficial Changelog (1.21.1)

## 7.1.1 for 1.21.1

First version for Minecraft 1.21.1 on NeoForge, with the same ores, deposits, drops and recipes as 7.1.1 for 1.20.1.

### Changed:

- Coal and coke burn times moved to the `neoforge:furnace_fuels` data map, so datapacks can change them
- Common tags use `c:` instead of `forge:`
- NeoForge's biome groups are slightly different, so some deposits also appear in a few more biomes. None lost a biome
- Config options that did nothing on 1.20.1 are gone

# 1.20.1 releases

## 7.1.1

### Fixed:

- Deepslate autunite deposits placed pockets of air, because they referenced a block that doesn't exist
- Geolosys ores dropped experience when mined with Silk Touch
- A datapack deposit with an invalid height range, spread or radius crashed world generation. It is now skipped with an error in the log
- Unknown blocks in a datapack deposit were treated as air. They are now ignored with a warning in the log

## 7.1.0

First release of the unofficial fork, based on Geolosys 7.0.14 plus the later deposit base class commit.

### Added:

- 30 ores in 20 deposits, with samples and Field Manual pages: 25 in the Overworld (stone and deepslate), pyrite in the Nether, and tungstate, sheldonite, olivine and sodalite in the End
- Clusters, ingots and nuggets for 15 metals, 4 gems and sulfur
- By-product drops on the new ores, improved by Fortune

### Changed:

- `chunkSkipChance` now defaults to 0.84 (was 0.9), which makes room for the new deposits and makes deposits more common overall. Existing config files keep their value

### Fixed:

- Samples can now generate on Nether and End ground
- `forge:raw_materials` failed to load for every mod in the pack, because it still referenced the removed Yellorium cluster

## 7.0.14

### Added:

- The ability for `samples` field to be entirely absent from your deposit

## 7.0.13

### Fixed:

- Recipe registration for the Field Manual always occurring, even if Patchouli isn't installed

## 7.0.12

### Fixed:

- Being unable to set the `samples` array to empty
  - This fix now permits you to use an empty array when you don't want any samples
- Coal Items not being smeltable
- Incompatibility with C2ME due to writing to stale chunks

## 7.0.11

### Fixed:

- Patchouli incompatibility

## 7.0.10

**Port of 7.0.10 from 1.19.2**