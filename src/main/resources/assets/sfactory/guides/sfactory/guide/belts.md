---
navigation:
  title: Belts and lifts
  icon: conveyor_mk1
  position: 30
item_ids:
  - conveyor_mk1
  - conveyor_mk2
  - conveyor_mk3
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
---

# Belts and lifts

A belt carries items in the direction you look when you place it. <KeyBind id="key.sfactory.rotate" /> turns it first. It hands items to whatever is in front of it: a belt, a machine's port or a chest.

| Belt | Items per minute |
| --- | --- |
| Mk.1 | 120 |
| Mk.2 | 240 |
| Mk.3 | 400 |

Belts need no power. They bend round corners by themselves, and go one block up or down when the next belt is higher or lower.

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

## Out of a chest

Click a belt with an empty hand to switch its import on. It then takes items out of the chest behind it.

## Lifts

A <ItemLink id="conveyor_lift" /> carries items straight up or down. Place one, then click it with more lifts to make it higher. Items come in from a belt at the back of one end and leave at the front of the other.

Click a lift with an empty hand to change between up and down. One lift keeps up with every belt.

## Through walls

The <ItemLink id="orange_belt_wall" /> is a wall with a Mk.3 belt through it. It comes in every color and can be placed right into an existing belt.

<Row>
  <RecipeFor id="conveyor_mk1" />
  <RecipeFor id="conveyor_mk2" />
  <RecipeFor id="conveyor_mk3" />
</Row>
<RecipeFor id="conveyor_lift" />

<SubPages />
