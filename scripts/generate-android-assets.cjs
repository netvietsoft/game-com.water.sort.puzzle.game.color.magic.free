const fs = require("fs");
const path = require("path");

const convertRoot = path.join(__dirname, "..");
const assetsDir = path.join(convertRoot, "apps", "android", "app", "src", "main", "assets");
const rawDir = path.join(convertRoot, "apps", "android", "app", "src", "main", "res", "raw");

fs.mkdirSync(assetsDir, { recursive: true });
fs.mkdirSync(rawDir, { recursive: true });

function createWavBuffer(freqs, durationMs) {
  const sampleRate = 22050;
  const numSamples = Math.floor((sampleRate * durationMs) / 1000);
  const buffer = Buffer.alloc(44 + numSamples * 2);
  buffer.write("RIFF", 0);
  buffer.writeUInt32LE(36 + numSamples * 2, 4);
  buffer.write("WAVE", 8);
  buffer.write("fmt ", 12);
  buffer.writeUInt32LE(16, 16);
  buffer.writeUInt16LE(1, 20);
  buffer.writeUInt16LE(1, 22);
  buffer.writeUInt32LE(sampleRate, 24);
  buffer.writeUInt32LE(sampleRate * 2, 28);
  buffer.writeUInt16LE(2, 32);
  buffer.writeUInt16LE(16, 34);
  buffer.write("data", 36);
  buffer.writeUInt32LE(numSamples * 2, 40);
  for (let i = 0; i < numSamples; i++) {
    const t = i / sampleRate;
    const f = freqs[Math.min(freqs.length - 1, Math.floor((i / numSamples) * freqs.length))];
    const env = Math.exp(-3.5 * (i / numSamples));
    const sample = Math.max(-1, Math.min(1, Math.sin(2 * Math.PI * f * t) * env * 0.45));
    buffer.writeInt16LE(Math.floor(sample * 32767), 44 + i * 2);
  }
  return buffer;
}

fs.writeFileSync(path.join(rawDir, "sfx_pour.wav"), createWavBuffer([440, 520, 587], 180));
fs.writeFileSync(path.join(rawDir, "sfx_tube_complete.wav"), createWavBuffer([523, 659, 784], 260));
fs.writeFileSync(path.join(rawDir, "sfx_victory.wav"), createWavBuffer([523, 659, 784, 1046], 420));

fs.copyFileSync(
  path.join(convertRoot, "design", "approved", "design_tokens.json"),
  path.join(assetsDir, "nextai_design_tokens.json")
);
fs.copyFileSync(
  path.join(convertRoot, "Backend", "data", "nextai_watersort_store.json"),
  path.join(assetsDir, "nextai_offline_seed.json")
);

console.log("Generated WAV audio assets and JSON configs successfully.");
