# Moving from 1.20.1 to 1.21.1

## For pack makers

| Topic | 1.20.1 | 1.21.1 |
|---|---|---|
| Deposits | `data/<namespace>/deposits/` | Same place and format |
| Item and block tags | `forge:ores/...` | `c:ores/...` |
| Tag, recipe and loot folders | `tags/items`, `recipes`, `loot_tables` | `tags/item`, `recipe`, `loot_table` |
| Biome tags in `biomeTag` | `#forge:is_...` | `#c:is_...` |
| Burn times | Fixed | Data map `neoforge:furnace_fuels` |
| Config | `geolosys-common.toml` | Same file; seven options without effect are gone, see docs/config-map.csv |

**Datapacks written for the original Geolosys 8.x** use the same deposit format and should load. Its extra fields `averageSamplesPerChunk` and `replacerTag` are ignored. This was checked by reading its files, not by a test.

## Biomes

No deposit lost a biome. NeoForge groups some biomes differently, so these gained some:

| Deposit | Also in |
|---|---|
| Cassiterite | Mushroom fields |
| Lapis, molybdenum | Savanna, savanna plateau |
| Teallite and emerald | Badlands, wooded badlands, mushroom fields |
| Uraninite | Old growth spruce taiga, stony shore, windswept hills, forest and gravelly hills |

## Worlds

Block and item ids are unchanged. Opening a 1.20.1 world is untested: back it up. The list of half-placed deposits isn't carried over (BUG-N1-01).

## For developers

| 1.20.1 Forge | 1.21.1 NeoForge |
|---|---|
| Level capabilities | Data attachments, `common/Attachments` |
| `SimpleChannel`, two packets | One payload, `common/network/ProspectingPayload` |
| `CommonProxy`, `ClientProxy` | `client/GeolosysClient`, client only |
| Common config loaded by hand | STARTUP config |
| Overlay event | GUI layer |
| `ResourceLocation` constructors, `ForgeRegistries` | `ResourceLocation.parse`, `BuiltInRegistries` |

Upstream's own 1.21.1 branch (8.0.3) was used as a reference only, see D-N0-01.
