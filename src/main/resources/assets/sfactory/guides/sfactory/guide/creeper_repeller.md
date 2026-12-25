---
navigation:
  title: Creeper Repeller
  icon: creeper_repeller
  parent: power.md
  position: 2
item_ids:
  - creeper_repeller
---

# Creeper Repeller

One creeper can undo an evening of building. A powered <ItemLink id="creeper_repeller" /> protects everything within 32 blocks of it, in every direction, also up and down:

* No creepers spawn there, not from spawners either.
* Creepers that wander in attack nobody and walk away.
* If one still explodes, it breaks no blocks. It can still hurt you.

It uses <Value of="use" n="20" /> FE/t. Its light is on while it works, and clicking it with an empty hand outlines its area and shows which mobs it keeps away. Without power it does nothing, so give it a line that does not run dry. For a large factory, place a few with their areas touching.

Other monsters do not mind it, so keep the lights on.

## Other Mobs

A data pack can add mobs of the game or of other mods. Put this in `data/sfactory/tags/entity_type/repelled.json`:

```json
{
  "values": [
    "minecraft:ghast"
  ]
}
```

They are added to the creeper. To replace it, add `"replace": true`. A few mobs that do not walk, like the ghast, may still drift in, but they attack nobody and break nothing with their explosions.

## Recipe

<RecipeFor id="creeper_repeller" />
