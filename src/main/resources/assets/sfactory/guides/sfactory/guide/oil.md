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

No oil node nearby? An Engineer at a village sells buckets of Crude Oil, and a Refinery makes it from [Compacted Biofuel](farming.md) and water. One Steel Refinery makes half as much as a normal node, from 10 Compacted Biofuel a minute.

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

Most recipes make two things, and **the Refinery stops if either one has nowhere to go**.

| Made | Also comes out | What to do with it |
| --- | --- | --- |
| Plastic, Rubber | Heavy Oil Residue | A second Refinery turns it into Fuel |
| Fuel | Polymer Resin | Plastic or Rubber, with water |

If you still have too much, a [Market](market.md) buys Polymer Resin, Plastic and Rubber.

One normal oil node feeds two Steel Refineries making Fuel. That runs four <ItemLink id="fuel_generator" />s, for <Value of="made" n="5000" /> FE/t.

## Aluminum

Aluminum takes two Refineries and a Foundry, and a lot of water. The second Refinery gives some water back. JEI shows every step.

Aluminum Casings unlock the fastest [machine frames](tiers.md).

## Canisters

A <ItemLink id="packager" /> fills canisters and buckets from a pipe, or empties full ones into it, depending on what you put in at the back. A Constructor makes <ItemLink id="fluid_canister" />s from Plastic. Fuel canisters refill a [Jetpack](gear.md).

## Recipes

<Row>
  <RecipeFor id="oil_extractor" />
  <RecipeFor id="refinery" />
  <RecipeFor id="packager" />
</Row>
