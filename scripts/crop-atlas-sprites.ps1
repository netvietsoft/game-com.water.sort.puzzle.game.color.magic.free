Add-Type -AssemblyName System.Drawing

$jsonPath = Join-Path $PSScriptRoot "..\extracted_unity\atlas_sprites_rects.json"
$texDir = Join-Path $PSScriptRoot "..\extracted_unity\textures"
$outDir = Join-Path $PSScriptRoot "..\extracted_unity\sprites"
New-Item -ItemType Directory -Force -Path $outDir | Out-Null

$rects = Get-Content $jsonPath -Raw | ConvertFrom-Json
$atlasCache = @{}

$count = 0
foreach ($r in $rects) {
    $safeTex = $r.texName -replace '[^a-zA-Z0-9._-]', '_'
    $texPath = Join-Path $texDir "$safeTex.png"
    if (-not (Test-Path $texPath)) { continue }

    if (-not $atlasCache.ContainsKey($texPath)) {
        $atlasCache[$texPath] = [System.Drawing.Bitmap]::new($texPath)
    }
    $srcBmp = $atlasCache[$texPath]

    $x = [Math]::Max(0, [int]$r.x)
    $y = [Math]::Max(0, [int]$r.yTop)
    $w = [Math]::Min([int]$r.w, $srcBmp.Width - $x)
    $h = [Math]::Min([int]$r.h, $srcBmp.Height - $y)
    if ($w -le 0 -or $h -le 0) { continue }

    $safeSprite = $r.spriteName -replace '[^a-zA-Z0-9._-]', '_'
    $dstPath = Join-Path $outDir "$safeSprite.png"

    $cropRect = [System.Drawing.Rectangle]::new($x, $y, $w, $h)
    $cropped = $srcBmp.Clone($cropRect, $srcBmp.PixelFormat)
    $cropped.Save($dstPath, [System.Drawing.Imaging.ImageFormat]::Png)
    $cropped.Dispose()
    $count++
}

foreach ($bmp in $atlasCache.Values) {
    $bmp.Dispose()
}
Write-Host "Cropped $count sprites into $outDir"
