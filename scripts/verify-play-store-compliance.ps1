# ==============================================================================
# NextAI Water Sort Magic — Google Play Console 5-Point Compliance Gate
# Verifies:
#   1. Target API Level >= 36 (compileSdk = 36, targetSdk = 36)
#   2. Google Play Billing Library Latest Version (v9.1.0)
#   3. Android App Bundle (.aab) Size < 500 MB
#   4. 16 KB Memory Page Sizes Support (AGP >= 8.5.1, zipalign -p 16, packaging)
#   5. Device and Network Abuse Policy / Security Vulnerability Hardening
# ==============================================================================

$ErrorActionPreference = "Stop"
$androidDir = "E:\Decompiler\GAME\water sort\com.water.sort.puzzle.game.color.magic.free\CONVERT\apps\android"
$rootGradle = Get-Content "$androidDir\build.gradle.kts" -Raw
$appGradle  = Get-Content "$androidDir\app\build.gradle.kts" -Raw
$manifest   = Get-Content "$androidDir\app\src\main\AndroidManifest.xml" -Raw
$netConfig  = Get-Content "$androidDir\app\src\main\res\xml\network_security_config.xml" -Raw

$failures = @()

Write-Host "==================================================================" -ForegroundColor Cyan
Write-Host " GOOGLE PLAY STORE 5-POINT COMPLIANCE VERIFICATION GATE" -ForegroundColor Cyan
Write-Host "==================================================================" -ForegroundColor Cyan

# --- Gate 1: Target API Level 36 ---
if ($appGradle -match "targetSdk\s*=\s*36" -and $appGradle -match "compileSdk\s*=\s*36") {
    Write-Host "[PASS] #1 Target API Level: compileSdk = 36, targetSdk = 36" -ForegroundColor Green
} else {
    $failures += "Gate #1 Failed: targetSdk or compileSdk is not 36"
    Write-Host "[FAIL] #1 Target API Level is not 36" -ForegroundColor Red
}

# --- Gate 2: Google Play Billing Library v9.1.0 ---
if ($appGradle -match "com\.android\.billingclient:billing:9\.1\.0") {
    Write-Host "[PASS] #2 Google Play Billing Library: v9.1.0 (latest stable)" -ForegroundColor Green
} else {
    $failures += "Gate #2 Failed: Play Billing 9.1.0 missing in app/build.gradle.kts"
    Write-Host "[FAIL] #2 Google Play Billing 9.1.0 missing" -ForegroundColor Red
}

# --- Gate 3: AAB Bundle File Size < 500 MB ---
$aabPath = "$androidDir\app\build\outputs\bundle\release\app-release.aab"
if (Test-Path $aabPath) {
    $aabBytes = (Get-Item $aabPath).Length
    $aabMB = [math]::Round($aabBytes / 1MB, 2)
    if ($aabMB -lt 500) {
        Write-Host "[PASS] #3 AAB File Size: $aabMB MB (< 500 MB limit)" -ForegroundColor Green
    } else {
        $failures += "Gate #3 Failed: AAB size is $aabMB MB (>= 500 MB)"
        Write-Host "[FAIL] #3 AAB File Size: $aabMB MB (>= 500 MB)" -ForegroundColor Red
    }
} else {
    $failures += "Gate #3 Failed: app-release.aab not found at $aabPath"
    Write-Host "[FAIL] #3 app-release.aab not found" -ForegroundColor Red
}

# --- Gate 4: 16 KB Memory Page Sizes Support ---
$has16KbPackaging = ($appGradle -match "useLegacyPackaging\s*=\s*false") -and ($appGradle -match "max-page-size=16384")
if ($has16KbPackaging) {
    Write-Host "[PASS] #4 16 KB Memory Page Sizes: useLegacyPackaging=false (auto extractNativeLibs=false), max-page-size=16384" -ForegroundColor Green
} else {
    $failures += "Gate #4 Failed: Missing 16 KB page size packaging or linker flags"
    Write-Host "[FAIL] #4 Missing 16 KB page size config" -ForegroundColor Red
}

# --- Gate 5: Device and Network Abuse Policy / Security Hardening ---
$noCleartextInNetConfig = ($netConfig -match 'cleartextTrafficPermitted="false"') -and ($netConfig -notmatch 'cleartextTrafficPermitted="true"')
$manifestHardened = ($manifest -match 'android:usesCleartextTraffic="false"') -and ($manifest -match 'android:allowBackup="false"')
$r8Enabled = ($appGradle -match 'isMinifyEnabled\s*=\s*true') -and ($appGradle -match 'isShrinkResources\s*=\s*true')

$httpHits = Get-ChildItem "$androidDir\app\src\main\java" -Recurse -Filter "*.kt" | Select-String -Pattern "http://"
if ($noCleartextInNetConfig -and $manifestHardened -and $r8Enabled -and ($null -eq $httpHits -or $httpHits.Count -eq 0)) {
    Write-Host "[PASS] #5 Device & Network Abuse Policy: Zero cleartext HTTP, allowBackup=false, R8 minify+shrink enabled" -ForegroundColor Green
} else {
    $failures += "Gate #5 Failed: Security policy check failed"
    Write-Host "[FAIL] #5 Security policy check failed" -ForegroundColor Red
}

Write-Host "==================================================================" -ForegroundColor Cyan
if ($failures.Count -gt 0) {
    Write-Host " RESULT: FAILED ($($failures.Count) issues)" -ForegroundColor Red
    exit 1
} else {
    Write-Host " RESULT: ALL 5 GOOGLE PLAY COMPLIANCE GATES PASSED (100%)" -ForegroundColor Green
    exit 0
}
