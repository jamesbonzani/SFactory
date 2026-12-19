---
navigation:
  title: Your First Factory
  icon: iron_plate
  parent: getting_started.md
  position: 3
---

# Your First Factory

This is a very basic factory: no splitting, no overclocking, no fancy logistics. It turns an iron node into 10 Iron Plates a minute, all on its own, and it teaches you everything the bigger ones need.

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

* Your ingredients list:
  * 1x <ItemLink id="miner_mk1" />
  * 1x <ItemLink id="smelter" /> and 1x <ItemLink id="constructor" />
  * 1x <ItemLink id="biomass_burner" /> and some fuel: coal, wood, or anything else a furnace burns
  * 1x <ItemLink id="power_pole" /> and a few <ItemLink id="power_wire" />
  * 29 <ItemLink id="machine_frame" />s for the three Build Gun buildings
  * About 10 <ItemLink id="conveyor_mk1" />s and a chest

---

1. **Miner.** Put the Miner on an iron node, facing where you want the factory.
2. **Power.** Build the Biomass Burner with the [Build Gun](build_gun.md) and put some fuel in. Place the Power Pole in the middle of everything, then click the burner and then the pole with Power Wire. Do the same from the pole to each machine.
3. **Smelter.** Build the Smelter. It smelts whatever you feed it, so there is no recipe to pick.
4. **Constructor.** Build the Constructor next to it, open it and pick Iron Plate.
5. **Belts.** Run belts from the Miner into the Smelter's blue port, from its orange port into the Constructor's blue port, and from there into the chest.

Together the machines use <Value of="use" n="65" /> FE/t. The burner makes up to <Value of="made" n="150" />, so you have some to spare. Congratulations, you are now an industrialist.

## What Next

* A normal iron node gives 60 ore a minute, but a Smelter only takes 30. Split the belt with a <ItemLink id="splitter" /> and build a second line, say for Iron Rods.
* Something not running? Click the pole with an empty hand. The [Factory Overview](overview.md) tells you what is wrong and where.
* Iron Plates and Screws make Reinforced Iron Plates, which unlock faster [tiers](tiers.md).
* Feeding a Biomass Burner by hand gets old fast. A Coal Generator runs on water and coal by itself; see [Power](power.md).
