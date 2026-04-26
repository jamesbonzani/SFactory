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

/** Machine Frame Input Port — same base as machineFrame but with a cyan ↓ arrow indicating items flow in. */
function machineFrameInput(_, seed) {
    const rng = makePrng(seed + 5010);
    function isArrow(x, y) {
        if (y >= 3 && y <= 8 && x >= 7 && x <= 8) return true; // stem
        if (y === 9  && x >= 5 && x <= 10) return true;         // arrowhead wing
        if (y === 10 && x >= 6 && x <=  9) return true;         // arrowhead body
        if (y === 11 && x >= 7 && x <=  8) return true;         // tip
        return false;
    }
    return Array.from({length:16}, (_, y) =>
        Array.from({length:16}, (_, x) => {
            const n = rng.gauss(0, 5);
            const isBorder = (x === 0 || x === 15 || y === 0 || y === 15);
            const isRivet  = ((x === 2 || x === 13) && (y === 2 || y === 13));
            const isGrid   = (x % 4 === 0 || y % 4 === 0);
            if (isBorder)       return [clamp(30+n),  clamp(32+n),  clamp(36+n),  255];
            if (isRivet)        return [clamp(190+n), clamp(188+n), clamp(185+n), 255];
            if (isArrow(x, y))  return [clamp(20+n),  clamp(190+n), clamp(220+n), 255]; // cyan
            if (isGrid)         return [clamp(52+n),  clamp(55+n),  clamp(62+n),  255];
            return [clamp(78+n), clamp(82+n), clamp(90+n), 255];
        })
    );
}

/** Machine Frame Output Port — same base as machineFrame but with an orange ↑ arrow indicating items flow out. */
function machineFrameOutput(_, seed) {
    const rng = makePrng(seed + 5020);
    function isArrow(x, y) {
        if (y === 4  && x >= 7 && x <= 8) return true;          // tip
        if (y === 5  && x >= 6 && x <= 9) return true;          // arrowhead body
        if (y === 6  && x >= 5 && x <= 10) return true;         // arrowhead wing
        if (y >= 7  && y <= 12 && x >= 7 && x <= 8) return true; // stem
        return false;
    }
    return Array.from({length:16}, (_, y) =>
        Array.from({length:16}, (_, x) => {
            const n = rng.gauss(0, 5);
            const isBorder = (x === 0 || x === 15 || y === 0 || y === 15);
            const isRivet  = ((x === 2 || x === 13) && (y === 2 || y === 13));
            const isGrid   = (x % 4 === 0 || y % 4 === 0);
            if (isBorder)       return [clamp(30+n),  clamp(32+n),  clamp(36+n),  255];
            if (isRivet)        return [clamp(190+n), clamp(188+n), clamp(185+n), 255];
            if (isArrow(x, y))  return [clamp(230+n), clamp(110+n), clamp(20+n),  255]; // orange
            if (isGrid)         return [clamp(52+n),  clamp(55+n),  clamp(62+n),  255];
            return [clamp(78+n), clamp(82+n), clamp(90+n), 255];
        })
    );
}

/** Smelter front face — dark panel with an orange glowing furnace circle. */
function smelterFront(_, seed) {
    const rng = makePrng(seed + 5100);
    const cx = 7.5, cy = 7.5, r = 4.5;
    return Array.from({length:16}, (_, y) =>
        Array.from({length:16}, (_, x) => {
            const n = rng.gauss(0, 8);
            const isBorder = (x === 0 || x === 15 || y === 0 || y === 15);
            if (isBorder) return [clamp(30+n), clamp(32+n), clamp(36+n), 255];
            const dx = x - cx, dy = y - cy;
            const dist = Math.sqrt(dx*dx + dy*dy);
            // Outer ring
            if (dist <= r && dist >= r - 1.5) {
                return [clamp(190+n), clamp(145+n), clamp(30+n), 255];
            }
            // Inner glow — orange core with radial falloff
            if (dist < r - 1.5) {
                const glow = 1.0 - 0.45 * (dist / (r - 1.5));
                return [clamp(230*glow+n), clamp(100*glow+n), clamp(10*glow+n), 255];
            }
            // Panel rivet/bolt dots at corners
            const isRivet = ((x === 2 || x === 13) && (y === 2 || y === 13));
            if (isRivet) return [clamp(150+n), clamp(148+n), clamp(145+n), 255];
            const stripe = Math.floor(y / 4) % 2 === 0 ? 4 : -4;
            return [clamp(68+stripe+n), clamp(72+stripe+n), clamp(80+stripe+n), 255];
        })
    );
}

/** Smelter side / top face — dark industrial steel panel matching the frame style. */
function smelterSide(_, seed) {
    const rng = makePrng(seed + 5200);
    return Array.from({length:16}, (_, y) =>
        Array.from({length:16}, (_, x) => {
            const n = rng.gauss(0, 5);
            const isBorder = (x === 0 || x === 15 || y === 0 || y === 15);
            const isRivet = ((x === 2 || x === 13) && (y === 2 || y === 13));
            const isSeam = (y === 7 || y === 8);
            if (isBorder) return [clamp(30+n), clamp(32+n), clamp(36+n), 255];
            if (isRivet)  return [clamp(170+n), clamp(168+n), clamp(165+n), 255];
            if (isSeam)   return [clamp(50+n), clamp(53+n), clamp(60+n), 255];
            const stripe = Math.floor(y / 4) % 2 === 0 ? 4 : -4;
            return [clamp(70+stripe+n), clamp(74+stripe+n), clamp(82+stripe+n), 255];
        })
    );
}

/** Constructor front face — dark panel with a teal rectangular forming slot. */
function constructorFront(_, seed) {
    const rng = makePrng(seed + 5400);
    return Array.from({length:16}, (_, y) =>
        Array.from({length:16}, (_, x) => {
            const n = rng.gauss(0, 7);
            const isBorder = (x === 0 || x === 15 || y === 0 || y === 15);
            if (isBorder) return [clamp(30+n), clamp(32+n), clamp(36+n), 255];
            const isRivet = ((x === 2 || x === 13) && (y === 2 || y === 13));
            if (isRivet) return [clamp(150+n), clamp(148+n), clamp(145+n), 255];
            // Teal forming slot: rounded rectangle in the centre
            const inSlot = (x >= 4 && x <= 11 && y >= 4 && y <= 11);
            const onSlotEdge = inSlot && (x === 4 || x === 11 || y === 4 || y === 11);
            if (onSlotEdge) return [clamp(20+n), clamp(160+n), clamp(180+n), 255]; // teal border
            if (inSlot) {
                // Inner slot — dark with slight teal glow
                const cx = 7.5, cy = 7.5;
                const dist = Math.sqrt((x-cx)*(x-cx) + (y-cy)*(y-cy));
                const glow = Math.max(0, 1.0 - dist / 4.0);
                return [clamp(15 + 25*glow + n), clamp(40 + 60*glow + n), clamp(50 + 80*glow + n), 255];
            }
            // Panel stripes
            const stripe = Math.floor(y / 4) % 2 === 0 ? 4 : -4;
            return [clamp(68+stripe+n), clamp(72+stripe+n), clamp(80+stripe+n), 255];
        })
    );
}

/** Constructor side / top face — matches smelter side but with teal seam. */
function constructorSide(_, seed) {
    const rng = makePrng(seed + 5500);
    return Array.from({length:16}, (_, y) =>
        Array.from({length:16}, (_, x) => {
            const n = rng.gauss(0, 5);
            const isBorder = (x === 0 || x === 15 || y === 0 || y === 15);
            const isRivet = ((x === 2 || x === 13) && (y === 2 || y === 13));
            const isSeam = (y === 7 || y === 8);
            if (isBorder) return [clamp(30+n), clamp(32+n), clamp(36+n), 255];
            if (isRivet)  return [clamp(170+n), clamp(168+n), clamp(165+n), 255];
            if (isSeam)   return [clamp(30+n), clamp(100+n), clamp(120+n), 255]; // teal seam
            const stripe = Math.floor(y / 4) % 2 === 0 ? 4 : -4;
            return [clamp(70+stripe+n), clamp(74+stripe+n), clamp(82+stripe+n), 255];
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

/** Miner side face — dark steel panel with horizontal rivet lines. */
function minerSide(_, seed) {
    const rng = makePrng(seed + 7000);
    return Array.from({length:16}, (_, y) =>
        Array.from({length:16}, (_, x) => {
            const isRivetRow = (y === 4 || y === 11);
            const isRivet = isRivetRow && (x === 3 || x === 12);
            const isBorder = (x === 0 || x === 15 || y === 0 || y === 15);
            if (isBorder) return [clamp(38 + rng.gauss(0,3)), clamp(40 + rng.gauss(0,3)), clamp(45 + rng.gauss(0,3)), 255];
            if (isRivet) return [200, 198, 195, 255];
            const n = rng.gauss(0, 5);
            const stripe = Math.floor(y / 4) % 2 === 0 ? 3 : -3;
            return [clamp(72+stripe+n), clamp(76+stripe+n), clamp(85+stripe+n), 255];
        })
    );
}

/** Miner top face — steel grate with circular drill hole. */
function minerTop(_, seed) {
    const rng = makePrng(seed + 7001);
    const cx = 7.5, cy = 7.5, r = 4.2;
    return Array.from({length:16}, (_, y) =>
        Array.from({length:16}, (_, x) => {
            const dx = x - cx, dy = y - cy;
            const dist = Math.sqrt(dx*dx + dy*dy);
            const isBorder = (x === 0 || x === 15 || y === 0 || y === 15);
            if (isBorder) return [38, 40, 45, 255];
            if (dist < r - 1.0) return [22, 20, 18, 255]; // drill hole
            if (dist < r)       return [55, 52, 48, 255]; // hole edge
            // Grate pattern
            const grate = (x % 3 === 0 || y % 3 === 0);
            const n = rng.gauss(0, 5);
            if (grate) return [clamp(55+n), clamp(58+n), clamp(65+n), 255];
            return [clamp(78+n), clamp(82+n), clamp(92+n), 255];
        })
    );
}

/** Miner front face — steel panel with orange output arrow/vent. */
function minerFront(_, seed) {
    const rng = makePrng(seed + 7002);
    return Array.from({length:16}, (_, y) =>
        Array.from({length:16}, (_, x) => {
            const isBorder = (x === 0 || x === 15 || y === 0 || y === 15);
            if (isBorder) return [38, 40, 45, 255];
            // Orange output vent band across middle
            if (y >= 6 && y <= 9) {
                if (x >= 3 && x <= 12) {
                    const bright = (y === 7 || y === 8) ? 1.2 : 0.8;
                    return [clamp(210*bright), clamp(120*bright), clamp(20*bright), 255];
                }
            }
            // Arrow chevron pointing down in vent
            if (y === 7 && (x === 7 || x === 8)) return [255, 255, 200, 255];
            if (y === 8 && (x === 6 || x === 9)) return [255, 255, 200, 255];
            const n = rng.gauss(0, 5);
            const stripe = Math.floor(y / 4) % 2 === 0 ? 3 : -3;
            return [clamp(72+stripe+n), clamp(76+stripe+n), clamp(85+stripe+n), 255];
        })
    );
}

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
// Conveyor block texture generators
// ---------------------------------------------------------------------------

/** Conveyor belt top face — coloured belt with transverse slat lines and a centre arrow. */
function conveyorTop(mainRgb, seed) {
    const rng = makePrng(seed + 3100);
    const [r0, g0, b0] = mainRgb;
    return Array.from({length:16}, (_, y) =>
        Array.from({length:16}, (_, x) => {
            const n = rng.gauss(0, 8);
            // Transverse slat lines every 4 pixels (perpendicular to direction of travel)
            const isSlat = (y % 4 === 0);
            // Outer edge rails (1px wide) are darker
            const isRail = (x === 0 || x === 15);
            // Centre arrow chevrons pointing "north" (toward lower y = output direction)
            const arrowRow1 = (y === 6  && (x === 7 || x === 8));
            const arrowRow2 = (y === 7  && (x === 6 || x === 9));
            const arrowRow3 = (y === 8  && (x === 5 || x === 10));
            const isArrow = arrowRow1 || arrowRow2 || arrowRow3;

            if (isArrow)  return [255, 255, 220, 220];
            if (isRail)   return [clamp(r0*0.55+n), clamp(g0*0.55+n), clamp(b0*0.55+n), 255];
            if (isSlat)   return [clamp(r0*0.70+n), clamp(g0*0.70+n), clamp(b0*0.70+n), 255];
            return [clamp(r0+n), clamp(g0+n), clamp(b0+n), 255];
        })
    );
}

/** Conveyor corner-left top face.
 *  Belt enters from WEST (x=0) and exits NORTH (y=0) when facing=NORTH.
 *  "/" diagonal slats + 2-px-thick L-shaped arrow with northward exit chevron. */
function conveyorCornerLeftTop(mainRgb, seed) {
    const rng = makePrng(seed + 3300);
    const [r0, g0, b0] = mainRgb;
    return Array.from({length:16}, (_, y) =>
        Array.from({length:16}, (_, x) => {
            const n = rng.gauss(0, 8);
            // "/" diagonal slats: x+y = multiple of 4 (run SW→NE)
            const isSlat = ((x + y) % 4 === 0);
            // Rails on the WEST entry face and NORTH exit face
            const isRail = (x === 0 || y === 0);
            // 2-px-thick L-arrow: → arm along y=7-8 from x=1..8, ↑ arm along x=7-8 from y=3..8
            const isArrow = (y >= 7 && y <= 8 && x >= 1 && x <= 8)
                         || (x >= 7 && x <= 8 && y >= 3 && y <= 8);
            // Northward exit chevron (↑ arrowhead) centred at x=7-8
            const isHead  = (y === 2 && (x === 6 || x === 9))
                         || (y === 1 && (x === 7 || x === 8));

            if (isRail)  return [clamp(r0*0.55+n), clamp(g0*0.55+n), clamp(b0*0.55+n), 255];
            if (isHead)  return [255, 255, 220, 220];
            if (isArrow) return [255, 255, 220, 180];
            if (isSlat)  return [clamp(r0*0.70+n), clamp(g0*0.70+n), clamp(b0*0.70+n), 255];
            return [clamp(r0+n), clamp(g0+n), clamp(b0+n), 255];
        })
    );
}

/** Conveyor corner-right top face.
 *  Belt enters from EAST (x=15) and exits NORTH (y=0) when facing=NORTH.
 *  "\" diagonal slats + mirrored L-shaped arrow with northward exit chevron. */
function conveyorCornerRightTop(mainRgb, seed) {
    const rng = makePrng(seed + 3400);
    const [r0, g0, b0] = mainRgb;
    return Array.from({length:16}, (_, y) =>
        Array.from({length:16}, (_, x) => {
            const n = rng.gauss(0, 8);
            // "\" diagonal slats: x-y = multiple of 4 (run NW→SE)
            const isSlat = (((x - y + 32) % 4) === 0);
            // Rails on the EAST entry face and NORTH exit face
            const isRail = (x === 15 || y === 0);
            // 2-px-thick L-arrow: ← arm along y=7-8 from x=7..14, ↑ arm along x=7-8 from y=3..8
            const isArrow = (y >= 7 && y <= 8 && x >= 7 && x <= 14)
                         || (x >= 7 && x <= 8 && y >= 3 && y <= 8);
            // Northward exit chevron (↑ arrowhead) centred at x=7-8
            const isHead  = (y === 2 && (x === 6 || x === 9))
                         || (y === 1 && (x === 7 || x === 8));

            if (isRail)  return [clamp(r0*0.55+n), clamp(g0*0.55+n), clamp(b0*0.55+n), 255];
            if (isHead)  return [255, 255, 220, 220];
            if (isArrow) return [255, 255, 220, 180];
            if (isSlat)  return [clamp(r0*0.70+n), clamp(g0*0.70+n), clamp(b0*0.70+n), 255];
            return [clamp(r0+n), clamp(g0+n), clamp(b0+n), 255];
        })
    );
}

/** Conveyor belt side face — thin dark metal panel. */
function conveyorSide(_, seed) {
    const rng = makePrng(seed + 3200);
    return Array.from({length:16}, (_, y) =>
        Array.from({length:16}, (_, x) => {
            // The side is only 4px tall in the world; top edge is brighter
            const isTopEdge = (y === 0 || y === 1);
            const isBotEdge = (y === 14 || y === 15);
            const n = rng.gauss(0, 5);
            if (isTopEdge) return [clamp(95+n), clamp(98+n), clamp(108+n), 255];
            if (isBotEdge) return [clamp(40+n), clamp(42+n), clamp(48+n), 255];
            return [clamp(68+n), clamp(72+n), clamp(80+n), 255];
        })
    );
}

// ---------------------------------------------------------------------------
// Assembler textures
// ---------------------------------------------------------------------------

/**
 * Assembler front face — dark panel with two teal input slots (A, B) feeding
 * an amber output slot below, showing the 2-in-1-out assembly pattern.
 */
function assemblerFront(_, seed) {
    const rng = makePrng(seed + 5600);
    return Array.from({length:16}, (_, y) =>
        Array.from({length:16}, (_, x) => {
            const n = rng.gauss(0, 7);
            const isBorder = (x === 0 || x === 15 || y === 0 || y === 15);
            if (isBorder) return [clamp(30+n), clamp(32+n), clamp(36+n), 255];
            const isRivet = ((x === 2 || x === 13) && (y === 2 || y === 13));
            if (isRivet) return [clamp(150+n), clamp(148+n), clamp(145+n), 255];

            // Left input slot (teal border + dark interior)
            const leftSlot = (x >= 2 && x <= 6 && y >= 3 && y <= 7);
            const leftEdge = leftSlot && (x === 2 || x === 6 || y === 3 || y === 7);
            if (leftEdge) return [clamp(20+n), clamp(160+n), clamp(180+n), 255];
            if (leftSlot) return [clamp(10+n), clamp(35+n), clamp(45+n), 255];

            // Right input slot (teal border + dark interior)
            const rightSlot = (x >= 9 && x <= 13 && y >= 3 && y <= 7);
            const rightEdge = rightSlot && (x === 9 || x === 13 || y === 3 || y === 7);
            if (rightEdge) return [clamp(20+n), clamp(160+n), clamp(180+n), 255];
            if (rightSlot) return [clamp(10+n), clamp(35+n), clamp(45+n), 255];

            // Converging connector lines (A and B slots → output)
            const connLeft  = (x >= 4 && x <= 5 && y >= 7 && y <= 10);
            const connRight = (x >= 10 && x <= 11 && y >= 7 && y <= 10);
            const connMid   = (x >= 5 && x <= 10 && y >= 9 && y <= 10);
            const connDown  = (x >= 7 && x <= 8 && y >= 10 && y <= 11);
            if (connLeft || connRight || connMid || connDown)
                return [clamp(130+n), clamp(120+n), clamp(30+n), 255]; // amber connector

            // Output slot (amber border + dark interior)
            const outSlot = (x >= 5 && x <= 10 && y >= 11 && y <= 14);
            const outEdge = outSlot && (x === 5 || x === 10 || y === 11 || y === 14);
            if (outEdge) return [clamp(210+n), clamp(140+n), clamp(15+n), 255];
            if (outSlot) return [clamp(70+n), clamp(45+n), clamp(8+n), 255];

            const stripe = Math.floor(y / 4) % 2 === 0 ? 4 : -4;
            return [clamp(68+stripe+n), clamp(72+stripe+n), clamp(80+stripe+n), 255];
        })
    );
}

/** Assembler side / top face — dark steel panel with amber seam. */
function assemblerSide(_, seed) {
    const rng = makePrng(seed + 5700);
    return Array.from({length:16}, (_, y) =>
        Array.from({length:16}, (_, x) => {
            const n = rng.gauss(0, 5);
            const isBorder = (x === 0 || x === 15 || y === 0 || y === 15);
            const isRivet  = ((x === 2 || x === 13) && (y === 2 || y === 13));
            const isSeam   = (y === 7 || y === 8);
            if (isBorder) return [clamp(30+n), clamp(32+n), clamp(36+n), 255];
            if (isRivet)  return [clamp(170+n), clamp(168+n), clamp(165+n), 255];
            if (isSeam)   return [clamp(160+n), clamp(130+n), clamp(20+n), 255]; // amber seam
            const stripe = Math.floor(y / 4) % 2 === 0 ? 4 : -4;
            return [clamp(70+stripe+n), clamp(74+stripe+n), clamp(82+stripe+n), 255];
        })
    );
}

// ---------------------------------------------------------------------------
// Splitter & Merger textures
// ---------------------------------------------------------------------------

/**
 * Splitter top face — dark metal with a Y-split flow diagram.
 * FACING=NORTH: output exits NORTH (y=0), inputs from SOUTH (y=15),
 * secondary outputs to EAST (x=15) and WEST (x=0).
 * Arrows are amber [230,195,20].
 */
function splitterTop(_, seed) {
    const rng = makePrng(seed + 6000);
    const AR = 230, AG = 195, AB = 20;
    return Array.from({length:16}, (_, y) =>
        Array.from({length:16}, (_, x) => {
            const n = rng.gauss(0, 5);
            // Arrowheads (bright, highest priority)
            const northHead = (y === 1 && x >= 7 && x <= 8) || (y === 2 && (x === 6 || x === 9));
            const eastHead  = (x === 14 && y >= 7 && y <= 8) || (x === 13 && (y === 6 || y === 9));
            const westHead  = (x === 1  && y >= 7 && y <= 8) || (x === 2  && (y === 6 || y === 9));
            // Shafts
            const northShaft = (x >= 7 && x <= 8 && y >= 3 && y <= 6);
            const eastShaft  = (y >= 7 && y <= 8 && x >= 9 && x <= 12);
            const westShaft  = (y >= 7 && y <= 8 && x >= 3 && x <= 6);
            const southShaft = (x >= 7 && x <= 8 && y >= 9 && y <= 14); // input
            const junction   = (x >= 7 && x <= 8 && y >= 7 && y <= 8);
            const isHead  = northHead || eastHead || westHead;
            const isShaft = northShaft || eastShaft || westShaft || southShaft || junction;
            const isBorder = (x === 0 || x === 15 || y === 0 || y === 15);
            const isRivet  = ((x === 2 || x === 13) && (y === 2 || y === 13));
            const isGrid   = (x % 4 === 0 || y % 4 === 0);
            if (isHead)   return [clamp(AR+40+n), clamp(AG+40+n), clamp(AB+n), 255];
            if (isShaft)  return [clamp(AR+n),    clamp(AG+n),    clamp(AB+n), 255];
            if (isBorder) return [clamp(30+n), clamp(32+n), clamp(36+n), 255];
            if (isRivet)  return [clamp(190+n), clamp(188+n), clamp(185+n), 255];
            if (isGrid)   return [clamp(52+n), clamp(55+n), clamp(62+n), 255];
            return [clamp(78+n), clamp(82+n), clamp(90+n), 255];
        })
    );
}

/** Splitter front face — dark panel with amber ↑ arrow (output direction). */
function splitterFront(_, seed) {
    const rng = makePrng(seed + 6010);
    const AR = 230, AG = 195, AB = 20;
    function isArrow(x, y) {
        if (y === 4  && x >= 7 && x <= 8) return true;  // tip
        if (y === 5  && x >= 6 && x <= 9) return true;  // arrowhead body
        if (y === 6  && x >= 5 && x <= 10) return true; // arrowhead wing
        if (y >= 7  && y <= 12 && x >= 7 && x <= 8) return true; // stem
        return false;
    }
    return Array.from({length:16}, (_, y) =>
        Array.from({length:16}, (_, x) => {
            const n = rng.gauss(0, 5);
            const isBorder = (x === 0 || x === 15 || y === 0 || y === 15);
            const isRivet  = ((x === 2 || x === 13) && (y === 2 || y === 13));
            const isGrid   = (x % 4 === 0 || y % 4 === 0);
            if (isArrow(x, y)) return [clamp(AR+n), clamp(AG+n), clamp(AB+n), 255];
            if (isBorder)      return [clamp(30+n), clamp(32+n), clamp(36+n), 255];
            if (isRivet)       return [clamp(190+n), clamp(188+n), clamp(185+n), 255];
            if (isGrid)        return [clamp(52+n), clamp(55+n), clamp(62+n), 255];
            return [clamp(78+n), clamp(82+n), clamp(90+n), 255];
        })
    );
}

/** Splitter side face — dark steel panel with amber seam. */
function splitterSide(_, seed) {
    const rng = makePrng(seed + 6020);
    return Array.from({length:16}, (_, y) =>
        Array.from({length:16}, (_, x) => {
            const n = rng.gauss(0, 5);
            const isBorder = (x === 0 || x === 15 || y === 0 || y === 15);
            const isRivet  = ((x === 2 || x === 13) && (y === 2 || y === 13));
            const isSeam   = (y === 7 || y === 8);
            if (isBorder) return [clamp(30+n), clamp(32+n), clamp(36+n), 255];
            if (isRivet)  return [clamp(170+n), clamp(168+n), clamp(165+n), 255];
            if (isSeam)   return [clamp(140+n), clamp(110+n), clamp(10+n), 255]; // amber seam
            const stripe = Math.floor(y / 4) % 2 === 0 ? 4 : -4;
            return [clamp(70+stripe+n), clamp(74+stripe+n), clamp(82+stripe+n), 255];
        })
    );
}

/**
 * Merger top face — dark metal with a Y-funnel flow diagram.
 * FACING=NORTH: output exits NORTH (y=0), inputs from SOUTH (y=15),
 * EAST (x=15), and WEST (x=0). Arrows are teal [20,185,175].
 */
function mergerTop(_, seed) {
    const rng = makePrng(seed + 6100);
    const CR = 20, CG = 185, CB = 175;
    return Array.from({length:16}, (_, y) =>
        Array.from({length:16}, (_, x) => {
            const n = rng.gauss(0, 5);
            // Arrowheads — inward for inputs, outward for output
            const northHead = (y === 1 && x >= 7 && x <= 8) || (y === 2 && (x === 6 || x === 9));   // output (→ north)
            const southHead = (y === 9  && x >= 7 && x <= 8) || (y === 10 && (x === 6 || x === 9)); // south input (→ up)
            const eastHead  = (x === 9  && y >= 7 && y <= 8) || (x === 10 && (y === 6 || y === 9)); // east input (→ left)
            const westHead  = (x === 6  && y >= 7 && y <= 8) || (x === 5  && (y === 6 || y === 9)); // west input (→ right)
            // Shafts
            const northShaft = (x >= 7 && x <= 8 && y >= 3 && y <= 6);   // output shaft
            const southShaft = (x >= 7 && x <= 8 && y >= 11 && y <= 14); // south input shaft
            const eastShaft  = (y >= 7 && y <= 8 && x >= 11 && x <= 14); // east input shaft
            const westShaft  = (y >= 7 && y <= 8 && x >= 1  && x <= 4);  // west input shaft
            const junction   = (x >= 7 && x <= 8 && y >= 7 && y <= 8);
            const isHead  = northHead || southHead || eastHead || westHead;
            const isShaft = northShaft || southShaft || eastShaft || westShaft || junction;
            const isBorder = (x === 0 || x === 15 || y === 0 || y === 15);
            const isRivet  = ((x === 2 || x === 13) && (y === 2 || y === 13));
            const isGrid   = (x % 4 === 0 || y % 4 === 0);
            if (isHead)   return [clamp(CR+40+n), clamp(CG+40+n), clamp(CB+n), 255];
            if (isShaft)  return [clamp(CR+n),    clamp(CG+n),    clamp(CB+n), 255];
            if (isBorder) return [clamp(30+n), clamp(32+n), clamp(36+n), 255];
            if (isRivet)  return [clamp(190+n), clamp(188+n), clamp(185+n), 255];
            if (isGrid)   return [clamp(52+n), clamp(55+n), clamp(62+n), 255];
            return [clamp(78+n), clamp(82+n), clamp(90+n), 255];
        })
    );
}

/** Merger front face — dark panel with teal ↑ arrow (output direction). */
function mergerFront(_, seed) {
    const rng = makePrng(seed + 6110);
    const CR = 20, CG = 185, CB = 175;
    function isArrow(x, y) {
        if (y === 4  && x >= 7 && x <= 8) return true;  // tip
        if (y === 5  && x >= 6 && x <= 9) return true;  // arrowhead body
        if (y === 6  && x >= 5 && x <= 10) return true; // arrowhead wing
        if (y >= 7  && y <= 12 && x >= 7 && x <= 8) return true; // stem
        return false;
    }
    return Array.from({length:16}, (_, y) =>
        Array.from({length:16}, (_, x) => {
            const n = rng.gauss(0, 5);
            const isBorder = (x === 0 || x === 15 || y === 0 || y === 15);
            const isRivet  = ((x === 2 || x === 13) && (y === 2 || y === 13));
            const isGrid   = (x % 4 === 0 || y % 4 === 0);
            if (isArrow(x, y)) return [clamp(CR+n), clamp(CG+n), clamp(CB+n), 255];
            if (isBorder)      return [clamp(30+n), clamp(32+n), clamp(36+n), 255];
            if (isRivet)       return [clamp(190+n), clamp(188+n), clamp(185+n), 255];
            if (isGrid)        return [clamp(52+n), clamp(55+n), clamp(62+n), 255];
            return [clamp(78+n), clamp(82+n), clamp(90+n), 255];
        })
    );
}

/** Merger side face — dark steel panel with teal seam. */
function mergerSide(_, seed) {
    const rng = makePrng(seed + 6120);
    return Array.from({length:16}, (_, y) =>
        Array.from({length:16}, (_, x) => {
            const n = rng.gauss(0, 5);
            const isBorder = (x === 0 || x === 15 || y === 0 || y === 15);
            const isRivet  = ((x === 2 || x === 13) && (y === 2 || y === 13));
            const isSeam   = (y === 7 || y === 8);
            if (isBorder) return [clamp(30+n), clamp(32+n), clamp(36+n), 255];
            if (isRivet)  return [clamp(170+n), clamp(168+n), clamp(165+n), 255];
            if (isSeam)   return [clamp(30+n), clamp(135+n), clamp(140+n), 255]; // teal seam
            const stripe = Math.floor(y / 4) % 2 === 0 ? 4 : -4;
            return [clamp(70+stripe+n), clamp(74+stripe+n), clamp(82+stripe+n), 255];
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

    // ---- Multiblock machine textures ----
    [machineFrame,       'block', 'machine_frame',        null],
    [machineFrameInput,  'block', 'machine_frame_input',  null],
    [machineFrameOutput, 'block', 'machine_frame_output', null],
    [smelterFront,      'block', 'smelter_front',          null],
    [smelterSide,       'block', 'smelter_side',          null],
    [smelterSide,       'block', 'smelter_top',           null],
    [constructorFront,  'block', 'constructor_front',     null],
    [constructorSide,   'block', 'constructor_side',      null],
    [constructorSide,   'block', 'constructor_top',       null],
    [buildGun,          'item',  'build_gun',             null],
    [conveyorPlanner,   'item',  'conveyor_planner',      null],

    // ---- Miner Mk.1 block faces ----
    [minerSide,     'block', 'miner_mk1_side',            null],
    [minerTop,      'block', 'miner_mk1_top',             null],
    [minerFront,    'block', 'miner_mk1_front',           null],

    // ---- Conveyor belt block faces ----
    [conveyorTop,            'block', 'conveyor_mk1_top',                [204, 120,  30]],  // orange
    [conveyorSide,           'block', 'conveyor_mk1_side',               null],
    [conveyorCornerLeftTop,  'block', 'conveyor_mk1_corner_left_top',    [204, 120,  30]],
    [conveyorCornerRightTop, 'block', 'conveyor_mk1_corner_right_top',   [204, 120,  30]],
    [conveyorTop,            'block', 'conveyor_mk2_top',                [ 30, 155, 175]],  // teal
    [conveyorSide,           'block', 'conveyor_mk2_side',               null],
    [conveyorCornerLeftTop,  'block', 'conveyor_mk2_corner_left_top',    [ 30, 155, 175]],
    [conveyorCornerRightTop, 'block', 'conveyor_mk2_corner_right_top',   [ 30, 155, 175]],

    // ---- Assembler block faces ----
    [assemblerFront, 'block', 'assembler_front', null],
    [assemblerSide,  'block', 'assembler_side',  null],
    [assemblerSide,  'block', 'assembler_top',   null],

    // ---- Splitter & Merger block faces ----
    [splitterTop,   'block', 'splitter_top',   null],
    [splitterFront, 'block', 'splitter_front', null],
    [splitterSide,  'block', 'splitter_side',  null],
    [mergerTop,     'block', 'merger_top',     null],
    [mergerFront,   'block', 'merger_front',   null],
    [mergerSide,    'block', 'merger_side',    null],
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
