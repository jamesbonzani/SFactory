"""Builds the wrecks of the crash sites and the Engineer's houses, as structure files.

Run from the repo root: python generate_structures.py
Blocks are kept as {(x, y, z): (block, {property: value}, nbt)}. Layer 0 is the ground that a structure stands on;
what isn't listed stays as the world made it.
"""
import gzip
import math
import random
import struct
from pathlib import Path

OUT = Path('src/main/resources/data/sfactory/structure')
DATA_VERSION = 5023  # of the game's own structure files
AIR = ('minecraft:air', {}, None)


# ---------------------------------------------------------------- the file format

def string(s):
    return struct.pack('>H', len(s.encode())) + s.encode()


def tag(value):
    """The id and the bytes of a value."""
    if isinstance(value, bool):
        return 1, bytes([value])
    if isinstance(value, int):
        return 3, struct.pack('>i', value)
    if isinstance(value, float):
        return 6, struct.pack('>d', value)
    if isinstance(value, str):
        return 8, string(value)
    if isinstance(value, dict):
        return 10, b''.join(bytes([t]) + string(k) + b for k, v in value.items() for t, b in [tag(v)]) + b'\0'
    items = [tag(v) for v in value]
    return 9, bytes([items[0][0] if items else 0]) + struct.pack('>i', len(items)) + b''.join(b for _, b in items)


def save(name, blocks, entities=()):
    size = [max(p[i] for p in blocks) + 1 for i in range(3)]
    palette, entries = [], []
    for pos, (block, properties, nbt) in sorted(blocks.items(), key=lambda b: (b[0][1], b[0][2], b[0][0])):
        state = {'id': block} | ({'properties': properties} if properties else {})
        if state not in palette:
            palette.append(state)
        entries.append({'pos': list(pos), 'state': palette.index(state)} | ({'nbt': nbt} if nbt else {}))
    root = {'size': size, 'entities': [{'pos': [x + 0.5, float(y), z + 0.5], 'blockPos': [x, y, z], 'nbt': nbt} for (x, y, z), nbt in entities], 'blocks': entries, 'palette': palette, 'DataVersion': DATA_VERSION}
    path = OUT / f'{name}.nbt'
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(gzip.compress(b'\x0a' + string('') + tag(root)[1], mtime=0))
    print(name, size, len(entries), 'blocks')


def b(name, nbt=None, **properties):
    return name if ':' in name else 'minecraft:' + name, {k.rstrip('_'): v for k, v in properties.items()}, nbt


def chest(loot, facing):
    return b('chest', {'id': 'minecraft:chest', 'LootTable': f'sfactory:chests/{loot}'}, facing=facing, type='single', waterlogged='false')


# ---------------------------------------------------------------- wrecks

HULL = ('sfactory:dented_hull',) * 4 + ('sfactory:rusted_hull',)


def wreck(name, seed, size, nose, tail, radius, gap=None, fins=True, hatch=1):
    """A round hull between two points, half of it torn away, in a scorched crater with debris around it.

    `gap` is a stretch of it, in parts of its length, that broke out. `hatch` is the side that is open, so that the chest can be reached."""
    rnd = random.Random(seed)
    sx, sy, sz = size
    blocks = {}
    middle_x, middle_z = (sx - 1) / 2, (sz - 1) / 2
    for x in range(sx):
        for z in range(sz):
            r = math.hypot((x - middle_x) / (sx / 2), (z - middle_z) / (sz / 2)) + rnd.uniform(-0.12, 0.12)
            if r < 0.95:
                blocks[x, 0, z] = b(rnd.choice(('tuff', 'smooth_basalt', 'cobbled_deepslate') if r < 0.6 else ('coarse_dirt', 'tuff', 'cobbled_deepslate')))

    axis = [t - n for n, t in zip(nose, tail)]
    length = math.dist(nose, tail)
    axis = [a / length for a in axis]
    for x in range(sx):
        for y in range(1, sy):
            for z in range(sz):
                offset = [c - n for c, n in zip((x, y, z), nose)]
                along = sum(o * a for o, a in zip(offset, axis))
                across = [o - along * a for o, a in zip(offset, axis)]
                r = math.hypot(*across)
                if not -1.5 <= along <= length:
                    continue
                r_here = radius * (1 if along > 1.5 else math.sqrt(max(0.0, 1 - ((1.5 - along) / 3.0) ** 2)))
                part = along / length
                if gap and gap[0] <= part <= gap[1] and rnd.random() < 0.85:
                    if r < r_here:
                        blocks[x, y, z] = AIR
                    continue
                if r <= r_here - 1:
                    blocks[x, y, z] = AIR
                elif r <= r_here:
                    open_side = hatch * across[2] > radius * 0.35 and 0.3 < part < 0.72 and y < 4
                    if open_side or rnd.random() < 0.10:
                        blocks[x, y, z] = AIR
                    elif along < 0.6:
                        blocks[x, y, z] = b('sfactory:broken_window')
                    elif 0.74 < part <= 0.9 or 0.14 < part < 0.26:
                        blocks[x, y, z] = b('sfactory:orange_corrugated_steel')
                    elif rnd.random() < 0.08:
                        blocks[x, y, z] = b('sfactory:steel_scaffold')
                    else:
                        # burnt at the tail and where it broke, dented elsewhere
                        burnt = part > 0.9 or gap and min(abs(part - g) for g in gap) < 0.1
                        blocks[x, y, z] = b('sfactory:scorched_hull' if burnt or rnd.random() < 0.15 else rnd.choice(HULL))

    def on_ground(x, z):
        """The lowest free spot in a column, so that nothing hangs in the air."""
        y = 1
        while blocks.get((x, y, z), AIR) != AIR:
            y += 1
        return x, y, z

    # what is left of the cargo, under the hull
    inside = [(x, z) for x in range(2, sx - 2) for z in range(2, sz - 2) if blocks.get((x, 1, z)) == AIR]
    inside.sort(key=lambda p: math.hypot(p[0] - middle_x, p[1] - middle_z))
    cx, cz = inside[0]
    blocks[cx, 1, cz] = chest('crash_site', 'south' if hatch > 0 else 'north')
    blocks[cx, 2, cz] = AIR
    for x, z in inside[3:6:2]:
        blocks[x, 1, z] = b('sfactory:cargo_crate')
    for x, z in inside[1:9:3]:
        y = next((y for y in range(2, sy) if blocks.get((x, y, z), AIR) != AIR), 0)
        if y > 3:
            blocks[x, y - 1, z] = b('sfactory:torn_cables', facing='down')

    # fins at the tail
    if fins:
        at = [n + a * (length - 1) for n, a in zip(nose, axis)]
        for side in (-1, 1):
            for i in (1, 2):
                x, y, z = round(at[0]), round(at[1]), round(at[2] + side * (radius + i - 0.6))
                if 0 <= z < sz and 1 <= y < sy:
                    for dx in range(0, 3 - i):
                        if x - dx >= 0:
                            blocks[x - dx, y, z] = b('sfactory:orange_corrugated_steel' if i == 2 else 'sfactory:scorched_hull')

    # debris and a fire whose smoke can be seen from far: hay below a campfire makes it rise higher
    rim = [(x, z) for x in range(sx) for z in range(sz) if (x, 0, z) in blocks and not any((x, y, z) in blocks for y in range(1, sy))]
    rnd.shuffle(rim)
    x, z = rim.pop()
    blocks[x, 0, z] = b('hay_block', axis='y')
    blocks[x, 1, z] = b('campfire', {'id': 'minecraft:campfire'}, facing='north', lit='true', signal_fire='true', waterlogged='false')
    debris = [b('sfactory:scorched_hull'), b('sfactory:dented_hull_stairs', facing='west'), b('sfactory:scorched_hull_slab', type='bottom'), b('sfactory:cargo_crate'),
              b('sfactory:rusted_hull_slab', type='bottom'), b('sfactory:factory_hatch', facing='east', half='bottom', open='false'), b('sfactory:steel_girder', axis='x'),
              b('sfactory:torn_cables', facing='up')]
    for (x, z), block in zip(rim, debris):
        blocks[on_ground(x, z)] = block
    # a Hog guards it; it stays when nobody is near, unlike the ones that come at night
    x, y, z = on_ground(*rim[len(debris)])
    hog = {'id': 'sfactory:hog', 'PersistenceRequired': True, 'IsImmuneToZombification': True}
    save('crash_site/' + name, blocks, [((x, y, z), hog)])


# ---------------------------------------------------------------- the Engineer's house

HOUSES = {  # post, wall, floor, roof, door, foundation
    'plains': ('oak_log', 'oak_planks', 'oak_planks', 'oak', 'oak', 'cobblestone'),
    'savanna': ('acacia_log', 'acacia_planks', 'acacia_planks', 'acacia', 'acacia', 'terracotta'),
    'snowy': ('stripped_spruce_log', 'spruce_planks', 'spruce_planks', 'spruce', 'spruce', 'cobblestone'),
    'taiga': ('spruce_log', 'cobblestone', 'spruce_planks', 'spruce', 'spruce', 'mossy_cobblestone'),
    'desert': ('cut_sandstone', 'smooth_sandstone', 'smooth_sandstone', None, 'jungle', 'sandstone'),
}
W, D = 9, 8  # with the eaves; the walls stand one block further in


def railing(**sides):
    return b('sfactory:railing', **{side: str(sides.get(side, False)).lower() for side in ('north', 'east', 'south', 'west')})


def house(village):
    """A workshop of 5 by 4 inside, with the Research Bench against the back wall. The door is to the north, where the street is."""
    post, wall, floor, roof, door, foundation = HOUSES[village]
    blocks = {(x, y, z): AIR for x in range(W) for y in range(1, 8 if roof else 6) for z in range(D)}
    logs = {'axis': 'y'} if 'log' in post else {}
    for x in range(1, W - 1):
        for z in range(1, D - 1):
            edge = x in (1, W - 2) or z in (1, D - 2)
            corner = x in (1, W - 2) and z in (1, D - 2)
            blocks[x, 0, z] = b(foundation if edge else floor)
            for y in range(1, 4):
                if corner:
                    blocks[x, y, z] = b(post, **logs)
                elif edge:
                    blocks[x, y, z] = b(foundation if y == 1 else wall)
            if not roof or edge:
                blocks[x, 4, z] = b(wall)
    for x in (3, 5):
        blocks[x, 2, D - 2] = b('sfactory:factory_window_pane', east='true', west='true', north='false', south='false')
    for x in (1, W - 2):
        for z in (3, 4):
            blocks[x, 2, z] = b('sfactory:factory_window_pane', east='false', west='false', north='true', south='true', up='false', down='false')
    for y, half in ((1, 'lower'), (2, 'upper')):
        blocks[4, y, 1] = b(f'{door}_door', facing='south', half=half, hinge='left', open='false', powered='false')

    if roof:
        # rows of stairs that rise from both sides to a ridge along x
        for i in range(D // 2):
            for x in range(W):
                for z, facing in ((i, 'south'), (D - 1 - i, 'north')):
                    blocks[x, 4 + i, z] = b('sfactory:grip_metal_stairs' if i == 0 else f'{roof}_stairs', facing=facing, half='bottom', shape='straight', waterlogged='false')
            for x in (1, W - 2):
                for z in range(i + 1, D - 1 - i):
                    blocks[x, 4 + i, z] = b(wall)
    else:
        for x in range(1, W - 1):
            for z in range(1, D - 1):
                if x in (1, W - 2) or z in (1, D - 2):
                    blocks[x, 5, z] = railing(west=x == 1, east=x == W - 2, north=z == 1, south=z == D - 2)
        # up to the roof on the outside
        for y in range(1, 5):
            blocks[W - 1, y, 5] = b('sfactory:industrial_ladder', facing='east')
        blocks[W - 2, 5, 5] = AIR
        blocks[2, 5, 4] = b('sfactory:industrial_vent', facing='east')
        for x in (3, 4, 5):
            blocks[x, 3, 0] = b('sfactory:catwalk')

    # an orange sign of the trade, and what the Engineer works with
    blocks[4, 3, 1] = b('sfactory:orange_wall_panel')
    for x in (3, 5):
        blocks[x, 2, 0] = b('sfactory:wall_light', facing='north')
    blocks[4, 1, D - 3] = b('sfactory:research_bench', facing='north')
    blocks[2, 1, D - 3] = chest('engineer_house', 'north')
    blocks[6, 1, D - 3] = b('crafting_table')
    blocks[6, 1, D - 4] = b('sfactory:cargo_crate')
    blocks[6, 1, 2] = b('barrel', {'id': 'minecraft:barrel'}, facing='up', open='false')
    blocks[4, 4 if roof else 3, 4] = b('sfactory:ceiling_light', facing='down')
    if roof:
        for z in (3, 4):
            blocks[4, 5, z] = b(wall)
        blocks[4, 5, 3] = AIR
        # a loft under the roof to keep things on
        for x in (2, 3):
            for z in range(2, D - 2):
                blocks[x, 4, z] = b('sfactory:catwalk')
        for y in range(1, 5):
            blocks[2, y, 2] = b('sfactory:industrial_ladder', facing='east')
        for z in range(2, D - 2):
            blocks[3, 5, z] = railing(east=True)
        blocks[2, 5, D - 3] = b('sfactory:cargo_crate')
    blocks[4, 1, 0] = ('minecraft:jigsaw', {'orientation': 'north_up'}, {
        'id': 'minecraft:jigsaw', 'name': 'minecraft:building_entrance', 'target': 'minecraft:building_entrance',
        'pool': 'minecraft:empty', 'joint': 'aligned', 'final_state': 'minecraft:air'})
    blocks[4, 0, 0] = b(foundation)
    save(f'village/{village}_engineer', blocks)


if __name__ == '__main__':
    wreck('pod', 1, (12, 9, 9), (2, 1, 4), (9.5, 5, 4), 2.7)
    wreck('broken', 2, (17, 6, 9), (2, 1.6, 4), (14, 1.6, 4), 2.7, gap=(0.42, 0.62), hatch=-1)
    wreck('capsule', 3, (9, 9, 9), (4, 8, 4), (4, 0, 4), 2.9, fins=False)
    for v in HOUSES:
        house(v)
