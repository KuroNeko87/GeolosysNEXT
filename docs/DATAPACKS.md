# Changing deposits with a datapack: 1.21.1

Put files in `data/<namespace>/deposits/`. To replace one of the mod's deposits, use the same path, such as `data/geolosys/deposits/ore/titanium.json`. Run `/reload`; changes apply to newly generated chunks. A working datapack is in [`examples/more-titanium`](../examples/more-titanium).

| Field | Types | Meaning |
|---|---|---|
| `type` | all | `geolosys:deposit_dense`, `_sparse`, `_dike`, `_layer`, `_top_layer` |
| `blocks` | all | `default` is required. A block id as key, such as `minecraft:deepslate`, applies when that rock is replaced. Chances must add up to 1. `"block": null` leaves the rock |
| `samples` | all | Surface samples, chances add up to 1. May be empty |
| `biomeTag` | all | One biome tag, starting with `#` |
| `generationWeight` | all | Share compared with other deposits of the same biome |
| `yMin`, `yMax` | all but top_layer | At least 1 apart, at least 4 for dikes |
| `size` | dense, sparse | Sparse deposits hold about three times as much as dense ones of the same size |
| `spread` | sparse | Scatter in blocks, at least 1 |
| `baseRadius` | dike | |
| `radius`, `depth` | layer, top_layer | `radius` at least 2 for top_layer |
| `chanceForSample` | top_layer | See `deposits/other/peat.json` |
| `blockStateMatchers` | all | Rocks this deposit may replace. Default: `defaultReplacementMaterials` in the config |

Each deposit leaves about one sample per 5 `size`, or one per block of `radius` or `baseRadius`: at least 3, at most `maxSamplesPerChunk`. Sparse deposits with a `spread` above 16 leave more.

## Troubleshooting

- `Failed to parse: ...` in the log: the deposit was skipped, the message says why.
- `Ignoring unknown block ...`: the block isn't installed, that share of the deposit stays rock.
- Chances such as 0.1 + 0.2 + 0.7 can miss 1 by a rounding error. Multiples of 1/16 never do.
- To see what generates, set `debugWorldgen = true`.

## Tags

Biomes: `geolosys:bears_ruby`, `bears_sapphire`, `bears_nickel`, `bears_tetrahedrite`, `is_plains`, `is_hot`, `is_sandy`, `is_marshy`. Blocks: `geolosys:supports_sample`. Items and blocks use `c:ores/<metal>`, `raw_materials/`, `ingots/`, `nuggets/`, `gems/`.
