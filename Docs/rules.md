# Docs/rules.md — QUY TẮC KỸ THUẬT & CODING STANDARDS TOÀN DỰ ÁN

## 1. Công nghệ & Phiên bản Chuẩn
- **Android Application (`apps/android/`)**:
  - Ngôn ngữ: **Kotlin `1.9.24`**
  - UI Framework: **Jetpack Compose** (`androidx.compose.ui:ui:1.6.8`, `material3:1.2.1`, `activity-compose:1.9.1`)
  - Build System: **Gradle `8.9`** + **Android Gradle Plugin `8.4.2`**
  - SDK: `minSdk = 23`, `targetSdk = 35`, `compileSdk = 36`
  - Package Name chuẩn: `com.nextai.global.watersort`
- **Backend, CMS & OLAP Server (`Backend/`)**:
  - Runtime: **Node.js `20.x`** + **TypeScript `5.x`**
  - Cổng vận hành: Tự động kiểm tra và chọn cổng trống trong dải `1000 -> 10000` (ưu tiên `4580`).
  - Database: Relational & OLAP Schema (SQLite3 + Transactional JSON Snapshot + SQL Analytical Views).
- **Web Game Portal (`apps/web/` & `games-hub/`)**:
  - Chuẩn HTML5 / CSS3 / TypeScript-ES6, không phụ thuộc framework nặng, tương thích mọi trình duyệt Desktop & Mobile.

## 2. Quy tắc Đặt tên & Làm sạch Thương hiệu (Rebranding Policy)
- **CẤM TUYỆT ĐỐI** sử dụng lại các từ khóa thương hiệu gốc: `ivy`, `ivymobile`, `joygame`, `adsurge`, `water.sort.puzzle.game.color.magic.free` trong tên package, class, hàm, biến, comment, endpoint của mã nguồn tái dựng.
- **BẮT BUỘC** sử dụng hệ tên thương hiệu mới: `next`, `nextai`, `next.ai`, `nextai.solution`, `nextai.technology`, `nextai.global`, `nextaiglobal`, `nextaitechnology`, `nextaisolution`.
- Quy ước đặt tên:
  - Biến, hàm, phương thức: `camelCase`
  - Class, Object, Interface, Composable UI: `PascalCase`
  - Hằng số: `UPPER_SNAKE_CASE`
  - Package Kotlin: `com.nextai.global.watersort.*`

## 3. Quy tắc Quảng cáo & API
- Toàn bộ khóa quảng cáo phải sử dụng **Google Official Test Ad Units**:
  - App ID: `ca-app-pub-3940256099942544~3347511713`
  - Banner: `ca-app-pub-3940256099942544/6300978111`
  - Interstitial: `ca-app-pub-3940256099942544/1033173712`
  - Rewarded Video: `ca-app-pub-3940256099942544/5224354917`
- Toàn bộ kết nối mạng của ứng dụng phải trỏ về Backend nội bộ (`/api/v1/*`). Cấm gọi về máy chủ `ivymobile.com`, `43.130.59.186` hoặc `adsurge.com`.

## 4. Quy tắc Xử lý Lỗi, Kiểm thử & Báo cáo Trung thực
- Khi gặp lỗi: BẮT BUỘC tra cứu [`PROJECT_ERROR.md`](file:///E:/Decompiler/GAME/water%20sort/com.water.sort.puzzle.game.color.magic.free/CONVERT/PROJECT_ERROR.md) trước tiên.
- Khi giải quyết xong lỗi có giá trị tái sử dụng: BẮT BUỘC cập nhật `PROJECT_ERROR.md` và chưng cất nguyên tắc vào [`ACQUIREMENTS.md`](file:///E:/Decompiler/GAME/water%20sort/com.water.sort.puzzle.game.color.magic.free/CONVERT/ACQUIREMENTS.md).
- Nếu vướng mắc quá 3–5 lần không thể tự khắc phục: Dừng vòng lặp và báo cáo `[NEED_HUMAN_INTERVENTION]`.
- **TUYỆT ĐỐI KHÔNG BÁO CÁO BỊA ĐẶT**: Mọi kết quả build, test, kết nối thiết bị thật phải kèm lệnh thực thi và log thực tế.
