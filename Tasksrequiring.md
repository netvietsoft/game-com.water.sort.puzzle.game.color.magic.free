# Tasksrequiring.md — DANH MỤC THÔNG SỐ CẦN CHỦ TỊCH / USER BỔ SUNG KHI LÊN PRODUCTION

> [!IMPORTANT]
> Toàn bộ các khóa, định danh, cổng thanh toán và cấu hình dưới đây đã được đội ngũ Agent **thay thế bằng giá trị Test/Demo an toàn chuẩn NextAI** để hệ thống chạy độc lập 100% ngay lập tức. Khi phát hành chính thức lên Google Play Store / Production Server, Chủ tịch Tony chỉ cần cập nhật các giá trị thực tế vào bảng dưới đây hoặc qua giao diện Web CMS (`/cms`).

---

## 1. Định danh Ứng dụng & Chứng chỉ Ký (App Identity & Signing)

| Hạng mục | Giá trị Demo/Test Hiện tại (Trong `CONVERT/`) | Vị trí File Cấu hình | Giá trị Production Cần Bổ sung |
| :--- | :--- | :--- | :--- |
| **Package Name (Application ID)** | `com.nextai.global.watersort` | `apps/android/app/build.gradle.kts` | Điền Package Name chính thức trên Google Play Console |
| **App ID nội bộ (`nextai.app.id`)** | `NEXTAI_WS_2026_001` | `Backend/src/seedData.ts` | Mã App ID trên hệ thống quản trị NextAI Global |
| **Keystore Phát hành (`.jks`)** | Debug Keystore mặc định của Android SDK | `apps/android/app/build.gradle.kts` | Đường dẫn file `.jks`, `storePassword`, `keyAlias`, `keyPassword` |

---

## 2. Khóa Quảng cáo (Ad Mediation & AdMob Keys)

Hiện tại toàn bộ ứng dụng đang sử dụng **Google AdMob Official Test Keys** theo đúng yêu cầu số 4 trong `Task.txt`:

| Loại Quảng cáo | Giá trị Test Hiện tại | Vị trí Cấu hình | Giá trị Production Cần Bổ sung |
| :--- | :--- | :--- | :--- |
| **AdMob Application ID** | `ca-app-pub-3940256099942544~3347511713` | `apps/android/app/src/main/AndroidManifest.xml` | Mã AdMob App ID thật của NextAI |
| **Banner Ad Unit ID** | `ca-app-pub-3940256099942544/6300978111` | `Backend/src/seedData.ts` & `NextAiConfig.kt` | Mã Banner Ad Unit thật |
| **Interstitial Ad Unit ID** | `ca-app-pub-3940256099942544/1033173712` | `Backend/src/seedData.ts` & `NextAiConfig.kt` | Mã Interstitial Ad Unit thật |
| **Rewarded Video Ad Unit ID** | `ca-app-pub-3940256099942544/5224354917` | `Backend/src/seedData.ts` & `NextAiConfig.kt` | Mã Rewarded Video Ad Unit thật |
| **AppLovin MAX SDK Key** | `NEXTAI_TEST_MAX_SDK_KEY_DEMO_000000` | `Backend/src/seedData.ts` | Khóa SDK AppLovin MAX thật (nếu dùng Mediation) |
| **Amazon APS App ID / Slot ID** | `00000000-0000-4000-8000-nextaidemo01` | `Backend/src/seedData.ts` | Khóa Amazon Publisher Services thật (nếu dùng) |

---

## 3. Khóa Thanh toán Trong Ứng dụng (Google Play Billing & 13 Gói IAP)

| Mã SKU Chuẩn NextAI | Tên Gói | Loại Gói | Giá Demo (USD) | Phần thưởng Trong Game | Cần Bổ sung Khi Lên Store |
| :--- | :--- | :---: | :---: | :--- | :--- |
| `com.nextai.global.watersort.pack1` | Remove Ads Forever (No Ads) | `NON_CONSUMABLE` | `$5.99` | Gỡ quảng cáo vĩnh viễn | Tạo In-App Product tương ứng trên Play Console |
| `com.nextai.global.watersort.pack2` | Coin Pack XS / Starter Mini | `CONSUMABLE` | `$0.99` | `500` Xu + `1` Undo | Tạo In-App Product & cập nhật giá theo khu vực |
| `com.nextai.global.watersort.pack3` | Coin & Prop Pack M | `CONSUMABLE` | `$4.99` | `3,000` Xu + `5` Undo + `2` Bình | Tạo In-App Product & cập nhật giá theo khu vực |
| `com.nextai.global.watersort.pack4` | VIP No-Ads + Booster Bundle | `NON_CONSUMABLE` | `$9.99` | No-Ads + `5,000` Xu + `10` Undo + `5` Bình | Tạo In-App Product & cập nhật giá theo khu vực |
| `com.nextai.global.watersort.pack5` | Mega Coin Chest | `CONSUMABLE` | `$19.99` | `15,000` Xu + `20` Undo + `10` Bình | Tạo In-App Product & cập nhật giá theo khu vực |
| `com.nextai.global.watersort.pack6` | Royal Treasury Pack | `CONSUMABLE` | `$39.99` | `36,000` Xu + `50` Undo + `20` Bình | Tạo In-App Product & cập nhật giá theo khu vực |
| `com.nextai.global.watersort.pack7` | Ultimate Whale Bundle A | `CONSUMABLE` | `$79.99` | `90,000` Xu + `120` Undo + `50` Bình | Tạo In-App Product & cập nhật giá theo khu vực |
| `com.nextai.global.watersort.pack8` | Starter Bundle S | `CONSUMABLE` | `$1.99` | `1,200` Xu + `2` Undo + `1` Bình | Tạo In-App Product & cập nhật giá theo khu vực |
| `com.nextai.global.watersort.pack9` | Special Offer Pack | `CONSUMABLE` | `$4.99` | `3,500` Xu + `5` Undo + `3` Bình | Tạo In-App Product & cập nhật giá theo khu vực |
| `com.nextai.global.watersort.pack10` | Super Value Bundle | `CONSUMABLE` | `$12.99` | `8,000` Xu + `12` Undo + `6` Bình | Tạo In-App Product & cập nhật giá theo khu vực |
| `com.nextai.global.watersort.pack11` | Master Sort Bundle | `CONSUMABLE` | `$29.99` | `25,000` Xu + `35` Undo + `15` Bình | Tạo In-App Product & cập nhật giá theo khu vực |
| `com.nextai.global.watersort.pack12` | Legend Chest Pack | `CONSUMABLE` | `$49.99` | `50,000` Xu + `70` Undo + `30` Bình | Tạo In-App Product & cập nhật giá theo khu vực |
| `com.nextai.global.watersort.pack13` | Ultimate Whale Bundle B | `CONSUMABLE` | `$79.99` | `100,000` Xu + `150` Undo + `60` Bình | Tạo In-App Product & cập nhật giá theo khu vực |
| **Google Play RSA-2048 Public Key** | `NEXTAI_DEMO_PLAY_BILLING_PUBLIC_KEY` | `CONFIG` | — | Xác thực chữ ký hóa đơn IAP | Thay bằng khóa Base64 RSA từ Google Play Console -> Monetization Setup |

---

## 4. Dịch vụ Đám mây, Firebase, MMP & Tên miền Backend Production

| Dịch vụ | Giá trị Demo Hiện tại | Cần Bổ sung Khi Lên Production |
| :--- | :--- | :--- |
| **Backend Base URL** | `http://127.0.0.1:4580/api/v1` (Web) / `http://10.0.2.2:4580/api/v1` (Android) | Tên miền HTTPS chính thức (VD: `https://api.nextai.global/watersort/v1`) |
| **Firebase Project / `google-services.json`** | `nextai-watersort-demo` (`AIzaSyDemoNextAiWaterSort000000000`) | File `google-services.json` thật từ Firebase Console của NextAI |
| **AppsFlyer / Adjust MMP Dev Key** | `NEXTAI_DEMO_MMP_DEV_KEY` | Khóa Attribution MMP thật nếu chạy chiến dịch UA |
| **Facebook App ID & Client Token** | `000000000000000` / `nextai_demo_fb_token` | Facebook App ID thật nếu bật tính năng đăng nhập/chia sẻ Facebook |
