---
navigation:
  title: Construction Tool
  icon: construction_tool
  parent: build_gun.md
  position: 1
item_ids:
  - construction_tool
  - factory_door
---

# The Construction Tool

The <ItemLink id="construction_tool" /> places lots of building blocks at once: foundations, walls, pillars, windows and other decoration. Datapacks can add more blocks (like `#c:bricks`) to the `sfactory:building` block tag. Hold the tool in your main hand and the block in your off hand. It uses blocks from your inventory first (and your Dimensional Storage, if you carry the bag), and the off-hand stack last, so you do not run out of the block you are holding.

<KeyBind id="key.sfactory.toggle_planner_mode" /> switches mode:

* **Default:** click the side of a building block, and every connected block of the same kind in that plane grows a layer outward, up to <Value of="construction" n="64" /> blocks. Click the top of a floor to add another layer, or its edge to widen it.
* **Zoop:** click where a line starts, then click where it ends. It runs flat along the ground, up to 16 blocks.
* **Vertical:** the same, but up or down, for pillars and walls.

<KeyBind id="key.sfactory.build_menu" /> sets a fixed line length, up to <Value of="construction_line" n="16" /> blocks. Then one click places the whole line: Zoop goes the way you face, Vertical goes up (or down if you look down). **Auto** goes back to two clicks. A click never places more than <Value of="construction" n="64" /> blocks.

Outlines show where blocks will go: green if you have enough, red if not. Blocks are placed as if by hand, so stairs and ramps face your way. Press <KeyBind id="key.sfactory.undo" /> twice to undo the last placement.

<RecipeFor id="construction_tool" />

The <ItemLink id="factory_door" /> slides sideways into the wall when opened, by hand or with redstone. Put its hinge side against a wall.
