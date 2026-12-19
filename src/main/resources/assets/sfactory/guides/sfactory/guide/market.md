---
navigation:
  title: Market and Factory Beacon
  icon: market
  parent: later.md
  position: 2
item_ids:
  - market
  - factory_beacon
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

Factories stop when nobody is around. A powered <ItemLink id="factory_beacon" /> keeps the 5×5 chunks around it running, also while you are in another dimension.

Keep the generators and Miners that feed it inside that area too. If it goes 10 seconds without power it shuts off, and only a visit restarts it. Click it with an empty hand to check it is working.

You can run <Value of="beacons" /> at once. Each uses <Value of="use" n="100" /> FE/t.

## Recipe

<RecipeFor id="factory_beacon" />
