# Test matrix: 1.21.1

```
python scripts/verify.py server client packaged
```

Needs Java 21. `client` opens the game window for about a minute and closes it again. Each run writes `verification/<UTC time>/summary.md`, logs and pictures (not tracked by Git).

Recorded run: `20261230T054008Z`, source `9e32735bd35a548638d04b22bad8625972ed390d` from a clean checkout, Linux x86_64, NeoForge 21.1.248, 3.5 GB heap, software rendering. Result: **33 of 33 pass** (server checks ran against the finished jar with only the verification mod installed).

| Test | What | Result |
|---|---|---|
| T-REG-1 | All 396 block, item and feature ids match `registry-ids.txt` | Pass |
| T-TOOL-1 | Tool type and mining tier of ores | Pass |
| T-LOOT-1 | Every ore and sample drops something | Pass |
| T-LOOT-2 | Silk Touch gives exactly the ore | Pass |
| T-LOOT-3 | Fortune increases drops | Pass |
| T-LOOT-4, -5 | Experience, none with Silk Touch | Pass |
| T-LOOT-6 | 85 drop tables of the added ores match `expected-drops.txt` (1000 rolls each) | Pass |
| T-REC-1, -2 | All recipes load, clusters smelt to the right item | Pass |
| T-TAG-1 | Common tags and sample ground | Pass |
| T-DEP-1 to -3 | 47 deposits load, none places air, no unused sample | Pass |
| T-BAD-1 | Malformed deposits: height, weights, missing keys, spread, unknown block | Pass |
| T-USE-1 | Pick finds an ore 3 blocks down | Pass |
| T-USE-2, -3 | Samples: right-click, lost support | Pass |
| T-NET-1 | Pick messages survive the network format | Pass |
| T-FUEL-1 | Burn times of 6 fuels | Pass |
| T-GEN-0 to -3 | Default frequency; every deposit, ore and sample generates (9 dimensions, a deposit forced in every chunk) | Pass |
| T-GEN-4 | Ore per chunk with shipped settings, 676 chunks each: Overworld, Nether, End | Pass |
| T-SAVE-1 | Pending blocks and generated chunks read back from the saved world file | Pass |
| T-CLIENT-1, -2 | Real client: 448 block states and items have models, textures and English names | Pass |
| T-CLIENT-3, -4 | Real client: "Found Ruby Ore down from you", depth display | Pass |

Measured ore per chunk: Overworld 106.2, Nether 23.9, End 8.0. These vary a lot with the seed because a few deposit types hold over 1,000 blocks.

**Control run:** on 7.1.0 T-LOOT-4 and T-DEP-2 fail and T-BAD-1 stops with an error, so they do detect the bugs fixed in 7.1.1.
**Patchouli:** a separate run of the finished jar with Patchouli 1.21.1-93 passed all server checks, including the Field Manual recipe (96 recipes instead of 95). Built before the final commit; mod code identical.

## Not tested

| What | Why | Where it is tracked |
|---|---|---|
| Dedicated server from the official installer | Needs acceptance of the Minecraft EULA by the owner | N2 |
| Two clients on one server | No shared state between players: the pick answers only its user | N2 |
| Full modpack | Needs the pack | N2 |
| Immersive Engineering recipes | Mod not installed in the test run; compared with its 1.21.1 source only | N2 |
| World upgraded from 1.20.1 | No sample world | N2 |
| NeoForge versions other than 21.1.248 | One version tested | N2 |
| Languages other than English | Added ores show English names there | Unscheduled |
