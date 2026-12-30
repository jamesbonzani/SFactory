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
* <KeyBind id="key.sfactory.toggle_planner_mode" /> switches route: **Default**, **Straight** (fewest turns), or **Other corner** if the first one is in the way. **Zoop** and **Vertical** build straight lines instead. After Vertical comes Default again, and sneaking while you press it goes back one.
* Sneak and click to clear the start.
* Press <KeyBind id="key.sfactory.undo" /> twice to take down the last line you built.

Click a machine and the planner finds the right port itself. The <ItemLink id="pipe_planner" /> does all this for pipes: click where the fluid comes from first, then where it goes. A pipe joins what you click. If a line ends without a click on a tank, machine or pipe, it joins a tank or fluid port beside its end, or a pipe straight ahead. Other pipes along the way stay apart.

## Straight Lines in the Air

In **Zoop** mode the second click does not need a block. The line goes along the ground, or through the air, to where you look. **Vertical** does the same with a lift, up or down, and the Pipe Planner uses pipes for both.

After each line, you carry on from its end. So a belt, a lift and another belt take one click each. While you build, <KeyBind id="key.sfactory.toggle_planner_mode" /> turns Zoop into Vertical, and sneaking with <KeyBind id="key.sfactory.toggle_planner_mode" /> turns it back. To stop, sneak and click anywhere, or switch to one of the other routes.

## Recipes

<Row>
  <RecipeFor id="conveyor_planner" />
  <RecipeFor id="pipe_planner" />
</Row>
