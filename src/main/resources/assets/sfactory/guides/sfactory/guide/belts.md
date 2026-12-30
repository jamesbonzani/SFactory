---
navigation:
  title: Belts and lifts
  icon: conveyor_mk1
  position: 30
item_ids:
  - conveyor_mk1
  - conveyor_mk2
  - conveyor_mk3
  - conveyor_mk4
  - conveyor_mk5
  - conveyor_lift
  - white_belt_wall
  - orange_belt_wall
  - magenta_belt_wall
  - light_blue_belt_wall
  - yellow_belt_wall
  - lime_belt_wall
  - pink_belt_wall
  - gray_belt_wall
  - light_gray_belt_wall
  - cyan_belt_wall
  - purple_belt_wall
  - blue_belt_wall
  - brown_belt_wall
  - green_belt_wall
  - red_belt_wall
  - black_belt_wall
  - belt_meter
---

# Belts and Lifts

Belts are the backbone of any factory, and the reason yours will look like spaghetti by the end. A belt carries items in the direction you are facing when you place it (<KeyBind id="key.sfactory.rotate" /> turns it first) and feeds whatever is in front of it: another belt, a machine's port, or a chest.

## Speeds

| Belt | Items per minute |
| --- | --- |
| Mk.1 | 120 |
| Mk.2 | 240 |
| Mk.3 | 400 |
| Mk.4 | 600 |
| Mk.5 | 1,200 |

A Miner Mk.3 on a pure node makes 480 a minute, more than a Mk.3 belt carries, so use a Mk.4. With two Power Shards it makes 960, which needs a Mk.5.

Belts do not need power. They turn corners on their own, and slope up or down a block to meet the next belt.

<GameScene zoom="3" interactive={true}>
  <Block x="7" id="minecraft:chest" />
  <Block x="6" id="conveyor_mk1" p:facing="west" />
  <Block x="5" id="conveyor_mk1" p:facing="west" />
  <Block x="4" id="conveyor_lift" p:facing="west" p:bottom="true" p:top="false" p:up="true" />
  <Block x="4" y="1" id="conveyor_lift" p:facing="west" p:bottom="false" p:top="false" p:up="true" />
  <Block x="4" y="2" id="conveyor_lift" p:facing="west" p:bottom="false" p:top="true" p:up="true" />
  <Block x="3" y="1" id="concrete_foundation" /><Block x="2" y="1" id="concrete_foundation" /><Block x="1" y="1" id="concrete_foundation" />
  <Block x="3" y="2" id="conveyor_mk2" p:facing="west" />
  <Block x="2" y="2" id="conveyor_mk2" p:facing="west" />
  <Block x="1" y="2" id="conveyor_mk2" p:facing="west" />
  <BlockAnnotation x="6" color="#ff9c2a">This belt takes items out of the chest. Click it with an empty hand to switch that on</BlockAnnotation>
  <BoxAnnotation min="4 0 0" max="5 3 1" color="#ff9c2a" alwaysOnTop={true}>Three Conveyor Lifts</BoxAnnotation>
</GameScene>

## Riding along

Stand on a belt and it carries you, as fast as its items: 1 block a second on a Mk.1, 3.3 on a Mk.5. Walking along with it is faster still. It takes you around corners and up and down slopes, and animals and other mobs ride too. Sneak to stand still. A belt stopped by [redstone](redstone.md) carries nobody.

Splitters, mergers, lifts and machines are in the way of riders, so give people a belt of their own.

## Out of a Chest

Click a belt with a dye to color its sides. That colors the whole line, with its lifts, up to the next splitter, merger or machine, and does not use up the dye. The arrows keep the color of the Mk. A belt you add later starts plain, so click once more. A Wet Sponge takes the color off again.

Click a belt with an empty hand to turn on import, and it pulls items out of the chest behind it.

## Lifts

A <ItemLink id="conveyor_lift" /> carries items straight up or down. A lift costs only its two ends: place one, then the other up to 16 blocks straight above or below it, and the blocks between fill in. Clicking a lift with another makes it one block longer for free. Breaking any block of a lift breaks all of it and gives back both ends.

Each end turns towards the belt that feeds it or takes from it, so items can come in and go out on different sides. Sneak and click an end with an empty hand to turn it yourself. Click a lift with an empty hand to switch between up and down. A lift runs as fast as the belt that feeds it.

## Through Walls

The <ItemLink id="orange_belt_wall" /> is a wall with a belt running through it. It comes in every color. Place it onto an existing belt and it takes that belt's Mk.; on its own it is a Mk.3.

## Counting Items

The <ItemLink id="belt_meter" /> is a belt under a gate. Its sides and top show how many items passed it in the last minute, so a new count takes a minute to be right. Place it onto an existing belt and it takes that belt's Mk.; on its own it is a Mk.1. Click a placed one with a belt to give it that belt's Mk.; you get a belt of its old Mk. back.

## Recipes

<Row>
  <RecipeFor id="conveyor_mk1" />
  <RecipeFor id="conveyor_mk2" />
  <RecipeFor id="conveyor_mk3" />
</Row>
<Row>
  <RecipeFor id="conveyor_mk4" />
  <RecipeFor id="conveyor_mk5" />
</Row>
<Row>
  <RecipeFor id="conveyor_lift" />
  <RecipeFor id="belt_meter" />
</Row>

<SubPages />
