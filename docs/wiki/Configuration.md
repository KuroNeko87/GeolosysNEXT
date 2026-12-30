# Configuration

Both files are in the `config` folder of the game or server and are created on the first start. **Restart the game after changing them.** Settings of deposits only affect chunks generated afterwards.

To restore a default, delete the line, or the whole file for all defaults, and start the game. A number outside its range is moved to the nearest allowed one.

## `geolosys-common.toml`

On a server, the server's file decides. Keep the pick durability the same on clients.

### Generation

| Setting | Default | Range | What it does |
|---|---|---|---|
| `chunkSkipChance` | 0.84 | 0 to 1 | Share of chunks without any deposit. Lower means more ore: 0.68 gives twice as many chunks with deposits, 0.92 half |
| `numPlutonsPerChunk` | 2 | 1 or more | How many deposits are tried in a chunk that wasn't skipped |
| `maxSamplesPerChunk` | 10 | 1 to 256 | Most sample piles one deposit leaves |
| `defaultReplacementMaterials` | 10 kinds of rock | Block ids | Rocks a deposit may replace if its file doesn't say. Add the stone of other mods here |
| `removeVeinOres` | false | true, false | Vanilla's large ore veins: `false` replaces their ore with Geolosys ore, `true` turns them into plain stone |
| `debugWorldgen` | false | true, false | Writes the place of every deposit to the log |

### Prospecting

| Setting | Default | Range | What it does |
|---|---|---|---|
| `picksWearOut` | true | true, false | `false` makes all picks last forever |
| `chunkScanNamesOres` | false | true, false | `true` names every ore in the chunk instead of the vague signal |
| `proPickDetectionBlacklist` | 10 kinds of rock | Block ids | Blocks the picks never report |

Each pick has its own section, `[prospecting."copper pick"]`, `"iron pick"` and `"gold pick"`:

| Pick | durability | range | width | chunkRadius |
|---|---|---|---|---|
| Copper | 190 | 8 | 5 | 0 |
| Iron | 250 | 12 | 5 | 0 |
| Gold | 32 | 12 | 9 | 1 |

`durability` (1 to 100000) is the number of uses. `range` (1 to 64) is how many blocks deep it names ores, `width` (1 to 33) how wide. `chunkRadius` (0 to 4) is how many chunks around the current one it senses: 0 is one chunk, 1 is 3x3.

## `geolosys-client.toml`

| Setting | Default | Range | What it does |
|---|---|---|---|
| `propickHUDX` | 2 | 0 or more | Distance of the depth display from the left |
| `propickHUDY` | 2 | 0 or more | Distance of the depth display from the top |
| `enableTagDebug` | true | true, false | Shows tags in advanced tooltips (F3+H) |

## Example: more ore, simpler picks

```toml
["feature control"]
	debugWorldgen = true

[prospecting]
	chunkSkipChance = 0.68
	chunkScanNamesOres = true
```

Change these lines in the existing file, start the game and create a new world. The log now shows `Generated ... in Chunk ...` lines, and right-clicking the ground with a pick names the ores below. To go back, delete the lines.

To change which ore generates where, use a [datapack](Datapacks.md).
