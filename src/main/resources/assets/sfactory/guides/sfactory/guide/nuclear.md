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
  <BlockAnnotation x="3" z="0" color="#ff9c2a">Fuel rods in</BlockAnnotation>
  <BlockAnnotation x="-1" z="0" color="#ff9c2a">Uranium Waste out</BlockAnnotation>
  <BlockAnnotation x="3" z="2" color="#3a9cff">Water in</BlockAnnotation>
</GameScene>

## Running a Plant

Build it with the Build Gun, from Aluminum frames. At normal speed it needs:

* **One <ItemLink id="uranium_fuel_rod" /> every 5 minutes.** Nothing else burns in it.
* **240 buckets of water per minute**, which is two Water Extractors.
* **A way out for its waste.** It makes 2 <ItemLink id="uranium_waste" /> per minute and stops once 64 are inside.

Like every generator, it burns nothing while nobody needs its power. Use Mk.3 poles: a smaller one cannot pass on all it makes.

## Making Fuel Rods

1. An Assembler turns Raw Uranium and Concrete into <ItemLink id="encased_uranium_cell" />s.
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

## Recipe

<RecipeFor id="nuclear_power_plant" />
