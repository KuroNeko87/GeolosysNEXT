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
| D-M2-04 | Prospecting stays as upstream for now | Weaker chunk scan, longer close scan, cooldown, sample counts by size | Kept apart from the bug fixes and the port | Replaced by D-M3-01 to -05 |
| D-M3-01 | Copper, iron and gold picks. Gold covers more, copper comes before iron | One pick | Proposed by KuroNeko87. The old pick keeps its id and becomes the iron one | |
| D-M3-02 | Uses like Minecraft's own tools: copper 190, iron 250, gold 32 | 100, 250, 50 | KuroNeko87: vanilla values, 32 for gold | |
| D-M3-03 | The chunk scan tells strength and depth, not the ore; gold also the direction within 3x3 chunks | Name every ore, as upstream | Samples stay worth looking for | `chunkScanNamesOres` restores the names |
| D-M3-04 | No cooldown; no Mending on gold | Cooldown | Wear is cost enough. Mending would remove gold's only drawback | |
| D-M3-05 | New names for the pick options | Keep the names | Old config files would keep the old values, such as picks that never wear out | Old pick options are dropped from the file |
| D-N0-01 | Port from this fork's 1.20.1 version | Start from upstream's own 1.21.1 branch (8.0.3) | Upstream refactored deposits, removed the Field Manual and compatibility recipes. Starting from 7.1.1 keeps behaviour identical and testable | Upstream 8.x fixes are reviewed one by one, see parity.csv |
| D-N0-02 | Version stays 7.1.1 | 8.x like upstream | Same content as 7.1.1 for 1.20.1; the file name carries the Minecraft version | |
| D-N0-03 | No deposit may lose a biome | Use NeoForge's groups as they are | `c:is_plains` leaves out meadow and snowy plains, which would cut galena, the main lead and silver source | Tags `geolosys:is_plains` and `geolosys:is_hot` added |
| D-N0-04 | Extra biomes from NeoForge's wider groups are accepted | Hard-code the 1.20.1 list | Keeps support for modded biomes | Listed in PORTING.md |
| D-N0-05 | `geolosys-common.toml` is a STARTUP config | COMMON | The pick's durability is needed before items are registered | Same file name and options |
| D-N0-06 | Options without any effect are not carried over | Keep them | They mislead. They never did anything on 1.20.1 | config-map.csv lists them |
| D-N0-07 | Class names from 1.20.1 are kept, including `DepositCapability` | Rename for the new system | Fixes can be moved between branches easily | |
| D-R1-01 | All commits of this fork carry the owner's GitHub no-reply address with its number | Correct only new commits | Nothing had been pushed yet, so history could be corrected safely | Commit ids changed, contents didn't. Test logs name the old ids: 9e32735b is now 2f29bbe8; d827c886 is now cebe3dcb |
| D-M4-01 | A deposit is turned off with `"enabled": false`; an empty file `{}` still works | Only `{}`, as the code happened to allow | Readable, and existing datapacks keep working | |
| D-M4-02 | Conditions use the loader's own keys, as in recipes | Own field for the mod id | Pack makers already know them, and every condition type works | Key: `neoforge:conditions` |
| D-M4-03 | Options that nothing reads are removed | Keep them, or make them work | A setting without effect misleads. Making them work would change the game | Old lines disappear from the config file |
| D-M4-04 | The guide lives in `docs/wiki`, the same text on both branches, and is exported to the GitHub wiki | Write in the GitHub wiki | Readable without the wiki and checked by T-DOC-1 | Change it on both branches |
| D-M4-05 | The home of the fork is `KuroNeko87/GeolosysNEXT`. The mod is still called Geolosys Unofficial | Rename the mod | Repository chosen by KuroNeko87 | Links in the mod and the guide point there |
| D-R1-02 | The restyled vanilla textures are removed | Keep them | KuroNeko87: they changed vanilla's look for everyone with the mod | Differs from the original Geolosys |
| D-R1-03 | No sponsor button | Keep the original author's | KuroNeko87: it could look like an endorsement of the fork. The README still credits him | |
| D-R1-04 | 7.3.2 is the accepted baseline and is released on GitHub as `1.21.1-7.3.2` | Wait for the untested items | KuroNeko87: they are listed in the release notes | Later changes are compared with it |
