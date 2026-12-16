---
navigation:
  title: Factory Overview
  icon: power_interface
  parent: power.md
  position: 1
item_ids:
  - power_interface
---

# Factory Overview

Click a <ItemLink id="power_pole" /> with an empty hand. You see everything that is wired to its line:

* **Power:** what is made, what is used and what the poles still hold. If "Used" reaches "Made", build another generator.
* **Power tab:** a graph of the power used in the last 10 minutes, a column for every 10 seconds, under a line for the most the generators can make. A column turns red where it reaches that line. It starts over when the world is loaded.
* **Items:** how much of each item the line makes and uses per minute, and what is missing.
* **Machines:** how many there are of each kind, how busy they are and why some stand still.

Click a row and its buildings are outlined for a while, even through walls.

The numbers are of the last minute. A machine that was just built needs a moment to show up right.

## Machines of other mods

Power Wire also goes straight to machines of other mods, if they take power from all sides. For all others there is the <ItemLink id="power_interface" />. Place it on the side that takes or gives power, then wire it to a pole.

<GameScene zoom="4" interactive={true}>
  <Block id="minecraft:lodestone" />
  <Block x="-1" id="power_interface" p:facing="east" />
  <Block x="-4" id="power_pole" p:part="bottom" />
  <Block x="-4" y="1" id="power_pole" p:part="middle" />
  <Block x="-4" y="2" id="power_pole" p:part="top" />
  <LineAnnotation from="-3.5 2.9 0.5" to="-0.3 0.5 0.5" color="#d08020" thickness="0.04" />
  <BlockAnnotation color="#ff9c2a">A machine or generator of any mod</BlockAnnotation>
  <BlockAnnotation x="-1" color="#ff9c2a">Power Interface</BlockAnnotation>
</GameScene>

The overview then shows how much power that machine makes or uses.

<RecipeFor id="power_interface" />
