---
navigation:
  title: Drones
  icon: drone
  parent: belts.md
  position: 6
item_ids:
  - drone
  - drone_port
---

# Drones

A <ItemLink id="drone_port" /> sends items by air to another one, as far away as you like. Place two, and the second one links to the first, like a Belt Link. A port without a route flies to the port it is linked to.

Put a <ItemLink id="drone" /> into the slot in the middle of the port's menu. Belt items into any side of the port, into the 9 slots to send on the left. The drone takes them to the other port, unloads them into that port's received slots on the right, picks up what that port has to send, and flies back. Received items come out of the front of the port, onto a belt or into a container, and hoppers can take them too. If both ports have a drone, both fly.

A drone carries 9 stacks and flies about 20 blocks a second. It only leaves when there is something to carry in either direction. The port takes <Value of="use" n="500" /> FE/t while its drone is out, so put it on a power line; a drone with too little power waits at home and never runs out on the way.

Use a Name Tag renamed in an Anvil on a drone to name it, which does not use up the tag. The drone keeps its name when you take it out of the port. Using anything else on a drone that is home opens its port. With the mod JourneyMap, the map shows [trucks](trucks.md) and drones.

## Routes

The panel on the right of the menu sets a route of up to four stops. Click a stop to pick the next of your Drone Ports in this dimension, or "No stop". The drone flies to the stops in order, then home. Click a port with a renamed Name Tag, or place one renamed in an anvil, to show its name here instead of where it is.

* At each stop it drops what the stop's filter lets through. Click an item onto the slot beside the stop to set the filter; an empty filter drops everything.
* Then it picks up what that stop has to send, and carries it on: later stops can take it, and what is left comes home.
* The arrow button between the filter and the stop says what the drone does there: drop and pick up (both arrows), drop only (down), or pick up only (up). A stop that only picks up is a mine; a stop that only drops is a store.
* The button below the stops sets how long the drone waits at home between trips: at once, 10, 30 or 60 seconds, or until it has a full load, which is all 9 slots to send full. A longer wait means fuller trips and less power.

A redstone signal keeps the drone at home; a drone that is out finishes its trip first.

For example, a mine with a route of "smelter port, then factory port" and a filter of Raw Iron on the first stop sends ore to the smelters, the rest to the factory, and brings back what both have to send.

## Loading

Its flight goes on where nobody is, but each stop has to be loaded when the drone gets there, otherwise it waits there. Keep all of them loaded, with a Factory Beacon for example. Point at the arrow in the menu to see where the linked port is and why a drone waits.

Breaking a port drops everything in it, its drone, and whatever that drone was carrying.

## Recipes

<RecipeFor id="drone" />

<RecipeFor id="drone_port" />
