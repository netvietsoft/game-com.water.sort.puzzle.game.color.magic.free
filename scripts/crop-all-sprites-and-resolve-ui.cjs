const fs = require('fs');
const path = require('path');
const { execFileSync } = require('child_process');

const unpackedDir = path.resolve(__dirname, '../extracted_unity/unpacked');
const outDir = path.resolve(__dirname, '../extracted_unity');
const spritesDir = path.join(outDir, 'sprites');
fs.mkdirSync(spritesDir, { recursive: true });

function parseAssetFile(filePath) {
  const buf = fs.readFileSync(filePath);
  const metadataSize = buf.readUInt32BE(0);
  const version = buf.readUInt32BE(8);
  let dataOffset = buf.readUInt32BE(12);
  let pos = 16;
  if (version >= 22) {
    dataOffset = Number(buf.readBigUInt64BE(24));
    pos = 48;
  } else {
    pos = 20;
  }
  while (buf[pos] !== 0) pos++;
  pos++;
  const targetPlatform = buf.readInt32LE(pos); pos += 4;
  const enableTypeTree = buf[pos]; pos += 1;
  const typeCount = buf.readInt32LE(pos); pos += 4;
  const types = [];
  for (let i = 0; i < typeCount; i++) {
    const classId = buf.readInt32LE(pos); pos += 4;
    const isStripped = buf[pos]; pos += 1;
    const scriptTypeIndex = buf.readInt16LE(pos); pos += 2;
    if (classId === 114) pos += 16;
    pos += 16;
    types.push({ classId, scriptTypeIndex });
  }
  const objectCount = buf.readInt32LE(pos); pos += 4;
  pos = (pos + 3) & ~3;
  const objects = [];
  const objByPathId = new Map();
  for (let i = 0; i < objectCount; i++) {
    const pathId = buf.readBigInt64LE(pos); pos += 8;
    const byteStart = Number(buf.readBigUInt64LE(pos)); pos += 8;
    const byteSize = buf.readUInt32LE(pos); pos += 4;
    const typeIndex = buf.readInt32LE(pos); pos += 4;
    const classId = types[typeIndex].classId;
    const absStart = dataOffset + byteStart;
    const obj = { pathId, absStart, byteSize, classId, typeIndex };
    objects.push(obj);
    objByPathId.set(pathId, obj);
  }
  return { buf, objects, objByPathId };
}

function readAlignedString(buf, pos, maxEnd) {
  if (pos < 0 || pos + 4 > maxEnd || pos + 4 > buf.length) return null;
  const len = buf.readInt32LE(pos);
  if (len < 0 || len > 4096 || pos + 4 + len > maxEnd || pos + 4 + len > buf.length) return null;
  const str = buf.slice(pos + 4, pos + 4 + len).toString('utf8');
  return { str, nextPos: pos + 4 + ((len + 3) & ~3) };
}

const files = ['resources.assets', 'sharedassets0.assets'].map(f => ({
  name: f,
  parsed: parseAssetFile(path.join(unpackedDir, f))
}));

// Build per-file sprite & texture maps
for (const f of files) {
  const { buf, objects } = f.parsed;
  f.spriteMap = new Map();
  f.texMap = new Map();
  for (const o of objects) {
    if (o.classId === 213) {
      const res = readAlignedString(buf, o.absStart, o.absStart + o.byteSize);
      if (res) f.spriteMap.set(o.pathId, res.str);
    } else if (o.classId === 28) {
      const res = readAlignedString(buf, o.absStart, o.absStart + o.byteSize);
      if (res) f.texMap.set(o.pathId, res.str);
    }
  }
}

// Re-dump GameUI, Pipe, UGUIPanel_Main, UGUIPanel_Navigation, GameresultUI with per-file sprite resolution
let resolvedHierarchy = [];
for (const f of files) {
  const { buf, objects, objByPathId } = f.parsed;
  const goMap = new Map();
  const rtMap = new Map();
  const imgByGo = new Map();

  for (const o of objects) {
    if (o.classId === 1) {
      let p = o.absStart;
      const end = o.absStart + o.byteSize;
      const compCount = buf.readInt32LE(p); p += 4;
      const comps = [];
      for (let i = 0; i < compCount; i++) {
        const fid = buf.readInt32LE(p);
        const pid = buf.readBigInt64LE(p + 4);
        p += 12;
        comps.push({ fid, pid });
      }
      p += 4;
      const nameRes = readAlignedString(buf, p, end);
      const name = nameRes ? nameRes.str : `GO_${o.pathId}`;
      const isActive = nameRes ? buf[nameRes.nextPos + 2] : 1;
      goMap.set(o.pathId, { pathId: o.pathId, name, comps, isActive });
    } else if (o.classId === 224) {
      let p = o.absStart;
      const goFid = buf.readInt32LE(p);
      const goPid = buf.readBigInt64LE(p + 4);
      p += 12;
      p += 40;
      const childCount = buf.readInt32LE(p); p += 4;
      const children = [];
      for (let i = 0; i < childCount; i++) {
        children.push(buf.readBigInt64LE(p + 4));
        p += 12;
      }
      const fatherPid = buf.readBigInt64LE(p + 4); p += 12;
      const anchorMinX = buf.readFloatLE(p);
      const anchorMinY = buf.readFloatLE(p + 4);
      const anchorMaxX = buf.readFloatLE(p + 8);
      const anchorMaxY = buf.readFloatLE(p + 12);
      const anchoredPosX = buf.readFloatLE(p + 16);
      const anchoredPosY = buf.readFloatLE(p + 20);
      const sizeDeltaX = buf.readFloatLE(p + 24);
      const sizeDeltaY = buf.readFloatLE(p + 28);
      rtMap.set(o.pathId, {
        pathId: o.pathId,
        goPid,
        children,
        fatherPid,
        anchorMin: [anchorMinX, anchorMinY],
        anchorMax: [anchorMaxX, anchorMaxY],
        anchoredPos: [anchoredPosX, anchoredPosY],
        sizeDelta: [sizeDeltaX, sizeDeltaY]
      });
    } else if (o.classId === 114 && o.byteSize >= 36) {
      const goPid = buf.readBigInt64LE(o.absStart + 4);
      const enabled = buf[o.absStart + 12];
      if (!enabled) continue;
      const scriptPid = buf.readBigInt64LE(o.absStart + 20);
      // Scan all (fileId, pathId) in MonoBehaviour body for Sprite or Texture2D
      const foundSprites = [];
      for (let off = 32; off <= o.byteSize - 12; off += 4) {
        const fid = buf.readInt32LE(o.absStart + off);
        const pid = buf.readBigInt64LE(o.absStart + off + 4);
        if (pid <= 0n || pid > 100000n) continue;
        // Check in current file if fid === 0, or in other files
        if (fid === 0) {
          if (f.spriteMap.has(pid)) foundSprites.push(`Sprite="${f.spriteMap.get(pid)}"`);
          else if (f.texMap.has(pid)) foundSprites.push(`Tex="${f.texMap.get(pid)}"`);
        } else if (fid >= 1 && fid <= 2) {
          for (const other of files) {
            if (other !== f) {
              if (other.spriteMap.has(pid)) foundSprites.push(`Sprite="${other.spriteMap.get(pid)}"`);
            }
          }
        }
      }
      if (foundSprites.length > 0) {
        if (!imgByGo.has(goPid)) imgByGo.set(goPid, []);
        imgByGo.get(goPid).push(...new Set(foundSprites));
      }
    }
  }

  function dumpRT(rtPid, indent = 0) {
    const rt = rtMap.get(rtPid);
    if (!rt) return;
    const go = goMap.get(rt.goPid);
    const name = go ? go.name : `RT_${rtPid}`;
    const imgs = imgByGo.get(rt.goPid) || [];
    const uniqueImgs = [...new Set(imgs)];
    const rectStr = `[anc:(${rt.anchorMin[0].toFixed(2)},${rt.anchorMin[1].toFixed(2)})-(${rt.anchorMax[0].toFixed(2)},${rt.anchorMax[1].toFixed(2)}) pos:(${Math.round(rt.anchoredPos[0])},${Math.round(rt.anchoredPos[1])}) sz:(${Math.round(rt.sizeDelta[0])}x${Math.round(rt.sizeDelta[1])})]`;
    resolvedHierarchy.push(`${'  '.repeat(indent)}- ${name} (act=${go ? go.isActive : 1}) ${rectStr} ${uniqueImgs.join(' | ')}`);
    for (const cPid of rt.children) {
      dumpRT(cPid, indent + 1);
    }
  }

  for (const [rtPid, rt] of rtMap.entries()) {
    if (rt.fatherPid === 0n) {
      const go = goMap.get(rt.goPid);
      if (go && /^(GameUI|Pipe|UGUIPanel_Main|UGUIPanel_Navigation|GameresultUI|SettingUI|MainUI)$/.test(go.name)) {
        resolvedHierarchy.push(`\n==================== [${f.name}] ${go.name} (RT #${rtPid}) ====================`);
        dumpRT(rtPid, 0);
      }
    }
  }
}

fs.writeFileSync(path.join(outDir, 'ui_hierarchy_resolved.txt'), resolvedHierarchy.join('\n'));
console.log(`Wrote resolved hierarchy (${resolvedHierarchy.length} lines)`);
