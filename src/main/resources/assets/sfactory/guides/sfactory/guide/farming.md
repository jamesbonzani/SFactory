---
navigation:
  title: Farming
  icon: biomass
  position: 45
item_ids:
  - greenhouse
  - biomass
  - solid_biofuel
---

# Farming

## The Greenhouse

The <ItemLink id="greenhouse" /> grows crops and trees, built with the [Build Gun](build_gun.md) once you have made a Reinforced Iron Plate. Put one seed, sapling or other plant into it, and it grows that plant: there is no recipe to pick. The seed stays there and is never used up, like the node under a Miner. Every harvest needs water through a [pipe](pipes.md) (10 buckets a minute) and power (<Value of="use" n="20" /> FE/t), and a better frame tier makes it faster.

| Plant | Each harvest |
| --- | --- |
| Wheat seeds, beetroot seeds, cactus, mushrooms | 2 every 30 seconds |
| Carrot, potato, sugar cane, cocoa beans, sweet berries, kelp, nether wart | 3 every 30 seconds |
| Bamboo | 4 every 30 seconds |
| Melon seeds | 7 melon slices every 30 seconds |
| Pumpkin seeds | 1 pumpkin every 30 seconds |
| A sapling or mangrove propagule | 4 logs of its tree every minute |

Bone meal in the second slot doubles a harvest; each harvest uses one. Datapacks can add plants of other mods with recipes of the type `sfactory:greenhouse`, written like a Refinery recipe.

<RecipeFor id="greenhouse" />

## Biomass

A <ItemLink id="biomass_burner" /> burns anything a furnace burns (a log as long as the four planks it makes), but plants burn better once a Constructor has pressed them into <ItemLink id="biomass" />:

| Constructor takes | Makes |
| --- | --- |
| 4 leaves or 4 saplings | 5 Biomass |
| 1 log | 5 Biomass |
| 2 crops, such as wheat, carrots or sugar cane | 3 Biomass |
| 2 Biomass | 1 <ItemLink id="solid_biofuel" /> |

Biomass burns 0.6 times as long as coal, Solid Biofuel 1.5 times as long. Both burn in furnaces and the [Chainsaw](gear.md) too.

The [Market](market.md) trades Biomass and Solid Biofuel, but no crops: villagers already trade those.
