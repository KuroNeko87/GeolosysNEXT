# Release checklist: 1.21.1 7.3.2

- [x] Clean checkout builds and passes the automated checks
- [x] Licence, credits and changelog are current
- [ ] [N2](../milestones/N2.md) passed
- [x] Vanilla texture overrides removed (D-R1-02)
- [ ] Dedicated server started once with the finished jar
- [ ] Final jar rebuilt from the tagged commit, checksum recorded
- [x] A person installed the example datapack with only the guide (N2)
- [x] Two builds give the same jar
- [x] [Comparison with the original](../audits/PARITY_GATE.md) written
- [ ] KuroNeko87 accepts the comparison
- [ ] Wiki copy and example ZIP rebuilt with `scripts/package_docs.py`
- [ ] KuroNeko87 approves tagging and publication

## Known limitations for the release page

- Replaces the original Geolosys, can't be installed beside it
- New ores appear only in newly generated chunks
- Added ores have English names only
- Worlds from 1.20.1: untested, see PORTING.md

## Upgrading from the original Geolosys

Replace the jar. Existing config files keep `chunkSkipChance = 0.9`; set 0.84 for the intended amount of ore. Picks from older worlds start wearing out.
