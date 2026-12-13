/**
 * Generates all SFactory block and item textures as 16x16 PNGs.
 * Pure Node.js stdlib — no npm packages required.
 * Run: node generate_textures.js
 */

const fs   = require('fs');
const path = require('path');
const zlib = require('zlib');

const BASE = path.join(__dirname,
    'src/main/resources/assets/sfactory/textures');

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
// ITEM texture generators — processed items
// ---------------------------------------------------------------------------

// ---------------------------------------------------------------------------
// Sized PNG writer (for GUI textures that aren't 16x16)
// ---------------------------------------------------------------------------
function writePngSized(filePath, pixels, w, h) {
    const sig = Buffer.from([0x89,0x50,0x4E,0x47,0x0D,0x0A,0x1A,0x0A]);
    const ihdrData = Buffer.alloc(13);
    ihdrData.writeUInt32BE(w, 0); ihdrData.writeUInt32BE(h, 4);
    ihdrData[8]=8; ihdrData[9]=6;
    const ihdr = pngChunk('IHDR', ihdrData);
    const rows = pixels.map(row => {
        const buf = Buffer.alloc(1 + w * 4); buf[0] = 0;
        for (let x = 0; x < w; x++) {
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
// Multiblock machine texture generators
// ---------------------------------------------------------------------------

/** Machine Frame — dark metallic block with a raised grid of cross-hatched lines and corner rivets. */
function machineFrame(_, seed) {
    const rng = makePrng(seed + 5000);
    return Array.from({length:16}, (_, y) =>
        Array.from({length:16}, (_, x) => {
            const n = rng.gauss(0, 5);
            const isBorder = (x === 0 || x === 15 || y === 0 || y === 15);
            const isGrid = (x % 4 === 0 || y % 4 === 0);
            const isRivet = ((x === 2 || x === 13) && (y === 2 || y === 13));
            if (isBorder) return [clamp(30+n), clamp(32+n), clamp(36+n), 255];
            if (isRivet)  return [clamp(190+n), clamp(188+n), clamp(185+n), 255];
            if (isGrid)   return [clamp(52+n), clamp(55+n), clamp(62+n), 255];
            return [clamp(78+n), clamp(82+n), clamp(90+n), 255];
        })
    );
}

/** Build Gun item — orange futuristic handgun silhouette pointing right. */
function buildGun(_, seed) {
    const rng = makePrng(seed + 5300);
    // Gun shape: body rows 3-9, barrel rows 4-6, grip rows 9-12
    // Coordinates as [minX, maxX] per row (or null for no pixel)
    const BODY = [
        //  y:  minX  maxX
        [null],          // 0
        [null],          // 1
        [null],          // 2
        [8, 12],         // 3 — top of body
        [2, 14],         // 4 — barrel top
        [0, 14],         // 5 — barrel middle
        [2, 14],         // 6 — barrel bottom
        [6, 12],         // 7 — body
        [7, 11],         // 8 — body lower
        [4,  7],         // 9 — grip top
        [4,  7],         // 10 — grip
        [4,  6],         // 11 — grip lower
        [null],          // 12
        [null],          // 13
        [null],          // 14
        [null],          // 15
    ];
    return Array.from({length:16}, (_, y) =>
        Array.from({length:16}, (_, x) => {
            const seg = BODY[y];
            if (!seg || seg[0] === null) return [0, 0, 0, 0];
            const [minX, maxX] = seg;
            if (x < minX || x > maxX) return [0, 0, 0, 0];
            const n = rng.gauss(0, 10);
            // Orange body; slightly brighter on top-left edges
            const topLight = (y <= 4) ? 1.25 : 1.0;
            const sideLight = (x === minX) ? 0.72 : 1.0;
            const r = clamp(210 * topLight * sideLight + n);
            const g = clamp(105 * topLight * sideLight + n);
            const b = clamp(20 * topLight * sideLight + n);
            // Barrel highlight strip at y=5
            if (y === 5 && x >= 2 && x <= 5) return [clamp(240+n), clamp(190+n), clamp(80+n), 255];
            return [r, g, b, 255];
        })
    );
}

/** Conveyor Planner item — pencil-shaped tool with an amber arrow on a dark handle. */
function conveyorPlanner(_, seed) {
    const rng = makePrng(seed + 7000);
    // Tool silhouette: thin pencil pointing bottom-right (tip at rows 11-14, shaft rows 2-10, eraser row 0-1)
    // x coordinates per row [minX, maxX] or null
    const BODY = [
        [6, 9],   // 0 — eraser (pink/light)
        [6, 9],   // 1 — eraser band
        [6, 9],   // 2 — shaft top
        [6, 9],   // 3
        [6, 9],   // 4
        [6, 9],   // 5
        [6, 9],   // 6
        [6, 9],   // 7
        [7, 9],   // 8
        [7, 9],   // 9
        [8, 9],   // 10
        [8, 8],   // 11 — tip begin
        [8, 8],   // 12
        null,     // 13
        null,     // 14
        null,     // 15
    ];
    // Amber arrow overlay in rows 3-7, x 1-5 (pointing right)
    const ARROW_ROWS = [4, 5, 6];
    const ARROW_HEAD = [[3, 5], [2, 5], [3, 5]]; // arrowhead shape
    return Array.from({length: 16}, (_, y) =>
        Array.from({length: 16}, (_, x) => {
            // Check arrow
            const arrowIdx = ARROW_ROWS.indexOf(y);
            if (arrowIdx >= 0) {
                const [ax, bx] = ARROW_HEAD[arrowIdx];
                if (x >= ax && x <= bx) {
                    const n = rng.gauss(0, 8);
                    return [clamp(220 + n), clamp(150 + n), clamp(20 + n), 255]; // amber
                }
            }
            const seg = BODY[y];
            if (!seg) return [0, 0, 0, 0];
            const [minX, maxX] = seg;
            if (x < minX || x > maxX) return [0, 0, 0, 0];
            const n = rng.gauss(0, 8);
            // Eraser band (rows 0-1): pinkish
            if (y <= 1) return [clamp(200 + n), clamp(160 + n), clamp(160 + n), 255];
            // Metal band (row 2): silver
            if (y === 2) return [clamp(180 + n), clamp(180 + n), clamp(185 + n), 255];
            // Tip (rows 10-12): lighter wood
            if (y >= 10) return [clamp(195 + n), clamp(155 + n), clamp(90 + n), 255];
            // Handle: dark charcoal
            const shade = (x === minX || x === maxX) ? -20 : 0;
            return [clamp(55 + shade + n), clamp(58 + shade + n), clamp(65 + shade + n), 255];
        })
    );
}

// ---------------------------------------------------------------------------
// Machine block face generators
// ---------------------------------------------------------------------------

/** 176×166 Miner GUI background texture. */
function minerGui() {
    const W = 176, H = 166;
    // Slot positions: 4 cols × 2 rows, starting at (52, 22), each 18px apart
    const SLOT_COL = 52, SLOT_ROW1 = 22, SLOT_ROW2 = 40;
    // Progress bar: x=70, y=63, w=36, h=7
    const BAR_X = 70, BAR_Y = 63, BAR_W = 36, BAR_H = 7;
    // Player inv: 9 cols at x=8, rows at y=84, 102, 120; hotbar at y=142

    function isSlotArea(x, y) {
        for (let col = 0; col < 4; col++) {
            const sx = SLOT_COL + col * 18;
            if (x >= sx && x < sx + 16 && y >= SLOT_ROW1 && y < SLOT_ROW1 + 16) return true;
            if (x >= sx && x < sx + 16 && y >= SLOT_ROW2 && y < SLOT_ROW2 + 16) return true;
        }
        // Player inv slots
        for (let row = 0; row < 3; row++) {
            for (let col = 0; col < 9; col++) {
                const sx = 8 + col * 18, sy = 84 + row * 18;
                if (x >= sx && x < sx + 16 && y >= sy && y < sy + 16) return true;
            }
        }
        // Hotbar
        for (let col = 0; col < 9; col++) {
            const sx = 8 + col * 18, sy = 142;
            if (x >= sx && x < sx + 16 && y >= sy && y < sy + 16) return true;
        }
        return false;
    }

    function isSlotBorder(x, y) {
        // 1-px dark border around each slot hole
        for (let col = 0; col < 4; col++) {
            const sx = SLOT_COL + col * 18 - 1;
            for (const sy of [SLOT_ROW1 - 1, SLOT_ROW2 - 1]) {
                if (x >= sx && x <= sx + 17 && y >= sy && y <= sy + 17) {
                    if (x === sx || x === sx+17 || y === sy || y === sy+17) return true;
                }
            }
        }
        for (let row = 0; row < 3; row++) {
            for (let col = 0; col < 9; col++) {
                const sx = 8 + col * 18 - 1, sy = 84 + row * 18 - 1;
                if (x >= sx && x <= sx+17 && y >= sy && y <= sy+17) {
                    if (x === sx || x === sx+17 || y === sy || y === sy+17) return true;
                }
            }
        }
        for (let col = 0; col < 9; col++) {
            const sx = 8 + col * 18 - 1, sy = 141;
            if (x >= sx && x <= sx+17 && y >= sy && y <= sy+17) {
                if (x === sx || x === sx+17 || y === sy || y === sy+17) return true;
            }
        }
        return false;
    }

    return {
        w: W, h: H,
        pixels: Array.from({length: H}, (_, y) =>
            Array.from({length: W}, (_, x) => {
                // Outer border
                if (x === 0 || x === W-1 || y === 0 || y === H-1)
                    return [55, 55, 55, 255];
                // Main panel background
                const bg = [198, 198, 198, 255];
                if (isSlotArea(x, y)) return [139, 139, 139, 255]; // slot interior
                if (isSlotBorder(x, y)) return [85, 85, 85, 255];
                // Progress bar outline
                if (x >= BAR_X-1 && x <= BAR_X+BAR_W && y >= BAR_Y-1 && y <= BAR_Y+BAR_H) {
                    if (x === BAR_X-1 || x === BAR_X+BAR_W || y === BAR_Y-1 || y === BAR_Y+BAR_H)
                        return [85, 85, 85, 255];
                    return [50, 50, 50, 255]; // empty bar background
                }
                // Divider line above player inventory
                if (y === 80 && x >= 7 && x <= 169) return [128, 128, 128, 255];
                return bg;
            })
        )
    };
}

// ---------------------------------------------------------------------------
// Texture specs  [generator, subdir, name, [R,G,B]]
// ---------------------------------------------------------------------------
const SPECS = [
    // ---- Block textures (ore + node) ----
    [stoneOre,     'block', 'aurite_ore',               [220,175,  0]],
    [deepslateOre, 'block', 'deepslate_aurite_ore',     [220,175,  0]],
    [stoneOre,     'block', 'bauxite_ore',                [180, 75, 45]],
    [deepslateOre, 'block', 'deepslate_bauxite_ore',      [180, 75, 45]],
    [stoneOre,     'block', 'raw_quartz_ore',             [218,210,200]],
    [deepslateOre, 'block', 'deepslate_raw_quartz_ore',   [218,210,200]],
    [stoneOre,     'block', 'sulfur_ore',                 [210,195, 10]],
    [deepslateOre, 'block', 'deepslate_sulfur_ore',       [210,195, 10]],
    [stoneOre,     'block', 'umbrite_ore',                    [130, 20,185]],
    [deepslateOre, 'block', 'deepslate_umbrite_ore',          [130, 20,185]],
    [resourceNode, 'block', 'iron_resource_node',         [155,105, 80]],
    [resourceNode, 'block', 'copper_resource_node',       [185,100, 65]],
    [resourceNode, 'block', 'limestone_resource_node',    [210,198,178]],
    [resourceNode, 'block', 'coal_resource_node',         [ 48, 45, 52]],
    [resourceNode, 'block', 'aurite_resource_node',     [200,158,  0]],
    [resourceNode, 'block', 'bauxite_resource_node',      [158, 62, 38]],
    [resourceNode, 'block', 'raw_quartz_resource_node',   [195,208,218]],
    [resourceNode, 'block', 'sulfur_resource_node',       [195,178,  0]],
    [resourceNode, 'block', 'umbrite_resource_node',          [ 88, 12,140]],

    // ---- Multiblock machine textures ----
    [machineFrame,       'block', 'machine_frame',        null],
    [buildGun,          'item',  'build_gun',             null],
    [conveyorPlanner,   'item',  'conveyor_planner',      null],


    // ---- Assembler block faces ----
];

// GUI textures — special-cased (non-16×16)
const GUI_SPECS = [
    { name: 'miner', gen: minerGui },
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

for (const { name, gen } of GUI_SPECS) {
    const result = gen();
    const filePath = path.join(BASE, 'gui', `${name}.png`);
    writePngSized(filePath, result.pixels, result.w, result.h);
    process.stdout.write(`  gui/${name}.png\n`);
    count++;
}

console.log(`\nDone — ${count} textures written.`);
