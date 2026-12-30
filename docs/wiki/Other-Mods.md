# Other mods

Nothing here is required.

## What works through shared tags

Ores, raw materials, ingots, nuggets, gems and dusts carry the common tags of the loader, `forge:` on 1.20.1 and `c:` on 1.21.1. A mod that accepts `ingots/tin` accepts this mod's tin. Aluminum is also tagged as aluminium.

**Several mods add the same metal?** Decide which one generates. Turn this mod's deposit off with a [datapack](Datapacks.md), or turn off the other mod's ore in its own settings.

## Making other ores follow the rules

To put another mod's ore into deposits, add a deposit with its blocks and a condition, like `create_zinc.json` in the [example](Datapacks.md), and stop that mod from generating its own. Any block can be a sample.

If another mod adds its own stone, add it to `defaultReplacementMaterials` in the [configuration](Configuration.md), or deposits leave holes in it.

## State of each integration

| Mod | What it does | Turning it off | Tested |
|---|---|---|---|
| Patchouli | Field Manual in the game | Leave Patchouli out | Recipe on 1.21.1; pages not checked by hand |
| Immersive Engineering | Coke oven, crusher and blast furnace fuel recipes | Override its recipes with a datapack | Not in the game |
| Mekanism | Osmium clusters carry its raw osmium tag | Not needed | Not in the game |
| Reactor mods | Autunite counts as yellorium ore | Override the tag | Tag only |
| JEI, EMI and similar | Show the recipes without a plugin | Not needed | Not in the game |

"Not in the game" means that the files are there but no test has been run with that mod installed. Reports are welcome.
