# PROJECT_MEMORY.md — BỘ NHỚ VẬN HÀNH HIỆN HÀNH CỦA DỰ ÁN (CANONICAL OPERATIONAL MEMORY)

- **Tên dự án đích**: NextAI Water Sort Magic Suite (`com.nextai.global.watersort`)
- **Đầu vào gốc**: `SOURCE/` (`com.water.sort.puzzle.game.color.magic.free` v1.2.2)
- **Trạng thái hiện hành**: `RELEASE_READY (19/19 Tasks Completed, 6/6 Adversarial Gates Passed, 5/5 Google Play Store Compliance Gates Passed)`
- **Cập nhật lần cuối**: `2026-11-04T18:35:00+07:00`

---

## 1. Kiến trúc Hệ thống tại `CONVERT/`

1. **`CONVERT/apps/android/` (Android Native Kotlin + Jetpack Compose + 100% XML & 723 Original Sprites)**:
   - **Toolchain**: Gradle `8.9`, AGP `8.5.2`, Kotlin `1.9.24`, Compose UI `1.6.8`, JDK 17 (`E:/AndroidSDK/jdk17/jdk-17.0.20.1+1`), Android SDK (`E:/AndroidSDK`).
   - **Cấu hình Google Play Store**:
     - `compileSdk = 36`, `targetSdk = 36`, `minSdk = 23`
     - Google Play Billing Library `v9.1.0` (`com.android.billingclient:billing-ktx:9.1.0`) trong [PlayBillingManager.kt](file:///E:/Decompiler/GAME/water%20sort/com.water.sort.puzzle.game.color.magic.free/CONVERT/apps/android/app/src/main/java/com/nextai/global/watersort/billing/PlayBillingManager.kt)
     - Dung lượng `app-release.aab`: `73.41 MB` (`< 500 MB`, đã bao gồm đầy đủ 723 sprite gốc + R8 minify & resource shrinking)
     - Hỗ trợ **16 KB Memory Page Sizes**: `useLegacyPackaging = false`, `android:extractNativeLibs="false"`, `-Wl,-z,max-page-size=16384`
     - Tuân thủ **Device & Network Abuse Policy**: `usesCleartextTraffic="false"`, `cleartextTrafficPermitted="false"`, `allowBackup="false"`, `data_extraction_rules.xml`, `backup_rules.xml`
   - **Kiến trúc UI 100% Chuẩn XML + 9-Slice + 723 Sprite Gốc**:
     - Toàn bộ 723 file `.png` gốc trích xuất từ Unity (`35.53 MB`) nằm tại `app/src/main/assets/original/sprites/` và `app/src/main/assets/original/textures/`.
     - `NineSliceAssetSprite` trong [WaterSortComposeScreen.kt](file:///E:/Decompiler/GAME/water%20sort/com.water.sort.puzzle.game.color.magic.free/CONVERT/apps/android/app/src/main/java/com/nextai/global/watersort/ui/WaterSortComposeScreen.kt) cắt 9-patch / 3-slice cho toàn bộ khung bảng, thanh ngang và nút bấm (`tongyongbg1.png`, `tongyongbg3.png`, `tongyongbg3_2.png`, `shop_gift2bg2.png`, `shop_coinbg.png`, `rank_buttonbg.png`, `rank_mainbg1..2.png`, `liansheng_mainbg.png`, `mainbutton1bg.png`, `mainbutton1.png`, `tongyong_levelbg.png`).
     - `rememberXmlLiquidPalette()` đọc trực tiếp 13 màu thân nước (`liquid_color_0..12`) và 13 màu mặt thoáng (`liquid_light_0..12`) từ `res/values/colors.xml`.

2. **`SOURCE/Redesign/` (Bộ Kit Chuẩn Hóa 100% Dành Cho Designer Redesign)**:
   - [DESIGNER_GUIDE.md](file:///E:/Decompiler/GAME/water%20sort/com.water.sort.puzzle.game.color.magic.free/SOURCE/Redesign/DESIGNER_GUIDE.md): Tài liệu hướng dẫn 3 bước đổi màu XML, thay ảnh PNG và bảng thông số 9-slice.
   - [colors.xml](file:///E:/Decompiler/GAME/water%20sort/com.water.sort.puzzle.game.color.magic.free/SOURCE/Redesign/colors.xml): Bảng màu chuẩn đồng bộ 1:1 với `app/src/main/res/values/colors.xml`.
   - [dimens.xml](file:///E:/Decompiler/GAME/water%20sort/com.water.sort.puzzle.game.color.magic.free/SOURCE/Redesign/dimens.xml): Kích thước chuẩn đồng bộ 1:1 với `app/src/main/res/values/dimens.xml`.
   - [strings.xml](file:///E:/Decompiler/GAME/water%20sort/com.water.sort.puzzle.game.color.magic.free/SOURCE/Redesign/strings.xml): Chuỗi hiển thị đồng bộ 1:1 với `app/src/main/res/values/strings.xml`.
   - [ui_assets.xml](file:///E:/Decompiler/GAME/water%20sort/com.water.sort.puzzle.game.color.magic.free/SOURCE/Redesign/ui_assets.xml) & [ui_asset_catalog.xml](file:///E:/Decompiler/GAME/water%20sort/com.water.sort.puzzle.game.color.magic.free/SOURCE/Redesign/ui_asset_catalog.xml): Ánh xạ tên file sprite và sơ đồ phân cấp khớp `CONVERT/extracted_unity/ui_hierarchy.txt`.
   - [xml_layouts/](file:///E:/Decompiler/GAME/water%20sort/com.water.sort.puzzle.game.color.magic.free/SOURCE/Redesign/xml_layouts): 7 file XML Layout Blueprint (`activity_main_hub.xml`, `view_tab_shop.xml`, `view_tab_rank.xml`, `view_tab_journey.xml`, `view_tab_card.xml`, `fragment_gameplay_water_sort.xml`, `dialog_settings_popup.xml`).

3. **`CONVERT/apps/web/` & `CONVERT/Backend/`**:
   - `CONVERT/apps/web/`: Cổng Web Game HTML5 đồng bộ toàn bộ 723 sprite gốc tại `assets/original/sprites/`, bảng màu `--liquid-color-0..12` và giao diện 5 tab (`Shop`, `Rank`, `Home`, `Journey`, `Card`).
   - `CONVERT/Backend/`: Node.js + TypeScript (`localhost:4580`), cung cấp 11 nhóm REST API, Web CMS (`/cms`), Web Game Portal (`/play`), và SQLite/OLAP Engine.

---

## 2. Trạng thái Kiểm định Thực tế (Real Device Verification)

- **Thiết bị vật lý**: Samsung Galaxy A50s (`SM_A507FN` — `192.168.1.13:40857` / `adb-R58MA581ZZA-n4XnSK._adb-tls-connect._tcp`)
- **Activity chính**: `com.nextai.global.watersort/.MainActivity`
- **8 Ảnh chụp màn hình nghiệm thu thực tế**:
  - `samsung_a50_xml_home.png` (`Bg_Home`)
  - `samsung_a50_xml_settings.png` (`SettingUI`)
  - `samsung_a50_xml_shop.png` (`Bg_Shop`)
  - `samsung_a50_xml_rank.png` (`Bg_Rank`)
  - `samsung_a50_xml_journey.png` (`Bg_Journey`)
  - `samsung_a50_xml_card.png` (`Bg_Card` 3x3 Theme Sets)
  - `samsung_a50_xml_card_detail.png` (`CardThemeUI` 3x3 Collectible Cards)
  - `samsung_a50_xml_gameplay.png` (`GameUI`)
