// Generates the Mezban app icons (cloche mark) as PNG files.
// Pure Node — no image dependencies. Run: npm run icons
import { deflateSync } from 'node:zlib';
import { mkdirSync, writeFileSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';

const root = join(dirname(fileURLToPath(import.meta.url)), '..');
const GREEN = [23, 69, 47, 255];
const CREAM = [250, 246, 240, 255];
const GOLD = [217, 154, 43, 255];
const CLAY = [194, 81, 44, 255];
const CLEAR = [0, 0, 0, 0];

const crcTable = Array.from({ length: 256 }, (_, n) => {
  let c = n;
  for (let k = 0; k < 8; k++) c = c & 1 ? 0xedb88320 ^ (c >>> 1) : c >>> 1;
  return c >>> 0;
});
const crc32 = (buf) => {
  let c = 0xffffffff;
  for (const b of buf) c = crcTable[(c ^ b) & 0xff] ^ (c >>> 8);
  return (c ^ 0xffffffff) >>> 0;
};
const chunk = (type, data) => {
  const len = Buffer.alloc(4);
  len.writeUInt32BE(data.length);
  const body = Buffer.concat([Buffer.from(type, 'ascii'), data]);
  const crc = Buffer.alloc(4);
  crc.writeUInt32BE(crc32(body));
  return Buffer.concat([len, body, crc]);
};

function encodePng(size, pixelAt) {
  const raw = Buffer.alloc(size * (size * 4 + 1));
  for (let y = 0; y < size; y++) {
    const row = y * (size * 4 + 1);
    raw[row] = 0; // filter: none
    for (let x = 0; x < size; x++) {
      const [r, g, b, a] = pixelAt(x / size, y / size);
      const o = row + 1 + x * 4;
      raw[o] = r; raw[o + 1] = g; raw[o + 2] = b; raw[o + 3] = a;
    }
  }
  const ihdr = Buffer.alloc(13);
  ihdr.writeUInt32BE(size, 0);
  ihdr.writeUInt32BE(size, 4);
  ihdr[8] = 8; // bit depth
  ihdr[9] = 6; // RGBA
  return Buffer.concat([
    Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]),
    chunk('IHDR', ihdr),
    chunk('IDAT', deflateSync(raw, { level: 9 })),
    chunk('IEND', Buffer.alloc(0)),
  ]);
}

// Cloche mark drawn in unit space, 3x supersampled for smooth edges.
function mark({ background = GREEN, scale = 1 } = {}) {
  const sample = (u, v) => {
    const x = (u - 0.5) / scale + 0.5;
    const y = (v - 0.5) / scale + 0.5;
    const baseY = 0.62;
    const domeR = 0.293;
    const dist = Math.hypot(x - 0.5, y - baseY);
    if (Math.hypot(x - 0.5, y - (baseY - domeR - 0.028)) < 0.041) return GOLD; // knob
    if (Math.abs(x - 0.5) < 0.01 && y > baseY - domeR - 0.03 && y < baseY - domeR + 0.01) return GOLD;
    if (y <= baseY && dist < domeR) return CREAM; // dome
    if (Math.abs(x - 0.5) < 0.37 && y > baseY + 0.033 && y < baseY + 0.084) return CLAY; // plate
    if (Math.abs(x - 0.5) < 0.234 && y > baseY + 0.113 && y < baseY + 0.143) {
      return background === CLEAR ? CREAM : [250, 246, 240, 170];
    }
    return background;
  };
  return (u, v) => {
    const S = 3;
    let r = 0, g = 0, b = 0, a = 0;
    for (let i = 0; i < S; i++) {
      for (let j = 0; j < S; j++) {
        const c = sample(u + (i - 1) / (S * 1024), v + (j - 1) / (S * 1024));
        r += c[0]; g += c[1]; b += c[2]; a += c[3];
      }
    }
    const n = S * S;
    return [Math.round(r / n), Math.round(g / n), Math.round(b / n), Math.round(a / n)];
  };
}

mkdirSync(join(root, 'assets'), { recursive: true });
const files = [
  ['icon.png', mark()],
  ['favicon.png', mark()],
  ['splash-icon.png', mark({ background: CLEAR })],
  ['android-icon-foreground.png', mark({ background: CLEAR, scale: 0.78 })],
  ['android-icon-monochrome.png', mark({ background: CLEAR, scale: 0.78 })],
  ['android-icon-background.png', () => GREEN],
];
for (const [name, pixelAt] of files) {
  writeFileSync(join(root, 'assets', name), encodePng(1024, pixelAt));
  console.log('assets/' + name);
}
