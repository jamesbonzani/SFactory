---
navigation:
  title: Dimensional tech
  icon: umbrite_fluctuator
  parent: later.md
  position: 4
item_ids:
  - dimensional_storage
  - dimensional_bag
  - belt_link
  - pipe_link
  - power_link
  - hypertube_gate
---

# Dimensional Tech

Umbrite Fluctuators and Alclad Aluminum Sheets unlock things that work across any distance, also between dimensions.

## Storage

Belt items into a <ItemLink id="dimensional_storage" /> and you can reach them anywhere. Each block adds room for 27 kinds of item, four stacks each. It uses <Value of="use" n="100" /> FE/t while items come in.

A <ItemLink id="dimensional_bag" /> opens it from anywhere, and while you carry it, the Build Gun, Blueprints and planners build from it too. Teams share their storage.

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
* Step into a <ItemLink id="hypertube_gate" /> and you shoot out of the other one. Each trip costs <Value of="use" n="10000" /> FE.

Both ends of a Belt, Pipe or Power Link must be loaded, so put a [Factory Beacon](market.md) at a distant end. Click a link with an empty hand to see where its other end is and what it needs.

## Recipes

<Row>
  <RecipeFor id="dimensional_storage" />
  <RecipeFor id="dimensional_bag" />
</Row>
<Row>
  <RecipeFor id="belt_link" />
  <RecipeFor id="pipe_link" />
</Row>
<Row>
  <RecipeFor id="power_link" />
  <RecipeFor id="hypertube_gate" />
</Row>
