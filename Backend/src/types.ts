/**
 * NextAI Water Sort Magic Suite — Domain & API Type Definitions
 * Package: @nextai.global/watersort-backend
 */

export type BotBehaviorType = "Lazy" | "Common" | "Craze";

export interface LiquidColorToken {
  id: number;
  name: string;
  hex: string;
  light: string;
  nutHex: string;
  symbol: string;
  label: string;
}

export interface TubeState {
  id: number;
  layers: number[];
  /** Indices in `layers` hidden behind a `?` mystery mask until upper layers are poured out */
  mysteryIndices: number[];
  /** If > 0, tube is covered by a fabric curtain that unlocks when a full tube of this color is completed */
  curtainColorId: number | null;
  /** If >= 0, this tube is chained to another tube until any full tube on the board is completed */
  linkedTubeId: number | null;
  /** True if tube belongs to a scrolling conveyor queue */
  isScrolling: boolean;
}

export interface LevelConfig {
  levelId: number;
  modeCode: string;
  title: string;
  tubeCapacity: number;
  timeLimitSeconds: number | null;
  bonusCoinsMultiplier: number;
  tubes: TubeState[];
  bfsMinSteps: number;
  bfsHintMove: { fromTube: number; toTube: number } | null;
}

export interface SolverStep {
  fromTube: number;
  toTube: number;
  colorId: number;
  layersMoved: number;
}

export interface SolverResult {
  solvable: boolean;
  minSteps: number;
  nextMove: { fromTube: number; toTube: number } | null;
  solutionPath: SolverStep[];
  statesExplored: number;
}

export interface GameModeCatalogEntry {
  modeId: number;
  modeCode: string;
  modeNameVi: string;
  category: string;
  unlockLevel: number;
  tubeCapacity: number;
  coreMechanics: string;
  levelCount: number;
}

export interface IapProductEntry {
  productId: number;
  skuCode: string;
  productName: string;
  productType: "CONSUMABLE" | "NON_CONSUMABLE";
  priceUsd: number;
  coinsGranted: number;
  undoGranted: number;
  addBottleGranted: number;
  removeAdsPermanent: boolean;
}

export interface AbExperimentEntry {
  expCode: string;
  name: string;
  description: string;
  variants: string[];
  activeVariant: string;
}

export interface PlayerProfile {
  playerId: string;
  displayName: string;
  cohortAbGroup: string;
  currentLevel: number;
  coinsBalance: number;
  undoProps: number;
  addBottleProps: number;
  hintProps: number;
  streakDays: number;
  crownsCount: number;
  isVipNoAds: boolean;
  unlockedSkins: string[];
  unlockedCards: string[];
  journeyProgress: number;
  towerFloor: number;
  totalIapUsd: number;
  totalAdRevenueUsd: number;
  updatedAt: string;
}

export interface IapTransactionRecord {
  transactionId: string;
  playerId: string;
  skuCode: string;
  priceUsd: number;
  status: "VERIFIED" | "REFUNDED";
  createdAt: string;
}

export interface BotLeaderboardEntry {
  botId: string;
  botName: string;
  behaviorType: BotBehaviorType;
  weeklyScore: number;
  growthRatePerHour: number;
}

export interface TelemetryEventRecord {
  eventId: number;
  playerId: string;
  eventName: string;
  modeCode: string;
  levelId: number;
  payload: Record<string, unknown>;
  createdAt: string;
}
