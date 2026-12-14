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

Machines are several blocks large. The <ItemLink id="build_gun" /> places all of them at once.

<RecipeFor id="build_gun" />

## Building a machine

1. Carry the machine (for example a <ItemLink id="smelter" />) and the <ItemLink id="machine_frame" /> blocks it needs.
2. Press <KeyBind id="key.sfactory.build_menu" /> to pick the machine and its tier.
3. Look at the ground. An outline shows where it goes. <KeyBind id="key.sfactory.rotate" /> turns it.
4. Click.

| Machine | Frames | Lowest tier |
| --- | --- | --- |
| Biomass Burner | 7 | Basic |
| Smelter, Constructor | 11 | Basic |
| Foundry | 11 | Reinforced |
| Assembler, Coal Generator | 17 | Reinforced |
| Manufacturer | 17 | Steel |
| Refinery, Fuel Generator | 20 | Steel |

The frames you use decide how fast the machine is, see [Tiers and upgrades](tiers.md).

<RecipeFor id="machine_frame" />

## Taking things down

Hold <KeyBind id="key.sfactory.dismantle" /> while you look at any building. You get everything back, also what was inside. In the gun's menu you can choose whether this takes one belt or the whole line.

## Undo

Press <KeyBind id="key.sfactory.undo" /> to see what you built last, then press it again to take it down. You get everything back. It goes back 20 builds, and works for the Build Gun, [Blueprints](blueprints.md) and [Planners](planner.md) while you hold one of them. Upgrades and blocks you placed by hand don't count, and it forgets everything when you leave the world or die.

## More that it does

* <KeyBind id="key.pickItem" /> on a machine copies it, with its tier and its recipe. The next ones you build are already set up.
* <KeyBind id="key.sfactory.cycle_machine_tier" /> steps through the tiers.
* Set to a better tier, it upgrades a machine you click.

To build whole parts of a factory again, use [Blueprints](blueprints.md).
