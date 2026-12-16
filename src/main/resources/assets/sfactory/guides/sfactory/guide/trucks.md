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

A <ItemLink id="truck" /> carries 54 stacks where belts would be too long. Use it on the ground to put it down, and use it again to get in. Forward and back speed it up and brake, left and right steer, and it climbs one block at a time. Sneak and use it to open its cargo. Hit it to pick it up again; whatever it carries falls out.

It burns anything a furnace burns: use it with fuel in your hand to fill it. A piece of coal lasts about 80 seconds of driving, and it holds 20. While you drive, the fuel left shows above your hotbar.

## Routes

A truck can drive itself. While you drive, press <KeyBind id="key.sfactory.rotate" /> to start recording, then drive a loop back to where you started: the route is saved when you get within 3 blocks of the start. Get out, and the truck drives the loop on its own, as long as it has fuel. Press the key again while recording to stop and forget the route. Getting in takes over again; getting out lets it go on.

Far from any player, where the world isn't loaded, a truck keeps going along its route and burns fuel as if it drove, and appears again where the world is loaded. Stations it passes there do nothing, so keep the stations loaded, for example with a Factory Beacon. A truck that runs out of fuel there waits until you come near.

A <ItemLink id="truck_station" /> loads or unloads a truck that stands beside it, 16 items a tick, and holds a truck on its route until nothing more moves. Sneak and use it with an empty hand to switch. To load, bring items in on a belt; to unload, take them away on a belt from its front, where it puts them out. Like a Storage Container it holds 54 stacks and keeps them when broken.

<RecipeFor id="truck" />

<RecipeFor id="truck_station" />
