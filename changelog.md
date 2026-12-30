# Geolosys Unofficial Changelog (1.21.1)

## 7.3.2

### Fixed:

- Vanilla deepslate diamonds still generated, about 4 per chunk. Minecraft got a new diamond feature after 1.20.1, which the original's list doesn't contain

### Changed:

- The same source always gives an identical jar

## 7.3.1

### Removed:

- The restyled emerald, block of emerald and block of diamond. They look like vanilla again, or like your resource pack

## 7.3.0

### Added:

- Datapacks can turn a deposit off with `"enabled": false`, or load it only if another mod is installed
- A guide for players, servers and pack makers in `docs/wiki`, and an example datapack that changes, adds and turns off deposits
- The log warns when no biome has the tag of a deposit, so it would never generate

### Changed:

- Messages about faulty deposits name the file, the field and what is wrong
- One line in the log sums up the loaded deposits, instead of two lines per deposit
- `scripts/convert.py` writes a converted copy instead of changing your files, and also converts from 1.20.1 to 1.21.1

### Fixed:

- A deposit file that wasn't a `{...}` block, or had the wrong kind of value in some places, could stop all datapacks from loading
- Chances such as 0.1 + 0.2 + 0.7 were rejected because of rounding
- `deepslate` as a rock name in `blocks` was silently ignored. It now means `minecraft:deepslate`

### Removed:

- Options that never did anything: `advancedDebugWorldGen`

## 7.2.0

### Added:

- Copper and golden prospector's picks. Copper works before you have iron. Gold looks at a wider area and senses 3x3 chunks with the direction, but breaks after 32 uses and doesn't take Mending
- Picks show their reach in the tooltip and can be repaired in an anvil

### Changed:

- The existing pick is now the iron one. It keeps its id
- Picks wear out: copper 190, iron 250, gold 32 uses
- When a pick finds nothing nearby, it only tells how strong and deep the ore in the chunk is, and no longer which ore. `chunkScanNamesOres` brings the names back
- The close scan reaches 8 blocks with copper and 12 with iron and gold (was 5)
- Every deposit now leaves at least 3 samples, and bigger deposits leave more
- The pick settings in the config have new names, so old config files don't keep the old values

### Fixed:

- The pick played one sound per ore block found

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