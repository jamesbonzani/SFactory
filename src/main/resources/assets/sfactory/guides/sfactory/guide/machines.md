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

Every machine works the same way: parts go in on one side, the product comes out on the other, and a wire brings power. Build them with the [Build Gun](build_gun.md), then click one to choose what it makes.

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

**Blue ports** take parts in and **orange ports** give them out. The wire goes to the white insulator on top. If a machine has two blue ports, it doesn't matter which part comes in where.

| Machine | Takes | Power (FE/t) | Makes |
| --- | --- | --- | --- |
| Smelter | 1 part | <Value of="use" n="20" /> | Ingots, and all a furnace smelts: glass, bricks, smooth stone, food, five times as fast. It needs no recipe chosen |
| Constructor | 1 part | <Value of="use" n="20" /> | Plates, rods, screws, wire, concrete, cobblestone from limestone, and gravel and sand from cobblestone |
| Assembler | 2 parts | <Value of="use" n="75" /> | Reinforced Iron Plates, Rotors, Modular Frames |
| Foundry | 2 parts | <Value of="use" n="80" /> | Steel and aluminum ingots |
| Manufacturer | 3 parts | <Value of="use" n="275" /> | Computers, Heavy Modular Frames |
| [Refinery](oil.md) | Fluid and 1 part | <Value of="use" n="150" /> | Plastic, rubber, fuel |

The power is that of Basic frames. Better [tiers](tiers.md) are faster and use more.

## Choosing a recipe

Click a recipe to select it. Point at one to see what goes in, what comes out and how much of it per minute. This guide counts per minute, as Satisfactory does; to see items per second and fluids in mB per tick instead, as other mods do, turn on "Rates per Second" in the SFactory config (Mods, SFactory, Config). The machine keeps the recipe, and so does a copy made with the Build Gun.

## When it stands still

The window of a running machine glows. If it is dark, its screen says why:

* **Waiting for ingredients:** not enough comes in. Ports only take what the recipe needs, so a wrong item blocks the belt in front of it.
* **Not enough power:** build another generator, or check the wire.
* **No room for what it makes:** the belt behind it is full. That is fine if you have enough of it.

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
