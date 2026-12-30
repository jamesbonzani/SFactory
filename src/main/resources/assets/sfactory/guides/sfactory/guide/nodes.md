---
navigation:
  title: Nodes and Miners
  icon: iron_resource_node
  parent: getting_started.md
  position: 1
item_ids:
  - miner_mk1
  - miner_mk2
  - miner_mk3
  - node_scanner
  - node_scanner_mk2
  - iron_resource_node
  - copper_resource_node
  - limestone_resource_node
  - coal_resource_node
  - aurite_resource_node
  - raw_quartz_resource_node
  - bauxite_resource_node
  - sulfur_resource_node
  - umbrite_resource_node
  - uranium_resource_node
  - raw_uranium
  - encased_uranium_cell
---

# Resource Nodes and Miners

A resource node is a special block in the middle of a patch of ore, and it never runs out. Put a <ItemLink id="miner_mk1" /> on it, give it power, and it digs forever.

<GameScene zoom="4" interactive={true}>
  <Block x="-1" y="-1" id="minecraft:stone" /><Block x="-1" y="-1" z="-1" id="minecraft:iron_ore" /><Block x="-1" y="-1" z="1" id="minecraft:stone" />
  <Block y="-1" z="-1" id="minecraft:stone" /><Block y="-1" id="iron_resource_node" /><Block y="-1" z="1" id="minecraft:iron_ore" />
  <Block x="1" y="-1" z="-1" id="minecraft:iron_ore" /><Block x="1" y="-1" id="minecraft:stone" /><Block x="1" y="-1" z="1" id="minecraft:stone" />
  <Block id="miner_mk1" p:facing="north" />
  <Block z="-1" id="conveyor_mk1" p:facing="north" />
  <BlockAnnotation y="-1" color="#ff9c2a">The node</BlockAnnotation>
</GameScene>

Ore comes out of the Miner's front, onto a belt or into a chest. It also holds a little itself, which you can take out by hand.

## Where to Find Them

| Node | Where |
| --- | --- |
| Iron, copper, limestone, coal | On the surface, in groups of up to four, with some ore around them |
| Aurite, raw quartz, bauxite | On the floors of caves |
| Oil | Pools in deserts, swamps and badlands, and on the sea floor. Needs an [Oil Extractor](oil.md) |
| Sulfur | The Nether, which also has rich aurite and quartz nodes |
| Umbrite | Caves deep underground, and rich ones on the outer islands of the End |
| Uranium | Rare, on cave floors deep underground. It glows, so look for green light |

Nether Quartz works in every recipe that takes Raw Quartz. No aurite nearby? A Constructor makes Gold Wire from Gold Ingots, and it works in every recipe that takes Aurite Wire.

Cave spiders gather around umbrite and uranium nodes while you are near, up to three at a time. Light up the cave and they stop coming.

An Assembler makes <ItemLink id="encased_uranium_cell" />s from Raw Uranium and Concrete. One burns as long as 20 coal in a Biomass Burner, but they are worth far more as fuel rods for [nuclear power](nuclear.md).

A <ItemLink id="node_scanner" /> finds nodes within 128 blocks that do not have a Miner yet. Use it to scan, or sneak and use it to switch resource. It keeps pointing the way while you hold it. It only looks for resources you have picked up at least once.

The <ItemLink id="node_scanner_mk2" /> looks for every resource, up to 512 blocks away, but only in land that has been explored.

<RecipeFor id="node_scanner" />
<RecipeFor id="node_scanner_mk2" />

## How Fast

Click a node with an empty hand to see how rich it is. Items per minute:

| Miner | Impure | Normal | Pure | Power (FE/t) |
| --- | --- | --- | --- | --- |
| Mk.1 | 30 | 60 | 120 | <Value of="use" n="25" /> |
| Mk.2 | 60 | 120 | 240 | <Value of="use" n="75" /> |
| Mk.3 | 120 | 240 | 480 | <Value of="use" n="225" /> |

Click a Miner with a better one to swap it. [Power Shards](overclocking.md) speed it up more.

## Recipes

<Row>
  <RecipeFor id="miner_mk1" />
  <RecipeFor id="miner_mk2" />
  <RecipeFor id="miner_mk3" />
</Row>
