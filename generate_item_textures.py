"""Draws the item textures (16x16), each with its own shape, and what shows on ores and resource nodes. Run from the repo root; needs Pillow.

Two rules: colours show what an item is made of (copper only where the recipe has copper),
and every item has light parts, because belts are dark.
"""
import os
from math import atan2, hypot, pi, sin

from PIL import Image

OUT = 'src/main/resources/assets/sfactory/textures/item/'
BLOCKS = 'src/main/resources/assets/sfactory/textures/block/'

# shades of each material, dark to light, and the letters that stand for them in the drawings
RAMPS = {
    'iron':     ('bcdef', '#474d56 #6f7782 #98a1ac #c2cad3 #eef2f5'),
    'copper':   ('12345', '#54230f #93431f #c76a36 #eda270 #ffd3b0'),
    'aurite':   ('67890', '#6b4405 #a8730b #dba11b #f7cb45 #fff0a0'),
    'steel':    ('mnqrs', '#2f3f5c #48608a #6b88b3 #9ab5d8 #d3e3f7'),
    'aluminum': ('vwxzW', '#7d8f96 #a9bcc2 #cfdee2 #ecf6f8 #ffffff'),
    'stone':    ('ABCDE', '#6b5f45 #968662 #c2b288 #e3d8b4 #f8f1d8'),
    'concrete': ('HIJMN', '#5f5d58 #85827b #aaa79f #c9c6be #e3e1da'),
    'bauxite':  ('PQRSU', '#4f1414 #85261f #b8402f #dd6d52 #f7a98d'),
    'quartz':   ('VXZ+*', '#7c4a72 #b57aa8 #e0aed3 #f6d8ee #ffffff'),
    'umbrite':  ('<>()=', '#2c0b4a #5a1c8c #8f3cd0 #bf7bf2 #ecd0ff'),
    'sulfur':   ('[]{}~', '#5f5a08 #99910f #cfc71f #f2ec55 #fffcbf'),
    'raw iron': ('!@$%&', '#6b4a38 #a07860 #c79c82 #e2c0a6 #f5e0cf'),
    'rubber':   ('kKLlj', '#15171b #343a44 #525a67 #7b8592 #a9b3bf'),
    'plastic':  ('TiOtu', '#12435c #1c6f95 #2fa3cc #74d3ee #d3f6ff'),
    'oil':      ('opyYF', '#0e0a10 #20161f #382a3a #66507a #b49fce'),
    'resin':    ('|-_^?', '#4a2f52 #7d5189 #b184bd #dcb9e3 #f9e9fc'),
    'board':    ('gGh', '#0b3820 #17683a #2b9a55'),
    'leaves':   (';:,`#', '#1d3b12 #33661c #4c9128 #78c043 #bdeb86'),
    'uranium':  ('ÀÁÂÃÄ', '#123d0e #2b7a1c #4fbf2a #94f25a #e2ffc4'),
}
COLORS = {'a': '#24272d'}  # the outline
for _letters, _colors in RAMPS.values():
    for _letter, _color in zip(_letters, _colors.split()):
        assert _letter not in COLORS, _letter
        COLORS[_letter] = _color


def art(*rows):
    """A texture written out as 16 rows of 16 letters; '.' is see-through."""
    assert len(rows) == 16 and all(len(r) == 16 for r in rows), [(i, len(r)) for i, r in enumerate(rows) if len(r) != 16]
    return {(x, y): c for y, r in enumerate(rows) for x, c in enumerate(r) if c != '.'}


def outline(pixels):
    """Adds a dark edge around a shape, so it stands out on any background."""
    edge = {(x + dx, y + dy) for x, y in pixels for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))}
    return {**{p: 'a' for p in edge}, **pixels}


def grid(f):
    """A texture from a function of x and y that gives a letter, or None for nothing."""
    return {(x, y): c for x in range(16) for y in range(16) if (c := f(x, y))}


def made_of(material, pixels):
    """The same drawing, made in iron, in another material."""
    swap = dict(zip(RAMPS['iron'][0], RAMPS[material][0]))
    return {p: swap.get(c, c) for p, c in pixels.items()}


def bar(profile, start=-13, end=13, tip=None):
    """A long thing lying diagonally. `profile` has one letter for each step across it."""
    half = len(profile) // 2
    def f(x, y):
        along, across = x - y, x + y - 15
        if start <= along <= end and abs(across) <= half:
            return (tip if tip and along >= end - 1 else profile)[across + half]
    return outline(grid(f))


# ---- shared shapes ----

# an elbow of pipe with copper flanges, and dots where it will go on
PIPE_PLANNER = art(
    '................',
    '.......uu.uu.uu.',
    '.......tt.tt.tt.',
    '................',
    '......2445......',
    '......cdfd......',
    '......cdfd......',
    '......cdfd......',
    '......cdfd......',
    '.3ddddddfd......',
    '.4fffffffd......',
    '.4ddddddcd......',
    '.2cccccccc......',
    '................',
    '................',
    '................',
)

BUILD_GUN = art(
    '................',
    '................',
    '................',
    '...aaaaaaaaa....',
    '..afffeeeeeda...',
    '..aed34ddddddaaa',
    '.aaec23ccccccuta',
    '.a4edcbbbbbcbuta',
    '.a3edcccccccbtTa',
    '.aaedd34dddcbaaa',
    '..aeccbaaaaaaa..',
    '..a4cbaa.a......',
    '..aecba.aa......',
    '..a3cba.........',
    '..adcba.........',
    '..aaaaa.........',
)

CONVEYOR_PLANNER = art(
    '................',
    '.......44.44.44.',
    '.......33.33.33.',
    '................',
    '......2445......',
    '......cKKc......',
    '......cleb......',
    '......cKKc......',
    '......cleb......',
    '.3ddddcKKc......',
    '.4KlKlKKKc......',
    '.4KeKeKKKb......',
    '.2cccccccc......',
    '................',
    '................',
    '................',
)

LUMP = art(
    '................',
    '.....aaaa.......',
    '....afeeda......',
    '...afeeeddaaa...',
    '..afeeedddaeea..',
    '..aeeeddccdfeda.',
    '.aeeeddcbdfeedca',
    '.aeddddccbeeddca',
    '.addaeedcbdddcca',
    'acdaffeedcbccba.',
    'acdaeeeddcbbba..',
    '.abcaeedddcbaa..',
    '..aacdddccbba...',
    '....accbbaa.....',
    '.....aaaa.......',
    '................',
)

CRYSTALS = art(
    '.......aa.......',
    '......afda......',
    '......afda......',
    '.....afedda.....',
    '.....afedda.aa..',
    '.aa..afedcaafda.',
    'afda.afedcaafdca',
    'afedaafedcafedca',
    'afedaafedcafedca',
    '.afedafedcafdca.',
    '.afedafedcafdca.',
    '..afedfedcfdca..',
    '..aeddfdcceccba.',
    '.abccdddcccbbba.',
    '..aabbbbbbbaaa..',
    '....aaaaaaa.....',
)

# drawn over stone or deepslate
VEIN = art(
    '................',
    '..dd......de....',
    '.dfec....dfec...',
    '.cecb....cecb...',
    '..cb......cb....',
    '.....dd.......d.',
    '....dfec.....dfe',
    '....ceecb....cec',
    '.....ccb......b.',
    '.de.......de....',
    'dfec.....dfeec..',
    'cecb.....ceecb..',
    '.cb...de..ccb...',
    '.....dfec.......',
    '.....cecb....de.',
    '......cb.....cb.',
)

# splinters like the power shard
SHARD_VEIN = art(
    '................',
    '..ee.......fe...',
    '..dfe.....fed...',
    '...dfe...fed....',
    '....dfe..edc....',
    '.....dc..c...f..',
    '............fe..',
    '.f.........fed..',
    '.ef...ee...edc..',
    '.def..dfe..dc...',
    '..dec..dfe......',
    '...cb...dfe.....',
    '.........dfe.fe.',
    '...fee....dcfed.',
    '..feddc.....edc.',
    '..edcb......dc..',
)

# ---- iron ----

# a plain sheet with a hole in each corner
IRON_PLATE = art(
    '................',
    '................',
    '..aaaaaaaaaaaa..',
    '.affffffffffffa.',
    '.afeeeeeeeffeda.',
    '.afeaeeeeffeada.',
    '.afeeeeeffeedda.',
    '.afeeeeffeeddda.',
    '.afeeeffeedddda.',
    '.afeeffeeddddda.',
    '.afeaeeeddddada.',
    '.afeeeeddddddda.',
    '.acccccccccccca.',
    '.abbbbbbbbbbbba.',
    '..aaaaaaaaaaaa..',
    '................',
)

REINFORCED_IRON_PLATE = art(
    '................',
    '.aaaaaaaaaaaaaa.',
    '.afeeeeeeeeeeda.',
    '.aefcbeeeebfcca.',
    '.aecdcbddbcdbca.',
    '.aebccaaaacbdca.',
    '.aedbaffeeabdca.',
    '.aeddafeedadcca.',
    '.aeddaeeddadcca.',
    '.aedbaeddcabcca.',
    '.aebccaaaacbcca.',
    '.aecdcbccbcdbca.',
    '.aefcbccccbfcca.',
    '.adccccccccccba.',
    '.aaaaaaaaaaaaaa.',
    '................',
)


def screw():
    def f(x, y):
        along, across = x - y, x + y - 15            # from the tip at the bottom left to the head at the top right
        if 5 <= along <= 9 and abs(across) <= 5:
            return 'f' if along >= 8 else 'e' if across < -1 else 'd' if across < 3 else 'c'
        if -12 <= along < 5:
            thread = along % 4 < 2
            if abs(across) <= (3 if thread else 1) and abs(across) <= (along + 13) / 2:
                return 'bc'[across < 0] if not thread else 'f' if across < -1 else 'd' if across < 2 else 'c'
    return outline(grid(f))


def rotor():
    """A shaft through a drum of iron plates, held by bolts."""
    def f(x, y):
        along, across = x - y, x + y - 15
        if abs(along) <= 6 and abs(across) <= 7 - (abs(along) == 6):
            shade = 0 if across < -4 else 1 if across < 0 else 2 if across < 4 else 3
            if abs(along) >= 5: return 'fedc'[shade]
            return 'f' if along == 0 and across % 4 == 3 else 'edcb'[shade] if along % 4 < 2 else 'cbbb'[shade]
        if abs(along) <= 14 and abs(across) <= 1: return 'fec'[across + 1]
    return outline(grid(f))


MODULAR_FRAME = art(
    'aaaaa......aaaaa',
    'afeeaaaaaaaafeea',
    'aeddffffffffedca',
    'aedcddddddddccba',
    'aaceaaaaaaaadcaa',
    '.afdcea..aecdca.',
    '.afdaceaaecadca.',
    '.afda.aeda.adca.',
    '.afda.adca.adca.',
    '.afdaecaaceadca.',
    '.afdeca..aceeca.',
    'aafdaaaaaaaadcaa',
    'afeeffffffffeeea',
    'aeddccccccccedca',
    'aedcaaaaaaaaecba',
    'aaaaa......aaaaa',
)

# ---- copper and aurite ----

WIRE = art(
    '..aaaaaaaaaaaa..',
    '.affeeeeeeeddca.',
    '.aeddddddddccba.',
    '..aaaaaaaaaaaa..',
    '...a45544332a...',
    '...a23322211a...',
    '...a45544332a...',
    '...a23322211a...',
    '...a45544332aaa.',
    '...a23322211a43a',
    '...a45544332aa3a',
    '...a23322211a32a',
    '..aaaaaaaaaaaaa.',
    '.affeeeeeeeddca.',
    '.aeddddddddccba.',
    '..aaaaaaaaaaaa..',
)

CABLE = art(
    '....aaaaaaa.....',
    '..aajjjjjlkaa...',
    '.ajllllllllLka..',
    '.ajlKKKKKKKlLa..',
    'ajlKjllllLkKlLa.',
    'ajlKlkkkkkLKlLa.',
    'ajlKla...aLKlLa.',
    'ajlKla...aLKlLa.',
    'ajlKla...aLKlLa.',
    'ajlKlaaaaaLKlLa.',
    'ajlKlLLLLLLKlLa.',
    '.alLKKKKKKKlLLaa',
    '.aLlLLLLLLLLajla',
    '..aaKKKKKKKaajla',
    '....aaaaaaa.a54a',
    '............a32a',
)

# a sheet coming off a roll
COPPER_SHEET = art(
    '................',
    '.aaaaaaaaaaaaaa.',
    'a44555555544433a',
    'a34444444443332a',
    'a23333333333221a',
    '.a111111111111a.',
    '.a444444455443a.',
    '.a444444554433a.',
    '.a444445544333a.',
    '.a444455443333a.',
    '.a444554433333a.',
    '.a445544333333a.',
    '.a455443333332a.',
    '.a222222222221a.',
    '..aaaaaaaaaaaa..',
    '................',
)


def aurite_wire():
    """A bundle of fine strands twisted together."""
    def f(x, y):
        along, across = x - y, x + y - 15
        if 8 <= abs(along) <= 13: return '9' if across in (-4, 0, 4) else '8' if across in (-3, 1, 5) else None
        if abs(along) < 3 and abs(across) <= 5: return 'edc'[(across + 5) // 4]
        if abs(along) < 8 and abs(across) <= 5: return '09876'[min(4, (along + 2 * across) % 8 // 2 + (across > 2))]
    return outline(grid(f))


# ---- steel ----

ENCASED_BEAM = art(
    '................',
    '..aaaaaaaaaaaaaa',
    '.aNNNNNNNNNNNMIa',
    'aNNNNNNNNNNNMIIa',
    'aaaaaaaaaaaaaJIa',
    'aMMNMMMMMJMMaJIa',
    'aMssssssssrMaJIa',
    'aNrrrsrqqqqJaJIa',
    'aMMMJsrqJMMMaJIa',
    'aMJMMsrqMMJMaJIa',
    'aMMMMsrqMMMJaJIa',
    'aMssssrrrrrMaIIa',
    'aJrrqqqqqqnJaIa.',
    'aJJJMJJJJJJJaa..',
    'aaaaaaaaaaaaa...',
    '................',
)

HEAVY_FRAME = art(
    'aaaaaaaaaaaaaaaa',
    'assrrrrrrrrrrqna',
    'asrqqqqqqqqqqqna',
    'arqNMMMrqMMMJqna',
    'arqMMMJrqMMJJqna',
    'arqMMJJrqMJJJqna',
    'arqMJafffffaJqna',
    'arrrrfeddddcqqna',
    'arqqqfdaaaacnnna',
    'arqNMfdaaaacJqna',
    'arqMMfddcccbJqna',
    'arqMJabbbbbaIqna',
    'arqMJJJrqJJIIqna',
    'aqqqqqqqqqqqqqna',
    'annnnnnnnnnnnnma',
    'aaaaaaaaaaaaaaaa',
)


def steel_pipe():
    """Wide, with a dark opening at the end."""
    def f(x, y):
        along, across = x - y, x + y - 15
        if abs(across) > 5 or along < -9 or along > 9 - (abs(across) > 3): return None
        if along >= 5 + (abs(across) > 2): return 'a' if abs(across) <= 3 and along < 9 else 's'
        return 'rssrrqqqnnn'[across + 5]
    return outline(grid(f))


def steel_framework():
    """The edges of a cube."""
    corners = [(7.5, 1), (13.8, 4.3), (13.8, 11), (7.5, 14.3), (1.2, 11), (1.2, 4.3)]
    middle = (7.5, 7.6)
    lines = [(corners[i], corners[(i + 1) % 6], 'srqnnr'[i]) for i in range(6)]
    lines += [(middle, corners[1], 's'), (middle, corners[3], 'q'), (middle, corners[5], 's')]
    def near(x, y, a, b):
        dx, dy = b[0] - a[0], b[1] - a[1]
        t = max(0, min(1, ((x - a[0]) * dx + (y - a[1]) * dy) / (dx * dx + dy * dy)))
        return hypot(x - a[0] - t * dx, y - a[1] - t * dy)
    def f(x, y):
        if min(hypot(x - cx, y - cy) for cx, cy in corners + [middle]) < 1.3: return 'f'  # iron joints
        for a, b, c in reversed(lines):
            if near(x, y, a, b) < .85: return c
    return outline(grid(f))


def stator():
    """A steel ring with copper windings on the inside."""
    def f(x, y):
        dx, dy = x - 7.5, y - 7.5
        r, light = hypot(dx, dy), -(dx + dy)
        if 5.2 < r < 7.6: return 's' if light > 5 else 'r' if light > 0 else 'q' if light > -6 else 'n'
        if 2.4 < r <= 5.2:
            return 'a' if (atan2(dy, dx) / pi * 4 + .5) % 1 < .25 else '5' if r > 4.2 and light > 0 else '4' if light > 0 else '3'
    return outline(grid(f))


MOTOR = art(
    '................',
    '....aaaaaa......',
    '....aedcba......',
    '..aaaaaaaaaaa...',
    '.aqa555555aeda..',
    '.aqa434343aeca..',
    '.asa434343aeda..',
    'aera434343aecaaa',
    'afra434343aedffa',
    'aeqa434343aeccca',
    '.aqa434343aecaaa',
    '.ana323232adba..',
    '.ana222222adba..',
    '..aaaaaaaaaaa...',
    '..aeda..aeda....',
    '..aaaa..aaaa....',
)

# ---- concrete and quartz ----

CONCRETE = art(
    '................',
    '................',
    '...aaaaaaaaaaaa.',
    '..aNNNNNNNNNNNIa',
    '.aNNNMNNNNNMNIIa',
    'aNNNNNNMNNNNIIIa',
    'aaaaaaaaaaaaJIIa',
    'aMMMMJMMMMMaJIIa',
    'aMNMMMMMMJMaJIIa',
    'aMMMMMMNMMMaJIIa',
    'aJMMJMMMMMJaJIa.',
    'aMMMMMMMJMMaIa..',
    'aJJMJJJJJJJaa...',
    'aaaaaaaaaaaa....',
    '................',
    '................',
)


def silica():
    """A heap of fine grains."""
    def f(x, y):
        top = 5 + (x - 7.5) ** 2 / 6 + (x % 3 == 0) * .6
        if top <= y <= 13 and 1 <= x <= 14:
            grain = (x * 7 + y * 11 + x * y) % 9
            return 'Z' if grain == 0 or y == 13 else '+' if grain < 3 or x + y > 18 else '*'
    return outline(grid(f))


CRYSTAL_OSCILLATOR = art(
    '................',
    '...aaaaaaaaaa...',
    '..afeeeeeeeeda..',
    '..aedddddddcba..',
    '...aaaaaaaaaa...',
    '.aaa.a**Za.aaa..',
    'aela.a*+Za.alea.',
    'adla.a*+Xa.aldca',
    'adla.a*+Xa.aldca',
    'aela.a*+Xa.alea.',
    '.aaa.a+ZXa.aaa..',
    '...aaaaaaaaaa...',
    '..afeeeeeeeeda..',
    '..aedddddddcba..',
    '...aaaaaaaaaa...',
    '....a5a..a5a....',
)

# ---- electronics ----

CIRCUIT_BOARD = art(
    '................',
    '.gggggggggggggg.',
    '.ghhhhhhhhhhhGg.',
    '.gh9GGeGGGeG9Gg.',
    '.ghG7ekkkkkkeGg.',
    '.ghGGGkLLLKkGGg.',
    '.gh77ekLKKKke7g.',
    '.ghGGGkLKKKkGGg.',
    '.ghG7ekKKKKkeGg.',
    '.ghG7GkkkkkkG7g.',
    '.ghG9GeGGGeGG7g.',
    '.gh44GG9777GdGg.',
    '.gh33GGGGGGGcGg.',
    '.gG9G9G9G9G9GGg.',
    '.gg9g9g9g9g9ggg.',
    '................',
)

# a chip on a copper base, with aurite pins
AI_LIMITER = art(
    '...90.90.90.90..',
    '...87.87.87.87..',
    '.aaaaaaaaaaaaaa.',
    '9a555555554443a9',
    '8a5aaaaaaaaaa3a7',
    '.a4akKKKKKKka3a.',
    '9a4aK999998Ka3a9',
    '8a4aK9uuuO7Ka3a7',
    '.a4aK9utOO7Ka2a.',
    '9a4aK9uOOi7Ka2a9',
    '8a3aK877776Ka2a7',
    '.a3akKKKKKKka2a.',
    '9a3aaaaaaaaaa2a9',
    '8a333222222211a7',
    '.aaaaaaaaaaaaaa.',
    '...87.87.87.87..',
)

COMPUTER = art(
    '................',
    '.aaaaaaaaaaaaaa.',
    '.afeeeeeeeeeeda.',
    '.aeaaaaaaaaaaca.',
    '.aeaTTTTTTTTaca.',
    '.aeaTuuTtttTaca.',
    '.aeaTTTTTTTTaca.',
    '.aeaTtttttTTaca.',
    '.aeaTuTttTTTaca.',
    '.aeaaaaaaaaaaca.',
    '.adcccccccchcba.',
    '.aaaaaaaaaaaaaa.',
    '.....adccba.....',
    '.aaaaaaaaaaaaaa.',
    'afcfcfcfcfcfcfda',
    'aaaaaaaaaaaaaaaa',
)

HIGH_SPEED_CONNECTOR = art(
    '...aaaaaaaaaa...',
    '...a0a0aa0a0a...',
    '...a9a9aa9a9a...',
    '...a8a8aa8a8a...',
    '.aaaaaaaaaaaaaa.',
    '.ajllllllllllLa.',
    '.ajhhhhhhhhhhLa.',
    '.ajh9G9GG9G9hLa.',
    '.ajhGGGGGGGGhLa.',
    '.alllllllllllKa.',
    '..aaLLLLLLLLaa..',
    '....aaaaaaaa....',
    '.....ajlLa......',
    '.....ajlLa......',
    '.....ajlLaa.....',
    '......ajlLa.....',
)


def power_wire():
    """A cable with a plug on each end."""
    def f(x, y):
        middle = 7.5 - 4 * sin((x - 7.5) / 4.2)
        if 3 <= x <= 12:
            d = y - middle
            return 'j' if -1.6 < d <= -.5 else 'l' if -.5 < d <= .5 else 'L' if .5 < d <= 1.6 else None
        near = 10.5 if x < 8 else 4.5
        if abs(y - near) < 3: return 'f' if y < near - 1 else 'e' if y < near + 1 else 'c'
    pixels = grid(f)
    for x in (0, 15): pixels = {p: c for p, c in pixels.items() if p[0] != x or p[1] % 2}
    return outline(pixels)


# ---- aluminum ----

ALUMINUM_CASING = art(
    '................',
    '....aaaaaaaa....',
    '..aaWWWWWWWzaa..',
    '.aWWwvvvvvvwzxa.',
    '.aWwvaaaaaavwxa.',
    '.azWwvvvvvvwxwa.',
    '.azzWWWWWWWxwwa.',
    '.azWzzzxxxxwwva.',
    '.azWzzzxxxxwwva.',
    '.aaaaaaaaaaaaaa.',
    '.azWzzzxxxxwwva.',
    '.azWzzzxxxxwwva.',
    '.axWzzzxxxxwwva.',
    '..aaxxxxwwwvaa..',
    '....aaaaaaaa....',
    '................',
)

# torn offcuts in a heap
ALUMINUM_SCRAP = art(
    '................',
    '......aaa.......',
    '.....aWWzaa.....',
    '....aWWzzxxa....',
    '....azzzxxwa....',
    '..aaaazxxwaaaa..',
    '.aWWWzaawaWzzxa.',
    '.aWWzzxaaWWzxxa.',
    '..azzxxaWWzxxwa.',
    '..aaxxwaazxxwa..',
    '.aWWaaaWWaawwaa.',
    'aWWzzxaWWzzaaWza',
    'azzzxxazzzxxaxxa',
    'aazxxwazxxxwaxwa',
    '..aawvaaxxwvavva',
    '....aa..aaaaaaa.',
)

# an aluminum sheet on a copper one
ALCLAD_SHEET = art(
    '................',
    'aaaaaaaaaaaaa...',
    'aWWWWWWWWWWxa...',
    'aWzzzzzzWWxxa...',
    'aWzzzzzWWxxxaaa.',
    'aWzzzzWWxxxxa44a',
    'aWzzzWWxxxxxa43a',
    'aWzzWWxxxxxxa43a',
    'aWzWWxxxxxxwa33a',
    'azWWxxxxxxwwa33a',
    'aWWxxxxxxwwwa33a',
    'axxxxwwwwwwva32a',
    'aaaaaaaaaaaaa32a',
    '...a44433333322a',
    '...a22222222222a',
    '...aaaaaaaaaaaaa',
)

# ---- umbrite and plastic ----


def power_shard():
    """One long splinter with a bright edge."""
    def f(x, y):
        along, across = (x + 15 - y) / 2, x - (15 - y)
        half = min(along - 0.5, (14.5 - along) * 1.6, 4)
        if abs(across) > half: return None
        return '=' if abs(across) < 1 else ')' if across < -half + 2 else '>' if across < 0 else '(' if across > half - 1.5 else '<' if across > 2 else '('
    return outline(grid(f))


def umbrite_fluctuator():
    """A glowing core held by a metal ring."""
    def f(x, y):
        dx, dy = x - 7.5, y - 7.5
        r, light = hypot(dx, dy), -(dx + dy)
        if r < 3.6: return '=' if r < 1.5 else ')' if light > 0 else '('
        if min(abs(dx), abs(dy)) < 1 and r < 5.8: return '>'
        if 5.4 < r < 7.6: return 'f' if light > 5 else 'e' if light > 0 else 'd' if light > -6 else 'c'
    return outline(grid(f))


# a jerrycan with a handle, a cap, and a window that shows the fluid
CANISTER = outline(art(
    '................',
    '....ttttt.ee....',
    '...tO...tOde....',
    '...tO...tOtt....',
    '..tttttttttttO..',
    '..tuuuuuuuuuOO..',
    '..tu.......OOi..',
    '..tu.......OOi..',
    '..tu.......OOi..',
    '..tu.......OOi..',
    '..tu.......OOi..',
    '..tu.......OOi..',
    '..tuOOOOOOOOOi..',
    '..tOOOOOOOOOii..',
    '..OiiiiiiiiiiT..',
    '................',
))
CANISTER_WINDOW = {(x, y): 'W' for x in range(4, 11) for y in range(6, 12)}
CANISTER = {p: c for p, c in CANISTER.items() if p not in CANISTER_WINDOW}

# two tanks with nozzles, joined by a harness
# a rubber bag with alclad corners and an umbrite clasp that glows
DIMENSIONAL_BAG = outline(art(
    '................',
    '.....LLLLL......',
    '....LL...LL.....',
    '....L.....L.....',
    '..wwLLLLLLLww...',
    '..zwlljjjllwz...',
    '.KLLLLLLLLLLLK..',
    '.KLl<(((((<lLK..',
    '.KLl()===)(lLK..',
    '.KLl(=)(<=(lLK..',
    '.KLl()===)(lLK..',
    '.KLl<(((((<lLK..',
    '.wKLLLLLLLLLKw..',
    '.zwKKKKKKKKKwv..',
    '..vvkkkkkkkvv...',
    '................',
))

# an alclad cube with an umbrite core and arrows pointing out of its corners: room for more kinds
DIMENSIONAL_EXPANSION = outline(art(
    '................',
    '.==........==...',
    '.=)........)=...',
    '..)xxxxxxxx)....',
    '...xWWWWWWzx....',
    '...xW<<<<<zx....',
    '...xW<(()<zx....',
    '...xW<()=<zx....',
    '...xW<(()<zx....',
    '...xW<<<<<zx....',
    '...xzzzzzzwx....',
    '..)xxxxxxxx)....',
    '.=)........)=...',
    '.==........==...',
    '................',
    '................',
))

# an alclad press squeezing an umbrite core from above and below: more stacks of each kind
DIMENSIONAL_COMPRESSOR = outline(art(
    '................',
    '..vwxxxxxxxwv...',
    '..wzWWWWWWWzw...',
    '..vwxxxxxxxwv...',
    '......=)=.......',
    '.......)........',
    '....<<<<<<<.....',
    '....<(()(=<.....',
    '....<=()((<.....',
    '....<<<<<<<.....',
    '.......)........',
    '......=)=.......',
    '..vwxxxxxxxwv...',
    '..wzWWWWWWWzw...',
    '..vwxxxxxxxwv...',
    '................',
))

# an alclad wrench whose jaw holds a glowing umbrite core
DIMENSIONAL_WRENCH = outline(art(
    '................',
    '..........xx....',
    '.........xWzx...',
    '........xz.<(x..',
    '........xz.(=x..',
    '.........xzzx...',
    '........xWzx....',
    '.......xWzx.....',
    '......xWzx......',
    '.....xWzx.......',
    '....xWzx........',
    '...xWzx.........',
    '..xWzx..........',
    '..xzx...........',
    '...x............',
    '................',
))

# a pair of boots with a curved blade at the back
BLADE_RUNNERS = outline(art(
    '................',
    '................',
    '..WWWx...WWWx...',
    '..zxxw...zxxw...',
    '..zxxw...zxxw...',
    '..((((...((((...',
    '..zxxw)..zxxw)..',
    '..zxxw.).zxxw.).',
    '..zxxw.).zxxw.).',
    '.zzxxw.)zzxxw.).',
    'zzxxww)zzxxww)..',
    'z===ww)z===ww)..',
    'vvvvvv.vvvvvv...',
    '................',
    '................',
    '................',
))

# a chest plate with two rings that hover
HOVER_PACK = outline(art(
    '................',
    '...zzx....zxw...',
    '..zWxxw..zxxwv..',
    '..zxxxwwwxxxwv..',
    '..zxx<(((<xxwv..',
    '..zx<()))(<xwv..',
    '..zx()===)(xwv..',
    '..zx()=W=)(xwv..',
    '..zx()===)(xwv..',
    '..zx<()))(<xwv..',
    '..zxx<(((<xxwv..',
    '..vwwwwwwwwwvv..',
    '..4)(4....4)(4..',
    '..<==<....<==<..',
    '...))......))...',
    '................',
))

JETPACK = outline(art(
    '................',
    '..eed......eed..',
    '.eeddc....eeddc.',
    '.eTTdc....eTTdc.',
    '.etOic.jj.etOic.',
    '.etOicljjKetOic.',
    '.etOicl..KetOic.',
    '.etOicljjKetOic.',
    '.etOic.jj.etOic.',
    '.etOiclKKKetOic.',
    '.eTTdc....eTTdc.',
    '.eeddc....eeddc.',
    '..kkk......kkk..',
    '..dcb......dcb..',
    '.ddccb....ddccb.',
    '................',
))

# a stack of sheets
PLASTIC = art(
    '................',
    '................',
    '...aaaaaaaaaaa..',
    '..auuuuuuuuuuia.',
    '.auuuuuuuuuuiia.',
    '.aaaaaaaaaaaiaa.',
    '.attttttttOOaua.',
    '.aaaaaaaaaaauia.',
    '.auuuuuuuuuuiaa.',
    '.attttttttOOaua.',
    '.aaaaaaaaaaauia.',
    '.auuuuuuuuuuiia.',
    '.attttttttOOia..',
    '.aOOOOOOOOOOa...',
    '..aaaaaaaaaa....',
    '................',
)


def rubber():
    """A thick ring."""
    def f(x, y):
        r, light = hypot(x - 7.5, y - 7.5), 15 - x - y
        if 2.6 < r < 7: return 'j' if abs(r - 4.6) < 0.8 and light > 3 else 'l' if light > 4 else 'L' if light > -4 else 'K'
    return outline(grid(f))


def polymer_resin():
    """A heap of pellets."""
    pixels = {}
    for cx, cy in ((7.5, 4), (4.5, 7.5), (10.5, 7.5), (2.5, 11.5), (7.5, 11.5), (12.5, 11.5)):
        pellet = outline(grid(lambda x, y: None if hypot(x - cx, y - cy) > 2.1 else '_-^?'[min(3, max(0, round(1.5 - (x - cx) + (y - cy) * -1)))]))
        pixels |= pellet
    return pixels


# a pressed block of coal with sulfur in it
BIOMASS = art(
    '................',
    '................',
    '................',
    '.......aa.......',
    '......a`#a..aa..',
    '..aa.a,``,aa`#a.',
    '.a`#a,,`,:,,`,a.',
    '.a,`,:a,,::a,:a.',
    '..a:,::a,:a,::a.',
    '..a,`,,:a:,`,a..',
    '.a,``,::,:,``,a.',
    '.a:,,:;:,:;:,:a.',
    '..a;::;;:;;::;a.',
    '...a;;;;;;;;;a..',
    '....aaaaaaaaa...',
    '................',
)

SOLID_BIOFUEL = art(
    '................',
    '................',
    '................',
    '....aaaaaaaa....',
    '...a#``#``#`a...',
    '..a`,``,``,`,a..',
    '.aaaaaaaaaaaa,a.',
    '.a`#`#``#`#`a:a.',
    '.a,`,`,,`,`,a:a.',
    '.a,,,,,,,,,,a:a.',
    '.a`,``,``,`,a;a.',
    '.a,,,,,,,,,,a;a.',
    '.a::::::::::aa..',
    '.aaaaaaaaaaaa...',
    '................',
    '................',
)

BLACK_POWDER = art(
    '................',
    '................',
    '................',
    '................',
    '................',
    '.......aa.......',
    '.....aaLlaa.....',
    '....aLl{lLKa....',
    '...aLLlLLLKka...',
    '..aLl{LLlL]Kka..',
    '..aLLLlLLLLKka..',
    '.aLlL]LLL{LKKka.',
    '.aKLLLLlLLKKkka.',
    '..akKKKKKKKkka..',
    '...aaaaaaaaaa...',
    '................',
)

DETONATOR = art(
    '........a.......',
    '.......a4a......',
    '.......a3a......',
    '.......a3a......',
    '....aaaa2aaaa...',
    '...afeeeeeedca..',
    '...aeaaaaaadca..',
    '...aeaWzWadbca..',
    '...aeazWxadbca..',
    '...aeaxxvadbca..',
    '...aeaaaaaadca..',
    '...aedddddddca..',
    '...aed3ddd4dca..',
    '...adcccccccba..',
    '....aaaaaaaaa...',
    '................',
)

# a trowel of iron plate, on an iron rod
CONSTRUCTION_TOOL = art(
    '................',
    '.........aaa....',
    '........afffa...',
    '.......affeeea..',
    '......afffeedda.',
    '.....affeeeddca.',
    '....afeeeddcca..',
    '....aeeedddca...',
    '.....aedddca....',
    '......adcca.....',
    '.....acaaa......',
    '....acda........',
    '...acda.........',
    '..aedca.........',
    '..accda.........',
    '...aaa..........',
)

# a concrete case with a glowing window
URANIUM_CELL = outline(art(
    '................',
    '.....JJJJJJ.....',
    '....JMMMMMMJ....',
    '....JIIIIIIJ....',
    '....JMÂÂÂÂMJ....',
    '....JMÂÄÄÂMJ....',
    '....JMÂÄÄÂMJ....',
    '....JIÁÂÂÁIJ....',
    '....JMÂÄÄÂMJ....',
    '....JMÂÄÄÂMJ....',
    '....JMÁÂÂÁMJ....',
    '....JIIIIIIJ....',
    '....JMMMMMMJ....',
    '.....JJJJJJ.....',
    '................',
    '................',
))

COMPACTED_COAL = art(
    '................',
    '................',
    '...aaaaaaaaaa...',
    '..ajljllljljLa..',
    '..alllLllllLLa..',
    '.alljlll{llLLLa.',
    '.aLaaaaaaaaaaLa.',
    'aLLLLLLLLLLLLLKa',
    'aLL{}LLLLL[LLLKa',
    'aLL[{LLL{}LLLKKa',
    'aLLLLLLL[{LLLKKa',
    'aLLL{LLLLLLL}KKa',
    'aLLLLLL}LLLK[Kka',
    'aKKKKKKKKKKKKkka',
    '.aaaaaaaaaaaaaa.',
    '................',
)

# Compacted Coal's block, pressed from Solid Biofuel
COMPACTED_BIOFUEL = {p: {'k': ';', 'K': ':', 'L': ',', 'l': '`', 'j': ':', '{': '#', '}': '`', '[': '#'}.get(c, c) for p, c in COMPACTED_COAL.items()}

# ---- tools ----

NODE_SCANNER = art(
    '..........a.....',
    '.........aYa....'.replace('Y', '3'),
    '..........a.....',
    '..aaaaaaaaeaaa..',
    '.afeeeeeeeeedca.',
    '.aeaaaaaaaaaaca.',
    '.aeaggggGgggaca.',
    '.aeagGggGgGgaca.',
    '.aeagggghgggaca.',
    '.aeaGGGhuhGGaca.',
    '.aeagggghgggaca.',
    '.aeagGggGgGgaca.',
    '.aeaaaaaaaaaaca.',
    '.aecc3ccchcccca.'[:16],
    '.adccccccccccba.',
    '..aaaaaaaaaaaa..',
)

# the Mk.2: steel, with an umbrite screen and tip
NODE_SCANNER_MK2 = {p: {'b': 'm', 'c': 'n', 'd': 'q', 'e': 'r', 'f': 's', 'g': '(', 'G': ')', 'h': '=', 'u': '>', '3': '='}.get(c, c) for p, c in NODE_SCANNER.items()}

# a steel horseshoe with quartz tips and aurite wire around both arms
ITEM_MAGNET = art(
    '................',
    '.aaaaa....aaaaa.',
    '.a+*Za....a+*Za.',
    '.aZ+Xa....aZ+Xa.',
    '.aZZXa....aZZXa.',
    '.aaaaa....aaaaa.',
    '.asrqa....asrqa.',
    '.asrqa....asrqa.',
    '.a098a....a098a.',
    '.asrqa....asrqa.',
    '.a098a....a098a.',
    '.asrqqaaaasrrqa.',
    '..asrrrrrrrrqa..',
    '..aaqrrrrrqqaa..',
    '....aaqqqqaa....',
    '......aaaa......',
)

# a leather belt with an iron buckle, and a pouch on each side with a tool in it
TOOL_BELT = art(
    '................',
    '..aaa......aa...',
    '..aea.....afea..',
    '..ada.....aeda..',
    '..ada......ada..',
    '.aaaaa....aaaaa.',
    '.a%$@a....a%$@a.',
    'aaaaaaaaaaaaaaaa',
    'a&%%%aefeea%%%&a',
    'a$$$$aeaaea$$$$a',
    'a@@@@acddca@@@@a',
    'aaaaaaaaaaaaaaaa',
    '.a%$@a....a%$@a.',
    '.a$$@a....a$$@a.',
    '.aaaaa....aaaaa.',
    '................',
)

def along(f):
    """A long thing lying diagonally, from a function of the place along it (-15 to 15) and across it."""
    return outline(grid(lambda x, y: f(x - y, x + y - 15)))


def power_drill(bit=None, body=None):
    """An iron drill with a spiral groove, a copper coil and a grip. The Mk.2 has another metal for the bit and the body."""
    def f(a, c):
        if 2 <= a <= 13: return None if abs(c) > (14 - a) / 2.4 else 'b' if (a + c) % 8 in (1, 2) else 'fedcc'[min(4, max(0, c + 2))]
        if 0 <= a < 2: return '54321'[(c + 4) // 2] if abs(c) <= 4 else None
        if -8 <= a < 0: return 'feedccb'[c + 3] if abs(c) <= 3 else 'b' if -7 <= a <= -5 and 3 < c <= 8 else None
        if -11 <= a < -8: return 'c' if abs(c) <= 1 else None
    drill = along(f)
    if bit: drill = {(x, y): made_of(bit if x - y >= 2 else body, {0: c})[0] for (x, y), c in drill.items()}
    return drill


def chainsaw():
    """A blade with a dark chain and teeth, an iron body with a copper cable, a handle on top and a rubber grip."""
    def f(a, c):
        if 0 <= a <= 13:
            if abs(c) <= 1: return 'c' if a == 13 else 'e' if c <= 0 else 'd'
            if abs(c) == 2: return 'k' if a % 2 else 'L'
            if abs(c) == 3 and a % 3 == 1: return 'k'
            return None
        if -7 <= a < 0 and abs(c) <= 3: return '3' if c == 3 else 'feddcb'[c + 3] if c < 3 else None
        if -6 <= a <= -1 and -7 <= c <= -4: return 'd' if c == -7 or a in (-6, -1) else None
        if -10 <= a < -7 and abs(c) <= 1: return 'K'
    return along(f)


def rebar_gun():
    """A barrel with an iron rod sticking out, a tank below it and a grip."""
    def f(a, c):
        if 7 < a <= 13: return 'f' if c == 0 else 'c' if c == 1 else None
        if -9 <= a <= 7 and abs(c) <= 2: return 'b' if a in (-3, -2, 4, 5) else 'feedc'[c + 2]
        if -9 <= a <= -6 and 2 < c <= 8: return 'b' if a < -7 else 'c'
        if -2 <= a <= 3 and 2 < c <= 4: return 'd' if c == 3 else 'b'
    return along(f)


def blast_charge():
    """A short steel pipe packed with black powder, a sulfur light at one end and a spike at the other."""
    def f(a, c):
        if -6 <= a <= 5 and abs(c) <= 3:
            if a in (-6, 5): return 'm'
            if -1 <= a <= 1: return 'kKLLLKk'[c + 3]
            return 'nqrsrqn'[c + 3]
        if 6 <= a <= 8 and abs(c) <= 2: return '~}{]['[c + 2] if a < 8 else '}'
        if -10 <= a < -6 and abs(c) <= (0 if a < -8 else 1): return 'q'
    return along(f)


def rebar(charge=False):
    """A ribbed steel rod, with a charge of sulfur at its end if it explodes."""
    def f(a, c):
        if charge and 6 <= a <= 12 and abs(c) <= (3 if a <= 9 else 13 - a): return 'n' if a in (6, 9) else '~}}{]]['[c + 3]
        if abs(a) <= 12 and abs(c) <= 1: return 'm' if a % 4 == 0 else 'srq'[c + 1]
    return along(f)


def crystal():
    """Solid crystal for a resource node: a bright cross with crystals growing out of its corners. One corner is drawn, the rest mirror it."""
    corner = ('bccbcbbc',
              'cdccbcbd',
              'ccedcccd',
              'bcdfdcce',
              'cbcdedde',
              'bccddfde',
              'bbccddef',
              'cddeeeff')
    def f(x, y):
        shade = 'bcdef'.index(corner[min(y, 15 - y)][min(x, 15 - x)])
        dark = (x > 8 or y > 8) and (x + y) % 3 == 0  # light comes from the top left
        return 'bcdef'[max(shade - dark, 0)]
    return grid(f)


def oil_seep():
    """Thick rings around the spot where the oil comes up, with a sheen."""
    def f(x, y):
        r = hypot(x - 7.5, y - 7.5) + 0.7 * sin(3 * atan2(y - 7.5, x - 7.5))
        ring = r % 3.2
        if ring < 0.9: return 'F' if x + y < 12 and r > 1 else 'Y'
        return 'y' if ring < 1.8 else 'p' if ring < 2.7 else 'o'
    return grid(f)


def blueprint(drawing):
    """A sheet of blue paper, curled at one corner, with white lines on it."""
    def f(x, y):
        if not (1 <= x <= 14 and 1 <= y <= 14) or x + y > 26:
            return None
        if x in (1, 14) or y in (1, 14) or x + y == 26:
            return 'a'
        if x + y >= 24:
            return 'W' if x + y == 24 else 'z'  # the curl
        if drawing[y - 2][x - 2] == '#':
            return 'W'
        return 'i' if x in (2, 13) or y in (2, 13) else 'T'
    return grid(f)


def hard_drive():
    """A metal case with a round disc showing, and the arm that reads it."""
    def f(x, y):
        if not (2 <= x <= 13 and 1 <= y <= 14):
            return None
        if x in (2, 13) or y in (1, 14):
            return 'a'
        r = hypot(x - 7, y - 6)
        if x - 7 == 6 - y + 5 and 8 <= x <= 11 or (x, y) == (11, 11): return '3'  # the arm
        if r < 1.2: return 'c'
        if r < 4.4: return 'f' if x - y in (0, 1, 2) else 'e' if x + y < 13 else 'd'
        if y == 13: return '4' if x % 2 else 'b'
        return 'r' if x == 3 or y == 2 else 'n'
    return grid(f)


# a machine with a belt on either side
PLAN = ('............',
        '............',
        '...######...',
        '...#....#...',
        '...#.##.#...',
        '####.##.####',
        '...#....#...',
        '####....####',
        '...######...',
        '............',
        '............',
        '............')


# ---- raw quartz and bauxite, steel and alclad gear (ingots use the vanilla iron ingot, tinted) ----

RAW_QUARTZ = art(
    '................',
    '.........aa.....',
    '........a*+a....',
    '...aa...a+Za.aa.',
    '..a*+a..a+ZXa*+a',
    '..a+Za.a*+ZXa+Za',
    '..a+ZXaa+ZXVa+Xa',
    '...a+ZXa+ZXVZXa.',
    '...a+ZXa+ZXVXVa.',
    '..aMa+ZXZXVaXa..',
    '.aMMJa+XZXVJaa..',
    '.aMJJJaXXVJJIa..',
    '.aJJJIIaVaJIIHa.',
    '..aIIIHHaIIHHa..',
    '...aaaaaaaaaa...',
    '................',
)

RAW_BAUXITE = art(
    '................',
    '.....aaaa.......',
    '....aSRRQa......',
    '...aSRDRRQaaa...',
    '..aSRRRRQQaRRa..',
    '..aRRCDRQQaSRQa.',
    '.aSRRRRQPQRRDQQa',
    '.aRRDRQQPRRCRQQa',
    '.aRRRQQPaRRRRQPa',
    'aQRRaSRRRQDRQPa.',
    'aQRaSRDRRQQQPa..',
    '.aPaRRRCRQQPaa..',
    '..aaQRRRQQPPa...',
    '....aQQPPaa.....',
    '.....aaaa.......',
    '................',
)


def tool(head):
    """A tool lying diagonally with its head at the upper right. `head` gives a letter from the place along and across."""
    def f(a, c):
        if (h := head(a, c)): return h
        if -13 <= a <= 9 and c in (0, 1): return 'K' if a < -6 else 'lL'[c] if a > 6 else 'LK'[c]   # handle with a grip
    return along(f)


def pickaxe_head(a, c):
    bend = 10 - c * c // 12
    if abs(c) <= 9 and bend - 1 <= a <= bend + 1: return 'fed'[a - bend + 1] if c < 6 else 'dcb'[a - bend + 1]


def drawn_head(*rows):
    """A tool head drawn in pixels, on top of the handle."""
    head = art(*rows, *['.' * 16] * (16 - len(rows)))
    return lambda: outline({**{p: c for p, c in tool(lambda a, c: None).items() if c != 'a'}, **head})


AXE = drawn_head(
    '................',
    '.....ff.........',
    '....feeed.......',
    '....feeddcl.....',
    '....feddcc......',
    '.....fdcbc......',
    '......cb........',
)

SHOVEL = drawn_head(
    '...........ff...',
    '..........feeed.',
    '.........feeedd.',
    '.........eeddc..',
    '.........ddcc...',
    '..........cc....',
)


def hoe_head(a, c):
    if 10 <= a <= 11 and -6 <= c <= 1: return 'fe'[a - 10] if c < 0 else 'dc'[a - 10]
    if c in (-6, -5) and 7 <= a <= 9: return 'ed'[c + 6]


def sword():
    def f(a, c):
        if -3 <= a <= 13 and -1 <= c <= 2 and (13 - a) >= abs(2 * c - 1) - 3: return 'f' if c == -1 else 'e' if c == 0 else 'd' if c == 1 else 'c'
        if a in (-5, -4) and -3 <= c <= 4: return 'dc'[a + 5]
        if -11 <= a <= -6 and c in (0, 1): return 'LK'[c]
        if a in (-13, -12) and c in (0, 1): return 'd'
    return along(f)


HELMET = art(
    '................',
    '................',
    '................',
    '....aaaaaaaa....',
    '...affffeeeea...',
    '..afeeeeeeedda..',
    '..aeedddddddca..',
    '..aedcbbbbbdca..',
    '..aeda....adca..',
    '..aeda....adca..',
    '..aeda....adca..',
    '..aaaa....aaaa..',
    '................',
    '................',
    '................',
    '................',
)

CHESTPLATE = art(
    '................',
    '..aaaa....aaaa..',
    '.afffeaaaafeeda.',
    'afeeeeffffeeeeda',
    'aeedeeeeeeeedcda',
    'aedaaeeeeeedaaca',
    '.aa.aeeeeeeda.a.',
    '....aeeeeeeda...',
    '....aeeeeeeda...',
    '....aeddddddca..',
    '....aedddddcca..',
    '....aedddddcca..',
    '....aeccccccba..',
    '.....aaaaaaaa...',
    '................',
    '................',
)

LEGGINGS = art(
    '................',
    '................',
    '...aaaaaaaaaa...',
    '...affffeeeea...',
    '...aeeccccdda...',
    '...aeeddddcda...',
    '...aeeda.adda...',
    '...aeeda.adca...',
    '...aeeda.adca...',
    '...aeeda.adca...',
    '...aeeda.adca...',
    '...aeeda.adca...',
    '...aeeda.adca...',
    '...aaaaa.aaaa...',
    '................',
    '................',
)

BOOTS = art(
    '................',
    '................',
    '................',
    '................',
    '................',
    '...aaaa..aaaa...',
    '...afea..afda...',
    '...aeda..adca...',
    '...aeda..adca...',
    '...aeda..adca...',
    '..afeda..adcaa..',
    '.afeedda.adccca.',
    '.aeeddca.adcbba.',
    '.aaaaaaa.aaaaaa.',
    '................',
    '................',
)


# the darkest parts of each kind of gear: alclad has copper there, Reinforced Alclad copper and dark steel plates
TRIM = {'steel': {}, 'alclad': {'b': '3'}, 'reinforced_alclad': {'b': '3', 'c': 'm', 'd': 'n'}}


def gear(metal, pixels):
    """Steel gear is plain, the others are aluminum with their trim."""
    return made_of('steel' if metal == 'steel' else 'aluminum', {p: TRIM[metal].get(c, c) for p, c in pixels.items()})


# a bolted case of plates with a copper strap, from a crash site in the Nether
REINFORCEMENT_KIT = art(
    '................',
    '................',
    '..aaaaaaaaaaaa..',
    '.afffffffffffda.',
    '.afeeeeeeeeedca.',
    '.afeaeeeeeeadca.',
    '.afeeeeeeeeedca.',
    '.a345454545432a.',
    '.a232323232321a.',
    '.afeeeeeeeeedca.',
    '.afeaeeeeeeadca.',
    '.afeeeeeeeeedca.',
    '.adddddddddddca.',
    '.acccccccccccba.',
    '..aaaaaaaaaaaa..',
    '................',
)


GEAR = {'sword': sword(), 'pickaxe': tool(pickaxe_head), 'axe': AXE(), 'shovel': SHOVEL(), 'hoe': tool(hoe_head),
        'helmet': HELMET, 'chestplate': CHESTPLATE, 'leggings': LEGGINGS, 'boots': BOOTS}


def worn_armor():
    """Steel and alclad armour on a player, in the 64 by 32 layout: one picture for helmet, chest and boots, one for leggings."""
    # (x, y, width, height) of each face of a box at u, v, w by h by d: top, bottom, right, front, left, back
    def faces(u, v, w, h, d):
        return [(u + d, v, w, d), (u + d + w, v, w, d), (u, v + d, d, h), (u + d, v + d, w, h), (u + d + w, v + d, d, h), (u + 2 * d + w, v + d, w, h)]
    for metal in TRIM:
        for layer, parts in (('humanoid', [((0, 0, 8, 8, 8), 0, 8), ((16, 16, 8, 12, 4), 0, 10), ((40, 16, 4, 12, 4), 0, 6), ((0, 16, 4, 12, 4), 8, 12)]),
                             ('humanoid_leggings', [((16, 16, 8, 12, 4), 7, 12), ((0, 16, 4, 12, 4), 0, 10)])):
            image = Image.new('RGBA', (64, 32))
            def put(x, y, letter):
                image.putpixel((x, y), tuple(bytes.fromhex(COLORS[gear(metal, {0: letter})[0]][1:])) + (255,))
            for box, first, last in parts:
                for i, (x, y, w, h) in enumerate(faces(*box)):
                    if i == 1 and not (layer == 'humanoid' and box[:2] == (0, 16)): continue  # only boots have soles
                    rows = range(h) if i < 2 else range(first, min(last, h))
                    for r in rows:
                        for col in range(w):
                            if box[:2] == (0, 0) and i == 3 and r >= 3 and 1 <= col <= w - 2: continue  # the face stays open
                            edge = i >= 2 and (r == rows[-1] or col in (0, w - 1))
                            letter = 'b' if edge and r == rows[-1] else 'c' if edge else 'f' if i >= 2 and r == rows[0] else 'e' if (r + col) % 5 else 'd'
                            put(x + col, y + r, letter)
            path = f'src/main/resources/assets/sfactory/textures/entity/equipment/{layer}/{metal}.png'
            os.makedirs(os.path.dirname(path), exist_ok=True)
            image.save(path)


TEXTURES = {
    'blueprint': blueprint(['.' * 12] * 12), 'blueprint_saved': blueprint(PLAN),
    'screw': screw(), 'iron_plate': IRON_PLATE, 'reinforced_iron_plate': REINFORCED_IRON_PLATE,
    'iron_rod': bar('feedc'), 'rotor': rotor(), 'modular_frame': MODULAR_FRAME,
    'wire': WIRE, 'cable': CABLE, 'copper_sheet': COPPER_SHEET, 'power_wire': power_wire(), 'data_cable': {p: {'j': '7', 'l': '8', 'L': '9'}.get(c, c) for p, c in power_wire().items()},
    'raw_aurite': made_of('aurite', LUMP), 'aurite_wire': aurite_wire(),
    'steel_beam': bar('ssramnnarrq', -11, 11, 'ssssssssssr'),
    'steel_pipe': steel_pipe(), 'steel_framework': steel_framework(), 'heavy_modular_frame': HEAVY_FRAME,
    'stator': stator(), 'motor': MOTOR, 'encased_industrial_beam': ENCASED_BEAM,
    'limestone': made_of('stone', LUMP), 'concrete': CONCRETE,
    'raw_quartz': RAW_QUARTZ, 'quartz_crystal': made_of('quartz', CRYSTALS), 'silica': silica(),
    'crystal_oscillator': CRYSTAL_OSCILLATOR,
    'circuit_board': CIRCUIT_BOARD, 'ai_limiter': AI_LIMITER, 'computer': COMPUTER, 'high_speed_connector': HIGH_SPEED_CONNECTOR,
    'raw_bauxite': RAW_BAUXITE, 'aluminum_scrap': ALUMINUM_SCRAP,
    'aluminum_casing': ALUMINUM_CASING, 'alclad_aluminum_sheet': ALCLAD_SHEET,
    'sulfur_crystal': made_of('sulfur', CRYSTALS),
    'fluid_canister': CANISTER, 'fluid_canister_window': CANISTER_WINDOW, 'jetpack': JETPACK, 'dimensional_bag': DIMENSIONAL_BAG, 'dimensional_expansion': DIMENSIONAL_EXPANSION, 'dimensional_compressor': DIMENSIONAL_COMPRESSOR, 'dimensional_wrench': DIMENSIONAL_WRENCH, 'blade_runners': BLADE_RUNNERS, 'hover_pack': HOVER_PACK,
    'umbrite_fragment': made_of('umbrite', LUMP), 'raw_uranium': made_of('uranium', LUMP), 'encased_uranium_cell': URANIUM_CELL, 'umbrite_fluctuator': umbrite_fluctuator(), 'power_shard': power_shard(),
    'plastic': PLASTIC, 'rubber': rubber(), 'polymer_resin': polymer_resin(), 'compacted_coal': COMPACTED_COAL, 'pipe_planner': outline(PIPE_PLANNER), 'build_gun': BUILD_GUN, 'conveyor_planner': outline(CONVEYOR_PLANNER), 'node_scanner': NODE_SCANNER, 'node_scanner_mk2': NODE_SCANNER_MK2, 'item_magnet': ITEM_MAGNET, 'tool_belt': TOOL_BELT,
    'power_drill': power_drill(), 'chainsaw': chainsaw(), 'black_powder': BLACK_POWDER, 'biomass': BIOMASS, 'solid_biofuel': SOLID_BIOFUEL, 'compacted_biofuel': COMPACTED_BIOFUEL, 'detonator': DETONATOR, 'construction_tool': CONSTRUCTION_TOOL, 'blast_charge': blast_charge(), 'rebar_gun': rebar_gun(), 'steel_rebar': rebar(), 'explosive_rebar': rebar(charge=True),
    'hard_drive': hard_drive(), 'power_drill_mk2': power_drill('aluminum', 'steel'), 'power_drill_mk3': gear('reinforced_alclad', power_drill()),
    **{f'{metal}_{part}': gear(metal, pixels) for metal in TRIM for part, pixels in GEAR.items()},
    'reinforcement_kit': made_of('steel', REINFORCEMENT_KIT),
}

ORES = ('aurite', 'bauxite', 'quartz', 'sulfur', 'umbrite')
NODES = ORES + ('raw iron', 'copper', 'stone', 'rubber', 'uranium')
BLOCK_NAMES = {'quartz': 'raw_quartz', 'raw iron': 'iron', 'stone': 'limestone', 'rubber': 'coal'}


def block_textures():
    for material in NODES:
        name = BLOCK_NAMES.get(material, material)
        if material in ORES: yield f'{BLOCKS}{name}_vein.png', made_of(material, VEIN)
        yield f'{BLOCKS}{name}_node.png', made_of(material, crystal())
    yield f'{BLOCKS}oil_node.png', oil_seep()
    yield f'{BLOCKS}power_shard_vein.png', made_of('umbrite', SHARD_VEIN)


def worn_jetpack():
    """The jetpack on a player: the body part of an armour texture, with straps in front and the tanks behind."""
    image = Image.new('RGBA', (64, 32))
    def fill(x, y, w, h, letter):
        image.paste(tuple(bytes.fromhex(COLORS[letter][1:])) + (255,), (x, y, x + w, y + h))
    for x in (20, 26): fill(x, 20, 2, 12, 'K')       # front
    fill(20, 26, 8, 1, 'K'); fill(23, 25, 2, 3, 'e')
    for x in (20, 26): fill(x, 16, 2, 4, 'K')        # shoulders
    for x in (16, 28): fill(x, 26, 4, 1, 'K')        # sides
    fill(32, 20, 8, 12, 'k')                         # back
    for x in (32, 37):
        for column, letters in enumerate(('eteed', 'dOddc', 'ciccb')):
            fill(x + column, 20, 1, 1, letters[0]); fill(x + column, 21, 1, 7, letters[1]); fill(x + column, 24, 1, 1, letters[2])
            fill(x + column, 28, 1, 2, letters[3]); fill(x + column, 30, 1, 2, letters[4])
    path = 'src/main/resources/assets/sfactory/textures/entity/equipment/humanoid/jetpack.png'
    os.makedirs(os.path.dirname(path), exist_ok=True)
    image.save(path)


def worn_gear():
    """Blade Runners and Hover Pack on a player, in the layout of armour textures (64 by 32)."""
    def picture(name, parts):
        image = Image.new('RGBA', (64, 32))
        for x, y, w, h, letter in parts: image.paste(tuple(bytes.fromhex(COLORS[letter][1:])) + (255,), (x, y, x + w, y + h))
        path = f'src/main/resources/assets/sfactory/textures/entity/equipment/humanoid/{name}.png'
        image.save(path)
    # the leg part: side, front, side, back from x = 0, each 4 wide
    picture('blade_runners', [(0, 25, 16, 7, 'w'), (0, 25, 16, 1, 'W'), (0, 28, 16, 1, '('), (0, 31, 16, 1, 'v'), (4, 26, 4, 2, 'z'), (5, 28, 2, 2, ')'),
                              (12, 22, 4, 3, 'x'), (13, 20, 2, 5, 'v'), (13, 22, 2, 2, ')'), (8, 16, 4, 4, 'v')])
    picture('hover_pack', [(20, 20, 8, 12, 'x'), (20, 20, 8, 1, 'W'), (22, 22, 4, 4, 'v'), (23, 23, 2, 2, ')'), (20, 29, 8, 1, '('),
                           (16, 22, 4, 9, 'w'), (28, 22, 4, 9, 'w'), (20, 16, 8, 4, 'w'), (28, 16, 8, 4, 'v'),
                           (32, 20, 8, 12, 'w'), (33, 21, 6, 10, 'v'), (34, 22, 4, 8, '('), (35, 23, 2, 6, ')'), (35, 24, 2, 3, '='), (32, 31, 8, 1, 'v')])


def flying_rebar():
    """Rods in flight, on the arrow model: 16 by 5 pixels, the front on the right."""
    for name, letters in (('iron_rod', 'bde'), ('steel_rebar', 'nrs'), ('explosive_rebar', 'nrs')):
        image = Image.new('RGBA', (32, 32))
        for x in range(16):
            tip = name == 'explosive_rebar' and x > 11
            for y in range(1, 4):
                letter = '[}~'[y - 1] if tip else letters[0] if x % 3 == 0 else letters[2] if y == 2 else letters[1]
                if y == 2 or tip or x % 3 == 0: image.putpixel((x, y), tuple(bytes.fromhex(COLORS[letter][1:])) + (255,))
        path = f'src/main/resources/assets/sfactory/textures/entity/rebar/{name}.png'
        os.makedirs(os.path.dirname(path), exist_ok=True)
        image.save(path)


def engineer():
    """What an Engineer wears: an orange hard hat with a lamp, and a safety vest over the robe. Zombies wear the same."""
    image = Image.new('RGBA', (64, 64))
    def fill(x, y, w, h, color):
        image.paste(tuple(bytes.fromhex(color)) + (255,), (x, y, x + w, y + h))
    light, orange, dark, stripe, belt = 'f79a3c', 'e07a1f', 'a9530f', 'dfe6a8', '3a3230'
    fill(40, 0, 8, 8, orange); fill(43, 0, 2, 8, light)        # hat, from above
    fill(32, 8, 32, 4, orange); fill(32, 8, 32, 1, light); fill(32, 11, 32, 1, dark)
    fill(43, 8, 2, 3, light); fill(59, 8, 2, 3, light)
    fill(43, 9, 2, 2, 'fff3b0')                                # lamp
    fill(31, 48, 14, 1, dark)                                  # rim
    fill(31, 49, 14, 14, orange); fill(31, 62, 14, 1, dark)
    for x, w in ((0, 6), (6, 8), (14, 6), (20, 8)):            # vest: right, front, left, back
        fill(x, 44, w, 12, orange)
        fill(x, 48, w, 1, stripe); fill(x, 52, w, 1, stripe); fill(x, 55, w, 1, belt)
    fill(6, 38, 2, 6, orange); fill(12, 38, 2, 6, orange)      # over the shoulders
    for x in (7, 12, 21, 26): fill(x, 44, 1, 8, stripe)
    fill(9, 44, 2, 12, belt)                                   # open in front
    for kind in ('villager', 'zombie_villager'):
        path = f'src/main/resources/assets/sfactory/textures/entity/{kind}/profession/engineer.png'
        os.makedirs(os.path.dirname(path), exist_ok=True)
        image.save(path)
        with open(path + '.mcmeta', 'w', newline='\n') as meta: meta.write('{\n  "villager": {\n    "hat": "full"\n  }\n}\n')


if __name__ == '__main__':
    files = [(OUT + name + '.png', pixels) for name, pixels in TEXTURES.items()] + list(block_textures())
    for file, pixels in files:
        image = Image.new('RGBA', (16, 16))
        for (x, y), c in pixels.items():
            if 0 <= x < 16 and 0 <= y < 16:
                image.putpixel((x, y), tuple(bytes.fromhex(COLORS[c][1:])) + (255,))
        image.save(file)
    worn_jetpack()
    worn_gear()
    worn_armor()
    flying_rebar()
    engineer()
    print(len(files), 'textures')
