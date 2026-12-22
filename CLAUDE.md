# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

Tradeoff: These guidelines bias toward caution over speed. For trivial tasks, use judgment.

1. Think Before Coding
Don't assume. Don't hide confusion. Surface tradeoffs.

Before implementing:

State your assumptions explicitly. If uncertain, ask.
If multiple interpretations exist, present them - don't pick silently.
If a simpler approach exists, say so. Push back when warranted.
If something is unclear, stop. Name what's confusing. Ask.
2. Simplicity First
Minimum code that solves the problem. Nothing speculative.

No features beyond what was asked.
No abstractions for single-use code.
No "flexibility" or "configurability" that wasn't requested.
No error handling for impossible scenarios.
If you write 200 lines and it could be 50, rewrite it.
Ask yourself: "Would a senior engineer say this is overcomplicated?" If yes, simplify.

3. Surgical Changes
Touch only what you must. Clean up only your own mess.

When editing existing code:

Don't "improve" adjacent code, comments, or formatting.
Don't refactor things that aren't broken.
Match existing style, even if you'd do it differently.
If you notice unrelated dead code, mention it - don't delete it.
When your changes create orphans:

Remove imports/variables/functions that YOUR changes made unused.
Don't remove pre-existing dead code unless asked.
The test: Every changed line should trace directly to the user's request.

4. Goal-Driven Execution
Define success criteria. Loop until verified.

Transform tasks into verifiable goals:

"Add validation" → "Write tests for invalid inputs, then make them pass"
"Fix the bug" → "Write a test that reproduces it, then make it pass"
"Refactor X" → "Ensure tests pass before and after"
For multi-step tasks, state a brief plan:

1. [Step] → verify: [check]
2. [Step] → verify: [check]
3. [Step] → verify: [check]
Strong success criteria let you loop independently. Weak criteria ("make it work") require constant clarification.

These guidelines are working if: fewer unnecessary changes in diffs, fewer rewrites due to overcomplication, and clarifying questions come before implementation rather than after mistakes.

## Build & Run Commands

JAVA_HOME must be set to run Gradle. On this machine: `C:/Users/jvbon/.jdks/corretto-22.0.2`

```bash
# Run the Minecraft client (primary development workflow)
JAVA_HOME="C:/Users/jvbon/.jdks/corretto-22.0.2" ./gradlew runClient

# Run the dedicated server
./gradlew runServer

# Build the mod jar
./gradlew build

# Run data generators (outputs to src/generated/resources/)
./gradlew runData

# Clean build artifacts
./gradlew clean
```

In-game tests live in `gametest/ModGameTests.java`. Run them with `./gradlew runGameTestServer`; it also reports any data file that fails to load. Visuals still need checking in the client.

## Project Overview

NeoForge Minecraft mod for MC 26.3 that ports Satisfactory factory mechanics into Minecraft. Uses NeoForge 26.3.0.119, Java 25, Gradle 9.2.1.

**Mod ID:** `sfactory` | **Group:** `com.kingcast25.sfactory`

## Source Layout

```
src/main/java/.../sfactory/
  SFactory.java          # Main mod class: registers all DeferredRegisters, payloads, capabilities
  SFactoryClient.java    # Client-only: screens, BER, key mappings, client tick handler
  init/                           # All DeferredRegister holders (ModBlocks, ModItems, ModBlockEntities, etc.)
  block/                          # Block classes + multiblock/ subpackage for abstract bases
  block/entity/                   # BlockEntity classes + multiblock/ subpackage for abstract base
  screen/                         # Menus and screens, see "Screens"; multiblock/ has AbstractMachineMenu
  recipe/                         # Custom recipe types (SmelterRecipe, ConstructorRecipe, AssemblerRecipe, FoundryRecipe, ManufacturerRecipe, RefineryRecipe, MinerRecipe)
  network/                        # Payload classes for packets, client→server except StoragePayload, OverviewPayload and MarkPayload
  item/                           # Special item classes (BuildGunItem, ConveyorPlannerItem, PipePlannerItem, WireItem, MarkUpgrade)
  routing/                        # ConveyorRouter and PipeRouter, which find routes for the planners
  fluid/                          # PipeNetwork (one line of pipes) and PipeNetworks (all of a level)
  world/                          # Purity enum for resource nodes
  client/renderer/                # ConveyorBER, WireRenderer, ClientEvents

src/main/resources/
  assets/sfactory/
    blockstates/                  # Block state JSON files
    models/block/                 # Block model JSONs
    models/item/                  # Item model JSONs (geometry/textures)
    items/                        # NEW 1.21.4+ item model definitions (required for inventory display)
    textures/block|item/          # PNG textures (16×16 RGBA)
    lang/en_us.json
  data/sfactory/
    recipe/                       # Custom recipe JSON files
    loot_table/blocks/            # Block loot tables
```

## Architecture

### Registration Pattern
All game objects use `DeferredRegister` in `init/`. Registers are passed to the mod event bus in `SFactory`'s constructor. The client-only class `SFactoryClient` uses `@Mod(dist = Dist.CLIENT)` and registers client-side event listeners.

### Multiblock Machine System
The most complex system in the mod. Two-layer hierarchy:

**Block layer:**
- `AbstractMultiblockControllerBlock` (`block/multiblock/`) — handles FACING + FORMED block state, `useWithoutItem` (open menu), and `tryForm()`, which the Build Gun calls
- `MachineFrameBlock` — the structural block; has `PORT_TYPE` enum property (NONE/INPUT/INPUT2/OUTPUT/POWER_IN/FLUID_IN/FLUID_OUT) and `FORMED` bool baked into block state. Invisible once `FORMED`: the controller's model draws the whole machine. Formed frames and controllers collide only where that model is (`MachineShapes`, from `MachineVoxels`, which `generate_machine_models.py` writes)

**Block entity layer:**
- `MultiblockBE` (`block/entity/multiblock/`) — everything the Build Gun's buildings share: inventory, tier, frames, menu opening, NBT, and disassembly (drops inventory + frames + controller)
- `AbstractMultiblockControllerBE` extends it for the crafting machines: crafting tick, power, clock, selected recipe (saved by ID). Subclasses only give recipe type, input count, power draw and menu
- `AbstractGeneratorBE` extends it for the generators: power and the `burn()` tick, which its `Clock` runs more or less often per tick, so power and fuel change alike. Their block is the shared `GeneratorBlock`, which can only be built from one tier (`hasOneTier()`). Their POWER_IN port gives power instead of taking it
- `MachineFrameBlockEntity` — stores only `controllerPos`; delegates `WorldlyContainer` to the controller. Both input port types accept any ingredient of the current recipe
- `Transfer` (`block/entity/`) — the one place that pushes items or moves FE between neighbours; use it instead of looping over directions

**Template system:**
- `MultiblockTemplate` / `MultiblockTemplates` — string-layer format defining which positions are frames vs. controller vs. ports
- `BuildGunItem` — right-click a surface to place a template in survival (checks materials with `BuildingStock`). Machine, tier and copied recipe are stored on the item; set them with `select()` / `copy()`. `BuildGunScreen` is its menu (N), middle click copies a machine. Holding X runs `dismantle()`, which breaks any of the mod's buildings (or a whole line of belts, see `BeltBlockEntity.line()`) the normal way and hands the player whatever dropped, so a new building only needs correct drops

**To add a new multiblock machine:**
1. Create `XxxBlock extends AbstractMultiblockControllerBlock` — implement `getTemplate()` and `newBlockEntity()`
2. Create `XxxBlockEntity extends AbstractMultiblockControllerBE` — pass recipe type, input count and power draw to `super`; implement `createMenu()`. Its recipe implements `MachineRecipe`
3. Define the template in `MultiblockTemplates`
4. Create `XxxMenu extends AbstractMachineMenu`; its screen is the shared `MachineScreen`
5. Register in `ModBlocks`, `ModItems`, `ModBlockEntities`, `ModMenuTypes`; add to creative tab in `SFactory`; register screen in `SFactoryClient`
6. Add its model to `generate_machine_models.py` (writes the blockstate, models and textures), then loot table, item model, `items/` definition, lang entries

### Custom Recipe System
Recipes use `MapCodec` + `StreamCodec` (no `CompoundTag`). Types: `smelter`, `constructor`, `assembler`, `foundry`, `manufacturer`, `refinery`, `miner`, `blender`. JSON format:
```json
{ "type": "sfactory:smelter", "ingredient": "minecraft:raw_iron", "result": {"id": "...", "count": 1}, "duration": 40 }
```
An ingredient that takes more than one is written `{"ingredient": "minecraft:iron_ingot", "count": 3}`. Amounts and speeds follow Satisfactory, scaled by stack size: a full stack there (500 screws, 200 plates, 100 ingots) equals 64 here (concrete is cheaper than that: 4 limestone, not 15). Crafting a part by hand (`craft_*.json`) must never be cheaper than by machine; a game test checks this. A recipe with plastic that is needed before the Refinery has a dearer alternate without it.

`refinery` recipes take an item (`ingredient`), a fluid (`fluid_ingredient`) or both, and give `result`, `fluid_result` or both. With both, the fluid is the byproduct unless `fluid_is_main`, so `MachineRecipe.result()` can be null. Fluid amounts are in millibuckets, and oils are named by their `c:` tag so other mods' fluids work:
```json
{ "type": "sfactory:refinery", "fluid_ingredient": {"ingredient": "#c:crude_oil", "amount": 3000}, "result": {"id": "sfactory:plastic"}, "fluid_result": {"id": "sfactory:heavy_oil_residue", "amount": 1000}, "duration": 360 }
```

`miner` recipes say what a Miner gets from the block below it, so datapacks can add their own. `block` is a block, a list or a `#tag`; any block works, and `ResourceNodeBlock`s also apply their purity:
```json
{ "type": "sfactory:miner", "block": "sfactory:iron_resource_node", "result": {"id": "minecraft:raw_iron", "count": 1}, "duration": 20 }
```
Iron, copper, limestone and coal nodes lie on the surface, in groups of 1 to 4 (in their placed feature the centre must be flat, then `count` and `offset` spread the nodes, which only need open ground) with a few ore blocks scattered around each; aurite, quartz and bauxite nodes on flat cave floors (and very rarely on the surface, `surface_*_resource_node.json`). Oil nodes lie in pools of crude oil in the biomes of `#sfactory:has_oil` and badlands, and in mud on the sea floor (water would replace the oil); they have no miner recipe and need an Oil Extractor. Umbrite nodes lie only in deepslate caves, with the only `power_shard_ore` in the ring of ore around them. The Nether has the only sulfur nodes, and pure aurite and quartz nodes (`nether_*`, on floors of `#sfactory:nether_node_replaceable`); the outer End islands have pure umbrite nodes (`end_umbrite`). Uranium nodes are rare on deep cave floors and glow; Raw Uranium only goes into Encased Uranium Cells, which are furnace fuel. Nodes in `#sfactory:spawns_cave_spiders` that are registered with `randomTicks()` bring up to 3 cave spiders in the dark while a player is near (`ResourceNodeBlock.randomTick`). `NodeScannerItem` finds nodes. Rarity is set per resource: `rarity_filter` `chance` (1 in N chunks) in `worldgen/placed_feature/*_resource_node.json`, also replaceable by datapacks.

### Alternate recipes and the Research Bench
- An alternate recipe is an ordinary machine recipe in `recipe/alternate/`, plus a lang entry for its name. `Alternates` knows them by that folder. The vanilla recipe book remembers who learned which (`/recipe give` works). Only picking one in a menu needs the knowledge (`canPick()`); a machine set to one can be copied by anyone
- `ResearchBenchBlockEntity` reads a Hard Drive and then offers three recipes its user doesn't know. Machine screens hide unknown ones and mark known ones in `Theme.ALTERNATE`

### Crash sites and the Engineer
- `CrashSiteStructure` puts a template of the pool `crash_site` on flat, dry ground (with `height`: on a cave floor). Rarity is in `worldgen/structure_set/*crash_site.json`. Every site's chest has a Hard Drive (`loot_table/chests/crash_site.json`)
- `ModWorld` has the structure type and the Engineer (POI is the Research Bench, trades in `trade_set/` and `villager_trade/`). `addHouses()` adds the Engineer's house to the vanilla village pools when the server starts, so that other mods' houses stay; the access transformer is for that
- The Engineer never sells Power Shards or Hard Drives, only maps to crash sites

### Conveyor System
- `ConveyorBlock`: FACING + SHAPE (STRAIGHT/CORNER_LEFT/CORNER_RIGHT/ASCENDING/DESCENDING) — shape auto-detected on placement and neighbor update
- `BeltBlockEntity`: what belts and lifts share (items, hand-off, saving, `line()`)
- `LiftBlock` / `LiftBlockEntity`: one block of a vertical column, up to `MAX_HEIGHT`. Lifts above each other with the same UP join; items enter the entry end at the side IN and leave the exit end at the side FACING. `fitted()` turns each end towards its belt and sets `SPEED`, the tier of the belt that feeds it. A column costs its two ends: `LiftItem` fills the blocks between two lone ends and gives back what joining columns saves, the loot table drops only ends, and `affectNeighborsAfterRemoval` breaks the rest of the column
- `ConveyorBlockEntity`: hands items on with `Transfer.pushItem`; BER renders items in transit
- `ConveyorBER`: extracts render state then submits; 5 shape-specific item paths
- `BeltJunctionBlock`: base of `SplitterBlock` and `MergerBlock`; turns to fit the belts, lifts and machine ports around it when placed, and `isOutput()` says which way each side runs. A machine's output port pushes into belts, lifts and these, nothing else. A belt with nothing feeding it from behind turns into a corner towards a junction or output port beside it (`putsOut()`). `BeltJunctionItem` can replace a belt. Models come from `generate_machine_models.py`
- `BeltMeterBlock`: a belt wall that is a gate; `BeltMeterBlockEntity` (still of the type `conveyor`) counts what leaves it per minute, and `ConveyorBER` writes it on the gate (`MeterText`)
- `FilterSplitterBlock`: a splitter with an item per side (ghost slots in `FilterSplitterMenu`); sides without one take the rest, and the overflow once the queue is full
- `ConveyorPlannerItem`: tool for placing conveyors. `ConveyorStops` turns a clicked block into possible belt ends (ports, belts, chests, ground) and `ConveyorRouter` finds the route, with the costs of the chosen `RouteMode`; `plan()` runs both, for the preview and for placing. `ConveyorRoute.lifts` marks the positions that are lifts; the router only lifts to the height of a goal, and only as high as the player has lifts for. A move the router allows must match what `ConveyorBlock.determineShape` produces; `CyclePlannerTierPayload` / `TogglePlannerModePayload` for mode switching

### Fluid System
- `PipeNetwork`: all joined pipes, pumps and valves share one network with one fluid. It moves fluid from tanks that give to tanks that take, limited by the slowest block on the way and by lift (10 blocks from a machine, more with powered pumps). Buffers add no lift, they pass on what they were supplied with (`Head`). `describe()` is the text shown when a pipe is clicked. 1 m³ in Satisfactory = 1 bucket
- `PipeNetworks`: finds the network of a pipe and rebuilds it after a change. It keeps its own list of pipes, because block entities load before their chunk counts as loaded
- `PipeBlock`: two pipes are joined only if both sides are open, so lines side by side can stay apart; `joined()` opens every side that fits. `InlinePipeBlock` is the base of `PumpBlock` and `ValveBlock`, which have a direction
- `FluidBufferBlock`: tank that keeps its contents as an item (`ModDataComponents.FLUID`)
- `PipePlannerItem` extends `ConveyorPlannerItem` and uses `PipeRouter`
- `PipeMeterBlock`: an inline pipe block whose block entity the network tells its flow (`measure()`); `PipeMeterRenderer` writes it on its sides
- Displays: `DataPort` keeps a block's Data Cables (at both ends) and the name a Name Tag gave it; meters, `DataConnectorBlock`s (a `PowerConnectorBlock` without power) and `DisplayBlockEntity` have one. Once a second a display follows the cables (`DataPort.joined()`) and sends the meters it finds to clients; displays side by side make one screen of up to 3 by 3 (`DisplayBlock.origin()` and `screen()`), whose top left display collects and draws for all; `DisplayRenderer` writes them, `WireRenderer` draws the cables
- `Config.PUMPS_NEEDED` turns lift off
- `ModFluids`: the oils, each with still and flowing fluid, block and bucket; they share one pale texture and differ in tint. Add a new one with `register()`, plus blockstate, bucket `items/` file, `c:` fluid tag and lang
- `OilExtractorBlockEntity` extends the Water Extractor's `FluidExtractorBlockEntity`; with the Fuel Generator they share `FluidExtractorMenu` and its screen
- `RefineryBlockEntity`: `tank(output)` gives the tanks, which `MachineFrameBlockEntity` offers at the FLUID_IN and FLUID_OUT ports. `Config.BYPRODUCTS_BLOCK` says if a full byproduct stops it
- Aluminum: a Refinery makes alumina solution from bauxite and water, a second one makes scrap from it and gives water back, then Foundry and Constructor.
- Fuel Generator: what burns and how fast is the fluid data map `data_maps/fluid/generator_fuel.json` (buckets per minute, tags allowed)

- `PipeInlet`: lets other mods push fluid into a pipe; it goes straight on to the tanks of the line (`PipeNetwork.push()`), because pipes hold nothing
- `PackagerBlockEntity`: fills or empties any item that holds one bucket, depending on what comes in. `CanisterItem` keeps its fluid in `ModDataComponents.FLUID`
- `FluidRendering.fluidColor()`: one colour per fluid, from its texture and tint, also for fluids of other mods
- `JetpackItem.tick()` runs on both sides; fuel and how long it lasts come from the `generator_fuel` data map

### Farming
- `GreenhouseBlockEntity` extends `RefineryBlockEntity`: its recipes are `RefineryRecipe`s of the type `greenhouse` (`grows`), whose item is a seed that stays (`craft()` puts it back). Like the Smelter it has no picker: the seed picks the recipe (`currentRecipe()`), and its tank takes any fluid a plant could use. Bone meal in slot 1 doubles a harvest. `RecipeInfo.grows` tells screens and JEI not to show a rate for the seed, and `flows()` leaves it out of the overview
- Crops have no Market value because the Market skips `RefineryRecipe`s; Biomass has one in the data map
- Biomass and Solid Biofuel are furnace fuel through `ModItems.fuel()`

### Block Cutter
`BlockCutterBlockEntity` runs the game's own Stonecutter recipes, wrapped as `VanillaRecipe` (`recipe/`, which the Smelter also uses for furnace recipes), so those of other mods and datapacks work too and nothing is copied. It overrides `recipes()` and `currentRecipe()`, the only two places that read the machine's recipe type, and does nothing until a recipe is picked. `BlockCutterMenu` lets the player put in anything (`AbstractMachineMenu.mayPlace()`), and `BlockCutterScreen` lists only the recipes for what is in the input slot, rebuilt when it changes (`MachineScreen.shows()`). The Market doesn't price these, and JEI shows the cutter in the Stonecutter's category.

### Smelter and Blender
- The Smelter also runs the game's smelting recipes (`VanillaRecipe`, five times as fast as a furnace); its own recipes come first, so they win where both take the same item
- `BlenderBlockEntity`: two items and water. Its recipes are the `blender` type (`ingredients`, a list of one or two, and an optional `fluid_ingredient`) plus the game's brewing recipes, which `BlenderRecipe.all()` turns into blender recipes (3 potions and the reagent make 3 potions). Like the Smelter it has no picker: `BlenderRecipe.pick()` finds the recipe from the inputs, on the server and in `BlenderMenu`; a slot the recipe doesn't use must be empty
- Its slots hold 64 of anything, so potions stack in it: `MultiblockBE.stackLimit()` for the inventory (belts, `Transfer`, the output check) and `AbstractMachineMenu.stackLimit()` for the menu's slots. A result may be more than a stack of its item, so machines make results with `MachineRecipe.create()`, never `ItemStackTemplate.create()`, which returns nothing for those
- The Market doesn't price blender recipes, and the recipe list's tiers don't apply to them

### Storage
- `StorageContainerBlockEntity`: 54 slots in the game's chest menu, with slots that check `canPlaceItem()`. `BulkBinBlockEntity`: up to 128 stacks of one item as a number; to belts and hoppers it is two slots, 0 takes in and 1 gives out. `BulkBinRenderer` draws the item and count on its front
- Both put one item a tick out of their front (`Transfer.pushItem`) and keep their contents on the item in `minecraft:container` (loot tables copy it; no explosion condition, so nothing is lost). `StorageItem` can't go into containers that check, as with shulker boxes

### Trucks
- `Truck` (`entity/`): a `VehicleEntity` and `ContainerEntity` (54 slots). Like a boat, the driver's client moves it: `SFactoryClient.onClientTick()` passes the keys to `setInput()`. It climbs one block (`maxUpStep()`), and the server burns `FUEL` (furnace ticks, synced) for every tick it moved. `TruckRenderer` draws the `truck` item model, which `generate_machine_models.py` makes at full size
- `TruckStationBlockEntity` extends `StorageContainerBlockEntity`: it fills or empties (`UNLOADING`, switched by sneaking) every truck within 2.5 blocks, holds it while items move (`hold()`), and while unloading puts items out of its front
- Autopilot: the driver's key (the rotate key, `TruckRoutePayload`) records a loop of points about a block apart (`route`). With no driver, the server drives it (`autopilot()`). When the truck or the road 16 points ahead isn't entity-ticking, `leave()` hands the saved truck to `TruckTransit` (saved data per dimension), which moves it along the route and spawns it again (with a new UUID) where it can drive. Stations aren't served meanwhile

### Drones
- `DronePortBlockEntity`: a `LinkBlock` end (`DronePortBlock` opens its menu instead), so two ports pair through `Links`. Slots 0-8 are to send (belts put in on every side), 9-17 received (out of the front, hoppers take them), 18 the Drone item. Its drone flies the slots to send along its route (up to `STOPS` other ports of the same owner and dimension, picked in the menu with `clickMenuButton`, or else the linked port), drops at each stop what that stop's ghost filter takes, picks up what the stop sends (each stop can do only one of them, `actions`), and brings the rest home; it waits until everything fits. `WAITS` is the time it waits at home between trips (`FULL`: until all slots to send are full stacks), and a redstone signal keeps it home. It only leaves with power (`BurstPower`, used while it is out) and something to carry either way
- The trip (phase, ticks) is kept in the port, so it goes on wherever nobody is; the other port only has to be loaded on arrival. `Drone` (`entity/`) only shows it: the port spawns it where entities tick and moves it every tick, and it is never saved and goes away when the port stops moving it. `DroneRenderer` draws the `drone` item model from `generate_machine_models.py`

### Market and Factory Beacon
- `Market` (`world/`): what each item is worth. Raw ones and Refinery products have a value in the data map `data_maps/item/market_value.json` (`for_sale: false` for ores and umbrite), all others get one from their cheapest machine recipe. So a new machine recipe needs nothing, but a new raw material or Refinery product needs a value; a game test checks that, and that making things of bought parts doesn't pay. Power Shards have none on purpose. Crops have none either, because villagers already trade them
- `MarketBlockEntity`: sells what comes in at once, buys one kind slowly (`Config.MARKET_SPEED`, `MARKET_PRICE`). Credits and what was delivered before are in `DimensionalStorage.Store`, so teams share them. `MarketMenu` sends them as 16 bit numbers
- `FactoryBeaconBlockEntity`: holds 5 by 5 chunks with a `TicketController`, which the game saves. It goes on for 10 seconds without power. `Config.BEACONS` limits how many of a player work; they are only counted while they work, so nothing is saved about them

### Dimensional (late game)
Opened by the `umbrite_fluctuator` advancement; everything here needs fluctuators and alclad sheets.
- `DimensionalStorage` (`world/`): saved data with one store per player, or per team. It starts at 16 kinds, one stack each; `StorageUpgradeItem`s raise either (`upgrade()`), and a team gets the largest of its members'. The blocks named `dimensional_storage*` are Dimensional Inputs Mk.1-3: each takes one kind of item (`kind()`) at its Mk.'s speed and adds no room. Items that can't be read are kept. `onPlayerTick()` sends the store to whoever carries a bag or has `StorageMenu` open, so `DimensionalStorage.client` is only right for them
- `StorageMenu`: the stored items aren't slots; clicks go through `StorageClickPayload` and the server decides
- `BuildingStock`: the one way to count and use up what a player builds with: inventory first, then the storage they linked (`LinkedStorage`), then the Dimensional Storage if they carry its bag. Use it for every tool that takes parts
- `LinkedStorage` (`item/`): sneaking and using the Build Gun on a block with the item capability (or any `BaseContainerBlockEntity`) links it, kept in a player attachment. The server sends its contents once a second while a building tool is in hand, for previews
- `Links` (`world/`): saved data that knows which `LinkBlock`s belong together. An end links to the last unlinked one of its kind by the same player, so there is nothing stored on the item and moving an end links it again. Whoever places such blocks by code has to call `setPlacedBy()`, as Blueprints do
- `LinkBlockEntity`: Belt Link and Pipe Link (in at the back, out at the front of the other end); both ends have to be loaded and powered. `PowerLinkBlockEntity` is a power pole that also levels out with its partner. `HypertubeGateBlock` is two blocks high, with its block entity in the lower half
- `BurstPower`: power for blocks that use it only while they have work
- `PoweredArmorItem`: Blade Runners and Hover Pack, with attribute modifiers that come and go with their power. The server doesn't simulate a player's movement, so it has to look at `getKnownMovement()`

### Tools
- `ChainsawItem`: fells the tree of a cut log through `BreakBlockEvent`, like the drill; `tree()` only counts logs at or above the cut one, and only if natural leaves touch them. It burns furnace fuel, clicked onto it in the inventory (`refuel()`), kept in `CHAINSAW_FUEL`
- `BlastCharge` (`entity/`): thrown by `BlastChargeItem`, sticks to the block it hits and waits for `DetonatorItem`, which sets off all of its owner's within 64 blocks. It breaks blocks as its owner would (`fireBlockBreak`, so claims count) with the drops of an iron pickaxe, never blocks with a block entity, and explodes first, because the explosion would destroy the drops
- `PowerDrillItem`: digs 3 by 3 through `BreakBlockEvent`, each block with `gameMode.destroyBlock()`; `around()` gives the blocks, for digging and for the outline. Its power is the `ENERGY` component behind the item energy capability
- `ConstructionToolItem`: places the off hand's block many times (Default: a layer on every joined block of a kind, up to `Config.CONSTRUCTION_TOOL_BLOCKS`; Zoop and Vertical: a line from a first click to where the player looks, or of the length set in `ConstructionToolScreen` (N) at once, up to `Config.CONSTRUCTION_TOOL_LINE`). `targets()` never gives more than `CONSTRUCTION_TOOL_BLOCKS`. Only blocks in the tag `sfactory:building`, which datapacks can extend. Each block is placed through `useOn`, so it faces the player and claims count; `targets()` is also the preview. M (the planner mode key) changes the mode
- `ToolBeltItem`: 9 tools in `minecraft:container`, filled in a one-row chest menu (only single items that may go into containers). The tool belt key (V) opens `ToolBeltScreen`, a ring of its tools; `ToolBeltPayload` makes the server `swap()` the main hand with one, or put a non-tool into the inventory. The tool in hand goes back to the slot it came from (`TOOL_BELT_OUT`), so tools keep their places. Holding the key repeats it, so only its release (or a new press) chooses
- `PoleCharging`: powered poles within 8 blocks charge everything a player carries that has that capability, also items of other mods, faster by Mk. Without one, a loaded `PersonalPowerLinkBlockEntity` of the player does, anywhere. `DimensionalWrenchItem` relinks `Links` ends
- Steel, alclad and Reinforced Alclad tools and armor are plain items with materials in `ModItems`. Reinforced Alclad comes from alclad in a Smithing Table with a Reinforcement Kit, which only crash-site chests in the Nether give (a `location_check` pool in `chests/crash_site.json`, since all crash sites share that table)
- `RebarGunItem` shoots a `Rebar` (`entity/`), whose damage depends on the item it was shot as. New ammo goes into both, and needs a texture in `textures/entity/rebar/`

### Clock (overclocking)
`Clock` holds the speed and Power Shards of a machine, miner, extractor or Packager: implement `Clock.Owner`, count progress with `work()` (exact over time) and use `power()`, and save, load and drop it. Speeds are in hundredths of a percent. The screen's `rate()` is what the player can type. A menu that extends `ClockedMenu` and calls `addClock()` last gets the panel on the left. Shards come only from `power_shard_ore`, up to 3 with Fortune; they can't be made, because umbrite is endless.

### Build Gun tiers
`MachineTier` names the advancement that unlocks it. `BuildGunItem.isUnlocked()` checks on the server, `SFactoryClient.isUnlocked()` on the client.

### Blueprints
`BlueprintItem` marks an area (stored on the item), saves it as a `Blueprint` (the `BLUEPRINT` component) and builds it. `Blueprint.scan()` reads the world, `build()` places everything at once and only then lets blocks react to each other. Nothing may come for free: `clean()` resets contents and growth in block states, and only the keys in `SETTINGS` are copied from block entities, so a new machine setting must be added there. A machine is stored as its controller only, and built with `BuildGunItem.assemble()`. Our own blocks are turned in `Blueprint.rotate()`. Blocks of other mods are saved unless they have a block entity. Sizes are in `Config`. `BlueprintPreview` draws the marked area and the ghost. `toText()`/`fromText()` share it as gzipped, base64 NBT; `couldBeSaved()` refuses pasted text with anything a scan would leave out (other parts of a door or pole missing, unknown settings keys, blocks without items).

### Other mods
`compat/JeiCompat` (recipes; a new machine needs a line in `registerCategories`) and `compat/JadeCompat` (status) are only loaded by those mods; don't use them elsewhere. `compat/Ae2Compat` lets `LinkedStorage` use a whole AE2 network through any of its blocks; loading that class without AE2 crashes, so only call it after `LinkedStorage.isNetwork()` said yes. AE2 is only in the dev game with `-Pae2` (`./gradlew runGameTestServer -Pae2` also runs `Ae2GameTests`). `compat/CuriosCompat` lets worn gear (Jetpack, Hover Pack, Blade Runners, Tool Belt) sit in Curios slots; read worn gear through `Worn.get()`, never `getItemBySlot()`, and only call `CuriosCompat` after `Worn.CURIOS`. Curios is in the dev game with `-Pcurios`; game tests can't use it, because it sends packets to their fake players. Slot tags are in `data/curios/tags/item/`. `Config` scales flow, lift and power. Our items are in the `c:` tags.

### Modpack
`modpack/` builds the SFactory Pack (`README.md` there says how). Its quests follow our advancements, so `quests.py` stops when one is renamed. World mods change ground blocks and biomes: give node features a block tag (`*_node_replaceable`) and a biome tag, never single names.

### Building blocks
`ModBuilding` registers all decorative blocks (classes in `block/building/`) and `generate_building_blocks.py` writes everything else for them: textures, models, recipes, tags, loot and names. Both list the same blocks, which a game test checks. Painted kinds exist in all 16 colours, foundations also with other tops (`TOPS` in the script: brick, stone brick, tiled, smooth, plated; their slabs have a plain side, so only Smooth's come in colours), and the Banded and Striped Pillars; `Painting` repaints a clicked block with a dye, which isn't used up. `BeltWallBlock` is a Mk.3 belt in a wall that never bends. `RailingBlock` holds up to four railings, so it costs and drops as many (`count()`). Wrecks and the Engineer's houses are made of these blocks.

### Undo
`Undo` remembers the last 20 builds of a player (not saved). Whatever places blocks for a player calls `remember()` afterwards. The first key press outlines the build (`MarkPayload`), the second runs `BuildGunItem.takeDown()`, which also does the dismantling: our buildings are broken and drop everything, other blocks give back what `Blueprint.addParts()` says they cost. Upgrades aren't remembered.

### Redstone
A signal stops whatever makes, digs, burns or trades: the block entity passes `Running.Stop.REDSTONE` to `Running.tick()`. `MultiblockBE.isStopped()` looks at all blocks of a machine, and only again after `neighborChanged()`. Belts and valves have a `POWERED` state instead, which the client needs too. For comparators, machines give `signal()` (from `measure()`) at every block; the others read their contents.

### Mk. Upgrades
`MarkUpgrade`: clicking a belt, miner, pipe, pump or power pole with a higher Mk. swaps it in place, keeps direction and contents, and returns the old block. A new Mk. must be added to `families()`, and has to share its block entity and properties with the others. The same click with the Build Gun set to a better tier of a machine runs `BuildGunItem.tryUpgrade()`, which swaps its frames and forms it again.

### Power System
NeoForge `IEnergyStorage` capability. Machines expose `energyCap` directly. `PowerPoleBlockEntity` stores the wires, so one end of a wire is always a pole; a Mk.1 pole takes 4 wires and passes at most 1,000 FE a tick, a Mk.2 8 and 5,000, a Mk.3 12 and 20,000 (`PowerPoleBlock.capacity`; other poles 20,000; all times `Config.poleCapacity()`). Poles are no battery: every tick `share()` makes each hold about two ticks of what went through it (`Buffer.size()`, at least `IDLE`), gives the line's power first to the poles machines took from, spreads the rest, and drops what doesn't fit. So generators only make what is used, and wires have no limit; it takes from generators, gives to machines, and drops wires whose other end is gone. `PoleWires` (`world/`, saved data per dimension) keeps every pole's wires, so `share()` follows a line through poles whose chunks aren't loaded; a pole writes it when its wires change and when it loads. `WireItem.connectionPoint()` decides what can be wired (any block with the energy capability; machines use their power port). Transmission Towers are `PowerPoleBlock`s with `tower`: their wires reach 32 blocks but only to towers and to a `TransformerBlockEntity`, which takes one of them (`WireItem.reach()`). A wire costs a Power Wire for every 8 blocks (`WireItem.cost()`), in drops and refunds too. `PowerConnectorBlock`s are poles on walls and ceilings, or (`through`) in place of a wall block with a socket on each side (`anchor()` picks the side towards the other end); they share the pole's block entity. `WireRenderer` draws the wires, and while a wire is held the preview and the outlines of valid ends. `MachineFrameBlockEntity` capability delegates to its controller's energy handler. `PowerStorageBlockEntity` (a Build Gun building) is the only battery: its handler moves nothing by itself, and `share()` gives the line what the machines took last tick from it, or puts what's left over into it (`even()`), which makes the generators burn more.

Balance: 5 FE/t is 1 MW in Satisfactory, for machines and generators alike, so a first machine takes 20 FE/t as in other mods. `Config.POWER_USE` doubles what everything uses by default, because Greenhouses make burner fuel for free. Faster `MachineTier`s need more power per item. `BURN_SPEED` says how much faster than a furnace a generator burns; a piece of coal gives about 50,000 FE in either. A generator stops burning while its buffer is full. `PowerBuffer` is the energy handler of a machine; call `fit()` with what it uses.

### Factory overview
Clicking a power pole with an empty hand sends an `OverviewPayload` and opens `OverviewScreen`, which asks for news once a second.
- `Overview` (`world/`): collects everything wired to a line of poles. `PowerPoleBlockEntity` counts the power that comes into the line and leaves it, also per 10 seconds for the Power tab's graph (`inStep()`, not saved)
- `Monitored`: what a building has to implement to be listed (what it makes and uses at full speed, and its power). Amounts shown are that times `Running.busy()`, the part of the last minute it worked
- `PowerPoleBlockEntity.meters`: power of each block a pole serves. Blocks that aren't `Monitored` (other mods, pumps) are listed with that only
- `PowerInterfaceBlockEntity`: a pole that sits on one side of a machine of any mod, uses that side's power capability and lets it push power in. The game test `other_mods_join_the_line` stands in for another mod with a fake power capability on lodestone (only when game tests are enabled)
- `Running.Stop`: every reason to stand still. `hungry` ones count as wanting more of what they use, which is where "missing" comes from. Pass it to `Running.tick()`
- `SFactoryClient.mark()` outlines buildings through walls with the game's gizmos

### Guide
The in-game guide is shown by GuideME, which is inside our jar (`jarJar`). Pages are Markdown in `assets/sfactory/guides/sfactory/guide/`; **when a feature changes, change its page too**.
- `item_ids` in the head of a page says which items it explains (hold G). The game test `guide_is_complete` checks that everything that does something has a page, and that links, items and recipes in the pages exist. `<RecipeFor>` only knows crafting recipes, not those of machines
- `<Value of="use" n="20" />` (`SFactoryGuide`) shows a number as the world's settings change it. All other numbers are typed by hand
- In a `<GameScene>` a machine is only its controller with `p:formed="true"`. The two `machine_frame` blocks with `p:formed="true"` at its corners are invisible and make the picture large enough. Boxes and block annotations only show while pointed at
- The advancement `guide` runs `function/welcome.mcfunction` once for every player, which writes the message in the chat, and unlocks the recipe. The book is GuideME's own item with our guide id

### Screens
- Rates: show them with `RecipeInfo.withUnit()` (or `number()` and `unit()`), never with a typed "/min": `Config.RATES_PER_SECOND` turns them into items per second and mB per tick. Values stay per minute in the code
- `Theme`: every colour plus the panel, slot, gauge and arrow drawing. Don't put colours in a screen
- `ThemedContainerScreen`: base for screens with slots. It draws the panel, title and all the menu's slots; implement `drawMachine()`
- `GridScreen`: a searchable, scrolling grid of things that aren't slots (Dimensional Storage, Market)
- `ThemeButton`: flat button with custom contents and a selected state
- `MachineScreen`: every crafting machine, including the recipe grid. `RecipeInfo` carries the recipes to the client. The grid is grouped and ordered by the item tags `sfactory:recipe_tier/1` to `5`; a game test checks that every new product is in one (a fluid by its bucket)

### Networking
Packets are client→server (`playToServer`), except `StoragePayload`, `OverviewPayload` and `MarkPayload`. Payload classes in `network/` use `CustomPacketPayload` with a `TYPE` constant and `CODEC`. Registered in `SFactory.onRegisterPayloads`.

### Running buildings
- `Running` sets the `LIT` state of every machine, generator, miner, extractor and Packager while it works (and 30 ticks longer). Call `tick()` once every server tick with what stops it, or null; a new building also needs `RunningEffects.ticker(state)` as its client ticker
- `RunningEffects`: smoke, sparks and sounds per block, on the client. `ModSounds` are made of the game's own sounds in `sounds.json`, each with a subtitle. At most 10 play per 2 seconds; `Config.MACHINE_VOLUME` is a client setting
- A machine has an `_idle` model (dark window) and a `_lit` one (animated window). `moving` parts in `generate_machine_models.py` are missing from `_lit`, because `MovingPartsRenderer` draws and moves them. Belt, fan, window and dimensional textures are animated; `BELT_SPEED` in the script has to match `ConveyorBlock.Tier`
- `GearOverlay` shows the fuel or power of worn gear beside the hotbar

## MC API Notes

Changed in 26.x:
- **Block codecs are gone**: no `codec()` / `simpleCodec` on blocks
- **Recipe results** use `ItemStackTemplate` (call `.create()` for a stack); `RecipeSerializer` is a record of two codecs
- **Overlay messages**: `player.sendOverlayMessage(component)`
- **Fuel** is the `COOKING_FUEL` item component; use `FuelBurnTime.of(...)`
- **World-space lines/outlines**: submit them in `SubmitCustomGeometryEvent`
- **Screens**: override `extractBackground` (call super); draw with `g.text`, `g.centeredText`, `g.item`; colours need an alpha byte
- **Ore features**: `worldgen/feature/`, no `config` wrapper; block states use `id` / `properties`
- **Loot tables**: `modifier` and `condition`, each entry keyed by `type`

Since 1.21.x:

- **Item models**: Items need BOTH `models/item/<name>.json` (geometry) AND `items/<name>.json` (new 1.21.4+ definition). Format: `{"model": {"type": "minecraft:model", "model": "sfactory:item/<name>"}}`
- **BlockEntity NBT**: `saveAdditional(ValueOutput)` / `loadAdditional(ValueInput)` — use `output.putInt(k,v)`, `input.getIntOr(k,default)`
- **No `DirectionProperty`** → use `EnumProperty<Direction>`
- **No `BlockEntityType.Builder`** → use `new BlockEntityType<>(factory, Set.of(blocks...))`
- **`Block.onRemove` removed** → use `affectNeighborsAfterRemoval(BlockState, ServerLevel, BlockPos, boolean)`
- **`NonNullList`** → import from `net.minecraft.core.NonNullList`
- **`getUpdateTag`** must return `saveCustomOnly(registries)` for client sync (default returns empty)
- Use vanilla `Container`/`SimpleContainer`/`Slot` — not `IItemHandler`/`ItemStackHandler`

## Texture Generation

```bash
node generate_textures.js
```

Regenerates the machine frame texture and the miner screen (16×16 RGBA PNG) to `src/main/resources/assets/sfactory/textures/`. Re-run if colors/patterns need updating.

```bash
python generate_item_textures.py   # needs Pillow
```

Draws every other item, and the layers that ore and node models put over stone. Two rules: colours match the ingredients (copper or orange only if the recipe has copper), and each item has its own shape with light parts, because belts are dark.

```bash
python generate_machine_models.py   # needs Pillow
```

Generates the whole-machine models (one model drawn by the controller block), their blockstates and `machine_*` textures, plus the splitter, merger, conveyor, lift, miner, pipe, pump, valve, fluid buffer, Water Extractor, Oil Extractor, dimensional blocks, generator, oil fluid, limestone block and power pole models and textures. Edit the script, not the JSON. A model reaches at most one block from its controller, so a 3-deep machine has its controller in the centre. Faces in the same plane flicker: keep them at least 0.2 apart.

```bash
python generate_building_blocks.py   # needs Pillow
```

Writes all data and art of the decorative blocks, see "Building blocks".

```bash
python generate_structures.py
```

Writes the wrecks and village houses to `data/sfactory/structure/`. Edit the script, not the NBT.
