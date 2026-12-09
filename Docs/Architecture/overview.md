# Docs/Architecture/overview.md — Kiến trúc Tổng thể Hệ sinh thái NextAI Water Sort

## 1. Sơ đồ Kiến trúc Full-Stack (`com.nextai.global.watersort`)

```mermaid
flowchart TD
    subgraph Clients["Tầng Ứng Dụng Khách (Client Layer)"]
        Android["Android App (Kotlin + Jetpack Compose)\nPackage: com.nextai.global.watersort"]
        WebHub["Web Game HTML5 Portal (/play & apps/web)\n3 Biến thể Game + 10 Chế độ"]
        CMS["Web CMS Quản trị (/cms)\nRemote Config, 34 A/B Tests, 13 IAP, OLAP"]
    end

    subgraph CoreEngine["Lõi Giải Thuật & Vật Lý (Core Domain)"]
        Solver["BFS Optimal Solver (getMinSteps / possibleNextStep)"]
        Modes["10 Game Modes Engine\n(Normal, Daily, Gold, Timed, BigPipe, Mystery ?, Curtain, Linked, Journey/Cards, Tower/BotRank)"]
    end

    subgraph Backend["Tầng Máy Chủ Nội Bộ (CONVERT/Backend - TypeScript + Node.js)"]
        API["REST API Gateway (/api/v1/*)\nPort động: 1000..10000 (Ưu tiên 4580)"]
        Payment["Idempotent IAP & Economy Service\n(13 Gói SKU NextAI)"]
        AdMediation["Test Ad Mediation & Bid Service\n(Google Official Test Ad Keys)"]
        OLAP["Relational & OLAP Analytics Engine\n(Cohort LTV, Retention, Mode Metrics)"]
    end

    Android --> CoreEngine
    WebHub --> CoreEngine
    Android --> API
    WebHub --> API
    CMS --> API
    API --> Payment
    API --> AdMediation
    API --> OLAP
```

## 2. Ánh xạ Kiến trúc từ Bản gốc (`SOURCE/` → `CONVERT/`)

| Thành phần Gốc (`SOURCE/`) | Phân loại Evidence | Thành phần Đích (`CONVERT/`) |
| :--- | :---: | :--- |
| `Assembly-CSharp.dll` (`LevelHandler`, `LevelJsonData`, `PipeController`) | `OBSERVED` (`1.00`) | `com.nextai.global.watersort.domain.WaterSortEngine` & `WaterSortBfsSolver` |
| `GameMode` (10 chế độ chơi + `ERankPlayerType`: `Lazy`, `Common`, `Craze`) | `OBSERVED` (`1.00`) | `com.nextai.global.watersort.model.GameModeType` & `BotLeaderboardEngine` |
| `colorconfig.json` (13 màu chất lỏng + `color_light`) & `bottleinfo.json` (`63°`, `420ms`) | `OBSERVED` (`1.00`) | `NextAiDesignTokens.kt` & `design/approved/design_tokens.json` |
| `com.ivy.*` + `JoyGame.SDK` + `decrypted_ab_test_config.json` (34 A/B tests) | `OBSERVED` (`1.00`) | `Backend/src/server.ts` (`/api/v1/distribution/*`, `/api/v1/config/*`) |
| `iap_products.csv` (13 gói IAP `$0.99..$79.99`) | `OBSERVED` (`1.00`) | `Backend/src/seedData.ts` (`com.nextai.global.watersort.pack1..13`) |
| `schema_and_queries.sql` + OLAP Analytics Views | `OBSERVED` + `NEW_DESIGN` | `Backend/sql/relational_and_olap_schema.sql` & `/api/v1/olap/summary` |
