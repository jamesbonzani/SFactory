# SFactory

A Minecraft mod for NeoForge 26.3 that brings the factory building of Satisfactory to Minecraft: endless resource nodes, belts, machines, pipes, power and a long way from the first Smelter to dimensional storage.

It is a fan project and has nothing to do with Coffee Stain Studios.

## Getting started

The **SFactory Guide** explains everything in the game, with pictures you can turn. Open it from the message when you first join a world, or craft it from a Book and an Iron Ingot. Hold **G** on a machine or tool in your inventory to open its page. In short:

1. Find a **resource node** on the surface (iron, copper, limestone or coal) and put a **Miner** on it. A **Node Scanner** shows the way to nodes nearby, also to those in caves.
2. Craft a **Build Gun**. Press **N** to pick a machine, then click the ground. It uses the frames and parts you carry. Machines can only be built this way.
3. A **Biomass Burner** makes the first power. Join machines with **Power Poles** and wire. Click a pole with an empty hand to see how everything on its line is doing: power, items per minute, and which machines stand still and why. A **Power Interface** joins machines and generators of other mods to the line.
4. Join machines with **belts**, or let the **Conveyor Planner** find the way between two clicks. Blue ports take items in, orange ones give them out.
5. Too much of something, or a part that is a bother to make? A **Market** pays credits for parts and sells those you have delivered before. A **Factory Beacon** keeps a factory running while you are away.
6. The advancements show what comes next and unlock better tiers of machines.

JEI shows every recipe and Jade what a machine is doing. Neither is required.

## Settings

In the game's mod list, or in `config/sfactory-*.toml`: how much power, flow and lift there is, whether pipes need pumps, the size of blueprints and how loud machines are, how many Factory Beacons a player can run, and the prices and speed of the Market. How rare nodes are and what generators burn and what parts are worth can be changed with a datapack.

## Included

The guide is shown by [GuideME](https://github.com/AppliedEnergistics/GuideME), which is inside the jar and under the LGPL 3.0.

## Building

Needs a JDK 22 or newer to start Gradle.

```
./gradlew build              # the jar is in build/libs
./gradlew runClient          # the game with the mod
./gradlew runGameTestServer  # the tests
```
