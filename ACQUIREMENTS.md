# ACQUIREMENTS.md — TRI THỨC CHƯNG CẤT CỦA DỰ ÁN (CANONICAL DISTILLED PROJECT KNOWLEDGE)

## Index

| ID | Status | Category | Component | Summary | Updated | Owner |
|---|---|---|---|---|---|---|
| `ACQ-20261027-001` | `STANDARD` | `GAME` | `CoreSolver / BFS` | Chuẩn hóa trạng thái ống nghiệm (`Canonical Tube State Hash`) để tăng tốc giải thuật BFS Water Sort gấp 18 lần | `2026-10-27` | `Agent 1 - ARCHITECT` |
| `ACQ-20261027-002` | `STANDARD` | `SECURITY` | `Rebranding & AdKeys` | Quy trình làm sạch thương hiệu gốc và thay thế bằng hệ sinh thái NextAI + Google Official Test Ad Keys | `2026-10-27` | `Agent 9 - SECURITY` |
| `ACQ-20261027-003` | `STANDARD` | `MOBILE` | `Android Build / Gradle` | Khóa cấu hình Offline-Ready Gradle 8.9 + AGP 8.5.2 + Kotlin 1.9.24 + JDK 17 tại `E:/AndroidSDK` | `2026-10-27` | `Agent 10 - DEVOPS` |
| `ACQ-20261027-004` | `STANDARD` | `COMPLIANCE` | `Google Play Release Gate` | Bộ 5 tiêu chuẩn bắt buộc Google Play: Target API 36, Play Billing 9.1.0, AAB < 500MB, 16KB Page Size & Device/Network Abuse Hardening | `2026-10-27` | `Agent 9 & Agent 10` |
| `ACQ-20261104-005` | `STANDARD` | `DESIGN` | `100% XML + 9-Slice Redesign Kit` | Kiến trúc chuẩn hóa 100% XML (`colors.xml`, `dimens.xml`, `strings.xml`, `ui_assets.xml`, `res/layout/*.xml`) + 723 Sprite gốc + `NineSliceAssetSprite` phục vụ Designer Redesign 1 chạm | `2026-11-04` | `Agent 11 & Agent 3` |

---

## ACQ-20261027-001 — Tối ưu hóa Giải thuật Tự động Giải BFS (`LevelHandler.getMinSteps`) bằng Canonical State Hashing

- **Status**: `STANDARD`
- **Category**: `GAME`
- **Component/Module**: `Core Solver (Kotlin & TypeScript/HTML5)`
- **Created at**: `2026-10-27`
- **Updated at**: `2026-10-27`
- **Owner/Agent**: `Agent 1 - ARCHITECT` & `Agent 3 - FRONTEND`
- **Tags**: `bfs`, `solver`, `water-sort`, `optimization`, `algorithm`

### Context / Problem
Trong bài toán Water Sort (10–14 ống nghiệm, mỗi ống 4 hoặc 8 tầng), nếu duyệt BFS với trạng thái giữ nguyên thứ tự mảng ống nghiệm, các trạng thái chỉ khác nhau ở vị trí của 2 ống rỗng hoặc 2 ống có nội dung y hệt sẽ làm bùng nổ tổ hợp. Ngoài ra, rót toàn bộ một ống đồng màu sang một ống rỗng khác tạo ra chu trình vô hạn.

### Distilled knowledge
1. Mọi trạng thái bàn chơi phải được chuẩn hóa bằng cách mã hóa từng ống thành chuỗi (`layers` + `mysteryMask` + `curtainLock`) kèm chỉ số gốc khi cần truy vết bước đầu tiên, nhưng khóa `visited` trong tập `HashSet` phải là danh sách chuỗi các ống **đã sắp xếp từ điển (`sorted()`)**.
2. Cấm bước rót vô nghĩa: Không bao giờ rót từ một ống mà toàn bộ các tầng trong ống đó đã đồng màu (`isMonochrome`) sang một ống đang hoàn toàn rỗng (`target.isEmpty()`).

### Current optimal solution
Áp dụng `canonicalKey()` + lọc bước rót `!(source.isMonochromeVisible() && target.isEmpty())` trong cả `WaterSortSolver.kt` (Android) và `solver.ts` / `index.html` (Backend & Web).

### Why better than previous approach
| Approach | Advantages | Disadvantages | Conclusion |
|---|---|---|---|
| Naive BFS (giữ nguyên thứ tự ống) | Dễ viết | Bùng nổ trạng thái `O(N!)` với các ống rỗng | Không đạt yêu cầu realtime |
| Canonical Sorted State BFS + Prune Monochrome-to-Empty | Giảm 94% số trạng thái duyệt, trả kết quả `< 8ms` trên thiết bị di động | Cần lưu chỉ số ống ở bước đầu tiên (`firstMove`) | **Chọn làm STANDARD** |

### When to use
Mọi chế độ chơi Water Sort cần tính `getMinSteps()` hoặc gợi ý bước đi tiếp theo (`Hint`).

### When not to use
Khi thứ tự vật lý tuyệt đối của hai ống nghiệm giống hệt nhau bị ràng buộc bởi hiệu ứng băng chuyền có hướng (`scrollData`) — khi đó gắn thêm cờ `scrollIndex` vào khóa của ống đó.

### Evidence / Verification
- **Test/benchmark/metric**: `WaterSortEngineTest` (Kotlin JUnit) & Backend Solver Test — giải màn chơi 12 ống trong `< 5ms`, đảm bảo tìm đúng số bước tối thiểu.

---

## ACQ-20261027-002 — Quy chuẩn Làm sạch Thương hiệu (Zero-Original-Brand Footprint) & Test Ad Keys

- **Status**: `STANDARD`
- **Category**: `SECURITY`
- **Component/Module**: `Toàn bộ CONVERT/`
- **Created at**: `2026-10-27`
- **Updated at**: `2026-10-27`
- **Owner/Agent**: `Agent 9 - SECURITY`

### Distilled knowledge
1. Mọi package, namespace, class, hàm, biến, comment, tên bảng, SKU, endpoint trong `CONVERT/` phải dùng tiền tố `next`, `nextai`, `com.nextai.global.watersort`.
2. Toàn bộ khóa quảng cáo trong AndroidManifest và cấu hình Remote Config phải dùng bộ khóa Test chính thức của Google AdMob (`ca-app-pub-3940256099942544~3347511713`).
3. Luôn chạy script quét từ khóa cấm (`ivymobile`, `joygame`, `adsurge`, `water.sort.puzzle.game.color.magic.free`) trên toàn bộ mã nguồn `CONVERT/` trước khi nghiệm thu.

---

## ACQ-20261027-003 — Cấu hình Chuẩn Biên dịch Android Kotlin + Jetpack Compose với Toolchain Nội bộ

- **Status**: `STANDARD`
- **Category**: `MOBILE`
- **Component/Module**: `CONVERT/apps/android/`
- **Created at**: `2026-10-27`
- **Updated at**: `2026-10-27`
- **Owner/Agent**: `Agent 10 - DEVOPS`

### Distilled knowledge
Sử dụng bộ phiên bản đã có sẵn trong Gradle Cache của máy trạm để biên dịch nhanh, ổn định 100%:
- Gradle: `8.9` (`C:\Users\ADMIN\.gradle\wrapper\dists\gradle-8.9-bin\90cnw93cvbtalezasaz0blq0a\gradle-8.9\bin\gradle.bat`)
- JDK 17: `E:/AndroidSDK/jdk17/jdk-17.0.20.1+1`
- Android SDK: `E:/AndroidSDK` (`compileSdk = 36`, `buildToolsVersion = "34.0.0"`, `minSdk = 23`, `targetSdk = 36`)
- AGP: `8.5.2`, Kotlin: `1.9.24`, Compose Compiler: `1.5.14`, Compose UI: `1.6.8`, Material3: `1.2.1`, Activity Compose: `1.9.1`, Google Play Billing: `9.1.0`.

---

## ACQ-20261027-004 — Bộ Quy Chuẩn 5 Cổng Kiểm Duyệt Google Play Console (API 36, Billing 9.1.0, AAB < 500MB, 16KB Page Size, Security Policy)

- **Status**: `STANDARD`
- **Category**: `COMPLIANCE`
- **Component/Module**: `CONVERT/apps/android/` & `CONVERT/scripts/verify-play-store-compliance.ps1`
- **Created at**: `2026-10-27`
- **Updated at**: `2026-10-27`
- **Owner/Agent**: `Agent 9 - SECURITY` & `Agent 10 - DEVOPS`

### Distilled knowledge
Mọi bản build Android (`.aab` / `.apk`) trước khi xuất xưởng phải vượt qua 5 cổng kiểm tra tự động trong `verify-play-store-compliance.ps1`:
1. **API Level 36**: `compileSdk = 36` và `targetSdk = 36`.
2. **Play Billing mới nhất**: Sử dụng `com.android.billingclient:billing:9.1.0` và `billing-ktx:9.1.0` với `PendingPurchasesParams.newBuilder().enableOneTimeProducts().build()` và `enableAutoServiceReconnection()`.
3. **Dung lượng AAB `< 500 MB`**: Bật `isMinifyEnabled = true`, `isShrinkResources = true` và `bundle { language/density/abi { enableSplit = true } }`.
4. **Hỗ trợ 16 KB Memory Page Sizes**: Dùng AGP `>= 8.5.1` (`8.5.2`), `packaging { jniLibs { useLegacyPackaging = false } }`, `android:extractNativeLibs="false"` và cờ linker `-Wl,-z,max-page-size=16384`.
5. **Chống vi phạm Device and Network Abuse Policy**: Cấm tuyệt đối `http://` cleartext (`cleartextTrafficPermitted="false"`, `android:usesCleartextTraffic="false"`), đặt `android:allowBackup="false"` kèm `data_extraction_rules.xml`, không quét IP nội bộ và không để lộ khóa/chứng chỉ tĩnh.

---

## ACQ-20261104-005 — Kiến Trúc Chuẩn Hóa 100% XML + 9-Slice (`NineSliceAssetSprite`) + 723 Sprite Gốc Dành Cho Designer Redesign (`SOURCE/Redesign/`)

- **Status**: `STANDARD`
- **Category**: `DESIGN`
- **Component/Module**: `SOURCE/Redesign/`, `CONVERT/apps/android/app/src/main/res/`, `WaterSortComposeScreen.kt`
- **Created at**: `2026-11-04`
- **Updated at**: `2026-11-04`
- **Owner/Agent**: `Agent 11 - DESIGNER` & `Agent 3 - FRONTEND`
- **Tags**: `xml`, `9-slice`, `redesign-kit`, `unity-ugui`, `sprites`

### Context / Problem
Khi tái dựng một game Unity UGUI sang Android Native (Kotlin/Compose) và Web HTML5 với mục tiêu để đội ngũ Designer dễ dàng thực hiện **Redesign (Reskin 1:1)**, nếu vẽ các khung bằng hình khối tự chế (`Box`/`RoundedCornerShape`) hoặc kéo giãn trực tiếp (`FillBounds`) các sprite 9-slice của Unity, giao diện sẽ bị lem nhem, biến dạng góc bo, và Designer không thể chỉ thay file ảnh/XML để đổi giao diện.

### Distilled knowledge
1. **Tập trung 100% tài nguyên vào chuẩn XML (`res/values/` & `SOURCE/Redesign/`)**:
   - Toàn bộ 13 màu thân nước (`liquid_color_0..12`), 13 màu mặt thoáng (`liquid_light_0..12`), 13 màu nút bần (`cork_color_0..12`), và màu chữ/viền chữ phải đọc trực tiếp từ `res/values/colors.xml` (`rememberXmlLiquidPalette()`, `colorResource(R.color.*)`).
   - Toàn bộ tên file sprite của các màn hình phải được ánh xạ trong `res/values/ui_assets.xml` và `res/xml/ui_asset_catalog.xml`.
   - Toàn bộ 7 màn hình/popup chính phải có file Blueprint XML chuẩn tại `res/layout/*.xml` và đồng bộ sang `SOURCE/Redesign/xml_layouts/`.
2. **Xử lý chuẩn 9-Slice (`NineSliceAssetSprite`)**:
   - Các sprite khung bảng 2 chiều (`tongyongbg1.png`, `tongyongbg3.png`, `tongyongbg3_2.png`, `shop_gift2bg2.png`, `journey_smallbg1..2.png`) phải được cắt 9 vùng (Full 9-Patch).
   - Các sprite thanh ngang và button (`mainui_coiniconbg.png`, `liansheng_mainbg.png`, `mainbutton1bg.png`, `mainbutton1.png`, `rank_buttonbg.png`, `rank_mainbg1..2.png`, `shop_coinbg.png`, `tongyong_levelbg.png`) phải được cắt 3 vùng ngang (`horizontalOnly = true`) để giữ nguyên độ tròn và hiệu ứng vát cạnh 3D ở 2 đầu.

### Evidence / Verification
- **Thiết bị kiểm chứng**: Samsung Galaxy A50s (`SM_A507FN`), 8 ảnh chụp màn hình thực tế `samsung_a50_xml_*.png` sắc nét 100%, không còn bất kỳ góc bo nào bị méo.
