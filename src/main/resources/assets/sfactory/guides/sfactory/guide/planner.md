---
navigation:
  title: Planners
  icon: conveyor_planner
  parent: belts.md
  position: 2
item_ids:
  - conveyor_planner
  - pipe_planner
---

# Conveyor Planner and Pipe Planner

These lay a whole line for you, with corners, slopes and lifts.

1. Carry enough belts, and some Conveyor Lifts if it goes up.
2. Click where the line starts: a machine, a chest, a belt or the ground.
3. Look at where it should end. A preview shows the way and what it takes.
4. Click to build it.

* <KeyBind id="key.sfactory.cycle_machine_tier" /> picks the Mk. of the belts.
* <KeyBind id="key.sfactory.toggle_planner_mode" /> picks another route: **Default**, **Straight** with as few turns as possible, or **Other corner** if the first one is in your way.
* Sneak and click to clear the start.
* <KeyBind id="key.sfactory.undo" />, pressed twice, takes down the last line you built.

If you click a machine, the planner finds its port by itself. The <ItemLink id="pipe_planner" /> does all of this with pipes.

<Row>
  <RecipeFor id="conveyor_planner" />
  <RecipeFor id="pipe_planner" />
</Row>
