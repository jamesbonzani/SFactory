"""Writes the quest line to overrides/config/boundless/questpacks/sfactory: python quests.py

Edit the quests here, not the JSON. Run build.py first: every item and advancement is checked against our files and the jars in build/mods.
Texts follow the mod's rule: no contractions, no filler words.
"""
import json, re, shutil, sys, zipfile
from pathlib import Path

HERE = Path(__file__).resolve().parent
RES = HERE.parent / 'src/main/resources'
OUT = HERE / 'overrides/config/boundless/questpacks/sfactory'

# id, name, icon, text, objectives, quests before it, rewards (, 'optional')
# objectives: 'a:name' an advancement of ours, 'item' or 'item n' to have; ours need no namespace
CHAPTERS = [
    ('first_machines', 'First Machines', 'miner_mk1', [
        ('plates', 'By Hand, For Now', 'iron_plate', 'Smelt some iron and craft Iron Plates. This is the last part you should make by hand for long.\\n\\nThe guide book explains everything in detail. Hold G over an item to open its page.',
         ['a:iron_plate'], [], ['minecraft:iron_ingot 16', 'minecraft:coal 16']),
        ('build_gun', 'The Build Gun', 'build_gun', 'Every machine is built with the Build Gun. Craft one. Use it on the ground to build, and hold X to take a machine down for a full refund.',
         ['a:build_gun'], ['plates'], ['cable 8']),
        ('miner', 'Endless Ore', 'miner_mk1', 'Resource nodes never run out. Find one on the surface, the Node Scanner helps, and place a Miner on it.',
         ['a:miner'], ['build_gun'], ['conveyor_mk1 32']),
        ('power', 'Lights On', 'biomass_burner', 'Build a Biomass Burner, fill it with anything a furnace burns, and connect it to your machines with Power Poles and Power Wire.',
         ['a:power'], ['miner'], ['power_pole 4', 'power_wire 8']),
        ('smelter', 'First Smelter', 'smelter', 'Craft a Smelter, build it, and run a belt from your Miner into its blue port. Ingots leave through the orange one.',
         ['a:smelter'], ['power'], ['conveyor_mk1 16']),
        ('constructor', 'Constructor', 'constructor', 'A Constructor turns ingots into plates, rods, wire and more. Build one after your Smelter, open it and pick a recipe.',
         ['a:constructor'], ['smelter'], ['splitter 2', 'merger 2']),
        ('planner', 'Plan Ahead', 'conveyor_planner', 'Long belts are quicker with the Conveyor Planner. Click where the belt starts and where it ends.',
         ['conveyor_planner'], ['smelter'], ['conveyor_mk1 32'], 'optional'),
        ('reinforced', 'Reinforced', 'reinforced_iron_plate', 'Iron Plates and Screws make a Reinforced Iron Plate. It unlocks machines that are faster than the basic ones.',
         ['a:reinforced_iron_plate'], ['constructor'], ['minecraft:iron_ingot 32']),
    ]),
    ('real_factory', 'A Real Factory', 'assembler', [
        ('assembler', 'Two Into One', 'assembler', 'The Assembler takes two different parts. Almost everything from here on goes through one.',
         ['a:assembler'], ['reinforced'], ['conveyor_mk1 32']),
        ('concrete', 'Concrete', 'concrete', 'Find a limestone node and make Concrete in a Constructor. You need it for buildings and for better machines.',
         ['a:concrete'], ['assembler'], ['concrete 32']),
        ('rotor', 'Rotors', 'rotor', 'Assemble a Rotor from Iron Rods and Screws.',
         ['a:rotor'], ['assembler'], ['screw 32']),
        ('water', 'Coal Power', 'coal_generator', 'Place a Water Extractor on water and pipe it to a Coal Generator. With a coal node beside it, you never fill a burner again.',
         ['a:water_extractor', 'coal_generator'], ['rotor'], ['pipe 16', 'power_wire 8']),
        ('steel', 'Steel', 'steel_beam', 'A Foundry makes Steel from iron and coal. Shape it into a Steel Beam to unlock the next tier of machines.',
         ['a:foundry', 'a:steel_beam'], ['concrete'], ['steel_ingot 16']),
        ('motor', 'Motors', 'motor', 'Rotors and Stators make Motors. Plan a line for them, because you will need many.',
         ['a:motor'], ['steel', 'rotor'], ['copper_sheet 16']),
        ('crash_site', 'Black Smoke', 'hard_drive', 'Wrecks lie scattered across the world, and smoke marks them. Find the Hard Drive in the chest.',
         ['a:hard_drive'], ['reinforced'], ['minecraft:golden_carrot 8'], 'optional'),
        ('research', 'Another Way', 'research_bench', 'Put the Hard Drive in a powered Research Bench and choose one of three alternate recipes. Some save a lot of ore.',
         ['a:alternate_recipe'], ['crash_site'], ['minecraft:experience_bottle 8'], 'optional'),
        ('market', 'The Market', 'market', 'The Market buys your spare parts and sells you others. A good use for a line that makes too much.',
         ['a:market'], ['motor'], ['conveyor_mk2 32'], 'optional'),
    ]),
    ('oil', 'Oil', 'refinery', [
        ('beams', 'Encased Beams', 'encased_industrial_beam', 'Assemble an Encased Industrial Beam. Oil Extractors and better Miners are made of them.',
         ['a:encased_industrial_beam'], ['steel'], ['concrete 32']),
        ('extractor', 'Black Gold', 'oil_extractor', 'Oil Nodes lie in black pools in deserts, swamps and badlands, and on the sea floor. Place an Oil Extractor on one.',
         ['a:oil_extractor'], ['beams', 'motor'], ['pipe 32']),
        ('refinery', 'The Refinery', 'refinery', 'Craft a Refinery. It often makes two things at once, and it stops if one of them has nowhere to go.',
         ['a:refinery'], ['extractor'], ['pump 2', 'valve 2']),
        ('plastic', 'Plastic, Rubber', 'plastic', 'Make both. They are in every machine and part that comes after this.',
         ['a:plastic', 'a:rubber'], ['refinery'], ['conveyor_mk2 32']),
        ('fuel', 'Burn It', 'fuel_generator', 'Pipe Fuel into a Fuel Generator. A few of them carry a factory for a long time.',
         ['a:fuel_generator'], ['plastic'], ['power_pole_mk2 4']),
        ('jetpack', 'Off the Ground', 'jetpack', 'Package some Fuel, fill a Jetpack with it and look at your factory from above.',
         ['a:jetpack'], ['plastic'], ['minecraft:firework_rocket 16'], 'optional'),
    ]),
    ('big_industry', 'Big Industry', 'manufacturer', [
        ('aurite', 'Aurite', 'aurite_wire', 'Aurite nodes are on cave floors. Bring a light and make Aurite Wire.',
         ['a:aurite_wire'], ['steel'], ['minecraft:torch 64']),
        ('circuits', 'Circuit Boards', 'circuit_board', 'Assemble Circuit Boards. They are the first step to every computer.',
         ['a:circuit_board'], ['aurite', 'plastic'], ['plastic 16']),
        ('manufacturer', 'The Manufacturer', 'manufacturer', 'The Manufacturer takes more parts than an Assembler. Give it a place with room for many belts.',
         ['a:manufacturer'], ['circuits'], ['conveyor_mk2 64']),
        ('computer', 'It Computes', 'computer', 'Make a Computer.',
         ['a:computer'], ['manufacturer'], ['circuit_board 8']),
        ('heavy', 'Heavy Lifting', 'heavy_modular_frame', 'Make a Heavy Modular Frame. The fastest Miner needs them.',
         ['a:heavy_modular_frame'], ['manufacturer'], ['steel_beam 16']),
        ('aluminum', 'Aluminum', 'aluminum_casing', 'Bauxite from cave floors becomes aluminum in two Refineries that pass water around. An Aluminum Casing unlocks the fastest machines.',
         ['a:aluminum_ingot', 'a:aluminum_casing'], ['circuits'], ['conveyor_mk3 32']),
        ('truck', 'On the Road', 'truck', 'Craft a Truck and two Truck Stations. Drive the route once, and from then on it drives by itself.',
         ['truck', 'truck_station 2'], ['motor'], ['asphalt 64'], 'optional'),
        ('drone', 'By Air', 'drone', 'Two Drone Ports and a Drone carry parts between factories, over mountains and seas.',
         ['drone', 'drone_port 2'], ['computer', 'heavy', 'aluminum'], ['power_pole_mk3 4'], 'optional'),
    ]),
    ('dimensional', 'Dimensional', 'umbrite_fluctuator', [
        ('fluctuator', 'Fluctuators', 'umbrite_fluctuator', 'Umbrite lies deep in deepslate caves, and on the outer islands of the End. Make an Umbrite Fluctuator.',
         ['a:umbrite_fluctuator'], ['aluminum', 'computer'], ['umbrite_fragment 8']),
        ('storage', 'Bigger Inside', 'dimensional_storage', 'Power a Dimensional Storage and run your belts into it. Everything you own is in one place.',
         ['a:dimensional_storage'], ['fluctuator'], ['conveyor_mk3 32']),
        ('bag', 'Always With You', 'dimensional_bag', 'With a Dimensional Bag you reach that storage from anywhere, and the Build Gun takes parts from it.',
         ['a:dimensional_bag'], ['storage'], ['minecraft:diamond 8']),
        ('links', 'No Distance', 'belt_link', 'A pair of Belt Links carries items across any distance. Hypertube Gates do the same for you.',
         ['a:belt_link', 'a:hypertube_gate'], ['fluctuator'], ['minecraft:ender_pearl 16']),
        ('hover', 'Power Trip', 'hover_pack', 'Craft a Hover Pack. Near powered poles you fly for as long as you like. You built all of this, so enjoy the view.',
         ['a:hover_pack'], ['links', 'bag'], ['minecraft:netherite_ingot 1']),
        ('network', 'Another Network', 'ae2:drive', 'Applied Energistics 2 stores items in a network of its own. Build an ME Drive and a Storage Cell to begin.',
         ['ae2:drive', 'ae2:item_storage_cell_1k'], ['steel'], ['minecraft:quartz 32'], 'optional'),
    ]),
]

items = {f'sfactory:{f.stem}' for f in (RES / 'assets/sfactory/items').glob('*.json')}
for jar in (HERE / 'build/mods').glob('*.jar'):
    for name in zipfile.ZipFile(jar).namelist():
        if m := re.fullmatch(r'assets/([^/]+)/items/([^/]+)\.json', name):
            items.add(f'{m[1]}:{m[2]}')
advancements = {f.stem for f in (RES / 'data/sfactory/advancement').glob('*.json')}


def item(text):
    name, _, count = text.partition(' ')
    name = name if ':' in name else 'sfactory:' + name
    if not name.startswith('minecraft:') and name not in items:
        sys.exit(f'no item {name}')
    return name, int(count or 1)


def objective(text):
    if text.startswith('a:'):
        if text[2:] not in advancements:
            sys.exit(f'no advancement {text[2:]}')
        return {'achieve': 'sfactory:' + text[2:]}
    name, count = item(text)
    return {'collect': name, 'count': count}


def write(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + '\n', 'utf-8', newline='\n')


quests = OUT / 'data/sfactory/quests'
if quests.exists():
    shutil.rmtree(quests)
write(OUT / 'pack.mcmeta', {'pack': {'description': 'The SFactory quest line', 'pack_format': 1}, 'boundless': {'enabled': True}})
write(quests / 'categories/sfactory.json', {'id': 'sfactory', 'icon': 'sfactory:build_gun', 'name': 'SFactory', 'order': 0})
known, n = set(), 0
everyone = {q[0] for _, _, _, chapter in CHAPTERS for q in chapter}
for order, (chapter, title, icon, entries) in enumerate(CHAPTERS):
    write(quests / f'sub-category/{order + 1}-{chapter}.json',
          {'id': chapter, 'category': 'sfactory', 'icon': item(icon)[0], 'name': title, 'order': order, 'default_open': order == 0})
    for id, name, icon, text, goals, after, rewards, *optional in entries:
        n += 1
        if id in known or not set(after) <= everyone:
            sys.exit(f'{id}: twice, or after a quest that does not exist')
        if re.search(r"'|\b(just|even|simply|really)\b", name + text, re.I):
            sys.exit(f'{id}: the text has a contraction or a filler word')
        if len(name) > 16:
            sys.exit(f'{id}: the name does not fit in the quest list')
        known.add(id)
        write(quests / f'{n:02}-{id}.json', {
            'category': 'sfactory', 'sub-category': chapter, 'id': id, 'name': name, 'icon': item(icon)[0],
            'description': text.replace('\\n', '\n'), 'dependencies': after, 'optional': bool(optional),
            'completion': {'complete': [objective(g) for g in goals]},
            'reward': {'items': [dict(zip(('item', 'count'), item(r))) for r in rewards], 'exp': 'points', 'count': 25 * (order + 1)}})
print(n, 'quests')
