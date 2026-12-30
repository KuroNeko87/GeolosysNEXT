# Troubleshooting

Back up the world before changing versions.

| Problem | Reason and solution |
|---|---|
| No samples or deposits | The chunks are older than the mod. Go to a new area |
| Very little ore after switching from the original Geolosys | The old config file keeps `chunkSkipChance = 0.9`. Set 0.84 |
| Vanilla ores are everywhere | Another mod adds ore generation of its own |
| The pick breaks after a few uses | Gold lasts 32 uses. Set `picksWearOut = false` for picks that last forever |
| The pick doesn't name the ore | Intended: the samples do. `chunkScanNamesOres = true` changes it |
| A cluster doesn't smelt | Try a blast furnace, see [Ores](Ores.md#smelting). Osmium and uranium need another mod |
| A datapack has no effect | See [When something is wrong](Datapacks.md#when-something-is-wrong) |
| Duplicate mod error at start | Remove the original Geolosys jar |

## Is there ore here at all?

In a test world with cheats, this removes the rock around you so that only ore is left. Don't use it in a world you want to keep. It covers 32x32 blocks, 28 high; stand at the height you want to see.

```
/fill ~-16 ~-14 ~-16 ~15 ~13 ~15 minecraft:air replace minecraft:stone
/fill ~-16 ~-14 ~-16 ~15 ~13 ~15 minecraft:air replace minecraft:deepslate
```

Repeat with `minecraft:dirt`, `minecraft:tuff` and so on for the rest.

## Moving a world

- **From the original Geolosys:** replace the jar. Blocks and items keep their ids. The old prospector's pick becomes the iron one and starts to wear out.
- **From 1.20.1 to 1.21.1:** ids are the same, but this has not been tested. Use a copy.
- **Removing the mod:** its blocks and items disappear from the world.

## Reporting a problem

[Open an issue](https://github.com/KuroNeko87/GeolosysNEXT/issues) with `logs/latest.log`, the version of the mod, and what you did before it happened. Please don't report problems with this fork to the author of the original.
