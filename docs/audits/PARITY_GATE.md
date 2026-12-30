# Comparison with the original: 1.21.1

2026-12-30 UTC · original `b701f0e4` · candidate 7.3.2 `477fb170` · jar SHA-256 `5987270775aa5f903731930a4e8a8d2cc7c22b58f8e4ead0cf8531fee180849b`

**Recommendation: accept.** Accepted by KuroNeko87 on 2026-12-30 as the baseline for later versions.

## Result

- Of the original's 642 resource files, 506 are identical. The others are converted to the 1.21.1 format, moved, or listed below.
- Every behaviour of the original has a row in [parity.csv](../parity.csv): F-01 and F-03 to F-16.
- 48 of 48 automated checks pass (run `20261230T081259Z`), see [TEST_MATRIX.md](../TEST_MATRIX.md).
- Two clean builds in different folders give the same jar.
- No open fault of severity S1 or S2.
- Played by a person: KuroNeko87 played 7.3.1 in the pack: start, samples and ores, picks, recipes and duplicates, and the example datapack all work. 7.3.2 differs only in the diamond fix and the build time.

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
| Some deposits gain biomes | NeoForge groups biomes differently, see [PORTING.md](../../PORTING.md) |
| A diamond feature that Minecraft added later is also removed | BUG-R1-01. Without it, vanilla diamonds generate beside kimberlite |

## Not verified

- Writing an own datapack with only the guide: just the example was confirmed
- A dedicated server from the official installer with a player joining
- A world moved from 1.20.1
- Immersive Engineering recipes, and the pages of the Field Manual
- Other loader versions than the one tested
