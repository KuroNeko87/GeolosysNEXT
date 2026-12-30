# Comparison with the original: 1.20.1

2026-12-30 UTC · original `b701f0e4` · candidate 7.3.2 `d488fbcd` · jar SHA-256 `9d8b26af3515f13a93c52297ca12c819691df1327f45a7e3f15e0b9fbfa31078`

**Recommendation: accept.** Accepted by KuroNeko87 on 2026-12-30 as the baseline for later versions.

## Result

- Of the original's 642 resource files, 611 are identical. 26 are changed and 5 removed, all listed below.
- Every behaviour of the original has a row in [parity.csv](../parity.csv): F-01 and F-03 to F-16.
- 48 of 48 automated checks pass (run `20261230T080709Z`), see [TEST_MATRIX.md](../TEST_MATRIX.md).
- Two clean builds in different folders give the same jar.
- No open fault of severity S1 or S2.
- Played by a person: KuroNeko87 played the finished 7.3.2 jar and reported that it works, see [R1](../milestones/R1.md).

## Differences from the original, all on purpose

| Difference | Reason |
|---|---|
| Three picks that wear out; the chunk scan is vague | D-M3-01 to -05 |
| More chunks with deposits: `chunkSkipChance` 0.84 instead of 0.9 | D-M1-07 |
| At least 3 samples per deposit, more for big ones | BUG-M2-06 |
| 20 more deposits share the same chunks, so each original deposit is less common than before | D-M1-03 |
| Autunite places no air pockets; no experience with Silk Touch; faulty deposits are skipped with a clear message | Faults of the original |
| `raw_materials/yellorium` tag removed | Its entry stopped the whole raw materials tag from loading (BUG-M1-01) |
| Options without effect removed | D-M4-03 |
| Vanilla textures no longer restyled | D-R1-02 |

## Not verified

- A dedicated server from the official installer with a player joining
- Immersive Engineering recipes, and the pages of the Field Manual
- Other loader versions than the one tested
