# SFactory Pack

A modpack for Minecraft 26.3 with SFactory as its main tech mod, and a quest line of 37 quests in 5 chapters.

| File | What it is |
|---|---|
| `mods.txt` | the mods, by their Modrinth name. Libraries are added by themselves |
| `lock.json` | the exact versions, written by `build.py` |
| `overrides/` | files that go into the game folder as they are: settings, default keys, quests |
| `quests.py` | the quest line. Edit this, not the JSON it writes |
| `build.py` | makes the `.mrpack` |

```bash
./gradlew build                      # our jar
python modpack/quests.py             # after changing a quest (needs modpack/build/mods, so run build.py once before)
python modpack/build.py              # writes modpack/build/SFactory Pack-<version>.mrpack
python modpack/build.py update       # the same with the newest versions of all mods; test before releasing
```

## Why some things are the way they are

- **No FallingTree**: it fells trees with any axe, which makes the Chainsaw pointless and breaks its rule to take only the logs above the cut.
- **Default keys** (`config/defaultoptions/keybindings.txt`): SFactory uses N, B, X, Z, R, M and V. The map is on J, a new waypoint on H, the backpack on the key left of 1, and the quest book on the apostrophe.
- **`neoforge-client.toml`** hides the loading warnings, because several mods use an old logo setting and the game would greet players with a red page. Errors still show.
- **Lootr** gives each player their own loot, so on a server everyone finds a Hard Drive in a crash site.

## Before a release

- SFactory needs its own page on Modrinth. Then put it into `mods.txt` and take our jar out of `build.py`, so that the pack links to it.
- Test a server: copy `overrides/` and the mods that are not marked `client` in `lock.json`.
