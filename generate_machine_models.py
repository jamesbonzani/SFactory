"""Generates the machine, splitter, merger, conveyor, miner and power pole models, with their textures and blockstates.

Run from the repo root: python generate_machine_models.py   (needs Pillow)

One model covers the whole machine and is drawn by the controller block. Units are pixels: the
controller block is 0..16, and a model may reach from -16 to 32 on each axis (3x3x3 blocks).
The front faces north (z = 0); +x is the left side when you stand in front of the machine.
Textures are drawn at one pixel per unit, the same density as vanilla blocks.
"""
import json
import math
import random
from pathlib import Path

from PIL import Image

ASSETS = Path('src/main/resources/assets/satisfactorycraft')
NS = 'satisfactorycraft:'
TIERS = {
    'basic':      (222, 122, 40),
    'reinforced': (126, 58, 44),
    'steel':      (58, 92, 152),
    'aluminum':   (122, 168, 172),
}
BELTS = {'mk1': (222, 122, 40), 'mk2': (30, 155, 175)}
SIZE = 32  # texture size; model UVs run 0..16 over it


# ---------------------------------------------------------------- textures

def shade(c, f):
    return tuple(max(0, min(255, round(v * f))) for v in c) + (255,)


def panel(name, colour, seam_x, seam_y, noise=0.05, rivets=True):
    """A metal sheet split into plates, lit from the top left."""
    rnd = random.Random(name)
    im = Image.new('RGBA', (SIZE, SIZE))
    for y in range(SIZE):
        for x in range(SIZE):
            px, py = x % seam_x, y % seam_y
            f = 1 + rnd.uniform(-noise, noise)
            if px == seam_x - 1 or py == seam_y - 1:
                f *= 0.62
            elif px == 0 or py == 0:
                f *= 1.16
            elif rivets and px in (2, seam_x - 4) and py in (2, seam_y - 4):
                f *= 1.4
            im.putpixel((x, y), shade(colour, f))
    save(name, im)


def stripes(name, dark, light, period=4):
    im = Image.new('RGBA', (SIZE, SIZE))
    for y in range(SIZE):
        for x in range(SIZE):
            im.putpixel((x, y), shade(light if y % period == 0 else dark, 1 if y % period < 2 else 0.8))
    save(name, im)


def pixels(name, rows, palette):
    """Draw a small picture from text into the top left corner."""
    im = Image.new('RGBA', (SIZE, SIZE), (0, 0, 0, 255))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            im.putpixel((x, y), palette[ch] + (255,))
    save(name, im)


def save(name, im):
    im.save(ASSETS / f'textures/block/{name}.png')


PORT = [
    'ffffffffffffff',
    'fcccccccccccCf',
    'fc##########cf',
    'fc##########cf',
    'fc####cc####cf',
    'fc####cc####cf',
    'fc####cc####cf',
    'fc##cccccc##cf',
    'fc###cccc###cf',
    'fc####cc####cf',
    'fbbbbbbbbbbbbf',
    'fbBbBbBbBbBbbf',
    'fbbbbbbbbbbbbf',
    'ffffffffffffff',
]
WINDOW = [
    'ddddddddddddddddd'[:16],
    'dooooooooooooood',
    'doyyyoyyyyoyyyod',
    'doywyoywwyoywyod',
    'd##############d',
    'dywwwywwwwywwwyd',
    'dowwyowwwwoywwod',
    'd##############d',
    'doywyoywwyoywyod',
    'drooorooooroood' + 'd',
    'drrrrrrrrrrrrrrd',
    'dddddddddddddddd',
]

# Constructor: a status screen with a plate and a progress bar
SCREEN = [
    'dddddddddddd',
    'dkkkkkkkkkkd',
    'dkccckkgggkd',
    'dkccckkkkkkd',
    'dkkkkkggggkd',
    'dddddddddddd',
]
# Assembler: two parts in, one out
ASSEMBLY_SCREEN = [
    'dddddddddddddddd',
    'dkkkkkkkkkkkkkkd',
    'dkcckkkkkkkooood',
    'dkcckkcckgkooood',
    'dkkkkkcckkkooood',
    'dkkkkkkkkkkkkkkd',
    'dddddddddddddddd',
]

# sides where items leave, when facing north
SPLITTER_OUT = ('north', 'east', 'west')
MERGER_OUT = ('north',)


def textures():
    for tier, colour in TIERS.items():
        panel(f'machine_paint_{tier}', colour, 12, 11)
    panel('machine_metal', (72, 76, 84), 8, 8)
    panel('machine_pipe', (112, 116, 124), 32, 4, rivets=False)
    stripes('machine_grille', (30, 32, 36), (96, 100, 108))
    stripes('machine_ceramic', (206, 200, 186), (240, 236, 226), 3)
    stripes('machine_power', (46, 48, 52), (255, 206, 40), 3)
    base = {'f': (52, 55, 61), '#': (16, 17, 20), 'b': (40, 42, 46), 'B': (92, 96, 102)}
    cyan, orange = (52, 196, 224), (240, 130, 36)
    pixels('machine_port_in', PORT, base | {'c': cyan, 'C': cyan})
    # the output arrow points up, like the old frame ports
    flipped = PORT[:4] + PORT[4:10][::-1] + PORT[10:]
    pixels('machine_port_out', flipped, base | {'c': orange, 'C': orange})
    pixels('smelter_window', WINDOW, {'d': (44, 46, 52), '#': (58, 40, 32), 'r': (168, 44, 14),
                                      'o': (232, 92, 20), 'y': (252, 176, 48), 'w': (255, 236, 150)})

    screen = {'d': (44, 46, 52), 'k': (12, 34, 42), 'c': (70, 214, 236), 'g': (120, 240, 150), 'o': (248, 150, 50)}
    pixels('constructor_window', SCREEN, screen)
    pixels('assembler_window', ASSEMBLY_SCREEN, screen)
    for tier, trim in BELTS.items():
        belt_textures(tier, trim)
    junction_top('splitter_top', SPLITTER_OUT)
    junction_top('merger_top', MERGER_OUT)


def belt_pixel(x, y, trim):
    """A straight belt running north (towards y = 0), 8 wide: coloured rails, dark rubber, two chevrons per block."""
    if x < 5 or x >= 11:
        return shade(trim, 1)
    y = int(y) % 8
    if 0 <= y - 1 - int(abs(x - 8)) < 2:
        return shade(trim, 1)
    return (30, 32, 36, 255) if y == 7 else (46, 49, 54, 255)


def corner_pixel(x, y, trim):
    """The same belt coming in from the west and leaving north, turning around the point (4, 4)."""
    if y < 4:
        return belt_pixel(x, y, trim)
    if x < 4:
        return belt_pixel(y, 16 - x, trim)
    if x >= 11 or y >= 11:
        return shade(trim, 1)
    r, turn = math.hypot(x - 4, y - 4), math.atan2(x - 4, y - 4) / (math.pi / 2)
    return (72, 76, 84, 255) if r >= 7 else belt_pixel(4 + r, 12 - 8 * turn, trim)


def belt_textures(tier, trim):
    top, left = (Image.new('RGBA', (SIZE, SIZE)) for _ in range(2))
    for y in range(16):
        for x in range(16):
            top.putpixel((x, y), belt_pixel(x + 0.5, y + 0.5, trim))
            left.putpixel((x, y), corner_pixel(x + 0.5, y + 0.5, trim))
    right = Image.new('RGBA', (SIZE, SIZE))
    right.paste(left.crop((0, 0, 16, 16)).transpose(Image.Transpose.FLIP_LEFT_RIGHT), (0, 0))
    save(f'conveyor_{tier}_top', top)
    save(f'conveyor_{tier}_corner_left_top', left)
    save(f'conveyor_{tier}_corner_right_top', right)


def junction_top(name, outputs):
    """Top of a splitter or merger: an arrow per side, orange out and blue in. North is up."""
    im = Image.new('RGBA', (SIZE, SIZE), (52, 55, 61, 255))
    halves = (1, 2, 3)  # half width of each arrow row, tip first
    for turn, side in enumerate(('north', 'west', 'south', 'east')):
        out = side in outputs
        for i, half in enumerate(halves):
            for x in range(8 - half, 8 + half):
                px, py = x, 2 + i if out else 4 - i
                for _ in range(turn):
                    px, py = py, 15 - px  # quarter turn to the left
                im.putpixel((px, py), ((240, 130, 36) if out else (52, 196, 224)) + (255,))
    for x in range(6, 10):
        for y in range(6, 10):
            im.putpixel((x, y), (150, 154, 162, 255))
    save(name, im)


# ---------------------------------------------------------------- models

FACES = ('north', 'south', 'east', 'west', 'up', 'down')


def box(x0, y0, z0, x1, y1, z1, tex, rotation=None, glow=False, **faces):
    """One cuboid. `tex` covers every face; name a face to override it, or pass None to leave it out."""
    for lo, hi in ((x0, x1), (y0, y1), (z0, z1)):
        assert -16 <= lo < hi <= 32, (x0, y0, z0, x1, y1, z1)
    size = {'north': (x1 - x0, y1 - y0), 'east': (z1 - z0, y1 - y0), 'up': (x1 - x0, z1 - z0)}
    size |= {'south': size['north'], 'west': size['east'], 'down': size['up']}
    out = {}
    for f in FACES:
        t = faces.get(f, tex)
        if t is None:
            continue
        w, h = size[f]
        assert w <= SIZE and h <= SIZE, (f, w, h)
        out[f] = {'uv': [0, 0, w * 16 / SIZE, h * 16 / SIZE], 'texture': '#' + t}
    e = {'from': [x0, y0, z0], 'to': [x1, y1, z1], 'faces': out}
    if rotation:
        e['rotation'] = rotation
    if glow:
        e['light_emission'] = 15
        e['shade'] = False
    return e


def port_in(z=0):
    """Belt port on +x. z is the front of its block."""
    return [box(20, 0, z + 1, 32, 14, z + 15, 'metal', east='port_in'), box(19, 14, z + 2, 31, 16, z + 14, 'paint'),
            box(18, 4, z + 4, 20, 12, z + 12, 'pipe', east=None, west=None)]


def port_out(z=0):
    return [box(-16, 0, z + 1, -4, 14, z + 15, 'metal', west='port_out'), box(-15, 14, z + 2, -3, 16, z + 14, 'paint'),
            box(-4, 4, z + 4, -2, 12, z + 12, 'pipe', east=None, west=None)]


def power():
    """The wire ends at the top centre of the back block."""
    return [box(4, 23, 20, 12, 26, 28, 'power', down=None, up='metal'),
            box(7, 26, 23, 9, 32, 25, 'pipe', down=None),
            box(5, 27, 21, 11, 29, 27, 'ceramic'), box(6, 30, 22, 10, 31, 26, 'ceramic')]


def floor(z0, z1):
    """In two halves because a face can be at most 32 wide."""
    return [box(-15, 0, z0, 8, 3, z1, 'metal', east=None), box(8, 0, z0, 31, 3, z1, 'metal', west=None)]


def smelter():
    return floor(15, 31) + port_in() + port_out() + power() + [
        box(-3, 0, 1, 19, 3, 15, 'metal', south=None),

        # furnace body with corner posts
        box(-2, 3, 4, 18, 21, 28, 'paint', down=None),
        box(-3, 3, 3, 0, 22, 6, 'metal'), box(16, 3, 3, 19, 22, 6, 'metal'),
        box(-3, 3, 26, 0, 22, 29, 'metal'), box(16, 3, 26, 19, 22, 29, 'metal'),

        # glowing window with a frame and a sloped hood
        box(0, 5, 3, 16, 17, 4, 'metal', north='window', glow=True),
        box(-1, 4, 2, 17, 5, 4, 'metal'), box(-1, 17, 2, 17, 18, 4, 'metal'),
        box(-1, 18, 1, 17, 19, 6, 'paint',
            rotation={'origin': [8, 18, 6], 'axis': 'x', 'angle': -22.5}),

        # roof, stepping in
        box(-1, 21, 6, 17, 23, 27, 'metal', down=None),
        box(1, 23, 8, 15, 26, 18, 'paint', down=None),
        box(3, 26, 10, 13, 27, 16, 'grille', down=None),

        # chimney
        box(-13, 3, 19, -5, 17, 28, 'paint', down=None),
        box(-12, 17, 20, -6, 30, 26, 'pipe', down=None), box(-13, 28, 19, -5, 32, 27, 'metal'),
        box(-5, 9, 21, -2, 14, 26, 'pipe', east=None, west=None),

        # cooling unit on the other side
        box(21, 3, 18, 30, 15, 29, 'metal', down=None, east='grille', south='grille'),
        box(22, 15, 19, 29, 17, 28, 'paint', down=None), box(18, 8, 21, 21, 12, 25, 'pipe', east=None, west=None),
    ]


def constructor():
    """A stamping press: open bay at the front, ram coming down from an overhanging head."""
    return floor(15, 31) + port_in() + port_out() + power() + [
        box(-3, 0, 1, 19, 3, 15, 'metal', south=None),

        # housing behind the press
        box(-2, 3, 15, 18, 23, 28, 'paint', down=None, north='grille'),
        box(-3, 3, 26, 0, 22, 29, 'metal'), box(16, 3, 26, 19, 22, 29, 'metal'),
        box(-1, 23, 14, 17, 25, 27, 'metal', down=None),

        # die table with a plate on it
        box(-1, 3, 3, 17, 7, 15, 'metal', north='power', south=None),
        box(3, 7, 4, 13, 9, 14, 'pipe'), box(4, 9, 5, 12, 10, 13, 'ceramic'),

        # ram
        box(3, 13, 4, 13, 16, 14, 'metal', north='power'),
        box(5, 16, 6, 7, 20, 12, 'pipe'), box(9, 16, 6, 11, 20, 12, 'pipe'),

        # head on two posts, with the screen and a hydraulic cylinder on top
        box(-3, 3, 2, 0, 20, 5, 'metal'), box(16, 3, 2, 19, 20, 5, 'metal'),
        box(-3, 20, 1, 19, 28, 15, 'paint'),
        box(2, 21, 0, 14, 27, 1, 'metal', north='window', glow=True),
        box(3, 28, 4, 13, 31, 12, 'pipe', down=None), box(2, 30, 3, 14, 32, 13, 'metal'),

        # hydraulic tank on the input side, crate of finished parts on the output side
        box(21, 3, 18, 30, 21, 29, 'paint', down=None), box(22, 21, 19, 29, 23, 28, 'metal', down=None),
        box(18, 13, 21, 21, 17, 25, 'pipe', east=None, west=None),
        box(-14, 3, 18, -5, 13, 29, 'metal', down=None, west='grille', south='grille'),
        box(-13, 13, 19, -6, 15, 28, 'paint', down=None), box(-5, 6, 21, -2, 10, 25, 'pipe', east=None, west=None),
    ]


def assembler():
    """Two robot arms over a work table, under a canopy. The controller block is in the middle."""
    def arm(x, angle):
        return [box(x - 3, 20, -6, x + 3, 24, 0, 'metal'),
                box(x - 1, 15, -4, x + 1, 22, -2, 'paint',
                    rotation={'origin': [x, 21, -3], 'axis': 'z', 'angle': angle}),
                box(x - 2, 18, -5, x + 2, 20, -1, 'power')]
    return (floor(-15, 8) + floor(8, 31) + port_in(-16) + port_in(16) + port_out() + power() + arm(2, 22.5) + arm(14, -22.5) + [
        # housing at the back, cabinet under the table
        box(-2, 3, 8, 18, 23, 28, 'paint', down=None, north='grille'),
        box(-3, 3, 26, 0, 22, 29, 'metal'), box(16, 3, 26, 19, 22, 29, 'metal'),
        box(-2, 3, -12, 18, 10, 8, 'paint', down=None, south=None),
        box(-3, 10, -13, 19, 12, 8, 'metal', south=None),
        box(1, 3, -13, 15, 10, -12, 'metal', north='power'),

        # the part being put together
        box(5, 12, -6, 11, 13, 0, 'pipe'), box(6, 13, -5, 10, 15, -1, 'ceramic'),

        # canopy on two posts, with the screen on its front edge
        box(-3, 12, -13, 0, 24, -10, 'metal'), box(16, 12, -13, 19, 24, -10, 'metal'),
        box(-3, 24, -14, 19, 30, 10, 'paint'), box(0, 30, -11, 16, 31, 7, 'grille', down=None),
        box(0, 23, -15, 16, 30, -14, 'metal', north='window', glow=True),
        box(-1, 23, 10, 17, 25, 27, 'metal', down=None, north=None),

        # parts bin between the two inputs
        box(20, 3, 2, 30, 11, 14, 'metal', east='grille'), box(21, 11, 3, 29, 13, 13, 'paint', down=None),

        # control desk at the front, tank at the back of the output side
        box(-14, 3, -13, -5, 12, -4, 'metal', down=None),
        box(-15, 12, -14, -4, 14, -3, 'paint', rotation={'origin': [-9, 13, -4], 'axis': 'x', 'angle': -22.5}),
        box(-13, 3, 19, -5, 24, 28, 'pipe', down=None), box(-14, 24, 18, -4, 26, 29, 'metal'),
        box(-5, 14, 21, -2, 18, 25, 'pipe', east=None, west=None),
    ])


def write(path, data):
    (ASSETS / path).write_text(json.dumps(data, indent=2) + '\n', encoding='utf-8', newline='\n')


def machine(name, elements):
    tex = {k: f'{NS}block/machine_{k}' for k in ('metal', 'pipe', 'grille', 'ceramic', 'power', 'port_in', 'port_out')}
    tex |= {'window': f'{NS}block/{name}_window', 'particle': '#paint', 'paint': f'{NS}block/machine_paint_basic'}
    centre = {'rotation': [30, 225, 0], 'translation': [0, -2, 0], 'scale': [0.25, 0.25, 0.25]}
    write(f'models/block/{name}.json', {
        'parent': 'minecraft:block/block', 'ambientocclusion': False, 'textures': tex,
        'display': {'gui': centre,
                    'fixed': {'translation': [0, -2, 0], 'scale': [0.25, 0.25, 0.25]},
                    'ground': {'translation': [0, 1, 0], 'scale': [0.15, 0.15, 0.15]},
                    'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 1, 0], 'scale': [0.18, 0.18, 0.18]},
                    'firstperson_righthand': {'rotation': [0, 45, 0], 'translation': [0, 1, 0], 'scale': [0.2, 0.2, 0.2]}},
        'elements': elements})
    variants = {}
    for tier in TIERS:
        model = f'{NS}block/{name}'
        if tier != 'basic':
            write(f'models/block/{name}_{tier}.json',
                  {'parent': model, 'textures': {'paint': f'{NS}block/machine_paint_{tier}'}})
            model += f'_{tier}'
        for facing, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270)):
            variants[f'facing={facing},tier={tier}'] = {'model': model} | ({'y': y} if y else {})
    write(f'blockstates/{name}.json', {'variants': variants})


def junction(name, outputs):
    """Splitter or merger: one block with a belt port on every side."""
    ports = {side: 'port_out' if side in outputs else 'port_in' for side in ('north', 'south', 'east', 'west')}
    tex = {k: f'{NS}block/machine_{k}' for k in ('metal', 'port_in', 'port_out')}
    tex |= {'top': f'{NS}block/{name}_top', 'paint': f'{NS}block/machine_paint_basic', 'particle': '#metal'}
    write(f'models/block/{name}.json', {'parent': 'minecraft:block/block', 'textures': tex, 'elements': [
        box(1, 0, 1, 15, 14, 15, 'metal', up=None, **ports),
        box(0, 14, 0, 16, 16, 16, 'paint', up='top'),
    ]})


def belt_box(*bounds, z=None, **kw):
    """A box whose top shows the part of the belt texture it lies under. z overrides the texture's z range."""
    e = box(*bounds, 'metal', up='top', **kw)
    x0, _, z0, x1, _, z1 = bounds
    z0, z1 = z or (z0, z1)
    e['faces']['up']['uv'] = [v * 16 / SIZE for v in (x0, z0, x1, z1)]
    return e


def ramp(angle):
    """A straight belt tilted 45 degrees about the block's middle. Its top runs from y = 4 to y = 20."""
    half = 8 * math.sqrt(2)
    tilt = {'origin': [8, 12, 8], 'axis': 'x', 'angle': angle}
    z0, z1 = round(8 - half, 3), round(8 + half, 3)
    return [belt_box(5, 9, z0, 11, 12, z1, z=(0, 16), rotation=tilt),
            belt_box(4, 9, z0, 5, 13, z1, z=(0, 16), rotation=tilt), belt_box(11, 9, z0, 12, 13, z1, z=(0, 16), rotation=tilt)]


def feet(z):
    """Legs under the high end of a ramp, only shown when there is ground to stand on."""
    return [box(5, 0, z, 7, 13, z + 2, 'pipe', up=None), box(9, 0, z, 11, 13, z + 2, 'pipe', up=None)]


def conveyor(tier):
    shapes = {
        '': [belt_box(5, 0, 0, 11, 4, 16), belt_box(4, 0, 0, 5, 5, 16), belt_box(11, 0, 0, 12, 5, 16)],
        # floor, outer rail, inner rail
        '_corner_left': [belt_box(0, 0, 5, 11, 4, 11), belt_box(5, 0, 0, 11, 4, 5),
                         belt_box(0, 0, 11, 12, 5, 12), belt_box(11, 0, 0, 12, 5, 11),
                         belt_box(0, 0, 4, 5, 5, 5), belt_box(4, 0, 0, 5, 5, 4)],
        '_corner_right': [belt_box(5, 0, 5, 16, 4, 11), belt_box(5, 0, 0, 11, 4, 5),
                          belt_box(4, 0, 11, 16, 5, 12), belt_box(4, 0, 0, 5, 5, 11),
                          belt_box(11, 0, 4, 16, 5, 5), belt_box(11, 0, 0, 12, 5, 4)],
        '_ascending': ramp(45),
        '_descending': ramp(-45),
        '_ascending_feet': feet(3),
        '_descending_feet': feet(11),
    }
    parts = []
    for shape, elements in shapes.items():
        corner = shape if 'corner' in shape else ''
        write(f'models/block/conveyor_{tier}{shape}.json', {'parent': 'minecraft:block/block', 'textures': {
            'top': f'{NS}block/conveyor_{tier}{corner}_top', 'metal': f'{NS}block/machine_metal',
            'pipe': f'{NS}block/machine_pipe', 'particle': '#metal'}, 'elements': elements})
        for facing, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270)):
            when = {'facing': facing, 'shape': shape.removesuffix('_feet')[1:] or 'straight|slope_receive'}
            if shape.endswith('_feet'):
                when['feet'] = 'true'
            parts.append({'when': when, 'apply': {'model': f'{NS}block/conveyor_{tier}{shape}'} | ({'y': y} if y else {})})
    write(f'blockstates/conveyor_{tier}.json', {'multipart': parts})


def miner():
    """A drill in an open frame over the node, with the belt port at the front. The wire ends at the top centre."""
    tex = {k: f'{NS}block/machine_{k}' for k in ('metal', 'pipe', 'grille', 'ceramic', 'power', 'port_out')}
    tex |= {'paint': f'{NS}block/machine_paint_basic', 'particle': '#metal'}
    flights = [box(8 - r, y, 10.5 - r, 8 + r, y + 1, 10.5 + r, 'ceramic', rotation={'origin': [8, y, 10.5], 'axis': 'y', 'angle': a})
               for y, r, a in ((1, 1.5, 0), (3, 2.5, 22.5), (5, 3, 45), (7, 3, -22.5))]
    write('models/block/miner_mk1.json', {'parent': 'minecraft:block/block', 'ambientocclusion': False, 'textures': tex, 'elements': [
        # output
        box(1, 0, 0, 15, 14, 5, 'metal', north='port_out', south='grille'), box(0, 13, 0, 16, 15, 6, 'paint'),
        # frame
        box(0, 0, 5, 2, 2, 16, 'metal'), box(14, 0, 5, 16, 2, 16, 'metal'), box(2, 0, 14, 14, 2, 16, 'metal'),
        box(0.5, 2, 13.5, 2.5, 10, 15.5, 'metal'), box(13.5, 2, 13.5, 15.5, 10, 15.5, 'metal'),
        # drill
        box(7, 0, 9.5, 9, 9, 11.5, 'pipe', up=None), *flights,
        # motor
        box(5, 8, 7.5, 11, 9, 13.5, 'metal'), box(0, 9, 5, 16, 10, 16, 'power', north=None), box(1, 10, 5, 15, 14, 15, 'paint', north=None),
        box(3, 11, 15, 13, 13, 16, 'grille'),
        # power port
        box(5, 14, 6, 11, 14.5, 11, 'metal'), box(6, 14.5, 6, 10, 15.25, 10, 'ceramic'), box(7, 15.25, 7, 9, 16, 9, 'metal')]})


def power_pole():
    """Three blocks high. Wires end at the top centre, like on the machines' power ports."""
    parts = {
        'bottom': [box(3, 0, 3, 13, 2, 13, 'metal'), box(5, 2, 5, 11, 5, 11, 'paint'), box(6.5, 5, 6.5, 9.5, 16, 9.5, 'pipe', down=None, up=None)],
        'middle': [box(6.5, 0, 6.5, 9.5, 16, 9.5, 'pipe', down=None, up=None),
                   box(5, 2, 4, 11, 11, 9, 'metal'), box(6, 3, 3, 10, 6, 4, 'power')],
        'top': [box(6.5, 0, 6.5, 9.5, 11, 9.5, 'pipe', down=None, up=None), box(6, 4, 6, 10, 6, 10, 'paint'),
                box(1, 8, 7, 15, 10, 9, 'metal'), box(6, 10, 6, 10, 12, 10, 'metal'),
                box(5.5, 12, 5.5, 10.5, 13, 10.5, 'ceramic'), box(6.5, 13, 6.5, 9.5, 14, 9.5, 'ceramic'),
                box(6, 14, 6, 10, 15, 10, 'ceramic'), box(7, 15, 7, 9, 16, 9, 'metal')]
               + [b for x in (1, 12) for b in (box(x, 10, 6.5, x + 3, 11, 9.5, 'ceramic'), box(x + 0.5, 11, 7, x + 2.5, 12, 9, 'ceramic'),
                                               box(x, 12, 6.5, x + 3, 13, 9.5, 'ceramic'))],
    }
    tex = {k: f'{NS}block/machine_{k}' for k in ('metal', 'pipe', 'ceramic', 'power')}
    tex |= {'paint': f'{NS}block/machine_paint_basic', 'particle': '#metal'}
    whole = []
    for part, lift in (('bottom', -16), ('middle', 0), ('top', 16)):
        write(f'models/block/power_pole_{part}.json', {'parent': 'minecraft:block/block', 'textures': tex, 'elements': parts[part]})
        for e in parts[part]:
            (x0, y0, z0), (x1, y1, z1) = e['from'], e['to']
            whole.append(e | {'from': [x0, y0 + lift, z0], 'to': [x1, y1 + lift, z1]})
    write('models/block/power_pole.json', {'parent': 'minecraft:block/block', 'textures': tex, 'display': {
        'gui': {'rotation': [30, 225, 0], 'scale': [0.36, 0.36, 0.36]},
        'fixed': {'scale': [0.35, 0.35, 0.35]},
        'ground': {'translation': [0, 3, 0], 'scale': [0.2, 0.2, 0.2]},
        'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.25, 0.25, 0.25]},
        'firstperson_righthand': {'rotation': [0, 45, 0], 'scale': [0.3, 0.3, 0.3]}}, 'elements': whole})


if __name__ == '__main__':
    textures()
    machine('smelter', smelter())
    machine('constructor', constructor())
    machine('assembler', assembler())
    junction('splitter', SPLITTER_OUT)
    junction('merger', MERGER_OUT)
    for belt in BELTS:
        conveyor(belt)
    miner()
    power_pole()
