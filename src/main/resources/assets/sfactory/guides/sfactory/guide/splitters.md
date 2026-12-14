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
---

# Splitters and Mergers

A <ItemLink id="splitter" /> shares one belt between up to three. A <ItemLink id="merger" /> brings up to three belts together into one.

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

You can place them right into an existing belt. They turn to fit the belts around them, and a click with an empty hand turns them further.

A Splitter skips a side that is full. So the simplest way to feed many machines is a belt past all of them, with a Splitter at each: the first ones fill up, then the rest gets its share.

## Sorting

A <ItemLink id="filter_splitter" /> has a slot for each side. Click it and choose which item leaves there.

* A side with nothing chosen takes everything that has no side of its own.
* When a chosen side is full, what doesn't fit any more also goes there. With that side led to a chest or a [Market](market.md), the belt never jams.

Sneak and click it with an empty hand to turn it.

<Row>
  <RecipeFor id="splitter" />
  <RecipeFor id="merger" />
  <RecipeFor id="filter_splitter" />
</Row>
