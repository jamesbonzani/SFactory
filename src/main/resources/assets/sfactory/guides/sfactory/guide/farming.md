---
navigation:
  title: Farming
  icon: biomass
  position: 45
item_ids:
  - greenhouse
  - biomass
  - solid_biofuel
  - compacted_biofuel
---

# Farming

## The Greenhouse

The <ItemLink id="greenhouse" /> grows crops and trees. Build it with the [Build Gun](build_gun.md) once you have made a Reinforced Iron Plate. Put in a seed, sapling or other plant and it grows that; there is no recipe to pick, and the seed is never used up. It needs [piped](pipes.md) water (10 buckets a minute) and power (<Value of="use" n="20" /> FE/t). Better frames make it faster.

| Plant | Each harvest |
| --- | --- |
| Wheat seeds, beetroot seeds, cactus, mushrooms | 2 every 30 seconds |
| Carrot, potato, sugar cane, cocoa beans, sweet berries, kelp, nether wart | 3 every 30 seconds |
| Bamboo | 4 every 30 seconds |
| Melon seeds | 7 melon slices every 30 seconds |
| Pumpkin seeds | 1 pumpkin every 30 seconds |
| A sapling or mangrove propagule | 4 logs of its tree every minute |

Bone meal in the second slot doubles a harvest, one per harvest. Datapacks can add plants from other mods with `sfactory:greenhouse` recipes, written like Refinery recipes.

<RecipeFor id="greenhouse" />

## Biomass

A <ItemLink id="biomass_burner" /> burns any furnace fuel, but plants burn better once a Constructor presses them into <ItemLink id="biomass" />:

| Constructor takes | Makes |
| --- | --- |
| 4 leaves or 4 saplings | 5 Biomass |
| 1 log | 5 Biomass |
| 2 crops, such as wheat, carrots or sugar cane | 3 Biomass |
| 2 Biomass | 1 <ItemLink id="solid_biofuel" /> |
| 9 Solid Biofuel | 1 <ItemLink id="compacted_biofuel" /> |

Biomass burns 0.6× as long as coal, Solid Biofuel 1.5×, Compacted Biofuel 13.5×. A Refinery also turns Compacted Biofuel and water into [Crude Oil](oil.md). Both work in furnaces and the [Chainsaw](gear.md) too.

The [Market](market.md) trades Biomass and Solid Biofuel, but not crops, since villagers already do.
