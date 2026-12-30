---
navigation:
  title: Market and Factory Beacon
  icon: market
  parent: later.md
  position: 2
item_ids:
  - market
  - factory_beacon
  - factory_beacon_mk2
---

# Market and Factory Beacon

## Market

Too much of one part, or one that is a pain to make? A <ItemLink id="market" /> buys parts for credits and sells you others.

* **Selling:** belt items into its back or sides. It buys anything with a price instantly.
* **Buying:** open it and pick a part. It comes out the front, <Value of="market_speed" /> a minute.

It only sells parts you have sold to it before, at <Value of="market_price" /> times what it pays. Ores and some rare parts are never for sale. It uses <Value of="use" n="150" /> FE/t.

Credits belong to you, not the block, so all your Markets share them. So do teams.

<RecipeFor id="market" />

## Factory Beacon

Factories stop when nobody is around. A powered <ItemLink id="factory_beacon" /> keeps its whole power line running, also while you are in another dimension: every chunk with a power pole or something wired to one, and the chunks next to those. A miner far away keeps running as long as wires connect it to the beacon.

A long belt or pipe far from any pole stops. Put a pole beside it and wire it to the line.

Keep the generators and Miners that feed it inside that area too. If it goes 10 seconds without power it shuts off, and only a visit restarts it. Click it with an empty hand to check it is working.

A beacon keeps up to <Value of="beacon_chunks" n="1" /> chunks loaded, the nearest along the wires first, and uses <Value of="use" n="4" /> FE/t for each. Click it to see how many it has. On a longer line, a second beacon takes the chunks that the first one leaves. You can run <Value of="beacons" /> beacons at once.

A line ends at a Circuit Breaker that is off, so what is behind it stops too.

A <ItemLink id="factory_beacon_mk2" /> keeps up to <Value of="beacon_chunks" n="3" /> chunks loaded. It takes [Xenium](xenium.md), and clicking a Mk.1 with it upgrades that in place.

## Recipe

<Row>
  <RecipeFor id="factory_beacon" />
  <RecipeFor id="factory_beacon_mk2" />
</Row>
