# Release checklist: 1.21.1 7.3.0

- [x] Clean checkout builds and passes the automated checks
- [x] Licence, credits and changelog are current
- [ ] [N2](../milestones/N2.md) passed
- [ ] Decide on the vanilla texture overrides, see LICENSE_AUDIT.md
- [ ] Dedicated server started once with the finished jar
- [ ] Final jar rebuilt from the tagged commit, checksum recorded
- [ ] A person followed the guide unaided (T-AUTHOR)
- [ ] Wiki copy and example ZIP rebuilt with `scripts/package_docs.py`
- [ ] KuroNeko87 approves tagging and publication

## Known limitations for the release page

- Replaces the original Geolosys, can't be installed beside it
- New ores appear only in newly generated chunks
- Added ores have English names only
- Worlds from 1.20.1: untested, see PORTING.md

## Upgrading from the original Geolosys

Replace the jar. Existing config files keep `chunkSkipChance = 0.9`; set 0.84 for the intended amount of ore. Picks from older worlds start wearing out.
