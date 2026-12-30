# Geolosys Unofficial

An unofficial fork of [Geolosys](https://github.com/oitsjustjose/Geolosys) by oitsjustjose for Minecraft 1.21.1 (NeoForge). It keeps everything in the original and adds 30 ores. Please don't report problems with this fork to the original author.

It uses the same mod id (`geolosys`), so it replaces the original jar; don't install both. New deposits appear in newly generated chunks. Datapacks made for 1.20.1 need the changes listed in [PORTING.md](PORTING.md).

**Minecraft 1.20.1 is on the branch [`fork/1.20.1`](https://github.com/KuroNeko87/GeolosysNEXT/tree/fork/1.20.1).**

## What it does

- **Ores in big deposits** instead of small veins everywhere: 47 deposits in the Overworld, Nether and End. See [all ores](docs/wiki/Ores.md)
- **Samples on the ground** tell you which ore is below
- **Copper, iron and gold prospector's picks** tell you where to dig. See [Prospecting](docs/wiki/Prospecting.md)
- **30 added ores** from titanium to iridium, with ingots, nuggets, gems and by-products
- **Deposits are datapack files**: change, add or turn them off without programming. See [Datapacks](docs/wiki/Datapacks.md) and the [example](examples/geolosys-example)

## Guide

Start with [Getting started](docs/wiki/Getting-Started.md), or see the [whole guide](docs/wiki/Home.md). Settings are in [Configuration](docs/wiki/Configuration.md).

## Building

`./gradlew build` (Java 21). The jar is written to `build/libs`.

## Testing

`python scripts/verify.py` runs the automated checks. See [docs/TEST_MATRIX.md](docs/TEST_MATRIX.md).

The added ores are generated: edit the tables in `scripts/mineral_expansion/generate.py` and run it again. `python scripts/package_docs.py` builds the example datapack and a copy of the guide for the GitHub wiki.

## Credits and license

GPL-3.0-only, like the original. Geolosys is by oitsjustjose and contributors; this fork is by KuroNeko87. Vein groupings, relative rarity and depths are adapted from the GregTech mods; no GregTech code or textures are included. Made with some help from Claude AI.
