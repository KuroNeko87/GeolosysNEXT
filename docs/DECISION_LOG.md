# Decision log

| ID | Decision | Alternatives | Why | Consequence |
|---|---|---|---|---|
| D-M1-01 | Full fork of Geolosys, not an addon | Addon that needs the original | Chosen by KuroNeko87. The original was no longer maintained for 1.20.1 | GPL-3.0-only applies to everything |
| D-M1-02 | Keep the mod id `geolosys` | New id | Existing worlds, datapacks and recipes keep working | Replaces the original jar, can't be installed beside it |
| D-M1-03 | About 30 ores: the 10 GregTech 4 ores that Geolosys lacked and 20 metal-bearing minerals | Only the 10, or everything GregTech lists (232) | Chosen by KuroNeko87 | Pure elements and fictional metals are left out |
| D-M1-04 | Sizes, shapes and frequency from Geolosys; rarity, depth and shared veins from GregTech 1.12; Overworld veins it lacks from GregTech 6; biomes and dimensions from GregTech 4 | One source for everything | GregTech 1.12 has a vein in every 3x3 chunks, which would make prospecting pointless | Numbers are in `scripts/mineral_expansion/generate.py` |
| D-M1-05 | Depths remapped as y = 2 x old - 64 | Same numbers | Keeps sea level at sea level and bedrock at bedrock in a deeper world | |
| D-M1-06 | Titanium, tungsten, chromium, iridium, tantalum, molybdenum and vanadium need a blast furnace | Ordinary furnace | High melting points, as in GregTech | |
| D-M1-07 | `chunkSkipChance` default 0.84 | 0.9 upstream, 0.88 first | Makes room for the new deposits, then raised by request of KuroNeko87 | Existing config files keep their value |
| D-M2-01 | Unknown blocks in a deposit are ignored with a warning | Treat as air (upstream), or reject the deposit | Air carves holes; rejecting would disable whole deposits when an optional mod is missing | Deposit becomes slightly sparser |
| D-M2-02 | Impossible height, spread or radius: skip the deposit with an error | Crash (upstream) | A datapack mistake must not crash world generation | |
| D-M2-03 | The generator script is the source of the added ores | Edit JSON by hand | One table per ore, drops, deposits and textures stay consistent | Re-run it after changing a table |
| D-M2-04 | Prospecting stays as upstream for now | Weaker chunk scan, longer close scan, cooldown, sample counts by size | Proposed to KuroNeko87 on 2026-12-30, not decided | Tracked as M3 |
