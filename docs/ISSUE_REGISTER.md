# Issue register

Severity: S1 crash or data loss, S2 wrong gameplay, S3 minor.

## Open

| ID | Sev. | Problem | Impact | Workaround | Target |
|---|---|---|---|---|---|
| BUG-M2-08 | S3 | The same seed doesn't give exactly the same deposits in two game sessions (block maps are iterated in memory order) | Only matters when comparing seeds | None | Unscheduled |
| BUG-N1-01 | S3 | A 1.20.1 world loses the list of half-placed deposits when upgraded | Some deposits at the edge of explored land may be cut off | Finish exploring before upgrading | N2, untested |
| BUG-N1-02 | S3 | `averageSamplesPerChunk` and `replacerTag` from upstream 8.x datapacks are ignored | Such deposits load but use this fork's sample count and default host rocks | Use `blockStateMatchers` | Unscheduled |

## Fixed

| ID | Sev. | Problem | Fixed in | Retest |
|---|---|---|---|---|
| BUG-M1-01 | S2 | `forge:raw_materials` failed to load for the whole pack because of a leftover yellorium entry (upstream) | 7.1.0 | T-TAG-1 |
| BUG-M1-02 | S3 | No samples on Nether or End ground (upstream) | 7.1.0 | T-TAG-1, T-GEN-3 |
| BUG-M2-01 | S2 | Deepslate autunite placed air pockets, `minecraft:deepslate_granite` doesn't exist (upstream, also in 8.0.3) | 7.1.1 | T-DEP-2 |
| BUG-M2-02 | S2 | Ores gave experience with Silk Touch, repeatable without limit (upstream) | 7.1.1 | T-LOOT-4 |
| BUG-M2-03 | S1 | Impossible height, spread or radius in a datapack deposit crashed world generation (upstream) | 7.1.1 | T-BAD-1 |
| BUG-M2-04 | S2 | Unknown blocks in a deposit were placed as air (upstream) | 7.1.1 | T-BAD-1 |
| BUG-M2-05 | S2 | The pick named every ore in the chunk, so samples were barely needed (upstream) | 7.2.0 | T-PICK-3 |
| BUG-M2-06 | S3 | Sample count didn't follow deposit size: size 40 gave 4, size 39 gave 10 (upstream) | 7.2.0 | T-DEP-4 |
| BUG-M2-07 | S3 | One anvil sound per ore block found (upstream) | 7.2.0 | By reading the code only |
| BUG-N0-01 | S2 | Galena missing from meadows and snowy plains after the tag change (found during the port, never shipped) | 7.1.1 for 1.21.1 | Biome comparison in N1 |
| BUG-M4-01 | S1 | A deposit file that isn't a `{...}` block could stop all datapacks from loading (upstream) | 7.3.0 | T-DATA-3 |
| BUG-M4-02 | S3 | Messages about faulty deposits didn't name the file (upstream) | 7.3.0 | T-DATA-3 |
| BUG-M4-03 | S3 | Chances such as 0.1 + 0.2 + 0.7 were rejected; `deepslate` without `minecraft:` was silently ignored (upstream) | 7.3.0 | T-DATA-3 |
| BUG-R1-01 | S2 | Vanilla deepslate diamonds still generated, about 4 per chunk, because Minecraft added a feature after 1.20.1 | 7.3.2 | T-VAN-1 |
