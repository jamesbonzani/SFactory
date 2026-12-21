"""Generates everything about the building blocks except their code: textures, models, blockstates, names, drops, recipes and tags.

Run from the repo root: python generate_building_blocks.py   (needs Pillow)

The blocks are registered in init/ModBuilding.java; a game test checks that both lists agree.
Textures are 16 by 16. Models face north where the block has a direction, and leave out UVs, so that a texture lies on
a block the same way wherever a part of the model is.
"""
import json
import math
import random
import shutil
from pathlib import Path

from PIL import Image

RES = Path('src/main/resources')
ASSETS, DATA = RES / 'assets/sfactory', RES / 'data'
NS = 'sfactory:'
T = NS + 'block/building/'  # both textures and models
COLOURS = {
    'orange': (222, 122, 40), 'white': (226, 227, 224), 'magenta': (178, 78, 168), 'light_blue': (84, 164, 208), 'yellow': (230, 182, 46),
    'lime': (120, 182, 50), 'pink': (222, 138, 164), 'gray': (84, 88, 94), 'light_gray': (152, 155, 156), 'cyan': (32, 146, 162),
    'purple': (132, 86, 188), 'blue': (58, 82, 162), 'brown': (120, 80, 50), 'green': (84, 112, 46), 'red': (172, 56, 48), 'black': (42, 43, 48),
}
CONCRETE, STEEL, DARK, YELLOW = (150, 150, 146), (112, 118, 128), (50, 53, 60), (232, 184, 40)
CLEAR = (0, 0, 0, 0)
names, tags, icons = {}, {}, {}  # block: its name; tag: blocks; block: the model of its item


def write(path, content):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(content, indent=2) + '\n', encoding='utf8', newline='\n')


# ---------------------------------------------------------------- textures

def shade(c, f):
    return tuple(max(0, min(255, round(v * f))) for v in c[:3]) + tuple(c[3:])


def texture(name, pixel, noise=0.0):
    """`pixel` gives the colour at x, y, with or without alpha."""
    rnd = random.Random(name.split('_', 1)[-1] if name.split('_')[0] in COLOURS else name)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            c = pixel(x, y)
            c = shade(c, 1 + rnd.uniform(-noise, noise))
            im.putpixel((x, y), c if len(c) == 4 else c + (255,))
    path = ASSETS / f'textures/block/building/{name}.png'
    path.parent.mkdir(parents=True, exist_ok=True)
    im.save(path)
    return im


def picture(rows, palette):
    return lambda x, y: palette[rows[y][x]]


def plate(colour, bolts=True):
    """One metal sheet, lit from the top left."""
    def pixel(x, y):
        f = 0.72 if 15 in (x, y) else 1.14 if 0 in (x, y) else 1
        if bolts and x in (2, 13) and y in (2, 13):
            f = 1.35
        return shade(colour, f)
    return pixel


def blotches(name, count, size):
    """How much of a stain there is at each place, from 0 to 1. It runs on over the edges."""
    rnd = random.Random(name)
    at = [(rnd.uniform(0, 16), rnd.uniform(0, 16), rnd.uniform(0.6, 1) * size) for _ in range(count)]

    def amount(x, y):
        return max(0, max(1 - math.hypot(min(abs(x - a), 16 - abs(x - a)), min(abs(y - b), 16 - abs(y - b))) / r for a, b, r in at))
    return amount


def mix(a, b, f):
    return tuple(round(p + (q - p) * max(0, min(1, f))) for p, q in zip(a, b))


def draw_textures():
    # foundations: a worn steel deck with a painted edge
    texture('foundation_top', lambda x, y: shade((136, 139, 143), 0.84 if 15 in (x, y) else 1.07 if 0 in (x, y) else 0.93 if 7 in (x % 8, y % 8) else 1), 0.035)
    # other tops of the painted foundations
    texture('brick_foundation_top', lambda x, y: shade((176, 170, 160), 0.9 if 15 in (x, y) else 1) if y % 4 == 3 else (176, 170, 160) if (x + 4 * (y // 4 % 2)) % 8 == 7
            else shade((156, 72, 54), (1.12 if y % 4 == 0 else 0.9 if y % 4 == 2 else 1) * (0.86 if 15 in (x, y) else 1)), 0.06)
    texture('stone_brick_foundation_top', lambda x, y: (78, 78, 76) if y % 8 == 7 or (x + 8 * (y // 8 % 2)) % 16 == 15
            else shade((128, 128, 124), 1.1 if y % 8 == 0 or x % 16 == 0 else 0.92 if y % 8 == 6 else 1), 0.07)
    texture('tiled_foundation_top', lambda x, y: (118, 120, 122) if x % 8 == 7 or y % 8 == 7 else shade((206, 208, 204), 1.06 if x % 8 == 0 or y % 8 == 0 else 1), 0.02)
    bolts = {(2, 2): 0.68, (13, 2): 0.68, (2, 13): 0.68, (13, 13): 0.68, (3, 3): 1.29, (14, 3): 1.29, (3, 14): 1.29, (14, 14): 1.29}
    texture('plated_foundation_top', lambda x, y: shade((132, 136, 142), 0.82 if 15 in (x, y) else 1.1 if 0 in (x, y) else bolts.get((x, y), 1)), 0.015)
    texture('foundation_bottom', lambda x, y: shade((84, 87, 92), 0.75 if x % 8 == 7 or y % 8 == 7 else 1), 0.04)
    side = [1.16, 1] + [None] * 5 + [0.6] + [1.05] + [0.95] * 6 + [0.7]
    texture('plain_foundation_side', lambda x, y: shade((150, 153, 156), side[y] or (0.9 if y == 6 else 1)) if y < 7
            else shade((92, 95, 100), side[y] * (0.8 if x % 8 == 7 else 1)), 0.035)
    for c, rgb in COLOURS.items():
        texture(f'{c}_foundation_side', lambda x, y: shade((150, 153, 156), side[y]) if y < 2 else shade(rgb, 1.12 if y == 2 else 0.86 if y == 6 else 1) if y < 7
                else shade((92, 95, 100), side[y] * (0.8 if x % 8 == 7 else 1)), 0.035)
        pillar = lambda x: 1.15 if x == 3 else 0.8 if x == 12 else 1
        texture(f'{c}_banded_pillar', lambda x, y: shade(rgb, pillar(x) * (1.12 if y == 0 else 0.82 if y == 3 else 1)) if y < 4
                else shade(STEEL, pillar(x) * (0.7 if y == 15 else 1)), 0.03)
        texture(f'{c}_striped_pillar', lambda x, y: shade((42, 43, 48) if (x + y) // 3 % 2 else rgb, pillar(x)) if y < 4
                else shade(STEEL, pillar(x) * (0.7 if y == 15 else 1)), 0.03)
        texture(f'{c}_smooth_foundation_top', lambda x, y: shade(rgb, 0.8 if 15 in (x, y) else 1.12 if 0 in (x, y) else 1), 0.02)
        texture(f'{c}_wall_panel', lambda x, y: shade(rgb, (1.15 if y == 0 else 0.8 if y == 10 else 1) * (0.84 if x == 15 else 1.06 if x == 0 else 1) * (1.25 if (x, y) in ((2, 2), (13, 2)) else 1))
                if y < 11 else shade((148, 151, 154), {11: 0.55, 12: 1.12, 15: 0.66}.get(y, 1) * (0.86 if x == 15 else 1)), 0.03)
        texture(f'{c}_corrugated_steel', lambda x, y: shade(rgb, (1.18, 1.02, 0.72, 0.88)[x % 4] * (0.8 if y == 15 else 1)), 0.025)

    texture('concrete_foundation', lambda x, y: shade(CONCRETE, 0.86 if 15 in (x, y) else 1.05 if 0 in (x, y) else 1), 0.05)
    texture('concrete_foundation_side', lambda x, y: shade(CONCRETE, 1.1 if y == 0 else 0.7 if y in (7, 15) else 0.9 if y > 7 else 1), 0.05)
    texture('polished_concrete', lambda x, y: shade((176, 177, 174), 0.92 if 15 in (x, y) else 1.02), 0.012)
    spots = blotches('asphalt', 7, 4)
    texture('asphalt', lambda x, y: shade((62, 63, 67), 1 - 0.1 * spots(x, y)), 0.14)
    texture('grip_metal', lambda x, y: shade((122, 127, 134), 1.3 if (x % 8, y % 8) in ((1, 3), (2, 2), (3, 1), (5, 5), (6, 6), (7, 7)) else
                                             0.78 if (x % 8, y % 8) in ((2, 3), (3, 2), (6, 5), (7, 6)) else 1), 0.03)
    texture('grip_metal_side', lambda x, y: shade((122, 127, 134), 1.2 if y == 0 else 0.6 if y in (7, 15) else 0.85 if y > 7 else 1), 0.03)
    texture('concrete_wall', lambda x, y: shade(CONCRETE, 0.45 if x in (3, 12) and y in (3, 12) else 1.15 if x in (3, 12) and y in (4, 13) else
                                                0.8 if 15 in (x, y) else 1.08 if 0 in (x, y) else 1), 0.045)

    texture('steel', lambda x, y: STEEL, 0.05)
    texture('steel_plating', lambda x, y: shade(STEEL, 0.78 if 15 in (x, y) else 1.14 if 0 in (x, y) else bolts.get((x, y), 1)), 0.02)
    texture('steel_pillar', lambda x, y: shade(STEEL, 0.62 if x in (5, 10) else 0.85 if 5 < x < 10 else 1.3 if (x in (4, 11)) and y % 8 == 3 else 1.15 if x == 3 else 1) if y % 16 != 15 else shade(STEEL, 0.7), 0.04)
    texture('plain_pillar', lambda x, y: shade(STEEL, 1.15 if x == 3 else 0.8 if x == 12 else 1), 0.02)
    texture('small_metal_pillar', lambda x, y: shade(STEEL, (0.7, 0.9, 1.15, 1.25, 1.05, 0.8)[x % 6] * (0.75 if y % 16 == 15 else 1)), 0.03)
    texture('concrete_pillar', lambda x, y: shade(CONCRETE, (1.1 if x == 2 else 0.8 if x == 13 else 1) * (0.72 if y == 15 else 1.1 if y == 0 else 1)), 0.045)
    texture('steel_scaffold', lambda x, y: shade(STEEL, 1.2 if x == 0 or y == 0 else 0.75 if x == 15 or y == 15 else 1) if x < 2 or y < 2 or x > 13 or y > 13
            else shade(STEEL, 0.9) if x == y or x == 15 - y or x == y + 1 or x == 16 - y else CLEAR, 0.04)

    texture('catwalk', lambda x, y: shade(STEEL, 0.8) if x in (0, 15) or y in (0, 15) else shade(STEEL, 1.15) if y % 4 == 3 else shade(STEEL, 0.95) if x % 2 == 0 else CLEAR, 0.03)
    texture('safety_yellow', lambda x, y: YELLOW)
    texture('window_frame', lambda x, y: DARK)
    texture('reinforced_frame', lambda x, y: (142, 148, 154))

    glint = lambda x, y: (x + y) % 16 in (4, 5, 8) and 2 < x < 13
    texture('factory_window', lambda x, y: (214, 236, 240, 86) if glint(x, y) else (150, 190, 202, 44))
    texture('reinforced_glass', lambda x, y: (104, 112, 118, 210) if x % 4 == 1 and y % 4 == 1 else (116, 124, 130, 150) if x % 4 == 1 or y % 4 == 1 else (176, 204, 204, 62))
    rays = [(7, 8, a) for a in (0.3, 1.3, 2.2, 3.0, 4.0, 5.1)]

    def broken(x, y):
        d, a = math.hypot(x - 7, y - 8), math.atan2(y - 8, x - 7) % math.tau
        hole = 4.2 + 2.2 * math.sin(a * 5 + 1) + 1.2 * math.sin(a * 3)
        crack = any(abs((a - r + math.pi) % math.tau - math.pi) * d < 0.6 for _, _, r in rays)
        return CLEAR if d < hole else (232, 242, 244, 190) if d < hole + 1 or crack else (150, 190, 202, 52)
    texture('broken_window', broken)

    door = lambda half: lambda x, y: (
        shade(DARK, 1.1) if x in (0, 15) or (y == 0 and half == 'top') or (y == 15 and half == 'bottom') else
        ((24, 26, 30) if (x + y) % 8 < 4 else YELLOW) if half == 'bottom' and y in (1, 2, 3) else
        (shade(DARK, 1.3) if x in (3, 12) or y in (4, 10) else (150, 196, 212, 90) if x + y != 15 else (226, 240, 244, 170)) if half == 'top' and 3 <= x <= 12 and 4 <= y <= 10 else
        shade(COLOURS['orange'], 0.78 if y % 8 == 7 else 1.14 if y % 8 == 0 else 1))
    bottom, top = texture('factory_door_bottom', door('bottom'), 0.03), texture('factory_door_top', door('top'), 0.03)
    icon = Image.new('RGBA', (16, 16))
    for i, half in enumerate((top, bottom)):
        icon.paste(half.resize((8, 8), Image.Resampling.NEAREST), (4, i * 8))
    icon.save(ASSETS / 'textures/item/factory_door.png')
    texture('factory_hatch', lambda x, y: shade(DARK, 1.1) if x in (0, 15) or y in (0, 15) else shade(COLOURS['orange'], 1.2 if 5 < x < 10 and 11 < y < 14 else 0.7 if x in (4, 11) else 1), 0.03)
    texture('lamp', lambda x, y: (255, 246, 214) if 3 < x < 12 and 3 < y < 12 else (252, 232, 180))

    texture('hazard_block', lambda x, y: (34, 35, 39) if (x + y) % 8 < 4 else YELLOW, 0.04)
    arrow = ['................', '.......##.......', '......####......', '.....######.....', '....########....', '...####.####....'[:16], '......####......'] + ['......####......'] * 8 + ['................']
    arrow[5] = '...##.####.##...'
    paint = {'#': YELLOW, '.': CLEAR}
    texture('arrow_marking', picture(arrow, paint), 0.07)
    texture('lane_marking', lambda x, y: YELLOW if 6 <= x <= 9 else CLEAR, 0.07)
    texture('hazard_marking', lambda x, y: YELLOW if (x + y) % 8 < 4 else CLEAR, 0.07)

    sign = {
        'power': (YELLOW, ['........', '....##..', '...##...', '..##....', '.#####..', '...##...', '..##....', '..#.....']),
        'fluid': (COLOURS['blue'], ['...#....', '...##...', '..####..', '.######.', '.######.', '.######.', '..####..', '........']),
        'danger': (COLOURS['red'], ['...##...', '...##...', '...##...', '...##...', '...##...', '........', '...##...', '...##...']),
        'items': (COLOURS['green'], ['........', '.######.', '.######.', '........', '.##..##.', '.######.', '.######.', '........']),
    }
    for name, (colour, rows) in sign.items():
        ink = (30, 31, 35) if name == 'power' else (240, 240, 236)
        texture(f'{name}_sign', lambda x, y: ink if 4 <= x < 12 and 4 <= y < 12 and rows[y - 4][x - 4] == '#' else
                ink if (x in (2, 13) and 2 <= y <= 13) or (y in (2, 13) and 2 <= x <= 13) else colour, 0.02)

    texture('industrial_vent', lambda x, y: shade(STEEL, 1.2 if 0 in (x, y) else 0.7 if 15 in (x, y) else 1) if x < 2 or y < 2 or x > 13 or y > 13
            else shade(STEEL, 1.15) if y % 3 == 2 else (34, 36, 41) if y % 3 == 0 else (58, 62, 69), 0.03)
    texture('vent_side', plate(STEEL), 0.04)
    for name, rgb in {'pipe_orange': COLOURS['orange'], 'pipe_gray': (150, 154, 158), 'cable_black': (38, 39, 44), 'cable_red': (160, 50, 44),
                      'cable_blue': (54, 92, 170), 'cable_yellow': (214, 170, 44)}.items():
        texture(name, lambda x, y: rgb, 0.05)
    texture('cargo_crate', lambda x, y: shade(COLOURS['orange'], 1.1 if 0 in (x, y) else 0.8) if (x < 3 or x > 12) and (y < 3 or y > 12) else
            shade(DARK, 1.35) if x < 2 or y < 2 or x > 13 or y > 13 else shade((104, 112, 108), 0.7 if y % 4 == 1 else 1.1 if y % 4 == 2 else 1), 0.03)

    dents = blotches('dents', 4, 4.5)
    hull = lambda x, y: shade((158, 161, 164), (0.66 if x == 15 or y in (7, 15) else 1.1 if x == 0 or y in (0, 8) else 1.3 if x in (2, 13) and y % 8 == 2 else 1)
                              * (1 - 0.42 * dents(x, y) + 0.5 * dents((x + 1) % 16, (y + 1) % 16) * (dents(x, y) < 0.05)))
    texture('dented_hull', hull, 0.04)
    soot, rust = blotches('soot', 7, 8), blotches('rust', 9, 5.5)
    texture('scorched_hull', lambda x, y: mix(shade(hull(x, y), 0.62), (26, 25, 27), 1.25 * soot(x, y)), 0.08)
    texture('rusted_hull', lambda x, y: mix(hull(x, y), (134, 72, 38), 1.5 * rust(x, y)), 0.07)


# ---------------------------------------------------------------- models

def faces(texture, only='north south east west up down', cull=False, **more):
    return {side: {'texture': texture} | ({'cullface': side} if cull else {}) | more for side in only.split()}


def box(x1, y1, z1, x2, y2, z2, texture, only='north south east west up down', angle=None, axis='x', origin=(8, 8, 8), glow=0, **more):
    """`texture` is for all sides, or one for some of them and `*` for the rest."""
    element = {'from': [x1, y1, z1], 'to': [x2, y2, z2]}
    if angle:
        element['rotation'] = {'origin': list(origin), 'axis': axis, 'angle': angle}
    if glow:
        element['light_emission'] = glow
    sides = texture if isinstance(texture, dict) else {'*': texture}
    element['faces'] = {side: {'texture': '#' + sides.get(side, sides.get('*'))} | more for side in only.split()}
    # faces at the edge of the block aren't drawn when something solid is in front of them
    if not angle:
        for side, at_edge in {'west': x1 == 0, 'east': x2 == 16, 'down': y1 == 0, 'up': y2 == 16, 'north': z1 == 0, 'south': z2 == 16}.items():
            if at_edge and side in element['faces']:
                element['faces'][side]['cullface'] = side
    return element


def model(name, elements, textures, parent='minecraft:block/block', translucent=()):
    """The first texture is also that of the particles."""
    textures = {k: v if ':' in v else T + v for k, v in textures.items()}
    content = {'parent': parent, 'textures': {'particle': next(iter(textures.values()))}
               | {k: {'sprite': v, 'force_translucent': True} if k in translucent else v for k, v in textures.items()}}
    if elements:
        content['elements'] = elements
    write(ASSETS / f'models/block/building/{name}.json', content)
    return T + name


def turned(m, x=0, y=0, uvlock=False):
    return {'model': m} | ({'x': x} if x else {}) | ({'y': y % 360} if y % 360 else {}) | ({'uvlock': True} if uvlock and (x or y % 360) else {})


def state(name, variants):
    write(ASSETS / f'blockstates/{name}.json', {'multipart': variants} if isinstance(variants, list) else {'variants': variants})


TOPS = ('brick_foundation', 'stone_brick_foundation', 'tiled_foundation', 'smooth_foundation', 'plated_foundation')  # painted foundations with another top
SIDES = {'north': 0, 'east': 90, 'south': 180, 'west': 270}


def register(name, title, item=None, *in_tags):
    """`item` is the model of the item, if it isn't called like the block."""
    names[name] = title
    icons[name] = item or T + name
    for tag in ('sfactory:building', *in_tags):
        tags.setdefault(tag, []).append(NS + name)


def flat_icon(name, texture):
    return model(name + '_item', None, {'layer0': texture}, 'minecraft:item/generated')


def cube(name, title, textures, *in_tags):
    """`textures` is one for all sides, or those of the top, sides and bottom."""
    if isinstance(textures, str):
        textures = (textures,) * 3
    top, side, bottom = textures
    model(name, None, {'side': side, 'top': top, 'bottom': bottom}, 'minecraft:block/cube_bottom_top')
    state(name, {'': turned(T + name)})
    register(name, title, None, *in_tags)


def slab(name, title, base, textures):
    top, side, bottom = textures
    tex = {'side': side, 'top': top, 'bottom': bottom}
    around = {'texture': '#side', 'uv': [0, 0, 16, 8]}  # the upper half of the side, where the coloured edge is
    element = box(0, 0, 0, 16, 8, 16, {'up': 'top', 'down': 'bottom', '*': 'side'})
    for side_ in SIDES:
        element['faces'][side_] |= around
    model(name, [element], tex)
    model(name + '_top', None, tex, 'minecraft:block/slab_top')
    state(name, {'type=bottom': turned(T + name), 'type=top': turned(T + name + '_top'), 'type=double': turned(T + base)})
    register(name, title, None, 'minecraft:slabs')


def stairs(name, title, textures):
    top, side, bottom = textures
    tex = {'side': side, 'top': top, 'bottom': bottom}
    for part, parent in (('', 'stairs'), ('_inner', 'inner_stairs'), ('_outer', 'outer_stairs')):
        model(name + part, None, tex, 'minecraft:block/' + parent)
    variants = {}
    for facing, y in SIDES.items():
        for half in ('bottom', 'top'):
            for shape in ('straight', 'inner_left', 'inner_right', 'outer_left', 'outer_right'):
                kind, _, hand = shape.partition('_')
                extra = {('bottom', 'left'): 270, ('top', 'right'): 90}.get((half, hand), 0)
                variants[f'facing={facing},half={half},shape={shape}'] = turned(
                    T + name + ('' if kind == 'straight' else '_' + kind), 180 if half == 'top' else 0, y - 90 + extra, True)
    state(name, variants)
    register(name, title, None, 'minecraft:stairs')


SLOPE = 8 * math.sqrt(2)  # half of the way from one corner of a block to the opposite one


def ramp(name, title, textures):
    """The sides are cut off by a texture that is clear above the slope. Its pattern follows the slope."""
    top, side, bottom = textures
    flat = Image.open(ASSETS / f'textures/block/building/{side}.png')
    texture(side + '_ramp', lambda x, y: flat.getpixel((x, y - x)) if y >= x else CLEAR)
    model(name, [
        box(0, 0, 0, 16, 16, 16, {'north': 'side', 'down': 'bottom'}, 'north down'),
        box(0, 0, 0, 16, 16, 16, 'cut', 'west', uv=[0, 0, 16, 16]),
        box(0, 0, 0, 16, 16, 16, 'cut', 'east', uv=[16, 0, 0, 16]),
        box(0, 8, round(8 - SLOPE, 3), 16, 8, round(8 + SLOPE, 3), 'top', 'up', 45, uv=[0, 0, 16, 16]),
    ], {'side': side, 'top': top, 'bottom': bottom, 'cut': side + '_ramp'})
    state(name, {f'facing={f}': turned(T + name, 0, y) for f, y in SIDES.items()})
    register(name, title)


def to_four_sides(name, title, *in_tags, item=None):
    state(name, {f'facing={f}': turned(T + name, 0, y) for f, y in SIDES.items()})
    register(name, title, item, *in_tags)


def beam(name, title, elements, textures):
    model(name, elements, textures)
    state(name, {'axis=y': turned(T + name), 'axis=z': turned(T + name, 90), 'axis=x': turned(T + name, 90, 90)})
    register(name, title)


def fixture(name, title, elements, textures, item=None):
    model(name, elements, textures)
    state(name, {f'facing={f}': turned(T + name, 0, y) for f, y in SIDES.items()} | {'facing=up': turned(T + name, 270), 'facing=down': turned(T + name, 90)})
    register(name, title, item)


def window(name, title, frame):
    glass = model(name + '_glass', [box(0, 0, 0, 16, 16, 16, 'glass')], {'glass': name}, translucent=('glass',))
    parts = [{'apply': turned(glass)}]
    low, high = (-0.2, 1.5), (14.5, 16.2)  # a little out of the glass, or the two would flicker
    at = {'west': (0, low), 'east': (0, high), 'down': (1, low), 'up': (1, high), 'north': (2, low), 'south': (2, high)}
    everything = [box(0, 0, 0, 16, 16, 16, 'glass')]
    for i, a in enumerate(at):
        for b in list(at)[i + 1:]:
            if at[a][0] == at[b][0]:
                continue
            span = [(-0.2, 16.2)] * 3
            for side in (a, b):
                span[at[side][0]] = at[side][1]
            (x1, x2), (y1, y2), (z1, z2) = span
            edge = box(x1, y1, z1, x2, y2, z2, 'frame', uv=[0, 0, 2, 2])
            everything.append(edge)
            parts.append({'when': {a: 'false', b: 'false'}, 'apply': turned(model(f'{frame}_{a}_{b}', [edge], {'frame': frame}))})
    state(name, parts)
    model(name, everything, {'glass': name, 'frame': frame}, translucent=('glass',))
    register(name, title)

    # the pane: a half towards each side, with a strip of frame where it doesn't go on
    half = model(name + '_pane_side', [box(7, 0, 0, 9, 16, 8, 'glass', 'east west')], {'glass': name}, translucent=('glass',))
    post = model(frame + '_post', [box(6.8, 0, 6.8, 9.2, 16, 9.2, 'frame', uv=[0, 0, 2, 2])], {'frame': frame})
    strips = {'up': model(frame + '_top', [box(6.8, 14.5, 0, 9.2, 16, 8, 'frame', uv=[0, 0, 2, 2])], {'frame': frame}),
              'down': model(frame + '_bottom', [box(6.8, 0, 0, 9.2, 1.5, 8, 'frame', uv=[0, 0, 2, 2])], {'frame': frame})}
    parts = []
    for side, y in SIDES.items():
        parts.append({'when': {side: 'true'}, 'apply': turned(half, 0, y)})
        for end, strip in strips.items():
            parts.append({'when': {side: 'true', end: 'false'}, 'apply': turned(strip, 0, y)})
    straight = ({'north', 'south'}, {'east', 'west'})
    others = [{s: str(bool(n >> i & 1)).lower() for i, s in enumerate(SIDES)} for n in range(16)]
    parts.append({'when': {'OR': [c for c in others if {s for s in c if c[s] == 'true'} not in straight]}, 'apply': turned(post)})
    state(name + '_pane', parts)
    sheet = Image.open(ASSETS / f'textures/block/building/{name}.png')
    colour = Image.open(ASSETS / f'textures/block/building/{frame}.png').getpixel((0, 0))
    texture(name + '_icon', lambda x, y: colour if x in (0, 15) or y in (0, 15) else sheet.getpixel((x, y)))
    register(name + '_pane', title + ' Pane', flat_icon(name + '_pane', name + '_icon'))


def draw_blocks():
    families = {f'{c}_foundation': (f'{title(c)} Foundation', ('foundation_top', f'{c}_foundation_side', 'foundation_bottom')) for c in COLOURS}
    families |= {
        'concrete_foundation': ('Concrete Foundation', ('concrete_foundation', 'concrete_foundation_side', 'concrete_foundation')),
        'polished_concrete': ('Polished Concrete', ('polished_concrete',) * 3),
        'asphalt': ('Asphalt', ('asphalt',) * 3),
        'grip_metal': ('Grip Metal', ('grip_metal', 'grip_metal_side', 'foundation_bottom')),
        'dented_hull': ('Dented Hull Plate', ('dented_hull',) * 3),
        'scorched_hull': ('Scorched Hull Plate', ('scorched_hull',) * 3),
        'rusted_hull': ('Rusted Hull Plate', ('rusted_hull',) * 3),
    }
    for name, (text, textures) in families.items():
        painted = [NS + 'painted/foundation'] if name.endswith('_foundation') and name != 'concrete_foundation' else []
        cube(name, text, textures, *painted)
        slab(name + '_slab', text + ' Slab', name, textures)
        stairs(name + '_stairs', text + ' Stairs', textures)
        if 'hull' not in name:
            ramp(name + '_ramp', text + ' Ramp', textures)

    for kind in TOPS:
        for c in COLOURS:
            top = f'{c}_{kind}_top' if kind == 'smooth_foundation' else f'{kind}_top'
            cube(f'{c}_{kind}', f'{title(c)} {kind.replace("_", " ").title()}', (top, f'{c}_foundation_side', 'foundation_bottom'), f'{NS}painted/{kind}')

    for kind in ('brick', 'stone_brick', 'tiled', 'plated'):
        textures = (f'{kind}_foundation_top', 'plain_foundation_side', 'foundation_bottom')
        model(f'{kind}_foundation_slab_double', None, dict(zip(('top', 'side', 'bottom'), textures)), 'minecraft:block/cube_bottom_top')
        slab(f'{kind}_foundation_slab', f'{kind.replace("_", " ").title()} Foundation Slab', f'{kind}_foundation_slab_double', textures)
    for c in COLOURS:
        slab(f'{c}_smooth_foundation_slab', f'{title(c)} Smooth Foundation Slab', f'{c}_smooth_foundation', (f'{c}_smooth_foundation_top', 'plain_foundation_side', 'foundation_bottom'))
        for kind in ('banded_pillar', 'striped_pillar'):
            beam(f'{c}_{kind}', f'{title(c)} {kind.replace("_", " ").title()}', [box(3, 0, 3, 13, 16, 13, {'up': 'end', 'down': 'end', '*': 's'})], {'s': f'{c}_{kind}', 'end': 'steel'})

    for c in COLOURS:
        cube(f'{c}_wall_panel', f'{title(c)} Wall Panel', f'{c}_wall_panel')
        cube(f'{c}_corrugated_steel', f'{title(c)} Corrugated Steel', f'{c}_corrugated_steel')
        for mk in range(1, 6):  # the belt in it is of the Mk. it took over; the plain name is the Mk.3, which the item shows
            model(f'{c}_belt_wall' + ('' if mk == 3 else f'_mk{mk}'), [
                box(0, 0, 0, 3, 16, 16, 'wall'), box(13, 0, 0, 16, 16, 16, 'wall'), box(3, 14, 0, 13, 16, 16, 'wall', 'north south up down'),
                box(3, 0, 0, 13, 4, 16, {'up': 'metal', '*': 'wall'}, 'north south up down'),
                box(5, 4, 0, 11, 4.2, 16, 'belt', 'up', uv=[2.5, 0, 5.5, 8]),
            ], {'wall': f'{c}_wall_panel', 'metal': 'window_frame', 'belt': NS + f'block/conveyor_mk{mk}_top'})
        state(f'{c}_belt_wall', {f'facing={f},mk={mk}': turned(T + f'{c}_belt_wall' + ('' if mk == 3 else f'_mk{mk}'), 0, y)
                                 for f, y in SIDES.items() for mk in range(1, 6)})
        register(f'{c}_belt_wall', f'{title(c)} Belt Wall')
    cube('concrete_wall', 'Concrete Wall', 'concrete_wall')

    beam('steel_girder', 'Steel Girder', [box(2, 0, 2, 14, 16, 4, 's'), box(2, 0, 12, 14, 16, 14, 's'), box(7, 0, 4, 9, 16, 12, 's', 'east west up down')], {'s': 'steel'})
    beam('steel_pillar', 'Steel Pillar', [box(3, 0, 3, 13, 16, 13, {'up': 'end', 'down': 'end', '*': 's'})], {'s': 'steel_pillar', 'end': 'steel'})
    beam('plain_pillar', 'Plain Pillar', [box(3, 0, 3, 13, 16, 13, {'up': 'end', 'down': 'end', '*': 's'})], {'s': 'plain_pillar', 'end': 'steel'})
    beam('concrete_pillar', 'Concrete Pillar', [box(2, 0, 2, 14, 16, 14, 's')], {'s': 'concrete_pillar'})
    posts = [box(x, 0, z, x + 2, 16, z + 2, 's') for x in (2, 12) for z in (2, 12)]
    bars = [box(4, y, 2.2, 12, y + 1.5, 3.8, 's', 'north south up down') for y in (0.5, 7.25, 14)] + [box(4, y, 12.2, 12, y + 1.5, 13.8, 's', 'north south up down') for y in (0.5, 7.25, 14)] \
         + [box(2.2, y, 4, 3.8, y + 1.5, 12, 's', 'east west up down') for y in (3.75, 10.75)] + [box(12.2, y, 4, 13.8, y + 1.5, 12, 's', 'east west up down') for y in (3.75, 10.75)]
    beam('frame_pillar', 'Frame Pillar', posts + bars, {'s': 'steel'})
    beam('small_metal_pillar', 'Small Metal Pillar', [box(5, 0, 5, 11, 16, 11, {'up': 'end', 'down': 'end', '*': 's'})], {'s': 'small_metal_pillar', 'end': 'steel'})
    beam('brick_pillar', 'Brick Pillar', [box(2, 0, 2, 14, 16, 14, 's')], {'s': 'brick_foundation_top'})
    model('girder_brace', [box(6, 6, round(8 - SLOPE, 3), 10, 10, round(8 + SLOPE, 3), 's', angle=-45, uv=[0, 0, 4, 16])], {'s': 'steel'})
    to_four_sides('girder_brace', 'Girder Brace')
    # its insides show through the gaps, so each side also has a face just inside it, turned inwards
    e = 0.01
    model('steel_scaffold', [box(0, 0, 0, 16, 16, 16, 's'),
                             box(0, 0, 16 - e, 16, 16, 16 - e, 's', only='north'), box(0, 0, e, 16, 16, e, 's', only='south'),
                             box(16 - e, 0, 0, 16 - e, 16, 16, 's', only='west'), box(e, 0, 0, e, 16, 16, 's', only='east'),
                             box(0, 16 - e, 0, 16, 16 - e, 16, 's', only='down'), box(0, e, 0, 16, e, 16, 's', only='up')], {'s': 'steel_scaffold'})
    state('steel_scaffold', {'': turned(T + 'steel_scaffold')})
    register('steel_scaffold', 'Steel Scaffold')
    cube('steel_plating', 'Steel Plating', 'steel_plating')

    grate = {'up': 'grate', 'down': 'grate', '*': 's'}
    model('catwalk', [box(0, 14, 0, 16, 16, 16, grate)], {'grate': 'catwalk', 's': 'steel'})
    state('catwalk', {'': turned(T + 'catwalk')})
    register('catwalk', 'Catwalk')
    stringer = lambda x: box(x, 5.5, round(8 - SLOPE, 3), x + 1, 8.5, round(8 + SLOPE, 3), 's', angle=45, uv=[0, 0, 3, 16])
    model('catwalk_stairs', [box(1, 14, 0, 15, 16, 8, grate), box(1, 6, 8, 15, 8, 16, grate), stringer(0), stringer(15)], {'grate': 'catwalk', 's': 'steel'})
    to_four_sides('catwalk_stairs', 'Catwalk Stairs')
    model('railing', [box(0, 14, 0, 16, 16, 1.5, 's'), box(0, 0, 0, 1, 14, 1.5, 's'), box(15, 0, 0, 16, 14, 1.5, 's'),
                      box(1, 7.5, 0.25, 15, 8.5, 1.25, 's'), box(1, 0, 0.25, 15, 2, 1, 's')], {'s': 'safety_yellow'})
    state('railing', [{'when': {side: 'true'}, 'apply': turned(T + 'railing', 0, y)} for side, y in SIDES.items()])
    register('railing', 'Railing')
    model('industrial_ladder', [box(2, 0, 13, 4, 16, 15, 's'), box(12, 0, 13, 14, 16, 15, 's')] +
          [box(4, y, 13.5, 12, y + 1.5, 14.5, 'y') for y in (1.25, 5.25, 9.25, 13.25)], {'s': 'steel', 'y': 'safety_yellow'})
    to_four_sides('industrial_ladder', 'Industrial Ladder', 'minecraft:climbable')

    window('factory_window', 'Factory Window', 'window_frame')
    window('reinforced_glass', 'Reinforced Glass', 'reinforced_frame')
    window('broken_window', 'Broken Window', 'window_frame')

    variants = {}
    moving = model('factory_door_moving', None, {'s': 'window_frame'})
    for half, texture_ in (('lower', 'bottom'), ('upper', 'top')):
        for position, dx in (('closed', 0), ('left', -14), ('right', 14)):
            # thinner than its outline, so that it disappears in a wall
            panel = box(dx, 0, 13.4, dx + 16, 16, 15.6, {'north': 'door', 'south': 'door', '*': 's'}, uv=[0, 0, 16, 16])
            for side in ('east', 'west', 'up', 'down'):
                panel['faces'][side]['uv'] = [0, 0, 2, 16]
            # the top has a window; SlidingDoorRenderer draws the closed ones while the door slides
            model(f'factory_door_{texture_}_{position}', [panel], {'door': f'factory_door_{texture_}', 's': 'window_frame'},
                  translucent=('door',) if texture_ == 'top' else ())
        for facing, y in SIDES.items():
            for hinge in ('left', 'right'):
                for is_open in ('false', 'true'):
                    variants[f'facing={facing},half={half},hinge={hinge},moving=false,open={is_open}'] = turned(
                        f'{T}factory_door_{texture_}_{hinge if is_open == "true" else "closed"}', 0, y)
                    variants[f'facing={facing},half={half},hinge={hinge},moving=true,open={is_open}'] = {'model': moving}
    state('factory_door', variants)
    register('factory_door', 'Factory Door', flat_icon('factory_door', NS + 'item/factory_door'), 'minecraft:doors', 'minecraft:mob_interactable_doors')
    for part in ('bottom', 'top', 'open'):
        model(f'factory_hatch_{part}', None, {'texture': 'factory_hatch'}, f'minecraft:block/template_orientable_trapdoor_{part}')
    state('factory_hatch', {f'facing={f},half={half},open={o}': turned(f'{T}factory_hatch_{"open" if o == "true" else half}',
                                                                     *((180, y + 180) if o == 'true' and half == 'top' else (0, y)))
                            for f, y in SIDES.items() for half in ('bottom', 'top') for o in ('false', 'true')})
    register('factory_hatch', 'Factory Hatch', T + 'factory_hatch_bottom', 'minecraft:trapdoors')

    fixture('ceiling_light', 'Ceiling Light', [box(1, 1, 14, 15, 15, 16, 's'), box(2, 2, 13.7, 14, 14, 14, 'lamp', 'north', glow=15)], {'s': 'window_frame', 'lamp': 'lamp'})
    fixture('wall_light', 'Wall Light', [box(5, 3, 14, 11, 13, 16, 's'), box(6, 4, 11.5, 10, 12, 14, 'lamp', 'north east west up down', glow=15),
                                         box(5.7, 6, 11.2, 10.3, 7, 14, 's'), box(5.7, 9, 11.2, 10.3, 10, 14, 's')], {'s': 'window_frame', 'lamp': 'lamp'})
    tilt = dict(angle=-22.5, origin=(8, 8, 12))
    fixture('floodlight', 'Floodlight', [box(6, 5, 14, 10, 11, 16, 's'), box(7, 7, 11, 9, 9, 14, 's'), box(1, 3, 9, 15, 13, 12, 'shell', **tilt),
                                         box(2, 4, 8.7, 14, 12, 9, 'lamp', 'north', glow=15, **tilt)], {'s': 'window_frame', 'shell': 'safety_yellow', 'lamp': 'lamp'})

    cube('hazard_block', 'Hazard Stripes', 'hazard_block')
    for marking, text in (('arrow_marking', 'Arrow Marking'), ('lane_marking', 'Lane Marking'), ('hazard_marking', 'Hazard Marking')):
        model(marking, [box(0, 0.2, 0, 16, 0.2, 16, 'paint', 'up')], {'paint': marking})
        to_four_sides(marking, text, item=flat_icon(marking, marking))
    for sign, text in (('power', 'Power'), ('fluid', 'Fluid'), ('danger', 'Danger'), ('items', 'Items')):
        fixture(f'{sign}_sign', f'{text} Sign', [box(1, 1, 15, 15, 15, 16, {'north': 'sign', '*': 's'})], {'sign': f'{sign}_sign', 's': 'window_frame'})
    vent = {'side': 'vent_side', 'front': 'industrial_vent'}
    model('industrial_vent', [box(0, 0, 0, 16, 16, 16, {'north': 'front', 'south': 'front', '*': 'side'})], vent)
    to_four_sides('industrial_vent', 'Industrial Vent')
    beam('pipe_bundle', 'Pipe Bundle', [box(1, 0, 1, 7, 16, 7, 'a'), box(9, 0, 1, 15, 16, 7, 'b'), box(1, 0, 9, 7, 16, 15, 'b'), box(9, 0, 9, 15, 16, 15, 'a'),
                                        box(1.5, 6, 1.5, 14.5, 10, 14.5, 's')], {'a': 'pipe_orange', 'b': 'pipe_gray', 's': 'window_frame'})
    beam('cable_bundle', 'Cable Bundle', [box(4, 0, 4, 8, 16, 8, 'a'), box(8, 0, 5, 12, 16, 8, 'b'), box(5, 0, 8, 8, 16, 12, 'c'), box(8, 0, 8, 11, 16, 11, 'd'),
                                          box(4.5, 7, 4.5, 11.5, 9, 11.5, 's')],
         {'a': 'cable_black', 'b': 'cable_red', 'c': 'cable_blue', 'd': 'cable_yellow', 's': 'steel'})
    # their corners: a housing with the bundle going out of two sides; the models lead north and down, up or east
    def ends(lines, side):
        """`lines` are the bundle's (x0, z0, x1, z1, texture) seen from above; these are their short ends out of `side`."""
        def one(x0, z0, x1, z1, t):
            if side == 'down': return box(x0, 0, z0, x1, 2, z1, t)
            if side == 'up': return box(x0, 14, z0, x1, 16, z1, t)
            if side == 'north': return box(x0, z0, 0, x1, z1, 2, t)
            return box(14, z0, x0, 16, z1, x1, t)  # east
        return [one(*line) for line in lines]
    for name, title_, lines, textures in (
            ('pipe_bundle', 'Pipe Bundle', [(1, 1, 7, 7, 'a'), (9, 1, 15, 7, 'b'), (1, 9, 7, 15, 'b'), (9, 9, 15, 15, 'a')],
             {'a': 'pipe_orange', 'b': 'pipe_gray', 's': 'window_frame'}),
            ('cable_bundle', 'Cable Bundle', [(4, 4, 8, 8, 'a'), (8, 5, 12, 8, 'b'), (5, 8, 8, 12, 'c'), (8, 8, 11, 11, 'd')],
             {'a': 'cable_black', 'b': 'cable_red', 'c': 'cable_blue', 'd': 'cable_yellow', 's': 'window_frame'})):
        for turn in ('down', 'up', 'side'):
            model(f'{name}_corner_{turn}', [box(2, 2, 2, 14, 14, 14, 's'), *ends(lines, 'north'), *ends(lines, 'east' if turn == 'side' else turn)], textures)
        state(f'{name}_corner', {f'facing={f},turn={turn}': turned(T + f'{name}_corner_{turn}', 0, y) for f, y in SIDES.items() for turn in ('down', 'up', 'side')})
        register(f'{name}_corner', f'{title_} Corner', T + f'{name}_corner_side')
    cube('cargo_crate', 'Cargo Crate', 'cargo_crate')
    fixture('torn_cables', 'Torn Cables', [
        box(4, 9, 6, 5, 10, 16, 'a'), box(7, 7, 4, 8.5, 8.5, 16, 'b'), box(10, 10, 8, 11, 11, 16, 'c'), box(6, 4, 9, 7, 5, 16, 'd'),
        box(10, 5, 5, 11, 6, 16, 'a', angle=10, axis='y', origin=(10, 5, 16)), box(5, 11, 7, 6, 12, 16, 'c', angle=-12, axis='x', origin=(5, 11, 16)),
        box(8, 11, 8, 9, 12, 16, 'd', angle=-14, axis='y', origin=(8, 11, 16)), box(3, 3, 15, 13, 13, 16, 's')],
        {'a': 'cable_black', 'b': 'cable_red', 'c': 'cable_blue', 'd': 'cable_yellow', 's': 'window_frame'})


def title(colour):
    return colour.replace('_', ' ').title()


# ---------------------------------------------------------------- data

def recipes():
    out = DATA / 'sfactory/recipe/building'
    shutil.rmtree(out, ignore_errors=True)

    def ident(i):
        return i if i[0] == '#' or ':' in i else NS + i

    def shaped(result, count, pattern, name=None, group=None, **key):
        write(out / f'{name or result}.json', {'type': 'minecraft:crafting_shaped', 'category': 'building'} | ({'group': group} if group else {})
              | {'pattern': pattern, 'key': {k: ident(v) for k, v in key.items()}, 'result': {'id': NS + result, 'count': count}})

    def cut(base, *results):
        for result in results:
            result, count = result if isinstance(result, tuple) else (result, 1)
            write(out / f'{result}_from_{base}.json', {'type': 'minecraft:stonecutting', 'ingredient': NS + base, 'result': {'id': NS + result, 'count': count}})

    plate, rod, glass = 'iron_plate', 'iron_rod', '#c:glass_blocks'
    shaped('concrete_foundation', 16, ['CC', 'CC'], C='concrete')
    shaped('orange_foundation', 16, ['PPP', 'CCC'], P=plate, C='concrete')
    shaped('grip_metal', 16, ['PP', 'PP'], P=plate)
    shaped('asphalt', 8, ['###', '#c#', '###'], **{'#': 'concrete_foundation', 'c': '#minecraft:coals'})
    shaped('hazard_block', 8, ['###', 'Y#B', '###'], **{'#': 'concrete_foundation', 'Y': '#c:dyes/yellow', 'B': '#c:dyes/black'})
    shaped('steel_girder', 8, ['L', 'L'], L='steel_beam')
    shaped('steel_plating', 8, ['LL', 'LL'], L='steel_beam')
    shaped('catwalk', 8, ['RPR', 'RPR'], P=plate, R=rod)
    shaped('factory_window', 8, ['PGP', 'GGG', 'PGP'], P=plate, G=glass)
    shaped('reinforced_glass', 8, ['RGR', 'GGG', 'RGR'], R=rod, G=glass)
    shaped('factory_door', 3, ['PP', 'PP', 'PP'], P=plate)
    shaped('factory_hatch', 2, ['PPP', 'PPP'], P=plate)
    shaped('ceiling_light', 8, ['PPP', 'WGW'], P=plate, W='wire', G=glass)
    shaped('cable_bundle', 4, ['C', 'C'], C='cable')
    shaped('scorched_hull', 8, ['###', '#c#', '###'], **{'#': 'dented_hull', 'c': '#minecraft:coals'})

    floors = [f'{c}_foundation' for c in COLOURS] + ['concrete_foundation', 'polished_concrete', 'asphalt', 'grip_metal', 'dented_hull', 'scorched_hull', 'rusted_hull']
    for floor in floors:
        cut(floor, (floor + '_slab', 2), floor + '_stairs', *([floor + '_ramp'] if 'hull' not in floor else []))
    for c, dye in ((c, f'#c:dyes/{c}') for c in COLOURS):
        cut(f'{c}_foundation', f'{c}_wall_panel', f'{c}_corrugated_steel', *(f'{c}_{kind}' for kind in TOPS))
        cut(f'{c}_smooth_foundation', (f'{c}_smooth_foundation_slab', 2))
        for kind in ('brick', 'stone_brick', 'tiled', 'plated'):
            cut(f'{c}_{kind}_foundation', (f'{kind}_foundation_slab', 2))
        shaped(f'{c}_belt_wall', 1, ['#B'], group='belt_wall', **{'#': f'{c}_wall_panel', 'B': 'conveyor_lift'})
        for kind in ('foundation', 'foundation_slab', 'foundation_stairs', 'foundation_ramp', 'wall_panel', 'corrugated_steel', 'belt_wall', *TOPS, 'smooth_foundation_slab', 'banded_pillar', 'striped_pillar'):
            shaped(f'{c}_{kind}', 8, ['###', '#d#', '###'], f'dye/{c}_{kind}', 'dyed_' + kind, **{'#': f'#sfactory:painted/{kind}', 'd': dye})
    cut('concrete_foundation', 'polished_concrete', 'concrete_wall', 'concrete_pillar', 'brick_pillar')
    cut('steel_pillar', 'orange_banded_pillar', 'orange_striped_pillar', 'plain_pillar')
    cut('steel_girder', 'steel_pillar', 'frame_pillar', ('small_metal_pillar', 2), 'girder_brace', 'steel_scaffold')
    cut('catwalk', 'catwalk_stairs', ('railing', 2), ('industrial_ladder', 2))
    for glass_ in ('factory_window', 'reinforced_glass', 'broken_window'):
        cut(glass_, (glass_ + '_pane', 2))
    cut('factory_window', 'broken_window')
    cut('ceiling_light', 'wall_light', 'floodlight')
    cut('hazard_block', ('arrow_marking', 4), ('lane_marking', 4), ('hazard_marking', 4))
    cut('iron_plate', ('power_sign', 2), ('fluid_sign', 2), ('danger_sign', 2), ('items_sign', 2))
    cut('grip_metal', 'industrial_vent', 'cargo_crate', ('pipe_bundle', 2), 'dented_hull', 'rusted_hull')
    cut('cable_bundle', ('torn_cables', 2), 'cable_bundle_corner')
    cut('pipe_bundle', 'pipe_bundle_corner')

    # the recipe book shows them once you have what they are made of
    paths = sorted(p.relative_to(out.parent).with_suffix('').as_posix() for p in out.rglob('*.json'))
    for item in ('iron_plate', 'concrete', 'steel_beam'):
        mine = [p for p in paths if (('steel_girder' in p or 'steel_plating' in p) if item == 'steel_beam' else
                                     any(w in p for w in ('concrete', 'asphalt', 'hazard', 'marking', 'foundation', 'wall_panel', 'corrugated', 'belt_wall')) if item == 'concrete' else
                                     not any(w in p for w in ('steel_girder', 'steel_plating', 'concrete', 'asphalt', 'hazard', 'marking', 'foundation', 'wall_panel', 'corrugated', 'belt_wall')))]
        write(DATA / f'sfactory/advancement/recipes/building_{item}.json', {
            'criteria': {'done': {'trigger': 'minecraft:inventory_changed', 'conditions': {'items': [{'items': NS + item}]}}},
            'parent': 'minecraft:recipes/root', 'rewards': {'recipes': [NS + p for p in mine]}})


def drops():
    for name in names:
        entry = {'type': 'minecraft:item', 'name': NS + name}
        here = lambda **state_: {'type': 'minecraft:match_block', 'blocks': NS + name, 'state': state_}
        pools = [{'rolls': 1, 'entries': [entry], 'condition': {'type': 'minecraft:survives_explosion'}}]
        if name.endswith('_slab'):
            entry['modifier'] = [{'type': 'minecraft:set_count', 'condition': here(type='double'), 'count': 2}, {'type': 'minecraft:explosion_decay'}]
            pools = [{'rolls': 1, 'entries': [entry]}]
        elif name == 'factory_door':
            entry['condition'] = here(half='lower')
        elif name == 'railing':
            pools = [{'rolls': 1, 'entries': [entry], 'condition': here(**{side: 'true'})} for side in SIDES]
        write(DATA / f'sfactory/loot_table/blocks/{name}.json', {'type': 'minecraft:block', 'pools': pools})


def finish():
    for name, item in icons.items():
        write(ASSETS / f'items/{name}.json', {'model': {'type': 'minecraft:model', 'model': item}})
    for c in COLOURS:
        for kind in ('foundation_slab', 'foundation_stairs', 'foundation_ramp', 'wall_panel', 'corrugated_steel', 'belt_wall', 'smooth_foundation_slab', 'banded_pillar', 'striped_pillar'):
            tags.setdefault(f'sfactory:painted/{kind}', []).append(f'{NS}{c}_{kind}')
    for tag, blocks in tags.items():
        space, path = tag.split(':')
        for registry in ('block', 'item'):
            if registry == 'item' and path in ('building', 'climbable', 'mob_interactable_doors') or registry == 'block' and 'painted' in path:
                continue
            write(DATA / f'{space}/tags/{registry}/{path}.json', {'values': blocks})
    lang = ASSETS / 'lang/en_us.json'
    text = json.loads(lang.read_text(encoding='utf8'))
    text |= {f'block.sfactory.{name}': t for name, t in names.items()} | {'itemGroup.sfactory.building': 'SFactory Building Blocks'}
    lang.write_text(json.dumps(text, indent=2, ensure_ascii=False) + '\n', encoding='utf8', newline='\n')


if __name__ == '__main__':
    shutil.rmtree(ASSETS / 'models/block/building', ignore_errors=True)
    shutil.rmtree(ASSETS / 'textures/block/building', ignore_errors=True)
    draw_textures()
    draw_blocks()
    recipes()
    drops()
    finish()
    print(len(names), 'blocks')
