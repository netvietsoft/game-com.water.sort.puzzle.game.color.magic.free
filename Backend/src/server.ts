/**
 * NextAI Water Sort Magic Suite — Internal Backend Server (TypeScript + Node.js)
 * Automatically checks and binds to an available port in the range 1000 -> 10000.
 * Serves:
 * - Internal REST APIs (/api/v1/*) replacing all original external endpoints
 * - Web CMS Administration Console (/cms)
 * - Multi-Game HTML5 Web Portal (/play)
 * - Relational & OLAP Analytical Engine (/api/v1/olap/summary)
 */

import * as fs from "fs";
import * as http from "http";
import * as net from "net";
import * as path from "path";
import { renderCmsDashboardHtml } from "./cmsHtml";
import { NextAiDatabase } from "./database";
import { GAMES_HUB_CATALOG, NEXTAI_TEST_AD_CONFIG } from "./seedData";
import { generateLevelForMode, solveWaterSortBfs } from "./solver";
import { TubeState } from "./types";

export function checkPortAvailable(port: number): Promise<boolean> {
  return new Promise((resolve) => {
    const tester = net
      .createServer()
      .once("error", () => resolve(false))
      .once("listening", () => {
        tester.close(() => resolve(true));
      })
      .listen(port, "0.0.0.0");
  });
}

export async function findFreePortInRange(
  preferredPort: number = 4580,
  minPort: number = 1000,
  maxPort: number = 10000
): Promise<number> {
  if (
    preferredPort >= minPort &&
    preferredPort <= maxPort &&
    (await checkPortAvailable(preferredPort))
  ) {
    return preferredPort;
  }
  for (let p = preferredPort + 1; p <= maxPort; p++) {
    if (await checkPortAvailable(p)) return p;
  }
  for (let p = minPort; p < preferredPort; p++) {
    if (await checkPortAvailable(p)) return p;
  }
  throw new Error(`No free port available in range ${minPort}..${maxPort}`);
}

function readJsonBody(req: http.IncomingMessage): Promise<Record<string, unknown>> {
  return new Promise((resolve) => {
    const chunks: Buffer[] = [];
    req.on("data", (chunk: Buffer) => chunks.push(chunk));
    req.on("end", () => {
      if (chunks.length === 0) {
        resolve({});
        return;
      }
      try {
        const parsed = JSON.parse(Buffer.concat(chunks).toString("utf-8"));
        resolve(typeof parsed === "object" && parsed !== null ? parsed : {});
      } catch (_err) {
        resolve({});
      }
    });
    req.on("error", () => resolve({}));
  });
}

function sendJson(res: http.ServerResponse, statusCode: number, data: unknown): void {
  const payload = JSON.stringify(data, null, 2);
  res.writeHead(statusCode, {
    "Content-Type": "application/json; charset=utf-8",
    "Access-Control-Allow-Origin": "*",
    "Access-Control-Allow-Methods": "GET, POST, PUT, OPTIONS",
    "Access-Control-Allow-Headers": "Content-Type, Authorization",
  });
  res.end(payload);
}

export function createNextAiHttpServer(db: NextAiDatabase, activePortGetter: () => number): http.Server {
  return http.createServer(async (req, res) => {
    const method = (req.method || "GET").toUpperCase();
    const rawUrl = req.url || "/";
    const parsedUrl = new URL(rawUrl, `http://localhost:${activePortGetter()}`);
    const pathname = parsedUrl.pathname;

    if (method === "OPTIONS") {
      res.writeHead(204, {
        "Access-Control-Allow-Origin": "*",
        "Access-Control-Allow-Methods": "GET, POST, PUT, OPTIONS",
        "Access-Control-Allow-Headers": "Content-Type, Authorization",
      });
      res.end();
      return;
    }

    try {
      // 1. Healthcheck
      if (pathname === "/api/v1/health" && method === "GET") {
        sendJson(res, 200, {
          status: "ok",
          service: "nextai-watersort-backend",
          packageName: "com.nextai.global.watersort",
          version: "2.1.2",
          port: activePortGetter(),
          timestamp: new Date().toISOString(),
        });
        return;
      }

      // 2. Remote Config Endpoint (/api/v1/distribution/remote_config/edata)
      if (
        (pathname === "/api/v1/distribution/remote_config/edata" ||
          pathname === "/api/v1/config/remote") &&
        (method === "GET" || method === "POST")
      ) {
        sendJson(res, 200, {
          code: 200,
          status: "success",
          data: db.getRemoteConfig(),
        });
        return;
      }

      // 3. A/B Test Config Endpoint (/api/v1/distribution/ab_config/edata)
      if (
        (pathname === "/api/v1/distribution/ab_config/edata" ||
          pathname === "/api/v1/config/ab-test") &&
        (method === "GET" || method === "POST")
      ) {
        if (method === "POST") {
          const body = await readJsonBody(req);
          if (typeof body.expCode === "string" && typeof body.activeVariant === "string") {
            db.updateAbVariant(body.expCode, body.activeVariant);
          }
        }
        sendJson(res, 200, db.getAbConfig());
        return;
      }

      // 4. User Profile Sync Endpoint (/api/v1/distribution/user/info)
      if (
        (pathname === "/api/v1/distribution/user/info" ||
          pathname === "/api/v1/players/sync") &&
        method === "POST"
      ) {
        const body = await readJsonBody(req);
        const playerId =
          typeof body.playerId === "string" && body.playerId.trim().length > 0
            ? body.playerId.trim()
            : "PLY_NEXTAI_001";
        const updated = db.upsertPlayer({
          playerId,
          displayName: typeof body.displayName === "string" ? body.displayName : undefined,
          currentLevel: typeof body.currentLevel === "number" ? body.currentLevel : undefined,
          coinsBalance: typeof body.coinsBalance === "number" ? body.coinsBalance : undefined,
          undoProps: typeof body.undoProps === "number" ? body.undoProps : undefined,
          addBottleProps: typeof body.addBottleProps === "number" ? body.addBottleProps : undefined,
          hintProps: typeof body.hintProps === "number" ? body.hintProps : undefined,
          crownsCount: typeof body.crownsCount === "number" ? body.crownsCount : undefined,
          towerFloor: typeof body.towerFloor === "number" ? body.towerFloor : undefined,
        });
        sendJson(res, 200, { code: 200, player: updated });
        return;
      }

      if (pathname === "/api/v1/players" && method === "GET") {
        sendJson(res, 200, { players: db.getPlayers() });
        return;
      }

      // 5. Game Modes Catalog
      if (pathname === "/api/v1/modes" && method === "GET") {
        sendJson(res, 200, {
          totalModes: db.getGameModes().length,
          modes: db.getGameModes(),
        });
        return;
      }

      // 6. Level Topology & Built-in BFS Solver
      const levelMatch = pathname.match(/^\/api\/v1\/levels\/([A-Za-z0-9_]+)\/(\d+)$/);
      if (levelMatch && method === "GET") {
        const modeCode = levelMatch[1];
        const levelId = Math.max(1, parseInt(levelMatch[2], 10));
        const levelConfig = generateLevelForMode(modeCode, levelId);
        sendJson(res, 200, levelConfig);
        return;
      }

      if (pathname === "/api/v1/solver/solve" && method === "POST") {
        const body = await readJsonBody(req);
        const tubes = Array.isArray(body.tubes) ? (body.tubes as TubeState[]) : [];
        const capacity = typeof body.tubeCapacity === "number" ? body.tubeCapacity : 4;
        const result = solveWaterSortBfs(tubes, capacity);
        sendJson(res, 200, result);
        return;
      }

      // 7. IAP Catalog, Idempotent Verify & Refund
      if (pathname === "/api/v1/iap/catalog" && method === "GET") {
        sendJson(res, 200, {
          totalProducts: db.getIapCatalog().length,
          products: db.getIapCatalog(),
        });
        return;
      }

      if (pathname === "/api/v1/iap/verify" && method === "POST") {
        const body = await readJsonBody(req);
        const transactionId = String(body.transactionId || `TX_${Date.now()}`);
        const playerId = String(body.playerId || "PLY_NEXTAI_001");
        const skuCode = String(body.skuCode || "com.nextai.global.watersort.pack2");
        const verified = db.verifyIapPurchase({ transactionId, playerId, skuCode });
        sendJson(res, 200, verified);
        return;
      }

      if (pathname === "/api/v1/iap/refund" && method === "POST") {
        const body = await readJsonBody(req);
        const transactionId = String(body.transactionId || "");
        const refunded = db.refundIapPurchase(transactionId);
        sendJson(res, 200, refunded);
        return;
      }

      // 8. Bot AI & Player Leaderboard
      if (pathname === "/api/v1/leaderboard" && method === "GET") {
        sendJson(res, 200, {
          leaderboard: db.getLeaderboard(),
        });
        return;
      }

      // 9. Telemetry Ingestion (Replaces ThinkingData BI)
      if (pathname === "/api/v1/telemetry/event" && method === "POST") {
        const body = await readJsonBody(req);
        const recorded = db.recordTelemetryEvent({
          playerId: String(body.playerId || "PLY_NEXTAI_001"),
          eventName: String(body.eventName || "level_complete"),
          modeCode: typeof body.modeCode === "string" ? body.modeCode : "NORMAL_CAMPAIGN",
          levelId: typeof body.levelId === "number" ? body.levelId : 1,
          payload: typeof body.payload === "object" && body.payload !== null ? (body.payload as Record<string, unknown>) : {},
        });
        sendJson(res, 200, { code: 200, event: recorded });
        return;
      }

      // 10. UAC LTV Evaluation (Replaces AWS execute-api top_user_advalue)
      if (pathname === "/api/v1/uac/top_user_advalue" && method === "POST") {
        const body = await readJsonBody(req);
        const playerId = String(body.playerId || "PLY_NEXTAI_001");
        const player = db.upsertPlayer({ playerId });
        const totalLtv = Number((player.totalIapUsd + player.totalAdRevenueUsd).toFixed(2));
        sendJson(res, 200, {
          code: 200,
          playerId,
          totalLtvUsd: totalLtv,
          segment: totalLtv >= 10 ? "WHALE_TOP_10_PERCENT" : totalLtv >= 1 ? "DOLPHIN_ACTIVE" : "ORGANIC_STANDARD",
          uacEventTriggered: totalLtv >= 0.05 ? "r10d7_rev0_0005" : "none",
        });
        return;
      }

      // 11. Internal Programmatic Test Ad Bid (/api/v1/ads/bid)
      if (pathname === "/api/v1/ads/bid" && method === "POST") {
        const body = await readJsonBody(req);
        const placement = String(body.placement || "interstitial").toLowerCase();
        const adUnit =
          placement === "banner"
            ? NEXTAI_TEST_AD_CONFIG.bannerUnitId
            : placement === "rewarded"
            ? NEXTAI_TEST_AD_CONFIG.rewardedUnitId
            : NEXTAI_TEST_AD_CONFIG.interstitialUnitId;
        sendJson(res, 200, {
          code: 200,
          provider: "NextAI Internal Test Mediation",
          isTestAd: true,
          placement,
          adUnitId: adUnit,
          appId: NEXTAI_TEST_AD_CONFIG.appId,
          cpmUsd: 0.0,
        });
        return;
      }

      // 12. Relational & OLAP Summary
      if (pathname === "/api/v1/olap/summary" && method === "GET") {
        sendJson(res, 200, db.getOlapSummary());
        return;
      }

      // 13. Multi-Game Hub Catalog
      if (pathname === "/api/v1/games-hub" && method === "GET") {
        sendJson(res, 200, {
          totalGames: GAMES_HUB_CATALOG.length,
          games: GAMES_HUB_CATALOG,
        });
        return;
      }

      // 14. Web CMS Console (/cms or /)
      if ((pathname === "/cms" || pathname === "/") && method === "GET") {
        const html = renderCmsDashboardHtml(activePortGetter());
        res.writeHead(200, { "Content-Type": "text/html; charset=utf-8" });
        res.end(html);
        return;
      }

      // 15. Multi-Game Web HTML5 Portal (/play)
      if (pathname === "/play" && method === "GET") {
        const webPortalPath = path.join(__dirname, "..", "..", "apps", "web", "index.html");
        if (fs.existsSync(webPortalPath)) {
          const html = fs.readFileSync(webPortalPath, "utf-8");
          res.writeHead(200, { "Content-Type": "text/html; charset=utf-8" });
          res.end(html);
          return;
        }
        res.writeHead(302, { Location: "/cms" });
        res.end();
        return;
      }

      // 16. Static Original Unity Assets for Web Portal (/assets/original/*)
      if (pathname.startsWith("/assets/original/") && method === "GET") {
        const rel = pathname.replace(/^\/assets\/original\//, "");
        if (!rel.includes("..")) {
          const assetFile = path.join(__dirname, "..", "..", "apps", "web", "assets", "original", rel);
          if (fs.existsSync(assetFile)) {
            const lower = rel.toLowerCase();
            const mime = lower.endsWith(".png")
              ? "image/png"
              : lower.endsWith(".wav")
                ? "audio/wav"
                : lower.endsWith(".json")
                  ? "application/json; charset=utf-8"
                  : "application/octet-stream";
            const rawBuf = (fs.readFileSync as unknown as (p: string) => string)(assetFile);
            res.writeHead(200, {
              "Content-Type": mime,
              "Access-Control-Allow-Origin": "*",
            });
            res.end(rawBuf);
            return;
          }
        }
      }

      sendJson(res, 404, { error: "Endpoint not found", path: pathname });
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : String(err);
      sendJson(res, 400, { error: msg });
    }
  });
}

async function startMainServer() {
  const preferred = parseInt(process.env.NEXTAI_PREFERRED_PORT || "4580", 10);
  const port = await findFreePortInRange(preferred, 1000, 10000);
  const db = new NextAiDatabase();
  const server = createNextAiHttpServer(db, () => port);

  server.listen(port, "0.0.0.0", () => {
    const runtimeInfo = {
      schemaVersion: "2.1.2",
      service: "nextai-watersort-backend",
      port,
      pid: process.pid,
      startedAt: new Date().toISOString(),
      endpoints: {
        health: `http://localhost:${port}/api/v1/health`,
        cms: `http://localhost:${port}/cms`,
        play: `http://localhost:${port}/play`,
        olap: `http://localhost:${port}/api/v1/olap/summary`,
      },
    };
    const runtimePortFile = path.join(__dirname, "..", "runtime-port.json");
    fs.writeFileSync(runtimePortFile, JSON.stringify(runtimeInfo, null, 2), "utf-8");
    console.log(
      `[NextAI Backend] Listening on http://localhost:${port} (CMS: /cms | Web Game Hub: /play | OLAP: /api/v1/olap/summary)`
    );
  });
}

if (require.main === module) {
  startMainServer().catch((err) => {
    console.error("[NextAI Backend] Fatal startup error:", err);
    process.exit(1);
  });
}
