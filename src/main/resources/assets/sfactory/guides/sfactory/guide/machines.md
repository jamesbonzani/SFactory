---
navigation:
  title: Machines
  icon: constructor
  position: 20
item_ids:
  - smelter
  - constructor
  - assembler
  - foundry
  - manufacturer
---

# Machines

Every crafting machine works the same way: parts go in one side, products come out the other, and a wire brings power. Build them with the [Build Gun](build_gun.md), then click one to pick what it makes.

<GameScene zoom="3" interactive={true}>
  <Block x="3" z="-1" id="conveyor_mk1" p:facing="west" />
  <Block x="3" z="1" id="conveyor_mk1" p:facing="west" />
  <Block x="1" id="assembler" p:facing="north" p:formed="true" p:tier="reinforced" />
  <Block x="0" y="0" z="-1" id="machine_frame" p:formed="true" />
  <Block x="2" y="1" z="1" id="machine_frame" p:formed="true" />
  <Block x="-1" id="conveyor_mk1" p:facing="west" />
  <BoxAnnotation min="2 0 -1" max="3 1 0" color="#3a9cff" alwaysOnTop={true}>In: blue port. Either part can come in here</BoxAnnotation>
  <BoxAnnotation min="2 0 1" max="3 1 2" color="#3a9cff" alwaysOnTop={true}>In: blue port. Either part can come in here</BoxAnnotation>
  <BoxAnnotation min="0 0 0" max="1 1 1" color="#ff8c1a" alwaysOnTop={true}>Out: orange port</BoxAnnotation>
  <BoxAnnotation min="1 1 1" max="2 2 2" color="#ffd83a" alwaysOnTop={true}>The wire goes here</BoxAnnotation>
</GameScene>

## Ports and Sidedness

Machines are sided, but not in a way you have to think about much:

A. **Blue ports** (input) take parts in from belts, hoppers and pipes of other mods. They only accept what the current recipe needs, so a wrong item stays on the belt and blocks it. With two blue ports, it does not matter which part goes where.

B. **Orange ports** (output) push products into a belt, lift, Splitter or Merger in front of them. Anything else, such as a chest, has to be fed by a belt.

C. **The white insulator** on top takes the power wire.

| Machine | Takes | Power (FE/t) | Makes |
| --- | --- | --- | --- |
| Smelter | 1 part | <Value of="use" n="20" /> | Ingots, plus anything a furnace smelts (glass, bricks, smooth stone, food) five times as fast. No recipe to pick |
| Constructor | 1 part | <Value of="use" n="20" /> | Plates, rods, screws, wire, concrete, cobblestone from limestone, and gravel and sand from cobblestone |
| Assembler | 2 parts | <Value of="use" n="75" /> | Reinforced Iron Plates, Rotors, Modular Frames |
| Foundry | 2 parts | <Value of="use" n="80" /> | Steel and aluminum ingots |
| Manufacturer | 3 parts | <Value of="use" n="275" /> | Computers, Heavy Modular Frames |
| [Refinery](oil.md) | Fluid and 1 part | <Value of="use" n="150" /> | Plastic, rubber, fuel |

Power is for Basic frames. Better [tiers](tiers.md) are faster and use more.

## The GUI

Click a recipe to select it, or point at it to see what goes in, what comes out, and how much per minute. Like Satisfactory, this guide counts per minute. If you would rather see items per second and fluids in mB per tick, turn on "Rates per Second" in the config (Mods, SFactory, Config).

The machine remembers its recipe, and copies made with the Build Gun get it too. The panel on the left sets its speed; see [Overclocking](overclocking.md).

## When It Stands Still

A running machine's window glows. If it is dark, open it and read the status line:

* **Waiting for ingredients:** not enough is coming in.
* **Not enough power:** build another generator or check the wires.
* **No room for what it makes:** the output belt is full. That is fine if you have enough already.

## Upgrades

* Build it again from better frames to make it faster; see [Tiers and upgrades](tiers.md).
* Put up to two Power Shards in its clock panel to run it at up to 200%; see [Overclocking](overclocking.md).

## Recipes

<Row>
  <RecipeFor id="smelter" />
  <RecipeFor id="constructor" />
  <RecipeFor id="assembler" />
</Row>
<Row>
  <RecipeFor id="foundry" />
  <RecipeFor id="manufacturer" />
</Row>

<SubPages />
