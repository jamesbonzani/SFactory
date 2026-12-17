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

Every machine works the same way. Parts go in one side, products come out the other, and a wire brings power. Build them with the [Build Gun](build_gun.md), then click one to pick what it makes.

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

**Blue ports** take parts in and **orange ports** put them out. The wire goes to the white insulator on top. With two blue ports, it does not matter which part goes where.

| Machine | Takes | Power (FE/t) | Makes |
| --- | --- | --- | --- |
| Smelter | 1 part | <Value of="use" n="20" /> | Ingots, plus anything a furnace smelts (glass, bricks, smooth stone, food) five times as fast. No recipe to pick |
| Constructor | 1 part | <Value of="use" n="20" /> | Plates, rods, screws, wire, concrete, cobblestone from limestone, and gravel and sand from cobblestone |
| Assembler | 2 parts | <Value of="use" n="75" /> | Reinforced Iron Plates, Rotors, Modular Frames |
| Foundry | 2 parts | <Value of="use" n="80" /> | Steel and aluminum ingots |
| Manufacturer | 3 parts | <Value of="use" n="275" /> | Computers, Heavy Modular Frames |
| [Refinery](oil.md) | Fluid and 1 part | <Value of="use" n="150" /> | Plastic, rubber, fuel |

Power is for Basic frames. Better [tiers](tiers.md) are faster and use more.

## Choosing a recipe

Click a recipe to select it, or point at it to see what goes in, what comes out, and how much per minute. Like Satisfactory, this guide counts per minute. If you would rather see items per second and fluids in mB per tick, turn on "Rates per Second" in the config (Mods, SFactory, Config). The machine remembers its recipe, and copies made with the Build Gun get it too.

## When it stands still

A running machine's window glows. If it is dark, open it to see why:

* **Waiting for ingredients:** not enough is coming in. Ports only accept what the recipe needs, so a wrong item will block the belt.
* **Not enough power:** build another generator or check the wires.
* **No room for what it makes:** the output belt is full. That is fine if you have enough already.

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
