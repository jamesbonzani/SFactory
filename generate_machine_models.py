"""Generates the machine, splitter, merger, conveyor, miner, pipe, generator and power pole models, with their textures and blockstates.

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

ASSETS = Path('src/main/resources/assets/sfactory')
NS = 'sfactory:'
TIERS = {
    'basic':      (222, 122, 40),
    'reinforced': (126, 58, 44),
    'steel':      (58, 92, 152),
    'aluminum':   (122, 168, 172),
}
BELTS = {'mk1': (222, 122, 40), 'mk2': (30, 155, 175), 'mk3': (138, 92, 204)}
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

# Foundry: molten steel pouring into a mould
POUR = [
    'dddddddddddddddd',
    'dooyywwwwwwyyood',
    'd######yy######d',
    'd######yy######d',
    'd##r###ww###r##d',
    'drooyywwwwyyoord',
    'dddddddddddddddd',
]

# Refinery: the levels in the column
COLUMN_SCREEN = [
    'dddddddddddddddd',
    'dkkkkkkkkkkkkkkd',
    'dkcckooooooookkd',
    'dkcckkkkkkkkkkkd',
    'dkcckyyyyykkkkkd',
    'dkcckkkkkkkkkkkd',
    'dkcckgggggggggkd',
    'dkkkkkkkkkkkkkkd',
    'dddddddddddddddd',
]

# Manufacturer: three parts in, a circuit board out
ORDER_SCREEN = [
    'dddddddddddddddddddd',
    'dkkkkkkkkkkkkkkkkkkd',
    'dkcckkkkkkkkgggggkkd',
    'dkkkkckkkkkggkgkggkd',
    'dkcckcckckkkgggggkkd',
    'dkkkkckkkkkggkgkggkd',
    'dkcckkkkkkkkgggggkkd',
    'dkkkkkkkkkkkkkkkkkkd',
    'dddddddddddddddddddd',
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
    for name, picture in (('smelter', WINDOW), ('foundry', POUR)):
        pixels(f'{name}_window', picture, {'d': (44, 46, 52), '#': (58, 40, 32), 'r': (168, 44, 14),
                                           'o': (232, 92, 20), 'y': (252, 176, 48), 'w': (255, 236, 150)})

    screen = {'d': (44, 46, 52), 'k': (12, 34, 42), 'c': (70, 214, 236), 'g': (120, 240, 150), 'o': (248, 150, 50)}
    pixels('constructor_window', SCREEN, screen)
    pixels('assembler_window', ASSEMBLY_SCREEN, screen)
    pixels('manufacturer_window', ORDER_SCREEN, screen)
    pixels('refinery_window', COLUMN_SCREEN, screen | {'y': (176, 92, 196)})
    fluid_textures()
    for tier, trim in BELTS.items():
        belt_textures(tier, trim)
    lift_belt('lift_up', False)
    lift_belt('lift_down', True)
    limestone()
    junction_top('splitter_top', SPLITTER_OUT)
    junction_top('merger_top', MERGER_OUT)
    junction_top('filter_splitter_top', SPLITTER_OUT, (120, 240, 150))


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


def lift_belt(name, down):
    """The strip on the side of a lift, 4 wide: dark rubber with chevrons that point where items go."""
    im = Image.new('RGBA', (SIZE, SIZE))
    for y in range(16):
        for x in range(4):
            im.putpixel((x, 15 - y if down else y), belt_pixel(x + 6.5, y + 0.5, (206, 210, 216)))
    save(name, im)


def limestone():
    """Pale rock in uneven layers."""
    rnd = random.Random('limestone')
    im = Image.new('RGBA', (16, 16))
    layer = [1, 1.04, 0.97, 0.88, 1.03, 1.05, 1, 0.95, 0.87, 1.02, 1.04, 0.98, 0.9, 1.01, 1.05, 0.93]
    for x in range(16):
        shift = round(math.sin(x * math.pi / 8))  # the layers meet at the block's edges
        for y in range(16):
            im.putpixel((x, y), shade((212, 202, 182), layer[(y + shift) % 16] + rnd.uniform(-0.035, 0.035)))
    save('limestone_block', im)


def junction_top(name, outputs, centre=(150, 154, 162)):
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
            im.putpixel((x, y), centre + (255,))
    save(name, im)


def fluid_textures():
    """Pale, because the game gives it the colour of the fluid."""
    rnd = random.Random('fluid')
    im = Image.new('RGBA', (SIZE, SIZE))
    for y in range(SIZE):
        for x in range(SIZE):
            im.putpixel((x, y), shade((225, 225, 225), 1 + rnd.uniform(-0.06, 0.06) + (0.12 if (x + 2 * y) % 11 == 0 else 0)))
    save('pipe_fluid', im)
    # points up: which way a pump or valve lets fluid go
    pixels('flow_arrow', ['mmmmmm', 'mmccmm', 'mccccm', 'cc##cc', 'mmccmm', 'mccccm', 'cc##cc', 'mmmmmm'],
           {'m': (52, 55, 61), '#': (52, 55, 61), 'c': (52, 196, 224)})
    # the same for oils in the world, slowly moving; every wave fits the texture and the loop, so there are no seams
    for name, size, drift in (('oil_still', 16, 0), ('oil_flow', 32, 1)):
        frames = 16
        im = Image.new('RGBA', (size, size * frames))
        for t in range(frames):
            for y in range(size):
                for x in range(size):
                    a, b, c = 2 * math.pi * x / 16, 2 * math.pi * y / 16, 2 * math.pi * t / frames
                    wave = math.sin(a + math.sin(b + c) - c * drift) + math.sin(2 * b - drift * 2 * c + math.cos(a - c))
                    im.putpixel((x, t * size + y), shade((205, 205, 205), 1 + 0.07 * wave + (0.1 if wave > 1.5 else 0)))
        save(name, im)
        write(f'textures/block/{name}.png.mcmeta', {'animation': {'frametime': 5 if drift == 0 else 3}})
    # the Fuel Generator's exhaust slits
    slits = ['dddddddddd', 'd########d', 'dyyyyyyyyd', 'd########d', 'dooooooood', 'd########d', 'dddddddddd']
    metal = {'d': (44, 46, 52), '#': (26, 27, 31)}
    pixels('fuel_generator_slits', slits, metal | {'o': (48, 40, 36), 'y': (54, 44, 38)})
    pixels('fuel_generator_slits_lit', slits, metal | {'o': (240, 130, 36), 'y': (255, 214, 110)})
    glass = Image.new('RGBA', (SIZE, SIZE))
    for i in range(3):
        for x, y in ((3 + i, 5 - i), (9 + i, 10 - i), (2 + i, 11 - i)):
            glass.putpixel((x, y), (226, 240, 244, 255))
    save('fluid_buffer_glass', glass)
    # firebox doors, cold and burning
    door = ['dddddddddd', 'd########d', 'd#oyyyyo#d', 'd#dddddd#d', 'd#oyyyyo#d', 'd#dddddd#d', 'd#rooor##d', 'dddddddddd']
    metal = {'d': (44, 46, 52), '#': (26, 27, 31)}
    pixels('coal_generator_fire', door, metal | {'r': (40, 34, 32), 'o': (48, 40, 36), 'y': (54, 44, 38)})
    pixels('coal_generator_fire_lit', door, metal | {'r': (200, 60, 16), 'o': (240, 112, 24), 'y': (255, 204, 84)})


# ---------------------------------------------------------------- models

FACES = ('north', 'south', 'east', 'west', 'up', 'down')


def box(x0, y0, z0, x1, y1, z1, tex, rotation=None, glow=False, tint=False, **faces):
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
        out[f] = {'uv': [0, 0, w * 16 / SIZE, h * 16 / SIZE], 'texture': '#' + t} | ({'tintindex': 0} if tint else {})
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


def foundry():
    """A crucible on top of a casting furnace; ore and coal go in on the left."""
    return floor(15, 31) + port_in() + port_in(16) + port_out() + power() + [
        box(-3, 0, 1, 19, 3, 15, 'metal', south=None),

        # furnace body with corner posts
        box(-2, 3, 7, 18, 17, 28, 'paint', down=None),
        box(-3, 3, 5, 0, 18, 8, 'metal'), box(16, 3, 5, 19, 18, 8, 'metal'),
        box(-3, 3, 26, 0, 22, 29, 'metal'), box(16, 3, 26, 19, 22, 29, 'metal'),

        # glowing pour behind the casting table, with fresh ingots on it
        box(0, 6, 6, 16, 13, 7, 'metal', north='window', glow=True), box(-1, 13, 4, 17, 15, 7, 'metal'),
        box(-1, 3, 1, 17, 5, 7, 'grille', south=None),
        box(1, 5, 2, 4, 6, 6, 'ceramic'), box(6.5, 5, 2, 9.5, 6, 6, 'ceramic'), box(12, 5, 2, 15, 6, 6, 'ceramic'),

        # crucible, open at the top
        box(1, 17, 7, 15, 26, 19, 'metal', down=None), box(0, 20, 6, 16, 22, 20, 'power'),
        box(0, 26, 6, 16, 28, 8, 'paint'), box(0, 26, 18, 16, 28, 20, 'paint'), box(0, 26, 8, 2, 28, 18, 'paint'), box(14, 26, 8, 16, 28, 18, 'paint'),
        box(2, 26, 8, 14, 27, 18, 'window', glow=True, down=None, north=None, south=None, east=None, west=None),

        # what the wire stands on
        box(-1, 17, 20, 17, 23, 27, 'metal', down=None),

        # hopper above the two inputs, feeding the crucible
        box(21, 16, 4, 30, 18, 28, 'metal'), box(20, 18, 8, 31, 24, 24, 'paint', down=None, up='grille'), box(16, 19, 11, 20, 23, 15, 'pipe', east=None, west=None),

        # chimney
        box(-14, 3, 18, -5, 15, 29, 'paint', down=None),
        box(-13, 15, 20, -7, 30, 26, 'pipe', down=None), box(-14, 28, 19, -6, 32, 27, 'metal'),
        box(-5, 8, 21, -2, 13, 26, 'pipe', east=None, west=None),
    ]


def write(path, data):
    (ASSETS / path).write_text(json.dumps(data, indent=2) + '\n', encoding='utf-8', newline='\n')


def manufacturer():
    """A long hall: three feeders on the left, two towers and a cooling duct on the roof. The controller block is in the middle."""
    def feeder(z):
        return [box(21, 16, z + 3, 30, 22, z + 13, 'paint', down=None, up='grille'), box(18, 16, z + 5, 21, 20, z + 11, 'pipe', east=None, west=None)]
    return (floor(-15, 8) + floor(8, 31) + port_in(-16) + port_in(0) + port_in(16) + port_out() + power() + feeder(-16) + feeder(0) + feeder(16) + [
        # hall, with ribs
        box(-2, 3, -11, 18, 22, 8, 'paint', down=None, south=None), box(-2, 3, 8, 18, 22, 28, 'paint', down=None, north=None),
        box(-3, 3, -13, 0, 24, -10, 'metal'), box(16, 3, -13, 19, 24, -10, 'metal'),
        box(-3, 3, 6, 19, 24, 9, 'metal', down=None),
        box(-3, 3, 26, 0, 24, 29, 'metal'), box(16, 3, 26, 19, 24, 29, 'metal'),

        # front: the screen above a hatch, under an awning
        box(-1, 11, -13, 17, 20, -12, 'metal', north='window', glow=True),
        box(0, 3, -13, 16, 10, -11, 'grille', south=None), box(-1, 10, -14, 17, 11, -11, 'power'),
        box(-3, 22, -14, 19, 24, -10, 'paint'),

        # roof: two towers with collars and a duct between them
        box(-1, 22, -10, 17, 24, 6, 'metal', down=None), box(-1, 22, 9, 17, 24, 27, 'metal', down=None),
        box(0, 24, -8, 7, 31, -1, 'pipe', down=None), box(-1, 27, -9, 8, 29, 0, 'power'),
        box(9, 24, -8, 16, 31, -1, 'pipe', down=None), box(8, 27, -9, 17, 29, 0, 'power'),
        box(2, 24, 1, 14, 28, 17, 'paint', down=None, up='grille'),

        # cabinet and stacked crates on the output side
        box(-14, 3, -13, -4, 18, -3, 'paint', down=None, north='grille'), box(-13, 18, -12, -5, 20, -4, 'metal', down=None),
        box(-4, 8, -10, -2, 12, -6, 'pipe', east=None, west=None),
        box(-14, 3, 18, -5, 11, 29, 'metal', down=None, west='grille', south='grille'), box(-13, 11, 19, -6, 17, 27, 'ceramic', down=None),
    ])


def refinery():
    """A distillation column with a smaller one and a tank beside it. The controller block is in the middle, so the floor is at y = -16."""
    def lower(elements):
        for e in elements:
            for corner in ('from', 'to'):
                e[corner][1] -= 16
        return elements

    def column(x0, z0, x1, z1, top, rings):
        return [box(x0, -13, z0, x1, top, z1, 'pipe', down=None),
                *[box(x0 - 1, y, z0 - 1, x1 + 1, y + 2, z1 + 1, 'paint') for y in rings]]
    return lower(floor(-15, 8) + floor(8, 31) + port_in(-16) + port_out(-16)) + power() + [
        # fluid ports at the back: a housing with a sign, and a pipe end
        box(18, -13, 18, 28, -2, 30, 'metal', south='port_in', down=None), box(28, -13, 19, 30, -3, 29, 'paint'), box(30, -12, 20, 32, -4, 28, 'pipe'),
        box(-12, -13, 18, -2, -2, 30, 'metal', south='port_out', down=None), box(-14, -13, 19, -12, -3, 29, 'paint'), box(-16, -12, 20, -14, -4, 28, 'pipe'),

        # furnace at the back, with what the wire stands on
        box(-2, -13, 14, 18, 8, 29, 'paint', down=None), box(-3, 8, 13, 19, 10, 30, 'metal'), box(-3, -13, 27, 0, 8, 30, 'metal'), box(16, -13, 27, 19, 8, 30, 'metal'),
        box(2, 10, 18, 14, 23, 29, 'metal', down=None, south='grille'),

        # the column, with a flare on top
        *column(2, -8, 14, 4, 18, (-5, 4, 13)), box(4, 18, -6, 12, 21, 2, 'metal', down=None),
        box(6, 21, -4, 10, 30, 0, 'pipe', down=None), box(5, 24, -5, 11, 26, 1, 'power'), box(5, 30, -5, 11, 32, 1, 'metal'),

        # control desk in front
        box(-1, -13, -13, 17, -3, -9, 'metal', down=None), box(0, -12, -14, 16, -3, -13, 'metal', north='window', glow=True, south=None), box(-1, -3, -14, 17, -1, -9, 'power'),

        # a smaller column and a tank, joined by pipes
        *column(-13, 3, -5, 11, 8, (-8, 3)), box(-11, 8, 5, -7, 11, 9, 'metal', down=None),
        box(-10.5, 11, 5.5, -7.5, 14, 8.5, 'pipe', down=None, up=None), box(-10.5, 14, 5.5, 2, 17, 8.5, 'pipe'), box(3, 14, 4, 6, 17, 14, 'pipe'),
        box(2, 14, 5.5, 3, 17, 8.5, 'pipe'),
        box(20, -13, 1, 31, 4, 13, 'paint', down=None), box(21, 4, 2, 30, 6, 12, 'metal', down=None), box(19.5, -5, 0.5, 31.5, -3, 13.5, 'power'),
        box(24, 6, 5.5, 27, 12, 8.5, 'pipe', down=None, up=None), box(14, 9, 5.5, 27, 12, 8.5, 'pipe'), box(11, 9, 4, 14, 12, 14, 'pipe'),
    ]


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


def junction(name, outputs, paint='basic'):
    """Splitter or merger: one block with a belt port on every side."""
    ports = {side: 'port_out' if side in outputs else 'port_in' for side in ('north', 'south', 'east', 'west')}
    tex = {k: f'{NS}block/machine_{k}' for k in ('metal', 'port_in', 'port_out')}
    tex |= {'top': f'{NS}block/{name}_top', 'paint': f'{NS}block/machine_paint_{paint}', 'particle': '#metal'}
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


def lift():
    """One block of a conveyor lift. The bottom and top of a column, and the belts at its ends, are separate parts."""
    def shaft(belt):
        # open on all sides, with the arrows on one: they can be seen from the other side too
        return [box(1, 0, 6, 2, 16, 10, belt, up=None, down=None, north='metal', south='metal'),
                *[box(x, 0, z, x + 2, 16, z + 2, 'metal', up=None, down=None) for x in (0, 14) for z in (0, 14)]]
    parts = {
        'up': shaft('lift_up'), 'down': shaft('lift_down'),
        'top': [box(0, 15, 0, 16, 16, 16, 'paint')],
        'bottom': [box(0, 0, 0, 16, 1, 16, 'metal')],
        # like a belt, as far as the middle; the bar on top has the colour of the ports
        'entry': [box(2, 1, 8, 14, 4, 16, 'metal', up='grille'), box(2, 12, 14, 14, 14, 16, 'port_in')],
        'exit': [box(2, 1, 0, 14, 4, 8, 'metal', up='grille'), box(2, 12, 0, 14, 14, 2, 'port_out')],
    }
    tex = {k: f'{NS}block/machine_{k}' for k in ('metal', 'grille', 'port_in', 'port_out')}
    tex |= {'lift_up': f'{NS}block/lift_up', 'lift_down': f'{NS}block/lift_down', 'paint': f'{NS}block/machine_paint_basic', 'particle': '#metal'}
    when = {'up': {'up': 'true'}, 'down': {'up': 'false'}, 'top': {'top': 'true'}, 'bottom': {'bottom': 'true'},
            'entry': {'OR': [{'up': 'true', 'bottom': 'true'}, {'up': 'false', 'top': 'true'}]},
            'exit': {'OR': [{'up': 'true', 'top': 'true'}, {'up': 'false', 'bottom': 'true'}]}}
    states = []
    for part, elements in parts.items():
        write(f'models/block/conveyor_lift_{part}.json', {'parent': 'minecraft:block/block', 'ambientocclusion': False, 'textures': tex, 'elements': elements})
        for facing, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270)):
            turned = {'OR': [c | {'facing': facing} for c in when[part]['OR']]} if 'OR' in when[part] else when[part] | {'facing': facing}
            states.append({'when': turned, 'apply': {'model': f'{NS}block/conveyor_lift_{part}'} | ({'y': y} if y else {})})
    write('blockstates/conveyor_lift.json', {'multipart': states})
    write('models/block/conveyor_lift.json', {'parent': 'minecraft:block/block', 'ambientocclusion': False, 'textures': tex,
                                              'elements': [e for part, elements in parts.items() if part != 'down' for e in elements]})
    # carries one item up or down; LiftBER draws it through an item model. The item lies at the block's middle
    write('models/block/lift_platform.json', {'textures': tex, 'elements': [
        box(3, 7, 3, 13, 8, 13, 'metal', up='grille'), box(3, 8, 3, 4, 10, 13, 'paint'), box(12, 8, 3, 13, 10, 13, 'paint'),
        box(2, 6, 6, 3, 9, 10, 'metal')]})
    write('items/lift_platform.json', {'model': {'type': 'minecraft:model', 'model': f'{NS}block/lift_platform'}})


def miner(tier, paint):
    """A drill in an open frame over the node, with the belt port at the front. The wire ends at the top centre."""
    tex = {k: f'{NS}block/machine_{k}' for k in ('metal', 'pipe', 'grille', 'ceramic', 'power', 'port_out')}
    tex |= {'paint': f'{NS}block/machine_paint_{paint}', 'particle': '#metal'}
    guards = [box(x, 2.5, 5.5, x + 1, 8.5, 13.5, 'paint') for x in (0, 15)] if tier != 'mk1' else []
    exhausts = [b for x in (1, 11) for b in (box(x + 0.5, 14, 11.5, x + 3.5, 20, 14.5, 'pipe', down=None),
                                             box(x, 18, 11, x + 4, 19, 15, 'power'))] if tier == 'mk3' else []
    flights = [box(8 - r, y, 10.5 - r, 8 + r, y + 1, 10.5 + r, 'ceramic', rotation={'origin': [8, y, 10.5], 'axis': 'y', 'angle': a})
               for y, r, a in ((1, 1.5, 0), (3, 2.5, 22.5), (5, 3, 45), (7, 3, -22.5))]
    variants = {f'facing={facing}': {'model': f'{NS}block/miner_{tier}'} | ({'y': y} if y else {})
                for facing, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}
    write(f'blockstates/miner_{tier}.json', {'variants': variants})
    write(f'models/block/miner_{tier}.json', {'parent': 'minecraft:block/block', 'ambientocclusion': False, 'textures': tex, 'elements': [
        # output
        box(1, 0, 0, 15, 14, 5, 'metal', north='port_out', south='grille'), box(0, 13, 0, 16, 15, 6, 'paint'),
        # frame
        box(0, 0, 5, 2, 2, 16, 'metal'), box(14, 0, 5, 16, 2, 16, 'metal'), box(2, 0, 14, 14, 2, 16, 'metal'),
        box(0.5, 2, 13.5, 2.5, 10, 15.5, 'metal'), box(13.5, 2, 13.5, 15.5, 10, 15.5, 'metal'),
        # drill
        box(7, 0, 9.5, 9, 9, 11.5, 'pipe', up=None), *flights, *guards, *exhausts,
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


# from a model that looks north, y turns to the east
TURNS = {'north': {}, 'east': {'y': 90}, 'south': {'y': 180}, 'west': {'y': 270}, 'up': {'x': 270}, 'down': {'x': 90}}


def pipe_arm():
    """From the block's north side to the middle part: fluid behind four rails, so two joined pipes have a window between them."""
    return [box(4.75, 4.75, 0, 11.25, 11.25, 4, 'fluid', tint=True, north=None, south=None),
            *[box(x, y, 0, x + 1.75, y + 1.75, 3, 'pipe', north=None, south=None) for x in (4, 10.25) for y in (4, 10.25)],
            box(3.5, 3.5, 3, 12.5, 12.5, 4, 'paint')]


def pipe(name, paint):
    tex = {k: f'{NS}block/machine_{k}' for k in ('metal', 'pipe')}
    tex |= {'fluid': f'{NS}block/pipe_fluid', 'paint': f'{NS}block/machine_paint_{paint}', 'particle': '#pipe'}
    centre = [box(4, 4, 4, 12, 12, 12, 'pipe')]
    south = [box(4.75, 4.75, 12, 11.25, 11.25, 16, 'fluid', tint=True, north=None, south=None),
             *[box(x, y, 13, x + 1.75, y + 1.75, 16, 'pipe', north=None) for x in (4, 10.25) for y in (4, 10.25)],
             box(3.5, 3.5, 12, 12.5, 12.5, 13, 'paint')]
    for part, elements in (('centre', centre), ('arm', pipe_arm()), ('inventory', centre + pipe_arm() + south)):
        write(f'models/block/{name}_{part}.json', {'parent': 'minecraft:block/block', 'textures': tex, 'elements': elements})
    write(f'blockstates/{name}.json', {'multipart': [{'apply': {'model': f'{NS}block/{name}_centre'}}] + [
        {'when': {side: 'true'}, 'apply': {'model': f'{NS}block/{name}_arm'} | turn} for side, turn in TURNS.items()]})
    write(f'models/item/{name}.json', {'parent': f'{NS}block/{name}_inventory'})
    write(f'items/{name}.json', {'model': {'type': 'minecraft:model', 'model': f'{NS}item/{name}',
                                           'tints': [{'type': 'minecraft:constant', 'value': 0x1B1E23}]}})


def inline_pipe(name, paint, elements):
    """A pump or valve, with the fluid going north."""
    tex = {k: f'{NS}block/machine_{k}' for k in ('metal', 'pipe', 'grille', 'power', 'ceramic')}
    tex |= {'arrow': f'{NS}block/flow_arrow', 'paint': f'{NS}block/machine_paint_{paint}', 'particle': '#metal'}
    ends = [box(4, 4, z, 12, 12, z + 3, 'pipe') for z in (0, 13)] + [box(3.5, 3.5, z, 12.5, 12.5, z + 1, 'paint') for z in (2, 13)]
    for e in elements:
        for side, turn in (('east', 90), ('west', 270), ('down', 180)):
            if e['faces'].get(side, {}).get('texture') == '#arrow':
                e['faces'][side]['rotation'] = turn
    write(f'models/block/{name}.json', {'parent': 'minecraft:block/block', 'textures': tex, 'elements': ends + elements})
    write(f'blockstates/{name}.json', {'variants': {f'facing={f}': {'model': f'{NS}block/{name}'} | turn for f, turn in TURNS.items()}})


def arrows(x, y):
    """Signs on the four sides of a body that reaches x to the sides and y up and down from the middle."""
    return [box(8 + x, 5, 4, 8 + x + 0.5, 11, 12, 'metal', east='arrow'), box(8 - x - 0.5, 5, 4, 8 - x, 11, 12, 'metal', west='arrow'),
            box(5, 8 + y, 4, 11, 8 + y + 0.5, 12, 'metal', up='arrow'), box(5, 8 - y - 0.5, 4, 11, 8 - y, 12, 'metal', down='arrow')]


def pump(name, paint, stages):
    fins = [box(2.5, 2.5, z, 13.5, 13.5, z + 1, 'power') for z in ((3, 12) if stages == 1 else (3, 7.5, 12))]
    inline_pipe(name, paint, [box(3, 3, 3, 13, 13, 13, 'paint')] + fins + arrows(5.5, 5.5))


def valve():
    """The wheel is on top, or on the side the top turns to."""
    inline_pipe('valve', 'reinforced', [box(4, 4, 3, 12, 12, 13, 'metal')] + arrows(4, 4)[:2] + [
        box(5, 12, 5, 11, 13, 11, 'pipe'), box(7, 13, 7, 9, 14.5, 9, 'pipe'),
        box(3.5, 14, 7, 12.5, 15, 9, 'paint'), box(7, 14, 3.5, 9, 15, 12.5, 'paint'),
        box(3.5, 14, 3.5, 12.5, 15, 4.75, 'paint'), box(3.5, 14, 11.25, 12.5, 15, 12.5, 'paint'),
        box(3.5, 14, 3.5, 4.75, 15, 12.5, 'paint'), box(11.25, 14, 3.5, 12.5, 15, 12.5, 'paint')])


def fluid_buffer(name, paint, bands):
    """A glass tank in a frame. FluidRendering draws the fluid, from y = 2 to 14."""
    tex = {k: f'{NS}block/machine_{k}' for k in ('metal', 'pipe')}
    tex |= {'glass': f'{NS}block/fluid_buffer_glass', 'paint': f'{NS}block/machine_paint_{paint}', 'particle': '#metal'}
    write(f'models/block/{name}.json', {'parent': 'minecraft:block/block', 'ambientocclusion': False, 'textures': tex, 'elements': [
        box(0, 0, 0, 16, 2, 16, 'paint'), box(0, 14, 0, 16, 16, 16, 'paint'), box(4, 15.9, 4, 12, 16, 12, 'metal', down=None),
        *[box(x, 2, z, x + 2, 14, z + 2, 'metal', up=None, down=None) for x in (0, 14) for z in (0, 14)],
        box(1, 2, 1, 15, 14, 15, 'glass', up=None, down=None),
        *[b for y in bands for b in (box(0.5, y, 0.5, 15.5, y + 1, 1.5, 'pipe'), box(0.5, y, 14.5, 15.5, y + 1, 15.5, 'pipe'),
                                     box(0.5, y, 1.5, 1.5, y + 1, 14.5, 'pipe'), box(14.5, y, 1.5, 15.5, y + 1, 14.5, 'pipe'))]]})
    write(f'blockstates/{name}.json', {'variants': {'': {'model': f'{NS}block/{name}'}}})


def water_extractor():
    """A pump on floats, with a suction pipe that reaches into the water below. The wire ends at the top centre."""
    tex = {k: f'{NS}block/machine_{k}' for k in ('metal', 'pipe', 'grille', 'ceramic', 'power')}
    tex |= {'paint': f'{NS}block/machine_paint_steel', 'particle': '#metal'}
    write('models/block/fluid_extractor.json', {'parent': 'minecraft:block/block', 'ambientocclusion': False, 'textures': tex, 'elements': [
        # floats, deck and suction pipe
        box(0, -1, 0, 4, 3, 16, 'power'), box(12, -1, 0, 16, 3, 16, 'power'), box(4, 1, 1, 12, 3, 15, 'grille'),
        box(5.5, -10, 5.5, 10.5, 1, 10.5, 'pipe', up=None), box(4.5, -12, 4.5, 11.5, -9, 11.5, 'grille'),
        # pump body, with an end for a pipe on each side
        box(3, 3, 3, 13, 12, 13, 'paint'), box(2.5, 10, 2.5, 13.5, 11, 13.5, 'metal'),
        *[box(*b, 'pipe') for b in ((4, 4, 0, 12, 12, 3), (4, 4, 13, 12, 12, 16), (0, 4, 4, 3, 12, 12), (13, 4, 4, 16, 12, 12))],
        # motor and power port
        box(4.5, 12, 4.5, 11.5, 14, 11.5, 'grille', up='metal'), box(6, 14, 6, 10, 15, 10, 'ceramic'), box(7, 15, 7, 9, 16, 9, 'metal')]})
    write('blockstates/fluid_extractor.json', {'variants': {'': {'model': f'{NS}block/fluid_extractor'}}})


def packager():
    """Belts go in at the back and come out at the front, pipes join the other sides. A canister stands behind glass on top."""
    tex = {k: f'{NS}block/machine_{k}' for k in ('metal', 'pipe', 'grille', 'ceramic', 'power', 'port_in', 'port_out')}
    tex |= {'paint': f'{NS}block/machine_paint_steel', 'particle': '#metal'}
    write('blockstates/packager.json', {'variants': {f'facing={facing}': {'model': f'{NS}block/packager'} | ({'y': y} if y else {})
                                                     for facing, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}})
    write('models/block/packager.json', {'parent': 'minecraft:block/block', 'ambientocclusion': False, 'textures': tex, 'elements': [
        box(1, 0, 0, 15, 14, 3, 'metal', north='port_out'), box(1, 0, 13, 15, 14, 16, 'metal', south='port_in'),
        box(2, 0, 3, 14, 13, 13, 'paint', north=None, south=None), box(1.5, 10, 3, 14.5, 11, 13, 'power', north=None, south=None),
        *[box(*b, 'pipe') for b in ((0, 4, 4, 2, 12, 12), (14, 4, 4, 16, 12, 12))],
        box(0, 13, 0, 16, 14, 16, 'paint', up='grille'),
        # the filling head on two posts, with the power port on top
        box(2, 14, 7, 4, 15, 9, 'metal', down=None), box(12, 14, 7, 14, 15, 9, 'metal', down=None),
        box(5, 14, 5, 11, 15, 11, 'ceramic', down=None), box(7, 15, 7, 9, 16, 9, 'metal', down=None)]})


def oil_extractor():
    """A derrick on four legs, with a drill that reaches into the node. The wire ends at the top centre."""
    tex = {k: f'{NS}block/machine_{k}' for k in ('metal', 'pipe', 'grille', 'ceramic', 'power')}
    tex |= {'paint': f'{NS}block/machine_paint_reinforced', 'particle': '#metal'}
    write('models/block/oil_extractor.json', {'parent': 'minecraft:block/block', 'ambientocclusion': False, 'textures': tex, 'elements': [
        box(0, 0, 0, 16, 2, 16, 'metal'), box(5, 2, 5, 11, 4, 11, 'power', down=None),
        *[box(x, 2, z, x + 2.5, 13, z + 2.5, 'metal', down=None) for x in (0, 13.5) for z in (0, 13.5)],
        box(3.5, 4, 3.5, 12.5, 12, 12.5, 'paint'),
        *[box(*b, 'pipe') for b in ((4, 4, 0, 12, 12, 3.5), (4, 4, 12.5, 12, 12, 16), (0, 4, 4, 3.5, 12, 12), (12.5, 4, 4, 16, 12, 12))],
        box(0, 12.5, 0, 16, 14, 16, 'paint', up='grille'), box(0, 12, 0, 16, 12.5, 16, 'power'),
        box(5, 14, 5, 11, 15, 11, 'ceramic', down=None), box(7, 15, 7, 9, 16, 9, 'metal', down=None),
        *[box(x, 14, z, x + 3, 16, z + 3, 'pipe', down=None) for x, z in ((1, 1), (12, 12))]]})
    write('blockstates/oil_extractor.json', {'variants': {'': {'model': f'{NS}block/oil_extractor'}}})


def fuel_generator():
    """An engine with glowing exhaust slits and a pipe end on every side. The wire ends at the top centre."""
    tex = {k: f'{NS}block/machine_{k}' for k in ('metal', 'pipe', 'grille', 'ceramic', 'power')}
    tex |= {'paint': f'{NS}block/machine_paint_aluminum', 'particle': '#metal'}
    for lit in ('', '_lit'):
        glow = bool(lit)
        write(f'models/block/fuel_generator{lit}.json', {
            'parent': 'minecraft:block/block', 'ambientocclusion': False, 'textures': tex | {'slits': f'{NS}block/fuel_generator_slits{lit}'}, 'elements': [
                box(0, 0, 0, 16, 3, 16, 'metal'), box(1.5, 3, 1.5, 14.5, 12, 14.5, 'paint', down=None),
                *[box(*b, 'pipe') for b in ((4, 4, 0, 12, 12, 1.5), (4, 4, 14.5, 12, 12, 16), (0, 4, 4, 1.5, 12, 12), (14.5, 4, 4, 16, 12, 12))],
                box(0.5, 11.5, 0.5, 15.5, 12.5, 15.5, 'power'),
                # two banks of cylinders; the exhaust glows between them
                box(1.5, 12.5, 1.5, 6, 15, 14.5, 'grille', down=None), box(10, 12.5, 1.5, 14.5, 15, 14.5, 'grille', down=None),
                box(6, 12.5, 2, 10, 13.5, 14, 'slits', glow=glow, down=None),
                *[box(x, 3, z, x + 2, 9, z + 2, 'slits', glow=glow, down=None) for x in (0.5, 13.5) for z in (0.5, 13.5)],
                box(6, 13.5, 6, 10, 15, 10, 'ceramic', down=None), box(7, 15, 7, 9, 16, 9, 'metal', down=None)]})
    write('blockstates/fuel_generator.json', {'variants': {f'lit={str(bool(lit)).lower()}': {'model': f'{NS}block/fuel_generator{lit}'} for lit in ('', '_lit')}})


def coal_generator():
    """A boiler with a firebox door on every side. The wire ends at the top centre."""
    tex = {k: f'{NS}block/machine_{k}' for k in ('metal', 'pipe', 'grille', 'ceramic', 'power')}
    tex |= {'paint': f'{NS}block/machine_paint_basic', 'particle': '#metal'}
    for lit in ('', '_lit'):
        glow = bool(lit)
        write(f'models/block/coal_generator{lit}.json', {
            'parent': 'minecraft:block/block', 'ambientocclusion': False, 'textures': tex | {'fire': f'{NS}block/coal_generator_fire{lit}'}, 'elements': [
                box(0, 0, 0, 16, 2, 16, 'metal'), box(1, 2, 1, 15, 11, 15, 'paint', down=None),
                *[box(x, 2, z, x + 2, 12, z + 2, 'metal') for x in (0, 14) for z in (0, 14)],
                box(3, 2, 0.5, 13, 10, 1, 'fire', glow=glow, south=None), box(3, 2, 15, 13, 10, 15.5, 'fire', glow=glow, north=None),
                box(0.5, 2, 3, 1, 10, 13, 'fire', glow=glow, east=None), box(15, 2, 3, 15.5, 10, 13, 'fire', glow=glow, west=None),
                box(0.5, 11, 0.5, 15.5, 12, 15.5, 'power'), box(2, 12, 2, 14, 13.5, 14, 'grille', down=None),
                # exhausts in two corners
                *[b for x, z in ((2, 2), (11, 11)) for b in (box(x, 12, z, x + 3, 16, z + 3, 'pipe', down=None), box(x - 0.5, 14, z - 0.5, x + 3.5, 15, z + 3.5, 'metal'))],
                box(6, 13.5, 6, 10, 15, 10, 'ceramic', down=None), box(7, 15, 7, 9, 16, 9, 'metal', down=None)]})
    write('blockstates/coal_generator.json', {'variants': {'lit=false': {'model': f'{NS}block/coal_generator'}, 'lit=true': {'model': f'{NS}block/coal_generator_lit'}}})


if __name__ == '__main__':
    textures()
    machine('smelter', smelter())
    machine('constructor', constructor())
    machine('assembler', assembler())
    machine('foundry', foundry())
    machine('manufacturer', manufacturer())
    machine('refinery', refinery())
    junction('splitter', SPLITTER_OUT)
    junction('merger', MERGER_OUT)
    junction('filter_splitter', SPLITTER_OUT, 'steel')
    for belt in BELTS:
        conveyor(belt)
    lift()
    miner('mk1', 'basic')
    miner('mk2', 'steel')
    miner('mk3', 'reinforced')
    pipe('pipe', 'basic')
    pipe('pipe_mk2', 'steel')
    pump('pump', 'basic', 1)
    pump('pump_mk2', 'steel', 2)
    valve()
    fluid_buffer('fluid_buffer', 'basic', (7.5,))
    fluid_buffer('large_fluid_buffer', 'steel', (4.5, 7.5, 10.5))
    water_extractor()
    coal_generator()
    packager()
    oil_extractor()
    fuel_generator()
    write('blockstates/limestone_block.json', {'variants': {'': {'model': f'{NS}block/limestone_block'}}})
    write('models/block/limestone_block.json', {'parent': 'minecraft:block/cube_all', 'textures': {'all': f'{NS}block/limestone_block'}})
    power_pole()
