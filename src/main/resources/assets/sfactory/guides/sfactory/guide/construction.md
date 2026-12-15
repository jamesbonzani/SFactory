---
navigation:
  title: Construction Tool
  icon: construction_tool
  parent: build_gun.md
  position: 1
item_ids:
  - construction_tool
---

# Construction Tool

The <ItemLink id="construction_tool" /> places many building blocks at once: foundations, walls, pillars, windows and everything else that is only there to look at. A datapack can add other blocks, such as `#c:bricks`, to the block tag `sfactory:building`. Hold it in your main hand and the block in your off hand. It takes the blocks from your off hand, then from your inventory, and from your Dimensional Storage if you carry the bag.

Press <KeyBind id="key.sfactory.toggle_planner_mode" /> to change its mode:

* **Default:** click a side of a building block. Every block of the same kind that joins it, flat in that side's plane, grows by one layer there, up to <Value of="construction" n="64" /> blocks. Click the top of a floor for a second floor, or its edge to make it wider.
* **Zoop:** click where a line starts, then look where it should end and click again. It runs flat along the ground, up to 16 blocks.
* **Vertical:** the same, but up or down, for pillars and walls.

Outlines show where the blocks go: green if you have enough of them, red if not. Each block is placed as if you placed it by hand, so stairs and ramps face your way. Press <KeyBind id="key.sfactory.undo" /> twice to take the last placing back.

<RecipeFor id="construction_tool" />
