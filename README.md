# NextAI Water Sort Magic Suite (`com.nextai.global.watersort`)

Dự án tái dựng toàn diện (**Full-Stack Reconstruction**) từ ứng dụng gốc `Water Sort Puzzle: Color Magic Free` (`v1.2.2`, `versionCode = 23`), tuân thủ nghiêm ngặt tiêu chuẩn **Development Workspace Standard V2.1.2 (Design-Gated + APK-to-Full-Stack Reconstruction + Project Knowledge Learning Loop)**.

---

## 1. Mục tiêu Dự án
- **Tái dựng ứng dụng Android Native**: Sử dụng **Kotlin + Jetpack Compose** (`apps/android/`), kiến trúc Clean MVVM + Unidirectional Data Flow + Custom Canvas Liquid Physics + Thuật toán giải tự động **BFS Solver (`getMinSteps`)**.
- **Làm sạch thương hiệu gốc 100%**: Loại bỏ hoàn toàn các namespace/brand gốc (`ivy`, `ivymobile`, `joygame`, `adsurge`, `water.sort.puzzle.game.color.magic.free`), thay thế bằng hệ sinh thái **NextAI** (`next`, `nextai`, `next.ai`, `nextai.solution`, `nextai.technology`, `nextai.global`).
- **Tích hợp Quảng cáo Test chuẩn**: Sử dụng bộ mã **Google AdMob Official Test Ad Keys** (`ca-app-pub-3940256099942544/*`).
- **Hệ thống Backend, CMS & Relational/OLAP Database**: Xây dựng tại [`Backend/`](file:///E:/Decompiler/GAME/water%20sort/com.water.sort.puzzle.game.color.magic.free/CONVERT/Backend) bằng **TypeScript + Node.js**, tự động chạy trên cổng trống trong dải `1000 -> 10000`, thay thế toàn bộ 8 endpoint bên ngoài bằng API nội bộ.
- **Thư mục Tổng hợp Game & Web Game HTML5**: Đặt thư mục tổng hợp tại [`games-hub/`](file:///E:/Decompiler/GAME/water%20sort/com.water.sort.puzzle.game.color.magic.free/CONVERT/games-hub) và cổng **Web Game HTML5 tổng hợp** tại [`apps/web/`](file:///E:/Decompiler/GAME/water%20sort/com.water.sort.puzzle.game.color.magic.free/CONVERT/apps/web).

---

## 2. Tech Stack
- **Android Client (`apps/android/`)**: Kotlin `1.9.24`, Jetpack Compose (`UI 1.6.8`, `Material3 1.2.1`), Android Gradle Plugin `8.4.2`, `minSdk = 23`, `targetSdk = 35`, `compileSdk = 36`.
- **Backend & CMS (`Backend/`)**: Node.js `v20+`, TypeScript `5.x`, RESTful API + Web CMS + Relational & OLAP Engine (SQLite / In-Memory Transactional Store đồng bộ SQL & JSON).
- **Web Game Portal (`apps/web/` & `games-hub/`)**: HTML5 Canvas / CSS3 Glassmorphism / ES6 Modules + WebAudio Synthesizer + Real-time BFS Solver.

---

## 3. Hướng dẫn Chạy Nhanh (Quick Start)

### 3.1. Khởi chạy Backend, CMS & Web Game Portal
```powershell
cd Backend
npm install
npm run build
npm start
```
- Máy chủ tự động tìm cổng trống trong dải `1000 -> 10000` (mặc định ưu tiên `4580`) và ghi vào `Backend/runtime-port.json`.
- **API Healthcheck**: `http://localhost:4580/api/v1/health`
- **Web CMS Dashboard**: `http://localhost:4580/cms`
- **Web Game HTML5 Tổng hợp**: `http://localhost:4580/play`

### 3.2. Biên dịch & Kiểm thử Android (`apps/android/`)
```powershell
cd apps/android
.\gradlew.bat testDebugUnitTest assembleDebug
```

---

## 4. Liên kết Tài liệu Chuẩn (Canonical Links)
- [Hiến pháp Agent (`AGENTS.md`)](file:///E:/Decompiler/GAME/water%20sort/com.water.sort.puzzle.game.color.magic.free/CONVERT/AGENTS.md)
- [Luật Dự án (`Docs/rules.md`)](file:///E:/Decompiler/GAME/water%20sort/com.water.sort.puzzle.game.color.magic.free/CONVERT/Docs/rules.md)
- [Bộ nhớ Lỗi Bền vững (`PROJECT_ERROR.md`)](file:///E:/Decompiler/GAME/water%20sort/com.water.sort.puzzle.game.color.magic.free/CONVERT/PROJECT_ERROR.md)
- [Tri thức Chưng cất (`ACQUIREMENTS.md`)](file:///E:/Decompiler/GAME/water%20sort/com.water.sort.puzzle.game.color.magic.free/CONVERT/ACQUIREMENTS.md)
- [Kiến trúc Hệ thống (`Docs/Architecture/overview.md`)](file:///E:/Decompiler/GAME/water%20sort/com.water.sort.puzzle.game.color.magic.free/CONVERT/Docs/Architecture/overview.md)
- [Hợp đồng API (`Docs/Contracts/openapi.yaml`)](file:///E:/Decompiler/GAME/water%20sort/com.water.sort.puzzle.game.color.magic.free/CONVERT/Docs/Contracts/openapi.yaml)
- [Hệ thống Thiết kế (`Docs/Design/DESIGN_SYSTEM.md`)](file:///E:/Decompiler/GAME/water%20sort/com.water.sort.puzzle.game.color.magic.free/CONVERT/Docs/Design/DESIGN_SYSTEM.md)
- [Tiến độ Dự án (`UPDATETODOS.md`)](file:///E:/Decompiler/GAME/water%20sort/com.water.sort.puzzle.game.color.magic.free/CONVERT/UPDATETODOS.md)
- [Hạng mục Cần Bổ sung Production (`Tasksrequiring.md`)](file:///E:/Decompiler/GAME/water%20sort/com.water.sort.puzzle.game.color.magic.free/CONVERT/Tasksrequiring.md)
