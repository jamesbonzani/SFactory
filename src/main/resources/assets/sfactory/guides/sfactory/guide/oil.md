---
navigation:
  title: Oil and aluminum
  icon: refinery
  parent: later.md
  position: 1
item_ids:
  - oil_resource_node
  - oil_extractor
  - refinery
  - packager
  - fluid_canister
---

# Oil and Aluminum

Oil nodes sit in black pools in deserts, swamps and badlands, and on the sea floor. Put an <ItemLink id="oil_extractor" /> on one. On a normal node it pumps 120 buckets of Crude Oil a minute (half on impure, double on pure) and uses <Value of="use" n="200" /> FE/t.

## The Refinery

<GameScene zoom="3" interactive={true}>
  <Block x="3" z="1" id="pipe" p:east="true" p:west="true" />
  <Block x="4" z="1" id="pipe" p:east="true" p:west="true" />
  <Block x="3" z="-1" id="conveyor_mk1" p:facing="west" />
  <Block x="4" z="-1" id="conveyor_mk1" p:facing="west" />
  <Block x="1" y="1" id="refinery" p:facing="north" p:formed="true" p:tier="steel" />
  <Block x="0" y="0" z="-1" id="machine_frame" p:formed="true" />
  <Block x="2" y="2" z="1" id="machine_frame" p:formed="true" />
  <Block x="-1" z="-1" id="conveyor_mk1" p:facing="west" />
  <Block x="-2" z="-1" id="conveyor_mk1" p:facing="west" />
  <Block x="-1" z="1" id="pipe" p:east="true" p:west="true" />
  <Block x="-2" z="1" id="pipe" p:east="true" p:west="true" />
  <BlockAnnotation x="3" z="1" color="#3a9cff">Fluid in, at the back</BlockAnnotation>
  <BlockAnnotation x="3" z="-1" color="#ff9c2a">Items in, at the front</BlockAnnotation>
  <BlockAnnotation x="-1" z="-1" color="#ff9c2a">Items out</BlockAnnotation>
  <BlockAnnotation x="-1" z="1" color="#3a9cff">Fluid out</BlockAnnotation>
</GameScene>

Most recipes make two things, and **the Refinery stops if either one has nowhere to go**. So pipe or belt both away:

| Made | Also comes out | What to do with it |
| --- | --- | --- |
| Plastic, Rubber | Heavy Oil Residue | A second Refinery turns it into Fuel |
| Fuel | Polymer Resin | Plastic or Rubber, with water |

If you still have too much, a [Market](market.md) buys Polymer Resin, Plastic and Rubber.

**A good start:** one normal oil node feeds two Steel Refineries making Fuel, which runs four <ItemLink id="fuel_generator" />s for <Value of="made" n="5000" /> FE/t.

## Aluminum

It takes three steps and plenty of water:

1. A Refinery makes Alumina Solution from bauxite and water. It also makes Silica, which you need in step 3.
2. A second Refinery turns the solution and coal into Aluminum Scrap. It gives back some water you can pipe to the first one.
3. A Foundry melts scrap and Silica into Aluminum Ingots.

Aluminum Casings unlock the fastest [machine frames](tiers.md).

## Canisters

A <ItemLink id="packager" /> fills canisters and buckets from a pipe, or empties full ones into it, depending on what you put in at the back. A Constructor makes <ItemLink id="fluid_canister" />s from Plastic. Fuel canisters refill a [Jetpack](gear.md).

## Recipes

<Row>
  <RecipeFor id="oil_extractor" />
  <RecipeFor id="refinery" />
  <RecipeFor id="packager" />
</Row>
