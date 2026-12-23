# SFactory

A Minecraft mod for NeoForge 26.3 that brings the factory building of Satisfactory to Minecraft. Ore comes from resource nodes that never run out, belts carry it from machine to machine, and power poles keep everything running. It is a long way from the first Smelter to dimensional storage.

![A smelter hall with two lines of twelve Smelters fed by splitters and emptied by mergers](docs/images/smelter_hall.jpg)

It is a fan project and has nothing to do with Coffee Stain Studios.

## What is in it

- **Endless resource nodes** of iron, copper, limestone, coal, sulfur, bauxite, oil and more, on the surface and in caves. Put a Miner on one and it mines forever.
- **Machines that take several blocks**: Smelters, Constructors, Assemblers, Foundries, Manufacturers, Refineries, Blenders, Packagers and more. The **Build Gun** places a whole machine at once from the frames and parts you carry.
- **Belts, lifts, splitters and mergers**, with a **Conveyor Planner** that lays a whole line between two clicks, corners and slopes included.
- **Pipes, pumps and water**, with **Coal**, **Fuel** and other generators on top of the first Biomass Burner.
- **Power poles and wire** that show the state of the whole line: power made and used, items per minute, and which machines stand still and why.
- **Tiers of machine frames**, from Basic to Aluminum. Better frames make a machine faster. **Overclocking** sets the exact speed.
- **Blueprints** that save a part of your factory and build copies of it. Copy one to text to share it, and paste text to build what someone else made.
- **Drones, trucks, a Market** that buys and sells parts for credits, a **Factory Beacon** that keeps a factory running while you are away, and **dimensional tech** that works across any distance.
- **Decoration**: foundations, walls, pillars, windows, lights, lane markings and painted blocks, placed in bulk with the **Construction Tool**.

![A coal power platform with twelve Coal Generators](docs/images/coal_platform.jpg)

## The guide

The **SFactory Guide** explains everything in the game, with 3D scenes you can turn and zoom. Open it from the message when you first join a world, or craft it from a Book and an Iron Ingot. Hold **G** on a machine or tool in your inventory to open its page.

| | |
|---|---|
| ![The guide page for a first factory](docs/images/guide_first_factory.jpg) | ![The guide page about machines](docs/images/guide_machines.jpg) |

## Getting started

1. Find a **resource node** on the surface (iron, copper, limestone or coal) and put a **Miner** on it. A **Node Scanner** shows the way to nodes nearby, also to those in caves.
2. Craft a **Build Gun**. Press **N** to pick a machine, then click the ground. It uses the frames and parts you carry. Machines can only be built this way.
3. A **Biomass Burner** makes the first power. Join machines with **Power Poles** and wire. A **Power Interface** joins machines and generators of other mods to the line.
4. Join machines with **belts**, or let the **Conveyor Planner** find the way. Blue ports take items in, orange ones give them out.
5. Click a pole with an empty hand to open the **Factory Overview** and see what is missing.
6. The advancements show what comes next and unlock better tiers of machines.

![The Factory Overview, with the items and machines on one power line](docs/images/factory_overview.jpg)

## Blueprints

A Blueprint saves up to 16 blocks in each direction at first, and 32 once you make Aluminum. In the Blueprint screen, **Copy text** puts the blueprint on your clipboard as one line of text, and **Paste text** loads one. The server checks every pasted blueprint, so a text can hold only what you could have saved yourself.

![An assembly hall with six Assemblers making Reinforced Iron Plates](docs/images/assembly_hall.jpg)

## Works with

None of these are required.

- **JEI** shows every recipe.
- **Jade** shows what a machine is doing.
- **Applied Energistics 2**: building tools take parts from an ME network.
- **Curios** gives the tool belt and other gear their own slots.
- Machines run on **FE**, so generators and cables of other mods work too.

## Settings

In the game's mod list, or in `config/sfactory-*.toml`: how much power, flow and lift there is, whether pipes need pumps, the size of blueprints and how loud machines are, how many Factory Beacons a player can run, and the prices and speed of the Market. How rare nodes are, what generators burn and what parts are worth can be changed with a datapack.

## License

SFactory is under the [GNU LGPL 3.0](COPYING.LESSER), which builds on the [GNU GPL 3.0](COPYING). The Gradle files that come from the NeoForge template keep their [MIT license](TEMPLATE_LICENSE.txt).

## Included

The guide is shown by [GuideME](https://github.com/AppliedEnergistics/GuideME), which is inside the jar and under the LGPL 3.0.

## Building

Needs a JDK 22 or newer to start Gradle.

```
./gradlew build              # the jar is in build/libs
./gradlew runClient          # the game with the mod
./gradlew runGameTestServer  # the tests
```
