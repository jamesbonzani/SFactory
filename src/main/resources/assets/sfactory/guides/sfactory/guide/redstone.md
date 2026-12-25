---
navigation:
  title: Redstone
  icon: minecraft:redstone
  parent: machines.md
  position: 4
---

# Redstone

## Switching Things Off

A redstone signal pauses a building until it turns off. A lever on any block of a machine works.

* **Machines, generators, Miners, extractors, the Packager and the Market** pause. They keep their contents, and finished products still go out.
* A **belt** stops, items and all, and the belts behind it back up.
* A <ItemLink id="breaker" /> cuts the power to everything behind it, and switches on again when the signal ends.
* A <ItemLink id="valve" /> closes, and keeps its limit for when it opens. Switched in its menu, the signal strength sets how far it opens instead.

If something stops for no clear reason, check for redstone nearby. The [Factory Overview](overview.md) shows "Stopped by redstone".

## Reading How Full Things Are

A comparator next to these gives a stronger signal the fuller they are:

| Building | What it reads |
| --- | --- |
| Machines | What they have made |
| Generators | Their fuel |
| Miners, extractors, Fluid Buffers | What they hold |
| Packager, Market, Storage Containers, Bulk Bins | What is inside |
| Power Poles, at the bottom | The power on the line, low when it is short |
| Breakers | A full signal while tripped |

For example: a lamp that goes out when power runs low, or a chest and comparator that stop a machine once you have enough.
