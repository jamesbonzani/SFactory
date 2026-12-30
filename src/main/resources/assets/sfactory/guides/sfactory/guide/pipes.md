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
  - pipe_meter
  - fluid_buffer
  - large_fluid_buffer
  - fluid_extractor
  - fluid_extractor_mk2
---

# Pipes and Pumps

Coal Generators and Refineries get their water from a <ItemLink id="fluid_extractor" />. Place it on water with at least two source blocks next to or under it. It pumps 120 buckets a minute and uses <Value of="use" n="100" /> FE/t. A <ItemLink id="fluid_extractor_mk2" /> pumps 480 for <Value of="use" n="500" /> FE/t. Click a Mk.1 with it to swap it in place. One Mk.2 Pipe carries all it gives.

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

## How It Flows

* **How much:** a Mk.1 pipe carries <Value of="flow" n="300" /> buckets a minute, a Mk.2 <Value of="flow" n="600" />.
* **How high:** fluid rises <Value of="lift" n="10" /> blocks above the machine it comes from. A <ItemLink id="pump" /> lifts it <Value of="lift" n="20" /> blocks above itself, a Mk.2 <Value of="lift" n="50" />. Going down is free.
* **Pumps do not stack.** Put the next one where the last one runs out, not right after it.
* **One line carries one fluid.**

Click a pipe with an empty hand to see how much is flowing, how much higher it can go, or why nothing is arriving.

## Good to Know

* Pipes connect on their own. Sneak and click with an empty hand to disconnect two, so lines can run side by side.
* A <ItemLink id="valve" /> limits the flow to what you set (0 shuts it) and stops backflow. [Redstone](redstone.md) closes it, or, if you switch the button in its menu, sets how far it opens: a signal of 15 lets through the limit, 7 about half.
* A <ItemLink id="pipe_meter" /> shows on its sides how much goes through it each minute. Place it into a pipe like a valve; like a valve, it lets fluid go one way only, shown by the arrows around its outlet.
* A <ItemLink id="fluid_buffer" /> holds 400 buckets, a large one 2,400. Both keep their contents when picked up. They do not add any lift.

## Recipes

<Row>
  <RecipeFor id="pipe" />
  <RecipeFor id="pipe_mk2" />
  <RecipeFor id="fluid_extractor" />
  <RecipeFor id="fluid_extractor_mk2" />
</Row>
<Row>
  <RecipeFor id="pump" />
  <RecipeFor id="pump_mk2" />
  <RecipeFor id="valve" />
</Row>
<Row>
  <RecipeFor id="pipe_meter" />
</Row>
<Row>
  <RecipeFor id="fluid_buffer" />
  <RecipeFor id="large_fluid_buffer" />
</Row>
