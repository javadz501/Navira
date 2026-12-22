// Render Vazirmatn Bold into MapLibre glyph PBF ranges.
const fontnik = require(require('path').resolve('node_modules/fontnik'));
const fs = require('fs'), path = require('path');
const fontPath = process.argv[2];
const out = process.argv[3];
if (!fontPath || !out) throw new Error('Usage: node build-vazirmatn-glyphs.js <font.ttf> <outdir>');
const font = fs.readFileSync(fontPath);
const dir = path.join(out, 'Vazirmatn Bold');
fs.mkdirSync(dir, { recursive: true });
(async () => {
  for (let start = 0; start < 65536; start += 256) {
    const end = start + 255;
    const buf = await new Promise((resolve, reject) =>
      fontnik.range({ font, start, end }, (error, data) => error ? reject(error) : resolve(data))
    );
    fs.writeFileSync(path.join(dir, `${start}-${end}.pbf`), buf);
  }
})().catch((error) => { console.error(error); process.exit(1); });
