---
navigation:
  title: Pipes and pumps
  icon: pipe
  parent: belts.md
  position: 3
item_ids:
  - pipe
  - pipe_mk2
  - pump
  - pump_mk2
  - valve
  - fluid_buffer
  - large_fluid_buffer
  - fluid_extractor
---

# Pipes and pumps

Water for Coal Generators and Refineries comes from a <ItemLink id="fluid_extractor" />. Place it on water, with at least two sources beside or below it. It pumps 120 buckets per minute and takes <Value of="use" n="100" /> FE/t.

<GameScene zoom="2.5" interactive={true}>
  <Block x="7" y="-1" id="minecraft:water" /><Block x="8" y="-1" id="minecraft:water" /><Block x="8" y="-1" z="1" id="minecraft:water" /><Block x="7" y="-1" z="1" id="minecraft:water" />
  <Block x="6" y="-1" id="minecraft:stone" /><Block x="5" y="-1" id="minecraft:stone" /><Block x="4" y="-1" id="minecraft:stone" />
  <Block x="7" id="fluid_extractor" />
  <Block x="6" id="pipe" p:east="true" p:west="true" />
  <Block x="5" id="pipe" p:east="true" p:up="true" />
  <Block x="5" y="1" id="pump" p:facing="up" />
  <Block x="5" y="2" id="pipe" p:down="true" p:up="true" />
  <Block x="5" y="3" id="pipe" p:down="true" p:up="true" />
  <Block x="5" y="4" id="pipe" p:down="true" p:west="true" />
  <Block x="4" y="4" id="valve" p:facing="west" />
  <Block x="3" y="4" id="pipe" p:east="true" p:west="true" />
  <Block x="2" y="4" id="fluid_buffer" />
  <Block x="2" y="3" id="concrete_foundation" />
  <BlockAnnotation x="7" color="#3a9cff">Water Extractor</BlockAnnotation>
  <BlockAnnotation x="5" y="1" color="#ff9c2a">The Pump needs a wire. Its arrow shows the direction</BlockAnnotation>
  <BlockAnnotation x="4" y="4" color="#ff9c2a">The Valve limits how much gets through</BlockAnnotation>
  <BlockAnnotation x="2" y="4" color="#3a9cff">Fluid Buffer</BlockAnnotation>
</GameScene>

## How it flows

* **How much:** a Mk.1 pipe lets <Value of="flow" n="300" /> buckets per minute through, a Mk.2 <Value of="flow" n="600" />.
* **How high:** fluid rises <Value of="lift" n="10" /> blocks above the machine it comes from. A <ItemLink id="pump" /> lifts it to <Value of="lift" n="20" /> blocks above the Pump, and a Mk.2 to <Value of="lift" n="50" />. Going down needs nothing.
* **Pumps don't add up.** Place the next one where the last one gives out, not right behind it.
* **One line carries one fluid.**

Click a pipe with an empty hand. It tells how much flows through it, how much higher it can rise, or why nothing comes.

## Good to know

* Pipes join by themselves. Sneak and click with an empty hand to part two of them, so that lines can run side by side.
* A <ItemLink id="valve" /> lets through no more than you set, and nothing at 0. It also stops fluid from flowing back. [Redstone](redstone.md) closes it.
* A <ItemLink id="fluid_buffer" /> holds 400 buckets, a large one 2,400. Both keep what is inside when you pick them up. They don't lift fluid any higher.

<Row>
  <RecipeFor id="pipe" />
  <RecipeFor id="pipe_mk2" />
  <RecipeFor id="fluid_extractor" />
</Row>
<Row>
  <RecipeFor id="pump" />
  <RecipeFor id="pump_mk2" />
  <RecipeFor id="valve" />
</Row>
<Row>
  <RecipeFor id="fluid_buffer" />
  <RecipeFor id="large_fluid_buffer" />
</Row>
