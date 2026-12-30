---
navigation:
  title: Dimensional tech
  icon: umbrite_fluctuator
  parent: later.md
  position: 4
item_ids:
  - dimensional_storage
  - dimensional_storage_mk2
  - dimensional_storage_mk3
  - dimensional_interface
  - dimensional_expansion
  - dimensional_compressor
  - dimensional_nexus
  - dimensional_bag
  - belt_link
  - pipe_link
  - power_link
  - personal_power_link
  - hypertube_gate
  - dimensional_wrench
---

# Dimensional Tech

Umbrite Fluctuators unlock things that work across any distance, also between dimensions.

You can make a Mk.1 Dimensional Input and a Dimensional Bag soon after your first plastic, once you have a Manufacturer. Put an input at your oil plant and you can take its plastic and rubber out of the bag at home. The Mk.2 and Mk.3 inputs, the Personal Power Link and the Hypertube Gate also need Alclad Aluminum Sheets. Everything else here does not.

## Storage

You have one Dimensional Storage, which you can reach anywhere. It starts with room for 16 kinds of item, one stack of each.

* Each <ItemLink id="dimensional_expansion" /> you use adds 16 kinds, up to 128.
* Each <ItemLink id="dimensional_compressor" /> adds one stack of each kind, up to 16.
* Each <ItemLink id="dimensional_nexus" /> adds 64 kinds and 16 stacks of each on top of that. You can use 4, and they take [Xenium](xenium.md).

Belt items into a Dimensional Input to send them there. An input takes one kind of item, the first that comes in. Sneak and click it to let it take another kind. Inputs add no room; more inputs only send more kinds at once.

| Input | Items per minute | Power while items come in |
| --- | --- | --- |
| <ItemLink id="dimensional_storage" /> | 120 | <Value of="use" n="100" /> FE/t |
| <ItemLink id="dimensional_storage_mk2" /> | 480 | <Value of="use" n="250" /> FE/t |
| <ItemLink id="dimensional_storage_mk3" /> | 1200 | <Value of="use" n="500" /> FE/t |

Click an input with a better one to upgrade it in place.

A <ItemLink id="dimensional_bag" /> opens it from anywhere, and while you carry it, the Build Gun, Blueprints and planners build from it too. Teams share their storage.

## Storage Networks of Other Mods

A powered <ItemLink id="dimensional_interface" /> opens your Dimensional Storage to other mods. Put an AE2 Storage Bus on it, and your ME network can see, take and store everything in there. Items go in at up to 480 per minute, and come out as fast as the network asks.

The Build Gun can link to that network, or to the interface itself: sneak and use it on the block. If you also carry a Dimensional Bag, nothing is counted twice.

## Links

Links work in pairs: each one you place connects to the last.

<GameScene zoom="3" interactive={true}>
  <Block x="7" id="conveyor_mk3" p:facing="west" />
  <Block x="6" id="conveyor_mk3" p:facing="west" />
  <Block x="5" id="belt_link" p:facing="west" />
  <Block x="1" id="belt_link" p:facing="west" />
  <Block x="0" id="conveyor_mk3" p:facing="west" />
  <Block x="-1" id="conveyor_mk3" p:facing="west" />
  <LineAnnotation from="4.9 0.5 0.5" to="2.1 0.5 0.5" color="#a060ff" thickness="0.04" />
  <BlockAnnotation x="5" color="#a060ff">Items go in at the back</BlockAnnotation>
  <BlockAnnotation x="1" color="#a060ff">and come out at the front of the other end, however far away</BlockAnnotation>
</GameScene>

* A <ItemLink id="belt_link" /> moves items and a <ItemLink id="pipe_link" /> moves fluid. Each end uses <Value of="use" n="500" /> FE/t while something passes through.
* A <ItemLink id="power_link" /> is a pole with 8 wires that shares power with its other end, losing a little on the way.
* Wire a <ItemLink id="personal_power_link" /> to a powered pole, and it charges the items of whoever placed it, anywhere and in any dimension, as fast as a Mk.2 pole. A pole within 8 blocks charges first.
* Step into a <ItemLink id="hypertube_gate" /> and you shoot out of the other one. Each trip costs <Value of="use" n="10000" /> FE.

To change which ends belong together, click one end with a <ItemLink id="dimensional_wrench" /> and then another of the same kind. Sneak and click an end with it to unlink it.

Both ends of a Belt, Pipe or Power Link, and a Personal Power Link, must be loaded, so put a [Factory Beacon](market.md) at a distant end. Click a link with an empty hand to see where its other end is and what it needs.

## Recipes

<Row>
  <RecipeFor id="dimensional_storage" />
  <RecipeFor id="dimensional_storage_mk2" />
</Row>
<Row>
  <RecipeFor id="dimensional_storage_mk3" />
  <RecipeFor id="dimensional_bag" />
</Row>
<Row>
  <RecipeFor id="dimensional_expansion" />
  <RecipeFor id="dimensional_compressor" />
  <RecipeFor id="dimensional_nexus" />
</Row>
<Row>
  <RecipeFor id="belt_link" />
  <RecipeFor id="pipe_link" />
</Row>
<Row>
  <RecipeFor id="power_link" />
  <RecipeFor id="hypertube_gate" />
</Row>
<Row>
  <RecipeFor id="personal_power_link" />
  <RecipeFor id="dimensional_wrench" />
</Row>
<RecipeFor id="dimensional_interface" />
