---
navigation:
  title: Power
  icon: power_pole
  position: 40
item_ids:
  - biomass_burner
  - coal_generator
  - fuel_generator
  - solar_panel
  - power_pole
  - power_pole_mk2
  - power_pole_mk3
  - power_wire
  - transmission_tower
  - transformer
---

# Power

Machines run on FE, like those of most other mods. "FE/t" is how much they use every tick, and there are 20 ticks in a second.

## Poles and wires

1. Place a <ItemLink id="power_pole" />.
2. Click the pole with <ItemLink id="power_wire" />, then click the machine or the next pole.
3. Click both ends again to take the wire off. Sneak and click to take off all wires of a block.

A wire reaches 8 blocks, and one end of it is always a pole. With poles in your inventory, click the ground with the wire in your hand: it places a pole there and wires it, again and again.

A Mk.1 pole takes 4 wires, a Mk.2 takes 8 and a Mk.3 12. Click a pole with one of a higher Mk. to swap it, wires and all. All poles that are wired together share their power, so it doesn't matter how long the line is.

Poles only pass power on: a Mk.1 passes at most <Value of="pole" n="1000" /> FE a tick, a Mk.2 <Value of="pole" n="5000" /> and a Mk.3 <Value of="pole" n="20000" />. They hold no more than about two ticks of what goes through them, so a line is no battery: generators only make what the machines use. A Mk.1 is enough for a few small generators; where big ones feed a line, use a higher Mk.

Click any pole with an empty hand to open the [Factory Overview](overview.md).

## Transmission lines

For power that has to go far, build a line of <ItemLink id="transmission_tower" />s. Their wires reach 32 blocks and take a Power Wire for every 8 blocks, so a long wire costs 4. A tower takes 2 wires and only wires to other towers and to a <ItemLink id="transformer" />.

The Transformer is where a tower line meets ordinary poles: it takes one wire from a tower and 4 to poles. Put one at each end of the line.

Power doesn't go through chunks that aren't loaded. A factory far away needs a <ItemLink id="factory_beacon" /> to keep working while you are gone.

## Generators

| Generator | Makes (FE/t) | Burns |
| --- | --- | --- |
| <ItemLink id="solar_panel" /> | <Value of="made" n="40" /> | Nothing, but only works by day under open sky |
| <ItemLink id="biomass_burner" /> | <Value of="made" n="150" /> | Anything a furnace burns |
| <ItemLink id="coal_generator" /> | <Value of="made" n="375" /> | 9 coal and 45 buckets of water per minute |
| <ItemLink id="fuel_generator" /> | <Value of="made" n="1250" /> | 20 buckets of Fuel per minute, or 7.5 of Turbofuel |

A generator burns nothing while nobody needs its power.

## Coal power

<GameScene zoom="2.5" interactive={true}>
  <Block x="6" y="-1" z="1" id="minecraft:water" /><Block x="6" y="-1" z="2" id="minecraft:water" /><Block x="7" y="-1" z="1" id="minecraft:water" /><Block x="7" y="-1" z="2" id="minecraft:water" />
  <Block x="6" z="1" id="fluid_extractor" />
  <Block x="5" z="1" id="pipe" p:east="true" p:west="true" />
  <Block x="4" z="1" id="pipe" p:east="true" p:west="true" />
  <Block x="3" z="1" id="pipe" p:east="true" p:west="true" />
  <Block x="6" y="-1" z="-1" id="coal_resource_node" />
  <Block x="6" z="-1" id="miner_mk1" p:facing="west" />
  <Block x="5" z="-1" id="conveyor_mk1" p:facing="west" />
  <Block x="4" z="-1" id="conveyor_mk1" p:facing="west" />
  <Block x="3" z="-1" id="conveyor_mk1" p:facing="west" />
  <Block x="1" id="coal_generator" p:facing="north" p:formed="true" p:tier="reinforced" />
  <Block x="0" y="0" z="-1" id="machine_frame" p:formed="true" />
  <Block x="2" y="1" z="1" id="machine_frame" p:formed="true" />
  <Block x="3" z="4" id="power_pole" p:part="bottom" />
  <Block x="3" y="1" z="4" id="power_pole" p:part="middle" />
  <Block x="3" y="2" z="4" id="power_pole" p:part="top" />
  <LineAnnotation from="3.5 2.9 4.5" to="1.5 2 1.5" color="#d08020" thickness="0.05" />
  <LineAnnotation from="3.5 2.9 4.5" to="6.5 1 1.5" color="#d08020" thickness="0.05" />
  <LineAnnotation from="3.5 2.9 4.5" to="6.5 1 -0.5" color="#d08020" thickness="0.05" />
  <BlockAnnotation x="6" z="1" color="#3a9cff">Water Extractor</BlockAnnotation>
  <BoxAnnotation min="0 0 -1" max="3 2 2" color="#ff9c2a" alwaysOnTop={true}>Coal goes in at the front, water at the back</BoxAnnotation>
</GameScene>

This runs without you. One <ItemLink id="fluid_extractor" /> is enough for two Coal Generators, and three are enough for eight. A Miner Mk.1 on a normal coal node feeds six.

The extractor and the Miner need power themselves. If the line ever runs empty, nothing starts again by itself, so keep a Biomass Burner with some fuel on it.

<Row>
  <RecipeFor id="power_pole" />
  <RecipeFor id="power_pole_mk2" />
  <RecipeFor id="power_pole_mk3" />
  <RecipeFor id="power_wire" />
</Row>
<Row>
  <RecipeFor id="transmission_tower" />
  <RecipeFor id="transformer" />
</Row>
<Row>
  <RecipeFor id="biomass_burner" />
  <RecipeFor id="coal_generator" />
</Row>
<Row>
  <RecipeFor id="solar_panel" />
  <RecipeFor id="fuel_generator" />
</Row>

<SubPages />
