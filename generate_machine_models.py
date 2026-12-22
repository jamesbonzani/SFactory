"""Generates the machine, splitter, merger, conveyor, miner, pipe, pole and generator models, with their textures and blockstates.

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
BELTS = {'mk1': (222, 122, 40), 'mk2': (30, 155, 175), 'mk3': (138, 92, 204), 'mk4': (70, 176, 84), 'mk5': (214, 64, 64)}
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
    save(name, picture(rows, palette))


def save(name, im):
    im.save(ASSETS / f'textures/block/{name}.png')


def save_frames(name, frames, ticks, smooth=False):
    """An animated texture. `ticks` is how long each frame stays."""
    im = Image.new('RGBA', (SIZE, SIZE * len(frames)))
    for i, frame in enumerate(frames):
        im.paste(frame, (0, SIZE * i))
    save(name, im)
    write(f'textures/block/{name}.png.mcmeta', {'animation': {'frametime': ticks} | ({'interpolate': True} if smooth else {})})


def picture(rows, palette):
    """A small picture from text in the top left corner."""
    im = Image.new('RGBA', (SIZE, SIZE), (0, 0, 0, 255))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            im.putpixel((x, y), palette[ch] + (255,))
    return im


def fire(name, rows, palette, hot='royw', frames=8):
    """Every glowing pixel flickers between its own colour and the ones next to it, from dark to bright."""
    hot = [c for c in hot if c in palette]
    rnd = random.Random(name)
    flicker = [[''.join(hot[max(0, min(len(hot) - 1, hot.index(c) + rnd.choice((-1, 0, 0, 0, 1))))] if c in hot else c for c in row)
                for row in rows] for _ in range(frames)]
    save_frames(name, [picture(f, palette) for f in flicker], 5, smooth=True)


def busy_screen(name, rows, palette, results='goy', frames=10):
    """What is being made appears from left to right."""
    columns = [x for row in rows for x, c in enumerate(row) if c in results]
    first, last = min(columns), max(columns)
    pictures = []
    for i in range(frames):
        shown = first + (last - first + 1) * min(1, i / (frames - 3))
        pictures.append(picture([''.join('k' if c in results and x >= shown else c for x, c in enumerate(row)) for row in rows], palette))
    save_frames(name, pictures, 6)


def switched_off(palette):
    """The same colours without light behind them."""
    return {k: v if k in 'd#' else tuple(round(10 + c * 0.16) for c in v) for k, v in palette.items()}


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
# a ring that a pipe leaves visible, around an arrow
FLANGE = [
    'cccccccccccc',
    'cffffffffffc',
    'cf########fc',
    'cf###cc###fc',
    'cf###cc###fc',
    'cf###cc###fc',
    'cf#cccccc#fc',
    'cf##cccc##fc',
    'cf###cc###fc',
    'cf########fc',
    'cffffffffffc',
    'cccccccccccc',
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
# Greenhouse: grow lights, pink and white
GROW_LIGHTS = [
    'dddddddddddd',
    'dpwppwppwppd',
    'dppwppwppwpd',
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

# Blender: two parts and water make one
BLEND_SCREEN = [
    'dddddddddddddddd',
    'dkcckkkkkkkkkkkd',
    'dkcckggggkkoookd',
    'dkkkkgbbgkkoookd',
    'dkyykggggkkoookd',
    'dkyykkkkkkkkkkkd',
    'dddddddddddddddd',
]

# Research Bench: one recipe branches into three
RESEARCH_SCREEN = [
    'dddddddddddd',
    'dkkkkkkkgggd',
    'dkkkkkcckkkd',
    'dkccccckkkkd',
    'dkkkkkcooood',
    'dkkkkkkckkkd',
    'dkkkkkkkgggd',
    'dddddddddddd',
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
    panel('machine_paint_alclad', (196, 208, 212), 12, 11)
    dimensional()
    pixels('machine_port_in', PORT, base | {'c': cyan, 'C': cyan})
    # the output arrow points up, like the old frame ports
    flipped = PORT[:4] + PORT[4:10][::-1] + PORT[10:]
    pixels('machine_port_out', flipped, base | {'c': orange, 'C': orange})
    pixels('machine_fluid_in', FLANGE, base | {'c': cyan})
    pixels('machine_fluid_out', FLANGE[:3] + FLANGE[3:9][::-1] + FLANGE[9:], base | {'c': orange})
    glow = {'d': (44, 46, 52), '#': (58, 40, 32), 'r': (168, 44, 14), 'o': (232, 92, 20), 'y': (252, 176, 48), 'w': (255, 236, 150)}
    for name, rows in (('smelter', WINDOW), ('foundry', POUR)):
        fire(f'{name}_window', rows, glow)
        pixels(f'{name}_window_idle', rows, switched_off(glow))

    screen = {'d': (44, 46, 52), 'k': (12, 34, 42), 'c': (70, 214, 236), 'g': (120, 240, 150), 'o': (248, 150, 50)}
    for name, rows, colours in (('constructor', SCREEN, screen), ('block_cutter', SCREEN, screen), ('assembler', ASSEMBLY_SCREEN, screen), ('manufacturer', ORDER_SCREEN, screen),
                                ('refinery', COLUMN_SCREEN, screen | {'y': (176, 92, 196)}), ('blender', BLEND_SCREEN, screen | {'y': (240, 200, 60), 'b': (60, 120, 236)})):
        busy_screen(f'{name}_window', rows, colours)
        pixels(f'{name}_window_idle', rows, switched_off(colours))
    pixels('research_window', RESEARCH_SCREEN, screen)
    lights = {'d': (44, 46, 52), 'p': (236, 96, 206), 'w': (255, 222, 250)}
    pixels('greenhouse_window', GROW_LIGHTS, lights)
    pixels('greenhouse_window_idle', GROW_LIGHTS, switched_off(lights))
    panel('machine_glass', (156, 206, 218), 16, 16, noise=0.02, rivets=False)
    # a small light on buildings without a window
    # also the socket of data connectors and the screen of a display
    for name, colour in (('machine_lamp', (36, 62, 42)), ('machine_lamp_lit', (120, 240, 150)), ('machine_data', (58, 127, 224)), ('machine_screen', (14, 20, 28))):
        save(name, Image.new('RGBA', (SIZE, SIZE), colour + (255,)))
    fluid_textures()
    for tier, trim in BELTS.items():
        belt_textures(tier, trim)
    for tier in BELT_SPEED:
        lift_belt(f'lift_up_{tier}', False, tier)
        lift_belt(f'lift_down_{tier}', True, tier)
    limestone()
    junction_top('splitter_top', SPLITTER_OUT)
    junction_top('merger_top', MERGER_OUT)
    junction_top('filter_splitter_top', SPLITTER_OUT, (120, 240, 150))


def dimensional():
    """What shines through a dimensional block: bright veins in umbrite purple. The gate has holes to look through."""
    dark, mid, light = (58, 22, 96), (143, 60, 208), (226, 186, 255)
    for name, holes in (('dimensional_core', False), ('gate_swirl', True)):
        frames = []
        for t in range(24):
            im, c = Image.new('RGBA', (SIZE, SIZE)), t * math.pi / 12
            for y in range(SIZE):
                for x in range(SIZE):
                    # it repeats after 16 pixels, so that it goes on from one half of a gate to the other
                    a, b = x * math.pi / 8, y * math.pi / 8
                    v = math.sin(a + 1.4 * math.sin(b + c)) + math.sin(2 * b + 1.2 * math.cos(a - c))
                    colour = light if abs(v) < 0.28 else mid if abs(v) < 0.8 else dark
                    if not holes or colour != dark: im.putpixel((x, y), colour + (255,))
            frames.append(im)
        save_frames(name, frames, 3)


def belt_pixel(x, y, trim, rolled=0):
    """A straight belt running north (towards y = 0), 8 wide: coloured rails, dark rubber, two chevrons per block."""
    if x < 5 or x >= 11:
        return shade(trim, 1)
    y = int(y + rolled) % 8
    if 0 <= y - 1 - int(abs(x - 8)) < 2:
        return shade(trim, 1)
    return (30, 32, 36, 255) if y == 7 else (46, 49, 54, 255)


def corner_pixel(x, y, trim, rolled=0):
    """The same belt coming in from the west and leaving north, turning around the point (4, 4)."""
    if y < 4:
        return belt_pixel(x, y, trim, rolled)
    if x < 4:
        return belt_pixel(y, 16 - x, trim, rolled)
    if x >= 11 or y >= 11:
        return shade(trim, 1)
    r, turn = math.hypot(x - 4, y - 4), math.atan2(x - 4, y - 4) / (math.pi / 2)
    return (72, 76, 84, 255) if r >= 7 else belt_pixel(4 + r, 12 - 8 * turn, trim, rolled)


# pixels per tick, as fast as the items in ConveyorBlock.Tier, and the number of ticks after which the pattern repeats
BELT_SPEED = {'mk1': (16 / 20, 10), 'mk2': (16 / 15, 15), 'mk3': (16 / 12, 6), 'mk4': (16 / 10, 5), 'mk5': (16 / 6, 3)}


def belt_textures(tier, trim):
    speed, count = BELT_SPEED[tier]
    tops, lefts, rights = [], [], []
    for tick in range(count):
        top, left, right = (Image.new('RGBA', (SIZE, SIZE)) for _ in range(3))
        for y in range(16):
            for x in range(16):
                top.putpixel((x, y), belt_pixel(x + 0.5, y + 0.5, trim, speed * tick))
                left.putpixel((x, y), corner_pixel(x + 0.5, y + 0.5, trim, speed * tick))
        right.paste(left.crop((0, 0, 16, 16)).transpose(Image.Transpose.FLIP_LEFT_RIGHT), (0, 0))
        tops.append(top), lefts.append(left), rights.append(right)
    save_frames(f'conveyor_{tier}_top', tops, 1)
    save_frames(f'conveyor_{tier}_corner_left_top', lefts, 1)
    save_frames(f'conveyor_{tier}_corner_right_top', rights, 1)


def lift_belt(name, down, tier):
    """The strip on the side of a lift, 4 wide: dark rubber with chevrons that point where items go, as fast as the belt that feeds it."""
    speed, count = BELT_SPEED[tier]
    frames = []
    for tick in range(count):
        im = Image.new('RGBA', (SIZE, SIZE))
        for y in range(16):
            for x in range(4):
                im.putpixel((x, 15 - y if down else y), belt_pixel(x + 6.5, y + 0.5, (206, 210, 216), speed * tick))
        frames.append(im)
    save_frames(name, frames, 1)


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
    fire('fuel_generator_slits_lit', slits, metal | {'o': (240, 130, 36), 'y': (255, 214, 110)})
    glass = Image.new('RGBA', (SIZE, SIZE))
    for i in range(3):
        for x, y in ((3 + i, 5 - i), (9 + i, 10 - i), (2 + i, 11 - i)):
            glass.putpixel((x, y), (226, 240, 244, 255))
    save('fluid_buffer_glass', glass)
    # the Fuel Generator's fan, and what lies in the hoppers
    frames = []
    for tick in range(4):
        im = Image.new('RGBA', (SIZE, SIZE), (52, 55, 61, 255))
        for y in range(16):
            for x in range(18):
                r, turn = math.hypot(x - 8.5, y - 7.5), math.atan2(y - 7.5, x - 8.5) * 5 / math.pi - tick / 2
                if r < 7.6:
                    im.putpixel((x, y), (206, 210, 216, 255) if r < 1.6 else (26, 27, 31, 255) if (turn + r / 6) % 2 < 0.9 else (112, 116, 124, 255))
        frames.append(im)
    save('machine_fan', frames[0])
    save_frames('machine_fan_lit', frames, 1)
    for name, colours in (('coal', ((24, 24, 27), (38, 38, 43), (58, 58, 64))), ('leaves', ((58, 92, 36), (84, 122, 48), (124, 96, 56)))):
        im = Image.new('RGBA', (SIZE, SIZE))
        for y in range(SIZE):
            for x in range(SIZE):
                im.putpixel((x, y), rnd.choice(colours) + (255,))
        save('machine_' + name, im)
    # firebox doors, cold and burning
    door = ['dddddddddd', 'd########d', 'd#oyyyyo#d', 'd#dddddd#d', 'd#oyyyyo#d', 'd#dddddd#d', 'd#rooor##d', 'dddddddddd']
    metal = {'d': (44, 46, 52), '#': (26, 27, 31)}
    pixels('coal_generator_fire', door, metal | {'r': (40, 34, 32), 'o': (48, 40, 36), 'y': (54, 44, 38)})
    fire('coal_generator_fire_lit', door, metal | {'r': (200, 60, 16), 'o': (240, 112, 24), 'y': (255, 204, 84)})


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


def fluid_port(z, tex, out=False):
    """Pipe flange on +x, or on -x if it is an output. z is the front of its block."""
    def at(x0, y0, z0, x1, y1, z1, *a, **kw):
        return box(*((16 - x1, y0, z0, 16 - x0) if out else (x0, y0, z0, x1)), y1, z1, *a, **kw)
    return [at(20, 0, z + 1, 29, 14, z + 15, 'metal'), at(19, 14, z + 2, 30, 16, z + 14, 'paint'),
            at(29, 2, z + 2, 32, 14, z + 14, 'pipe', **{'west' if out else 'east': tex}),
            at(18, 4, z + 4, 20, 12, z + 12, 'pipe', east=None, west=None)]


def lower(elements):
    """One block down, for machines whose controller is in the second layer."""
    for e in elements:
        for corner in ('from', 'to'):
            e[corner][1] -= 16
    return elements


def power():
    """The wire ends at the top centre of the back block."""
    return [box(4, 23, 20, 12, 26, 28, 'power', down=None, up='metal'),
            box(7, 26, 23, 9, 32, 25, 'pipe', down=None),
            box(5, 27, 21, 11, 29, 27, 'ceramic'), box(6, 30, 22, 10, 31, 26, 'ceramic')]


def floor(z0, z1):
    """In two halves because a face can be at most 32 wide. A bit smaller than the ports that stand on it."""
    z0, z1 = z0 + 0.2 * (z0 == -15), z1 - 0.2 * (z1 == 31)
    return [box(-15, 0.2, z0, 8, 3, z1, 'metal', east=None), box(8, 0.2, z0, 31, 3, z1, 'metal', west=None)]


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
        box(-1.2, 18, 1, 17.2, 19, 6, 'paint',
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


def block_cutter():
    """A saw table: a round blade sticking up through the table under a hood, a block on the feed rollers, and the motor housing behind."""
    blade = [box(7.5, 7, 3, 8.5, 19, 15, 'ceramic', rotation={'origin': [8, 13, 9], 'axis': 'x', 'angle': a}) for a in (0, 45)]
    return floor(15, 31) + port_in() + port_out() + power() + blade + [
        box(-3, 0, 1, 19, 3, 15, 'metal', south=None),

        # table on four legs, with a slot for the blade and rollers on both sides
        box(-3, 3, 1, 0, 9, 4, 'metal'), box(16, 3, 1, 19, 9, 4, 'metal'),
        box(-3, 9, 0, 6.5, 11, 15, 'paint'), box(9.5, 9, 0, 19, 11, 15, 'paint'), box(6.5, 9, 0, 9.5, 10, 15, 'metal', up=None),
        box(11, 11, 6, 17, 17, 12, 'pipe'),

        # hood over the blade on an arm from the housing
        box(5, 19, 9, 11, 22, 15, 'paint'), box(7, 22, 11, 9, 24, 16, 'metal'),

        # motor housing behind, with the screen
        box(-2, 3, 15, 18, 23, 28, 'paint', down=None, north='grille'),
        box(-1, 23, 14, 17, 25, 27, 'metal', down=None),
        box(2, 13, 14, 14, 21, 15, 'metal', north='window', glow=True),
        box(-3, 3, 26, 0, 22, 29, 'metal'), box(16, 3, 26, 19, 22, 29, 'metal'),

        # a bin of cut blocks on the output side, a stack of blocks on the input side
        box(-14, 3, 18, -5, 11, 29, 'metal', down=None, west='grille', south='grille'),
        box(21, 3, 18, 30, 15, 29, 'ceramic', down=None),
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


def ram():
    """Comes down by 3 while the Constructor runs, so its rods reach into the head."""
    return [box(3, 13, 4, 13, 16, 14, 'metal', north='power'), box(5, 16, 6, 7, 24, 12, 'pipe'), box(9, 16, 6, 11, 24, 12, 'pipe')]


def forearm(x, angle):
    """Hangs from the shoulder at (x, 21, -3)."""
    e = box(x - 1, 13 - 21 * (x == 0), -4 + 3 * (x == 0), x + 1, 22 - 21 * (x == 0), -2 + 3 * (x == 0), 'ceramic')
    return [e | ({'rotation': {'origin': [x, 21, -3], 'axis': 'z', 'angle': angle}} if angle else {})]


def assembler():
    """Two robot arms over a work table, under a canopy. The controller block is in the middle."""
    def arm(x):
        return [box(x - 3, 20, -6, x + 3, 24, 0, 'metal'), box(x - 2, 18, -5, x + 2, 20, -1, 'power')]
    return (floor(-15, 8) + floor(8, 31) + port_in(-16) + port_in(16) + port_out() + power() + arm(2) + arm(14) + [
        # housing at the back, cabinet under the table
        box(-2, 3, 8, 18, 23, 28, 'paint', down=None, north='grille'),
        box(-3, 3, 26, 0, 22, 29, 'metal'), box(16, 3, 26, 19, 22, 29, 'metal'),
        box(-2, 3, -12, 18, 10, 8, 'paint', down=None, south=None),
        box(-3, 10, -13, 19, 12.2, 8, 'metal', south=None),
        box(1, 3, -13, 15, 10, -12, 'metal', north='power'),

        # the part being put together
        box(5, 12, -6, 11, 13, 0, 'pipe'), box(6, 13, -5, 10, 15, -1, 'ceramic'),

        # canopy on two posts, with the screen on its front edge
        box(-3, 12.2, -13, 0, 24, -10, 'metal'), box(16, 12.2, -13, 19, 24, -10, 'metal'),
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


def collar(x):
    """Slides up and down a tower of the Manufacturer."""
    return box(x, 27, -9, x + 9, 29, 0, 'power')


def manufacturer():
    """A long hall: three feeders on the left, two towers and a cooling duct on the roof. The controller block is in the middle."""
    def feeder(z):
        return [box(21, 16, z + 3, 30, 22, z + 13, 'paint', down=None, up='grille'), box(18, 16, z + 5, 21, 20, z + 11, 'pipe', east=None, west=None)]
    return (floor(-15, 8) + floor(8, 31) + port_in(-16) + port_in(0) + port_in(16) + port_out() + power() + feeder(-16) + feeder(0) + feeder(16) + [
        # hall, with ribs
        box(-2, 3, -11, 18, 22, 8, 'paint', down=None, south=None), box(-2, 3, 8, 18, 22, 28, 'paint', down=None, north=None),
        box(-3, 3, -13, 0, 22, -10, 'metal'), box(16, 3, -13, 19, 22, -10, 'metal'),
        box(-3, 3, 6, 19, 24, 9, 'metal', down=None),
        box(-3, 3, 26, 0, 23.5, 29, 'metal'), box(16, 3, 26, 19, 23.5, 29, 'metal'),

        # front: the screen above a hatch, under an awning
        box(-1, 11, -13.5, 17, 20, -12, 'metal', north='window', glow=True),
        box(0, 3, -13, 16, 10, -11, 'grille', south=None), box(-1, 10, -14, 17, 11, -11, 'power'),
        box(-3, 22, -14, 19, 24, -10, 'paint'),

        # roof: two towers with collars and a duct between them
        box(-1, 22, -10, 17, 24, 6, 'metal', down=None), box(-1, 22, 9, 17, 24, 27, 'metal', down=None),
        box(0, 24, -8, 7, 31, -1, 'pipe', down=None), 
        box(9, 24, -8, 16, 31, -1, 'pipe', down=None), 
        box(2, 24, 1, 14, 28, 17, 'paint', down=None, up='grille'),

        # cabinet and stacked crates on the output side
        box(-14, 3, -13, -4, 18, -3, 'paint', down=None, north='grille'), box(-13, 18, -12, -5, 20, -4, 'metal', down=None),
        box(-4, 8, -10, -2, 12, -6, 'pipe', east=None, west=None),
        box(-14, 3, 18, -5, 11, 29, 'metal', down=None, west='grille', south='grille'), box(-13, 11, 19, -6, 17, 27, 'ceramic', down=None),
    ])


def refinery():
    """A distillation column with a smaller one and a tank beside it. The controller block is in the middle, so the floor is at y = -16."""
    def column(x0, z0, x1, z1, top, rings):
        return [box(x0, -13, z0, x1, top, z1, 'pipe', down=None),
                *[box(x0 - 1, y, z0 - 1, x1 + 1, y + 2, z1 + 1, 'paint') for y in rings]]
    return lower(floor(-15, 8) + floor(8, 31) + port_in(-16) + fluid_port(16, 'fluid_in') + port_out(-16) + fluid_port(16, 'fluid_out', out=True)) + power() + [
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
        box(24, 6, 5.5, 27, 9, 8.5, 'pipe', down=None, up=None), box(14, 9, 5.5, 27, 12, 8.5, 'pipe'), box(11, 9, 4, 14, 12, 14, 'pipe'),
    ]


def greenhouse():
    """Planting beds under a glass roof on posts, with grow lights under the roof and a water tank at the back. The controller block is in the middle."""
    beds = [b for x in (-1, 9) for z0, z1 in ((-12, 9), (9, 29))
            for b in (box(x, -13, z0, x + 8, -9, z1, 'metal', down=None), box(x + 1, -9, z0 + 1, x + 7, -4, z1 - 1, 'leaves', down=None))]
    posts = [box(x, -13, z, x + 1.5, 12, z + 1.5, 'metal', down=None) for x in (-3, 17) for z in (-14, 7.25, 28.5)]
    roof = [b for z0, z1 in ((-14.5, 8), (8, 30.5))
            for b in (box(-3.5, 12, z0, 19, 13.5, z1, 'glass'), box(6.75, 13.5, z0, 8.75, 15, z1, 'metal', down=None))]
    lights = [box(1, 10.5, z0, 15, 11.5, z1, 'metal', down='window', glow=True) for z0, z1 in ((-11, 8), (9, 27))]
    return lower(floor(-15, 8) + floor(8, 31) + port_in(-16) + port_in(0) + fluid_port(16, 'fluid_in') + port_out(-16)) + power() + beds + posts + roof + lights + [
        # water tank and the pipe to the beds
        box(-14, -13, 17, -5, 5, 29, 'paint', down=None), box(-14.5, -2, 16.5, -4.5, 0, 29.5, 'power'), box(-13, 5, 18, -6, 7, 28, 'metal', down=None),
        box(-5, -8, 21, -1, -5, 25, 'pipe', east=None, west=None),
        # what the wire stands on
        box(2, 15, 20, 14, 23, 29, 'metal', down=None, south='grille'),
    ]


def blender():
    """A low housing with a window in front, two mixing drums with their motors on top, and the water pipe at the back.
    The Greenhouse's shape, so the controller block is in the middle."""
    def drum(x0):
        return [box(x0, 6, -7, x0 + 14, 22, 11, 'pipe', down=None), box(x0 + 2, 6, -9, x0 + 12, 22, 13, 'pipe', down=None),
                *[b for y in (9, 17) for b in (box(x0 - 0.5, y, -7.5, x0 + 14.5, y + 2, 11.5, 'power'), box(x0 + 1.5, y, -9.5, x0 + 12.5, y + 2, 13.5, 'power'))],
                box(x0 + 3, 22, -4, x0 + 11, 25, 8, 'metal', down=None), box(x0 + 5, 25, -2, x0 + 9, 28, 6, 'paint', down=None)]
    return lower(floor(-15, 8) + floor(8, 31) + port_in(-16) + port_in(0) + fluid_port(16, 'fluid_in') + port_out(-16)) + power() + drum(-9) + drum(11) + [
        # housing, with the window in front and a walkway around the top
        *[b for x0, x1 in ((-12, 8), (8, 28)) for b in (box(x0, -13, -12, x1, 4, 16, 'paint', down=None), box(x0 - (x0 < 0) * 0.5, 4, -12.5, x1 + (x1 > 16) * 0.5, 6, 16.5, 'metal'))],
        box(-2, -10, -12.6, 18, -1, -12, 'metal', north='window', glow=True, south=None),
        # the water pipe from the back into the housing
        box(-12, -13, 18, 8, -5, 28, 'metal', down=None), box(8, -13, 18, 28, -5, 28, 'metal', down=None), box(-6, -9, 16, -2, -5, 18, 'pipe', north=None, south=None),
        box(18, -5, 20, 26, 8, 26, 'pipe', down=None), box(17, 8, 19, 27, 10, 27, 'power'),
        # what the wire stands on
        box(2, 15, 20, 14, 23, 29, 'metal', down=None, south='grille'),
    ]


def biomass_burner(glow):
    """A stove with a hopper full of leaves above the input, two blocks wide."""
    return port_in() + power() + [
        box(1, 0.2, 15, 31, 3, 30.8, 'metal'), box(0, 0, 1, 19, 3, 15, 'metal', south=None),
        # firebox with corner posts, door and ash drawer
        box(1, 3, 3, 18, 21, 30, 'paint', down=None),
        *[box(x, 3, z, x + 3, 21, z + 3, 'metal', down=None) for x in (0, 16) for z in (2, 28)],
        box(3, 13, 1.5, 15, 15, 3, 'metal'), box(4, 5, 2, 14, 13, 3, 'metal', north='fire', glow=glow), box(4, 3, 1.5, 14, 4.5, 3, 'grille'),
        box(5, 16, 2.5, 13, 19, 3, 'grille'),
        box(-0.5, 21, 1.5, 19.5, 23, 31.5, 'metal'),
        # hopper
        box(20, 16, 3, 31, 24, 17, 'paint', down=None, up='leaves'), box(17.5, 16, 7, 20, 20, 13, 'pipe', west=None, east=None),
        box(19.6, 24, 2.5, 31.5, 25.5, 4.5, 'power'), box(19.6, 24, 15.5, 31.5, 25.5, 17.5, 'power'),
        box(19.6, 24, 4.5, 21.6, 25.5, 15.5, 'power'), box(29.5, 24, 4.5, 31.5, 25.5, 15.5, 'power'),
        # chimney
        box(21, 3, 19, 30, 14, 29, 'paint', down=None), box(22, 14, 20, 29, 30, 28, 'pipe', down=None),
        box(21, 18, 19, 30, 20, 29, 'metal'), box(21, 29, 19, 30, 32, 29, 'metal'), box(18, 6, 21, 21, 12, 27, 'pipe', west=None, east=None),
    ]


def coal_generator(glow):
    """A boiler lying on its side, with a coal bunker between the inputs, and a turbine and a chimney on the other side."""
    return floor(-15, 8) + floor(8, 31) + port_in(-16) + fluid_port(16, 'fluid_in') + power() + [
        # boiler, eight-sided, with bands and saddles
        box(-2, 8, -11, 18, 19, 20, 'paint'), box(1, 5, -10.8, 15, 22, 19.8, 'paint'),
        *[b for z in (-7, 3, 13) for b in (box(-2.5, 7.5, z, 18.5, 19.5, z + 2, 'power'), box(0.5, 4.5, z + 0.3, 15.5, 22.5, z + 1.7, 'power'))],
        *[box(-1, 3, z, 17, 6, z + 4, 'metal', down=None) for z in (-8, 12)],
        # firebox
        box(1, 3, -13, 15, 16, -11, 'metal'), box(3, 5, -13.5, 13, 13, -13, 'metal', north='fire', glow=glow), box(2, 14, -14, 14, 15, -13, 'metal'),
        # steam dome, and what the wire stands on
        box(4, 22, -5, 12, 26, 3, 'pipe', down=None), box(5, 26, -4, 11, 28, 2, 'metal', down=None),
        box(1, 3, 20, 15, 23, 30, 'metal', down=None, south='grille'),
        # coal bunker
        box(20, 3, 1, 31, 15, 15, 'metal', down=None, east='grille'), box(20, 15, 0, 31, 22, 14.5, 'paint', up='coal'),
        box(19.5, 22, -0.5, 31.5, 23.5, 1.5, 'power'), box(19.5, 22, 13, 31.5, 23.5, 15, 'power'),
        box(19.5, 22, 1.5, 21.5, 23.5, 13, 'power'), box(29.5, 22, 1.5, 31.5, 23.5, 13, 'power'),
        box(18, 10, 4, 20, 16, 11, 'pipe', east=None, west=None), box(22, 16, -10, 28, 19, 0, 'pipe', down=None, south=None),
        # turbine
        box(-14, 3, -13, -5, 13, 11, 'metal', down=None, west='grille'), box(-13, 13, -12, -6, 15, 10, 'paint', down=None),
        box(-11.5, 15, -4, -7.5, 18, 0, 'pipe', down=None, up=None), box(-11.5, 18, -4, 1, 21, 0, 'pipe'),
        # chimney
        box(-15, 3, 15, -5, 16, 29, 'paint', down=None), box(-14, 16, 17, -6, 30, 27, 'pipe', down=None),
        box(-15, 20, 16, -5, 22, 28, 'metal'), box(-15, 29, 16, -5, 32, 28, 'metal'), box(-5, 9, 15.5, -2, 15, 19.5, 'pipe', east=None, west=None),
    ]


def fuel_generator(glow):
    """A big engine: a fan in front, exhausts glowing between two banks of cylinders, and two stacks at the back."""
    def stack(x):
        return [box(x, -13, 17, x + 10, 12, 29, 'paint', down=None), box(x + 1, 12, 18, x + 9, 29, 28, 'pipe', down=None),
                box(x, 17, 17, x + 10, 19, 29, 'power'), box(x, 28, 17, x + 10, 32, 29, 'metal')]
    return lower(floor(-15, 8) + floor(8, 31) + fluid_port(0, 'fluid_in')) + power() + stack(-15) + stack(21) + [
        # engine block and fan
        box(-4, -13, -10, 18, 0, 14, 'paint', down=None), box(-4.5, -4, -10.5, 18.5, -2, 14, 'power', south=None),
        box(-3, -13, -13, 17, 5, -10, 'metal', down=None), box(-2, -12, -13.5, 16, 4, -13, 'metal', north='fan'),
        # cylinders, and the exhaust between them
        *[b for x in (-3, 12) for z in (-9, -1, 7) for b in (box(x, 0, z, x + 5, 7, z + 6, 'metal', down=None, east='grille', west='grille'), box(x + 1, 7, z + 1, x + 4, 9, z + 5, 'ceramic', down=None))],
        *[box(2, 0, z, 12, 3, z + 7, 'slits', glow=glow, down=None) for z in (-9, -1, 7)], box(4, 3, -9, 10, 5, 14, 'pipe', south=None),
        # side tank and control box
        box(-14, -13, -13, -5, -1, 3, 'metal', down=None, west='grille'), box(-13, -1, -12, -6, 1, 2, 'paint', down=None),
        box(20, -13, -13, 30, 0, -2, 'metal', down=None, north='grille', east='grille'), box(21, 0, -12, 29, 2, -3, 'paint', down=None),
        # dynamo at the back, with what the wire stands on
        box(-3, -13, 14, 19, 10, 30, 'metal', down=None, south='grille'), box(-4, 10, 13.5, 20, 12, 30.5, 'power'),
        box(2, 12, 18, 14, 23, 29, 'metal', down=None, south='grille'),
        *[box(x, -2, 20, x + 2, 6, 27, 'pipe', east=None, west=None) for x in (-5, 19)],
    ]


def power_storage(glow):
    """Four battery cells with yellow bands, and a charge light on the front of each front cell."""
    cells = [b for x in (1.5, 17.5) for z in (1.5, 17.5) for b in (
        box(x, 3, z, x + 13, 21, z + 13, 'paint', down=None),
        *[box(x - 0.5, y, z - 0.5, x + 13.5, y + 2, z + 13.5, 'power', down=None, up=None) for y in (7, 15)],
        box(x - 0.5, 21, z - 0.5, x + 13.5, 23, z + 13.5, 'metal', down=None))]
    lights = [box(x + 4, 10, 0.8, x + 9, 14, 1, 'lamp', glow=glow, south=None) for x in (1.5, 17.5)]
    return power() + cells + lights + [
        box(0.2, 0.2, 0.2, 31.8, 3, 31.8, 'metal'),
        # the bus between the cells
        box(14.5, 6, 6, 17.5, 9, 26, 'pipe', down=None), box(6, 6, 14.5, 26, 9, 17.5, 'pipe', down=None),
    ]


def generator(name, paint, build, **lit):
    """Has one tier, but looks different when it burns. `lit` are the textures that change."""
    machine(name, build(False), paint, {k: f'{NS}block/{v}' for k, v in lit.items()})
    write(f'models/block/{name}_lit.json', {'parent': f'{NS}block/{name}', 'textures': {k: f'{NS}block/{v}_lit' for k, v in lit.items()}, 'elements': build(True)})
    write(f'blockstates/{name}.json', {'variants': {
        f'facing={facing},lit={str(bool(on)).lower()}': {'model': f'{NS}block/{name}{on}'} | ({'y': y} if y else {})
        for on in ('', '_lit') for facing, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}})


def machine_textures(name, elements, paint=None, extra=None):
    tex = {k: f'{NS}block/machine_{k}' for k in ('metal', 'pipe', 'grille', 'ceramic', 'power', 'port_in', 'port_out', 'fluid_in', 'fluid_out', 'fan', 'coal', 'leaves', 'glass')}
    tex = {k: v for k, v in tex.items() if any(f['texture'] == '#' + k for e in elements for f in e['faces'].values())}
    tex |= extra or {'window': f'{NS}block/{name}_window'}
    return tex | {'particle': '#paint', 'paint': f'{NS}block/machine_paint_{paint or 'basic'}'}


VOXELS = {}


def voxels(elements):
    """What the model fills, in cubes of 4 pixels: for each of the 27 blocks around the controller (x, then y, then z, from -1 to 1),
    a 64-bit mask of its cubes (x + 4y + 16z). A cube counts when an element holds its centre, or for flat elements (roofs, floors)
    when it holds the centre seen from above and passes through the cube; rotations are ignored."""
    cells = [0] * 27
    for e in elements:
        (x0, y0, z0), (x1, y1, z1) = e['from'], e['to']
        flat = y1 - y0 < 4
        for vx in range(12):
            for vy in range(12):
                for vz in range(12):
                    cy = vy * 4 - 14
                    if x0 <= vx * 4 - 14 <= x1 and z0 <= vz * 4 - 14 <= z1 and (y0 <= cy <= y1 or flat and y0 < cy + 2 and cy - 2 < y1):
                        cells[vx // 4 * 9 + vy // 4 * 3 + vz // 4] |= 1 << (vx % 4 + 4 * (vy % 4) + 16 * (vz % 4))
    return cells


def write_voxels():
    rows = ',\n'.join(f'            Map.entry("{name}", new long[]{{{", ".join(f"0x{c:x}L" for c in cells)}}})' for name, cells in VOXELS.items())
    Path('src/main/java/com/kingcast25/sfactory/block/multiblock/MachineVoxels.java').write_text(f'''package com.kingcast25.sfactory.block.multiblock;

import java.util.Map;

/** Made by generate_machine_models.py: what each machine's model fills. See {{@link MachineShapes}}. */
final class MachineVoxels {{
    static final Map<String, long[]> CELLS = Map.ofEntries(
{rows});
}}
''', encoding='utf-8', newline='\n')


def machine(name, elements, paint=None, extra=None, moving=()):
    """With a `paint` it has only that one, otherwise one for each tier and a dark window while it stands still.
    The `moving` elements are left out of the model of a running machine, because MovingPartsRenderer draws those."""
    whole = elements + [*moving]
    VOXELS[name] = voxels(whole)
    tex = machine_textures(name, whole, paint, extra)
    centre = {'rotation': [30, 225, 0], 'translation': [0, -2, 0], 'scale': [0.25, 0.25, 0.25]}
    write(f'models/block/{name}.json', {
        'parent': 'minecraft:block/block', 'ambientocclusion': False, 'textures': tex,
        'display': {'gui': centre,
                    'fixed': {'translation': [0, -2, 0], 'scale': [0.25, 0.25, 0.25]},
                    'ground': {'translation': [0, 1, 0], 'scale': [0.15, 0.15, 0.15]},
                    'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 1, 0], 'scale': [0.18, 0.18, 0.18]},
                    'firstperson_righthand': {'rotation': [0, 45, 0], 'translation': [0, 1, 0], 'scale': [0.2, 0.2, 0.2]}},
        'elements': whole})
    if paint:
        return
    dark = [{k: v for k, v in e.items() if k not in ('light_emission', 'shade')} for e in whole]
    write(f'models/block/{name}_idle.json', {'parent': f'{NS}block/{name}', 'textures': {'window': f'{NS}block/{name}_window_idle'}, 'elements': dark})
    write(f'models/block/{name}_lit.json', {'parent': f'{NS}block/{name}', 'elements': elements})
    variants = {}
    for lit, state in (('false', 'idle'), ('true', 'lit')):
        for tier in TIERS:
            model = f'{NS}block/{name}_{state}'
            if tier != 'basic':
                write(f'models/block/{name}_{state}_{tier}.json', {'parent': model, 'textures': {'paint': f'{NS}block/machine_paint_{tier}'}})
                model += f'_{tier}'
            for facing, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270)):
                variants[f'facing={facing},lit={lit},tier={tier}'] = {'model': model} | ({'y': y} if y else {})
    write(f'blockstates/{name}.json', {'variants': variants})


def moving_part(name, elements):
    write(f'models/block/{name}.json', {'ambientocclusion': False, 'textures': machine_textures(name, elements, extra={'particle': '#paint'}), 'elements': elements})


def with_lamp(name, model, lamp, facing=True, moving=()):
    """A building of one block with a small light that is on while it runs."""
    for on in ('', '_lit'):
        write(f'models/block/{name}{on}.json', model | {
            'textures': model['textures'] | {'lamp': f'{NS}block/machine_lamp{on}'},
            'elements': model['elements'] + ([] if on else [*moving]) + [box(*lamp, 'lamp', glow=bool(on))]})
    turns = (('facing=north,', 0), ('facing=east,', 90), ('facing=south,', 180), ('facing=west,', 270)) if facing else (('', 0),)
    write(f'blockstates/{name}.json', {'variants': {
        f'{f}lit={str(bool(on)).lower()}': {'model': f'{NS}block/{name}{on}'} | ({'y': y} if y else {}) for on in ('', '_lit') for f, y in turns}})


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
    """One block of a conveyor lift. The bottom and top of a column, and the belts at its ends, are separate parts.
    The entry turns with the property 'in', everything else with 'facing'; the shaft has a model for each belt speed."""
    def shaft(belt):
        # open on all sides, with the arrows on one: they can be seen from the other side too
        return [box(1, 0, 6, 2, 16, 10, belt, up=None, down=None, north='metal', south='metal'),
                *[box(x, 0, z, x + 2, 16, z + 2, 'metal', up=None, down=None) for x in (0.2, 13.8) for z in (0.2, 13.8)]]
    tiers = list(BELT_SPEED)
    parts = {
        **{f'up_{t}': shaft(f'lift_up_{t}') for t in tiers}, **{f'down_{t}': shaft(f'lift_down_{t}') for t in tiers},
        'top': [box(0, 15, 0, 16, 16, 16, 'paint')],
        'bottom': [box(0, 0, 0, 16, 1, 16, 'metal')],
        # like a belt, as far as the middle; the bar on top has the colour of the ports
        'entry': [box(2, 1, 8, 14, 4, 16, 'metal', up='grille'), box(2, 12, 14, 14, 14, 16, 'port_in')],
        'exit': [box(2, 1, 0, 14, 4, 8, 'metal', up='grille'), box(2, 12, 0, 14, 14, 2, 'port_out')],
    }
    tex = {k: f'{NS}block/machine_{k}' for k in ('metal', 'grille', 'port_in', 'port_out')}
    tex |= {f'lift_{way}_{t}': f'{NS}block/lift_{way}_{t}' for way in ('up', 'down') for t in tiers}
    tex |= {'paint': f'{NS}block/machine_paint_basic', 'particle': '#metal'}
    when = {**{f'up_{t}': {'up': 'true', 'speed': str(i + 1)} for i, t in enumerate(tiers)},
            **{f'down_{t}': {'up': 'false', 'speed': str(i + 1)} for i, t in enumerate(tiers)},
            'top': {'top': 'true'}, 'bottom': {'bottom': 'true'},
            'entry': {'OR': [{'up': 'true', 'bottom': 'true'}, {'up': 'false', 'top': 'true'}]},
            'exit': {'OR': [{'up': 'true', 'top': 'true'}, {'up': 'false', 'bottom': 'true'}]}}
    states = []
    for part, elements in parts.items():
        write(f'models/block/conveyor_lift_{part}.json', {'parent': 'minecraft:block/block', 'ambientocclusion': False, 'textures': tex, 'elements': elements})
        # the entry model lies on the south half: it turns so that half is on the side 'in'
        turns = (('south', 0), ('west', 90), ('north', 180), ('east', 270)) if part == 'entry' else (('north', 0), ('east', 90), ('south', 180), ('west', 270))
        key = 'in' if part == 'entry' else 'facing'
        for facing, y in turns:
            turned = {'OR': [c | {key: facing} for c in when[part]['OR']]} if 'OR' in when[part] else when[part] | {key: facing}
            states.append({'when': turned, 'apply': {'model': f'{NS}block/conveyor_lift_{part}'} | ({'y': y} if y else {})})
    write('blockstates/conveyor_lift.json', {'multipart': states})
    write('models/block/conveyor_lift.json', {'parent': 'minecraft:block/block', 'ambientocclusion': False, 'textures': tex,
                                              'elements': [e for part, elements in parts.items() if part in ('up_mk3', 'top', 'bottom', 'entry', 'exit') for e in elements]})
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
    with_lamp(f'miner_{tier}', {'parent': 'minecraft:block/block', 'ambientocclusion': False, 'textures': tex, 'elements': [
        # output
        box(1, 0, 0, 15, 14, 5, 'metal', north='port_out', south='grille'), box(0, 13, -0.25, 16, 15, 6, 'paint'),
        # frame
        box(0, 0, 5, 2, 2, 16, 'metal'), box(14, 0, 5, 16, 2, 16, 'metal'), box(2, 0, 14, 14, 2, 16, 'metal'),
        box(0.5, 2, 13.5, 2.5, 9, 15.5, 'metal'), box(13.5, 2, 13.5, 15.5, 9, 15.5, 'metal'),
        *guards, *exhausts,
        # motor
        box(5, 8, 7.5, 11, 9, 13.5, 'metal'), box(0, 9, 5, 16, 10, 16, 'power', north=None), box(1, 10, 5, 15, 14, 15, 'paint', north=None),
        box(3, 11, 15, 13, 13, 16, 'grille'),
        # power port
        box(5, 14, 6, 11, 14.5, 11, 'metal'), box(6, 14.5, 6, 10, 15.25, 10, 'ceramic'), box(7, 15.25, 7, 9, 16, 9, 'metal')]}, (12, 15, 1, 14, 16, 3), moving=drill(8, 10.5))


def drill(x, z):
    """Turns around its shaft."""
    return [box(x - 1, 0, z - 1, x + 1, 9, z + 1, 'pipe', up=None),
            *[box(x - r, y, z - r, x + r, y + 1, z + r, 'ceramic', rotation={'origin': [x, y, z], 'axis': 'y', 'angle': a})
              for y, r, a in ((1, 1.5, 0), (3, 2.5, 22.5), (5, 3, 45), (7, 3, -22.5))]]


def power_pole(name, paint, arm, parts=None):
    """Three blocks high. Wires end at the top centre, like on the machines' power ports."""
    parts = parts or {
        'bottom': [box(3, 0, 3, 13, 2, 13, 'metal'), box(5, 2, 5, 11, 5, 11, 'paint'), box(6.5, 5, 6.5, 9.5, 16, 9.5, 'pipe', down=None, up=None)],
        'middle': [box(6.5, 0, 6.5, 9.5, 16, 9.5, 'pipe', down=None, up=None),
                   box(5, 2, 4, 11, 11, 9, 'metal'), box(6, 3, 3, 10, 6, 4, 'power')],
        'top': [box(6.5, 0, 6.5, 9.5, 11, 9.5, 'pipe', down=None, up=None), box(6, 4, 6, 10, 6, 10, 'paint'),
                box(1, 8, 7, 15, 10, 9, 'metal'), box(6, 10, 6, 10, 12, 10, 'metal'),
                box(5.5, 12, 5.5, 10.5, 13, 10.5, 'ceramic'), box(6.5, 13, 6.5, 9.5, 14, 9.5, 'ceramic'),
                box(6, 14, 6, 10, 15, 10, 'ceramic'), box(7, 15, 7, 9, 16, 9, 'metal')]
               + arm + [b for x in (1, 12) for b in (box(x, 10, 6.5, x + 3, 11, 9.5, 'ceramic'), box(x + 0.5, 11, 7, x + 2.5, 12, 9, 'ceramic'),
                                               box(x, 12, 6.5, x + 3, 13, 9.5, 'ceramic'))],
    }
    tex = {k: f'{NS}block/machine_{k}' for k in ('metal', 'pipe', 'ceramic', 'power')}
    tex |= {'paint': f'{NS}block/machine_paint_{paint}', 'particle': '#metal'}
    write(f'blockstates/{name}.json', {'variants': {f'part={part}': {'model': f'{NS}block/{name}_{part}'} for part in parts}})
    whole = []
    for part, lift in (('bottom', -16), ('middle', 0), ('top', 16)):
        write(f'models/block/{name}_{part}.json', {'parent': 'minecraft:block/block', 'textures': tex, 'elements': parts[part]})
        for e in parts[part]:
            (x0, y0, z0), (x1, y1, z1) = e['from'], e['to']
            if y1 + lift <= 32:  # a model can't reach higher, so the item has no mast
                whole.append(e | {'from': [x0, y0 + lift, z0], 'to': [x1, y1 + lift, z1]})
    write(f'models/block/{name}.json', {'parent': 'minecraft:block/block', 'textures': tex, 'display': {
        'gui': {'rotation': [30, 225, 0], 'scale': [0.36, 0.36, 0.36]},
        'fixed': {'scale': [0.35, 0.35, 0.35]},
        'ground': {'translation': [0, 3, 0], 'scale': [0.2, 0.2, 0.2]},
        'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.25, 0.25, 0.25]},
        'firstperson_righthand': {'rotation': [0, 45, 0], 'scale': [0.3, 0.3, 0.3]}}, 'elements': whole})


def transmission_tower():
    """A steel lattice that narrows going up, with a wide arm and a mast. Wires end at the top centre, at the insulators round the mast."""
    def legs(lo, hi, y0, y1):
        return [box(x, y0, z, x + 2, y1, z + 2, 'metal') for x in (lo, hi) for z in (lo, hi)]
    def braces(lo, hi, y):
        return [box(lo + 2, y, lo + 0.5, hi, y + 1, lo + 1.5, 'paint'), box(lo + 2, y, hi + 0.5, hi, y + 1, hi + 1.5, 'paint'),
                box(lo + 0.5, y, lo + 2, lo + 1.5, y + 1, hi, 'paint'), box(hi + 0.5, y, lo + 2, hi + 1.5, y + 1, hi, 'paint')]
    parts = {
        'bottom': [box(0, 0, 0, 16, 1, 16, 'metal'), *legs(1, 13, 1, 16), *braces(1, 13, 6), *braces(1, 13, 13)],
        'middle': [box(1, 0, 1, 15, 1, 15, 'paint', up=None, down=None), *legs(3, 11, 1, 16), *braces(3, 11, 7), *braces(3, 11, 14)],
        # the top reaches a block higher than the pole, as far as a model can, so a tower stands four blocks tall
        'top': [box(3, 0, 3, 13, 1, 13, 'paint', up=None, down=None), *legs(5, 9, 1, 20), *braces(5, 9, 7), *braces(5, 9, 14),
                box(4, 20, 4, 12, 21, 12, 'metal'), box(-6, 20.5, 7, 22, 22, 9, 'metal'),
                *[box(x, 17.5, 6.5, x + 3, 20.5, 9.5, 'ceramic') for x in (-5, 18)],
                box(6, 21, 6, 10, 22, 10, 'ceramic'), box(6.5, 22, 6.5, 9.5, 23, 9.5, 'ceramic'), box(6, 23, 6, 10, 24, 10, 'ceramic'),
                box(7.25, 24, 7.25, 8.75, 31, 8.75, 'pipe'), box(7, 31, 7, 9, 32, 9, 'power')],
    }
    power_pole('transmission_tower', 'steel', [], parts)


def transformer():
    """A tank with cooling fins and three bushings. Wires end at the middle one."""
    tex = {k: f'{NS}block/machine_{k}' for k in ('metal', 'grille', 'ceramic', 'power')}
    tex |= {'paint': f'{NS}block/machine_paint_steel', 'particle': '#metal'}
    write('models/block/transformer.json', {'parent': 'minecraft:block/block', 'textures': tex, 'elements': [
        box(1, 0, 1, 15, 2, 15, 'metal'), box(2.5, 2, 3, 13.5, 12, 13, 'paint', down=None), box(2, 9, 2.5, 14, 10, 13.5, 'power', down=None),
        *[box(x, 3, z, x + 1.5, 11, z + 1, 'grille', down=None) for x in (1, 13.5) for z in (4, 7.5, 11)],
        box(6.5, 12, 6.5, 9.5, 14, 9.5, 'ceramic', down=None), box(7.25, 14, 7.25, 8.75, 14.5, 8.75, 'metal', down=None),
        *[box(x, 12, 7, x + 2, 13.5, 9, 'ceramic', down=None) for x in (3.5, 10.5)]]})
    write('blockstates/transformer.json', {'variants': {'': {'model': f'{NS}block/transformer'}}})


# from a model that looks north, y turns to the east
TURNS = {'north': {}, 'east': {'y': 90}, 'south': {'y': 180}, 'west': {'y': 270}, 'up': {'x': 270}, 'down': {'x': 90}}


def power_interface():
    """A plug on the side of a machine, which is to the north. Wires end at its tip."""
    tex = {k: f'{NS}block/machine_{k}' for k in ('metal', 'ceramic', 'power')}
    tex |= {'paint': f'{NS}block/machine_paint_basic', 'particle': '#metal'}
    write('models/block/power_interface.json', {'parent': 'minecraft:block/block', 'textures': tex, 'elements': [
        box(2, 2, 0, 14, 14, 1.5, 'metal'), box(3, 3, 1.5, 13, 13, 2.5, 'power', north=None), box(4, 4, 2.5, 12, 12, 6, 'paint', north=None),
        *[box(x, y, 1.5, x + 2, y + 2, 4, 'metal', north=None) for x in (2, 12) for y in (2, 12)],
        box(5.5, 5.5, 6, 10.5, 10.5, 7, 'ceramic', north=None), box(6.5, 6.5, 7, 9.5, 9.5, 8, 'ceramic', north=None), box(6, 6, 8, 10, 10, 9, 'ceramic'),
        box(6.5, 6.5, 9, 9.5, 9.5, 10, 'ceramic', north=None), box(7, 7, 10, 9, 9, 12, 'metal', north=None)]})
    write('blockstates/power_interface.json', {'variants': {f'facing={f}': {'model': f'{NS}block/power_interface'} | turn for f, turn in TURNS.items()}})


def power_connector(name, paint, through, socket='power'):
    """A socket on the wall or ceiling to the north; wires end at its tip (PowerConnectorBlock.anchor). One that goes through
    fills its block like a wall, with a socket on either side."""
    tex = {k: f'{NS}block/machine_{k}' for k in ('metal', 'ceramic')}
    tex |= {'power': f'{NS}block/machine_{socket}', 'paint': f'{NS}block/machine_paint_{paint}', 'particle': '#metal'}
    if through:
        elements = [box(0, 0, 2, 16, 16, 14, 'paint'), box(3, 3, 1.75, 13, 13, 2, 'power', south=None), box(3, 3, 14, 13, 13, 14.25, 'power', north=None),
                    box(6, 6, 0.5, 10, 10, 1.75, 'ceramic', south=None), box(7, 7, 0, 9, 9, 0.5, 'metal', south=None),
                    box(6, 6, 14.25, 10, 10, 15.5, 'ceramic', north=None), box(7, 7, 15.5, 9, 9, 16, 'metal', north=None)]
    else:
        elements = [box(4, 4, 0, 12, 12, 1.5, 'paint'), box(5, 5, 1.5, 11, 11, 2, 'power', north=None),
                    box(6, 6, 2, 10, 10, 3, 'ceramic', north=None), box(6.5, 6.5, 3, 9.5, 9.5, 4, 'ceramic', north=None),
                    box(6, 6, 4, 10, 10, 5, 'ceramic'), box(7, 7, 5, 9, 9, 7, 'metal', north=None)]
    write(f'models/block/{name}.json', {'parent': 'minecraft:block/block', 'textures': tex, 'elements': elements})
    write(f'blockstates/{name}.json', {'variants': {f'facing={f}': {'model': f'{NS}block/{name}'} | turn for f, turn in TURNS.items()}})


def display():
    """A screen on the wall to the north; DisplayRenderer writes on it."""
    tex = {'paint': f'{NS}block/machine_paint_basic', 'screen': f'{NS}block/machine_screen', 'particle': '#paint'}
    elements = [box(0, 0, 0, 16, 16, 1.75, 'paint'), box(1, 1, 1.75, 15, 15, 2, 'screen', north=None)]
    write('models/block/display.json', {'parent': 'minecraft:block/block', 'textures': tex, 'elements': elements})
    write('blockstates/display.json', {'variants': {f'facing={f}': {'model': f'{NS}block/display'} | TURNS[f] for f in ('north', 'east', 'south', 'west')}})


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
    inline_pipe(name, paint, [box(3, 3, 3.25, 13, 13, 12.75, 'paint')] + fins + arrows(5.5, 5.5))


def valve():
    """The wheel is on top, or on the side the top turns to."""
    inline_pipe('valve', 'reinforced', [box(4, 4, 3, 12, 12, 13, 'metal')] + arrows(4, 4)[:2] + [
        box(5, 12, 5, 11, 13, 11, 'pipe'), box(7.2, 13, 7.2, 8.8, 14.5, 8.8, 'pipe'),
        box(4.75, 14.3, 7, 11.25, 14.6, 9, 'paint'), box(7, 14.1, 4.75, 9, 14.8, 11.25, 'paint'),
        box(3.5, 14, 3.5, 12.5, 15, 4.75, 'paint'), box(3.5, 14, 11.25, 12.5, 15, 12.5, 'paint'),
        box(3.5, 14, 4.75, 4.75, 15, 11.25, 'paint'), box(11.25, 14, 4.75, 12.5, 15, 11.25, 'paint')])


def pipe_meter():
    """PipeMeterRenderer writes the flow on the dark body, which sits 1.5 towards the inlet; arrows around the outlet show the way it lets fluid go."""
    chevron = [0, 0, 16, 8]  # the first of the texture's two arrows
    arrows = [box(12, 5, 3, 12.25, 11, 6, 'metal', east='arrow'), box(3.75, 5, 3, 4, 11, 6, 'metal', west='arrow'),
              box(5, 12, 3, 11, 12.25, 6, 'metal', up='arrow'), box(5, 3.75, 3, 11, 4, 6, 'metal', down='arrow')]
    for a in arrows:
        for face in a['faces'].values():
            if face['texture'] == '#arrow':
                face['uv'] = chevron
    inline_pipe('pipe_meter', 'steel', [box(4, 4, 3, 12, 12, 6, 'pipe'), box(3, 3, 6, 13, 13, 13, 'pipe')] + arrows)


def belt_meter():
    """A belt under a gate; ConveyorBER writes the count on the dark outsides of the posts and the top of the bar."""
    for mk in range(1, 6):
        write(f'models/block/belt_meter_mk{mk}.json', {'parent': 'minecraft:block/block', 'textures': {
            'top': f'{NS}block/conveyor_mk{mk}_top', 'metal': f'{NS}block/machine_metal', 'pipe': f'{NS}block/machine_pipe',
            'paint': f'{NS}block/machine_paint_steel', 'particle': '#metal'}, 'elements': [
            belt_box(5, 0, 0, 11, 4, 16), belt_box(4, 0, 0, 5, 5, 16), belt_box(11, 0, 0, 12, 5, 16),
            box(0, 0, 4, 3, 14, 12, 'paint', west='pipe'), box(13, 0, 4, 16, 14, 12, 'paint', east='pipe'),
            box(3, 12, 4, 13, 14, 12, 'paint', up='pipe')]})
    write('blockstates/belt_meter.json', {'variants': {f'facing={f},mk={mk}': {'model': f'{NS}block/belt_meter_mk{mk}'} | turn
                                                       for f, turn in TURNS.items() if 'x' not in turn for mk in range(1, 6)}})
    write('models/item/belt_meter.json', {'parent': f'{NS}block/belt_meter_mk1'})
    write('items/belt_meter.json', {'model': {'type': 'minecraft:model', 'model': f'{NS}item/belt_meter'}})


def fluid_buffer(name, paint, bands):
    """A glass tank in a frame. FluidRendering draws the fluid, from y = 2 to 14."""
    tex = {k: f'{NS}block/machine_{k}' for k in ('metal', 'pipe')}
    tex |= {'glass': f'{NS}block/fluid_buffer_glass', 'paint': f'{NS}block/machine_paint_{paint}', 'particle': '#metal'}
    write(f'models/block/{name}.json', {'parent': 'minecraft:block/block', 'ambientocclusion': False, 'textures': tex, 'elements': [
        box(0, 0, 0, 16, 2, 16, 'paint'), box(0, 14, 0, 16, 16, 16, 'paint'), box(4, 16, 4, 12, 16.25, 12, 'metal', down=None),
        *[box(x, 2, z, x + 2, 14, z + 2, 'metal', up=None, down=None) for x in (0, 14) for z in (0, 14)],
        box(1, 2, 1, 15, 14, 15, 'glass', up=None, down=None),
        *[b for y in bands for b in (box(0.5, y, 0.5, 15.5, y + 1, 1.5, 'pipe'), box(0.5, y, 14.5, 15.5, y + 1, 15.5, 'pipe'),
                                     box(0.5, y, 1.5, 1.5, y + 1, 14.5, 'pipe'), box(14.5, y, 1.5, 15.5, y + 1, 14.5, 'pipe'))]]})
    write(f'blockstates/{name}.json', {'variants': {'': {'model': f'{NS}block/{name}'}}})


def storage(name, paint, front):
    """A crate with belt ports: in at the back (south), out at the front (north), where `front` elements go."""
    tex = {k: f'{NS}block/machine_{k}' for k in ('metal', 'pipe', 'grille', 'port_in', 'port_out')}
    tex |= {'paint': f'{NS}block/machine_paint_{paint}', 'particle': '#paint'}
    edges = [box(x, 0, z, x + 2, 16, z + 2, 'metal') for x in (0, 14) for z in (0, 14)]
    write(f'models/block/{name}.json', {'parent': 'minecraft:block/block', 'textures': tex, 'elements': [
        box(1, 0, 1, 15, 16, 15, 'paint', north=None, south='port_in', up='grille'), *edges, *front]})
    write(f'blockstates/{name}.json', {'variants': {f'facing={f}': {'model': f'{NS}block/{name}'} | ({'y': y} if y else {})
                                                     for f, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}})


def truck():
    """Three blocks long and two wide, centred on (8, 8) with the cab at +z, where it drives. TruckRenderer draws this item model."""
    tex = {k: f'{NS}block/machine_{k}' for k in ('metal', 'pipe', 'grille', 'ceramic', 'glass')}
    tex |= {'paint': f'{NS}block/machine_paint_basic', 'particle': '#paint'}
    elements = [
        *[box(x, 0, z, x + 4, 8, z + 8, 'grille') for x in (-7.5, 19.5) for z in (-13, 19)],  # tyres
        box(-6, 4, -15, 22, 8, 8, 'metal'), box(-6, 4, 8, 22, 8, 30.5, 'metal'),  # chassis, in halves
        box(-6, 8, -15, 22, 28, 14, 'paint'),  # cargo box with ribs
        *[box(-6.5, 8, z, 22.5, 28.5, z + 1.5, 'metal') for z in (-15.5, -1, 12.7)],
        box(-5, 8, 16, 21, 28, 30.5, 'paint'), box(-5.5, 28, 16, 21.5, 29.2, 31, 'metal'),  # cab and roof
        box(-3, 16, 30.5, 19, 26, 30.8, 'glass', north=None),  # windscreen and side windows
        box(-5.3, 17, 22, -5, 26, 29, 'glass', east=None), box(21, 17, 22, 21.3, 26, 29, 'glass', west=None),
        box(-5, 5, 30.5, 21, 13, 31.6, 'grille'),  # grille and headlights
        box(-4, 9, 31.6, 0, 12, 32, 'ceramic', north=None), box(16, 9, 31.6, 20, 12, 32, 'ceramic', north=None),
        box(-3, 29.2, 26, 19, 30, 30, 'pipe'),  # light bar
    ]
    write('models/item/truck.json', {'parent': 'minecraft:block/block', 'ambientocclusion': False, 'textures': tex, 'elements': elements,
        'display': {'gui': {'rotation': [30, 225, 0], 'translation': [0, -1, 0], 'scale': [0.25, 0.25, 0.25]},
                    'fixed': {'scale': [0.25, 0.25, 0.25]}, 'ground': {'translation': [0, 1, 0], 'scale': [0.15, 0.15, 0.15]},
                    'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 1, 0], 'scale': [0.15, 0.15, 0.15]},
                    'firstperson_righthand': {'rotation': [0, 45, 0], 'translation': [0, 1, 0], 'scale': [0.18, 0.18, 0.18]}}})


def drone():
    """About a block and a half wide, centred on (8, 8) with its front at +z. DroneRenderer draws this item model."""
    tex = {k: f'{NS}block/machine_{k}' for k in ('metal', 'grille', 'glass', 'fan')}
    tex |= {'paint': f'{NS}block/machine_paint_alclad', 'particle': '#paint'}
    elements = [
        box(3, 3, 2, 13, 8, 14, 'paint'), box(5, 4.5, 14, 11, 7, 14.4, 'glass', north=None),  # body and camera
        box(4, 0, 4, 12, 3, 12, 'grille', up=None),  # cargo pod
        *[box(0, 6, z - 0.5, 16, 7, z + 0.5, 'metal') for z in (0, 16)],  # arms out to the rotors
        box(6, 6, 0.5, 10, 7, 2.5, 'metal'), box(6, 6, 13.5, 10, 7, 15.5, 'metal'),
        *[box(x - 4, 5, z - 4, x + 4, 7.8, z + 4, 'metal', up='fan', down='fan') for x in (0, 16) for z in (0, 16)],  # ducted fans
    ]
    write('models/item/drone.json', {'parent': 'minecraft:block/block', 'ambientocclusion': False, 'textures': tex, 'elements': elements,
        'display': {'gui': {'rotation': [30, 225, 0], 'translation': [0, 1, 0], 'scale': [0.5, 0.5, 0.5]},
                    'fixed': {'scale': [0.5, 0.5, 0.5]}, 'ground': {'translation': [0, 1, 0], 'scale': [0.3, 0.3, 0.3]},
                    'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 1, 0], 'scale': [0.3, 0.3, 0.3]},
                    'firstperson_righthand': {'rotation': [0, 45, 0], 'translation': [0, 1, 0], 'scale': [0.35, 0.35, 0.35]}}})


def drone_port():
    """A crate with a landing pad on top. Items go in on every side and come out at the front (north)."""
    tex = {k: f'{NS}block/machine_{k}' for k in ('metal', 'grille', 'ceramic', 'power', 'port_out')}
    tex |= {'paint': f'{NS}block/machine_paint_alclad', 'particle': '#paint'}
    write('models/block/drone_port.json', {'parent': 'minecraft:block/block', 'textures': tex, 'elements': [
        box(1, 0, 1, 15, 14, 15, 'paint', north=None), *[box(x, 0, z, x + 2, 14, z + 2, 'metal') for x in (0, 14) for z in (0, 14)],
        box(2, 1, 0.8, 14, 13, 1, 'metal', north='port_out', south=None),
        box(0, 14, 0, 16, 16, 16, 'metal', up='grille'), box(4, 16, 4, 12, 16.3, 12, 'ceramic', down=None),  # pad and its mark
        *[box(x, 16, z, x + 2, 16.6, z + 2, 'power', down=None) for x in (0.5, 13.5) for z in (0.5, 13.5)]]})  # lights
    write('blockstates/drone_port.json', {'variants': {f'facing={f}': {'model': f'{NS}block/drone_port'} | ({'y': y} if y else {})
                                                       for f, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}})


def water_extractor():
    """A pump on floats, with a suction pipe that reaches into the water below. The wire ends at the top centre."""
    tex = {k: f'{NS}block/machine_{k}' for k in ('metal', 'pipe', 'grille', 'ceramic', 'power')}
    tex |= {'paint': f'{NS}block/machine_paint_steel', 'particle': '#metal'}
    with_lamp('fluid_extractor', {'parent': 'minecraft:block/block', 'ambientocclusion': False, 'textures': tex, 'elements': [
        # floats, deck and suction pipe
        box(0, -1, 0, 4, 3, 16, 'power'), box(12, -1, 0, 16, 3, 16, 'power'), box(4, 1, 1, 12, 3, 15, 'grille'),
        box(5.5, -10, 5.5, 10.5, 1, 10.5, 'pipe', up=None), box(4.5, -12, 4.5, 11.5, -9, 11.5, 'grille'),
        # pump body, with an end for a pipe on each side
        box(3, 3, 3, 13, 12, 13, 'paint'), box(2.5, 10, 2.5, 13.5, 11, 13.5, 'metal'),
        *[box(*b, 'pipe') for b in ((4, 4, 0, 12, 12, 3), (4, 4, 13, 12, 12, 16), (0, 4, 4, 3, 12, 12), (13, 4, 4, 16, 12, 12))],
        # motor and power port
        box(4.5, 12, 4.5, 11.5, 14, 11.5, 'grille', up='metal'), box(6, 14, 6, 10, 15, 10, 'ceramic'), box(7, 15, 7, 9, 16, 9, 'metal')]},
        (0.75, 3, 0.75, 2.75, 5, 2.75), facing=False)


def packager():
    """Belts go in at the back and come out at the front, pipes join the other sides. A canister stands behind glass on top."""
    tex = {k: f'{NS}block/machine_{k}' for k in ('metal', 'pipe', 'grille', 'ceramic', 'power', 'port_in', 'port_out')}
    tex |= {'paint': f'{NS}block/machine_paint_steel', 'particle': '#metal'}
    with_lamp('packager', {'parent': 'minecraft:block/block', 'ambientocclusion': False, 'textures': tex, 'elements': [
        box(1, 0, 0, 15, 14, 3, 'metal', north='port_out'), box(1, 0, 13, 15, 14, 16, 'metal', south='port_in'),
        box(2, 0, 3, 14, 13, 13, 'paint', north=None, south=None), box(1.5, 10, 3, 14.5, 11, 13, 'power', north=None, south=None),
        *[box(*b, 'pipe') for b in ((0, 4, 4, 2, 12, 12), (14, 4, 4, 16, 12, 12))],
        box(0, 13, -0.25, 16, 14.2, 16.25, 'paint', up='grille'),
        # the filling head on two posts, with the power port on top
        box(2, 14, 7, 4, 15, 9, 'metal', down=None), box(12, 14, 7, 14, 15, 9, 'metal', down=None),
        box(5, 14, 5, 11, 15, 11, 'ceramic', down=None), box(7, 15, 7, 9, 16, 9, 'metal', down=None)]}, (12, 14.2, 1, 14, 15.2, 3))


def market():
    """Belts go in at the back and sides and come out at the front."""
    tex = {k: f'{NS}block/machine_{k}' for k in ('metal', 'pipe', 'grille', 'ceramic', 'power', 'port_in', 'port_out')}
    tex |= {'paint': f'{NS}block/machine_paint_basic', 'screen': f'{NS}block/research_window', 'particle': '#metal'}
    screen = box(3, 15, 4, 10, 15.7, 10, 'pipe', down=None)
    screen['faces']['up'] = {'texture': '#screen', 'uv': [0, 0, 6, 4]}
    with_lamp('market', {'parent': 'minecraft:block/block', 'ambientocclusion': False, 'textures': tex, 'elements': [
        box(1, 0, 0, 15, 13, 16, 'metal', north='port_out', south='port_in', east=None, west=None),
        box(0, 0, 1, 16, 13, 15, 'metal', east='port_in', west='port_in', north=None, south=None, down=None),
        box(0.4, 0, 0.4, 15.6, 13, 15.6, 'paint', up=None, down=None),
        box(-0.25, 13, -0.25, 16.25, 14, 16.25, 'power'), box(0.5, 14, 0.5, 15.5, 15, 15.5, 'paint', down=None),
        screen, box(11, 15, 9, 14, 15.6, 12, 'ceramic', down=None), box(11.7, 15.6, 9.7, 13.3, 16, 11.3, 'metal', down=None)]}, (11.5, 15, 4, 13.5, 15.7, 6))


def factory_beacon():
    """A mast with a light that can be seen from all sides while it works."""
    tex = {k: f'{NS}block/machine_{k}' for k in ('metal', 'pipe', 'grille', 'ceramic', 'power')}
    tex |= {'paint': f'{NS}block/machine_paint_steel', 'particle': '#metal'}
    with_lamp('factory_beacon', {'parent': 'minecraft:block/block', 'ambientocclusion': False, 'textures': tex, 'elements': [
        box(0.5, 0, 0.5, 15.5, 3, 15.5, 'metal'), box(1.5, 3, 1.5, 14.5, 4, 14.5, 'power', down=None), box(2.5, 4, 2.5, 13.5, 6, 13.5, 'paint', down=None, up='grille'),
        *[box(x, 6, z, x + 1.5, 13, z + 1.5, 'paint', down=None, up=None) for x in (3, 11.5) for z in (3, 11.5)],
        box(2.5, 13, 2.5, 13.5, 14.5, 13.5, 'paint'), box(5, 14.5, 5, 11, 15.2, 11, 'ceramic', down=None), box(7, 15.2, 7, 9, 16, 9, 'metal', down=None)]},
        (5, 6, 5, 11, 13, 11), facing=False)


def research_bench():
    """A desk with a screen on it and a bay for Hard Drives below. The screen faces north."""
    tex = {k: f'{NS}block/machine_{k}' for k in ('metal', 'pipe', 'grille', 'ceramic', 'power')}
    tex |= {'paint': f'{NS}block/machine_paint_basic', 'screen': f'{NS}block/research_window', 'particle': '#metal'}
    write('blockstates/research_bench.json', {'variants': {f'facing={facing}': {'model': f'{NS}block/research_bench'} | ({'y': y} if y else {})
                                                           for facing, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}})
    screen = box(2.5, 10, 10, 13.5, 16, 13, 'metal', down=None)
    screen['faces']['north'] = {'texture': '#screen', 'uv': [0, 0, 6, 4]}
    write('models/block/research_bench.json', {'parent': 'minecraft:block/block', 'ambientocclusion': False, 'textures': tex, 'elements': [
        box(0, 8, 0, 16, 10, 16, 'paint', up='metal'),
        box(1, 0, 3, 6, 8, 15, 'metal', north='grille', up=None), box(12.5, 0, 1, 15, 8, 3.5, 'pipe', up=None), box(12.5, 0, 12.5, 15, 8, 15, 'pipe', up=None),
        # the bay, with a drive halfway in
        box(1.5, 4.5, 2, 5.5, 7, 3, 'paint', south=None), box(2, 5, 0.8, 5, 6.2, 2, 'ceramic', south=None),
        screen, box(6, 10, 13, 10, 13, 15, 'power', down=None, north=None), box(7, 13, 13.5, 9, 14.5, 14.5, 'metal', down=None),  # the wire's socket
        box(3, 10, 2.5, 11, 10.7, 6.5, 'pipe', up='grille', down=None), box(12.5, 10, 3, 14, 10.6, 5.5, 'ceramic', down=None)]})


def dimensional_blocks():
    """Light alclad shells with an umbrite core. Links take things in at the back (south) and give them out at the front."""
    tex = {k: f'{NS}block/machine_{k}' for k in ('metal', 'pipe', 'grille', 'ceramic', 'power', 'port_in', 'port_out', 'fluid_in', 'fluid_out')}
    tex |= {'paint': f'{NS}block/machine_paint_alclad', 'core': f'{NS}block/dimensional_core', 'swirl': f'{NS}block/gate_swirl', 'particle': '#metal'}
    def model(name, elements, **more):
        used = {f['texture'][1:] for e in elements for f in e['faces'].values()} | {'metal', 'particle'}
        write(f'models/block/{name}.json', {'parent': 'minecraft:block/block', 'ambientocclusion': False,
                                            'textures': {k: v for k, v in tex.items() if k in used}, **more, 'elements': elements})
    turns = (('north', 0), ('east', 90), ('south', 180), ('west', 270))
    def turned(name):
        write(f'blockstates/{name}.json', {'variants': {f'facing={f}': {'model': f'{NS}block/{name}'} | ({'y': y} if y else {}) for f, y in turns}})
    edges = [box(*b, 'paint') for b in ((0, 0, 0, 3, 16, 3), (13, 0, 0, 16, 16, 3), (0, 0, 13, 3, 16, 16), (13, 0, 13, 16, 16, 16),
                                        *((3, y, z, 13, y + 3, z + 3) for y in (0, 13) for z in (0, 13)), *((x, y, 3, x + 3, y + 3, 13) for y in (0, 13) for x in (0, 13)))]
    write('blockstates/dimensional_storage.json', {'variants': {'': {'model': f'{NS}block/dimensional_storage'}}})
    model('dimensional_storage', edges + [box(1, 1, 1, 15, 15, 15, 'metal', down='metal'), box(4, 4, 0.5, 12, 12, 15.5, 'core', glow=True, up=None, down=None, east=None, west=None),
                                          box(0.5, 4, 4, 15.5, 12, 12, 'core', glow=True, up=None, down=None, north=None, south=None),
                                          box(5, 15, 5, 11, 15.8, 11, 'ceramic', down=None), box(7, 15, 7, 9, 16.4, 9, 'power', down=None)])
    for mk, paint in ((2, 'aluminum'), (3, 'reinforced')):  # the same, painted by Mk.
        write(f'blockstates/dimensional_storage_mk{mk}.json', {'variants': {'': {'model': f'{NS}block/dimensional_storage_mk{mk}'}}})
        write(f'models/block/dimensional_storage_mk{mk}.json', {'parent': f'{NS}block/dimensional_storage', 'textures': {'paint': f'{NS}block/machine_paint_{paint}', 'particle': f'{NS}block/machine_paint_{paint}'}})
    # the Personal Power Link: a low box with a glowing core and an insulator on top to wire
    write('blockstates/personal_power_link.json', {'variants': {'': {'model': f'{NS}block/personal_power_link'}}})
    model('personal_power_link', [box(1, 0, 1, 15, 8, 15, 'paint'), box(2, 8, 2, 14, 9, 14, 'metal', down=None),
                                  box(4, 9, 4, 12, 12, 12, 'core', glow=True, down=None), box(6, 12, 6, 10, 14, 10, 'ceramic', down=None),
                                  box(7, 14, 7, 9, 16, 9, 'power', down=None)])
    turned('belt_link')
    model('belt_link', [
        box(1, 0, 0, 15, 14, 3, 'metal', north='port_out'), box(1, 0, 13, 15, 14, 16, 'metal', south='port_in'),
        box(3, 1, 3, 13, 13, 13, 'core', glow=True, north=None, south=None), box(2, 0, 3, 14, 2, 13, 'paint', north=None, south=None),
        *[box(2, 2, z, 14, 14, z + 2, 'paint', down=None) for z in (4.5, 9.5)], box(0, 13, -0.25, 16, 14.2, 16.25, 'paint', up='grille'),
        box(5, 14, 5, 11, 15, 11, 'ceramic', down=None), box(7, 15, 7, 9, 16, 9, 'metal', down=None)])
    turned('pipe_link')
    model('pipe_link', [
        box(2, 2, 0, 14, 14, 3, 'pipe', north='fluid_out'), box(2, 2, 13, 14, 14, 16, 'pipe', south='fluid_in'),
        box(4, 4, 3, 12, 12, 13, 'core', glow=True, north=None, south=None),
        *[box(3, 3, z, 13, 13, z + 2, 'paint') for z in (4.5, 9.5)], box(1, 0, 2, 15, 2.2, 14, 'metal'), box(3, 2, 6.8, 13, 4, 9.2, 'metal', down=None),
        box(5, 13, 5, 11, 15, 11, 'ceramic', down=None), box(7, 15, 7, 9, 16, 9, 'metal', down=None)])
    turned('power_link')
    model('power_link', [
        box(1, 0, 1, 15, 3, 15, 'metal'), box(2, 3, 2, 14, 4, 14, 'power', down=None),
        *[box(x, 3, z, x + 2, 11, z + 2, 'paint', down=None) for x in (1.5, 12.5) for z in (1.5, 12.5)],
        box(4.5, 4, 4.5, 11.5, 11, 11.5, 'core', glow=True, down=None, up=None), box(1, 11, 1, 15, 13, 15, 'paint'),
        box(5, 13, 5, 11, 14, 11, 'ceramic', down=None), box(6, 14, 6, 10, 15, 10, 'ceramic', down=None), box(7, 15, 7, 9, 16, 9, 'metal', down=None)])
    def gate(y, upper):
        posts = [box(x, y, 4, x + 2, y + 16, 12, 'paint', up=None, down=None) for x in (0, 14)]
        trim = [box(x, y + (0 if upper else 2), 3.5, x + 1.5, y + (14 if upper else 16), 12.5, 'metal', up=None, down=None) for x in (-0.25, 14.75)]
        veil = box(2, y + (0 if upper else 1), 7.75, 14, y + (14 if upper else 16), 8.25, 'swirl', glow=True, up=None, down=None, east=None, west=None)
        end = [box(0.2, y + 14, 4.2, 15.8, y + 16, 11.8, 'paint'), box(5, y + 13.5, 3.2, 11, y + 15.5, 12.8, 'core', glow=True)] if upper else \
              [box(2.5, y, 4.2, 13.5, y + 1, 11.8, 'metal'), box(-0.5, y, 3, 2.5, y + 2, 13, 'power'), box(13.5, y, 3, 16.5, y + 2, 13, 'power')]
        return posts + trim + [veil] + end
    model('hypertube_gate_lower', gate(0, False))
    model('hypertube_gate_upper', gate(0, True))
    model('hypertube_gate', gate(-8, False) + gate(8, True), display={
        'gui': {'rotation': [30, 225, 0], 'scale': [0.45, 0.45, 0.45]}, 'fixed': {'scale': [0.45, 0.45, 0.45]},
        'ground': {'translation': [0, 3, 0], 'scale': [0.25, 0.25, 0.25]},
        'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.3, 0.3, 0.3]},
        'firstperson_righthand': {'rotation': [0, 45, 0], 'scale': [0.35, 0.35, 0.35]}})
    write('blockstates/hypertube_gate.json', {'variants': {f'facing={f},half={h}': {'model': f'{NS}block/hypertube_gate_{h}'} | ({'y': y} if y else {})
                                                           for f, y in turns for h in ('lower', 'upper')}})


def oil_extractor():
    """A derrick on four legs, with a drill that reaches into the node. The wire ends at the top centre."""
    tex = {k: f'{NS}block/machine_{k}' for k in ('metal', 'pipe', 'grille', 'ceramic', 'power')}
    tex |= {'paint': f'{NS}block/machine_paint_reinforced', 'particle': '#metal'}
    with_lamp('oil_extractor', {'parent': 'minecraft:block/block', 'ambientocclusion': False, 'textures': tex, 'elements': [
        box(0, 0, 0, 16, 2, 16, 'metal'), box(5, 2, 5, 11, 4, 11, 'power', down=None),
        *[box(x, 2, z, x + 2.5, 12, z + 2.5, 'metal', down=None) for x in (0, 13.5) for z in (0, 13.5)],
        box(3.5, 4, 3.5, 12.5, 12, 12.5, 'paint'),
        *[box(*b, 'pipe') for b in ((4, 4, 0, 12, 12, 3.5), (4, 4, 12.5, 12, 12, 16), (0, 4, 4, 3.5, 12, 12), (12.5, 4, 4, 16, 12, 12))],
        box(0, 12.5, 0, 16, 14, 16, 'paint', up='grille'), box(0, 12, 0, 16, 12.5, 16, 'power'),
        box(5, 14, 5, 11, 15, 11, 'ceramic', down=None), box(7, 15, 7, 9, 16, 9, 'metal', down=None)]}, (12.5, 14, 1.5, 14.5, 15, 3.5), facing=False, moving=piston(1) + piston(12))


def piston(x):
    """Goes down by up to 1.6, into the derrick."""
    return [box(x, 12.3, x, x + 3, 16, x + 3, 'pipe', down=None)]


if __name__ == '__main__':
    textures()
    machine('smelter', smelter())
    machine('constructor', constructor(), moving=ram())
    machine('assembler', assembler(), moving=forearm(2, 22.5) + forearm(14, -22.5))
    machine('foundry', foundry())
    machine('manufacturer', manufacturer(), moving=[collar(-1), collar(8)])
    machine('refinery', refinery())
    machine('greenhouse', greenhouse())
    machine('block_cutter', block_cutter())
    machine('blender', blender())
    generator('biomass_burner', 'basic', biomass_burner, fire='coal_generator_fire')
    generator('coal_generator', 'reinforced', coal_generator, fire='coal_generator_fire')
    generator('fuel_generator', 'steel', fuel_generator, slits='fuel_generator_slits', fan='machine_fan')
    generator('power_storage', 'reinforced', power_storage, lamp='machine_lamp')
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
    pipe_meter()
    belt_meter()
    truck()
    drone()
    drone_port()
    storage('truck_station', 'steel', [box(2, 1, 0.8, 14, 15, 1, 'metal', north='port_out', south=None), box(6, 16, 6, 10, 18, 10, 'pipe'), box(5, 18, 5, 11, 19, 11, 'ceramic')])
    storage('storage_container', 'basic', [box(2, 1, 0.8, 14, 15, 1, 'metal', north='port_out', south=None)])
    # BulkBinRenderer draws the item and count on the dark panel, above the port
    storage('bulk_bin', 'reinforced', [box(2, 5, 0.8, 14, 15, 1, 'pipe', south=None), box(2, 1, 0.8, 14, 5, 1, 'metal', north='port_out', south=None)])
    fluid_buffer('fluid_buffer', 'basic', (7.5,))
    fluid_buffer('large_fluid_buffer', 'steel', (4.5, 7.5, 10.5))
    water_extractor()
    packager()
    market()
    factory_beacon()
    research_bench()
    dimensional_blocks()
    oil_extractor()
    for part, elements in (('constructor_ram', ram()), ('assembler_arm', forearm(0, 0)), ('manufacturer_collar', [collar(-1)]),
                           ('miner_drill', drill(0, 0)), ('oil_extractor_piston', piston(1))):
        moving_part(part, elements)
    write('blockstates/limestone_block.json', {'variants': {'': {'model': f'{NS}block/limestone_block'}}})
    write('models/block/limestone_block.json', {'parent': 'minecraft:block/cube_all', 'textures': {'all': f'{NS}block/limestone_block'}})
    power_pole('power_pole', 'basic', [])
    power_interface()
    for through, kind in ((False, 'power_connector'), (True, 'power_pass_through')):
        for suffix, paint in (('', 'basic'), ('_mk2', 'steel'), ('_mk3', 'reinforced')):
            power_connector(kind + suffix, paint, through)
        power_connector(kind.replace('power', 'data'), 'basic', through, 'data')
    display()
    transmission_tower()
    transformer()
    # a second arm, across the first
    power_pole('power_pole_mk2', 'steel', [box(7, 6, 1, 9, 8, 15, 'metal')] + [b for z in (1, 12) for b in (
        box(6.5, 8, z, 9.5, 9, z + 3, 'ceramic'), box(7, 9, z + 0.5, 9, 10, z + 2.5, 'ceramic'), box(6.5, 10, z, 9.5, 11, z + 3, 'ceramic'))])
    # a third, lower arm with two more insulators
    power_pole('power_pole_mk3', 'reinforced', [box(7, 6, 1, 9, 8, 15, 'metal'), box(2, 2, 7, 14, 4, 9, 'metal')] + [b for z in (1, 12) for b in (
        box(6.5, 8, z, 9.5, 9, z + 3, 'ceramic'), box(7, 9, z + 0.5, 9, 10, z + 2.5, 'ceramic'), box(6.5, 10, z, 9.5, 11, z + 3, 'ceramic'))]
        + [b for x in (2, 11) for b in (box(x, 4, 6.5, x + 3, 5, 9.5, 'ceramic'), box(x + 0.5, 5, 7, x + 2.5, 6, 9, 'ceramic'))])
    write_voxels()
