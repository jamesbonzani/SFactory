/**
 * Generates all Satisfactorycraft block and item textures as 16x16 PNGs.
 * Pure Node.js stdlib — no npm packages required.
 * Run: node generate_textures.js
 */

const fs   = require('fs');
const path = require('path');
const zlib = require('zlib');

const BASE = path.join(__dirname,
    'src/main/resources/assets/satisfactorycraft/textures');

// ---------------------------------------------------------------------------
// CRC32
// ---------------------------------------------------------------------------
const CRC_TABLE = (() => {
    const t = new Uint32Array(256);
    for (let i = 0; i < 256; i++) {
        let c = i;
        for (let j = 0; j < 8; j++) c = (c & 1) ? (0xEDB88320 ^ (c >>> 1)) : (c >>> 1);
        t[i] = c;
    }
    return t;
})();
function crc32(buf) {
    let crc = 0xFFFFFFFF;
    for (const b of buf) crc = CRC_TABLE[(crc ^ b) & 0xFF] ^ (crc >>> 8);
    return (crc ^ 0xFFFFFFFF) >>> 0;
}

// ---------------------------------------------------------------------------
// PNG writer
// ---------------------------------------------------------------------------
function pngChunk(type, data) {
    const t = Buffer.from(type, 'ascii');
    const combined = Buffer.concat([t, data]);
    const len = Buffer.alloc(4); len.writeUInt32BE(data.length);
    const crcBuf = Buffer.alloc(4); crcBuf.writeUInt32BE(crc32(combined));
    return Buffer.concat([len, combined, crcBuf]);
}
function writePng(filePath, pixels) {
    const sig = Buffer.from([0x89,0x50,0x4E,0x47,0x0D,0x0A,0x1A,0x0A]);
    const ihdrData = Buffer.alloc(13);
    ihdrData.writeUInt32BE(16, 0); ihdrData.writeUInt32BE(16, 4);
    ihdrData[8]=8; ihdrData[9]=6;
    const ihdr = pngChunk('IHDR', ihdrData);
    const rows = pixels.map(row => {
        const buf = Buffer.alloc(1 + 16 * 4); buf[0] = 0;
        for (let x = 0; x < 16; x++) {
            const [r,g,b,a] = row[x];
            buf[1+x*4]=r; buf[2+x*4]=g; buf[3+x*4]=b; buf[4+x*4]=a;
        }
        return buf;
    });
    const compressed = zlib.deflateSync(Buffer.concat(rows), { level: 9 });
    const idat = pngChunk('IDAT', compressed);
    const iend = pngChunk('IEND', Buffer.alloc(0));
    fs.mkdirSync(path.dirname(filePath), { recursive: true });
    fs.writeFileSync(filePath, Buffer.concat([sig, ihdr, idat, iend]));
}

// ---------------------------------------------------------------------------
// PRNG — Mulberry32
// ---------------------------------------------------------------------------
function makePrng(seed) {
    let s = seed >>> 0;
    return {
        next() {
            s = (s + 0x6D2B79F5) >>> 0;
            let t = Math.imul(s ^ (s >>> 15), 1 | s);
            t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t;
            return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
        },
        gauss(mean, std) {
            const u1 = Math.max(1e-10, this.next());
            return mean + std * Math.sqrt(-2 * Math.log(u1)) * Math.cos(2 * Math.PI * this.next());
        },
        uniform(a, b) { return a + this.next() * (b - a); }
    };
}
const clamp = v => Math.max(0, Math.min(255, Math.round(v)));

// ---------------------------------------------------------------------------
// Noise helpers
// ---------------------------------------------------------------------------
function boxBlur(noise, radius = 2) {
    const out = Array.from({length:16}, () => Array(16).fill(0));
    for (let y = 0; y < 16; y++)
        for (let x = 0; x < 16; x++) {
            let sum = 0, cnt = 0;
            for (let dy = -radius; dy <= radius; dy++)
                for (let dx = -radius; dx <= radius; dx++) {
                    const ny = y+dy, nx = x+dx;
                    if (ny >= 0 && ny < 16 && nx >= 0 && nx < 16) { sum += noise[ny][nx]; cnt++; }
                }
            out[y][x] = sum / cnt;
        }
    return out;
}

// ---------------------------------------------------------------------------
// BLOCK texture generators (unchanged from before)
// ---------------------------------------------------------------------------
function stoneOre(oreRgb, seed) {
    const rng = makePrng(seed);
    const raw   = Array.from({length:16}, () => Array.from({length:16}, () => rng.gauss(0, 22)));
    const noise = boxBlur(raw, 2);
    const flat  = noise.flat().slice().sort((a,b) => a-b);
    const thr   = flat[Math.floor(0.72 * 256)];
    return Array.from({length:16}, (_, y) =>
        Array.from({length:16}, (_, x) => {
            const n = noise[y][x];
            if (n >= thr) { const nn = rng.gauss(0, 14); return [clamp(oreRgb[0]+nn), clamp(oreRgb[1]+nn), clamp(oreRgb[2]+nn), 255]; }
            const sv = clamp(118 + raw[y][x] * 0.65);
            return [sv, sv, sv, 255];
        })
    );
}
function deepslateOre(oreRgb, seed) {
    const rng = makePrng(seed + 8888);
    const raw   = Array.from({length:16}, () => Array.from({length:16}, () => rng.gauss(0, 17)));
    const noise = boxBlur(raw, 2);
    const flat  = noise.flat().slice().sort((a,b) => a-b);
    const thr   = flat[Math.floor(0.72 * 256)];
    return Array.from({length:16}, (_, y) =>
        Array.from({length:16}, (_, x) => {
            const n = noise[y][x];
            if (n >= thr) { const nn = rng.gauss(0, 14); return [clamp(oreRgb[0]+nn), clamp(oreRgb[1]+nn), clamp(oreRgb[2]+nn), 255]; }
            const bv = clamp(80 + raw[y][x] * 0.55);
            return [clamp(bv-5), clamp(bv-2), clamp(bv+7), 255];
        })
    );
}
function resourceNode(mainRgb, seed) {
    const rng = makePrng(seed + 5555);
    const [r0, g0, b0] = mainRgb;
    return Array.from({length:16}, (_, y) =>
        Array.from({length:16}, (_, x) => {
            const dx = x - 7.5, dy = y - 7.5;
            const dist = Math.sqrt(dx*dx + dy*dy);
            const n = rng.gauss(0, 8);
            const border = Math.min(x, 15-x, y, 15-y);
            const borderMult = 0.40 + 0.60 * Math.min(border / 3.0, 1.0);
            const glow = 0.80 + 0.35 * Math.max(0.0, 1.0 - dist / 7.5);
            let mult = borderMult * glow;
            const onCross = (x >= 7 && x <= 8 && y >= 3 && y <= 12) || (y >= 7 && y <= 8 && x >= 3 && x <= 12);
            if (onCross) mult = Math.min(1.55, mult + 0.28);
            return [clamp(r0*mult+n), clamp(g0*mult+n), clamp(b0*mult+n), 255];
        })
    );
}

// ---------------------------------------------------------------------------
// ITEM texture generators — raw/organic blobs
// ---------------------------------------------------------------------------
function rawItem(mainRgb, seed) {
    const rng = makePrng(seed + 3333);
    const [r0, g0, b0] = mainRgb;
    const offsets = Array.from({length:360}, () => rng.uniform(-1.1, 1.1));
    return Array.from({length:16}, (_, y) =>
        Array.from({length:16}, (_, x) => {
            const dx = x - 7.5, dy = y - 8.0;
            const dist = Math.sqrt(dx*dx + dy*dy);
            const deg = ((Math.round(Math.atan2(dy, dx) * 180 / Math.PI)) % 360 + 360) % 360;
            const radius = 5.2 + 1.0 * Math.sin(deg * 3 * Math.PI / 180) + offsets[deg];
            if (dist < radius - 0.5) {
                const n = rng.gauss(0, 18);
                let light = 1.0 + 0.35 * (-dx - dy) / 14.0;
                if (dist < 2.2) light *= 0.68;
                return [clamp(r0*light+n), clamp(g0*light+n), clamp(b0*light+n), 255];
            } else if (dist < radius + 1.2) {
                return [20, 16, 22, clamp((radius + 1.2 - dist) / 1.7 * 200)];
            }
            return [0, 0, 0, 0];
        })
    );
}

// ---------------------------------------------------------------------------
// ITEM texture generators — processed items
// ---------------------------------------------------------------------------

/** Ingot: classic tapered metallic rectangle. */
function ingotItem(mainRgb, seed) {
    const rng = makePrng(seed + 1111);
    const [r0, g0, b0] = mainRgb;
    return Array.from({length:16}, (_, y) =>
        Array.from({length:16}, (_, x) => {
            // Ingot footprint: x 2..13, y 4..10. Tapered: top is full width, bottom narrower.
            const topOffset = 0, botOffset = 1;
            const minX = 2 + (y > 7 ? botOffset : topOffset);
            const maxX = 13 - (y > 7 ? botOffset : topOffset);
            if (x < minX || x > maxX || y < 4 || y > 10) {
                // Drop shadow
                if (x >= 3 && x <= 13 && y === 11) return [18, 14, 10, 100];
                return [0, 0, 0, 0];
            }
            const n = rng.gauss(0, 10);
            // Top highlight row
            const topLight = y === 4 ? 1.40 : y === 5 ? 1.18 : 1.0;
            // Bottom shadow
            const botShad  = y === 10 ? 0.62 : y === 9 ? 0.80 : 1.0;
            // Left/right edge shadow
            const sideShad = (x === minX || x === maxX) ? 0.72 : 1.0;
            const mult = topLight * botShad * sideShad;
            return [clamp(r0*mult+n), clamp(g0*mult+n), clamp(b0*mult+n), 255];
        })
    );
}

/** Flat plate / sheet: wide thin rectangle with a metallic sheen. */
function flatItem(mainRgb, seed) {
    const rng = makePrng(seed + 2222);
    const [r0, g0, b0] = mainRgb;
    return Array.from({length:16}, (_, y) =>
        Array.from({length:16}, (_, x) => {
            if (x < 1 || x > 14 || y < 5 || y > 10) {
                if (x >= 2 && x <= 14 && y === 11) return [18, 14, 10, 80];
                return [0, 0, 0, 0];
            }
            const n = rng.gauss(0, 8);
            const topSheen = y === 5 ? 1.45 : y === 6 ? 1.20 : 1.0;
            const botShad  = y === 10 ? 0.60 : y === 9 ? 0.78 : 1.0;
            const sideShad = (x === 1 || x === 14) ? 0.70 : 1.0;
            const mult = topSheen * botShad * sideShad;
            return [clamp(r0*mult+n), clamp(g0*mult+n), clamp(b0*mult+n), 255];
        })
    );
}

/** Rod / beam: diagonal elongated bar from bottom-left to top-right. */
function rodItem(mainRgb, seed) {
    const rng = makePrng(seed + 4444);
    const [r0, g0, b0] = mainRgb;
    return Array.from({length:16}, (_, y) =>
        Array.from({length:16}, (_, x) => {
            // Bar runs diagonally. Centre line: y = 13 - x (bottom-left to top-right).
            const centre = 13 - x;
            const halfW = 1.6;
            const dist = Math.abs(y - centre);
            if (dist > halfW + 0.8) return [0, 0, 0, 0];
            if (dist > halfW - 0.2) {
                // Anti-aliased edge / shadow
                return [20, 16, 14, clamp((halfW + 0.8 - dist) / 1.0 * 180)];
            }
            const n = rng.gauss(0, 10);
            // Top face of rod is lighter
            const light = y < centre ? 1.30 : y > centre ? 0.72 : 1.0;
            return [clamp(r0*light+n), clamp(g0*light+n), clamp(b0*light+n), 255];
        })
    );
}

/** Wire / cable: coiled bundle of thin strands. */
function wireItem(mainRgb, seed) {
    const rng = makePrng(seed + 6666);
    const [r0, g0, b0] = mainRgb;
    const pixels = Array.from({length:16}, () => Array.from({length:16}, () => [0,0,0,0]));
    // Draw 3 wavy strands offset vertically
    const strands = [
        { amp: 2.5, phase: 0,    yBase: 5 },
        { amp: 2.0, phase: 2.1,  yBase: 8 },
        { amp: 2.5, phase: 4.2,  yBase: 11 },
    ];
    for (const {amp, phase, yBase} of strands) {
        for (let x = 0; x < 16; x++) {
            const cy = yBase + amp * Math.sin(x * 0.6 + phase);
            for (let y = 0; y < 16; y++) {
                const dist = Math.abs(y - cy);
                if (dist < 0.9) {
                    const n = rng.gauss(0, 12);
                    const bright = 1.0 + 0.3 * (1.0 - dist / 0.9);
                    pixels[y][x] = [clamp(r0*bright+n), clamp(g0*bright+n), clamp(b0*bright+n), 255];
                } else if (dist < 1.8 && pixels[y][x][3] === 0) {
                    pixels[y][x] = [20, 16, 14, clamp((1.8 - dist) / 0.9 * 150)];
                }
            }
        }
    }
    return pixels;
}

/** Gear/component: circular mechanical part with radial spokes. */
function gearItem(mainRgb, seed) {
    const rng = makePrng(seed + 7070);
    const [r0, g0, b0] = mainRgb;
    return Array.from({length:16}, (_, y) =>
        Array.from({length:16}, (_, x) => {
            const dx = x - 7.5, dy = y - 7.5;
            const dist = Math.sqrt(dx*dx + dy*dy);
            const angle = Math.atan2(dy, dx);
            // Outer gear ring: 5.5 to 7.0 radius
            // Inner hub: 0 to 2.5
            // Spokes: 4 spokes at 45° intervals connecting hub to ring
            const inRing = dist >= 5.0 && dist <= 7.2;
            const inHub  = dist < 2.5;
            const spoke  = Math.abs(Math.sin(angle * 4)) > 0.65 && dist < 5.5 && dist > 2.2;
            const onPart = inRing || inHub || spoke;
            if (!onPart) {
                // Drop shadow just past ring
                if (dist > 7.2 && dist < 8.0) return [20, 14, 10, clamp((8.0 - dist) / 0.8 * 140)];
                return [0, 0, 0, 0];
            }
            const n = rng.gauss(0, 10);
            // Top-left lit
            const light = 1.0 + 0.4 * (-dx - dy) / 14.0;
            // Slightly darker in grooves between ring teeth
            const groove = inRing && Math.abs(Math.cos(angle * 8)) < 0.25 ? 0.65 : 1.0;
            const mult = light * groove;
            return [clamp(r0*mult+n), clamp(g0*mult+n), clamp(b0*mult+n), 255];
        })
    );
}

/** Circuit board: green PCB rectangle with copper trace lines. */
function circuitItem(mainRgb, seed) {
    const rng = makePrng(seed + 8080);
    const [r0, g0, b0] = mainRgb;
    // Trace colour is a warm copper highlight
    const tr = clamp(r0 * 1.5 + 60), tg = clamp(g0 * 0.7 + 40), tb = clamp(b0 * 0.5);
    return Array.from({length:16}, (_, y) =>
        Array.from({length:16}, (_, x) => {
            if (x < 1 || x > 14 || y < 2 || y > 13) {
                if (x >= 2 && x <= 14 && y === 14) return [18, 14, 10, 80];
                return [0, 0, 0, 0];
            }
            const n = rng.gauss(0, 8);
            // Traces: horizontal lines at y=4,7,10 and vertical at x=4,8,12
            const hTrace = (y === 4 || y === 7 || y === 10);
            const vTrace = (x === 4 || x === 8 || x === 12);
            if (hTrace || vTrace) {
                return [clamp(tr+n), clamp(tg+n), clamp(tb+n), 255];
            }
            // Component dots at trace intersections
            if (hTrace && vTrace) return [clamp(tr*1.3), clamp(tg*1.3), clamp(tb*1.3), 255];
            const light = y === 2 ? 1.25 : y === 13 ? 0.72 : 1.0;
            return [clamp(r0*light+n), clamp(g0*light+n), clamp(b0*light+n), 255];
        })
    );
}

/** Frame: hollow square frame shape. */
function frameItem(mainRgb, seed) {
    const rng = makePrng(seed + 9090);
    const [r0, g0, b0] = mainRgb;
    const frameW = 2; // frame beam width
    return Array.from({length:16}, (_, y) =>
        Array.from({length:16}, (_, x) => {
            if (x < 1 || x > 14 || y < 1 || y > 14) {
                if (x >= 2 && x <= 14 && y === 15) return [18, 14, 10, 70];
                return [0, 0, 0, 0];
            }
            // Inner hollow region
            const inFrame = x <= 1 + frameW || x >= 14 - frameW || y <= 1 + frameW || y >= 14 - frameW;
            if (!inFrame) return [0, 0, 0, 0];
            const n = rng.gauss(0, 10);
            const topFace = (y <= 1 + frameW) ? 1.30 : 1.0;
            const botFace = (y >= 14 - frameW) ? 0.68 : 1.0;
            const leftFace = (x <= 1 + frameW) ? 0.80 : 1.0;
            return [clamp(r0*topFace*botFace*leftFace+n), clamp(g0*topFace*botFace*leftFace+n), clamp(b0*topFace*botFace*leftFace+n), 255];
        })
    );
}

/** Small powder/granule pile (concrete, silica, limestone). */
function powderItem(mainRgb, seed) {
    const rng = makePrng(seed + 1010);
    const [r0, g0, b0] = mainRgb;
    return Array.from({length:16}, (_, y) =>
        Array.from({length:16}, (_, x) => {
            // Pile silhouette: wider at bottom, rounded top
            const cx = 7.5;
            const pileH = 7; // total pile height, bottom at y=12
            const botY = 12, topY = botY - pileH;
            if (y < topY || y > botY) return [0, 0, 0, 0];
            const frac = (y - topY) / pileH; // 0 at top, 1 at bottom
            const halfW = 2.0 + 4.5 * frac;
            if (Math.abs(x - cx) > halfW) return [0, 0, 0, 0];
            // Coarse grain noise
            const grain = rng.gauss(0, 22);
            const light = 1.0 + 0.25 * (-(x - cx) - (y - 9.0)) / 10.0;
            return [clamp(r0*light+grain), clamp(g0*light+grain), clamp(b0*light+grain), 255];
        })
    );
}

/** Crystal / gem facets (quartz crystal, crystal oscillator). */
function crystalItem(mainRgb, seed) {
    const rng = makePrng(seed + 2020);
    const [r0, g0, b0] = mainRgb;
    return Array.from({length:16}, (_, y) =>
        Array.from({length:16}, (_, x) => {
            const cx = 7.5, cy = 8.0;
            const dx = x - cx, dy = y - cy;
            // Diamond / crystal shape: |dx|/5 + |dy|/7 <= 1
            const inCrystal = Math.abs(dx) / 5.5 + Math.abs(dy) / 7.5 <= 1.0;
            if (!inCrystal) {
                if (Math.abs(dx) / 5.5 + Math.abs(dy) / 7.5 <= 1.15) return [20, 18, 24, 120];
                return [0, 0, 0, 0];
            }
            const n = rng.gauss(0, 12);
            // Facets: top-left brightest, bottom-right darkest
            const face = dx < 0 && dy < 0 ? 1.45    // top-left facet
                       : dx > 0 && dy < 0 ? 1.15     // top-right facet
                       : dx < 0 && dy > 0 ? 0.88     // bottom-left facet
                       : 0.65;                        // bottom-right facet
            return [clamp(r0*face+n), clamp(g0*face+n), clamp(b0*face+n), 255];
        })
    );
}

// ---------------------------------------------------------------------------
// Texture specs  [generator, subdir, name, [R,G,B]]
// ---------------------------------------------------------------------------
const SPECS = [
    // ---- Block textures (ore + node) ----
    [stoneOre,     'block', 'caterium_ore',               [220,175,  0]],
    [deepslateOre, 'block', 'deepslate_caterium_ore',     [220,175,  0]],
    [stoneOre,     'block', 'bauxite_ore',                [180, 75, 45]],
    [deepslateOre, 'block', 'deepslate_bauxite_ore',      [180, 75, 45]],
    [stoneOre,     'block', 'raw_quartz_ore',             [218,210,200]],
    [deepslateOre, 'block', 'deepslate_raw_quartz_ore',   [218,210,200]],
    [stoneOre,     'block', 'sulfur_ore',                 [210,195, 10]],
    [deepslateOre, 'block', 'deepslate_sulfur_ore',       [210,195, 10]],
    [stoneOre,     'block', 'sam_ore',                    [130, 20,185]],
    [deepslateOre, 'block', 'deepslate_sam_ore',          [130, 20,185]],
    [resourceNode, 'block', 'iron_resource_node',         [155,105, 80]],
    [resourceNode, 'block', 'copper_resource_node',       [185,100, 65]],
    [resourceNode, 'block', 'limestone_resource_node',    [210,198,178]],
    [resourceNode, 'block', 'coal_resource_node',         [ 48, 45, 52]],
    [resourceNode, 'block', 'caterium_resource_node',     [200,158,  0]],
    [resourceNode, 'block', 'bauxite_resource_node',      [158, 62, 38]],
    [resourceNode, 'block', 'raw_quartz_resource_node',   [195,208,218]],
    [resourceNode, 'block', 'sulfur_resource_node',       [195,178,  0]],
    [resourceNode, 'block', 'sam_resource_node',          [ 88, 12,140]],

    // ---- Raw resource items ----
    [rawItem,      'item',  'raw_caterium',               [215,162,  0]],
    [rawItem,      'item',  'raw_bauxite',                [172, 68, 38]],
    [rawItem,      'item',  'raw_quartz',                 [205,200,192]],
    [rawItem,      'item',  'sulfur_crystal',             [205,190, 12]],
    [rawItem,      'item',  'sam_fragment',               [105, 15,162]],
    [powderItem,   'item',  'limestone',                  [212,202,182]],

    // ---- Iron chain ----
    [flatItem,     'item',  'iron_plate',                 [152,147,142]],
    [rodItem,      'item',  'iron_rod',                   [132,128,124]],
    [rawItem,      'item',  'screw',                      [118,114,110]],
    [flatItem,     'item',  'reinforced_iron_plate',      [138,132,125]],
    [frameItem,    'item',  'modular_frame',              [142,122,105]],

    // ---- Copper chain ----
    [wireItem,     'item',  'wire',                       [195,118, 75]],
    [wireItem,     'item',  'cable',                      [142, 82, 52]],
    [flatItem,     'item',  'copper_sheet',               [192,110, 68]],
    [gearItem,     'item',  'rotor',                      [178, 98, 58]],
    [gearItem,     'item',  'stator',                     [125,118,115]],
    [gearItem,     'item',  'motor',                      [100, 95, 90]],

    // ---- Steel chain ----
    [ingotItem,    'item',  'steel_ingot',                [108,112,122]],
    [rodItem,      'item',  'steel_beam',                 [ 92, 96,108]],
    [rodItem,      'item',  'steel_pipe',                 [ 98,102,112]],
    [frameItem,    'item',  'versatile_framework',        [115,108, 98]],
    [frameItem,    'item',  'encased_industrial_beam',    [ 72, 75, 85]],
    [frameItem,    'item',  'heavy_modular_frame',        [128,112, 98]],

    // ---- Concrete ----
    [powderItem,   'item',  'concrete',                   [ 80, 76, 72]],

    // ---- Caterium chain ----
    [ingotItem,    'item',  'caterium_ingot',             [218,172,  0]],
    [wireItem,     'item',  'quickwire',                  [212,162,  0]],
    [circuitItem,  'item',  'ai_limiter',                 [158,148, 58]],

    // ---- Quartz chain ----
    [crystalItem,  'item',  'quartz_crystal',             [195,210,225]],
    [powderItem,   'item',  'silica',                     [215,213,208]],
    [crystalItem,  'item',  'crystal_oscillator',         [162,195,220]],

    // ---- Electronics ----
    [circuitItem,  'item',  'circuit_board',              [ 45,128, 72]],
    [circuitItem,  'item',  'high_speed_connector',       [ 62,155, 85]],
    [circuitItem,  'item',  'computer',                   [ 32, 78, 50]],

    // ---- Aluminum chain ----
    [ingotItem,    'item',  'aluminum_ingot',             [188,188,195]],
    [flatItem,     'item',  'alclad_aluminum_sheet',      [178,175,172]],
    [rawItem,      'item',  'aluminum_casing',            [165,165,172]],

    // ---- SAM chain ----
    [crystalItem,  'item',  'sam_fluctuator',             [148, 42,195]],
];

// ---------------------------------------------------------------------------
// Generate
// ---------------------------------------------------------------------------
let count = 0;
for (const [gen, subdir, name, color] of SPECS) {
    const seed = [...name].reduce((s, c, i) => s + c.charCodeAt(0) * (i + 1), 0);
    const pixels = gen(color, seed);
    const filePath = path.join(BASE, subdir, `${name}.png`);
    writePng(filePath, pixels);
    process.stdout.write(`  ${subdir}/${name}.png\n`);
    count++;
}
console.log(`\nDone — ${count} textures written.`);
