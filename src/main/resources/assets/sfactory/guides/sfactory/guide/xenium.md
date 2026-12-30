---
navigation:
  title: Xenium
  icon: xenium_infuser
  parent: later.md
  position: 5
item_ids:
  - xenium_infuser
  - matter_duplicator
  - power_augmenter
---

# What Xenium is for

The aliens pay for your parts with <ItemLink id="xenium" />, see [Rocket](rocket.md). It goes into five things.

| Block or item | What it does |
| --- | --- |
| <ItemLink id="xenium_infuser" /> | turns items into others |
| <ItemLink id="matter_duplicator" /> | copies items |
| <ItemLink id="power_augmenter" /> | 20% more power from the generators on a line |
| <ItemLink id="factory_beacon_mk2" /> | keeps up to <Value of="beacon_chunks" n="3" /> [chunks](market.md) of a power line running |
| <ItemLink id="dimensional_nexus" /> | much more room in your [Dimensional Storage](dimensional.md) |

## Xenium Infuser

A Manufacturer makes it from 8 Xenium, 2 Supercomputers and 2 Fused Modular Frames. Belt items and Xenium in at the back or sides, and the result comes out at the front. It takes one Xenium apart and keeps what is left for the next items.

| In | Out | One Xenium is enough for |
| --- | --- | --- |
| 8 of a raw ore | 8 of the next | 200 ores |
| Lapis Block | Emerald | 10 |
| Coal Block | Diamond | 6.7 |
| 4 Ender Pearls | Shulker Shell | 4 |
| 8 Amethyst Shards | Echo Shard | 4 |
| Diamond Block | Netherite Scrap | 2 |
| 16 Prismarine Crystals | Heart of the Sea | 0.5 |
| Emerald Block | Totem of Undying | 0.5 |
| Skeleton Skull | Wither Skeleton Skull | 0.5 |
| 8 Phantom Membranes | Elytra | 0.25 |
| 8 Golden Apples | Enchanted Golden Apple | 0.25 |

Ores change in a circle: iron, copper, gold, aurite, quartz, bauxite, sulfur, and iron again. Put Infusers in a row to go further than one step.

It uses <Value of="use" n="1000" /> FE/t.

## Matter Duplicator

A Manufacturer makes it from 16 Xenium, 8 Supercomputers and 8 Fused Modular Frames. Put in one item by hand. It stays there, and copies of it come out at the front for as long as Xenium comes in.

One Xenium copies parts worth 12,000 credits at the [Market](market.md) and lasts a minute. For example:

| Item | Copies from one Xenium |
| --- | --- |
| Redstone | 300 |
| Motor | 43 |
| Ender Pearl | 24 |
| Diamond | 6 |
| Supercomputer | 2.2 |
| Netherite Scrap | 1.5 |

It copies everything the Market has a price for, and many materials of the game. It does not copy anything that you can only find, such as Power Shards and Ancient Relics, nor Xenium, nor items with a name, a charge or something in them.

It uses <Value of="use" n="5000" /> FE/t. Power Shards make both machines faster, but Umbrite Amplifiers do not fit.

## Power Augmenter

Wire it to a [power line](power.md), and everything the generators on that line make counts for 20% more. They then burn less for the same work. One is enough for a line of any size, and a second one adds nothing. It does not count power from batteries, links or other mods.

Click it with an empty hand to see how much it adds.

<RecipeFor id="power_augmenter" />

## For data packs

An Infuser recipe is a recipe file. `xenium` is in thousandths of one Xenium, `duration` in ticks.

```json
{
  "type": "sfactory:infuser",
  "ingredient": {"ingredient": "minecraft:coal_block", "count": 1},
  "result": {"id": "minecraft:diamond"},
  "xenium": 150,
  "duration": 200
}
```

What a copy costs is in the data map `data/sfactory/data_maps/item/duplicator_value.json`, in credits. With 0 an item can not be copied.
