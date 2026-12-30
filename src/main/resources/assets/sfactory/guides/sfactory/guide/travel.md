---
navigation:
  title: Getting Around
  icon: zipline
  position: 45
item_ids:
  - zipline
  - launcher
  - launcher_mk2
  - catcher
---

# Getting Around

## Zipline

Power lines carry more than power. Stand near a wire between two poles, look at it and use a <ItemLink id="zipline" />: it pulls you along at 12 blocks per second.

* You go the way you look. Where a line splits, it takes the wire you look along the most.
* It goes on from pole to pole until the line ends. Sneak, or use it again, to let go.
* Only lines that carry power work, so something on the line has to use some. If the power stops on the way, you roll on to the next pole.
* It uses no power of its own.

Wires between MV or HV Transmission Towers work too, and they make the longest rides.

## Launchers

A <ItemLink id="launcher" /> throws you through the air at 40 blocks per second. Stand on it for a second, and sneak if you do not want to be thrown. Click it to set its power, from 10% to 100%. While its screen is open, or while you look at it, a line shows where you will fly: green to a Catcher, yellow to open ground, red if it cannot work.

| Launcher | Range | Aims | Power for each block |
| --- | --- | --- | --- |
| <ItemLink id="launcher" /> | 256 blocks | straight ahead | <Value of="use" n="60" /> FE |
| <ItemLink id="launcher_mk2" /> | 1,024 blocks | at any coordinates | <Value of="use" n="150" /> FE |

* A <ItemLink id="catcher" /> stops you softly. A launcher finds one by itself if it is within 8 blocks of where it aims, at any height. For a Mk.1 it may be at most one block beside the line.
* To find the spot for a Catcher, look at the launcher and then take a Catcher in your hand. A column of light lines marks the spot, at every height, until you put it down. The screen of a Mk.1 shows its coordinates too.
* The launcher and the Catcher can be at different heights, as long as nothing is in the way of the line.
* A button in the launcher's screen says whether it needs a Catcher. It starts with "Needs a Catcher", so that you do not fly off by accident. With "Lands anywhere" it throws you without one too.
* Without a Catcher you come down where it aims at full speed, and that can kill you. Land in water, on a bed or on slime, or sneak to leave the flight early and use a Jetpack. If the ground there has not been loaded yet, the line ends at the launcher's own height.
* If you hit something on the way, the flight ends there. On the way to a Catcher you then fall slowly and take no damage.
* An empty launcher needs 5 seconds of full power for its longest throw. Its light is on when it is ready.

Falling onto a Catcher never hurts, wherever you come from.

## Recipes

<Row>
  <RecipeFor id="zipline" />
  <RecipeFor id="catcher" />
</Row>
<Row>
  <RecipeFor id="launcher" />
  <RecipeFor id="launcher_mk2" />
</Row>
