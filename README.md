# Geolosys Unofficial

An unofficial fork of [Geolosys](https://github.com/oitsjustjose/Geolosys) by oitsjustjose for Minecraft 1.21.1 (NeoForge). It keeps everything in the original and adds 30 ores. Please don't report problems with this fork to the original author.

It uses the same mod id (`geolosys`), so it replaces the original jar; don't install both. New deposits appear in newly generated chunks. Datapacks made for 1.20.1 need the changes listed in [PORTING.md](PORTING.md).

## Added ores

| Deposit | Ores | Where | Y |
|---|---|---|---|
| Chalcopyrite | Chalcopyrite | Anywhere in the overworld | -54 to 56 |
| Magnetite | Magnetite, Vanadium Magnetite | Anywhere in the overworld | -4 to 56 |
| Manganese | Pyrolusite, Tantalite | Anywhere in the overworld | -24 to -4 |
| Titanium | Ilmenite, Chromite | Anywhere in the overworld | -44 to 16 |
| Magnesite | Magnesite | Anywhere in the overworld | -44 to 16 |
| Rare Earth | Bastnäsite, Monazite | Anywhere in the overworld | -24 to 16 |
| Lithium | Spodumene, Lepidolite | Anywhere in the overworld | 36 to 56 |
| Iridium | Iridium | Anywhere in the overworld | -62 to -46 |
| Tetrahedrite | Tetrahedrite, Stibnite | Under mountains, hills, jungles and swamps | 0 to 76 |
| Nickel | Garnierite, Nickel, Cobaltite, Pentlandite | Under mountains, hills and dark forests | -44 to 16 |
| Scheelite | Scheelite | Under mountains | -24 to 36 |
| Molybdenum | Wulfenite, Molybdenite | Under dry biomes | -24 to 36 |
| Uraninite | Uraninite | Under cold biomes | -24 to -4 |
| Ruby | Ruby | Under deserts, savannas and badlands | -64 to 0 |
| Sapphire | Sapphire | Under oceans, beaches and mangrove swamps | -64 to 0 |
| Pyrite | Pyrite | In the Nether | 10 to 64 |
| Tungstate | Tungstate | In the End | 16 to 56 |
| Sheldonite | Sheldonite | In the End | 16 to 56 |
| Olivine | Olivine | In the End | 16 to 56 |
| Sodalite | Sodalite | In the End | 16 to 56 |

Chromium, iridium, molybdenum, tantalum, titanium, tungsten and vanadium clusters need a blast furnace.

## Prospecting

Samples on the surface tell you which ore is below. Prospector's picks tell you where.

| Pick | Uses | Names ores within | Senses ore in |
|---|---|---|---|
| Copper | 190 | 8 blocks, 5x5 area | Its chunk |
| Iron | 250 | 12 blocks, 5x5 area | Its chunk |
| Gold | 32 | 12 blocks, 9x9 area | 3x3 chunks, with the direction |

Everything here can be changed in `config/geolosys-common.toml`.

## Changing the generation

Every deposit is a JSON file in `data/geolosys/deposits/ore/`, which a datapack can override. How often deposits appear is `chunkSkipChance` in `config/geolosys-common.toml`.

To change the ores themselves, edit the tables in `scripts/mineral_expansion/generate.py` and run it again.

## Building

`./gradlew build` (Java 21). The jar is written to `build/libs`.

## Testing

`python scripts/verify.py` runs the automated checks. See [docs/TEST_MATRIX.md](docs/TEST_MATRIX.md).

To write or change deposits, see [docs/DATAPACKS.md](docs/DATAPACKS.md).

## Credits and license

GPL-3.0-only, like the original. Geolosys is by oitsjustjose and contributors; this fork is by KuroNeko87. Vein groupings, relative rarity and depths are adapted from the GregTech mods; no GregTech code or textures are included. Made with some help from Claude AI.
