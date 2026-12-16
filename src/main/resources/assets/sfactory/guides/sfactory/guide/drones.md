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

A <ItemLink id="drone_port" /> sends items by air to another one, as far away as you like. Place two, and the second one links to the first, like a Belt Link. Each port links to one other port; for more destinations, build more pairs.

Put a <ItemLink id="drone" /> into the slot in the middle of the port's menu. Belt items into any side of the port, into the 9 slots to send on the left. The drone takes them to the other port, unloads them into that port's received slots on the right, picks up what that port has to send, and flies back. Received items come out of the front of the port, onto a belt or into a container, and hoppers can take them too. If both ports have a drone, both fly.

A drone carries 9 stacks and flies about 20 blocks a second. It only leaves when there is something to carry in either direction. The port takes <Value of="use" n="500" /> FE/t while its drone is out, so put it on a power line; a drone with too little power waits at home and never runs out on the way.

Its flight goes on even where nobody is, but the port at the other end has to be loaded when the drone gets there, otherwise it waits there. Keep both ends loaded, with a Factory Beacon for example. Point at the arrow in the menu to see where the other port is and why a drone waits.

Breaking a port drops everything in it, its drone, and whatever that drone was carrying.

<RecipeFor id="drone" />

<RecipeFor id="drone_port" />
