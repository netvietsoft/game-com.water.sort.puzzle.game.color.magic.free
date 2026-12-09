/**
 * NextAI Water Sort Magic Suite — Relational & OLAP Transactional Store
 * Synchronizes persistent state with `data/nextai_watersort_store.json` and executes OLAP analytical queries.
 */

import * as fs from "fs";
import * as path from "path";
import {
  AB_EXPERIMENTS_34,
  GAME_MODES_10,
  GAMES_HUB_CATALOG,
  IAP_CATALOG_13,
  INITIAL_BOT_LEADERBOARD,
  INITIAL_PLAYERS,
  LIQUID_COLORS_13,
  NEXTAI_TEST_AD_CONFIG,
} from "./seedData";
import {
  AbExperimentEntry,
  BotLeaderboardEntry,
  GameModeCatalogEntry,
  IapProductEntry,
  IapTransactionRecord,
  PlayerProfile,
  TelemetryEventRecord,
} from "./types";

export interface DatabaseSnapshot {
  schemaVersion: string;
  updatedAt: string;
  adConfig: typeof NEXTAI_TEST_AD_CONFIG;
  liquidColors: typeof LIQUID_COLORS_13;
  gameModes: GameModeCatalogEntry[];
  iapCatalog: IapProductEntry[];
  abExperiments: AbExperimentEntry[];
  players: Record<string, PlayerProfile>;
  transactions: Record<string, IapTransactionRecord>;
  bots: BotLeaderboardEntry[];
  telemetryEvents: TelemetryEventRecord[];
}

export class NextAiDatabase {
  private storePath: string;
  private state: DatabaseSnapshot;

  constructor(customDataDir?: string) {
    const dataDir = customDataDir || path.join(__dirname, "..", "data");
    if (!fs.existsSync(dataDir)) {
      fs.mkdirSync(dataDir, { recursive: true });
    }
    this.storePath = path.join(dataDir, "nextai_watersort_store.json");
    this.state = this.loadOrInitialize();
  }

  private loadOrInitialize(): DatabaseSnapshot {
    if (fs.existsSync(this.storePath)) {
      try {
        const raw = fs.readFileSync(this.storePath, "utf-8");
        return JSON.parse(raw) as DatabaseSnapshot;
      } catch (_err) {
        // Fallback to clean seed
      }
    }

    const playersMap: Record<string, PlayerProfile> = {};
    for (const p of INITIAL_PLAYERS) {
      playersMap[p.playerId] = { ...p };
    }

    const initial: DatabaseSnapshot = {
      schemaVersion: "2.1.2",
      updatedAt: new Date().toISOString(),
      adConfig: { ...NEXTAI_TEST_AD_CONFIG },
      liquidColors: [...LIQUID_COLORS_13],
      gameModes: [...GAME_MODES_10],
      iapCatalog: [...IAP_CATALOG_13],
      abExperiments: [...AB_EXPERIMENTS_34],
      players: playersMap,
      transactions: {},
      bots: [...INITIAL_BOT_LEADERBOARD],
      telemetryEvents: [],
    };
    this.persist(initial);
    return initial;
  }

  private persist(snapshot: DatabaseSnapshot = this.state): void {
    snapshot.updatedAt = new Date().toISOString();
    const tmpPath = `${this.storePath}.tmp`;
    fs.writeFileSync(tmpPath, JSON.stringify(snapshot, null, 2), "utf-8");
    fs.renameSync(tmpPath, this.storePath);
  }

  public getRemoteConfig() {
    return {
      appId: "NEXTAI_WS_2026_001",
      packageName: "com.nextai.global.watersort",
      publisher: "NextAI Global / NextAI Solution",
      adMediation: this.state.adConfig,
      iapCatalog: this.state.iapCatalog,
      liquidColors: this.state.liquidColors,
      gamesHub: GAMES_HUB_CATALOG,
      serverTimestamp: new Date().toISOString(),
    };
  }

  public getAbConfig() {
    return {
      schemaVersion: "2.1.2",
      totalExperiments: this.state.abExperiments.length,
      experiments: this.state.abExperiments,
    };
  }

  public updateAbVariant(expCode: string, activeVariant: string): AbExperimentEntry | null {
    const exp = this.state.abExperiments.find((e) => e.expCode === expCode);
    if (!exp) return null;
    exp.activeVariant = activeVariant;
    this.persist();
    return exp;
  }

  public getGameModes(): GameModeCatalogEntry[] {
    return this.state.gameModes;
  }

  public getIapCatalog(): IapProductEntry[] {
    return this.state.iapCatalog;
  }

  public getPlayers(): PlayerProfile[] {
    return Object.values(this.state.players);
  }

  public upsertPlayer(partial: Partial<PlayerProfile> & { playerId: string }): PlayerProfile {
    const existing = this.state.players[partial.playerId];
    const now = new Date().toISOString();
    if (existing) {
      const updated: PlayerProfile = {
        ...existing,
        ...partial,
        updatedAt: now,
      };
      this.state.players[partial.playerId] = updated;
      this.persist();
      return updated;
    }

    const created: PlayerProfile = {
      playerId: partial.playerId,
      displayName: partial.displayName || `Alchemist_${partial.playerId.slice(-4)}`,
      cohortAbGroup: partial.cohortAbGroup || "A1007_02_Global",
      currentLevel: partial.currentLevel ?? 1,
      coinsBalance: partial.coinsBalance ?? 1000,
      undoProps: partial.undoProps ?? 5,
      addBottleProps: partial.addBottleProps ?? 2,
      hintProps: partial.hintProps ?? 3,
      streakDays: partial.streakDays ?? 1,
      crownsCount: partial.crownsCount ?? 0,
      isVipNoAds: partial.isVipNoAds ?? false,
      unlockedSkins: partial.unlockedSkins ?? ["classic_glass"],
      unlockedCards: partial.unlockedCards ?? ["CARD_RUBY_01"],
      journeyProgress: partial.journeyProgress ?? 1,
      towerFloor: partial.towerFloor ?? 1,
      totalIapUsd: partial.totalIapUsd ?? 0,
      totalAdRevenueUsd: partial.totalAdRevenueUsd ?? 0,
      updatedAt: now,
    };
    this.state.players[partial.playerId] = created;
    this.persist();
    return created;
  }

  /**
   * Idempotent IAP Purchase Verification
   * Repeated requests with the same `transactionId` return the existing record without double-crediting.
   */
  public verifyIapPurchase(params: {
    transactionId: string;
    playerId: string;
    skuCode: string;
  }): {
    idempotentReplay: boolean;
    transaction: IapTransactionRecord;
    player: PlayerProfile;
    product: IapProductEntry;
  } {
    const sku = this.state.iapCatalog.find((item) => item.skuCode === params.skuCode);
    if (!sku) {
      throw new Error(`Invalid SKU code: ${params.skuCode}`);
    }

    const player = this.upsertPlayer({ playerId: params.playerId });
    const existingTx = this.state.transactions[params.transactionId];
    if (existingTx) {
      return {
        idempotentReplay: true,
        transaction: existingTx,
        player,
        product: sku,
      };
    }

    player.coinsBalance += sku.coinsGranted;
    player.undoProps += sku.undoGranted;
    player.addBottleProps += sku.addBottleGranted;
    if (sku.removeAdsPermanent) {
      player.isVipNoAds = true;
    }
    player.totalIapUsd = Number((player.totalIapUsd + sku.priceUsd).toFixed(2));
    player.updatedAt = new Date().toISOString();

    const tx: IapTransactionRecord = {
      transactionId: params.transactionId,
      playerId: player.playerId,
      skuCode: sku.skuCode,
      priceUsd: sku.priceUsd,
      status: "VERIFIED",
      createdAt: new Date().toISOString(),
    };
    this.state.transactions[params.transactionId] = tx;
    this.persist();

    return {
      idempotentReplay: false,
      transaction: tx,
      player,
      product: sku,
    };
  }

  public refundIapPurchase(transactionId: string): {
    transaction: IapTransactionRecord;
    player: PlayerProfile;
  } {
    const tx = this.state.transactions[transactionId];
    if (!tx) {
      throw new Error(`Transaction not found: ${transactionId}`);
    }
    const player = this.upsertPlayer({ playerId: tx.playerId });
    if (tx.status === "REFUNDED") {
      return { transaction: tx, player };
    }
    const sku = this.state.iapCatalog.find((s) => s.skuCode === tx.skuCode);
    if (sku) {
      player.coinsBalance = Math.max(0, player.coinsBalance - sku.coinsGranted);
      player.undoProps = Math.max(0, player.undoProps - sku.undoGranted);
      player.addBottleProps = Math.max(0, player.addBottleProps - sku.addBottleGranted);
      player.totalIapUsd = Math.max(0, Number((player.totalIapUsd - sku.priceUsd).toFixed(2)));
    }
    tx.status = "REFUNDED";
    this.persist();
    return { transaction: tx, player };
  }

  public getLeaderboard() {
    const humanEntries = Object.values(this.state.players).map((p) => ({
      id: p.playerId,
      name: p.displayName,
      type: "Human" as const,
      behaviorType: "Player",
      score: p.currentLevel * 10 + p.crownsCount * 15,
    }));
    const botEntries = this.state.bots.map((b) => ({
      id: b.botId,
      name: b.botName,
      type: "BotAI" as const,
      behaviorType: b.behaviorType,
      score: b.weeklyScore,
    }));

    const combined = [...humanEntries, ...botEntries].sort((a, b) => b.score - a.score);
    return combined.map((entry, idx) => ({
      rank: idx + 1,
      ...entry,
    }));
  }

  public recordTelemetryEvent(params: {
    playerId: string;
    eventName: string;
    modeCode?: string;
    levelId?: number;
    payload?: Record<string, unknown>;
  }): TelemetryEventRecord {
    const rec: TelemetryEventRecord = {
      eventId: this.state.telemetryEvents.length + 1,
      playerId: params.playerId || "ANONYMOUS",
      eventName: params.eventName,
      modeCode: params.modeCode || "NORMAL_CAMPAIGN",
      levelId: params.levelId ?? 1,
      payload: params.payload || {},
      createdAt: new Date().toISOString(),
    };
    this.state.telemetryEvents.push(rec);
    if (this.state.telemetryEvents.length > 500) {
      this.state.telemetryEvents.shift();
    }
    this.persist();
    return rec;
  }

  /**
   * Relational & OLAP Analytical Summary
   */
  public getOlapSummary() {
    const players = Object.values(this.state.players);
    const cohortMap = new Map<
      string,
      {
        cohortAbGroup: string;
        playerCount: number;
        totalLevels: number;
        totalCoins: number;
        iapRevenueUsd: number;
        adRevenueUsd: number;
      }
    >();

    for (const p of players) {
      const cur = cohortMap.get(p.cohortAbGroup) || {
        cohortAbGroup: p.cohortAbGroup,
        playerCount: 0,
        totalLevels: 0,
        totalCoins: 0,
        iapRevenueUsd: 0,
        adRevenueUsd: 0,
      };
      cur.playerCount += 1;
      cur.totalLevels += p.currentLevel;
      cur.totalCoins += p.coinsBalance;
      cur.iapRevenueUsd += p.totalIapUsd;
      cur.adRevenueUsd += p.totalAdRevenueUsd;
      cohortMap.set(p.cohortAbGroup, cur);
    }

    const olapCohortLtvView = Array.from(cohortMap.values()).map((c) => ({
      cohort_ab_group: c.cohortAbGroup,
      player_count: c.playerCount,
      avg_level: Number((c.totalLevels / c.playerCount).toFixed(1)),
      total_coins_held: c.totalCoins,
      iap_revenue_usd: Number(c.iapRevenueUsd.toFixed(2)),
      ad_revenue_usd: Number(c.adRevenueUsd.toFixed(2)),
      total_ltv_usd: Number((c.iapRevenueUsd + c.adRevenueUsd).toFixed(2)),
    }));

    const categoryMap = new Map<
      string,
      { category: string; modeCount: number; totalLevels: number; sumUnlock: number }
    >();
    for (const m of this.state.gameModes) {
      const cur = categoryMap.get(m.category) || {
        category: m.category,
        modeCount: 0,
        totalLevels: 0,
        sumUnlock: 0,
      };
      cur.modeCount += 1;
      cur.totalLevels += m.levelCount;
      cur.sumUnlock += m.unlockLevel;
      categoryMap.set(m.category, cur);
    }

    const olapModePopularityView = Array.from(categoryMap.values()).map((cat) => ({
      category: cat.category,
      mode_count: cat.modeCount,
      total_available_levels: cat.totalLevels,
      avg_unlock_level: Number((cat.sumUnlock / cat.modeCount).toFixed(1)),
    }));

    const txs = Object.values(this.state.transactions);
    const verifiedTxs = txs.filter((t) => t.status === "VERIFIED");
    const refundedTxs = txs.filter((t) => t.status === "REFUNDED");

    return {
      schemaVersion: "2.1.2",
      generatedAt: new Date().toISOString(),
      olap_cohort_ltv_view: olapCohortLtvView,
      olap_mode_popularity_view: olapModePopularityView,
      olap_economy_reconciliation_view: {
        verified_count: verifiedTxs.length,
        verified_usd: Number(verifiedTxs.reduce((s, t) => s + t.priceUsd, 0).toFixed(2)),
        refunded_count: refundedTxs.length,
        refunded_usd: Number(refundedTxs.reduce((s, t) => s + t.priceUsd, 0).toFixed(2)),
        total_events_ingested: this.state.telemetryEvents.length,
      },
    };
  }
}
