// NextAI TypeScript Compiler Wrapper
// Uses the cached TypeScript compiler to compile src/*.ts -> dist/*.js
const path = require("path");
const { spawnSync } = require("child_process");
const fs = require("fs");

const cachedTscCandidates = [
  path.join(
    process.env.LOCALAPPDATA || "C:\\Users\\ADMIN\\AppData\\Local",
    "npm-cache",
    "_npx",
    "9ca470fa61f45e06",
    "node_modules",
    "typescript",
    "bin",
    "tsc"
  ),
  path.join(__dirname, "..", "node_modules", "typescript", "bin", "tsc"),
];

const tscPath = cachedTscCandidates.find((p) => fs.existsSync(p));
if (!tscPath) {
  console.error("ERROR: TypeScript compiler (tsc) not found in cache or node_modules.");
  process.exit(1);
}

const extraArgs = process.argv.slice(2);
const res = spawnSync(
  process.execPath,
  [tscPath, "-p", path.join(__dirname, "..", "tsconfig.json"), ...extraArgs],
  { stdio: "inherit" }
);

process.exit(res.status || 0);
