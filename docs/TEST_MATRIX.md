# Test matrix: 1.20.1

```
python scripts/verify.py server client
```

Needs Java 17. `client` opens the game window for about a minute and closes it again. Each run writes `verification/<UTC time>/summary.md`, logs and pictures (not tracked by Git).

**7.3.1:** build, docs and client checks pass, 7 of 7 (run `20261230T074228Z`, source `6d016b1c`). Apart from the version, the jar differs from 7.3.0 only in the removed vanilla textures, so the server checks below still apply.

**7.3.0, 45 of 45 pass.** Tested source `9b8a96b1bb2e04689e30bce63907de39d8524166` from a clean checkout. Server checks: run `20261230T072807Z`, 40 of 40. Client checks: run `20261230T072013Z` on `075eda69`, 5 of 5; the two commits differ only in one line of test code. One earlier attempt on 1.20.1 failed because a new check counted debug messages and the machine ran out of memory; neither was a fault of the mod.

| Test | What | Result |
|---|---|---|
| T-REG-1 | All 398 block, item and feature ids match `registry-ids.txt` | Pass |
| T-TOOL-1 | Tool type and mining tier of ores | Pass |
| T-LOOT-1 | Every ore and sample drops something | Pass |
| T-LOOT-2 | Silk Touch gives exactly the ore | Pass |
| T-LOOT-3 | Fortune increases drops | Pass |
| T-LOOT-4, -5 | Experience, none with Silk Touch | Pass |
| T-LOOT-6 | 85 drop tables of the added ores match `expected-drops.txt` (1000 rolls each) | Pass |
| T-REC-1, -2 | All recipes load, clusters smelt to the right item | Pass |
| T-TAG-1 | Common tags and sample ground | Pass |
| T-DEP-1 to -4 | 47 deposits load, none places air, no unused sample, sample counts | Pass |
| T-BAD-1 | Malformed deposits: height, weights, missing keys, spread, unknown block | Pass |
| T-DATA-1 | The example ZIP: titanium changed, diorite off, new deposit loaded, Create deposit skipped without Create | Pass |
| T-DATA-2 | The new deposit generates in the world with its samples | Pass |
| T-DATA-3 | 11 typical mistakes are named with file and field; the other deposits stay | Pass |
| T-DATA-4 | Without the datapacks everything is back to the defaults | Pass |
| T-DOC-1 | Links, headings, JSON, settings and the ore list in the docs match the code; the ZIP matches its source | Pass |
| T-USE-1 | Pick finds an ore 3 blocks down (server side only checks that the scan runs; the message is covered by T-CLIENT-3) | Pass |
| T-PICK-1 to -5 | Uses (gold breaks on use 32), exact reach of the close scan, chunk signal without ore names, repair, Unbreaking, Mending | Pass |
| T-USE-2, -3 | Samples: right-click, lost support | Pass |
| T-NET-1 | Pick messages survive the network format | Pass |
| T-FUEL-1 | Burn times of 6 fuels | Pass |
| T-GEN-0 to -3 | Default frequency; every deposit, ore and sample generates (9 dimensions, a deposit forced in every chunk) | Pass |
| T-GEN-4 | Ore per chunk with shipped settings, 676 chunks each: Overworld, Nether, End | Pass |
| T-SAVE-1 | Pending blocks and generated chunks survive the save format | Pass |
| T-CLIENT-1, -2 | Real client: 450 block states and items have models, textures and English names | Pass |
| T-CLIENT-3, -4 | Real client: "Found Ruby Ore down from you", depth display | Pass |
| T-CLIENT-5 | Real client: "Strong signal to the east, above you" from a gold pick | Pass |

Measured ore per chunk: Overworld 80.9, Nether 27.3, End 9.8 (other runs: Overworld up to 99). These vary a lot with the seed because a few deposit types hold over 1,000 blocks.

**Control run:** on 7.1.0 T-LOOT-4 and T-DEP-2 fail and T-BAD-1 stops with an error, so they do detect the bugs fixed in 7.1.1.

## Not tested

| What | Why | Where it is tracked |
|---|---|---|
| The finished jar in a normal install | Development runs use differently named classes on this version | R1 |
| Dedicated server from the official installer | Needs acceptance of the Minecraft EULA by the owner | R1 |
| Two clients on one server | No shared state between players: the pick answers only its user | R1 |
| Full modpack | Needs the pack | R1 |
| Immersive Engineering recipes | Mod not installed in the test run | R1 |
| Forge versions other than 47.1.106 | One version tested | R1 |
| Field Manual with Patchouli | Not installed in the test run | R1 |
| Languages other than English | Added ores show English names there | Unscheduled |
| T-AUTHOR: a person installs, changes and repairs a datapack with only the guide | Needs a person who hasn't seen the code | R1 |
| A deposit for another mod with that mod installed | Only the case without the mod is tested | R1 |
