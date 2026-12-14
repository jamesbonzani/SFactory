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

# Dimensional tech

Umbrite Fluctuators and Alclad Aluminum Sheets open up things that work across any distance, also between dimensions.

## Storage

Lead belts into a <ItemLink id="dimensional_storage" /> and the items are yours everywhere. Each block adds room for 27 kinds of items, four stacks of each. It takes <Value of="use" n="100" /> FE/t while items come in.

With a <ItemLink id="dimensional_bag" /> you open it from anywhere. While you carry the bag, the Build Gun, Blueprints and planners also use what is in there. Players on a team share their storage.

## Links

Links work in pairs: the next one you place is the other end of the last.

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

* A <ItemLink id="belt_link" /> moves items and a <ItemLink id="pipe_link" /> moves fluid. Each end takes <Value of="use" n="500" /> FE/t while something goes through.
* A <ItemLink id="power_link" /> is a pole for 8 wires that shares its power with its other end. A little is lost on the way.
* Step into a <ItemLink id="hypertube_gate" /> and you shoot out of the other one. A trip costs <Value of="use" n="10000" /> FE.

Both ends of a Belt, Pipe or Power Link have to be loaded. If one is far away, place a [Factory Beacon](market.md) there. Click a link with an empty hand to see where its other end is and what it needs.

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
