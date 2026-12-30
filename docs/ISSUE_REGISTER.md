# Issue register

Severity: S1 crash or data loss, S2 wrong gameplay, S3 minor.

## Open

| ID | Sev. | Problem | Impact | Workaround | Target |
|---|---|---|---|---|---|
| BUG-M2-08 | S3 | The same seed doesn't give exactly the same deposits in two game sessions (block maps are iterated in memory order) | Only matters when comparing seeds | None | Unscheduled |
| BUG-M4-04 | S3 | Two builds of the same source give different checksums, because the jar contains the build time | A download can't be checked against a new build | Compare the contents | R1 |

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
| BUG-M4-01 | S1 | A deposit file that isn't a `{...}` block could stop all datapacks from loading (upstream) | 7.3.0 | T-DATA-3 |
| BUG-M4-02 | S3 | Messages about faulty deposits didn't name the file (upstream) | 7.3.0 | T-DATA-3 |
| BUG-M4-03 | S3 | Chances such as 0.1 + 0.2 + 0.7 were rejected; `deepslate` without `minecraft:` was silently ignored (upstream) | 7.3.0 | T-DATA-3 |
