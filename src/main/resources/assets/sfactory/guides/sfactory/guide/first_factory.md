---
navigation:
  title: Your first factory
  icon: iron_plate
  parent: getting_started.md
  position: 3
---

# Your first factory

This one turns an iron node into Iron Plates, 10 per minute, without you.

<GameScene zoom="2.5" interactive={true}>
  <Block x="9" y="-1" id="iron_resource_node" />
  <Block x="9" id="miner_mk1" p:facing="west" />
  <Block x="8" id="conveyor_mk1" p:facing="west" />
  <Block x="7" id="conveyor_mk1" p:facing="west" />
  <Block x="5" id="smelter" p:facing="north" p:formed="true" />
  <Block x="4" y="0" z="0" id="machine_frame" p:formed="true" />
  <Block x="6" y="1" z="1" id="machine_frame" p:formed="true" />
  <Block x="3" id="conveyor_mk1" p:facing="west" />
  <Block x="1" id="constructor" p:facing="north" p:formed="true" />
  <Block x="0" y="0" z="0" id="machine_frame" p:formed="true" />
  <Block x="2" y="1" z="1" id="machine_frame" p:formed="true" />
  <Block x="-1" id="conveyor_mk1" p:facing="west" />
  <Block x="-2" id="minecraft:chest" />
  <Block x="8" z="4" id="biomass_burner" p:facing="north" p:formed="true" />
  <Block x="9" y="1" z="5" id="machine_frame" p:formed="true" />
  <Block x="5" z="4" id="power_pole" p:part="bottom" />
  <Block x="5" y="1" z="4" id="power_pole" p:part="middle" />
  <Block x="5" y="2" z="4" id="power_pole" p:part="top" />
  <LineAnnotation from="5.5 2.9 4.5" to="8.5 2 5.5" color="#d08020" thickness="0.05" />
  <LineAnnotation from="5.5 2.9 4.5" to="9.5 1 0.5" color="#d08020" thickness="0.05" />
  <LineAnnotation from="5.5 2.9 4.5" to="5.5 2 1.5" color="#d08020" thickness="0.05" />
  <LineAnnotation from="5.5 2.9 4.5" to="1.5 2 1.5" color="#d08020" thickness="0.05" />
  <BlockAnnotation x="9" color="#ff9c2a">The Miner digs Raw Iron</BlockAnnotation>
  <BoxAnnotation min="4 0 0" max="7 2 2" color="#ff9c2a" alwaysOnTop={true}>The Smelter makes Iron Ingots</BoxAnnotation>
  <BoxAnnotation min="0 0 0" max="3 2 2" color="#ff9c2a" alwaysOnTop={true}>The Constructor makes Iron Plates</BoxAnnotation>
  <BoxAnnotation min="8 0 4" max="10 2 6" color="#ff9c2a" alwaysOnTop={true}>The Biomass Burner makes power</BoxAnnotation>
</GameScene>

1. **Miner.** Put a <ItemLink id="miner_mk1" /> on an iron node, with its front to where the factory goes.
2. **Power.** Build a <ItemLink id="biomass_burner" /> with the [Build Gun](build_gun.md) and put in coal, wood or any other furnace fuel. Place a <ItemLink id="power_pole" /> between everything. Then click the burner and the pole with <ItemLink id="power_wire" />. Do the same from the pole to each machine.
3. **Smelter.** Build a <ItemLink id="smelter" />, click it and choose Iron Ingot.
4. **Constructor.** Build a <ItemLink id="constructor" /> behind it and choose Iron Plate.
5. **Belts.** Lay a <ItemLink id="conveyor_mk1" /> from the Miner to the blue port of the Smelter. Then go from its orange port to the blue port of the Constructor, and from there to a chest.

The machines need <Value of="use" n="65" /> FE/t together and the burner makes up to <Value of="made" n="150" />, so there is some left.

## What next

* A normal iron node gives 60 ore per minute and one Smelter takes 30. Split the belt with a <ItemLink id="splitter" /> and build a second line, for Iron Rods.
* Does something stand still? Click the pole with an empty hand. The [Factory Overview](overview.md) says what is wrong and where.
* Iron Plates and Screws together make Reinforced Iron Plates, and those open up faster [tiers](tiers.md).
* A Coal Generator runs by itself with water and coal, see [Power](power.md).
