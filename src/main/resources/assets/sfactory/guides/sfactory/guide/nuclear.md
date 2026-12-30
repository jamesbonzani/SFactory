---
navigation:
  title: Nuclear Power
  icon: nuclear_power_plant
  parent: power.md
  position: 3
item_ids:
  - nuclear_power_plant
  - electromagnetic_control_rod
  - uranium_fuel_rod
  - uranium_waste
  - depleted_uranium
  - plutonium_pellet
  - encased_plutonium_cell
  - plutonium_fuel_rod
  - plutonium_waste
  - steam_turbine
---

# Nuclear Power

One <ItemLink id="nuclear_power_plant" /> makes <Value of="made" n="12500" /> FE/t, as much as ten Fuel Generators. In return it leaves you with waste that you must not stand next to.

<GameScene zoom="2.5" interactive={true}>
  <Block x="1" y="1" z="1" id="nuclear_power_plant" p:facing="north" p:formed="true" p:tier="aluminum" />
  <Block x="0" y="0" z="0" id="machine_frame" p:formed="true" />
  <Block x="2" y="2" z="2" id="machine_frame" p:formed="true" />
  <Block x="3" z="0" id="conveyor_mk1" p:facing="west" />
  <Block x="4" z="0" id="conveyor_mk1" p:facing="west" />
  <Block x="-1" z="0" id="conveyor_mk1" p:facing="west" />
  <Block x="-2" z="0" id="conveyor_mk1" p:facing="west" />
  <Block x="3" z="2" id="pipe" p:east="true" p:west="true" />
  <Block x="4" z="2" id="pipe" p:east="true" p:west="true" />
  <Block x="-1" z="2" id="pipe" p:east="true" p:west="true" />
  <Block x="-2" z="2" id="pipe" p:east="true" p:west="true" />
  <BlockAnnotation x="3" z="0" color="#ff9c2a">Fuel rods in</BlockAnnotation>
  <BlockAnnotation x="-1" z="0" color="#ff9c2a">Uranium Waste out</BlockAnnotation>
  <BlockAnnotation x="3" z="2" color="#3a9cff">Water in</BlockAnnotation>
  <BlockAnnotation x="-1" z="2" color="#ff9c2a">Steam out, if you switch it to steam</BlockAnnotation>
</GameScene>

## Running a Plant

Build it with the Build Gun, from Aluminum frames. At normal speed it needs:

* **One <ItemLink id="uranium_fuel_rod" /> every 5 minutes**, or a Plutonium Fuel Rod every 10.
* **240 buckets of water per minute**, which is two Water Extractors. One Mk.2 supplies two plants.
* **A way out for its waste.** It makes 2 <ItemLink id="uranium_waste" /> per minute and stops once 64 are inside.

Like every generator, it burns nothing while nobody needs its power. Use Mk.3 poles: a smaller one cannot pass on all it makes.

## Making Fuel Rods

1. An Assembler turns 20 Raw Uranium and 3 Concrete into 5 <ItemLink id="encased_uranium_cell" />s.
2. An Assembler turns Stators and AI Limiters into <ItemLink id="electromagnetic_control_rod" />s.
3. A Manufacturer turns 16 cells, 2 Encased Industrial Beams and 3 control rods into a Uranium Fuel Rod.

## Radiation

Uranium Waste hurts whoever carries it or comes within 6 blocks of it, whether it lies on a belt, in a container, in a machine or on the ground. The more there is in one place, the more it hurts, and ordinary armor does not help.

A full set of alclad or Reinforced Alclad armor protects you completely. The waste is safe behind distance, so run its belt away from where you walk.

## Getting Rid of Waste

A Refinery turns waste and water into harmless <ItemLink id="depleted_uranium" />, one per minute. Two Refineries keep up with one plant. They are slow, so plan their power too.

Depleted Uranium is good for:

* <ItemLink id="depleted_uranium_rebar" />, the hardest hitting ammo of the Rebar Gun.
* The [alternate recipe](alternates.md) Recycled Uranium Cell, which needs only half the ore.
* Selling at the [Market](market.md). It does not take the waste itself.
* Plutonium, which is below.

## Plutonium

Instead of getting rid of the waste, you can make fuel of it. That gives you half as much power again from the same ore: four plants that burn uranium feed two that burn plutonium.

1. An Assembler turns 8 Depleted Uranium and 2 Uranium Waste into 3 <ItemLink id="plutonium_pellet" />s. That is the waste of one Uranium Fuel Rod, so send 8 of every 10 to the Refineries.
2. An Assembler turns 3 pellets and 2 Concrete into 3 <ItemLink id="encased_plutonium_cell" />s.
3. A Manufacturer turns 12 cells, 2 Alclad Aluminum Sheets and 2 control rods into a <ItemLink id="plutonium_fuel_rod" />.

The rod burns for 10 minutes in the same plant, at the same power. It leaves 10 <ItemLink id="plutonium_waste" />, one per minute, and nothing can be made of that. Store it far away, or send it off with the [rocket](rocket.md). You can also trade the rods themselves for Xenium, and never have the waste.

* The pellets and both kinds of waste are radioactive.
* A plant does not mix its waste. Before it starts a rod of the other kind, the old waste has to be gone.

## Steam Turbines

A <ItemLink id="steam_turbine" /> makes <Value of="made" n="75000" /> FE/t from the steam of two plants. That is three times what they make by themselves.

<GameScene zoom="2.5" interactive={true}>
  <Block x="1" y="1" z="1" id="steam_turbine" p:facing="north" p:formed="true" p:tier="aluminum" />
  <Block x="0" y="0" z="0" id="machine_frame" p:formed="true" />
  <Block x="2" y="2" z="2" id="machine_frame" p:formed="true" />
  <Block x="3" z="2" id="pipe_mk2" p:east="true" p:west="true" />
  <Block x="4" z="2" id="pipe_mk2" p:east="true" p:west="true" />
  <Block x="-1" z="2" id="pipe_mk2" p:east="true" p:west="true" />
  <Block x="-2" z="2" id="pipe_mk2" p:east="true" p:west="true" />
  <BlockAnnotation x="3" z="2" color="#3a9cff">Steam in</BlockAnnotation>
  <BlockAnnotation x="-1" z="2" color="#ff9c2a">Water out</BlockAnnotation>
</GameScene>

1. A Manufacturer makes it from 8 Turbo Motors, 4 Fused Modular Frames and 4 Supercomputers. Build it with the Build Gun, from Aluminum frames.
2. Open two plants and click Power in the corner, which switches them to Steam. They use the same fuel and water as before.
3. Pipe their steam to the turbine. It takes 480 buckets per minute, so the pipe into it has to be a Mk.2.
4. Pipe its water back to the plants. It returns 384 buckets per minute, so both plants together need only 96 new ones. What nobody takes is lost, so the turbine never stops because of it.
5. Wire it to an [HV Transformer](power.md). A Mk.3 pole passes on <Value of="pole" n="20000" /> FE a tick, about a quarter of what it makes.

## Recipe

<RecipeFor id="nuclear_power_plant" />
