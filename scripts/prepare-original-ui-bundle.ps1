Add-Type -AssemblyName System.Drawing

$texDir = Join-Path $PSScriptRoot "..\extracted_unity\textures"
$sprDir = Join-Path $PSScriptRoot "..\extracted_unity\sprites"
$txtDir = Join-Path $PSScriptRoot "..\extracted_unity\textassets"
$audDir = Join-Path $PSScriptRoot "..\extracted_unity\audio"

$androidOut = Join-Path $PSScriptRoot "..\apps\android\app\src\main\assets\original"
$webOut = Join-Path $PSScriptRoot "..\apps\web\assets\original"

foreach ($base in @($androidOut, $webOut)) {
    New-Item -ItemType Directory -Force -Path "$base\textures" | Out-Null
    New-Item -ItemType Directory -Force -Path "$base\sprites" | Out-Null
    New-Item -ItemType Directory -Force -Path "$base\audio" | Out-Null
    New-Item -ItemType Directory -Force -Path "$base\data" | Out-Null
}

function New-NineSlicedBitmap([System.Drawing.Bitmap]$src, [int]$targetW, [int]$targetH, [int]$sliceX, [int]$sliceY) {
    $dst = [System.Drawing.Bitmap]::new($targetW, $targetH, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
    $g = [System.Drawing.Graphics]::FromImage($dst)
    $g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $g.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
    $w = $src.Width
    $h = $src.Height
    $sx = [Math]::Min($sliceX, [int]($w / 2) - 2)
    $sy = [Math]::Min($sliceY, [int]($h / 2) - 2)

    $srcCols = @(
        @{ X = 0; W = $sx },
        @{ X = $sx; W = $w - 2 * $sx },
        @{ X = $w - $sx; W = $sx }
    )
    $dstCols = @(
        @{ X = 0; W = $sx },
        @{ X = $sx; W = [Math]::Max(1, $targetW - 2 * $sx) },
        @{ X = $targetW - $sx; W = $sx }
    )
    $srcRows = @(
        @{ Y = 0; H = $sy },
        @{ Y = $sy; H = $h - 2 * $sy },
        @{ Y = $h - $sy; H = $sy }
    )
    $dstRows = @(
        @{ Y = 0; H = $sy },
        @{ Y = $sy; H = [Math]::Max(1, $targetH - 2 * $sy) },
        @{ Y = $targetH - $sy; H = $sy }
    )

    for ($r = 0; $r -lt 3; $r++) {
        for ($c = 0; $c -lt 3; $c++) {
            if ($srcCols[$c].W -le 0 -or $srcRows[$r].H -le 0 -or $dstCols[$c].W -le 0 -or $dstRows[$r].H -le 0) { continue }
            $sRect = [System.Drawing.Rectangle]::new($srcCols[$c].X, $srcRows[$r].Y, $srcCols[$c].W, $srcRows[$r].H)
            $dRect = [System.Drawing.Rectangle]::new($dstCols[$c].X, $dstRows[$r].Y, $dstCols[$c].W, $dstRows[$r].H)
            $g.DrawImage($src, $dRect, $sRect, [System.Drawing.GraphicsUnit]::Pixel)
        }
    }
    $g.Dispose()
    return $dst
}

# 1. Pre-9-slice wide UI elements into $sprDir
$bBg = [System.Drawing.Bitmap]::new("$sprDir\mainbutton1bg.png")
$bFg = [System.Drawing.Bitmap]::new("$sprDir\mainbutton1.png")
$wBg = New-NineSlicedBitmap $bBg 550 273 95 95
$wFg = New-NineSlicedBitmap $bFg 500 225 70 70
$g = [System.Drawing.Graphics]::FromImage($wBg)
$g.DrawImage($wFg, 25, 19, 500, 225)
$g.Dispose()
$wBg.Save("$sprDir\ui_level_button.png", [System.Drawing.Imaging.ImageFormat]::Png)
$bBg.Dispose(); $bFg.Dispose(); $wBg.Dispose(); $wFg.Dispose()

# Coin / Life pill background (250x83)
$cBg = [System.Drawing.Bitmap]::new("$sprDir\mainui_coiniconbg.png")
$cWide = New-NineSlicedBitmap $cBg 250 83 38 35
$cWide.Save("$sprDir\ui_pill_bg.png", [System.Drawing.Imaging.ImageFormat]::Png)
$cBg.Dispose(); $cWide.Dispose()

# WinStreak banner background (950x183)
$wsBg = [System.Drawing.Bitmap]::new("$sprDir\liansheng_mainbg.png")
$wsWide = New-NineSlicedBitmap $wsBg 950 183 48 60
$wsWide.Save("$sprDir\ui_winstreak_bg.png", [System.Drawing.Imaging.ImageFormat]::Png)
$wsBg.Dispose(); $wsWide.Dispose()

# WinStreak progress bar bg (777x90) & fill (750x58)
$wsBarBg = [System.Drawing.Bitmap]::new("$sprDir\liansheng_jingdubg.png")
$wsBarBgW = New-NineSlicedBitmap $wsBarBg 777 90 36 36
$wsBarBgW.Save("$sprDir\ui_winstreak_bar_bg.png", [System.Drawing.Imaging.ImageFormat]::Png)
$wsBarBg.Dispose(); $wsBarBgW.Dispose()

$wsBarFill = [System.Drawing.Bitmap]::new("$sprDir\liansheng_jingdutiao.png")
$wsBarFillW = New-NineSlicedBitmap $wsBarFill 750 58 25 25
$wsBarFillW.Save("$sprDir\ui_winstreak_bar_fill.png", [System.Drawing.Imaging.ImageFormat]::Png)
$wsBarFill.Dispose(); $wsBarFillW.Dispose()

# Level badge background in GameUI (300x100)
$lvBg = [System.Drawing.Bitmap]::new("$sprDir\tongyong_levelbg.png")
$lvBgW = New-NineSlicedBitmap $lvBg 300 100 32 28
$lvBgW.Save("$sprDir\ui_game_level_bg.png", [System.Drawing.Imaging.ImageFormat]::Png)
$lvBg.Dispose(); $lvBgW.Dispose()

# Popup panel background (950x1200)
$popBg = [System.Drawing.Bitmap]::new("$sprDir\tongyongbg1.png")
$popBgW = New-NineSlicedBitmap $popBg 950 1200 120 120
$popBgW.Save("$sprDir\ui_popup_bg.png", [System.Drawing.Imaging.ImageFormat]::Png)
$popBg.Dispose(); $popBgW.Dispose()

# Booster button combined (Propbg + mainbutton5)
$pBg = [System.Drawing.Bitmap]::new("$sprDir\mainbutton5bg.png")
$pFg = [System.Drawing.Bitmap]::new("$sprDir\mainbutton5.png")
$pComb = [System.Drawing.Bitmap]::new(210, 210, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
$gp = [System.Drawing.Graphics]::FromImage($pComb)
$gp.DrawImage($pBg, 0, 0, 210, 210)
$gp.DrawImage($pFg, 18, 18, 174, 174)
$gp.Dispose()
$pComb.Save("$sprDir\ui_booster_btn_bg.png", [System.Drawing.Imaging.ImageFormat]::Png)
$pBg.Dispose(); $pFg.Dispose(); $pComb.Dispose()

function Save-AtlasRegion([string]$texPath, [int]$x, [int]$y, [int]$w, [int]$h, [bool]$rot90, [string]$outName) {
    if (-not (Test-Path $texPath)) { return }
    $bmp = [System.Drawing.Bitmap]::new($texPath)
    $cw = if ($rot90) { $h } else { $w }
    $ch = if ($rot90) { $w } else { $h }
    if ($x + $cw -gt $bmp.Width) { $cw = $bmp.Width - $x }
    if ($y + $ch -gt $bmp.Height) { $ch = $bmp.Height - $y }
    $rect = [System.Drawing.Rectangle]::new($x, $y, $cw, $ch)
    $crop = $bmp.Clone($rect, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
    if ($rot90) {
        $crop.RotateFlip([System.Drawing.RotateFlipType]::Rotate90FlipNone)
    }
    $crop.Save("$sprDir\$outName", [System.Drawing.Imaging.ImageFormat]::Png)
    $crop.Dispose()
    $bmp.Dispose()
}

# Crop Spine regions for full animations
Save-AtlasRegion "$texDir\logo.png" 2 2 209 274 $true "logo_pinzi.png"
Save-AtlasRegion "$texDir\logo.png" 278 109 163 102 $false "logo_shui.png"
Save-AtlasRegion "$texDir\logo.png" 353 21 76 86 $false "logo_yazi.png"
Save-AtlasRegion "$texDir\logo.png" 278 10 73 97 $false "logo_gaoguang.png"

Save-AtlasRegion "$texDir\MainUI.png" 2 39 427 119 $false "cauldron_guo1.png"
Save-AtlasRegion "$texDir\MainUI.png" 2 2 276 35 $false "cauldron_shui.png"

Save-AtlasRegion "$texDir\Poison_Bubble01.png" 0 0 256 256 $false "poison_bubble_1.png"
Save-AtlasRegion "$texDir\Poison_Bubble01.png" 256 0 256 256 $false "poison_bubble_2.png"
Save-AtlasRegion "$texDir\Poison_Bubble01.png" 0 256 256 256 $false "poison_bubble_3.png"
Save-AtlasRegion "$texDir\Poison_Bubble01.png" 256 256 256 256 $false "poison_bubble_4.png"

Save-AtlasRegion "$texDir\ResultUI.png" 2 2 588 362 $false "result_diban.png"
Save-AtlasRegion "$texDir\ResultUI.png" 2 366 629 617 $false "result_light_1.png"
Save-AtlasRegion "$texDir\ResultUI.png" 1138 773 215 210 $false "result_light.png"
Save-AtlasRegion "$texDir\ResultUI.png" 592 15 693 88 $false "result_box_yin.png"
Save-AtlasRegion "$texDir\ResultUI.png" 592 105 495 247 $false "result_box1.png"
Save-AtlasRegion "$texDir\ResultUI.png" 633 354 495 302 $false "result_box2.png"
Save-AtlasRegion "$texDir\ResultUI.png" 633 658 503 325 $false "result_box3.png"

Save-AtlasRegion "$texDir\Duck.png" 2 2 348 362 $false "duck_full.png"
Save-AtlasRegion "$texDir\Duck.png" 868 122 198 198 $false "duck_star.png"

Save-AtlasRegion "$texDir\jinbi.png" 1086 2 36 128 $false "coin_j01.png"
Save-AtlasRegion "$texDir\jinbi.png" 948 2 67 128 $false "coin_j02.png"
Save-AtlasRegion "$texDir\jinbi.png" 755 2 95 128 $false "coin_j03.png"
Save-AtlasRegion "$texDir\jinbi.png" 520 2 116 128 $false "coin_j04.png"
Save-AtlasRegion "$texDir\jinbi.png" 2 2 128 128 $false "coin_j05.png"
Save-AtlasRegion "$texDir\jinbi.png" 132 2 128 128 $false "coin_j06.png"
Save-AtlasRegion "$texDir\jinbi.png" 262 2 128 128 $false "coin_j07.png"
Save-AtlasRegion "$texDir\jinbi.png" 392 2 126 128 $false "coin_j08.png"
Save-AtlasRegion "$texDir\jinbi.png" 638 2 115 128 $false "coin_j09.png"
Save-AtlasRegion "$texDir\jinbi.png" 852 2 94 128 $false "coin_j10.png"
Save-AtlasRegion "$texDir\jinbi.png" 1017 2 67 128 $false "coin_j11.png"

Save-AtlasRegion "$texDir\dianji.png" 2 8 220 220 $false "hand_circle.png"
Save-AtlasRegion "$texDir\dianji.png" 224 2 155 226 $false "hand_pointer.png"

Save-AtlasRegion "$texDir\spine_res_176.png" 711 9 36 78 $false "water_line.png"
Save-AtlasRegion "$texDir\spine_res_176.png" 1020 5 47 34 $false "water_bowen.png"
Save-AtlasRegion "$texDir\spine_res_176.png" 1022 41 69 42 $true "water_splash1.png"
Save-AtlasRegion "$texDir\spine_res_176.png" 789 33 77 50 $true "water_splash2.png"
Save-AtlasRegion "$texDir\spine_res_176.png" 507 13 74 53 $false "water_splash4.png"
Save-AtlasRegion "$texDir\spine_res_176.png" 91 6 60 414 $true "bottle_anmian.png"

Save-AtlasRegion "$texDir\shibai.png" 2 13 545 481 $false "fail_cat_head.png"
Save-AtlasRegion "$texDir\shibai.png" 549 199 467 295 $false "fail_cat_body.png"
Save-AtlasRegion "$texDir\shibai.png" 549 27 357 170 $false "fail_bottle.png"
Save-AtlasRegion "$texDir\shibai.png" 1018 362 527 132 $false "fail_spill.png"

# 2. Copy key full-screen backgrounds
$bgFiles = @(
    "mainbg.png", "gamebg.png", "gamebg2.png", "endbg2.png",
    "main_shop_bg.png", "main_rank_bg.png", "main_card_bg.png",
    "journeybg.png", "journeybg2.png", "worldtreebg.png",
    "taskmainbg.png", "card_buttombg.png", "card_topbg.png",
    "tc_main_bg1.png", "tc_main_bg2.png", "tc_rukou_mainbg.png"
)
foreach ($f in $bgFiles) {
    if (Test-Path "$texDir\$f") {
        Copy-Item "$texDir\$f" "$androidOut\textures\$f" -Force
        Copy-Item "$texDir\$f" "$webOut\textures\$f" -Force
    }
}

# 3. Copy all essential cropped sprites
$spriteFiles = @(
    "ui_level_button.png", "ui_pill_bg.png", "ui_winstreak_bg.png",
    "ui_winstreak_bar_bg.png", "ui_winstreak_bar_fill.png",
    "ui_game_level_bg.png", "ui_popup_bg.png", "ui_booster_btn_bg.png",
    "bottle_ping.png", "bottle_ping_gaoguang.png", "bottle_ping_di.png",
    "bottle_ping_kou.png", "bottle_pingzi_pinggai2.png", "bottle_anmian.png",
    "bottle_shui1.png", "bottle_shui2.png", "bottle_shui3.png",
    "water_line.png", "water_bowen.png", "water_splash1.png", "water_splash2.png", "water_splash4.png",
    "logo_pinzi.png", "logo_shui.png", "logo_yazi.png", "logo_gaoguang.png",
    "cauldron_guo1.png", "cauldron_shui.png",
    "poison_bubble_1.png", "poison_bubble_2.png", "poison_bubble_3.png", "poison_bubble_4.png",
    "result_diban.png", "result_light_1.png", "result_light.png", "result_box_yin.png",
    "result_box1.png", "result_box2.png", "result_box3.png",
    "duck_full.png", "duck_star.png",
    "coin_j01.png", "coin_j02.png", "coin_j03.png", "coin_j04.png", "coin_j05.png",
    "coin_j06.png", "coin_j07.png", "coin_j08.png", "coin_j09.png", "coin_j10.png", "coin_j11.png",
    "hand_circle.png", "hand_pointer.png", "finger.png", "fingerring.png", "teach_gou.png", "teach_cha.png", "qipao.png",
    "fail_cat_head.png", "fail_cat_body.png", "fail_bottle.png", "fail_spill.png",
    "pingzi_fengkou_1.png", "main_gunaziding.png", "wenhao.png", "Base.png",
    "button1.png", "icon_setting.png", "icon_back.png", "icon_restart2.png",
    "icon_home.png", "icon_home2.png", "closebutton.png",
    "icon_PropRollback.png", "icon_PropFaucet.png", "icon_PropAddBottle.png",
    "mainui_coinicon.png", "mainui_lifeicon.png", "mainui_addicon.png",
    "reddot.png", "reddot3.png", "ADicon.png", "lock.png",
    "Head_1.png", "Profile_hidebg.png",
    "Logo.png", "Logo2.png", "Logo3.png",
    "home_mainbg2.png", "home_mainbg3.png", "home_selectbg.png", "home_topbg.png",
    "home_icon1_2.png", "home_icon2_2.png", "home_icon3_2.png", "home_icon4_2.png", "home_icon5_2.png",
    "home_button_xuanzhong.png", "home_button_xuanzhong2.png",
    "liansheng_mainicon.png", "liansheng_mainiconbg.png", "liansheng_jiesuan_jingdu3.png",
    "icon_card1.png", "icon_card2.png", "icon_card3.png", "icon_card4.png",
    "DC_button1.png", "DC_button2.png", "DC_icon.png", "DC_mainbg.png",
    "gift_icon.png", "WorldTree_icon.png", "tc_icon2.png", "tc_icon4.png",
    "Task_box1.png", "Task_box2.png", "Taskicon_winlevel.png",
    "Task_time.png", "Task_time2.png", "Task_time3.png", "Task_time4.png",
    "Lv1_Amazing.png", "Lv1_Awesome.png", "Lv1_Brilliant.png", "Lv2_Excellent.png", "Lv2_Great.png",
    "shop_coin1.png", "shop_gift3icon.png", "shop_button2.png", "shop_button3.png", "shop_coinbg.png",
    "rank_levelicon1.png", "rank_levelicon1bg.png", "rank_levelicon2.png", "rank_levelicon2bg.png",
    "rank_levelicon3.png", "rank_levelicon3bg.png", "rank_mainbg1.png", "rank_mainbg2.png",
    "journey_theme1.png", "door.png", "card_kamian1.png", "card_kamian2.png", "card_kamian3.png",
    "theme1_1.png", "theme_1.png", "theme_all.png", "tongyongbg1biatoubg.png",
    "icon_music.png", "icon_sound.png", "icon_vibration.png",
    "tongyongjindubg.png", "tongyongjindutiao.png", "Gameresult_jingdutiao_2_tiao.png"
)
foreach ($f in $spriteFiles) {
    if (Test-Path "$sprDir\$f") {
        Copy-Item "$sprDir\$f" "$androidOut\sprites\$f" -Force
        Copy-Item "$sprDir\$f" "$webOut\sprites\$f" -Force
    }
}

# 4. Copy original audio WAVs
$audioFiles = @(
    "pour_S_1.wav", "pour_M_1.wav", "pour_L_1.wav",
    "pingzi_up.wav", "pingzi_down.wav", "pingzi_full1.wav",
    "game_win.wav", "game_fail.wav", "game_entry.wav", "UIopen.wav",
    "waterback.wav", "prop.wav", "get_reward1.wav",
    "button_lick1.wav", "mainbg1.wav", "coin1.wav"
)
foreach ($f in $audioFiles) {
    if (Test-Path "$audDir\$f") {
        Copy-Item "$audDir\$f" "$androidOut\audio\$f" -Force
        Copy-Item "$audDir\$f" "$webOut\audio\$f" -Force
    }
}

# 5. Copy original NormalLevelData (first 100 levels compact JSON + colorconfig)
Copy-Item "$PSScriptRoot\..\colorconfig.json" "$androidOut\data\colorconfig.json" -Force
Copy-Item "$PSScriptRoot\..\colorconfig.json" "$webOut\data\colorconfig.json" -Force

Write-Host "Prepared original UI bundle in Android and Web assets!"
