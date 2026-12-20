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
        ('plates', 'By Hand, For Now', 'iron_plate', 'Craft some Iron Plates by hand. Enjoy it while it lasts.\\n\\nStuck? Hold G over an item to read about it.',
         ['a:iron_plate'], [], ['minecraft:iron_ingot 16', 'minecraft:coal 16']),
        ('build_gun', 'The Build Gun', 'build_gun', 'Machines are too big to place by hand. Craft something that can build them.',
         ['a:build_gun'], ['plates'], ['cable 8']),
        ('miner', 'Endless Ore', 'miner_mk1', 'Some ore never runs out. Find it and put a Miner on it.',
         ['a:miner'], ['build_gun'], ['conveyor_mk1 32']),
        ('power', 'Lights On', 'biomass_burner', 'Machines need power. Get some to them.',
         ['a:power'], ['miner'], ['power_pole 4', 'power_wire 8']),
        ('smelter', 'First Smelter', 'smelter', 'Get ore from your Miner into a Smelter without carrying it.',
         ['a:smelter'], ['power'], ['conveyor_mk1 16']),
        ('constructor', 'Constructor', 'constructor', 'Ingots are not parts yet. Find a machine that changes that.',
         ['a:constructor'], ['smelter'], ['splitter 2', 'merger 2']),
        ('planner', 'Plan Ahead', 'conveyor_planner', 'Laying belts one block at a time gets old. There is a tool for long ones.',
         ['conveyor_planner'], ['smelter'], ['conveyor_mk1 32'], 'optional'),
        ('reinforced', 'Reinforced', 'reinforced_iron_plate', 'Make a Reinforced Iron Plate. Better machines are built from them.',
         ['a:reinforced_iron_plate'], ['constructor'], ['minecraft:iron_ingot 32']),
    ]),
    ('real_factory', 'A Real Factory', 'assembler', [
        ('assembler', 'Two Into One', 'assembler', 'Some parts need two ingredients at once. Build the machine that takes two.',
         ['a:assembler'], ['reinforced'], ['conveyor_mk1 32']),
        ('concrete', 'Concrete', 'concrete', 'Make Concrete. Not all nodes are metal.',
         ['a:concrete'], ['assembler'], ['concrete 32']),
        ('rotor', 'Rotors', 'rotor', 'Assemble a Rotor.',
         ['a:rotor'], ['assembler'], ['screw 32']),
        ('water', 'Coal Power', 'coal_generator', 'Burning things by hand does not scale. Find power that feeds itself.',
         ['a:water_extractor', 'coal_generator'], ['rotor'], ['pipe 16', 'power_wire 8']),
        ('steel', 'Steel', 'steel_beam', 'Make a Steel Beam. Iron alone will not do.',
         ['a:foundry', 'a:steel_beam'], ['concrete'], ['steel_ingot 16']),
        ('motor', 'Motors', 'motor', 'Make Motors. You will want a lot of them, so think about a line.',
         ['a:motor'], ['steel', 'rotor'], ['copper_sheet 16']),
        ('crash_site', 'Black Smoke', 'hard_drive', 'Something fell out of the sky. Follow the smoke and see what is left.',
         ['a:hard_drive'], ['reinforced'], ['minecraft:golden_carrot 8'], 'optional'),
        ('research', 'Another Way', 'research_bench', 'That Hard Drive holds more than it shows. Find a way to read it.',
         ['a:alternate_recipe'], ['crash_site'], ['minecraft:experience_bottle 8'], 'optional'),
        ('market', 'The Market', 'market', 'Too much of one part, not enough of another? Someone will trade.',
         ['a:market'], ['motor'], ['conveyor_mk2 32'], 'optional'),
    ]),
    ('oil', 'Oil', 'refinery', [
        ('beams', 'Encased Beams', 'encased_industrial_beam', 'Assemble an Encased Industrial Beam.',
         ['a:encased_industrial_beam'], ['steel'], ['concrete 32']),
        ('extractor', 'Black Gold', 'oil_extractor', 'Find crude oil and pump it. It pools where the ground is dark.',
         ['a:oil_extractor'], ['beams', 'motor'], ['pipe 32']),
        ('refinery', 'The Refinery', 'refinery', 'Refine your oil. Watch what comes out, all of it.',
         ['a:refinery'], ['extractor'], ['pump 2', 'valve 2']),
        ('plastic', 'Plastic, Rubber', 'plastic', 'Make Plastic and Rubber.',
         ['a:plastic', 'a:rubber'], ['refinery'], ['conveyor_mk2 32']),
        ('fuel', 'Burn It', 'fuel_generator', 'Oil burns. Make power from it.',
         ['a:fuel_generator'], ['plastic'], ['power_pole_mk2 4']),
        ('jetpack', 'Off the Ground', 'jetpack', 'See your factory from above.',
         ['a:jetpack'], ['plastic'], ['minecraft:firework_rocket 16'], 'optional'),
    ]),
    ('big_industry', 'Big Industry', 'manufacturer', [
        ('aurite', 'Aurite', 'aurite_wire', 'Make Aurite Wire. Bring a light.',
         ['a:aurite_wire'], ['steel'], ['minecraft:torch 64']),
        ('circuits', 'Circuit Boards', 'circuit_board', 'Assemble Circuit Boards.',
         ['a:circuit_board'], ['aurite', 'plastic'], ['plastic 16']),
        ('manufacturer', 'The Manufacturer', 'manufacturer', 'Some parts need more than two ingredients. Leave room for belts.',
         ['a:manufacturer'], ['circuits'], ['conveyor_mk2 64']),
        ('computer', 'It Computes', 'computer', 'Make a Computer.',
         ['a:computer'], ['manufacturer'], ['circuit_board 8']),
        ('heavy', 'Heavy Lifting', 'heavy_modular_frame', 'Make a Heavy Modular Frame.',
         ['a:heavy_modular_frame'], ['manufacturer'], ['steel_beam 16']),
        ('aluminum', 'Aluminum', 'aluminum_casing', 'Make an Aluminum Casing. The bauxite has a long way to go first.',
         ['a:aluminum_ingot', 'a:aluminum_casing'], ['circuits'], ['conveyor_mk3 32']),
        ('truck', 'On the Road', 'truck', 'Move parts between factories without walking. Try it on wheels.',
         ['truck', 'truck_station 2'], ['motor'], ['asphalt 64'], 'optional'),
        ('drone', 'By Air', 'drone', 'Move parts between factories over anything in the way.',
         ['drone', 'drone_port 2'], ['computer', 'heavy', 'aluminum'], ['power_pole_mk3 4'], 'optional'),
    ]),
    ('dimensional', 'Dimensional', 'umbrite_fluctuator', [
        ('fluctuator', 'Fluctuators', 'umbrite_fluctuator', 'Make an Umbrite Fluctuator. Umbrite does not like the light.',
         ['a:umbrite_fluctuator'], ['aluminum', 'computer'], ['umbrite_fragment 8']),
        ('storage', 'Bigger Inside', 'dimensional_storage', 'Put everything you own in one place.',
         ['a:dimensional_storage'], ['fluctuator'], ['conveyor_mk3 32']),
        ('bag', 'Always With You', 'dimensional_bag', 'Reach that place from anywhere.',
         ['a:dimensional_bag'], ['storage'], ['minecraft:diamond 8']),
        ('links', 'No Distance', 'belt_link', 'Send items across any distance. Then send yourself.',
         ['a:belt_link', 'a:hypertube_gate'], ['fluctuator'], ['minecraft:ender_pearl 16']),
        ('hover', 'Power Trip', 'hover_pack', 'Fly over everything you built, for as long as you like.',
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
