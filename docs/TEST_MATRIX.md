# Test matrix: 1.21.1

```
python scripts/verify.py server client packaged
```

Needs Java 21. `client` opens the game window for about a minute and closes it again. Each run writes `verification/<UTC time>/summary.md`, logs and pictures (not tracked by Git).

**7.3.1:** build, docs and client checks pass, 7 of 7 (run `20261230T074344Z`, source `7a419d6f`). Apart from the version, the jar differs from 7.3.0 only in the removed vanilla textures, so the server checks below still apply.

**7.3.0, 45 of 45 pass.** Tested source `4b74d4b542a3e153f34ed382a2b00ef9ca0aac82` from a clean checkout. Run `20261230T072011Z`, 45 of 45, server checks against the finished jar. Later commits change one line of test code and the records.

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
| T-USE-1 | Pick finds an ore 3 blocks down | Pass |
| T-PICK-1 to -5 | Uses (gold breaks on use 32), exact reach of the close scan, chunk signal without ore names, repair, Unbreaking, Mending | Pass |
| T-USE-2, -3 | Samples: right-click, lost support | Pass |
| T-NET-1 | Pick messages survive the network format | Pass |
| T-FUEL-1 | Burn times of 6 fuels | Pass |
| T-GEN-0 to -3 | Default frequency; every deposit, ore and sample generates (9 dimensions, a deposit forced in every chunk) | Pass |
| T-GEN-4 | Ore per chunk with shipped settings, 676 chunks each: Overworld, Nether, End | Pass |
| T-SAVE-1 | Pending blocks and generated chunks read back from the saved world file | Pass |
| T-CLIENT-1, -2 | Real client: 450 block states and items have models, textures and English names | Pass |
| T-CLIENT-3, -4 | Real client: "Found Ruby Ore down from you", depth display | Pass |
| T-CLIENT-5 | Real client: "Strong signal to the east, above you" from a gold pick | Pass |

Measured ore per chunk: Overworld 100.6, Nether 24.5, End 8.0 These vary a lot with the seed because a few deposit types hold over 1,000 blocks.

**Control run:** on 7.1.0 T-LOOT-4 and T-DEP-2 fail and T-BAD-1 stops with an error, so they do detect the bugs fixed in 7.1.1.
**Patchouli:** tested with 7.1.1 only: the finished jar with Patchouli 1.21.1-93 passed all server checks, including the Field Manual recipe. The rewritten pick page of 7.2.0 has not been opened in game.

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
| T-AUTHOR: a person installs, changes and repairs a datapack with only the guide | Needs a person who hasn't seen the code | N2 |
| A deposit for another mod with that mod installed | Only the case without the mod is tested | N2 |
