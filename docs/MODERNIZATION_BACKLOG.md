# Ideas for later

Nothing here is planned until a release is accepted. Fixes for faults go to [ISSUE_REGISTER.md](ISSUE_REGISTER.md).

| ID | Now | Idea | Benefit | Risk and effort | Done when |
|---|---|---|---|---|---|
| B-01 | Same seed gives slightly different deposits (BUG-M2-08) | Fixed order when choosing blocks | Seeds can be shared and compared | Changes generation of new chunks; small | Two runs give identical chunks |
| B-02 | Depth, spread and size take trial and error | A command that places one deposit at the player | Faster work for pack makers | New feature; small | `/geolosys place <deposit>` works for all five types |
| B-03 | One biome tag per deposit | A list of biomes or tags | No need for own tag files | Format grows, old files must keep working; small | Old and new files load |
| B-04 | A deposit can't be limited to one dimension if biomes are shared | Optional list of dimensions | Modded dimensions with overworld biomes | Small | Tested with two dimensions |
| B-05 | Added ores have English names only | Translations | Players in other languages | Needs translators | Names present in the 5 other languages of the original |
| B-06 | Speed of generation isn't measured | Measure, then decide | Know whether it matters | Medium | Before and after numbers for the same seed |
