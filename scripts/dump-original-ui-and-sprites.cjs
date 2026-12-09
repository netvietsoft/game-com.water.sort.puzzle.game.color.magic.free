const fs = require('fs');
const path = require('path');

const unpackedDir = path.resolve(__dirname, '../extracted_unity/unpacked');
const outBaseDir = path.resolve(__dirname, '../extracted_unity');

function parseSerializedFile(buf) {
  const version = buf.readUInt32BE(8);
  const dOff = version >= 22 ? Number(buf.readBigUInt64BE(32)) : buf.readUInt32BE(12);
  let p = version >= 22 ? 48 : 20;
  while (buf[p] !== 0) p++;
  p++;
  p += 5;
  const typeCount = buf.readInt32LE(p); p += 4;
  const types = [];
  for (let i = 0; i < typeCount; i++) {
    const cid = buf.readInt32LE(p);
    const sIdx = buf.readInt16LE(p + 5);
    p += 7 + (cid === 114 ? 32 : 16);
    types.push({ cid, sIdx });
  }
  const objCount = buf.readInt32LE(p); p += 4;
  if (p % 4 !== 0) p += 4 - (p % 4);
  const objs = [];
  for (let i = 0; i < objCount; i++) {
    if (p % 4 !== 0) p += 4 - (p % 4);
    const pid = buf.readBigInt64LE(p).toString(); p += 8;
    const bStart = dOff + Number(buf.readBigUInt64LE(p)); p += 8;
    const bSize = buf.readUInt32LE(p); p += 4;
    const tid = buf.readInt32LE(p); p += 4;
    const cid = types[tid]?.cid;
    objs.push({ pid, bStart, bSize, tid, cid, sIdx: types[tid]?.sIdx });
  }
  return objs;
}

function readAlignedString(raw, pos) {
  const len = raw.readInt32LE(pos);
  pos += 4;
  const str = raw.slice(pos, pos + len).toString('utf8');
  pos += len;
  pos = (pos + 3) & ~3;
  return { str, nextPos: pos };
}

function inspectAssetFile(fileName, prefix) {
  const buf = fs.readFileSync(path.join(unpackedDir, fileName));
  const objs = parseSerializedFile(buf);

  const texByPid = new Map();
  const spriteByPid = new Map();
  const goMap = new Map();
  const rtMap = new Map();
  const mbByGo = new Map();
  const atlases = [];

  for (const o of objs) {
    const sub = buf.subarray(o.bStart, o.bStart + o.bSize);
    if (o.cid === 28) {
      const nLen = sub.readInt32LE(0);
      if (nLen > 0 && nLen < 200) {
        const name = sub.subarray(4, 4 + nLen).toString('utf8');
        const p = (4 + nLen + 3) & ~3;
        const w = sub.readInt32LE(p + 8);
        const h = sub.readInt32LE(p + 12);
        texByPid.set(o.pid, { pid: o.pid, name, w, h });
      }
    } else if (o.cid === 213) {
      const nLen = sub.readInt32LE(0);
      if (nLen > 0 && nLen < 200) {
        const name = sub.subarray(4, 4 + nLen).toString('utf8');
        const p = (4 + nLen + 3) & ~3;
        const rx = sub.readFloatLE(p);
        const ry = sub.readFloatLE(p + 4);
        const rw = sub.readFloatLE(p + 8);
        const rh = sub.readFloatLE(p + 12);
        spriteByPid.set(o.pid, { pid: o.pid, name, rx, ry, rw, rh, raw: sub });
      }
    } else if (o.cid === 687078895) {
      const r0 = readAlignedString(sub, 0);
      const atlasName = r0.str;
      let p = r0.nextPos;
      const packedCount = sub.readInt32LE(p); p += 4;
      const packedSpriteIds = [];
      for (let i = 0; i < packedCount; i++) {
        const fileId = sub.readInt32LE(p);
        const pathId = sub.readBigInt64LE(p + 4).toString();
        p += 12;
        packedSpriteIds.push({ fileId, pathId });
      }
      const namesCount = sub.readInt32LE(p); p += 4;
      const packedNames = [];
      for (let i = 0; i < namesCount; i++) {
        const r = readAlignedString(sub, p);
        packedNames.push(r.str);
        p = r.nextPos;
      }
      const renderMapCount = sub.readInt32LE(p); p += 4;
      const entries = [];
      for (let i = 0; i < renderMapCount; i++) {
        // RenderDataKey: GUID (16B) + second (8B) = 24B
        p += 24;
        // SpriteAtlasData:
        // texture PPtr (12B), alphaTexture PPtr (12B), textureRect (16B), textureRectOffset (8B), atlasRectOffset (8B), uvTransform (16B), downscaleMultiplier (4B), settingsRaw (4B), secondaryTextures vector
        const texFileId = sub.readInt32LE(p);
        const texPathId = sub.readBigInt64LE(p + 4).toString();
        p += 24;
        const tx = sub.readFloatLE(p);
        const ty = sub.readFloatLE(p + 4);
        const tw = sub.readFloatLE(p + 8);
        const th = sub.readFloatLE(p + 12);
        p += 16;
        p += 40;
        const secCount = sub.readInt32LE(p); p += 4;
        for (let s = 0; s < secCount; s++) {
          p += 12;
          p = readAlignedString(sub, p).nextPos;
        }
        entries.push({
          index: i,
          spritePathId: packedSpriteIds[i]?.pathId,
          packedName: packedNames[i],
          texFileId,
          texPathId,
          x: Math.round(tx),
          y: Math.round(ty),
          w: Math.round(tw),
          h: Math.round(th)
        });
      }
      atlases.push({ pid: o.pid, atlasName, entries });
    } else if (o.cid === 1) {
      const compCnt = sub.readInt32LE(0);
      const comps = [];
      let cp = 4;
      for (let c = 0; c < compCnt; c++) {
        comps.push(sub.readBigInt64LE(cp + 4).toString());
        cp += 12;
      }
      cp += 4;
      const nLen = sub.readInt32LE(cp); cp += 4;
      const name = (nLen > 0 && nLen < 180 && cp + nLen <= sub.length) ? sub.subarray(cp, cp + nLen).toString('utf8') : '';
      let ap = cp + nLen; if (ap % 4 !== 0) ap += 4 - (ap % 4);
      const isActive = ap + 2 < sub.length ? sub[ap + 2] : 1;
      goMap.set(o.pid, { pid: o.pid, name, comps, isActive });
    } else if (o.cid === 224) {
      const goId = sub.readBigInt64LE(4).toString();
      const sx = sub.readFloatLE(40), sy = sub.readFloatLE(44);
      const childCnt = sub.readInt32LE(52);
      const children = [];
      let rp = 56;
      for (let c = 0; c < childCnt; c++) {
        children.push(sub.readBigInt64LE(rp + 4).toString());
        rp += 12;
      }
      const fatherId = sub.readBigInt64LE(rp + 4).toString(); rp += 12;
      const axMin = sub.readFloatLE(rp), ayMin = sub.readFloatLE(rp + 4);
      const axMax = sub.readFloatLE(rp + 8), ayMax = sub.readFloatLE(rp + 12);
      const posX = sub.readFloatLE(rp + 16), posY = sub.readFloatLE(rp + 20);
      const sizeW = sub.readFloatLE(rp + 24), sizeH = sub.readFloatLE(rp + 28);
      const pivX = sub.readFloatLE(rp + 32), pivY = sub.readFloatLE(rp + 36);
      rtMap.set(o.pid, { pid: o.pid, goId, sx, sy, children, fatherId, axMin, ayMin, axMax, ayMax, posX, posY, sizeW, sizeH, pivX, pivY });
    } else if (o.cid === 114) {
      const goId = sub.readBigInt64LE(4).toString();
      if (goId !== '0') {
        if (!mbByGo.has(goId)) mbByGo.set(goId, []);
        mbByGo.get(goId).push({ pid: o.pid, sIdx: o.sIdx, sub });
      }
    }
  }

  return { prefix, texByPid, spriteByPid, atlases, goMap, rtMap, mbByGo };
}

const sa0 = inspectAssetFile('sharedassets0.assets', 'sa0');
const res = inspectAssetFile('resources.assets', 'res');

// Combine SpriteAtlas rect mappings
const allAtlasSprites = [];
for (const src of [sa0, res]) {
  for (const at of src.atlases) {
    for (const e of at.entries) {
      const sp = src.spriteByPid.get(e.spritePathId) || sa0.spriteByPid.get(e.spritePathId) || res.spriteByPid.get(e.spritePathId);
      const tex = src.texByPid.get(e.texPathId) || sa0.texByPid.get(e.texPathId) || res.texByPid.get(e.texPathId);
      if (tex && e.w > 0 && e.h > 0) {
        const spName = sp ? sp.name : e.packedName;
        allAtlasSprites.push({
          atlasName: at.atlasName,
          spriteName: spName,
          spritePid: e.spritePathId,
          texName: tex.name,
          texW: tex.w,
          texH: tex.h,
          x: e.x,
          yBottom: e.y,
          yTop: Math.max(0, tex.h - e.y - e.h),
          w: e.w,
          h: e.h
        });
      }
    }
  }
}

fs.writeFileSync(path.join(outBaseDir, 'atlas_sprites_rects.json'), JSON.stringify(allAtlasSprites, null, 2), 'utf8');
console.log('Total SpriteAtlas sprites mapped:', allAtlasSprites.length);

// Dump UI root RectTransforms in resources.assets
const uiLines = [];
function describeGoMbs(src, goId) {
  const mbs = src.mbByGo.get(goId) || [];
  const info = [];
  for (const mb of mbs) {
    const sub = mb.sub;
    for (let off = 28; off <= sub.length - 12; off += 4) {
      const fid = sub.readInt32LE(off);
      const candPid = sub.readBigInt64LE(off + 4).toString();
      if (fid >= 0 && fid <= 2) {
        const sp = (fid === 0 ? src.spriteByPid.get(candPid) : sa0.spriteByPid.get(candPid)) || src.spriteByPid.get(candPid) || sa0.spriteByPid.get(candPid);
        if (sp) {
          info.push(`Sprite="${sp.name}"`);
          break;
        }
        const tx = (fid === 0 ? src.texByPid.get(candPid) : sa0.texByPid.get(candPid)) || src.texByPid.get(candPid) || sa0.texByPid.get(candPid);
        if (tx) {
          info.push(`Tex="${tx.name}"`);
          break;
        }
      }
    }
  }
  return info.join(' | ');
}

function dumpTree(src, rtPid, depth = 0, maxDepth = 6) {
  const rt = src.rtMap.get(rtPid);
  if (!rt) return;
  const go = src.goMap.get(rt.goId);
  const indent = '  '.repeat(depth);
  const mbDesc = describeGoMbs(src, rt.goId);
  uiLines.push(`${indent}- ${go?.name || '?'} (act=${go?.isActive}) [anc:(${rt.axMin.toFixed(2)},${rt.ayMin.toFixed(2)})-(${rt.axMax.toFixed(2)},${rt.ayMax.toFixed(2)}) pos:(${Math.round(rt.posX)},${Math.round(rt.posY)}) sz:(${Math.round(rt.sizeW)}x${Math.round(rt.sizeH)})] ${mbDesc}`);
  if (depth < maxDepth) {
    for (const cPid of rt.children) {
      dumpTree(src, cPid, depth + 1, maxDepth);
    }
  }
}

for (const [rtPid, rt] of res.rtMap.entries()) {
  if (rt.fatherId === '0') {
    const go = res.goMap.get(rt.goId);
    if (go && /Main|Home|Shop|Rank|Journey|Card|Game|Result|Setting|Task|Challenge|WinStreak|Navigation|Pipe|Bottle|Tower/i.test(go.name)) {
      uiLines.push(`\n==================== ${go.name} (RT #${rtPid}) ====================`);
      dumpTree(res, rtPid, 0, 5);
    }
  }
}

fs.writeFileSync(path.join(outBaseDir, 'ui_hierarchy.txt'), uiLines.join('\n'), 'utf8');
console.log('Saved ui_hierarchy.txt with', uiLines.length, 'lines.');
