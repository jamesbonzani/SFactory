---
navigation:
  title: Redstone
  icon: minecraft:redstone
  parent: machines.md
  position: 4
---

# Redstone

## Switching things off

A redstone signal stops a building until the signal is gone. A lever next to it is enough, and any block of a machine will do.

* **Machines, generators, Miners, extractors, the Packager and the Market** stand still. They keep what is inside, and what they have already made still goes out.
* A **belt** stops, with everything on it. The belts behind it fill up.
* A <ItemLink id="valve" /> closes. Its limit comes back afterwards.

If something stands still for no reason, look for redstone beside it: the [Factory Overview](overview.md) says "Stopped by redstone".

## Reading how full things are

A comparator next to one of these gives a stronger signal the fuller it is:

| Building | What it reads |
| --- | --- |
| Machines | What they have made |
| Generators | Their fuel |
| Miners, extractors, Fluid Buffers | What they hold |
| Packager, Market, Storage Containers, Bulk Bins | What is inside |
| Power Poles, at the bottom | The power on the line, low when there is too little |

Two examples: a lamp that goes out when the power runs low, or a chest with a comparator that stops a machine once there is enough.
