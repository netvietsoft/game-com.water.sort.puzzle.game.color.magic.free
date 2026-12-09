-- ============================================================================
-- NEXTAI WATER SORT MAGIC SUITE (com.nextai.global.watersort v2.1.2)
-- Relational & OLAP Analytical Schema (SQLite3 / PostgreSQL Compatible)
-- Owner: Agent 1 (ARCHITECT) & Agent 2 (BACKEND)
-- ============================================================================

PRAGMA foreign_keys = ON;

DROP VIEW IF EXISTS olap_economy_reconciliation_view;
DROP VIEW IF EXISTS olap_mode_popularity_view;
DROP VIEW IF EXISTS olap_cohort_ltv_view;

DROP TABLE IF EXISTS nextai_telemetry_events;
DROP TABLE IF EXISTS nextai_iap_transactions;
DROP TABLE IF EXISTS nextai_bot_leaderboard;
DROP TABLE IF EXISTS nextai_player_profiles;
DROP TABLE IF EXISTS nextai_iap_catalog;
DROP TABLE IF EXISTS nextai_game_modes;
DROP TABLE IF EXISTS nextai_ab_experiments;
DROP TABLE IF EXISTS nextai_api_endpoints;
DROP TABLE IF EXISTS nextai_ad_test_keys;

-- 1. Google Official Test Ad Keys Table (Sanitized replacement for original SDK keys)
CREATE TABLE nextai_ad_test_keys (
    ad_key_id INTEGER PRIMARY KEY,
    network_provider TEXT NOT NULL,
    placement_type TEXT NOT NULL,
    key_name TEXT NOT NULL,
    test_key_value TEXT NOT NULL,
    is_test_mode INTEGER NOT NULL DEFAULT 1
);

INSERT INTO nextai_ad_test_keys VALUES
(1, 'Google AdMob Test', 'APP_ID', 'com.google.android.gms.ads.APPLICATION_ID', 'ca-app-pub-3940256099942544~3347511713', 1),
(2, 'Google AdMob Test', 'BANNER', 'nextai.ad.banner.test', 'ca-app-pub-3940256099942544/6300978111', 1),
(3, 'Google AdMob Test', 'INTERSTITIAL', 'nextai.ad.interstitial.test', 'ca-app-pub-3940256099942544/1033173712', 1),
(4, 'Google AdMob Test', 'REWARDED', 'nextai.ad.rewarded.test', 'ca-app-pub-3940256099942544/5224354917', 1),
(5, 'Google AdMob Test', 'NATIVE_ADVANCED', 'nextai.ad.native.test', 'ca-app-pub-3940256099942544/2247696110', 1),
(6, 'NextAI Mock Mediation', 'APP_OPEN', 'nextai.ad.appopen.test', 'ca-app-pub-3940256099942544/9257395921', 1);

-- 2. Internal Backend API Endpoints Catalog
CREATE TABLE nextai_api_endpoints (
    endpoint_id INTEGER PRIMARY KEY,
    service_module TEXT NOT NULL,
    http_method TEXT NOT NULL,
    route_path TEXT NOT NULL UNIQUE,
    purpose TEXT NOT NULL
);

INSERT INTO nextai_api_endpoints VALUES
(1, 'NextAI Distribution Config', 'POST', '/api/v1/distribution/remote_config/edata', 'Serve sanitized NextAI remote configuration & test ad units'),
(2, 'NextAI A/B Experiment Service', 'POST', '/api/v1/distribution/ab_config/edata', 'Serve 34 A/B testing cohort assignments (A1001..A1036)'),
(3, 'NextAI Player Profile Sync', 'POST', '/api/v1/distribution/user/info', 'Register and synchronize player profile, coins, and props'),
(4, 'NextAI Game Modes & Levels', 'GET', '/api/v1/modes', 'List all 10 game modes and level generator metadata'),
(5, 'NextAI Level & BFS Solver', 'GET', '/api/v1/levels/:mode/:levelId', 'Fetch level tube matrix with built-in BFS optimal solution'),
(6, 'NextAI IAP & Economy', 'POST', '/api/v1/iap/verify', 'Idempotent purchase verification & reward fulfillment'),
(7, 'NextAI Telemetry BI', 'POST', '/api/v1/telemetry/event', 'Ingest gameplay & test ad telemetry events'),
(8, 'NextAI UAC LTV Service', 'POST', '/api/v1/uac/top_user_advalue', 'Evaluate player LTV cohort classification'),
(9, 'NextAI Ad Mediation Bid', 'POST', '/api/v1/ads/bid', 'Internal programmatic test ad bid responder'),
(10, 'NextAI OLAP Analytics', 'GET', '/api/v1/olap/summary', 'Relational & OLAP real-time analytical aggregations');

-- 3. 10 Game Modes Catalog
CREATE TABLE nextai_game_modes (
    mode_id INTEGER PRIMARY KEY,
    mode_code TEXT NOT NULL UNIQUE,
    mode_name_vi TEXT NOT NULL,
    category TEXT NOT NULL,
    unlock_level INTEGER NOT NULL,
    tube_capacity INTEGER NOT NULL,
    core_mechanics TEXT NOT NULL,
    level_count INTEGER NOT NULL
);

INSERT INTO nextai_game_modes VALUES
(1, 'NORMAL_CAMPAIGN', 'Chiến Dịch Phân Loại Nước Cổ Điển (Normal Mode)', 'Core Campaign', 1, 4, 'Pour matching top liquid layers; built-in BFS solver getMinSteps', 2000),
(2, 'DAILY_CHALLENGE', 'Thử Thách Lịch Hàng Ngày (Daily Challenge)', 'Retention Meta', 8, 4, 'Daily puzzle calendar with crown trophies & pass-day retry (A1001/A1002/A1013)', 365),
(3, 'SPECIAL_GOLD', 'Màn Chơi Đặc Biệt Săn Vàng (SpecialLevel_Gold)', 'Bonus Economy Mode', 15, 4, 'Bonus coin-shower levels triggered every N main levels', 150),
(4, 'SPECIAL_LIMITED_TIME', 'Thử Thách Đếm Ngược Thời Gian (LimitedTimeLevel)', 'Speed Arcade Mode', 22, 4, 'Beat the countdown clock to defuse time-lock tubes', 120),
(5, 'SPECIAL_BIG_PIPE', 'Màn Chơi Ống Nghiệm Khổng Lồ (SpecialLevel_BigPipe)', 'Special Topology Mode', 30, 8, 'Oversized 8-layer tall tubes requiring deep stack planning', 100),
(6, 'MECHANIC_MARK_HIDDEN', 'Màn Chơi Nước Ẩn Dấu Hỏi (? Mystery Layers)', 'Obstacle Mechanic', 5, 4, 'Hidden layers marked with ? reveal color only when top layer is poured out', 600),
(7, 'MECHANIC_CURTAIN_CLOTH', 'Màn Chơi Rèm Che & Chìa Khóa (Curtain Locks)', 'Obstacle Mechanic', 18, 4, 'Complete matching color tube to unlock fabric curtains blocking tubes', 350),
(8, 'MECHANIC_LINKED_SCROLL', 'Màn Chơi Ống Liên Kết & Băng Chuyền (Linked/Scroll)', 'Obstacle Mechanic', 35, 4, 'Twin tubes bound together and scrolling tube queues', 250),
(9, 'META_JOURNEY_CARD', 'Hành Trình Khám Phá & Sưu Tập Thẻ Bài (Journey & CardTheme)', 'Collection Meta', 10, 4, 'Unlock scenic chapters and collect themed card sets for tube/bg skins', 50),
(10, 'LIVEOPS_TOWER_RANK', 'Leo Tháp & Đấu Hạng Bot AI (TowerClimb & RankUI)', 'Competitive LiveOps', 12, 4, 'Streak tower + 3-tier Bot AI leaderboard (Lazy, Common, Craze)', 99);

-- 4. 13 IAP Products Catalog (Rebranded to com.nextai.global.watersort.pack1..13)
CREATE TABLE nextai_iap_catalog (
    product_id INTEGER PRIMARY KEY,
    sku_code TEXT NOT NULL UNIQUE,
    product_name TEXT NOT NULL,
    product_type TEXT NOT NULL CHECK(product_type IN ('CONSUMABLE', 'NON_CONSUMABLE')),
    price_usd REAL NOT NULL,
    coins_granted INTEGER NOT NULL,
    undo_granted INTEGER NOT NULL,
    add_bottle_granted INTEGER NOT NULL,
    remove_ads_permanent INTEGER NOT NULL
);

INSERT INTO nextai_iap_catalog VALUES
(1, 'com.nextai.global.watersort.pack2', 'NextAI Coin Pack XS / Starter Mini', 'CONSUMABLE', 0.99, 500, 1, 0, 0),
(2, 'com.nextai.global.watersort.pack8', 'NextAI Starter Bundle S', 'CONSUMABLE', 1.99, 1200, 2, 1, 0),
(3, 'com.nextai.global.watersort.pack3', 'NextAI Coin & Prop Pack M', 'CONSUMABLE', 4.99, 3000, 5, 2, 0),
(4, 'com.nextai.global.watersort.pack9', 'NextAI Special Offer Pack', 'CONSUMABLE', 4.99, 3500, 5, 3, 0),
(5, 'com.nextai.global.watersort.pack1', 'NextAI Remove Ads Forever (No Ads)', 'NON_CONSUMABLE', 5.99, 0, 0, 0, 1),
(6, 'com.nextai.global.watersort.pack4', 'NextAI VIP No-Ads + Booster Bundle', 'NON_CONSUMABLE', 9.99, 5000, 10, 5, 1),
(7, 'com.nextai.global.watersort.pack10', 'NextAI Super Value Bundle', 'CONSUMABLE', 12.99, 8000, 12, 6, 0),
(8, 'com.nextai.global.watersort.pack5', 'NextAI Mega Coin Chest', 'CONSUMABLE', 19.99, 15000, 20, 10, 0),
(9, 'com.nextai.global.watersort.pack11', 'NextAI Master Sort Bundle', 'CONSUMABLE', 29.99, 25000, 35, 15, 0),
(10, 'com.nextai.global.watersort.pack6', 'NextAI Royal Treasury Pack', 'CONSUMABLE', 39.99, 36000, 50, 20, 0),
(11, 'com.nextai.global.watersort.pack12', 'NextAI Legend Chest Pack', 'CONSUMABLE', 49.99, 50000, 70, 30, 0),
(12, 'com.nextai.global.watersort.pack7', 'NextAI Ultimate Whale Bundle A', 'CONSUMABLE', 79.99, 90000, 120, 50, 0),
(13, 'com.nextai.global.watersort.pack13', 'NextAI Ultimate Whale Bundle B', 'CONSUMABLE', 79.99, 100000, 150, 60, 0);

-- 5. Player Profiles Table
CREATE TABLE nextai_player_profiles (
    player_id TEXT PRIMARY KEY,
    display_name TEXT NOT NULL,
    cohort_ab_group TEXT NOT NULL,
    current_level INTEGER NOT NULL DEFAULT 1,
    coins_balance INTEGER NOT NULL DEFAULT 1000,
    undo_props INTEGER NOT NULL DEFAULT 5,
    add_bottle_props INTEGER NOT NULL DEFAULT 2,
    hint_props INTEGER NOT NULL DEFAULT 3,
    streak_days INTEGER NOT NULL DEFAULT 1,
    crowns_count INTEGER NOT NULL DEFAULT 0,
    is_vip_noads INTEGER NOT NULL DEFAULT 0,
    unlocked_skins_json TEXT NOT NULL DEFAULT '["classic_glass"]',
    total_iap_usd REAL NOT NULL DEFAULT 0.0,
    total_ad_revenue_usd REAL NOT NULL DEFAULT 0.0,
    updated_at TEXT NOT NULL
);

INSERT INTO nextai_player_profiles VALUES
('PLY_NEXTAI_001', 'AquaMaster_VN', 'A1007_02_Global', 48, 1450, 4, 2, 3, 5, 12, 0, '["classic_glass","crystal_flask"]', 0.0, 0.42, '2026-10-27T10:00:00Z'),
('PLY_NEXTAI_002', 'SapphireQueen', 'A1007_03_Global', 142, 6820, 12, 6, 8, 14, 45, 1, '["classic_glass","crystal_flask","royal_gold"]', 15.98, 1.85, '2026-10-27T10:00:00Z'),
('PLY_NEXTAI_003', 'LiquidSolver99', 'A1007_01_EU', 19, 320, 1, 0, 1, 2, 3, 0, '["classic_glass"]', 0.0, 0.11, '2026-10-27T10:00:00Z'),
('PLY_NEXTAI_004', 'GrandAlchemist', 'A1007_02_Global', 310, 24500, 34, 15, 20, 31, 98, 1, '["classic_glass","crystal_flask","royal_gold","cyber_neon"]', 45.96, 3.60, '2026-10-27T10:00:00Z'),
('PLY_NEXTAI_005', 'PuzzleZen', 'A1007_01_default', 85, 2100, 5, 2, 4, 7, 21, 0, '["classic_glass","crystal_flask"]', 1.99, 0.94, '2026-10-27T10:00:00Z');

-- 6. Idempotent IAP Transactions Ledger
CREATE TABLE nextai_iap_transactions (
    transaction_id TEXT PRIMARY KEY,
    player_id TEXT NOT NULL,
    sku_code TEXT NOT NULL,
    price_usd REAL NOT NULL,
    status TEXT NOT NULL CHECK(status IN ('VERIFIED', 'REFUNDED')),
    created_at TEXT NOT NULL,
    FOREIGN KEY(player_id) REFERENCES nextai_player_profiles(player_id),
    FOREIGN KEY(sku_code) REFERENCES nextai_iap_catalog(sku_code)
);

-- 7. Bot AI Leaderboard Table (ERankPlayerType: Lazy, Common, Craze)
CREATE TABLE nextai_bot_leaderboard (
    bot_id TEXT PRIMARY KEY,
    bot_name TEXT NOT NULL,
    bot_behavior_type TEXT NOT NULL CHECK(bot_behavior_type IN ('Lazy', 'Common', 'Craze')),
    weekly_score INTEGER NOT NULL,
    growth_rate_per_hour INTEGER NOT NULL
);

INSERT INTO nextai_bot_leaderboard VALUES
('BOT_NEXTAI_01', 'AlphaChem_AI', 'Craze', 1420, 18),
('BOT_NEXTAI_02', 'NeonPours_AI', 'Craze', 1290, 15),
('BOT_NEXTAI_03', 'RubyFlask_AI', 'Common', 860, 7),
('BOT_NEXTAI_04', 'CobaltWave_AI', 'Common', 740, 6),
('BOT_NEXTAI_05', 'CalmDroplet_AI', 'Lazy', 390, 2),
('BOT_NEXTAI_06', 'SleepyTube_AI', 'Lazy', 240, 1);

-- 8. Telemetry Events Table
CREATE TABLE nextai_telemetry_events (
    event_id INTEGER PRIMARY KEY AUTOINCREMENT,
    player_id TEXT NOT NULL,
    event_name TEXT NOT NULL,
    mode_code TEXT,
    level_id INTEGER,
    payload_json TEXT NOT NULL,
    created_at TEXT NOT NULL
);

-- ============================================================================
-- OLAP ANALYTICAL VIEWS
-- ============================================================================

CREATE VIEW olap_cohort_ltv_view AS
SELECT
    cohort_ab_group,
    COUNT(*) AS player_count,
    ROUND(AVG(current_level), 1) AS avg_level,
    SUM(coins_balance) AS total_coins_held,
    ROUND(SUM(total_iap_usd), 2) AS iap_revenue_usd,
    ROUND(SUM(total_ad_revenue_usd), 2) AS ad_revenue_usd,
    ROUND(SUM(total_iap_usd + total_ad_revenue_usd), 2) AS total_ltv_usd
FROM nextai_player_profiles
GROUP BY cohort_ab_group;

CREATE VIEW olap_mode_popularity_view AS
SELECT
    category,
    COUNT(*) AS mode_count,
    SUM(level_count) AS total_available_levels,
    ROUND(AVG(unlock_level), 1) AS avg_unlock_level
FROM nextai_game_modes
GROUP BY category;

CREATE VIEW olap_economy_reconciliation_view AS
SELECT
    status,
    COUNT(*) AS tx_count,
    ROUND(SUM(price_usd), 2) AS total_usd
FROM nextai_iap_transactions
GROUP BY status;
