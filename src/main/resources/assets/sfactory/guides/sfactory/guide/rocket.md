---
navigation:
  title: Rocket
  icon: launch_pad
  parent: later.md
  position: 4
item_ids:
  - launch_pad
  - satellite
  - xenium
---

# Rocket and Alien Trades

Somebody out there likes what your factory makes, and pays with <ItemLink id="xenium" />, which goes into [very powerful things](xenium.md). A <ItemLink id="launch_pad" /> sends your parts there and gets the payment back.

<ItemImage id="launch_pad" scale="4" />

## The first launch

1. Pick the Launch Pad in the [Build Gun](build_gun.md). It takes 5 by 6 blocks, is 12 high with its tower, and needs open sky above it.
2. Pump 20 buckets of [Turbofuel](oil.md) into its front.
3. Make a <ItemLink id="satellite" /> in a Manufacturer from 8 Supercomputers, 8 Turbo Motors and 16 Fused Modular Frames, and put it on board.
4. Press Launch, and step back. The engines burn everything within 6 blocks of the pad, when it leaves and when it lands.

You need only one Satellite, and a team shares it. It stays up there, and in clear nights you can see it cross the sky.

## Trades

Now the rocket carries cargo. It has 27 slots, takes 20 buckets of Turbofuel for each flight, and is back after 5 minutes. Pick a trade on the pad: belts and hoppers then bring only what it takes.

| Always open | For |
| --- | --- |
| 50 Motors | 1 Xenium |
| 24 Computers | 1 Xenium |
| 8 Heavy Modular Frames | 1 Xenium |
| 5 Supercomputers | 2 Xenium |
| 6 Turbo Motors | 2 Xenium |
| 8 Fused Modular Frames | 3 Xenium |
| 2 Plutonium Fuel Rods | 1 Xenium |
| 256 Plutonium Waste | 4 Emeralds, and the waste is gone |

One flight can carry the same trade many times. With Auto on, the rocket leaves when no more of it fits.

## Contracts

The aliens also offer three contracts at a time. A contract asks for one large load and pays about twice as much, with a Hard Drive, a Power Shard or an Ancient Relic on top.

* They only ask for parts you have made before, and it always fits into one rocket.
* There is no deadline. You can swap one contract for another each day.
* A new one takes its place when you open the pad after the launch.
* Once you know every alternate recipe, no contract pays with Hard Drives.

## Automation

* Belts bring cargo in at the blue port, a pipe brings fuel in at the middle one, and what the rocket brings back leaves at the orange one.
* The rocket does not leave again before all of that is taken out.
* A redstone signal holds the rocket on the ground, and a comparator shows how full it is.
* The flight goes on while nobody is near. If you take the pad down during a flight, you get back what was on board.

<RecipeFor id="launch_pad" />

## For data packs

Each trade is a file in `data/<namespace>/sfactory/alien_trade/`. It is read when the world is loaded.

```json
{
  "name": "Racing Season",
  "contract": true,
  "advancement": "sfactory:turbo_motor",
  "wants": [{"item": "sfactory:turbo_motor", "count": 32}],
  "gives": [{"item": "sfactory:xenium", "count": 26}, {"item": "sfactory:ancient_relic"}]
}
```

Without `contract` the trade is always open. A contract is only offered to players with its `advancement`. To remove a trade of the mod, put a file with the same name in its place.
