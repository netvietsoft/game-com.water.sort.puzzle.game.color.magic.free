const fs = require('fs');
const path = require('path');
const zlib = require('zlib');
const { execFileSync } = require('child_process');

const unpackedDir = path.resolve(__dirname, '../extracted_unity/unpacked');
const outBaseDir = path.resolve(__dirname, '../extracted_unity');
const texOutDir = path.join(outBaseDir, 'textures');
const textOutDir = path.join(outBaseDir, 'textassets');
const audioOutDir = path.join(outBaseDir, 'audio');
const tempAstcDir = path.join(outBaseDir, 'temp_astc');

[texOutDir, textOutDir, audioOutDir, tempAstcDir].forEach(d => fs.mkdirSync(d, { recursive: true }));

const astcenc = 'C:\\Users\\ADMIN\\.gemini\\antigravity-cli\\brain\\6d6b07a7-4efb-4e90-9204-68cfbd11262f\\scratch\\tools\\astcenc\\bin\\astcenc-sse4.1.exe';
const vgmstreamCli = 'C:\\Users\\ADMIN\\.gemini\\antigravity-cli\\brain\\6d6b07a7-4efb-4e90-9204-68cfbd11262f\\scratch\\tools\\vgmstream\\vgmstream-cli.exe';

const ASTC_BLOCKS = {
  48: [4, 4],
  49: [5, 5],
  50: [6, 6],
  51: [8, 8],
  52: [10, 10],
  53: [12, 12],
  54: [4, 4],
  55: [5, 5],
  56: [6, 6],
  57: [8, 8],
  58: [10, 10],
  59: [12, 12]
};

function encodeRgbaToPng(width, height, rgbaBottomUp) {
  const rowBytes = width * 4 + 1;
  const rawData = Buffer.alloc(rowBytes * height);
  for (let y = 0; y < height; y++) {
    const srcY = height - 1 - y;
    const dstRow = y * rowBytes;
    rawData[dstRow] = 0;
    rgbaBottomUp.copy(rawData, dstRow + 1, srcY * width * 4, (srcY + 1) * width * 4);
  }
  const compressed = zlib.deflateSync(rawData);
  function crc32(buf) {
    let c = 0xffffffff;
    for (let i = 0; i < buf.length; i++) {
      c ^= buf[i];
      for (let k = 0; k < 8; k++) c = (c >>> 1) ^ (c & 1 ? 0xedb88320 : 0);
    }
    return (c ^ 0xffffffff) >>> 0;
  }
  function chunk(type, data) {
    const len = Buffer.alloc(4); len.writeUInt32BE(data.length, 0);
    const t = Buffer.from(type, 'ascii');
    const crc = Buffer.alloc(4); crc.writeUInt32BE(crc32(Buffer.concat([t, data])), 0);
    return Buffer.concat([len, t, data, crc]);
  }
  const sig = Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]);
  const ihdr = Buffer.alloc(13);
  ihdr.writeUInt32BE(width, 0);
  ihdr.writeUInt32BE(height, 4);
  ihdr[8] = 8; ihdr[9] = 6; ihdr[10] = 0; ihdr[11] = 0; ihdr[12] = 0;
  return Buffer.concat([sig, chunk('IHDR', ihdr), chunk('IDAT', compressed), chunk('IEND', Buffer.alloc(0))]);
}

function parseAssetsFile(assetsName, resSName) {
  const assetsBuf = fs.readFileSync(path.join(unpackedDir, assetsName));
  const resSBuf = resSName && fs.existsSync(path.join(unpackedDir, resSName))
    ? fs.readFileSync(path.join(unpackedDir, resSName))
    : null;

  const dataOffset = Number(assetsBuf.readBigInt64BE(32));
  let off = 48;
  while (assetsBuf[off] !== 0) off++;
  off++;
  off += 5;
  const typeCount = assetsBuf.readInt32LE(off); off += 4;
  const types = [];
  for (let i = 0; i < typeCount; i++) {
    const classId = assetsBuf.readInt32LE(off); off += 4;
    off += 1;
    const sIdx = assetsBuf.readInt16LE(off); off += 2;
    if (classId === 114) off += 16;
    off += 16;
    types.push({ classId, sIdx });
  }
  const objCount = assetsBuf.readInt32LE(off); off += 4;
  off = (off + 3) & ~3;

  const objects = [];
  for (let i = 0; i < objCount; i++) {
    off = (off + 3) & ~3;
    const pathId = assetsBuf.readBigInt64LE(off).toString(); off += 8;
    const byteStart = Number(assetsBuf.readBigInt64LE(off)); off += 8;
    const byteSize = assetsBuf.readUInt32LE(off); off += 4;
    const typeIdx = assetsBuf.readInt32LE(off); off += 4;
    const classId = types[typeIdx].classId;
    const sIdx = types[typeIdx].sIdx;
    const raw = assetsBuf.slice(dataOffset + byteStart, dataOffset + byteStart + byteSize);
    objects.push({ pathId, classId, sIdx, byteSize, raw });
  }
  return { objects, resSBuf };
}

const manifest = {
  textures: [],
  textAssets: [],
  audioClips: []
};

const usedNames = new Set();

for (const [prefix, aName, rName] of [
  ['sa0', 'sharedassets0.assets', 'sharedassets0.assets.resS'],
  ['res', 'resources.assets', 'resources.assets.resS']
]) {
  const { objects, resSBuf } = parseAssetsFile(aName, rName);

  // 1. Extract TextAssets
  for (const obj of objects.filter(o => o.classId === 49)) {
    const nameLen = obj.raw.readInt32LE(0);
    if (nameLen <= 0 || nameLen > 200) continue;
    const name = obj.raw.slice(4, 4 + nameLen).toString('utf8');
    const p = (4 + nameLen + 3) & ~3;
    const scriptLen = obj.raw.readInt32LE(p);
    const scriptBuf = obj.raw.slice(p + 4, p + 4 + scriptLen);
    const safeName = name.replace(/[^a-zA-Z0-9_.-]/g, '_');
    const ext = safeName.includes('.') ? '' : '.json';
    const outFile = `${prefix}_${safeName}${ext}`;
    fs.writeFileSync(path.join(textOutDir, outFile), scriptBuf);
    manifest.textAssets.push({ prefix, pathId: obj.pathId, name, file: outFile, size: scriptLen });
  }

  // 2. Extract Texture2Ds
  for (const obj of objects.filter(o => o.classId === 28)) {
    const nameLen = obj.raw.readInt32LE(0);
    if (nameLen <= 0 || nameLen > 200) continue;
    const name = obj.raw.slice(4, 4 + nameLen).toString('utf8');
    const p = (4 + nameLen + 3) & ~3;
    const width = obj.raw.readInt32LE(p + 8);
    const height = obj.raw.readInt32LE(p + 12);
    if (width <= 0 || height <= 0) continue;
    const texFormat = obj.raw.readInt32LE(p + 24);
    const inlineSize = obj.raw.readInt32LE(p + 92);

    let pixelData = null;
    if (inlineSize > 0) {
      pixelData = obj.raw.slice(p + 96, p + 96 + inlineSize);
    } else if (resSBuf) {
      const streamOff = Number(obj.raw.readBigUInt64LE(p + 96));
      const streamSize = obj.raw.readUInt32LE(p + 104);
      if (streamSize > 0 && streamOff + streamSize <= resSBuf.length) {
        pixelData = resSBuf.slice(streamOff, streamOff + streamSize);
      }
    }
    if (!pixelData) continue;

    let baseSafe = name.replace(/[^a-zA-Z0-9_-]/g, '_');
    let finalFileName = `${baseSafe}.png`;
    if (usedNames.has(finalFileName.toLowerCase())) {
      finalFileName = `${baseSafe}_${prefix}_${obj.pathId}.png`;
    }
    usedNames.add(finalFileName.toLowerCase());
    const outPng = path.join(texOutDir, finalFileName);

    if (ASTC_BLOCKS[texFormat]) {
      const [bx, by] = ASTC_BLOCKS[texFormat];
      const mip0Bytes = Math.ceil(width / bx) * Math.ceil(height / by) * 16;
      if (pixelData.length >= mip0Bytes) {
        const hdr = Buffer.from([
          0x13, 0xAB, 0xA1, 0x5C,
          bx, by, 1,
          width & 0xff, (width >> 8) & 0xff, (width >> 16) & 0xff,
          height & 0xff, (height >> 8) & 0xff, (height >> 16) & 0xff,
          1, 0, 0
        ]);
        const astcPath = path.join(tempAstcDir, `${prefix}_${obj.pathId}.astc`);
        fs.writeFileSync(astcPath, Buffer.concat([hdr, pixelData.slice(0, mip0Bytes)]));
        try {
          execFileSync(astcenc, ['-dl', astcPath, outPng, '-yflip'], { stdio: 'pipe' });
          fs.unlinkSync(astcPath);
          manifest.textures.push({ prefix, pathId: obj.pathId, name, width, height, format: `ASTC_${bx}x${by}`, file: finalFileName });
        } catch (e) {
          console.error(`Failed ASTC ${name}:`, e.message);
        }
      }
    } else if (texFormat === 4) {
      const mip0Bytes = width * height * 4;
      if (pixelData.length >= mip0Bytes) {
        const pngBuf = encodeRgbaToPng(width, height, pixelData.slice(0, mip0Bytes));
        fs.writeFileSync(outPng, pngBuf);
        manifest.textures.push({ prefix, pathId: obj.pathId, name, width, height, format: 'RGBA32', file: finalFileName });
      }
    }
  }
}

// 3. Extract AudioClips from resources.assets + resources.resource
const resResourcePath = path.resolve(__dirname, '../../SOURCE/Decompiled/resources/assets/bin/Data/resources.resource');
if (fs.existsSync(resResourcePath)) {
  const resBuf = fs.readFileSync(resResourcePath);
  const { objects } = parseAssetsFile('resources.assets', null);
  const tempFsbDir = path.join(outBaseDir, 'temp_fsb');
  fs.mkdirSync(tempFsbDir, { recursive: true });
  for (const obj of objects.filter(o => o.classId === 83)) {
    const nameLen = obj.raw.readInt32LE(0);
    const name = obj.raw.slice(4, 4 + nameLen).toString('utf8');
    const marker = Buffer.from('resources.resource');
    const mIdx = obj.raw.indexOf(marker);
    if (mIdx !== -1) {
      const strEnd = (mIdx + marker.length + 3) & ~3;
      const rOffset = Number(obj.raw.readBigUInt64LE(strEnd));
      const rSize = Number(obj.raw.readBigUInt64LE(strEnd + 8));
      const safeName = name.replace(/[^a-zA-Z0-9_-]/g, '_');
      const fsbPath = path.join(tempFsbDir, `${safeName}.fsb`);
      const wavPath = path.join(audioOutDir, `${safeName}.wav`);
      fs.writeFileSync(fsbPath, resBuf.slice(rOffset, rOffset + rSize));
      try {
        execFileSync(vgmstreamCli, ['-o', wavPath, fsbPath], { stdio: 'pipe' });
        fs.unlinkSync(fsbPath);
        manifest.audioClips.push({ pathId: obj.pathId, name, file: `${safeName}.wav`, size: fs.statSync(wavPath).size });
      } catch (e) {}
    }
  }
}

fs.writeFileSync(path.join(outBaseDir, 'extracted_manifest.json'), JSON.stringify(manifest, null, 2), 'utf8');
console.log(`Done! Extracted ${manifest.textures.length} textures, ${manifest.textAssets.length} textAssets, ${manifest.audioClips.length} audioClips.`);
