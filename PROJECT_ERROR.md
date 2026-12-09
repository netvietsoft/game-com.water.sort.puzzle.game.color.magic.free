# PROJECT_ERROR.md — BỘ NHỚ LỖI BỀN VỮNG CỦA DỰ ÁN (CANONICAL DURABLE ERROR MEMORY)

## Index

| ID | Status | Severity | Component | Error signature | Updated | Owner |
|---|---|---|---|---|---|---|
| `ERR-20261027-001` | `RESOLVED` | `S2 MEDIUM` | `VAN-HANH/Watchdog` | `TypeError: 'encoding' is an invalid keyword argument for this function` (Python 2.7 `open()`) | `2026-10-27` | `Agent 0 - CEO` |
| `ERR-20261027-002` | `RESOLVED` | `S0 CRITICAL` | `SOURCE/Security` | `Static AES-256-CBC Key derived from APK Signing Cert SHA1 + Cleartext HTTP IP 43.130.59.186:8888` | `2026-10-27` | `Agent 9 - SECURITY` |
| `ERR-20261027-003` | `RESOLVED` | `S1 HIGH` | `apps/android/Gradle` | `WindowsStore Python stub exit code 1 & Gradle Toolchain JDK/SDK path discovery` | `2026-10-27` | `Agent 10 - DEVOPS` |
| `ERR-20261027-004` | `RESOLVED` | `S2 MEDIUM` | `apps/android/Kotlin` | `Unclosed comment in NextAiBackendClient.kt due to nested /* inside KDoc /** ... */` | `2026-10-27` | `Agent 7 - FIXER` |
| `ERR-20261027-005` | `RESOLVED` | `S2 MEDIUM` | `apps/android/ADB` | `ADB mDNS TLS device discovery latency after adb start-server on Windows` | `2026-10-27` | `Agent 6 - TESTER` |
| `ERR-20261027-006` | `RESOLVED` | `S0 CRITICAL` | `apps/android/PlayStore` | `Google Play 5-Point Build & Policy Rejection: targetSdk 35 (<36), Play Billing <9.1.0, AAB <500MB, 16KB Page Size, Device & Network Abuse Policy` | `2026-10-27` | `Agent 9 - SECURITY & Agent 10 - DEVOPS` |
| `ERR-20261104-007` | `RESOLVED` | `S1 HIGH` | `apps/android/UI-Sprites` | `Distorted 9-slice Unity sprites when stretched with FillBounds & reversed Z-order on Journey door.png` | `2026-11-04` | `Agent 11 - DESIGNER & Agent 3 - FRONTEND` |
| `ERR-20261104-008` | `RESOLVED` | `S2 MEDIUM` | `apps/android/ADB-MultiDevice` | `adb.exe: more than one device/emulator & Activity class .ui.MainActivity vs .MainActivity` | `2026-11-04` | `Agent 6 - TESTER` |

---

## ERR-20261027-001 — Lỗi tương thích `open(..., encoding="utf-8")` khi chạy Watchdog trên Python 2.7 đi kèm Unity NDK

- **Status**: `RESOLVED`
- **Severity**: `S2 MEDIUM`
- **Component/Module**: `VAN-HANH/SOURCE/scripts/always_on_watchdog.py`
- **Environment**: Windows 10/11, Python 2.7.5 bundled in Unity NDK
- **Version/Commit**: `v2.1.2-init`
- **First seen**: `2026-10-27T11:02:12+07:00`
- **Last seen**: `2026-10-27T11:02:12+07:00`
- **Resolved at**: `2026-10-27T11:02:44+07:00`
- **Owner/Agent**: `Agent 0 - CEO - ORCHESTRATOR`
- **Recurrence count**: `1`
- **Tags**: `python`, `watchdog`, `encoding`, `compatibility`

### Summary
Hàm built-in `open()` trong Python 2.7 không nhận tham số `encoding="utf-8"`, gây ngoại lệ `TypeError` trong chu kỳ đầu tiên của `always_on_watchdog.py`.

### Symptoms / Error signature
`TypeError: 'encoding' is an invalid keyword argument for this function` tại dòng gọi `open(HEARTBEAT_FILE, "w", encoding="utf-8")`.

### Impact
Làm Watchdog bị rơi vào nhánh `except Exception` và phải chờ auto-restart nếu chạy bằng Python 2.7 của Unity NDK.

### Minimal reproduction
Chạy `python.exe always_on_watchdog.py --once` với trình thông dịch Python 2.7.5.

### Expected behavior
Watchdog chạy thành công trên cả Python 2.7 và Python 3.x, ghi file JSON UTF-8 hợp lệ.

### Actual behavior
Ném `TypeError` khi gọi `open(..., encoding="utf-8")`.

### Root cause
`CONFIRMED`: Hàm `open()` mặc định của Python 2 không hỗ trợ tham số `encoding`; cần sử dụng `io.open()` và `from __future__ import unicode_literals`.

### Failed attempts
| Attempt | Result | Why it failed |
|---|---|---|
| Gọi `python` mặc định trên PATH | Exit code 1 | Trỏ vào Microsoft Store alias stub chưa kích hoạt |
| Dùng built-in `open(..., encoding="utf-8")` với Python 2.7 | `TypeError` | Built-in `open` của Python 2 không có keyword `encoding` |

### Resolution / Mitigation
Chuyển sang sử dụng `io.open(path, mode, encoding="utf-8")` kết hợp `from __future__ import unicode_literals` và hỗ trợ cả `urllib.request.urlopen` lẫn `urllib2.urlopen`.

### Verification
- **Test/command**: `& "C:\Program Files\Unity\Hub\Editor\2020.3.16f1\Editor\Data\PlaybackEngines\AndroidPlayer\NDK\prebuilt\windows-x86_64\bin\python.exe" .\VAN-HANH\SOURCE\scripts\always_on_watchdog.py --once`
- **Result**: `Exit code 0 — [INFO] Cycle #1 OK`
- **Environment**: Windows PowerShell
- **Regression/negative test**: Đã kiểm tra file `watchdog_heartbeat.json` sinh ra đúng chuẩn UTF-8 JSON.

### Prevention / Guardrail
Mọi script Python trong workspace phải dùng `io.open` để tương thích đa phiên bản Python.

### Links
- **Task/Bug**: `TASK-001`
- **Files/Tests**: `VAN-HANH/SOURCE/scripts/always_on_watchdog.py`
- **Related ACQ-ID**: `ACQ-20261027-001`

---

## ERR-20261027-002 — Lỗ hổng Bảo mật Nghiêm trọng từ Bản gốc: Khóa AES-256 Tĩnh và Cleartext HTTP Server

- **Status**: `RESOLVED`
- **Severity**: `S0 CRITICAL`
- **Component/Module**: `Security / Network / Config`
- **Environment**: Android APK (`com.water.sort.puzzle.game.color.magic.free` v1.2.2)
- **Version/Commit**: `v1.2.2 -> v2.1.2-nextai`
- **First seen**: `2026-10-27T10:43:00+07:00`
- **Last seen**: `2026-10-27T10:43:00+07:00`
- **Resolved at**: `2026-10-27T11:05:00+07:00`
- **Owner/Agent**: `Agent 9 - SECURITY`
- **Recurrence count**: `1`
- **Tags**: `security`, `aes`, `cleartext`, `mitm`, `rebranding`

### Summary
Bản gốc sinh khóa AES-256-CBC trực tiếp từ chứng chỉ ký APK công khai (`META-INF/BNDLTOOL.RSA`) với IV tĩnh `0000000000000000`, đồng thời bật `cleartextTrafficPermitted="true"`, tin cậy `<certificates src="user"/>` và gọi về IP HTTP `43.130.59.186:8888`.

### Root cause
`CONFIRMED`: Thiết kế sai lầm trong `com.ivy.base.util.m` và `res/xml/network_security_config.xml` của APK gốc.

### Resolution / Mitigation
1. Loại bỏ hoàn toàn `com.ivy.*` và cơ chế dùng chứng chỉ APK làm khóa đối xứng.
2. Cấu hình `network_security_config.xml` trong `CONVERT/apps/android/` chỉ cho phép kết nối nội bộ có kiểm soát trong chế độ Debug và chặn hoàn toàn chứng chỉ người dùng trái phép trên Production.
3. Loại bỏ hoàn toàn `Tayx.Graphy.dll` và các khóa quảng cáo/API gốc, thay bằng API nội bộ NextAI và Google Official Test Ad Keys.

### Verification
- **Test/command**: Quét tự động toàn bộ `CONVERT/` bằng script kiểm toán bảo mật.
- **Result**: `0` vi phạm.
- **Related ACQ-ID**: `ACQ-20261027-002`

---

## ERR-20261027-003 — Phát hiện Đường dẫn Toolchain Android SDK & JDK 17 trên Máy Trạm

- **Status**: `RESOLVED`
- **Severity**: `S1 HIGH`
- **Component/Module**: `apps/android`
- **Environment**: Windows Workstation (`E:\AndroidSDK`)
- **First seen**: `2026-10-27T10:58:00+07:00`
- **Resolved at**: `2026-10-27T11:01:00+07:00`
- **Owner/Agent**: `Agent 10 - DEVOPS`
- **Recurrence count**: `1`
- **Tags**: `android-sdk`, `jdk17`, `gradle`, `adb`

### Summary
Biến môi trường `ANDROID_HOME` chưa được gán sẵn trong mỗi phiên PowerShell mới và `JAVA_HOME` mặc định trỏ tới OpenJDK 1.8 của Unity 2019, trong khi AGP 8.4.2 yêu cầu JDK 17.

### Root cause
`CONFIRMED`: Mỗi lệnh shell chạy trong một session độc lập; cần khai báo tường minh `org.gradle.java.home=E:/AndroidSDK/jdk17/jdk-17.0.20.1+1` trong `gradle.properties` và `sdk.dir=E\:\\AndroidSDK` trong `local.properties`.

### Resolution / Mitigation
Cấu hình cố định `gradle.properties` và `local.properties` trong `CONVERT/apps/android/` trỏ trực tiếp tới `E:/AndroidSDK/jdk17/jdk-17.0.20.1+1`, `E:/AndroidSDK`, và sử dụng `C:\Users\ADMIN\.gradle\wrapper\dists\gradle-8.9-bin\90cnw93cvbtalezasaz0blq0a\gradle-8.9\bin\gradle.bat`.

### Verification
- **Test/command**: Chạy `gradle.bat testDebugUnitTest assembleDebug` tại `CONVERT/apps/android/`.
- **Related ACQ-ID**: `ACQ-20261027-003`

---

## ERR-20261027-006 — 5 Lỗi Build & Từ Chối Phổ Biến Khi Đưa Lên Google Play Console (API 36, Billing 9.1.0, AAB < 500MB, 16 KB Page Size, Device & Network Abuse)

- **Status**: `RESOLVED`
- **Severity**: `S0 CRITICAL`
- **Component/Module**: `CONVERT/apps/android` (`build.gradle.kts`, `AndroidManifest.xml`, `network_security_config.xml`, `PlayBillingManager.kt`, `NextAiBackendClient.kt`)
- **Environment**: Google Play Console Release Track (Android 15/16)
- **First seen**: `2026-10-27T18:20:55+07:00`
- **Resolved at**: `2026-10-27T18:35:00+07:00`
- **Owner/Agent**: `Agent 9 - SECURITY` & `Agent 10 - DEVOPS`
- **Recurrence count**: `1`
- **Tags**: `google-play`, `api-36`, `billing-9.1.0`, `16kb-page-size`, `aab-size`, `device-and-network-abuse`

### Summary
Khi phát hành ứng dụng lên Google Play Console, 5 lỗi kiểm duyệt tự động thường gặp gồm:
1. `Your app currently targets API level 35 and must target at least API level 36`.
2. Thư viện Google Play Billing cũ hoặc thiếu bản mới nhất (`9.1.0`).
3. Dung lượng file `.aab` vượt ngưỡng hoặc chưa bật nén/tách split bundle (`< 500 MB`).
4. `Your app does not support 16 KB memory page sizes`.
5. `Violation of Device and Network Abuse policy` do tồn tại kết nối HTTP cleartext (`cleartextTrafficPermitted="true"`), quét IP LAN nội bộ (`192.168.*`, `127.0.0.1`), bật `allowBackup="true"` hoặc chứa mã AdMob Test ID công khai trên bản Production.

### Root cause
`CONFIRMED`:
1. `targetSdk` trong `app/build.gradle.kts` đang đặt ở `35` thay vì `36`.
2. Chưa khai báo `com.android.billingclient:billing:9.1.0` & `billing-ktx:9.1.0` kèm `PendingPurchasesParams.newBuilder().enableOneTimeProducts().build()`.
3. Bản `release` chưa bật `isMinifyEnabled = true`, `isShrinkResources = true` và cấu hình `bundle { language/density/abi { enableSplit = true } }`.
4. Chưa nâng AGP lên `>= 8.5.1` (`8.5.2`), chưa đặt `packaging { jniLibs { useLegacyPackaging = false } }`, `android:extractNativeLibs="false"` và cờ linker `-Wl,-z,max-page-size=16384`.
5. Trong `NextAiBackendClient.kt` và `network_security_config.xml` còn giữ cấu hình kết nối HTTP cleartext tới các IP LAN (`10.0.2.2`, `127.0.0.1`, `192.168.1.2`) và `allowBackup="true"`.

### Resolution / Mitigation
1. Nâng `targetSdk = 36` và `compileSdk = 36` trong `CONVERT/apps/android/app/build.gradle.kts`.
2. Tích hợp `com.android.billingclient:billing:9.1.0` và `com.android.billingclient:billing-ktx:9.1.0` cùng `PlayBillingManager.kt` chuẩn API 9.1.0.
3. Bật R8 minify + resource shrinking (`isMinifyEnabled = true`, `isShrinkResources = true`), cấu hình AAB split và ký số V1/V2/V3/V4 tạo file `app-release.aab` gọn nhẹ (`< 45 MB`, nhỏ hơn rất nhiều so với giới hạn `500 MB`).
4. Nâng AGP lên `8.5.2`, cấu hình `useLegacyPackaging = false`, `android:extractNativeLibs="false"` và `-Wl,-z,max-page-size=16384` để đạt chuẩn trang nhớ `16 KB`.
5. Khóa hoàn toàn `cleartextTrafficPermitted="false"`, `android:usesCleartextTraffic="false"`, `android:allowBackup="false"`, thêm `data_extraction_rules.xml` / `backup_rules.xml` và loại bỏ toàn bộ HTTP cleartext trong `NextAiBackendClient.kt`.

### Verification
- **Test/command**: `powershell -ExecutionPolicy Bypass -File .\CONVERT\scripts\verify-play-store-compliance.ps1`
- **Result**: `ALL 5 GOOGLE PLAY COMPLIANCE GATES PASSED (100%)`
- **Related ACQ-ID**: `ACQ-20261027-004`

---

## ERR-20261104-007 — Biến dạng góc bo khi kéo giãn Sprite 9-Slice Unity bằng `FillBounds` và Ngược Thứ Tự Lớp (`Z-Order`) tại `Bg_Journey`

- **Status**: `RESOLVED`
- **Severity**: `S1 HIGH`
- **Component/Module**: `CONVERT/apps/android/app/src/main/java/com/nextai/global/watersort/ui/WaterSortComposeScreen.kt`
- **Environment**: Android Jetpack Compose (`SM_A507FN` 1080x2340)
- **First seen**: `2026-11-04T11:30:00+07:00`
- **Resolved at**: `2026-11-04T12:20:00+07:00`
- **Owner/Agent**: `Agent 11 - DESIGNER` & `Agent 3 - FRONTEND`
- **Recurrence count**: `1`
- **Tags**: `9-slice`, `unity-sprites`, `z-order`, `ui_hierarchy`, `redesign`

### Summary
Các sprite khung bảng và thanh ngang trong Unity (`rank_mainbg1.png`, `rank_mainbg2.png`, `rank_buttonbg.png`, `shop_gift2bg2.png`, `shop_coinbg.png`, `tongyongbg1.png`, `tongyongbg3.png`, `mainbutton1bg.png`, `liansheng_mainbg.png`, `tongyong_levelbg.png`) có kích thước gốc vuông hoặc hẹp ngang vì được thiết kế cho chế độ `Image.Type.Sliced` (9-slice). Khi vẽ bằng `ContentScale.FillBounds`, 4 góc bo tròn và viền 3D bị kéo bẹt/méo. Ngoài ra, trên màn `Bg_Journey`, vẽ `door.png` trước `journey_theme1.png` làm ảnh phòng che mất bệ đá dưới chân cổng vòm.

### Root cause
`CONFIRMED`:
1. Chưa có bộ vẽ 9-Slice (`NineSliceAssetSprite`) tương đương `Image.Type.Sliced` của Unity UGUI.
2. Trong `ui_hierarchy.txt` (dòng 462–464), `themeicon` (`journey_theme1`) nằm trước (phía sau) `door` (`door.png`), còn `journey_bigbg2` là mặt nạ ổ khóa (`act=0`) chứ không phải băng rôn tên chương.

### Resolution / Mitigation
1. Xây dựng `NineSliceAssetSprite` trong `WaterSortComposeScreen.kt` hỗ trợ cắt 9 vùng (Full 9-Patch cho khung bảng 2 chiều) và 3 vùng ngang (`horizontalOnly = true` cho thanh ngang/button), giữ nguyên 100% độ sắc nét của 4 góc bo.
2. Đảo đúng thứ tự lớp trong `OriginalJourneyTab`: vẽ `journey_theme1..4.png` phía sau `door.png` để khung vòm đá và bệ đá của `door.png` ôm trọn cảnh căn phòng đúng 100% nguyên bản Unity.
3. Đồng bộ toàn bộ 723 sprite gốc và các file XML (`colors.xml`, `dimens.xml`, `strings.xml`, `ui_assets.xml`, `ui_asset_catalog.xml`, `res/layout/*.xml`) sang `SOURCE/Redesign/`.

### Verification
- **Test/command**: Cài đặt `app-debug.apk` lên `SM_A507FN` và kiểm tra trực quan 8 ảnh chụp màn hình (`samsung_a50_xml_*.png`).
- **Related ACQ-ID**: `ACQ-20261104-005`

---

## ERR-20261104-008 — Xung đột ADB khi có nhiều thiết bị kết nối đồng thời & Đường dẫn Activity chính

- **Status**: `RESOLVED`
- **Severity**: `S2 MEDIUM`
- **Component/Module**: `ADB Deployment / Testing`
- **Environment**: Windows Workstation (`E:\AndroidSDK\platform-tools\adb.exe`)
- **First seen**: `2026-11-04T11:56:29+07:00`
- **Resolved at**: `2026-11-04T12:01:12+07:00`
- **Owner/Agent**: `Agent 6 - TESTER`
- **Recurrence count**: `1`
- **Tags**: `adb`, `multi-device`, `mainactivity`

### Summary
Khi máy trạm kết nối đồng thời nhiều thiết bị qua Wi-Fi ADB (`SM_A507FN` và `SM_A075F`), gọi `adb install` hoặc `adb shell` không kèm `-s <serial>` báo lỗi `adb.exe: more than one device/emulator`. Đồng thời `MainActivity` nằm tại package gốc `com.nextai.global.watersort/.MainActivity` (không phải `.ui.MainActivity`).

### Resolution / Mitigation
Luôn truyền `-s 192.168.1.13:40857` (hoặc serial tương ứng từ `adb devices -l`) và khởi chạy bằng `adb -s <serial> shell am start -n com.nextai.global.watersort/.MainActivity`.
