# Prospecting

**Samples tell you which ore is below. Picks tell you where it is.**

| Pick | Crafted from | Uses | Names ores within | Senses ore in |
|---|---|---|---|---|
| Copper | 3 copper ingots, 2 sticks | 190 | 8 blocks, 5x5 area | Its chunk |
| Iron | 3 iron ingots, 2 sticks | 250 | 12 blocks, 5x5 area | Its chunk |
| Gold | 3 gold ingots, 2 sticks | 32 | 12 blocks, 9x9 area | 3x3 chunks, with the direction |

All three have the same shape: three ingots in the top row, two sticks below the middle one.

## Using a pick

Right-click a block. The pick looks **into** the block, away from the side you clicked: click the floor to look down, a wall to look sideways.

1. If there is ore within reach, it is named: "Found Ruby Ore down from you".
2. If not, the pick senses the whole chunk and tells you roughly how much ore there is and how deep, but not which: "Strong signal in this area, deep below you". Gold also gives a direction: "Strong signal to the east, above you".
3. "Nothing found in this area" means no deposit in the chunks it looks at. Peat and other surface finds aren't sensed.

| Signal | Ore blocks |
|---|---|
| Faint | Fewer than 15 |
| Moderate | 15 to 79 |
| Strong | 80 or more |

![A golden pick reports a strong signal to the east](images/signal.png)

Holding a pick shows your height compared with sea level in the corner.

**A good routine:** sense from the surface near samples, walk a chunk further if the signal is faint, dig down where it is strong, then click the walls and floor of your shaft until the ore is named.

Picks are repaired with their own ingot in an anvil and take Unbreaking. Copper and iron also take Mending, gold doesn't. Clicking while sneaking doesn't use the pick.

Reach, uses and the vague signal can be changed, see [Configuration](Configuration.md).
