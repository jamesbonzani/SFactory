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

These lay a whole line for you, corners, slopes and lifts included.

1. Carry enough belts, and two Conveyor Lifts for every lift if the line goes up.
2. Click where it starts: a machine, chest, belt or the ground.
3. Look where it should end. A preview shows the route and what it will cost.
4. Click to build it.

* <KeyBind id="key.sfactory.cycle_machine_tier" /> sets the belt Mk.
* <KeyBind id="key.sfactory.toggle_planner_mode" /> switches route: **Default**, **Straight** (fewest turns), or **Other corner** if the first one is in the way.
* Sneak and click to clear the start.
* Press <KeyBind id="key.sfactory.undo" /> twice to take down the last line you built.

Click a machine and the planner finds the right port itself. The <ItemLink id="pipe_planner" /> does all this for pipes.

## Recipes

<Row>
  <RecipeFor id="conveyor_planner" />
  <RecipeFor id="pipe_planner" />
</Row>
