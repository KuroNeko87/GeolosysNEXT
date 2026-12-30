# How it works: 1.21.1

| Part | Where | Notes |
|---|---|---|
| Entry point | `Geolosys` and `client/GeolosysClient` | Config, registration, reload listener |
| Blocks, items, features, creative tab | `common/Registry` | Added ores are the lists at the top |
| Deposits | `api/world/AbstractDeposit`, `api/world/deposits/*` | One class per type, each reads its own JSON |
| Loading | `common/data/WorldGenDataLoader` | Reads `data/*/deposits/**` on start and `/reload` |
| Choosing | `common/world/PlutonRegistry` | Weighted pick among deposits whose `biomeTag` matches |
| Placing | `common/world/feature/DepositFeature`, `FeatureUtils` | Runs in every chunk except superflat |
| Prospecting | `common/items/ProPickItem`, `ProPickTier`, `common/utils/OreSignal`, `Prospecting`, `common/network/*` | Server scans. Only loaded chunks are read. Peat and other top layers don't count as a signal |
| Added content | `scripts/mineral_expansion/generate.py` | Writes textures, models, drops, recipes, tags, deposits and manual pages |
| Checks | `src/verify` | Separate mod, never in the released jar. `Platform` holds everything version-specific |

## Saved data

Stored per dimension in `data/neoforge_data_attachments.dat`:

| Key | Content | If lost |
|---|---|---|
| `geolosys:deposits` | Blocks waiting for a neighbouring chunk to generate | Deposits at the edge of explored land are cut off |
| `geolosys:chunks_generated` | Chunks already handled | Late blocks may be queued instead of placed |

Block and item ids are fixed by `src/verify/resources/registry-ids.txt`. Removing one breaks worlds.

## Network

One message, server to client: the block states found and an optional direction. The chunk signal is an ordinary translatable game message. Nothing is accepted from clients.

## Progression

Prospecting: copper pick, then iron, with gold for surveying. Stone pickaxe: chalcopyrite, magnetite, pyrolusite, lepidolite, magnesite, pyrite. Diamond: iridium, sheldonite, olivine. Iron: the other added ores. Seven metals need a blast furnace (D-M1-06).

## Public API

`GeolosysAPI.plutonRegistry` and `AbstractDeposit`, as in Geolosys 7.x. Upstream 8.x renamed both; addons written for 8.x don't work with this fork.
