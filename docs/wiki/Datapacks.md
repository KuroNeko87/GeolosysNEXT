# Changing deposits with a datapack

Every deposit is one JSON file. A datapack can change the mod's deposits, add new ones and turn deposits off. No programming needed.

## Try the example

1. Download [Geolosys-Example-1.21.1.zip](https://github.com/KuroNeko87/GeolosysNEXT/raw/fork/1.21.1/examples/Geolosys-Example-1.21.1.zip) or [Geolosys-Example-1.20.1.zip](https://github.com/KuroNeko87/GeolosysNEXT/raw/fork/1.20.1/examples/Geolosys-Example-1.20.1.zip).
2. Put the ZIP, without unpacking it, in `saves/<world>/datapacks`, or `world/datapacks` on a server.
3. Run `/reload`, or start the world. The log says `Loaded 47 deposits, 2 turned off, 0 skipped because of errors`.
4. New chunks now have four times as much titanium, no diorite, and sapphires in snowy biomes.

To restore the defaults, remove the ZIP and run `/reload`.

## What's inside

```
pack.mcmeta
data/
  geolosys/deposits/ore/titanium.json      changes a deposit: same path as the mod's file
  geolosys/deposits/stone/diorite.json     turns a deposit off
  example/deposits/frozen_sapphire.json    a new deposit, in your own namespace
  example/deposits/create_zinc.json        a new deposit, only if Create is installed
  example/tags/worldgen/biome/cold_places.json    your own group of biomes
```

`pack.mcmeta` needs `"pack_format": 15` for Minecraft 1.20.1 and `48` for 1.21.1.

## Turn a deposit off

Use the path of the deposit, which is listed in [Ores and deposits](Ores.md), and write only this in the file:

```json
{
  "enabled": false
}
```

## Change a deposit

Copy the mod's file from [the 1.21.1 deposits](https://github.com/KuroNeko87/GeolosysNEXT/tree/fork/1.21.1/src/main/resources/data/geolosys/deposits) or [the 1.20.1 deposits](https://github.com/KuroNeko87/GeolosysNEXT/tree/fork/1.20.1/src/main/resources/data/geolosys/deposits) to the same path in your datapack and edit it. Your file replaces the whole original; the two aren't merged. If several datapacks have the same file, the one loaded last wins (`/datapack list` shows the order).

## Add a deposit

This puts sapphires in the biomes of the tag `example:cold_places`:

```json
{
  "type": "geolosys:deposit_dense",
  "config": {
    "size": 24,
    "yMin": 0,
    "yMax": 50,
    "biomeTag": "#example:cold_places",
    "generationWeight": 3,
    "blocks": {
      "default": [
        { "block": "geolosys:sapphire_ore", "chance": 0.5 },
        { "block": null, "chance": 0.5 }
      ],
      "minecraft:deepslate": [
        { "block": "geolosys:deepslate_sapphire_ore", "chance": 0.5 },
        { "block": null, "chance": 0.5 }
      ]
    },
    "samples": [
      { "block": "geolosys:sapphire_ore_sample", "chance": 1.0 }
    ]
  }
}
```

### Types

| `type` | Shape |
|---|---|
| `geolosys:deposit_dense` | A solid lump |
| `geolosys:deposit_sparse` | Scattered ore over a wide area. Holds about three times as much as a dense one of the same `size` |
| `geolosys:deposit_dike` | A tall pillar from `yMin` to `yMax` |
| `geolosys:deposit_layer` | A flat disc |
| `geolosys:deposit_top_layer` | On the surface, such as peat |

### Fields

| Field | Types | Meaning |
|---|---|---|
| `blocks` | all | `default` is required. A rock as key, such as `minecraft:deepslate`, applies where that rock is replaced. The chances of each list add up to 1. `"block": null` leaves the rock |
| `samples` | all | Stones on the surface, any block. Chances add up to 1. May be left out |
| `biomeTag` | all | One biome tag, starting with `#`. It also decides the dimension |
| `generationWeight` | all | How common compared with the other deposits of the biome. 0 or more; the mod uses 1 to 10 |
| `yMin`, `yMax` | all but top_layer | Height. At least 1 apart, at least 4 for a dike |
| `size` | dense, sparse | The mod uses 18 to 80. The amount of ore grows much faster than the number |
| `spread` | sparse | How far the ore scatters, in blocks. At least 1 |
| `baseRadius` | dike | Thickness |
| `radius`, `depth` | layer, top_layer | Width and thickness. `radius` at least 2 for top_layer |
| `chanceForSample` | top_layer | Chance of a sample on each block, 0 to 1 |
| `blockStateMatchers` | all, optional | Rocks this deposit may replace, as a list of block ids. Default: `defaultReplacementMaterials` in the [configuration](Configuration.md) |

`type` and `config` are at the top level, together with the optional `enabled` and conditions.

## Only with another mod

Add a condition at the top level, next to `type`. The keys are the ones recipes use:

| 1.20.1 | 1.21.1 |
|---|---|
| `"conditions": [{"type": "forge:mod_loaded", "modid": "create"}]` | `"neoforge:conditions": [{"type": "neoforge:mod_loaded", "modid": "create"}]` |

If the mod is missing, the deposit counts as turned off.

## When something is wrong

A faulty deposit is skipped and the rest keep working. Look in `logs/latest.log` for the name of your file:

| Message | What to do |
|---|---|
| `Skipped deposit example:a (data/example/deposits/a.json): "size" is missing` | Add the field |
| `"size" must be a whole number, but is "big"` | Correct the value |
| `the chances in "blocks" / "default" must add up to 1, but add up to 0.7` | Correct the chances, or add `null` for the rest |
| `"yMax" (0) must be at least 1 above "yMin" (0)` | Correct the heights |
| `Ignoring unknown block a:b in deposit example:a` | Misspelled, or the mod is missing. That share stays rock |
| `Deposit example:a never generates: no biome has the tag #a:b` | Misspelled, or the tag doesn't exist on this version |
| `Couldn't parse data file` | A comma, quote or bracket is missing. The message gives the line |

A faulty file that replaces one of the mod's deposits doesn't bring the original back: the deposit is missing until the file is corrected.

`Loaded ... deposits` is written after each start and `/reload`. If your deposit isn't counted, the folder is wrong: it has to be `data/<namespace>/deposits/`.

`/reload` is enough for deposits, but only new chunks change. To check quickly, set `debugWorldgen = true` in the [configuration](Configuration.md) and look for `Generated` in the log.

## Datapacks for other versions

| From | To this mod |
|---|---|
| Geolosys 7 for 1.20.1 | Works unchanged |
| 1.20.1 to 1.21.1 | The deposit format is the same. `pack_format` becomes 48, biome tags change from `#forge:` to `#c:`, and `"conditions"` with `forge:mod_loaded` becomes `"neoforge:conditions"` with `neoforge:mod_loaded` |
| Older Geolosys, where `blocks` is a plain list | `blocks` becomes `{"default": [...], "minecraft:deepslate": [...]}` |

[`scripts/convert.py`](../../scripts/convert.py) does both (needs Python). It writes a converted copy, leaves your files alone and lists everything that needs a look:

```
python convert.py MyDatapack MyDatapack-1.21.1 --to 1.21.1
```

## Tags

Biome tags for your own deposits: `geolosys:is_sandy`, `is_marshy`, `bears_ruby`, `bears_sapphire`, `bears_nickel`, `bears_tetrahedrite`, and on 1.21.1 `is_plains` and `is_hot`. The block tag `geolosys:supports_sample` lists the ground samples can lie on.
