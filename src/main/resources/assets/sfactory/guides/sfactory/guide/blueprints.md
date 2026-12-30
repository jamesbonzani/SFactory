---
navigation:
  title: Blueprints
  icon: blueprint
  parent: later.md
  position: 3
item_ids:
  - blueprint
  - blueprint_cache
---

# Blueprints

A <ItemLink id="blueprint" /> saves a section of your factory so you can build copies of it, as many as you can pay for.

<RecipeFor id="blueprint" />

## Saving

1. Click blocks with a blank Blueprint. A box grows to fit everything you click.
2. Sneak and click to open the menu, name it and save.

The box can be up to <Value of="blueprint" /> blocks in each direction, or <Value of="blueprint_aluminum" /> once you have unlocked Aluminum frames.

It saves machines (with recipe and speed), belts, pipes, wires and building blocks, but not their contents, and not blocks from other mods that hold items.

## Building

1. Hold a saved Blueprint and look at the ground to see a preview. <KeyBind id="key.sfactory.rotate" /> turns it, and <KeyBind id="key.sfactory.toggle_planner_mode" /> mirrors it, so that left and right swap. Its machines are mirrored too: a Constructor then takes items in on the right.
   Colored boxes in the preview are the ports of its machines: blue for what goes in, orange for what comes out, yellow for power. An arrow shows where a belt is still missing.
2. Sneak and click to see what parts it needs.
3. Click to build. You need all the parts and enough free space.

Wrong spot? Press <KeyBind id="key.sfactory.undo" /> twice to take it all down and get the parts back.

The menu can also copy it onto a blank Blueprint, for a friend.

## Blueprint Cache

A <ItemLink id="blueprint_cache" /> holds up to 54 saved Blueprints, as long as they have no more than 100,000 blocks in all.

<RecipeFor id="blueprint_cache" />

Sneak and click to open it. **Store all** puts in every saved Blueprint you carry. Click a name to choose it, and the cache works like that Blueprint: look at the ground for a preview, turn or mirror it, and click to build. **Take out** gives the chosen one back.

## Sharing as Text

**Copy text** in the menu puts a saved Blueprint on the clipboard as one line of text. Post it anywhere. To use text from someone else, copy it, open the menu of a blank Blueprint and press **Paste text**.
