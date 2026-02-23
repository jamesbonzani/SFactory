"""
Generates all Satisfactorycraft block and item textures as 16x16 PNGs.
Uses only Python stdlib — no Pillow required.
Run from the project root: python generate_textures.py
"""

import struct, zlib, os, math, random

BASE = os.path.join(os.path.dirname(__file__),
    "src/main/resources/assets/satisfactorycraft/textures")

# ---------------------------------------------------------------------------
# PNG writer (pure stdlib)
# ---------------------------------------------------------------------------

def _chunk(t, d):
    c = t + d
    return struct.pack('>I', len(d)) + c + struct.pack('>I', zlib.crc32(c) & 0xFFFFFFFF)

def write_png(path, pixels):
    """Write a list-of-rows of (R,G,B,A) tuples as a 16x16 RGBA PNG."""
    os.makedirs(os.path.dirname(path), exist_ok=True)
    sig  = b'\x89PNG\r\n\x1a\n'
    hdr  = _chunk(b'IHDR', struct.pack('>IIBBBBB', 16, 16, 8, 6, 0, 0, 0))
    raw  = b''.join(b'\x00' + bytes(v for px in row for v in px) for row in pixels)
    img  = _chunk(b'IDAT', zlib.compress(raw, 9))
    end  = _chunk(b'IEND', b'')
    with open(path, 'wb') as f:
        f.write(sig + hdr + img + end)

def clamp(v): return max(0, min(255, round(v)))

# ---------------------------------------------------------------------------
# Noise helpers
# ---------------------------------------------------------------------------

def _blur(noise, radius=2):
    """Box-blur the noise map so adjacent pixels are correlated → natural clusters."""
    out = [[0.0] * 16 for _ in range(16)]
    for y in range(16):
        for x in range(16):
            total, count = 0.0, 0
            for dy in range(-radius, radius + 1):
                for dx in range(-radius, radius + 1):
                    ny, nx = y + dy, x + dx
                    if 0 <= ny < 16 and 0 <= nx < 16:
                        total += noise[ny][nx]
                        count += 1
            out[y][x] = total / count
    return out

# ---------------------------------------------------------------------------
# Texture generators
# ---------------------------------------------------------------------------

def stone_ore(ore_rgb, seed):
    """Stone base (gray ~120) with ~28% ore-coloured pixels in natural clusters."""
    rng = random.Random(seed)
    raw  = [[rng.gauss(0, 22) for _ in range(16)] for _ in range(16)]
    noise = _blur(raw, radius=2)
    flat  = sorted(v for row in noise for v in row)
    thr   = flat[int(0.72 * 256)]   # top 28% → ore

    pixels = []
    for y in range(16):
        row = []
        for x in range(16):
            n = noise[y][x]
            if n >= thr:
                nn = rng.gauss(0, 14)
                row.append((clamp(ore_rgb[0]+nn), clamp(ore_rgb[1]+nn), clamp(ore_rgb[2]+nn), 255))
            else:
                sv = clamp(118 + raw[y][x] * 0.65)
                row.append((sv, sv, sv, 255))
        pixels.append(row)
    return pixels


def deepslate_ore(ore_rgb, seed):
    """Deepslate base (blue-gray ~82) with same ore overlay."""
    rng = random.Random(seed + 8888)
    raw   = [[rng.gauss(0, 17) for _ in range(16)] for _ in range(16)]
    noise = _blur(raw, radius=2)
    flat  = sorted(v for row in noise for v in row)
    thr   = flat[int(0.72 * 256)]

    pixels = []
    for y in range(16):
        row = []
        for x in range(16):
            n = noise[y][x]
            if n >= thr:
                nn = rng.gauss(0, 14)
                row.append((clamp(ore_rgb[0]+nn), clamp(ore_rgb[1]+nn), clamp(ore_rgb[2]+nn), 255))
            else:
                bv = clamp(80 + raw[y][x] * 0.55)
                # Deepslate has a cool blue-grey cast
                row.append((clamp(bv - 5), clamp(bv - 2), clamp(bv + 7), 255))
        pixels.append(row)
    return pixels


def resource_node(main_rgb, seed):
    """
    Solid coloured block with:
      - dark border (2px)
      - radial glow brighter at centre
      - vertical + horizontal cross lines (lighter) to read as a 'node marker'
      - subtle noise
    """
    rng = random.Random(seed + 5555)
    r0, g0, b0 = main_rgb
    pixels = []
    for y in range(16):
        row = []
        for x in range(16):
            dx, dy = x - 7.5, y - 7.5
            dist = math.sqrt(dx*dx + dy*dy)
            n = rng.gauss(0, 8)

            # Border darkening
            border = min(x, 15-x, y, 15-y)   # 0 at edge, increases inward
            border_mult = 0.4 + 0.6 * min(border / 3.0, 1.0)

            # Radial glow (centre is brightest)
            glow = 0.80 + 0.35 * max(0.0, 1.0 - dist / 7.5)

            mult = border_mult * glow

            # Cross-hair lines give a "deposit" look
            on_cross = (x in (7, 8) and 3 <= y <= 12) or (y in (7, 8) and 3 <= x <= 12)
            if on_cross:
                mult = min(1.55, mult + 0.28)

            row.append((
                clamp(r0 * mult + n),
                clamp(g0 * mult + n),
                clamp(b0 * mult + n),
                255
            ))
        pixels.append(row)
    return pixels


def raw_item(main_rgb, seed):
    """
    Irregular mineral-chunk shape with:
      - top-left highlight, bottom-right shadow
      - dark inner crevice
      - transparent background
      - subtle drop shadow
    """
    rng = random.Random(seed + 3333)
    r0, g0, b0 = main_rgb

    # Pre-compute per-angle radius offsets for irregular silhouette
    radius_offsets = [rng.uniform(-1.1, 1.1) for _ in range(360)]

    pixels = []
    for y in range(16):
        row = []
        for x in range(16):
            dx, dy = x - 7.5, y - 8.0
            dist = math.sqrt(dx*dx + dy*dy)
            angle_deg = int(math.degrees(math.atan2(dy, dx))) % 360
            radius = 5.2 + 1.0 * math.sin(math.radians(angle_deg * 3)) + radius_offsets[angle_deg]

            if dist < radius - 0.5:
                n = rng.gauss(0, 18)
                # Lighting direction: top-left light source
                light = 1.0 + 0.35 * (-dx - dy) / 14.0
                # Inner crevice darkens the very centre
                if dist < 2.2:
                    light *= 0.68
                row.append((
                    clamp(r0 * light + n),
                    clamp(g0 * light + n),
                    clamp(b0 * light + n),
                    255
                ))
            elif dist < radius + 1.2:
                # Drop shadow / outline
                alpha = clamp((radius + 1.2 - dist) / 1.7 * 200)
                row.append((20, 16, 22, alpha))
            else:
                row.append((0, 0, 0, 0))
        pixels.append(row)
    return pixels

# ---------------------------------------------------------------------------
# Texture specs  (generator, subdir, name, RGB colour)
# ---------------------------------------------------------------------------

SPECS = [
    # --- Ore blocks ---
    (stone_ore,     'block', 'caterium_ore',                (220, 175,   0)),
    (deepslate_ore, 'block', 'deepslate_caterium_ore',      (220, 175,   0)),
    (stone_ore,     'block', 'bauxite_ore',                 (180,  75,  45)),
    (deepslate_ore, 'block', 'deepslate_bauxite_ore',       (180,  75,  45)),
    (stone_ore,     'block', 'raw_quartz_ore',              (218, 210, 200)),
    (deepslate_ore, 'block', 'deepslate_raw_quartz_ore',    (218, 210, 200)),
    (stone_ore,     'block', 'sulfur_ore',                  (210, 195,  10)),
    (deepslate_ore, 'block', 'deepslate_sulfur_ore',        (210, 195,  10)),
    (stone_ore,     'block', 'sam_ore',                     (130,  20, 185)),
    (deepslate_ore, 'block', 'deepslate_sam_ore',           (130,  20, 185)),
    # --- Resource nodes ---
    (resource_node, 'block', 'iron_resource_node',          (155, 105,  80)),
    (resource_node, 'block', 'copper_resource_node',        (185, 100,  65)),
    (resource_node, 'block', 'limestone_resource_node',     (210, 198, 178)),
    (resource_node, 'block', 'coal_resource_node',          ( 48,  45,  52)),
    (resource_node, 'block', 'caterium_resource_node',      (200, 158,   0)),
    (resource_node, 'block', 'bauxite_resource_node',       (158,  62,  38)),
    (resource_node, 'block', 'raw_quartz_resource_node',    (195, 208, 218)),
    (resource_node, 'block', 'sulfur_resource_node',        (195, 178,   0)),
    (resource_node, 'block', 'sam_resource_node',           ( 88,  12, 140)),
    # --- Raw items ---
    (raw_item,      'item',  'raw_caterium',                (215, 162,   0)),
    (raw_item,      'item',  'raw_bauxite',                 (172,  68,  38)),
    (raw_item,      'item',  'raw_quartz',                  (205, 200, 192)),
    (raw_item,      'item',  'sulfur_crystal',              (205, 190,  12)),
    (raw_item,      'item',  'sam_fragment',                (105,  15, 162)),
]

# ---------------------------------------------------------------------------
# Generate
# ---------------------------------------------------------------------------

generated = 0
for gen, subdir, name, color in SPECS:
    seed = sum(ord(c) * (i + 1) for i, c in enumerate(name))
    pixels = gen(color, seed)
    path = os.path.join(BASE, subdir, f"{name}.png")
    write_png(path, pixels)
    print(f"  {subdir}/{name}.png")
    generated += 1

print(f"\nDone — {generated} textures written to {BASE}")
