---
navigation:
  title: Trucks
  icon: truck
  parent: belts.md
  position: 5
item_ids:
  - truck
  - truck_station
---

# Trucks

A <ItemLink id="truck" /> carries 54 stacks, for when belts would be too long. Use it on the ground to place it, then use it again to climb on. Drive with the movement keys; it can climb one block at a time. Sneak and use it to open the cargo. Hit it to pick it back up, which drops its cargo.

It burns any furnace fuel; use it with fuel in hand to fill up. One coal lasts about 80 seconds, and it holds 20. While driving, the fuel gauge shows above your hotbar. Picking it up keeps its fuel.

## Routes

Trucks can drive themselves. While driving, press <KeyBind id="key.sfactory.rotate" /> to start recording, then drive a loop back to the start. It saves once you are within 3 blocks of where you began. Get off, and the truck drives the loop by itself as long as it has fuel. Press the key again while recording to cancel. Climbing on takes over; getting off lets it carry on.

In unloaded chunks, a truck keeps moving along its route (burning fuel as normal) and reappears where the world is loaded. Stations in unloaded chunks do nothing, so keep them loaded, with a Factory Beacon for example. A truck that runs out of fuel out there waits until you come near.

A <ItemLink id="truck_station" /> loads or unloads a truck parked next to it, 16 items a tick, and holds a self-driving truck until it is done. Sneak and use it with an empty hand to switch modes. To load, belt items in; to unload, belt them away from its front. Like a Storage Container, it holds 54 stacks and keeps them when broken.

## Recipes

<RecipeFor id="truck" />

<RecipeFor id="truck_station" />
