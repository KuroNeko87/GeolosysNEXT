# Release checklist: 1.20.1 7.3.2

- [x] Clean checkout builds and passes the automated checks
- [x] Licence, credits and changelog are current
- [x] Finished jar works in a normal install, see [R1](../milestones/R1.md)
- [x] Vanilla texture overrides removed (D-R1-02)
- [ ] Dedicated server started once with the finished jar
- [x] Final jar rebuilt from the tagged commit, checksum in the [release notes](RELEASE_NOTES.md)
- [ ] A person followed the guide unaided (T-AUTHOR)
- [x] Two builds give the same jar
- [x] [Comparison with the original](../audits/PARITY_GATE.md) written
- [x] KuroNeko87 accepts the comparison
- [x] Wiki copy and example ZIP rebuilt with `scripts/package_docs.py`
- [x] KuroNeko87 approves tagging and publication (2026-12-30)

## Known limitations for the release page

- Replaces the original Geolosys, can't be installed beside it
- New ores appear only in newly generated chunks
- Added ores have English names only


## Upgrading from the original Geolosys

Replace the jar. Existing config files keep `chunkSkipChance = 0.9`; set 0.84 for the intended amount of ore. Picks from older worlds start wearing out.
