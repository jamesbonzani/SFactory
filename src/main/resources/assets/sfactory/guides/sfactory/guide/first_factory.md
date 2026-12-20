---
navigation:
  title: A First Factory
  icon: iron_plate
  parent: getting_started.md
  position: 3
---

# A First Factory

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

One way to turn an iron node into Iron Plates: a Miner, a Smelter, a Constructor, a Biomass Burner and a Power Pole, joined by belts and wires.

| | |
| --- | --- |
| A normal iron node | 60 ore a minute |
| A Smelter | takes 30 ore a minute |
| A Constructor making Iron Plates | 10 plates a minute from 30 ingots |
| All three machines | <Value of="use" n="65" /> FE/t |
| A Biomass Burner | up to <Value of="made" n="150" /> FE/t |

Things that are not obvious at first:
* Items go into a machine at its blue ports and leave at its orange ones.
* A Smelter has no recipe to pick. A Constructor needs one.
* A wire goes from a pole to a machine or to another pole, never from machine to machine.

## What Next

* Half of that iron node goes unused. What could take the rest?
* Something not running? Click the pole with an empty hand to see the [Factory Overview](overview.md).
* A Biomass Burner needs feeding. Some generators do not. See [Power](power.md).
