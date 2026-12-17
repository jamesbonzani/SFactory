---
navigation:
  title: The Build Gun
  icon: build_gun
  parent: getting_started.md
  position: 2
item_ids:
  - build_gun
  - machine_frame
---

# The Build Gun

Machines are several blocks big. The <ItemLink id="build_gun" /> places the whole thing at once.

<RecipeFor id="build_gun" />

## Building a machine

1. Carry the machine (a <ItemLink id="smelter" />, say) and the <ItemLink id="machine_frame" /> blocks it needs.
2. Press <KeyBind id="key.sfactory.build_menu" /> to pick the machine and its tier.
3. Look at the ground to see an outline of where it goes. <KeyBind id="key.sfactory.rotate" /> turns it.
4. Click.

| Machine | Frames | Lowest tier |
| --- | --- | --- |
| Biomass Burner | 7 | Basic |
| Smelter, Constructor | 11 | Basic |
| Foundry | 11 | Reinforced |
| Assembler, Coal Generator | 17 | Reinforced |
| Manufacturer | 17 | Steel |
| Refinery, Fuel Generator | 20 | Steel |

Better frames make a faster machine. See [Tiers and upgrades](tiers.md).

<RecipeFor id="machine_frame" />

## Taking things down

Look at any building and hold <KeyBind id="key.sfactory.dismantle" />. You get everything back, including what was inside. The gun's menu lets you choose between taking one belt or the whole line.

## Undo

Press <KeyBind id="key.sfactory.undo" /> to highlight what you built last, and again to take it down for a full refund. It remembers your last 20 builds with the Build Gun, [Blueprints](blueprints.md) and [Planners](planner.md), and works while you hold one of them. It skips upgrades and blocks placed by hand, and forgets everything when you leave the world or die.

## Building from storage

Sneak and use the gun on a chest, a Storage Container or any storage block from another mod. From then on, the Build Gun, the [Planners](planner.md), the Construction Tool and [Blueprints](blueprints.md) take what they need from your inventory first, then from that storage. It works at any distance, as long as the storage is loaded and in the same world you are in. Sneak and use the gun on it again to unlink it.

With Applied Energistics 2, link any block of an ME network, such as a cable or a terminal, to build from everything the network stores. That block needs power and, if it uses one, a channel.

## Other tricks

* <KeyBind id="key.pickItem" /> on a machine copies it, tier and recipe included, so the next one you build is already set up.
* <KeyBind id="key.sfactory.cycle_machine_tier" /> steps through the tiers.
* Set to a better tier, it upgrades any machine you click.

To copy whole sections of a factory, use [Blueprints](blueprints.md).
