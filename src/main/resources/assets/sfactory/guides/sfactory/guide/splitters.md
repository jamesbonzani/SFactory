---
navigation:
  title: Splitters and Mergers
  icon: splitter
  parent: belts.md
  position: 1
item_ids:
  - splitter
  - merger
  - filter_splitter
  - priority_merger
---

# Splitters and Mergers

A <ItemLink id="splitter" /> splits one belt into up to three. A <ItemLink id="merger" /> joins up to three belts into one. Neither needs power, and between them they solve most of your belt problems (and cause the rest).

<GameScene zoom="3" interactive={true}>
  <Block x="7" id="conveyor_mk1" p:facing="west" />
  <Block x="6" id="splitter" p:facing="west" />
  <Block x="5" id="conveyor_mk1" p:facing="west" />
  <Block x="6" z="-1" id="conveyor_mk1" p:facing="north" />
  <Block x="6" z="1" id="conveyor_mk1" p:facing="south" />
  <Block x="2" id="conveyor_mk1" p:facing="west" />
  <Block x="1" id="merger" p:facing="west" />
  <Block x="1" z="-1" id="conveyor_mk1" p:facing="south" />
  <Block x="1" z="1" id="conveyor_mk1" p:facing="north" />
  <Block id="conveyor_mk1" p:facing="west" />
  <BlockAnnotation x="6" color="#ff9c2a">Splitter: one in, three out</BlockAnnotation>
  <BlockAnnotation x="1" color="#ff9c2a">Merger: three in, one out</BlockAnnotation>
</GameScene>

You can place them straight onto an existing belt, or right against a machine's port. They turn to fit the belts and ports around them; click with an empty hand to turn them yourself. A belt that starts beside one of their outputs turns to take what comes out, unless a belt already feeds it from behind.

## Simple Automation

A Splitter skips any side that is full. So the easy way to feed a row of machines is one belt running past them all, with a Splitter at each. The first ones fill up, then the rest get their share.

## The Filter Splitter

A <ItemLink id="filter_splitter" /> has a filter slot for each side. Open it and click an item onto a slot to send that item out that way; the item stays in your hand.

* A side with nothing set gets everything that does not have a side of its own.
* When a set side is full, the overflow goes to the empty sides too. Run one of those into a chest or a [Market](market.md) and the belt never jams.

Sneak and click it with an empty hand to turn it.

## The Priority Merger

A <ItemLink id="priority_merger" /> takes from the belt behind it first. The two sides only get the room that is left. Use it to burn or build with a byproduct first and top it up from the main supply, so that the byproduct never backs up.

Click it with an empty hand to turn it.

## Recipes

<Row>
  <RecipeFor id="splitter" />
  <RecipeFor id="merger" />
  <RecipeFor id="filter_splitter" />
  <RecipeFor id="priority_merger" />
</Row>
