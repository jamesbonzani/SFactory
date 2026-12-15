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
    // ---- Multiblock machine textures ----
    [machineFrame,       'block', 'machine_frame',        null],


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
