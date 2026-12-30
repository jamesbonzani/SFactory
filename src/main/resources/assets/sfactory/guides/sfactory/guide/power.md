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
  - power_storage
  - power_pole
  - power_pole_mk2
  - power_pole_mk3
  - power_connector
  - power_connector_mk2
  - power_connector_mk3
  - power_pass_through
  - power_pass_through_mk2
  - power_pass_through_mk3
  - power_wire
  - transmission_tower
  - transformer
  - hv_transmission_tower
  - hv_transformer
  - breaker
---

# Power

Machines run on FE, like most other mods, so generators and cables of other mods work too. "FE/t" is how much something uses each tick, and there are 20 ticks a second. Generators make 5 FE/t for every MW they make in Satisfactory. Machines use twice as much as there, so a first machine takes <Value of="use" n="20" /> FE/t.

## Poles and Wires

1. Place a <ItemLink id="power_pole" />.
2. Click the pole with <ItemLink id="power_wire" />, then click a machine or the next pole.
   While you hold the wire, machines without one and poles with room are outlined. After the first click, only what the wire can reach is.
3. To remove a wire, click both ends again. Sneak and click to remove every wire on a block.

A wire reaches 16 blocks and costs a Power Wire per 8 blocks, and one end is always a pole. If you are carrying poles, click the ground with the wire to place a pole there and wire it up in one go. Click a wall or ceiling to do the same with a <ItemLink id="power_connector" />. On the ground, whichever of the two comes first in your inventory is placed.

A Mk.1 pole takes 4 wires, a Mk.2 takes 8 and a Mk.3 takes 12. Click a pole with a higher Mk. to swap it, wires and all. Every pole on a line shares power, and the length of the line does not matter.

Each pole passes on only so much, for its own machines and for the poles behind it together. A Mk.1 handles up to <Value of="pole" n="1000" /> FE a tick, a Mk.2 <Value of="pole" n="5000" /> and a Mk.3 <Value of="pole" n="20000" />. So the weakest pole on the way limits what a machine gets. Where a line splits and joins again, power takes the strongest way, and a second line beside it does not add to it.

Mk.1 poles are fine at the ends of a line, with a few machines each. Use a higher Mk. for the main line and where big generators feed it. If a pole passes on all it can and that is too little, the [Factory Overview](overview.md) lists it first; click the row to see where it is.

Poles only hold about two ticks' worth of power, so generators only make what your machines use. To store power, build a Power Storage (below).

Click any pole with an empty hand to open the [Factory Overview](overview.md).

## Walls and Ceilings

A <ItemLink id="power_connector" /> is a pole that hangs on a wall or under a ceiling: place it against the block. A <ItemLink id="power_pass_through" /> takes the place of a wall block and has a socket on each side, so wires on both sides of the wall join through it. Both come in Mk.1 to Mk.3, which take as many wires and as much power as the poles of that Mk.

## Breakers

When machines want more power than the generators make, everything on the line slows down, also the Miners and extractors that feed the generators. A <ItemLink id="breaker" /> prevents that by switching off what matters least.

1. Put a Breaker between the generators and a part of your factory, and wire it like a pole. It passes on 20,000 FE a tick. What is behind it must have no other way to the generators.
2. Open it and set its priority, from 1 (the first to go) to 9 (the last to go).
3. If the power on a line stays too low for 5 seconds, the Breaker with the lowest priority trips. If that is not enough, the next one follows.

A tripped Breaker shows a red light and stays off until you switch it on. Click "Stays off until reset" to change that: then it tries again by itself after a while, the most important ones first, once there is enough power to spare for what was behind it. Breakers do not trip on a line without any power, since that would help nobody.

A redstone signal holds a Breaker off, so a lever works as a power switch. A comparator gives a full signal while it is tripped, for an alarm.

## Transmission Lines

To send power a long way, build a line of <ItemLink id="transmission_tower" />s. Their wires reach 64 blocks and cost a Power Wire per 8 blocks, so a full-length wire costs 8. A tower takes 2 wires, and only connects to other towers and to a <ItemLink id="transformer" />.

An MV Transformer connects a tower line to ordinary poles. It takes one wire from a tower and 4 to poles. Put one at each end of the line.

For large plants there is a second kind, HV. The two do not connect to each other.

| Line | Wires reach | A Transformer passes on | It takes |
| --- | --- | --- | --- |
| MV | 64 blocks | <Value of="pole" n="20000" /> FE a tick | 4 wires and one to a tower |
| HV | 128 blocks | <Value of="pole" n="500000" /> FE a tick | 8 wires and one to a tower |

A tower passes on as much as a Transformer of its kind. Wire a [Steam Turbine](nuclear.md) straight to an <ItemLink id="hv_transformer" />, which has room for six of them. At the other end of the <ItemLink id="hv_transmission_tower" />s, a second one shares the power among the poles you wire to it. Wire several Mk.3 poles to it for a large factory, since each passes on only its part.

Power passes through poles in unloaded chunks, so a line can reach a distant mine while you work there. Machines and generators in unloaded chunks stop, so put a <ItemLink id="factory_beacon" /> on the line to keep all of it running while you are away.

## Generators

| Generator | Makes (FE/t) | Burns |
| --- | --- | --- |
| <ItemLink id="solar_panel" /> | <Value of="made" n="40" /> | Nothing, but only works in daylight under open sky |
| <ItemLink id="biomass_burner" /> | <Value of="made" n="150" /> | Anything a furnace burns |
| <ItemLink id="coal_generator" /> | <Value of="made" n="375" /> | 9 coal and 45 buckets of water per minute |
| <ItemLink id="fuel_generator" /> | <Value of="made" n="1250" /> | 20 buckets of Fuel per minute, or 7.5 of Turbofuel |
| <ItemLink id="nuclear_power_plant" /> | <Value of="made" n="12500" /> | A Uranium Fuel Rod every 5 minutes and 240 buckets of water per minute, see [Nuclear Power](nuclear.md) |
| <ItemLink id="steam_turbine" /> | <Value of="made" n="75000" /> | The steam of two Nuclear Power Plants |

Generators do not burn anything while nobody needs their power.

## Coal Power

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

Coal power runs itself. One <ItemLink id="fluid_extractor" /> supplies two Coal Generators, and three supply eight. A Miner Mk.1 on a normal coal node feeds six.

The extractor and the Miner need power too. If the line ever runs dry, nothing restarts on its own, so keep a fuelled Biomass Burner or a charged Power Storage on it.

## Power Storage

A <ItemLink id="power_storage" /> is a battery you build with the Build Gun and wire to a pole. It holds 36 million FE.

- It charges from whatever your generators could make on top of what the machines use, at up to 500 FE/t. Generators burn faster while it charges.
- When the generators fall short, it makes up the difference, as much as the line needs.

Use one to get solar panels through the night, or to keep a line running while you refuel a generator. Open it to see its charge and how long until it is full or empty. Breaking it loses the stored power.

## Recipes

<Row>
  <RecipeFor id="power_pole" />
  <RecipeFor id="power_pole_mk2" />
  <RecipeFor id="power_pole_mk3" />
  <RecipeFor id="power_wire" />
</Row>
<Row>
  <RecipeFor id="power_connector" />
  <RecipeFor id="power_connector_mk2" />
  <RecipeFor id="power_connector_mk3" />
</Row>
<Row>
  <RecipeFor id="power_pass_through" />
  <RecipeFor id="power_pass_through_mk2" />
  <RecipeFor id="power_pass_through_mk3" />
</Row>
<Row>
  <RecipeFor id="transmission_tower" />
  <RecipeFor id="transformer" />
  <RecipeFor id="hv_transmission_tower" />
  <RecipeFor id="hv_transformer" />
  <RecipeFor id="breaker" />
</Row>
<Row>
  <RecipeFor id="biomass_burner" />
  <RecipeFor id="coal_generator" />
</Row>
<Row>
  <RecipeFor id="solar_panel" />
  <RecipeFor id="fuel_generator" />
</Row>
<Row>
  <RecipeFor id="power_storage" />
</Row>

<SubPages />
