---
navigation:
  title: Factory Overview
  icon: power_interface
  parent: power.md
  position: 1
item_ids:
  - power_interface
---

# The Factory Overview

Click a <ItemLink id="power_pole" /> with an empty hand to see everything on its line:

* **Power:** how much is made and used. If "Used" reaches "Made", build another generator.
* **Power tab:** power used over the last 10 minutes, one column per 10 seconds, with a line showing the most your generators can make. Columns turn red when they reach it. The graph resets when the world loads.
* **Items:** how much of each item the line makes and uses per minute, and what is missing.
* **Machines:** how many of each kind, how busy they are, and why any are stopped.

Click a row to outline its buildings for a while, also through walls.

Numbers cover the last minute, so a new machine takes a moment to show up correctly.

## Machines of Other Mods

Power Wire connects straight to other mods' machines if they take power on every side. For the rest, use a <ItemLink id="power_interface" />: place it on the side that takes or makes power, then wire it to a pole.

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

The overview then shows that machine's power too.

## Recipe

<RecipeFor id="power_interface" />
