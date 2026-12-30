---
navigation:
  title: Trucks
  icon: truck
  parent: belts.md
  position: 5
item_ids:
  - truck
  - route_copier
  - truck_station
---

# Trucks

A <ItemLink id="truck" /> carries 54 stacks, for when belts would be too long. Use it on the ground to place it, then use it again to climb on. Drive with the movement keys; it can climb one block at a time. Sneak and use it to open the cargo. Hit it to pick it back up, which drops its cargo.

It burns any furnace fuel; use it with fuel in hand to fill up. One coal lasts about 80 seconds, and it holds 20. While driving, the fuel gauge shows above your hotbar. Picking it up keeps its fuel, route, name and color, also when something blows it up.

Press <KeyBind id="key.sfactory.horn" /> on a truck to honk.

## Colors and names

Use a dye on a truck to paint it, or a Wet Sponge to take the paint off. A Name Tag renamed in an Anvil gives it a name that everyone nearby can read. Neither is used up.

With the mod JourneyMap, the map shows every truck and [drone](drones.md) in your dimension with its name, however far away. Painted trucks have their color there too.

## Routes

Trucks can drive themselves. While driving, press <KeyBind id="key.sfactory.rotate" /> to start recording, then drive a loop back to the start. A circle marks the start, and boxes show how far the Truck Stations nearby reach: drive through a box to use that station. The route saves once you are back in the circle, and the truck drives it by itself as long as it has fuel. Press the key again while recording to cancel.

You can ride along. Press <KeyBind id="key.jump" /> on the truck to pause the autopilot and drive yourself, and again to let it carry on. It drives straight to the nearest part of its route, so you have to be within 16 blocks of it. A paused truck stays paused when you get off. To record a new route, pause it first.

Place a picked up truck within 16 blocks of its route, and it carries on from there. Placed further away, it waits until you drive it back and press <KeyBind id="key.jump" />.

A <ItemLink id="route_copier" /> gives a route to more trucks. Use it on a truck to copy its route, then on each truck that should drive it too. Sneak and use it on a truck to copy another one. It keeps the route, so you can store it in a chest as a backup, and name it in an Anvil. Trucks on one route wait behind each other at stations.

In unloaded chunks, a truck keeps moving along its route (burning fuel as normal) and reappears where the world is loaded. Stations in unloaded chunks do not load or unload it, so keep them loaded, with a Factory Beacon for example. The station that refueled it last still refuels it, as long as it has fuel. A truck that runs out of fuel out there waits until you come near.

A full tank lasts about 12,000 blocks. For a truck that never stops, put a second station on its route, set it to refuel and fill it with coal.

A <ItemLink id="truck_station" /> loads or unloads a truck parked next to it, 16 items a tick, and holds a self-driving truck until it is done. Sneak and use it with an empty hand to switch between its three modes:

* **Load:** belt items in, and they go into the truck.
* **Unload:** the cargo goes into the station. Belt it away from its front.
* **Refuel:** furnace fuel in the station fills the tank of every truck that passes. It takes no cargo and never holds a truck up.

To make a truck wait, give the station a redstone signal, with a lever for example. In any mode, it then holds each self-driving truck that comes by, so you can open its cargo or climb on. The truck drives on when the signal stops.

Like a Storage Container, it holds 54 stacks and keeps them when broken.

## Recipes

<RecipeFor id="truck" />

<RecipeFor id="truck_station" />

<RecipeFor id="route_copier" />
