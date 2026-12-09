# Docs/Changelog/CHANGELOG.md — Lịch sử Thay đổi Sản phẩm

## [2.1.2] — 2026-10-27
### Added
- Khởi tạo toàn bộ cấu trúc chuẩn **Development Workspace Standard V2.1.2** tại `CONVERT/`.
- Xây dựng ứng dụng Android **NextAI Water Sort Magic (`com.nextai.global.watersort`)** bằng **Kotlin + Jetpack Compose** với đầy đủ 10 chế độ chơi, 13 màu chất lỏng chuẩn + Colorblind Overlay, và thuật toán giải tự động **BFS Solver (`getMinSteps`)**.
- Xây dựng **Backend + Web CMS + Relational & OLAP Engine** tại `CONVERT/Backend/` bằng **TypeScript + Node.js** chạy trên cổng động (`1000 -> 10000`), nạp 100% dữ liệu mẫu (34 thí nghiệm A/B, 13 gói IAP, 10 chế độ chơi, hồ sơ người chơi, bảng xếp hạng Bot AI).
- Thiết lập thư mục tổng hợp game `CONVERT/games-hub/` và cổng **Web Game HTML5 tổng hợp** tại `CONVERT/apps/web/`.

### Security
- Loại bỏ 100% thương hiệu gốc (`ivy`, `joygame`, `adsurge`, `water.sort.puzzle.game.color.magic.free`), khóa AES-256-CBC suy diễn từ chứng chỉ ký APK, IP HTTP cleartext `43.130.59.186:8888`, và thư viện debug `Tayx.Graphy.dll`.
- Thay thế toàn bộ khóa quảng cáo bằng **Google Official Test Ad Keys**.
