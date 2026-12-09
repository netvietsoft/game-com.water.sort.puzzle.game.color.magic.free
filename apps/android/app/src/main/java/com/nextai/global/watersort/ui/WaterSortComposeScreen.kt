package com.nextai.global.watersort.ui

import android.app.Activity
import android.content.Context
import android.graphics.BitmapFactory
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import com.nextai.global.watersort.billing.PlayBillingManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.nextai.global.watersort.R
import com.nextai.global.watersort.data.NextAiBackendClient
import com.nextai.global.watersort.domain.WaterSortEngine
import com.nextai.global.watersort.model.GameModeType
import com.nextai.global.watersort.model.LevelConfig
import com.nextai.global.watersort.model.TubeState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Exact 13-Color Dual-Tone Liquid Palette extracted from original Unity game and
 * exposed 100% through `res/values/colors.xml` so designers can edit colors in XML.
 */
data class LiquidDualColor(val bodyColor: Color, val topColor: Color)

private val ORIGINAL_COLOR_CONFIG = mapOf(
    1 to LiquidDualColor(Color(0xFFDA2F3D), Color(0xFFEC414E)), // Crimson Ruby
    2 to LiquidDualColor(Color(0xFFFEAC1B), Color(0xFFFEC02D)), // Amber Gold
    3 to LiquidDualColor(Color(0xFF129AD5), Color(0xFF23ACE7)), // Azure Sky
    4 to LiquidDualColor(Color(0xFF7AA100), Color(0xFF90B910)), // Lime Emerald
    5 to LiquidDualColor(Color(0xFFA120EE), Color(0xFFB634FF)), // Amethyst Violet
    6 to LiquidDualColor(Color(0xFF2A59E1), Color(0xFF3A6BF8)), // Cobalt Royal
    7 to LiquidDualColor(Color(0xFFFF78DE), Color(0xFFFF8AED)), // Sakura Pink
    8 to LiquidDualColor(Color(0xFFEC6914), Color(0xFFFE7B22)), // Tangerine Flame
    9 to LiquidDualColor(Color(0xFF00683B), Color(0xFF0B8550)), // Deep Forest
    10 to LiquidDualColor(Color(0xFFFABC9B), Color(0xFFFCD0B2)), // Peach Nectar
    11 to LiquidDualColor(Color(0xFFC48DEE), Color(0xFFD79FFF)), // Lavender Mist
    12 to LiquidDualColor(Color(0xFF7D1B72), Color(0xFF9A308E)), // Plum Magenta
    13 to LiquidDualColor(Color(0xFFAB6048), Color(0xFFBC7159))  // Cocoa Bronze
)

@Composable
fun rememberXmlLiquidPalette(): Map<Int, LiquidDualColor> {
    val c1 = LiquidDualColor(colorResource(R.color.liquid_1_crimson_ruby), colorResource(R.color.liquid_light_1_crimson_ruby))
    val c2 = LiquidDualColor(colorResource(R.color.liquid_2_amber_gold), colorResource(R.color.liquid_light_2_amber_gold))
    val c3 = LiquidDualColor(colorResource(R.color.liquid_3_azure_sky), colorResource(R.color.liquid_light_3_azure_sky))
    val c4 = LiquidDualColor(colorResource(R.color.liquid_4_lime_emerald), colorResource(R.color.liquid_light_4_lime_emerald))
    val c5 = LiquidDualColor(colorResource(R.color.liquid_5_amethyst_violet), colorResource(R.color.liquid_light_5_amethyst_violet))
    val c6 = LiquidDualColor(colorResource(R.color.liquid_6_cobalt_royal), colorResource(R.color.liquid_light_6_cobalt_royal))
    val c7 = LiquidDualColor(colorResource(R.color.liquid_7_sakura_pink), colorResource(R.color.liquid_light_7_sakura_pink))
    val c8 = LiquidDualColor(colorResource(R.color.liquid_8_tangerine_flame), colorResource(R.color.liquid_light_8_tangerine_flame))
    val c9 = LiquidDualColor(colorResource(R.color.liquid_9_deep_forest), colorResource(R.color.liquid_light_9_deep_forest))
    val c10 = LiquidDualColor(colorResource(R.color.liquid_10_peach_nectar), colorResource(R.color.liquid_light_10_peach_nectar))
    val c11 = LiquidDualColor(colorResource(R.color.liquid_11_lavender_mist), colorResource(R.color.liquid_light_11_lavender_mist))
    val c12 = LiquidDualColor(colorResource(R.color.liquid_12_plum_magenta), colorResource(R.color.liquid_light_12_plum_magenta))
    val c13 = LiquidDualColor(colorResource(R.color.liquid_13_cocoa_bronze), colorResource(R.color.liquid_light_13_cocoa_bronze))
    return remember(c1, c2, c3, c4, c5, c6, c7, c8, c9, c10, c11, c12, c13) {
        mapOf(
            1 to c1, 2 to c2, 3 to c3, 4 to c4, 5 to c5, 6 to c6, 7 to c7,
            8 to c8, 9 to c9, 10 to c10, 11 to c11, 12 to c12, 13 to c13
        )
    }
}

enum class MainNavTab(val index: Int, val title: String, val iconSprite: String) {
    SHOP(0, "Shop", "sprites/home_icon1_2.png"),
    RANK(1, "Rank", "sprites/home_icon2_2.png"),
    HOME(2, "Home", "sprites/home_icon3_2.png"),
    JOURNEY(3, "Journey", "sprites/home_icon4_2.png"),
    CARD(4, "Card", "sprites/home_icon5_2.png")
}

enum class ActiveModal {
    NONE,
    SETTINGS,
    DAILY_TASK,
    DAILY_CHALLENGE,
    WIN_STREAK,
    TOWER_CLIMB,
    TIMED_CHALLENGE
}

/**
 * Multi-phase Pouring Animation State matching `PipeAnimationConfigs` & `WaterLineControl`:
 * - Phase 1 (`0.00..0.24`): `Preparing` - Source bottle moves along arc to above Target bottle & tilts
 * - Phase 2 (`0.24..0.78`): `Pouring` & `WaterUping` - Stream (`WaterLine`) flows, source drains, target fills with wave + splash
 * - Phase 3 (`0.78..1.00`): `PlayingWaveEnd` & `Returning` - Stream ends, source returns upright to grid slot
 */
data class ActivePourAnimation(
    val fromIdx: Int,
    val toIdx: Int,
    val colorId: Int,
    val movedCount: Int,
    val preFromCount: Int,
    val preToCount: Int,
    val preTubes: List<TubeState>,
    val postTubes: List<TubeState>,
    val completedTarget: Boolean,
    val revealedMysterySlot: Int?
)

class OriginalAudioPlayer(context: Context) {
    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(8)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()
    private val soundIds = mutableMapOf<String, Int>()
    private var bgmPlayer: MediaPlayer? = null
    var soundEnabled: Boolean = true
    var musicEnabled: Boolean = true

    init {
        val sfxList = listOf(
            "pour_S_1.wav", "pour_M_1.wav", "pour_L_1.wav",
            "pingzi_up.wav", "pingzi_down.wav", "pingzi_full1.wav",
            "game_win.wav", "game_fail.wav", "game_entry.wav", "UIopen.wav",
            "waterback.wav", "prop.wav", "get_reward1.wav",
            "button_lick1.wav", "coin1.wav"
        )
        for (name in sfxList) {
            runCatching {
                context.assets.openFd("original/audio/$name").use { afd ->
                    soundIds[name] = soundPool.load(afd, 1)
                }
            }
        }
        runCatching {
            val afd = context.assets.openFd("original/audio/mainbg1.wav")
            bgmPlayer = MediaPlayer().apply {
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                isLooping = true
                setVolume(0.35f, 0.35f)
                prepare()
                start()
            }
        }
    }

    fun playSfx(name: String) {
        if (!soundEnabled) return
        val id = soundIds[name] ?: soundIds["button_lick1.wav"] ?: return
        soundPool.play(id, 0.9f, 0.9f, 1, 0, 1f)
    }

    fun updateMusic(enabled: Boolean) {
        musicEnabled = enabled
        runCatching {
            if (enabled) {
                if (bgmPlayer?.isPlaying == false) bgmPlayer?.start()
            } else {
                if (bgmPlayer?.isPlaying == true) bgmPlayer?.pause()
            }
        }
    }

    fun release() {
        runCatching { bgmPlayer?.release() }
        runCatching { soundPool.release() }
    }
}

private val bitmapCache = mutableStateMapOf<String, ImageBitmap>()

@Composable
fun rememberAssetImage(relativePath: String): ImageBitmap? {
    val context = LocalContext.current
    val cached = bitmapCache[relativePath]
    if (cached != null) return cached
    val loaded = remember(relativePath) {
        runCatching {
            context.assets.open("original/$relativePath").use { stream ->
                BitmapFactory.decodeStream(stream)?.asImageBitmap()
            }
        }.getOrNull()
    }
    if (loaded != null) {
        bitmapCache[relativePath] = loaded
    }
    return loaded
}

@Composable
fun AssetSprite(
    path: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit
) {
    val bmp = rememberAssetImage(path)
    if (bmp != null) {
        Image(
            bitmap = bmp,
            contentDescription = null,
            modifier = modifier,
            contentScale = contentScale
        )
    }
}

/**
 * True Unity `Image.Type.Sliced` (9-Slice) Sprite Renderer:
 * Preserves 100% razor-sharp rounded corners and 3D bevels of original Unity sliced sprites
 * (`rank_mainbg1.png`, `rank_mainbg2.png`, `rank_buttonbg.png`, `shop_gift2bg2.png`, `shop_coinbg.png`,
 * `tongyongbg1.png`, `tongyongbg3.png`, `mainbutton1bg.png`, `mainbutton1.png`, `liansheng_mainbg.png`, etc.)
 * while stretching only the center segment cleanly to any target container size.
 */
@Composable
fun NineSliceAssetSprite(
    path: String,
    modifier: Modifier = Modifier,
    sliceFraction: Float = 0.38f,
    horizontalOnly: Boolean = false
) {
    val bmp = rememberAssetImage(path) ?: return
    Canvas(modifier = modifier) {
        val srcW = bmp.width
        val srcH = bmp.height
        val dstW = size.width.roundToInt()
        val dstH = size.height.roundToInt()
        if (srcW <= 4 || srcH <= 4 || dstW <= 4 || dstH <= 4) return@Canvas

        if (horizontalOnly) {
            val sL = (minOf(srcW, srcH) * sliceFraction).roundToInt().coerceIn(2, srcW / 2 - 1)
            val sR = sL
            val sMidW = (srcW - sL - sR).coerceAtLeast(1)
            val scale = (dstH.toFloat() / srcH.toFloat()).coerceAtMost(1.35f)
            val dL = (sL * scale).roundToInt().coerceIn(2, dstW / 2 - 1)
            val dR = dL
            val dMidW = (dstW - dL - dR).coerceAtLeast(1)

            // Left Cap
            drawImage(bmp, IntOffset(0, 0), IntSize(sL, srcH), IntOffset(0, 0), IntSize(dL, dstH))
            // Center Stretch
            drawImage(bmp, IntOffset(sL, 0), IntSize(sMidW, srcH), IntOffset(dL, 0), IntSize(dMidW, dstH))
            // Right Cap
            drawImage(bmp, IntOffset(srcW - sR, 0), IntSize(sR, srcH), IntOffset(dL + dMidW, 0), IntSize(dR, dstH))
            return@Canvas
        }

        val sCorner = (minOf(srcW, srcH) * sliceFraction).roundToInt().coerceAtLeast(2)
        val sL = sCorner.coerceAtMost(srcW / 2 - 1)
        val sR = sL
        val sT = sCorner.coerceAtMost(srcH / 2 - 1)
        val sB = sT
        val sMidW = (srcW - sL - sR).coerceAtLeast(1)
        val sMidH = (srcH - sT - sB).coerceAtLeast(1)

        val cornerScale = minOf(dstW.toFloat() / srcW.toFloat(), dstH.toFloat() / srcH.toFloat()).coerceAtMost(1.35f)
        val dL = (sL * cornerScale).roundToInt().coerceIn(2, dstW / 2 - 1)
        val dR = dL
        val dT = (sT * cornerScale).roundToInt().coerceIn(2, dstH / 2 - 1)
        val dB = dT
        val dMidW = (dstW - dL - dR).coerceAtLeast(1)
        val dMidH = (dstH - dT - dB).coerceAtLeast(1)

        // Row 1: Top-Left, Top-Center, Top-Right
        drawImage(bmp, IntOffset(0, 0), IntSize(sL, sT), IntOffset(0, 0), IntSize(dL, dT))
        drawImage(bmp, IntOffset(sL, 0), IntSize(sMidW, sT), IntOffset(dL, 0), IntSize(dMidW, dT))
        drawImage(bmp, IntOffset(srcW - sR, 0), IntSize(sR, sT), IntOffset(dL + dMidW, 0), IntSize(dR, dT))

        // Row 2: Mid-Left, Mid-Center, Mid-Right
        drawImage(bmp, IntOffset(0, sT), IntSize(sL, sMidH), IntOffset(0, dT), IntSize(dL, dMidH))
        drawImage(bmp, IntOffset(sL, sT), IntSize(sMidW, sMidH), IntOffset(dL, dT), IntSize(dMidW, dMidH))
        drawImage(bmp, IntOffset(srcW - sR, sT), IntSize(sR, sMidH), IntOffset(dL + dMidW, dT), IntSize(dR, dMidH))

        // Row 3: Bottom-Left, Bottom-Center, Bottom-Right
        drawImage(bmp, IntOffset(0, srcH - sB), IntSize(sL, sB), IntOffset(0, dT + dMidH), IntSize(dL, dB))
        drawImage(bmp, IntOffset(sL, srcH - sB), IntSize(sMidW, sB), IntOffset(dL, dT + dMidH), IntSize(dMidW, dB))
        drawImage(bmp, IntOffset(srcW - sR, srcH - sB), IntSize(sR, sB), IntOffset(dL + dMidW, dT + dMidH), IntSize(dR, dB))
    }
}

@Composable
fun BouncySpriteButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    pressScale: Float = 0.91f,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressScale else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessHigh),
        label = "btnPressScale"
    )
    Box(
        modifier = modifier
            .scale(scale)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

data class RawNormalLevel(
    val levelId: Int,
    val ids: List<Int>,
    val markIds: List<Int>
)

private val gameOutlineTextStyle = TextStyle(
    color = Color.White,
    fontWeight = FontWeight.Black,
    shadow = Shadow(
        color = Color(0xFF2B1002),
        offset = Offset(0f, 3f),
        blurRadius = 3f
    )
)

/**
 * True Unity TextMeshPro-style double-layer stroked game text:
 * - Back layer: solid rounded stroke (`StrokeJoin.Round`) + deep drop shadow
 * - Front layer: crisp high-contrast fill
 */
@Composable
private fun OutlinedGameText(
    text: String,
    fontSize: TextUnit,
    modifier: Modifier = Modifier,
    fillColor: Color = Color.White,
    outlineColor: Color = Color(0xFF2B1002),
    strokeWidthPx: Float = 6.5f,
    textAlign: TextAlign = TextAlign.Center
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Text(
            text = text,
            textAlign = textAlign,
            style = TextStyle(
                color = outlineColor,
                fontSize = fontSize,
                fontWeight = FontWeight.Black,
                drawStyle = Stroke(width = strokeWidthPx, join = StrokeJoin.Round),
                shadow = Shadow(
                    color = Color(0xCC120500),
                    offset = Offset(0f, 3f),
                    blurRadius = 3f
                )
            )
        )
        Text(
            text = text,
            textAlign = textAlign,
            style = TextStyle(
                color = fillColor,
                fontSize = fontSize,
                fontWeight = FontWeight.Black
            )
        )
    }
}

/**
 * High-contrast counter text specifically tuned for the light cream `ui_pill_bg.png` (`#FFF3E0`)
 * so numbers ("100", "5/5", "120") never blend into the cream-white pill background.
 */
@Composable
private fun CreamPillCounterText(
    text: String,
    fontSize: TextUnit = 15.sp,
    modifier: Modifier = Modifier
) {
    OutlinedGameText(
        text = text,
        fontSize = fontSize,
        modifier = modifier,
        fillColor = Color(0xFF3E1502),
        outlineColor = Color(0xFFFFFBF0),
        strokeWidthPx = 4.5f
    )
}

@Composable
fun WaterSortComposeApp() {
    WaterSortComposeScreen()
}

@Composable
fun WaterSortComposeScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val audio = remember { OriginalAudioPlayer(context) }
    DisposableEffect(Unit) {
        onDispose { audio.release() }
    }

    var inGameplay by remember { mutableStateOf(false) }
    var activeNavTab by remember { mutableStateOf(MainNavTab.HOME) }
    var activeModal by remember { mutableStateOf(ActiveModal.NONE) }

    var currentLevelNumber by remember { mutableIntStateOf(1) }
    var coins by remember { mutableIntStateOf(100) }
    val billingManager = remember {
        PlayBillingManager(context) { grantedCoins ->
            coins += grantedCoins
        }
    }
    DisposableEffect(Unit) {
        billingManager.startConnection()
        onDispose { billingManager.endConnection() }
    }
    var lives by remember { mutableIntStateOf(5) }
    var winStreakCount by remember { mutableIntStateOf(2) }
    var rollbackCount by remember { mutableIntStateOf(3) }
    var tapHintCount by remember { mutableIntStateOf(3) }
    var addBottleCount by remember { mutableIntStateOf(2) }
    var vibrationEnabled by remember { mutableStateOf(true) }

    val originalLevels = remember { mutableStateListOf<RawNormalLevel>() }

    var levelConfig by remember {
        mutableStateOf(
            WaterSortEngine.fromOriginalNormalLevelData(
                levelId = 1,
                ids = listOf(0, 0, 1, 1, 0, 0, 1, 1),
                markIds = listOf(0, 0, 0, 0, 0, 0, 0, 0)
            )
        )
    }
    var tubes by remember { mutableStateOf(levelConfig.tubes) }
    val undoStack = remember { mutableStateListOf<List<TubeState>>() }
    var selectedTubeIndex by remember { mutableStateOf<Int?>(null) }
    var hintMove by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var stepCount by remember { mutableIntStateOf(0) }
    var isVictory by remember { mutableStateOf(false) }
    var isOutOfMoves by remember { mutableStateOf(false) }

    // Animation States
    var levelAppearGeneration by remember { mutableIntStateOf(0) }
    var activePour by remember { mutableStateOf<ActivePourAnimation?>(null) }
    val pourProgress = remember { Animatable(0f) }
    var invalidShakeTubeIndex by remember { mutableStateOf<Int?>(null) }
    var newlyAddedBottleIndex by remember { mutableStateOf<Int?>(null) }
    val completedTubeTimestamps = remember { mutableStateMapOf<Int, Long>() }
    val revealedMysteryTimestamps = remember { mutableStateMapOf<String, Long>() }

    // Global continuous animation clock (seconds) for smooth waves, bubbles, flames & particles
    var globalTimeSec by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        val startNs = System.nanoTime()
        while (true) {
            withFrameNanos { nowNs ->
                globalTimeSec = ((nowNs - startNs) / 1_000_000_000.0).toFloat()
            }
        }
    }

    fun loadLevel(lvl: Int) {
        val raw = originalLevels.firstOrNull { it.levelId == lvl }
            ?: originalLevels.getOrNull((lvl - 1).coerceAtLeast(0))
        val cfg: LevelConfig = if (raw != null) {
            WaterSortEngine.fromOriginalNormalLevelData(
                levelId = lvl,
                ids = raw.ids,
                markIds = raw.markIds
            )
        } else {
            WaterSortEngine.generateLevelForMode(GameModeType.NORMAL_CAMPAIGN, lvl)
        }
        levelConfig = cfg
        tubes = cfg.tubes
        undoStack.clear()
        selectedTubeIndex = null
        hintMove = null
        stepCount = 0
        isVictory = false
        isOutOfMoves = false
        activePour = null
        newlyAddedBottleIndex = null
        completedTubeTimestamps.clear()
        revealedMysteryTimestamps.clear()
        levelAppearGeneration++
    }

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            runCatching {
                val jsonText = context.assets.open("original/data/levels.json")
                    .bufferedReader().use { it.readText() }
                val arr = JSONArray(jsonText)
                val parsed = ArrayList<RawNormalLevel>(arr.length())
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val lid = obj.optInt("levelId", i + 1)
                    val idsArr = obj.getJSONArray("ids")
                    val idsList = ArrayList<Int>(idsArr.length())
                    for (k in 0 until idsArr.length()) idsList.add(idsArr.getInt(k))
                    val marksArr = obj.optJSONArray("markIds")
                    val marksList = ArrayList<Int>(idsArr.length())
                    if (marksArr != null) {
                        for (k in 0 until marksArr.length()) marksList.add(marksArr.getInt(k))
                    }
                    parsed.add(RawNormalLevel(lid, idsList, marksList))
                }
                withContext(Dispatchers.Main) {
                    originalLevels.clear()
                    originalLevels.addAll(parsed)
                    loadLevel(currentLevelNumber)
                }
            }
        }
    }

    fun startPourAnimation(fromIdx: Int, toIdx: Int) {
        if (activePour != null) return
        val preTubes = tubes
        val outcome = WaterSortEngine.executePour(preTubes, fromIdx, toIdx, levelConfig.tubeCapacity)
        if (outcome.movedCount <= 0) return

        undoStack.add(preTubes)
        selectedTubeIndex = null
        hintMove = null
        stepCount++

        val pouredColorId = preTubes[fromIdx].layers.lastOrNull() ?: 1
        val preFromMystery = preTubes[fromIdx].mysteryIndices
        val postFromMystery = outcome.nextTubes[fromIdx].mysteryIndices
        val newlyRevealedSlot = (preFromMystery - postFromMystery).firstOrNull()

        val anim = ActivePourAnimation(
            fromIdx = fromIdx,
            toIdx = toIdx,
            colorId = pouredColorId,
            movedCount = outcome.movedCount,
            preFromCount = preTubes[fromIdx].layers.size,
            preToCount = preTubes[toIdx].layers.size,
            preTubes = preTubes,
            postTubes = outcome.nextTubes,
            completedTarget = outcome.completedTargetTube,
            revealedMysterySlot = newlyRevealedSlot
        )
        activePour = anim

        scope.launch {
            pourProgress.snapTo(0f)
            // Phase 1: Move bottle to target mouth & tilt around mouth pivot (0 -> 0.22)
            pourProgress.animateTo(
                targetValue = 0.22f,
                animationSpec = tween(durationMillis = 210, easing = FastOutSlowInEasing)
            )
            // Play authentic pour sound based on moved layer count
            val pourWav = when {
                outcome.movedCount >= 3 -> "pour_L_1.wav"
                outcome.movedCount == 2 -> "pour_M_1.wav"
                else -> "pour_S_1.wav"
            }
            audio.playSfx(pourWav)

            // Phase 2: Stream flows mouth-to-mouth, source drains at mouth, target rises with wave & splash (0.22 -> 0.78)
            val pourDuration = (480 + outcome.movedCount * 110).coerceAtMost(820)
            pourProgress.animateTo(
                targetValue = 0.78f,
                animationSpec = tween(durationMillis = pourDuration, easing = LinearEasing)
            )

            // Reveal mystery '?' slot if uncovered
            if (newlyRevealedSlot != null) {
                revealedMysteryTimestamps["$fromIdx-$newlyRevealedSlot"] = System.currentTimeMillis()
            }

            // Commit tube state at end of pour stream so cork & full celebration fire immediately
            tubes = outcome.nextTubes
            if (outcome.completedTargetTube) {
                completedTubeTimestamps[toIdx] = System.currentTimeMillis()
                audio.playSfx("pingzi_full1.wav")
            }

            // Phase 3: Return bottle to original slot (0.78 -> 1.00)
            audio.playSfx("pingzi_down.wav")
            pourProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 210, easing = FastOutSlowInEasing)
            )
            activePour = null

            // Check Victory or Deadlock (`DeadPlayable` / `shibai`)
            if (WaterSortEngine.isBoardFinished(tubes, levelConfig.tubeCapacity)) {
                delay(520)
                isVictory = true
                coins += 20
                winStreakCount = (winStreakCount + 1).coerceAtMost(5)
                audio.playSfx("game_win.wav")
                NextAiBackendClient.syncPlayerStateAsync(
                    playerId = "PLY_NEXTAI_001",
                    currentLevel = currentLevelNumber + 1,
                    coinsBalance = coins
                )
            } else {
                // Check if any valid move exists
                var hasAnyMove = false
                for (i in tubes.indices) {
                    for (j in tubes.indices) {
                        if (i != j && WaterSortEngine.canPour(tubes, i, j, levelConfig.tubeCapacity)) {
                            hasAnyMove = true
                            break
                        }
                    }
                    if (hasAnyMove) break
                }
                if (!hasAnyMove) {
                    isOutOfMoves = true
                    audio.playSfx("game_fail.wav")
                }
            }
        }
    }

    fun handleTubeClick(clickedIdx: Int) {
        if (isVictory || activePour != null) return
        val currentSelected = selectedTubeIndex
        if (currentSelected == null) {
            if (tubes[clickedIdx].layers.isNotEmpty() &&
                !WaterSortEngine.isTubeCompleted(tubes[clickedIdx], levelConfig.tubeCapacity)
            ) {
                selectedTubeIndex = clickedIdx
                audio.playSfx("pingzi_up.wav")
            } else {
                invalidShakeTubeIndex = clickedIdx
                audio.playSfx("pingzi_down.wav")
            }
            return
        }
        if (currentSelected == clickedIdx) {
            selectedTubeIndex = null
            audio.playSfx("pingzi_down.wav")
            return
        }
        if (WaterSortEngine.canPour(tubes, currentSelected, clickedIdx, levelConfig.tubeCapacity)) {
            startPourAnimation(currentSelected, clickedIdx)
        } else {
            if (tubes[clickedIdx].layers.isNotEmpty() &&
                !WaterSortEngine.isTubeCompleted(tubes[clickedIdx], levelConfig.tubeCapacity)
            ) {
                selectedTubeIndex = clickedIdx
                audio.playSfx("pingzi_up.wav")
            } else {
                invalidShakeTubeIndex = clickedIdx
                selectedTubeIndex = null
                audio.playSfx("pingzi_down.wav")
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF140A24))) {
        if (!inGameplay) {
            // ==================== UGUIPanel_Main + UGUIPanel_Navigation ====================
            Box(modifier = Modifier.fillMaxSize()) {
                AnimatedContent(
                    targetState = activeNavTab,
                    transitionSpec = {
                        (fadeIn(tween(220)) + scaleIn(initialScale = 0.96f, animationSpec = tween(220)))
                            .togetherWith(fadeOut(tween(180)))
                    },
                    label = "mainTabTransition"
                ) { tab ->
                    when (tab) {
                        MainNavTab.SHOP -> OriginalShopTab(
                            coins = coins,
                            onBuyCoins = { bonus ->
                                audio.playSfx("coin1.wav")
                                billingManager.purchaseCoinBundle(context as? Activity, bonus)
                            }
                        )
                        MainNavTab.RANK -> OriginalRankTab(
                            playerLevel = currentLevelNumber
                        )
                        MainNavTab.HOME -> OriginalHomeTab(
                            currentLevel = currentLevelNumber,
                            coins = coins,
                            lives = lives,
                            winStreak = winStreakCount,
                            globalTimeSec = globalTimeSec,
                            onOpenSettings = {
                                audio.playSfx("UIopen.wav")
                                activeModal = ActiveModal.SETTINGS
                            },
                            onOpenModal = { modal ->
                                audio.playSfx("UIopen.wav")
                                activeModal = modal
                            },
                            onStartLevel = {
                                audio.playSfx("game_entry.wav")
                                loadLevel(currentLevelNumber)
                                inGameplay = true
                            }
                        )
                        MainNavTab.JOURNEY -> OriginalJourneyTab(
                            currentLevel = currentLevelNumber,
                            onPlayLevel = {
                                audio.playSfx("game_entry.wav")
                                loadLevel(currentLevelNumber)
                                inGameplay = true
                            }
                        )
                        MainNavTab.CARD -> OriginalCardTab(
                            currentLevel = currentLevelNumber
                        )
                    }
                }

                // Bottom Navigation Bar (`UGUIPanel_Navigation` - 5 Tabs on `home_mainbg2.png`)
                OriginalBottomNavigationBar(
                    activeTab = activeNavTab,
                    onSelectTab = { tab ->
                        audio.playSfx("button_lick1.wav")
                        activeNavTab = tab
                    },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .background(Color(0xFF210D3F))
                        .navigationBarsPadding()
                )
            }
        } else {
            // ==================== GameUI (In-Game Gameplay Screen with Full Animations) ====================
            OriginalGameUIScreen(
                levelNumber = currentLevelNumber,
                stepCount = stepCount,
                tubes = tubes,
                capacity = levelConfig.tubeCapacity,
                selectedTubeIndex = selectedTubeIndex,
                hintMove = hintMove,
                activePour = activePour,
                pourProgress = pourProgress.value,
                globalTimeSec = globalTimeSec,
                levelAppearGeneration = levelAppearGeneration,
                invalidShakeTubeIndex = invalidShakeTubeIndex,
                newlyAddedBottleIndex = newlyAddedBottleIndex,
                completedTubeTimestamps = completedTubeTimestamps,
                revealedMysteryTimestamps = revealedMysteryTimestamps,
                isOutOfMoves = isOutOfMoves,
                rollbackCount = rollbackCount,
                tapHintCount = tapHintCount,
                addBottleCount = addBottleCount,
                onClearInvalidShake = { invalidShakeTubeIndex = null },
                onBackHome = {
                    audio.playSfx("button_lick1.wav")
                    inGameplay = false
                },
                onRestart = {
                    audio.playSfx("game_entry.wav")
                    loadLevel(currentLevelNumber)
                },
                onOpenSettings = {
                    audio.playSfx("UIopen.wav")
                    activeModal = ActiveModal.SETTINGS
                },
                onTubeClick = { idx -> handleTubeClick(idx) },
                onUseRollback = {
                    if (undoStack.isNotEmpty() && rollbackCount > 0 && activePour == null) {
                        audio.playSfx("waterback.wav")
                        tubes = undoStack.removeAt(undoStack.lastIndex)
                        rollbackCount--
                        selectedTubeIndex = null
                        hintMove = null
                        isOutOfMoves = false
                    }
                },
                onUseTapHint = {
                    if (tapHintCount > 0 && !isVictory && activePour == null) {
                        audio.playSfx("prop.wav")
                        val res = WaterSortEngine.solveBfs(tubes, levelConfig.tubeCapacity, maxStates = 6000)
                        val move = res.nextMove
                        if (move != null) {
                            tapHintCount--
                            hintMove = move
                            startPourAnimation(move.first, move.second)
                        }
                    }
                },
                onUseAddBottle = {
                    if (addBottleCount > 0 && tubes.size < 14 && !isVictory && activePour == null) {
                        audio.playSfx("prop.wav")
                        undoStack.add(tubes)
                        addBottleCount--
                        val newIdx = tubes.size
                        tubes = tubes + TubeState(
                            id = newIdx,
                            layers = emptyList(),
                            mysteryIndices = emptySet()
                        )
                        newlyAddedBottleIndex = newIdx
                        isOutOfMoves = false
                    }
                }
            )

            // ==================== GameresultUI (Victory Overlay with Chest, Duck, Fireworks & Flying Coins) ====================
            if (isVictory) {
                OriginalGameResultOverlay(
                    coins = coins,
                    nextLevelNumber = currentLevelNumber + 1,
                    globalTimeSec = globalTimeSec,
                    onCoinArrived = { audio.playSfx("coin1.wav") },
                    onGoHome = {
                        audio.playSfx("button_lick1.wav")
                        currentLevelNumber++
                        isVictory = false
                        inGameplay = false
                    },
                    onNextLevel = {
                        audio.playSfx("game_entry.wav")
                        currentLevelNumber++
                        loadLevel(currentLevelNumber)
                    }
                )
            }
        }

        // ==================== Original Popups (`SettingUI`, `TaskUI`, `DaliyChallengeUI`, etc.) ====================
        if (activeModal != ActiveModal.NONE) {
            OriginalPopupOverlay(
                modal = activeModal,
                musicEnabled = audio.musicEnabled,
                soundEnabled = audio.soundEnabled,
                vibrationEnabled = vibrationEnabled,
                winStreak = winStreakCount,
                currentLevel = currentLevelNumber,
                onToggleMusic = {
                    audio.playSfx("button_lick1.wav")
                    audio.updateMusic(!audio.musicEnabled)
                },
                onToggleSound = {
                    audio.soundEnabled = !audio.soundEnabled
                    audio.playSfx("button_lick1.wav")
                },
                onToggleVibration = {
                    audio.playSfx("button_lick1.wav")
                    vibrationEnabled = !vibrationEnabled
                },
                onPlayEventLevel = {
                    audio.playSfx("game_entry.wav")
                    activeModal = ActiveModal.NONE
                    loadLevel(currentLevelNumber)
                    inGameplay = true
                },
                onClose = {
                    audio.playSfx("button_lick1.wav")
                    activeModal = ActiveModal.NONE
                }
            )
        }
    }
}

/**
 * Exact `Bg_Home` screen from `UGUIPanel_Main` & `MainUI` with full ambient & Spine animations:
 * - Background: `textures/mainbg.png` + animated cauldron (`cauldron_guo1.png`, `cauldron_shui.png`),
 *   4-frame rising potion bubbles (`poison_bubble_1..4.png`), flickering wall torches (`Fire`), and moonlight glow
 * - Top bar: Avatar (`Head_1` + `Profile_hidebg`), `coin` pill, `life` pill, `SettingButton`
 * - Mid: `WinStreakButton` banner (`ui_winstreak_bg`), `Logo` (`Logo.png`, `Logo2.png`, `Logo3.png` + animated `Logo4` magic flask & rubber ducky),
 *   and floating left/right event icons
 * - Bottom: Pulsing `Levelbutton` (`ui_level_button.png`) with sweeping light sheen
 */
@Composable
private fun OriginalHomeTab(
    currentLevel: Int,
    coins: Int,
    lives: Int,
    winStreak: Int,
    globalTimeSec: Float,
    onOpenSettings: () -> Unit,
    onOpenModal: (ActiveModal) -> Unit,
    onStartLevel: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Full-screen original alchemy study background (`mainbg.png`)
        AssetSprite(
            path = "textures/mainbg.png",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // 2. Ambient Cauldron, Torch Fire, Moonlight & Poison_Bubble animations (`BgEffectRoot` / `MainUI` spine)
        val bubbleFrames = listOf(
            rememberAssetImage("sprites/poison_bubble_1.png"),
            rememberAssetImage("sprites/poison_bubble_2.png"),
            rememberAssetImage("sprites/poison_bubble_3.png"),
            rememberAssetImage("sprites/poison_bubble_4.png")
        )
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            // 4-frame `Poison_Bubble` blisters popping directly on the cauldron potion surface in `mainbg.png`
            val frameIdx1 = ((globalTimeSec * 4.5f).toInt()) % 4
            val frameIdx2 = (((globalTimeSec + 0.45f) * 4.5f).toInt()) % 4
            val frameIdx3 = (((globalTimeSec + 0.22f) * 3.8f).toInt()) % 4
            bubbleFrames[frameIdx1]?.let { bmp ->
                Image(
                    bitmap = bmp,
                    contentDescription = null,
                    modifier = Modifier
                        .size(32.dp)
                        .offset(x = (-30).dp, y = 18.dp)
                )
            }
            bubbleFrames[frameIdx2]?.let { bmp ->
                Image(
                    bitmap = bmp,
                    contentDescription = null,
                    modifier = Modifier
                        .size(26.dp)
                        .offset(x = 26.dp, y = 22.dp)
                )
            }
            bubbleFrames[frameIdx3]?.let { bmp ->
                Image(
                    bitmap = bmp,
                    contentDescription = null,
                    modifier = Modifier
                        .size(22.dp)
                        .offset(x = 2.dp, y = 14.dp)
                )
            }
        }

        // Ambient particles Canvas: Cauldron surface shimmer, floating magic orbs (`moyao`), Torch `Fire (1..3)` & `Moonlight`
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val cy = h * 0.525f

            // Seamless breathing glow over the cauldron's pink potion surface (no rectangular sprite seam)
            val cauldronPulse = 0.5f + 0.5f * sin(globalTimeSec * 3.2f)
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFF80AB).copy(alpha = 0.28f * cauldronPulse),
                        Color(0xFFEA80FC).copy(alpha = 0.12f * cauldronPulse),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = w * 0.24f
                ),
                topLeft = Offset(cx - w * 0.22f, cy - h * 0.035f),
                size = Size(w * 0.44f, h * 0.07f)
            )

            // Cauldron rising magic vapor & glowing spores (`moyao`)
            for (i in 0 until 14) {
                val seed = i * 1.37f
                val cycle = (globalTimeSec * (0.28f + (i % 4) * 0.06f) + seed) % 1f
                val bx = cx + sin(globalTimeSec * 1.8f + i * 2.1f) * (w * 0.16f) * (0.35f + cycle * 0.65f)
                val by = cy - cycle * (h * 0.26f)
                val alpha = sin(cycle * PI.toFloat()).coerceIn(0f, 1f) * 0.72f
                val radius = (5f + (i % 4) * 3.5f) * (1f - cycle * 0.35f)
                val orbColor = if (i % 2 == 0) Color(0xFFFF6BE6) else Color(0xFF9E5BFF)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = alpha), orbColor.copy(alpha = alpha * 0.7f), Color.Transparent),
                        center = Offset(bx, by),
                        radius = radius * 2.4f
                    ),
                    radius = radius * 2.4f,
                    center = Offset(bx, by)
                )
            }

            // Flickering Wall Torches (`Fire`, `Fire (1..3)`) & Window `Moonlight`
            val fireSpots = listOf(
                Offset(w * 0.08f, h * 0.26f),
                Offset(w * 0.82f, h * 0.31f),
                Offset(w * 0.88f, h * 0.27f)
            )
            fireSpots.forEachIndexed { idx, pos ->
                val flicker = 0.7f + 0.3f * sin(globalTimeSec * (9f + idx * 2.3f) + idx)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFFE57F).copy(alpha = 0.45f * flicker),
                            Color(0xFFFF6D00).copy(alpha = 0.22f * flicker),
                            Color.Transparent
                        ),
                        center = pos,
                        radius = 56f * flicker
                    ),
                    radius = 56f * flicker,
                    center = pos
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(bottom = 92.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Top Bar (`Top` - Avatar, Coin Pill, Life Pill, SettingButton)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Avatar (`Head_1` + `Profile_hidebg`)
                Box(
                    modifier = Modifier.size(52.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AssetSprite(
                        path = "sprites/Head_1.png",
                        modifier = Modifier.size(44.dp).clip(CircleShape)
                    )
                    AssetSprite(
                        path = "sprites/Profile_hidebg.png",
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Coin Pill (`coin` -> `mainui_coiniconbg.png` 9-sliced + `mainui_coinicon.png` + `mainui_addicon.png`)
                val coinScale = 1f + 0.04f * sin(globalTimeSec * 3.8f)
                Box(
                    modifier = Modifier.width(116.dp).height(38.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    NineSliceAssetSprite(
                        path = "sprites/${stringResource(R.string.asset_sprite_coin_pill_bg)}",
                        modifier = Modifier.fillMaxSize(),
                        sliceFraction = 0.40f,
                        horizontalOnly = true
                    )
                    AssetSprite(
                        path = "sprites/${stringResource(R.string.asset_sprite_coin_icon)}",
                        modifier = Modifier.size(40.dp).offset(x = (-4).dp).scale(coinScale)
                    )
                    CreamPillCounterText(
                        text = coins.toString(),
                        fontSize = 15.sp,
                        modifier = Modifier.align(Alignment.Center).padding(start = 10.dp, end = 12.dp)
                    )
                    AssetSprite(
                        path = "sprites/${stringResource(R.string.asset_sprite_add_icon)}",
                        modifier = Modifier.size(24.dp).align(Alignment.CenterEnd).offset(x = 4.dp)
                    )
                }

                // Life Pill (`life` -> `mainui_coiniconbg.png` 9-sliced + `mainui_lifeicon.png`)
                val heartScale = 1f + 0.05f * sin(globalTimeSec * 4.2f + 1f).coerceAtLeast(0f)
                Box(
                    modifier = Modifier.width(112.dp).height(38.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    NineSliceAssetSprite(
                        path = "sprites/${stringResource(R.string.asset_sprite_coin_pill_bg)}",
                        modifier = Modifier.fillMaxSize(),
                        sliceFraction = 0.40f,
                        horizontalOnly = true
                    )
                    AssetSprite(
                        path = "sprites/${stringResource(R.string.asset_sprite_life_icon)}",
                        modifier = Modifier.size(38.dp).offset(x = (-2).dp).scale(heartScale)
                    )
                    CreamPillCounterText(
                        text = "$lives/5",
                        fontSize = 15.sp,
                        modifier = Modifier.align(Alignment.Center).padding(start = 18.dp)
                    )
                }

                // SettingButton (`button1` + `icon_setting`)
                BouncySpriteButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.size(48.dp)
                ) {
                    AssetSprite(
                        path = "sprites/${stringResource(R.string.asset_sprite_hud_btn_bg)}",
                        modifier = Modifier.fillMaxSize()
                    )
                    AssetSprite(
                        path = "sprites/${stringResource(R.string.asset_sprite_icon_setting)}",
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            // 2. `WinStreakButton` Banner (`liansheng_mainbg.png` 9-sliced + `liansheng_jiesuan_jingdu3.png` timer + `liansheng_jingdubg.png` + `liansheng_jingdutiao.png`)
            BouncySpriteButton(
                onClick = { onOpenModal(ActiveModal.WIN_STREAK) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp)
                    .height(68.dp)
            ) {
                NineSliceAssetSprite(
                    path = "sprites/${stringResource(R.string.asset_sprite_winstreak_bg)}",
                    modifier = Modifier.fillMaxSize().padding(top = 6.dp),
                    sliceFraction = 0.40f,
                    horizontalOnly = true
                )
                // Top timer pill (`liansheng_jiesuan_jingdu3.png` + `Task_time.png`)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .width(96.dp)
                        .height(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    NineSliceAssetSprite(
                        path = "sprites/${stringResource(R.string.asset_sprite_winstreak_timer_bg)}",
                        modifier = Modifier.fillMaxSize(),
                        sliceFraction = 0.36f,
                        horizontalOnly = true
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        AssetSprite(path = "sprites/Task_time.png", modifier = Modifier.size(13.dp))
                        OutlinedGameText(
                            text = "23:59:42",
                            fontSize = 9.sp,
                            fillColor = colorResource(R.color.ui_text_gold),
                            strokeWidthPx = 4f
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val bottleBob = 2.5f * sin(globalTimeSec * 3.2f)
                    Box(
                        modifier = Modifier.size(48.dp).offset(y = bottleBob.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AssetSprite(
                            path = "sprites/${stringResource(R.string.asset_sprite_winstreak_icon_bg)}",
                            modifier = Modifier.size(44.dp)
                        )
                        AssetSprite(
                            path = "sprites/${stringResource(R.string.asset_sprite_winstreak_icon)}",
                            modifier = Modifier.size(42.dp)
                        )
                    }
                    Box(
                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp).height(28.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        NineSliceAssetSprite(
                            path = "sprites/${stringResource(R.string.asset_sprite_winstreak_prog_bg)}",
                            modifier = Modifier.fillMaxSize(),
                            sliceFraction = 0.40f,
                            horizontalOnly = true
                        )
                        val frac by animateFloatAsState(
                            targetValue = (winStreak.coerceIn(1, 5) / 5f),
                            animationSpec = tween(500),
                            label = "wsBarFill"
                        )
                        NineSliceAssetSprite(
                            path = "sprites/${stringResource(R.string.asset_sprite_winstreak_prog_fill)}",
                            modifier = Modifier
                                .fillMaxWidth(frac)
                                .height(20.dp)
                                .padding(horizontal = 4.dp),
                            sliceFraction = 0.38f,
                            horizontalOnly = true
                        )
                        OutlinedGameText(
                            text = "$winStreak / 5",
                            fontSize = 13.sp,
                            strokeWidthPx = 6f,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    val cardTilt = 5f * sin(globalTimeSec * 2.8f)
                    Box(modifier = Modifier.size(46.dp), contentAlignment = Alignment.Center) {
                        AssetSprite(
                            path = "sprites/card_jianglibg.png",
                            modifier = Modifier.size(42.dp)
                        )
                        AssetSprite(
                            path = "sprites/icon_card1.png",
                            modifier = Modifier.size(42.dp).rotate(cardTilt)
                        )
                    }
                }
            }

            // 3. Center Area with Animated `Logo` (`Logo`, `Logo2`, `Logo3` + `Logo4` Spine flask & duck) and Side Event Columns
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 10.dp)
            ) {
                // Center Top Animated `WATER SORT` Logo (`Mid -> Logo` from `MainUI`)
                val logoFloatY = 4f * sin(globalTimeSec * 2.2f)
                val flaskTilt = -10f + 6f * sin(globalTimeSec * 2.9f)
                val duckBobY = 2.5f * sin(globalTimeSec * 4.1f + 0.7f)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = logoFloatY.dp)
                        .width(214.dp)
                        .height(126.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AssetSprite(
                        path = "sprites/Logo.png",
                        modifier = Modifier.fillMaxSize()
                    )
                    AssetSprite(
                        path = "sprites/Logo2.png",
                        modifier = Modifier
                            .width(188.dp)
                            .height(66.dp)
                            .offset(x = (-10).dp, y = (-14).dp)
                    )
                    AssetSprite(
                        path = "sprites/Logo3.png",
                        modifier = Modifier
                            .width(124.dp)
                            .height(47.dp)
                            .offset(x = (-6).dp, y = 23.dp)
                    )
                    // `Logo4 -> SkeletonGraphic (logo)` (Back-to-front: `logo_pinzi` -> `logo_shui` -> `logo_yazi` -> glass highlight)
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .align(Alignment.CenterEnd)
                            .offset(x = 8.dp, y = (-4).dp)
                            .rotate(flaskTilt),
                        contentAlignment = Alignment.Center
                    ) {
                        // 1. Back layer: Opaque glass flask & wooden cork (`logo_pinzi.png`)
                        AssetSprite(
                            path = "sprites/logo_pinzi.png",
                            modifier = Modifier.fillMaxSize()
                        )
                        // 2. Middle-bottom layer: Sloshing pink potion inside flask belly (`logo_shui.png`)
                        AssetSprite(
                            path = "sprites/logo_shui.png",
                            modifier = Modifier
                                .size(44.dp)
                                .offset(x = (-1).dp, y = 9.dp)
                        )
                        // 3. Middle-top layer: Floating yellow rubber ducky on the potion surface (`logo_yazi.png`)
                        AssetSprite(
                            path = "sprites/logo_yazi.png",
                            modifier = Modifier
                                .size(25.dp)
                                .offset(x = (-1).dp, y = (-1f + duckBobY).dp)
                                .rotate(-flaskTilt * 0.55f)
                        )
                        // 4. Front layer: Clean specular glass highlight arc (without black pma box)
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawArc(
                                color = Color.White.copy(alpha = 0.55f),
                                startAngle = 195f,
                                sweepAngle = 55f,
                                useCenter = false,
                                topLeft = Offset(size.width * 0.22f, size.height * 0.34f),
                                size = Size(size.width * 0.56f, size.height * 0.48f),
                                style = Stroke(width = 3.5f)
                            )
                        }
                    }
                }

                // Left floating event buttons (`TaskRoot`, `EndlessGift`, `TimedChallenge`)
                Column(
                    modifier = Modifier.align(Alignment.TopStart).padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    HomeSideEventButton(
                        iconPath = "sprites/DC_icon.png",
                        label = "Task",
                        phaseOffset = 0f,
                        globalTimeSec = globalTimeSec,
                        onClick = { onOpenModal(ActiveModal.DAILY_TASK) }
                    )
                    HomeSideEventButton(
                        iconPath = "sprites/gift_icon.png",
                        label = "Gift",
                        phaseOffset = 1.2f,
                        globalTimeSec = globalTimeSec,
                        onClick = { onOpenModal(ActiveModal.DAILY_TASK) }
                    )
                    HomeSideEventButton(
                        iconPath = "sprites/Task_box1.png",
                        label = "Race",
                        phaseOffset = 2.4f,
                        globalTimeSec = globalTimeSec,
                        onClick = { onOpenModal(ActiveModal.TIMED_CHALLENGE) }
                    )
                }

                // Right floating event buttons (`DaliyChallenge`, `TowerClimb`)
                Column(
                    modifier = Modifier.align(Alignment.TopEnd).padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    HomeSideEventButton(
                        iconPath = "sprites/Taskicon_winlevel.png",
                        label = "Daily",
                        phaseOffset = 0.6f,
                        globalTimeSec = globalTimeSec,
                        onClick = { onOpenModal(ActiveModal.DAILY_CHALLENGE) }
                    )
                    HomeSideEventButton(
                        iconPath = "sprites/WorldTree_icon.png",
                        label = "Tree",
                        phaseOffset = 1.8f,
                        globalTimeSec = globalTimeSec,
                        onClick = { onOpenModal(ActiveModal.TOWER_CLIMB) }
                    )
                }
            }

            // 4. Bottom Big Green/Gold `Levelbutton` (`mainbutton1bg.png` + `mainbutton1.png` 9-sliced)
            val pulseScale = 1f + 0.038f * sin(globalTimeSec * 3.6f)
            BouncySpriteButton(
                onClick = onStartLevel,
                modifier = Modifier
                    .width(230.dp)
                    .height(106.dp)
                    .padding(bottom = 10.dp)
                    .scale(pulseScale)
            ) {
                NineSliceAssetSprite(
                    path = "sprites/${stringResource(R.string.asset_sprite_play_btn_frame)}",
                    modifier = Modifier.fillMaxSize(),
                    sliceFraction = 0.40f,
                    horizontalOnly = true
                )
                NineSliceAssetSprite(
                    path = "sprites/${stringResource(R.string.asset_sprite_play_btn_face)}",
                    modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 9.dp),
                    sliceFraction = 0.40f,
                    horizontalOnly = true
                )
                OutlinedGameText(
                    text = stringResource(R.string.home_play_level_format, currentLevel),
                    fontSize = 28.sp,
                    fillColor = colorResource(R.color.ui_text_white),
                    outlineColor = colorResource(R.color.ui_stroke_green_heavy),
                    strokeWidthPx = 7.5f
                )
            }
        }
    }
}

@Composable
private fun HomeSideEventButton(
    iconPath: String,
    label: String,
    phaseOffset: Float,
    globalTimeSec: Float,
    onClick: () -> Unit
) {
    val bobY = 3.5f * sin(globalTimeSec * 2.8f + phaseOffset)
    val iconWiggle = 4f * sin(globalTimeSec * 3.4f + phaseOffset)
    BouncySpriteButton(
        onClick = onClick,
        modifier = Modifier
            .size(72.dp)
            .offset(y = bobY.dp)
    ) {
        AssetSprite(
            path = "sprites/DC_button1.png",
            modifier = Modifier.size(64.dp)
        )
        AssetSprite(
            path = iconPath,
            modifier = Modifier
                .size(46.dp)
                .offset(y = (-6).dp)
                .rotate(iconWiggle)
        )
        // Red notification dot pulse
        AssetSprite(
            path = "sprites/reddot3.png",
            modifier = Modifier
                .size(20.dp)
                .align(Alignment.TopEnd)
                .offset(x = (-2).dp, y = 2.dp)
                .scale(1f + 0.12f * sin(globalTimeSec * 5f + phaseOffset))
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .width(64.dp)
                .height(24.dp),
            contentAlignment = Alignment.Center
        ) {
            AssetSprite(
                path = "sprites/DC_button2.png",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds
            )
            OutlinedGameText(
                text = label,
                fontSize = 11.sp,
                strokeWidthPx = 5.5f
            )
        }
    }
}

/**
 * Exact `UGUIPanel_Navigation` / `mianbutton` (5 bottom navigation tabs on `home_mainbg2.png` with animated selection bounce)
 */
@Composable
private fun OriginalBottomNavigationBar(
    activeTab: MainNavTab,
    onSelectTab: (MainNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(86.dp)
    ) {
        AssetSprite(
            path = "sprites/home_mainbg2.png",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val tabs = MainNavTab.entries
            tabs.forEachIndexed { idx, tab ->
                val isSelected = tab == activeTab
                val iconScale by animateFloatAsState(
                    targetValue = if (isSelected) 1.18f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                    label = "navIconScale"
                )
                val iconOffsetY by animateFloatAsState(
                    targetValue = if (isSelected) -6f else 0f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                    label = "navIconOffsetY"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onSelectTab(tab) }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        AssetSprite(
                            path = "sprites/home_selectbg.png",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.FillBounds
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        AssetSprite(
                            path = tab.iconSprite,
                            modifier = Modifier
                                .size(46.dp)
                                .offset(y = iconOffsetY.dp)
                                .scale(iconScale)
                        )
                        if (isSelected) {
                            OutlinedGameText(
                                text = tab.title,
                                fontSize = 12.sp,
                                fillColor = Color(0xFFFFF59D),
                                strokeWidthPx = 5.5f
                            )
                        }
                    }
                }
                if (idx < tabs.lastIndex) {
                    AssetSprite(
                        path = "sprites/home_mainbg3.png",
                        modifier = Modifier.width(2.dp).height(64.dp),
                        contentScale = ContentScale.FillBounds
                    )
                }
            }
        }
    }
}

/**
 * Exact `GameUI` Screen from `ui_hierarchy.txt` with full pouring stream, wave, splash, cork slam,
 * tutorial finger (`TeachFingerNew`), and `dead_spine` (`shibai`) animations.
 */
@Composable
private fun OriginalGameUIScreen(
    levelNumber: Int,
    stepCount: Int,
    tubes: List<TubeState>,
    capacity: Int,
    selectedTubeIndex: Int?,
    hintMove: Pair<Int, Int>?,
    activePour: ActivePourAnimation?,
    pourProgress: Float,
    globalTimeSec: Float,
    levelAppearGeneration: Int,
    invalidShakeTubeIndex: Int?,
    newlyAddedBottleIndex: Int?,
    completedTubeTimestamps: Map<Int, Long>,
    revealedMysteryTimestamps: Map<String, Long>,
    isOutOfMoves: Boolean,
    rollbackCount: Int,
    tapHintCount: Int,
    addBottleCount: Int,
    onClearInvalidShake: () -> Unit,
    onBackHome: () -> Unit,
    onRestart: () -> Unit,
    onOpenSettings: () -> Unit,
    onTubeClick: (Int) -> Unit,
    onUseRollback: () -> Unit,
    onUseTapHint: () -> Unit,
    onUseAddBottle: () -> Unit
) {
    // Track exact root positions of each bottle for the Bezier pour flight & WaterLine stream
    val bottleCenters = remember { mutableStateMapOf<Int, Offset>() }
    var playfieldOrigin by remember { mutableStateOf(Offset.Zero) }
    val density = LocalDensity.current

    Box(modifier = Modifier.fillMaxSize()) {
        // Original in-game background (`gamebg.png`)
        AssetSprite(
            path = "textures/gamebg.png",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Ambient floating stars (`star` / `star (1)` in `GameUI`)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            for (i in 0 until 10) {
                val sx = (w * ((i * 0.13f + 0.07f) % 0.92f))
                val sy = (h * (0.14f + (i * 0.08f) % 0.72f)) + 8f * sin(globalTimeSec * 1.6f + i)
                val alpha = (0.2f + 0.35f * sin(globalTimeSec * 2.7f + i * 1.7f)).coerceIn(0f, 0.6f)
                drawCircle(
                    color = Color(0xFFFFF59D).copy(alpha = alpha),
                    radius = 3.5f + (i % 3) * 1.5f,
                    center = Offset(sx, sy)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. Top Bar (`Top` - BackButton, RestartButton, LevelNumber, SettingButton)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.align(Alignment.CenterStart),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BouncySpriteButton(
                        onClick = onBackHome,
                        modifier = Modifier.size(48.dp)
                    ) {
                        AssetSprite(
                            path = "sprites/button1.png",
                            modifier = Modifier.fillMaxSize()
                        )
                        AssetSprite(
                            path = "sprites/icon_back.png",
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    BouncySpriteButton(
                        onClick = onRestart,
                        modifier = Modifier.size(48.dp)
                    ) {
                        AssetSprite(
                            path = "sprites/button1.png",
                            modifier = Modifier.fillMaxSize()
                        )
                        AssetSprite(
                            path = "sprites/icon_restart2.png",
                            modifier = Modifier.size(25.dp)
                        )
                    }
                }

                // Center `LevelNumber` badge (`tongyong_levelbg.png` 9-sliced original sprite)
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .width(148.dp)
                        .height(46.dp),
                    contentAlignment = Alignment.Center
                ) {
                    NineSliceAssetSprite(
                        path = "sprites/${stringResource(R.string.asset_sprite_game_level_pill)}",
                        modifier = Modifier.fillMaxSize(),
                        sliceFraction = 0.38f,
                        horizontalOnly = true
                    )
                    OutlinedGameText(
                        text = stringResource(R.string.game_level_format, levelNumber),
                        fontSize = 20.sp,
                        fillColor = colorResource(R.color.ui_text_gold),
                        outlineColor = colorResource(R.color.ui_stroke_purple_heavy),
                        strokeWidthPx = 6.5f
                    )
                }

                // Right `SettingButton` (`Btn_Setting`)
                BouncySpriteButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(48.dp)
                ) {
                    AssetSprite(
                        path = "sprites/button1.png",
                        modifier = Modifier.fillMaxSize()
                    )
                    AssetSprite(
                        path = "sprites/icon_setting.png",
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            // 2. Center Playfield (`PipeManager` - 1 or 2 rows of authentic `Pipe` bottles + Pour Stream Overlay)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 12.dp)
                    .onGloballyPositioned { coords ->
                        playfieldOrigin = coords.positionInRoot()
                    },
                contentAlignment = Alignment.Center
            ) {
                val displayTubes = activePour?.preTubes ?: tubes
                val total = displayTubes.size
                val topRowCount = if (total <= 5) total else (total + 1) / 2
                val topRow = displayTubes.take(topRowCount)
                val bottomRow = displayTubes.drop(topRowCount)
                val bottleWidth: Dp = when {
                    topRowCount <= 4 -> 64.dp
                    topRowCount == 5 -> 56.dp
                    else -> 48.dp
                }
                val bottleHeight: Dp = bottleWidth * 2.94f
                val bottleWidthPx = with(density) { bottleWidth.toPx() }
                val bottleHeightPx = with(density) { bottleHeight.toPx() }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(26.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        topRow.forEachIndexed { idx, tube ->
                            OriginalPipeBottleView(
                                tubeIndex = idx,
                                tube = tube,
                                capacity = capacity,
                                isSelected = selectedTubeIndex == idx,
                                isHinted = hintMove?.first == idx || hintMove?.second == idx,
                                activePour = activePour,
                                pourProgress = pourProgress,
                                srcCenter = bottleCenters[activePour?.fromIdx ?: -1],
                                dstCenter = bottleCenters[activePour?.toIdx ?: -1],
                                globalTimeSec = globalTimeSec,
                                levelAppearGeneration = levelAppearGeneration,
                                isInvalidShake = invalidShakeTubeIndex == idx,
                                isNewlyAdded = newlyAddedBottleIndex == idx,
                                completedAtMs = completedTubeTimestamps[idx],
                                revealedMysteryTimestamps = revealedMysteryTimestamps,
                                onClearInvalidShake = onClearInvalidShake,
                                onPositionedCenter = { center -> bottleCenters[idx] = center },
                                width = bottleWidth,
                                height = bottleHeight,
                                onClick = { onTubeClick(idx) }
                            )
                        }
                    }
                    if (bottomRow.isNotEmpty()) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            bottomRow.forEachIndexed { bIdx, tube ->
                                val realIdx = topRowCount + bIdx
                                OriginalPipeBottleView(
                                    tubeIndex = realIdx,
                                    tube = tube,
                                    capacity = capacity,
                                    isSelected = selectedTubeIndex == realIdx,
                                    isHinted = hintMove?.first == realIdx || hintMove?.second == realIdx,
                                    activePour = activePour,
                                    pourProgress = pourProgress,
                                    srcCenter = bottleCenters[activePour?.fromIdx ?: -1],
                                    dstCenter = bottleCenters[activePour?.toIdx ?: -1],
                                    globalTimeSec = globalTimeSec,
                                    levelAppearGeneration = levelAppearGeneration,
                                    isInvalidShake = invalidShakeTubeIndex == realIdx,
                                    isNewlyAdded = newlyAddedBottleIndex == realIdx,
                                    completedAtMs = completedTubeTimestamps[realIdx],
                                    revealedMysteryTimestamps = revealedMysteryTimestamps,
                                    onClearInvalidShake = onClearInvalidShake,
                                    onPositionedCenter = { center -> bottleCenters[realIdx] = center },
                                    width = bottleWidth,
                                    height = bottleHeight,
                                    onClick = { onTubeClick(realIdx) }
                                )
                            }
                        }
                    }
                }

                // WaterLine Pouring Stream + Splash Droplets Overlay (`WaterLineControl` — Mouth-to-Mouth)
                val xmlPalette = rememberXmlLiquidPalette()
                if (activePour != null && pourProgress in 0.18f..0.82f) {
                    val srcRoot = bottleCenters[activePour.fromIdx]
                    val dstRoot = bottleCenters[activePour.toIdx]
                    if (dstRoot != null) {
                        val dstLocal = dstRoot - playfieldOrigin
                        val pourFromLeft = (srcRoot?.x ?: dstRoot.x) <= dstRoot.x
                        val sideSign = if (pourFromLeft) -1f else 1f
                        val topExtraPx = with(density) { 24.dp.toPx() }
                        val dual = xmlPalette[activePour.colorId]
                            ?: ORIGINAL_COLOR_CONFIG[activePour.colorId]
                            ?: LiquidDualColor(Color(0xFF129AD5), Color(0xFF23ACE7))
                        val pourPhase = ((pourProgress - 0.22f) / 0.56f).coerceIn(0f, 1f)

                        Canvas(modifier = Modifier.fillMaxSize().zIndex(25f)) {
                            // Exact mouth rim Y and bottom Y of the upright target bottle
                            val dstMouthY = dstLocal.y - bottleHeightPx * 0.5f + topExtraPx * 0.5f
                            val dstBottomY = dstLocal.y + bottleHeightPx * 0.5f + topExtraPx * 0.5f
                            // Stream starts right at the tilted source bottle's mouth lip (`spoutX, spoutY`) and enters target mouth (`streamX`)
                            val spoutX = dstLocal.x + sideSign * (bottleWidthPx * 0.14f)
                            val spoutY = dstMouthY - bottleHeightPx * 0.028f
                            val streamX = dstLocal.x + sideSign * (bottleWidthPx * 0.04f)
                            val streamTopY = dstMouthY - bottleHeightPx * 0.01f
                            val bottomPad = bottleHeightPx * 0.055f
                            val topPad = bottleHeightPx * 0.19f
                            val usableH = bottleHeightPx - topPad - bottomPad
                            val slotH = usableH / capacity.toFloat()
                            val currentTargetFillUnits = activePour.preToCount + activePour.movedCount * pourPhase
                            val surfaceY = dstBottomY - bottomPad - currentTargetFillUnits * slotH

                            val streamWidth = (bottleWidthPx * 0.135f) * (0.90f + 0.10f * sin(globalTimeSec * 28f))
                            // Curved pouring arc connecting the source mouth opening directly into the target mouth stream
                            val arcPath = Path().apply {
                                moveTo(spoutX, spoutY)
                                quadraticBezierTo(
                                    streamX,
                                    spoutY,
                                    streamX,
                                    streamTopY + streamWidth
                                )
                            }
                            drawPath(
                                path = arcPath,
                                color = dual.bodyColor,
                                style = Stroke(width = streamWidth, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                            )
                            // Outer vertical stream bodyColor
                            drawRoundRect(
                                color = dual.bodyColor,
                                topLeft = Offset(streamX - streamWidth * 0.5f, streamTopY),
                                size = Size(streamWidth, (surfaceY - streamTopY).coerceAtLeast(10f)),
                                cornerRadius = CornerRadius(streamWidth * 0.5f, streamWidth * 0.5f)
                            )
                            // Inner highlight topColor
                            drawRoundRect(
                                color = dual.topColor.copy(alpha = 0.85f),
                                topLeft = Offset(streamX - streamWidth * 0.22f, streamTopY),
                                size = Size(streamWidth * 0.44f, (surfaceY - streamTopY).coerceAtLeast(10f)),
                                cornerRadius = CornerRadius(streamWidth * 0.25f, streamWidth * 0.25f)
                            )

                            // Surface ripple ring (`bowen`) & splash droplets (`shuihua1..5`) at impact point
                            val rippleW = bottleWidthPx * (0.42f + 0.18f * sin(globalTimeSec * 22f))
                            drawOval(
                                color = Color.White.copy(alpha = 0.65f),
                                topLeft = Offset(dstLocal.x - rippleW * 0.5f, surfaceY - 5f),
                                size = Size(rippleW, 10f),
                                style = Stroke(width = 2.5f)
                            )
                            for (d in 0 until 6) {
                                val angle = -PI.toFloat() * (0.15f + (d / 5f) * 0.7f)
                                val dist = (8f + ((globalTimeSec * 90f + d * 17f) % 22f))
                                val dx = streamX + cos(angle) * dist
                                val dy = surfaceY + sin(angle) * dist * 0.85f
                                drawCircle(
                                    color = dual.topColor,
                                    radius = 3.5f,
                                    center = Offset(dx, dy)
                                )
                            }
                        }
                    }
                }

                // Tutorial Pointing Hand (`TeachFingerNew` / `hand_pointer.png` + `hand_circle.png`)
                val activeGuideMove = hintMove ?: if (levelNumber == 1 && stepCount == 0 && displayTubes.size >= 2) {
                    if (selectedTubeIndex == 0) Pair(0, 1) else Pair(0, 0)
                } else null

                if (activeGuideMove != null && activePour == null) {
                    val targetIdx = if (selectedTubeIndex == activeGuideMove.first) activeGuideMove.second else activeGuideMove.first
                    val targetCenter = bottleCenters[targetIdx]
                    if (targetCenter != null) {
                        val localPos = targetCenter - playfieldOrigin
                        val tapBob = 10f * sin(globalTimeSec * 5.2f)
                        val ringScale = 0.7f + 0.45f * ((globalTimeSec * 1.6f) % 1f)
                        val ringAlpha = 1f - ((globalTimeSec * 1.6f) % 1f)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .zIndex(30f)
                        ) {
                            AssetSprite(
                                path = "sprites/hand_circle.png",
                                modifier = Modifier
                                    .size(56.dp)
                                    .offset {
                                        IntOffset(
                                            (localPos.x - 28.dp.toPx()).roundToInt(),
                                            (localPos.y - 28.dp.toPx()).roundToInt()
                                        )
                                    }
                                    .scale(ringScale)
                                    .alpha(ringAlpha)
                            )
                            AssetSprite(
                                path = "sprites/hand_pointer.png",
                                modifier = Modifier
                                    .size(64.dp)
                                    .offset {
                                        IntOffset(
                                            (localPos.x - 10.dp.toPx()).roundToInt(),
                                            (localPos.y + tapBob.dp.toPx()).roundToInt()
                                        )
                                    }
                            )
                        }
                    }
                }

                // Deadlock / Out-of-Moves Wizard Cat Overlay (`dead_spine` / `SkeletonGraphic (shibai)`)
                if (isOutOfMoves && activePour == null) {
                    val catBob = 4f * sin(globalTimeSec * 3f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.92f)
                            .background(Color(0xD9160B28), RoundedCornerShape(24.dp))
                            .border(2.dp, Color(0xFFFFB74D), RoundedCornerShape(24.dp))
                            .padding(16.dp)
                            .zIndex(40f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier.size(136.dp).offset(y = catBob.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                AssetSprite(
                                    path = "sprites/fail_cat_head.png",
                                    modifier = Modifier
                                        .size(124.dp)
                                        .rotate(3f * sin(globalTimeSec * 2.5f))
                                )
                                // Animated cat eye pupils inside the eye sockets of `fail_cat_head.png`
                                Canvas(modifier = Modifier.size(124.dp)) {
                                    val lookX = 2.5f * sin(globalTimeSec * 2.5f)
                                    drawCircle(
                                        color = Color(0xFF23113A),
                                        radius = size.width * 0.055f,
                                        center = Offset(size.width * 0.37f + lookX, size.height * 0.69f)
                                    )
                                    drawCircle(
                                        color = Color(0xFF23113A),
                                        radius = size.width * 0.055f,
                                        center = Offset(size.width * 0.59f + lookX, size.height * 0.69f)
                                    )
                                }
                                AssetSprite(
                                    path = "sprites/teach_cha.png",
                                    modifier = Modifier
                                        .size(38.dp)
                                        .align(Alignment.BottomEnd)
                                        .offset(x = (-4).dp, y = (-4).dp)
                                )
                            }
                            Text(
                                text = "No More Moves! Use +1 Bottle or Undo",
                                style = gameOutlineTextStyle.copy(fontSize = 16.sp, color = Color(0xFFFFE082)),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // 3. Bottom Booster Bar (`Bottom` - `PropRollback`, `PropTap`, `PropAddBottle`)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(36.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OriginalBoosterButton(
                    iconPath = "sprites/icon_PropRollback.png",
                    count = rollbackCount,
                    highlightPulse = isOutOfMoves,
                    globalTimeSec = globalTimeSec,
                    onClick = onUseRollback
                )
                OriginalBoosterButton(
                    iconPath = "sprites/icon_PropFaucet.png",
                    count = tapHintCount,
                    highlightPulse = false,
                    globalTimeSec = globalTimeSec,
                    onClick = onUseTapHint
                )
                OriginalBoosterButton(
                    iconPath = "sprites/icon_PropAddBottle.png",
                    count = addBottleCount,
                    highlightPulse = isOutOfMoves,
                    globalTimeSec = globalTimeSec,
                    onClick = onUseAddBottle
                )
            }
        }
    }
}

/**
 * Authentic Animated `Pipe` Bottle Renderer (`PipeControl` + `res_spine.atlas`):
 * - Staggered entrance pop-in (`AppearPlayable`)
 * - Smooth selection lift (`pingzi_up`) & invalid move shake + `teach_cha.png`
 * - Full Bezier flight & tilt rotation when pouring (`activePour.fromIdx == tubeIndex`)
 * - Real-time draining (`fromIdx`) and rising (`toIdx`) liquid levels with animated sine-wave meniscus
 * - Cork slam bounce (`bottle_pingzi_pinggai2.png`) + rising bubbles (`FX_qipao`) + confetti burst (`FX_full`) on completion
 * - Mystery `?` (`wenhao.png`) pop-and-dissolve reveal animation
 */
@Composable
private fun OriginalPipeBottleView(
    tubeIndex: Int,
    tube: TubeState,
    capacity: Int,
    isSelected: Boolean,
    isHinted: Boolean,
    activePour: ActivePourAnimation?,
    pourProgress: Float,
    srcCenter: Offset?,
    dstCenter: Offset?,
    globalTimeSec: Float,
    levelAppearGeneration: Int,
    isInvalidShake: Boolean,
    isNewlyAdded: Boolean,
    completedAtMs: Long?,
    revealedMysteryTimestamps: Map<String, Long>,
    onClearInvalidShake: () -> Unit,
    onPositionedCenter: (Offset) -> Unit,
    width: Dp,
    height: Dp,
    onClick: () -> Unit
) {
    val density = LocalDensity.current
    val widthPx = with(density) { width.toPx() }
    val heightPx = with(density) { height.toPx() }

    // 1. Staggered Level Entrance / Add-Bottle Pop-In Animation (`AppearPlayable` / `FX_add`)
    val appearScale = remember(levelAppearGeneration, isNewlyAdded) { Animatable(0.1f) }
    LaunchedEffect(levelAppearGeneration, isNewlyAdded) {
        if (!isNewlyAdded) {
            delay((tubeIndex * 38L).coerceAtMost(320L))
        }
        appearScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    // 2. Invalid Move Shake Animation + `teach_cha.png` flash
    val shakeOffset = remember { Animatable(0f) }
    var showInvalidCross by remember { mutableStateOf(false) }
    LaunchedEffect(isInvalidShake) {
        if (isInvalidShake) {
            showInvalidCross = true
            for (step in listOf(-10f, 10f, -7f, 7f, -3f, 0f)) {
                shakeOffset.animateTo(step, tween(38))
            }
            delay(180)
            showInvalidCross = false
            onClearInvalidShake()
        }
    }

    // 3. Selection Lift Animation (`Up_Time`, `Up_Hight`)
    val liftY by animateFloatAsState(
        targetValue = if (isSelected) -24f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "bottleLift"
    )

    // 4. Cork Slam Animation (`pingzi_pinggai2`) when completed
    val isCompleted = (WaterSortEngine.isTubeCompleted(tube, capacity) &&
        (activePour == null || activePour.toIdx != tubeIndex || pourProgress >= 0.76f)) ||
        (activePour != null && activePour.toIdx == tubeIndex && activePour.completedTarget && pourProgress >= 0.76f)
    val corkDropProgress by animateFloatAsState(
        targetValue = if (isCompleted) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "corkSlam"
    )

    // 5. Calculate Pouring Flight Offset & Mouth-Pivot Tilt Angle (`Preparing` -> `Pouring` -> `Returning`)
    // Rotating around the bottle's MOUTH (`mouthPivotFractionY`) keeps the two bottle mouths adjacent (`2 miệng lọ kề nhau`)!
    val isPouringSource = activePour?.fromIdx == tubeIndex
    val isPouringTarget = activePour?.toIdx == tubeIndex
    val topExtraPx = with(density) { 24.dp.toPx() }
    val mouthPivotFractionY = (topExtraPx + heightPx * 0.035f) / (heightPx + topExtraPx)

    var flightDx = 0f
    var flightDy = 0f
    var tiltDegrees = 0f

    if (isPouringSource && srcCenter != null && dstCenter != null) {
        val pourFromLeft = srcCenter.x <= dstCenter.x
        val sideSign = if (pourFromLeft) -1f else 1f
        // Position the source bottle's mouth directly adjacent to the edge of the target bottle's mouth (`2 miệng lọ kề nhau`)
        val targetMouthOffsetX = (dstCenter.x - srcCenter.x) + sideSign * (widthPx * 0.30f)
        val targetMouthOffsetY = (dstCenter.y - srcCenter.y) - (heightPx * 0.045f)

        when {
            pourProgress < 0.22f -> {
                val t = (pourProgress / 0.22f).coerceIn(0f, 1f)
                val smoothT = t * t * (3f - 2f * t)
                flightDx = targetMouthOffsetX * smoothT
                // Parabolic arc lift so the bottle clears neighbors on its way to the target mouth
                flightDy = targetMouthOffsetY * smoothT - sin(smoothT * PI.toFloat()) * (heightPx * 0.18f)
                tiltDegrees = (-sideSign) * (68f * smoothT)
            }
            pourProgress <= 0.78f -> {
                val pourT = ((pourProgress - 0.22f) / 0.56f).coerceIn(0f, 1f)
                flightDx = targetMouthOffsetX
                flightDy = targetMouthOffsetY
                tiltDegrees = (-sideSign) * (68f + 14f * pourT)
            }
            else -> {
                val retT = ((pourProgress - 0.78f) / 0.22f).coerceIn(0f, 1f)
                val rem = 1f - retT * retT * (3f - 2f * retT)
                flightDx = targetMouthOffsetX * rem
                flightDy = targetMouthOffsetY * rem
                tiltDegrees = (-sideSign) * (82f * rem)
            }
        }
    }

    val questionBmp = rememberAssetImage("sprites/wenhao.png")
    val xmlPalette = rememberXmlLiquidPalette()

    Box(
        modifier = Modifier
            .width(width)
            .height(height + 24.dp)
            .zIndex(if (isPouringSource) 20f else if (isSelected) 10f else 1f)
            .onGloballyPositioned { coords ->
                val pos = coords.positionInRoot()
                onPositionedCenter(
                    Offset(
                        pos.x + coords.size.width * 0.5f,
                        pos.y + coords.size.height * 0.5f
                    )
                )
            }
            .offset {
                IntOffset(
                    x = (flightDx + with(density) { shakeOffset.value.dp.toPx() }).roundToInt(),
                    y = (flightDy + with(density) { liftY.dp.toPx() }).roundToInt()
                )
            }
            .graphicsLayer {
                transformOrigin = TransformOrigin(0.5f, mouthPivotFractionY)
                scaleX = appearScale.value
                scaleY = appearScale.value
                rotationZ = tiltDegrees
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .width(width)
                .height(height),
            contentAlignment = Alignment.Center
        ) {
            // 1. Original glass bottle back/outline (`bottle_ping.png`)
            AssetSprite(
                path = "sprites/bottle_ping.png",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds
            )

            // 2. Animated Liquid Layers + Wave Meniscus + Rising Completion Bubbles + Confetti Burst
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val leftPad = w * 0.095f
                val innerW = w - leftPad * 2f
                val bottomPad = h * 0.055f
                val topPad = h * 0.19f
                val usableH = h - topPad - bottomPad
                val slotH = usableH / capacity.toFloat()
                val lipH = (slotH * 0.24f).coerceAtLeast(6f)

                val pourPhase = if (activePour != null) {
                    ((pourProgress - 0.22f) / 0.56f).coerceIn(0f, 1f)
                } else 0f

                // Compute effective layers + animated top fractional layer during pouring
                val baseLayers = when {
                    isPouringSource && activePour != null -> {
                        tube.layers.dropLast(activePour.movedCount)
                    }
                    else -> tube.layers
                }

                // When the source bottle tilts to pour, gravity shifts the internal liquid column up to the bottle mouth
                // (`y = h * 0.03f`) so the liquid flows continuously from the mouth lip into the target mouth!
                val remPourUnits = if (isPouringSource && activePour != null) {
                    (activePour.movedCount * (1f - pourPhase)).coerceAtLeast(0f)
                } else 0f
                val totalSourceUnits = baseLayers.size + remPourUnits
                val tiltFraction = (kotlin.math.abs(tiltDegrees) / 68f).coerceIn(0f, 1f)
                val uprightTopY = h - bottomPad - totalSourceUnits * slotH
                val mouthShiftY = if (isPouringSource && totalSourceUnits > 0.01f) {
                    ((h * 0.03f) - uprightTopY) * tiltFraction
                } else 0f

                // Exact interior contour of `bottle_ping.png` (narrow neck -> curved shoulder -> cylindrical body -> rounded bottom)
                val bottleInteriorClipPath = Path().apply {
                    moveTo(w * 0.33f, h * 0.02f)
                    lineTo(w * 0.67f, h * 0.02f)
                    lineTo(w * 0.67f, h * 0.09f)
                    cubicTo(
                        w * 0.67f, h * 0.135f,
                        w - leftPad, h * 0.145f,
                        w - leftPad, topPad
                    )
                    lineTo(w - leftPad, h - bottomPad - innerW * 0.35f)
                    quadraticBezierTo(
                        w - leftPad, h - bottomPad,
                        w * 0.5f, h - bottomPad
                    )
                    quadraticBezierTo(
                        leftPad, h - bottomPad,
                        leftPad, h - bottomPad - innerW * 0.35f
                    )
                    lineTo(leftPad, topPad)
                    cubicTo(
                        leftPad, h * 0.145f,
                        w * 0.33f, h * 0.135f,
                        w * 0.33f, h * 0.09f
                    )
                    close()
                }

                clipPath(bottleInteriorClipPath) {
                    // Draw stable base layers
                    baseLayers.forEachIndexed { idx, colorId ->
                        val isMystery = tube.mysteryIndices.contains(idx)
                        val dual = if (isMystery) {
                            LiquidDualColor(Color(0xFF2B2D3C), Color(0xFF45485E))
                        } else {
                            xmlPalette[colorId]
                                ?: ORIGINAL_COLOR_CONFIG[colorId]
                                ?: LiquidDualColor(Color(0xFF129AD5), Color(0xFF23ACE7))
                        }
                        val topY = (h - bottomPad - (idx + 1) * slotH) + mouthShiftY
                        val isTopMostVisible = idx == baseLayers.lastIndex &&
                            !isPouringSource && !isPouringTarget

                        drawRect(
                            color = dual.bodyColor,
                            topLeft = Offset(leftPad, topY),
                            size = Size(innerW, slotH + 2f)
                        )

                        val nextIsDifferentOrEmpty = isTopMostVisible ||
                            tube.mysteryIndices.contains(idx + 1) != isMystery ||
                            (isMystery && idx < baseLayers.lastIndex)
                        if (nextIsDifferentOrEmpty) {
                            val waveOffset = if (isTopMostVisible && isSelected) {
                                2.5f * sin(globalTimeSec * 6f + tubeIndex)
                            } else 0f
                            drawOval(
                                color = dual.topColor,
                                topLeft = Offset(leftPad, topY - lipH * 0.45f + waveOffset),
                                size = Size(innerW, lipH)
                            )
                        }
                    }

                    // Draw animated draining layer in pouring source bottle clipped strictly inside the glass neck & mouth!
                    if (isPouringSource && activePour != null && remPourUnits > 0.02f) {
                        val dual = xmlPalette[activePour.colorId]
                            ?: ORIGINAL_COLOR_CONFIG[activePour.colorId]
                            ?: LiquidDualColor(Color(0xFF129AD5), Color(0xFF23ACE7))
                        val baseUnits = baseLayers.size.toFloat()
                        val drainH = remPourUnits * slotH
                        val topY = (h - bottomPad - baseUnits * slotH - drainH) + mouthShiftY
                        drawRect(
                            color = dual.bodyColor,
                            topLeft = Offset(leftPad, topY),
                            size = Size(innerW, drainH + 3f)
                        )
                        drawOval(
                            color = dual.topColor,
                            topLeft = Offset(leftPad, topY - lipH * 0.4f),
                            size = Size(innerW, lipH * 0.85f)
                        )
                    }

                    // Draw animated rising layer + sine wave meniscus in target bottle (`WaterUping` / `spine_wave`)
                    if (isPouringTarget && activePour != null && pourPhase > 0.01f) {
                        val addedUnits = activePour.movedCount * pourPhase
                        val dual = xmlPalette[activePour.colorId]
                            ?: ORIGINAL_COLOR_CONFIG[activePour.colorId]
                            ?: LiquidDualColor(Color(0xFF129AD5), Color(0xFF23ACE7))
                        val baseUnits = baseLayers.size.toFloat()
                        val fillH = addedUnits * slotH
                        val topY = h - bottomPad - baseUnits * slotH - fillH
                        drawRect(
                            color = dual.bodyColor,
                            topLeft = Offset(leftPad, topY),
                            size = Size(innerW, fillH + 2f)
                        )
                        // Wavy surface meniscus (`shui1..3`)
                        val waveAmp = 4f * sin(pourPhase * PI.toFloat())
                        val wavePath = Path().apply {
                            moveTo(leftPad, topY + lipH * 0.4f)
                            val steps = 12
                            for (s in 0..steps) {
                                val fx = s / steps.toFloat()
                                val px = leftPad + innerW * fx
                                val py = topY + sin(fx * PI.toFloat() * 2f + globalTimeSec * 18f) * waveAmp
                                lineTo(px, py)
                            }
                            lineTo(leftPad + innerW, topY + lipH * 0.6f)
                            lineTo(leftPad, topY + lipH * 0.6f)
                            close()
                        }
                        drawPath(wavePath, color = dual.topColor)
                        drawOval(
                            color = dual.topColor,
                            topLeft = Offset(leftPad, topY - lipH * 0.4f),
                            size = Size(innerW, lipH)
                        )
                    }
                }

                // Rising Bubbles (`FX_qipao`) & Confetti Burst (`FX_full`) when bottle is completed
                if (isCompleted) {
                    for (b in 0 until 8) {
                        val bCycle = ((globalTimeSec * (0.65f + (b % 3) * 0.18f) + b * 0.21f) % 1f)
                        val bx = leftPad + innerW * (0.2f + ((b * 0.17f) % 0.6f)) + 3f * sin(globalTimeSec * 5f + b)
                        val by = (h - bottomPad) - bCycle * usableH
                        drawCircle(
                            color = Color.White.copy(alpha = (1f - bCycle) * 0.55f),
                            radius = 2.5f + (b % 3) * 1.3f,
                            center = Offset(bx, by)
                        )
                    }
                }

                // Confetti burst for 1.2s right after completing the bottle
                if (completedAtMs != null) {
                    val elapsedSec = ((System.currentTimeMillis() - completedAtMs) / 1000f)
                    if (elapsedSec in 0f..1.25f) {
                        val t = elapsedSec / 1.25f
                        val confettiColors = listOf(
                            Color(0xFFFFEA00), Color(0xFFFF4081), Color(0xFF00E5FF),
                            Color(0xFF69F0AE), Color(0xFFFF9100), Color(0xFFE040FB)
                        )
                        for (p in 0 until 20) {
                            val angle = -PI.toFloat() * (0.12f + (p / 19f) * 0.76f)
                            val speed = 65f + (p % 5) * 28f
                            val px = w * 0.5f + cos(angle) * speed * t
                            val py = topPad + sin(angle) * speed * t + 110f * t * t
                            val pAlpha = (1f - t).coerceIn(0f, 1f)
                            drawCircle(
                                color = confettiColors[p % confettiColors.size].copy(alpha = pAlpha),
                                radius = 4.2f * (1f - t * 0.3f),
                                center = Offset(px, py)
                            )
                        }
                    }
                }

                if (isHinted) {
                    val hintAlpha = 0.55f + 0.45f * sin(globalTimeSec * 6f)
                    drawRoundRect(
                        color = Color(0xFFFFEA00).copy(alpha = hintAlpha),
                        topLeft = Offset(2f, 2f),
                        size = Size(w - 4f, h - 4f),
                        cornerRadius = CornerRadius(w * 0.4f, w * 0.4f),
                        style = Stroke(width = 4f)
                    )
                }
            }

            // 3. Mystery `?` icons (`wenhao.png`) on masked slots (`MarksRoot`) + Pop Reveal (`FX_wenhao`)
            if (questionBmp != null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = height * 0.19f, bottom = height * 0.055f),
                    verticalArrangement = Arrangement.Bottom,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val slotHeightDp = (height * 0.755f) / capacity
                    for (slotIdx in (capacity - 1) downTo 0) {
                        val isMystery = tube.mysteryIndices.contains(slotIdx)
                        val revealTime = revealedMysteryTimestamps["$tubeIndex-$slotIdx"]
                        val revealElapsed = if (revealTime != null) {
                            (System.currentTimeMillis() - revealTime) / 450f
                        } else 99f

                        Box(
                            modifier = Modifier.height(slotHeightDp).fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isMystery) {
                                val pulse = 1f + 0.06f * sin(globalTimeSec * 3.5f + slotIdx)
                                Image(
                                    bitmap = questionBmp,
                                    contentDescription = null,
                                    modifier = Modifier.size(slotHeightDp * 0.62f).scale(pulse)
                                )
                            } else if (revealElapsed in 0f..1f) {
                                Image(
                                    bitmap = questionBmp,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(slotHeightDp * 0.62f)
                                        .scale(1f + revealElapsed * 0.9f)
                                        .rotate(revealElapsed * 35f)
                                        .alpha(1f - revealElapsed)
                                )
                            }
                        }
                    }
                }
            }

            // 4. Original glass specular highlight overlay (`bottle_ping_gaoguang.png`) & mouth lip (`pingzi_fengkou_1.png`)
            AssetSprite(
                path = "sprites/pingzi_fengkou_1.png",
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .width(width * 0.50f)
                    .height(width * 0.14f)
                    .offset(y = 2.dp),
                contentScale = ContentScale.FillBounds
            )
            AssetSprite(
                path = "sprites/bottle_ping_gaoguang.png",
                modifier = Modifier
                    .fillMaxWidth(0.78f)
                    .fillMaxHeight(0.62f)
                    .offset(y = height * 0.04f),
                contentScale = ContentScale.FillBounds
            )

            // Invalid target cross indicator (`teach_cha.png`)
            if (showInvalidCross) {
                AssetSprite(
                    path = "sprites/teach_cha.png",
                    modifier = Modifier.size(width * 0.75f)
                )
            }
        }

        // 5. Original wooden cork stopper (`bottle_pingzi_pinggai2.png`) with slam bounce into bottle neck (`y = 24.dp`)
        if (corkDropProgress > 0.01f) {
            val corkOffsetY = (-32f * (1f - corkDropProgress)) + 12f
            AssetSprite(
                path = "sprites/bottle_pingzi_pinggai2.png",
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .width(width * 0.54f)
                    .height(width * 0.58f)
                    .offset(y = corkOffsetY.dp)
                    .scale(
                        scaleX = 1f + 0.14f * sin(corkDropProgress * PI.toFloat()),
                        scaleY = 0.85f + 0.15f * corkDropProgress
                    )
            )
        }
    }
}

/**
 * Exact Booster Button (`PropRollback`, `PropTap`, `PropAddBottle`) from `GameUI`
 */
@Composable
private fun OriginalBoosterButton(
    iconPath: String,
    count: Int,
    highlightPulse: Boolean,
    globalTimeSec: Float,
    onClick: () -> Unit
) {
    val pulseScale = if (highlightPulse) 1f + 0.08f * sin(globalTimeSec * 6f) else 1f
    BouncySpriteButton(
        onClick = onClick,
        modifier = Modifier
            .size(70.dp)
            .scale(pulseScale)
    ) {
        AssetSprite(
            path = "sprites/${stringResource(R.string.asset_sprite_booster_base)}",
            modifier = Modifier.fillMaxSize()
        )
        AssetSprite(
            path = "sprites/${stringResource(R.string.asset_sprite_booster_face)}",
            modifier = Modifier.size(54.dp)
        )
        AssetSprite(
            path = iconPath,
            modifier = Modifier
                .size(34.dp)
                .align(Alignment.Center)
        )
        Box(
            modifier = Modifier
                .size(28.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 4.dp, y = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            if (count > 0) {
                AssetSprite(
                    path = "sprites/reddot.png",
                    modifier = Modifier.fillMaxSize()
                )
                OutlinedGameText(
                    text = count.toString(),
                    fontSize = 13.sp,
                    strokeWidthPx = 5.5f
                )
            } else {
                AssetSprite(
                    path = "sprites/ADicon.png",
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}

/**
 * Exact `GameresultUI` (Victory Screen) from `ui_hierarchy.txt` (RT #19474) with full animations:
 * - Fireworks & Confetti (`FX_yanhua (1)`, `EffectBomb2`)
 * - Elastic pop-in `Lv1_Amazing.png` evaluation banner
 * - Animated `Progress_5` progress bar fill
 * - Center `SkeletonGraphic_Box` & Duck Mascot (`result_diban.png`, rotating `result_light_1.png`, chest opening `result_box3` -> `result_box1`+`result_box2` + bouncing `duck_full.png`)
 * - `FlyAnimator` 11-frame 3D spinning gold coins (`coin_j01..j11`) flying along Bezier curves from center `+20` reward up to top-left `CoinUI`!
 */
@Composable
private fun OriginalGameResultOverlay(
    coins: Int,
    nextLevelNumber: Int,
    globalTimeSec: Float,
    onCoinArrived: () -> Unit,
    onGoHome: () -> Unit,
    onNextLevel: () -> Unit
) {
    val bannerScale = remember { Animatable(0.1f) }
    val chestOpenProgress = remember { Animatable(0f) }
    val progressFill = remember { Animatable(0f) }
    val flyCoinsProgress = remember { Animatable(0f) }
    var displayedCoins by remember { mutableIntStateOf((coins - 20).coerceAtLeast(0)) }

    val targetProgress = ((nextLevelNumber - 1) % 5 + 1) / 5f
    val prevProgress = (((nextLevelNumber - 1) % 5) / 5f).coerceAtLeast(0f)

    LaunchedEffect(Unit) {
        progressFill.snapTo(prevProgress)
        launch {
            bannerScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
            )
        }
        launch {
            delay(180)
            chestOpenProgress.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
            )
        }
        launch {
            delay(260)
            progressFill.animateTo(
                targetValue = targetProgress,
                animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
            )
        }
        launch {
            delay(450)
            onCoinArrived()
            flyCoinsProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 950, easing = FastOutSlowInEasing)
            )
            displayedCoins = coins
        }
    }

    // Update rolling coin counter as flying coins land
    val currentCoinsShown = if (flyCoinsProgress.value >= 0.99f) {
        coins
    } else {
        (displayedCoins + (20 * flyCoinsProgress.value).roundToInt()).coerceAtMost(coins)
    }

    val coinFrames = listOf(
        rememberAssetImage("sprites/coin_j01.png"),
        rememberAssetImage("sprites/coin_j02.png"),
        rememberAssetImage("sprites/coin_j03.png"),
        rememberAssetImage("sprites/coin_j04.png"),
        rememberAssetImage("sprites/coin_j05.png"),
        rememberAssetImage("sprites/coin_j06.png"),
        rememberAssetImage("sprites/coin_j07.png"),
        rememberAssetImage("sprites/coin_j08.png"),
        rememberAssetImage("sprites/coin_j09.png"),
        rememberAssetImage("sprites/coin_j10.png"),
        rememberAssetImage("sprites/coin_j11.png")
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xD8090514))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
    ) {
        AssetSprite(
            path = "textures/endbg2.png",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Multi-burst Fireworks & Confetti (`FX_yanhua (1)` + `EffectBomb2`)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val burstColors = listOf(
                Color(0xFFFFEA00), Color(0xFFFF4081), Color(0xFF00E5FF),
                Color(0xFF69F0AE), Color(0xFFFF9100), Color(0xFFE040FB)
            )
            // 3 staggered firework bursts
            for (b in 0 until 3) {
                val cycle = ((globalTimeSec * 0.75f + b * 0.33f) % 1f)
                val cx = w * (0.22f + b * 0.28f)
                val cy = h * (0.18f + (b % 2) * 0.11f)
                val maxR = w * 0.24f
                val alpha = (1f - cycle).coerceIn(0f, 1f)
                for (ray in 0 until 16) {
                    val ang = (ray / 16f) * 2f * PI.toFloat()
                    val px = cx + cos(ang) * maxR * cycle
                    val py = cy + sin(ang) * maxR * cycle + 30f * cycle * cycle
                    drawCircle(
                        color = burstColors[(ray + b) % burstColors.size].copy(alpha = alpha),
                        radius = 4.5f * (1f - cycle * 0.4f),
                        center = Offset(px, py)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(vertical = 18.dp, horizontal = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top row: `CoinUI` left + `Btn_GoBackHome` right
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val coinPillBump = if (flyCoinsProgress.value in 0.45f..0.98f) {
                    1f + 0.08f * sin(globalTimeSec * 24f)
                } else 1f
                Box(
                    modifier = Modifier
                        .width(124.dp)
                        .height(42.dp)
                        .scale(coinPillBump),
                    contentAlignment = Alignment.CenterStart
                ) {
                    AssetSprite(
                        path = "sprites/ui_pill_bg.png",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.FillBounds
                    )
                    AssetSprite(
                        path = "sprites/mainui_coinicon.png",
                        modifier = Modifier.size(42.dp).offset(x = (-4).dp)
                    )
                    CreamPillCounterText(
                        text = currentCoinsShown.toString(),
                        fontSize = 16.sp,
                        modifier = Modifier.align(Alignment.Center).padding(start = 18.dp)
                    )
                }

                BouncySpriteButton(
                    onClick = onGoHome,
                    modifier = Modifier.size(50.dp)
                ) {
                    AssetSprite(
                        path = "sprites/button1.png",
                        modifier = Modifier.fillMaxSize()
                    )
                    AssetSprite(
                        path = "sprites/icon_home2.png",
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            // Evaluation Banner (`Lv1_Amazing.png`) + `ProgressRoot` (`Progress_5`)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                AssetSprite(
                    path = "sprites/Lv1_Amazing.png",
                    modifier = Modifier
                        .width(275.dp)
                        .height(80.dp)
                        .scale(bannerScale.value)
                )

                // 5-step progress bar (`Progress_5`)
                Box(
                    modifier = Modifier.width(230.dp).height(28.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    AssetSprite(
                        path = "sprites/ui_winstreak_bar_bg.png",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.FillBounds
                    )
                    AssetSprite(
                        path = "sprites/ui_winstreak_bar_fill.png",
                        modifier = Modifier
                            .fillMaxWidth(progressFill.value.coerceIn(0.05f, 1f))
                            .height(20.dp)
                            .padding(horizontal = 4.dp),
                        contentScale = ContentScale.FillBounds
                    )
                    OutlinedGameText(
                        text = "${(progressFill.value * 100).roundToInt()}%",
                        fontSize = 13.sp,
                        strokeWidthPx = 6f,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }

            // Center Animated Spine Pedestal + Treasure Chest + Celebrating Duck (`ResultUI` + `Duck`)
            val duckBob = 5f * sin(globalTimeSec * 4.2f)
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .scale(chestOpenProgress.value.coerceIn(0.01f, 1.15f)),
                contentAlignment = Alignment.Center
            ) {
                // 1. Rotating golden sunbeams (`result_light_1.png`) behind pedestal & chest
                AssetSprite(
                    path = "sprites/result_light_1.png",
                    modifier = Modifier
                        .size(220.dp)
                        .rotate(globalTimeSec * 32f)
                )
                // 2. Purple wooden pedestal (`result_diban.png`) at bottom
                AssetSprite(
                    path = "sprites/result_diban.png",
                    modifier = Modifier
                        .width(196.dp)
                        .height(112.dp)
                        .align(Alignment.BottomCenter)
                )
                // 3. Chest shadow (`result_box_yin.png`) resting squarely on top surface of pedestal
                AssetSprite(
                    path = "sprites/result_box_yin.png",
                    modifier = Modifier
                        .width(154.dp)
                        .height(22.dp)
                        .offset(y = 32.dp)
                )
                // 4. Open Chest Lid (`result_box2.png`) hinged at the back top rim of `result_box1.png`
                AssetSprite(
                    path = "sprites/result_box2.png",
                    modifier = Modifier
                        .width(136.dp)
                        .height(80.dp)
                        .offset(y = (-24).dp)
                )
                // 5. Celebrating Duck Mascot (`duck_full.png`) emerging from inside the open chest
                AssetSprite(
                    path = "sprites/duck_full.png",
                    modifier = Modifier
                        .size(88.dp)
                        .offset(y = (-14f + duckBob).dp)
                        .rotate(5f * sin(globalTimeSec * 3.5f))
                )
                // 6. Front Lower Chest Body (`result_box1.png`) sitting on `result_box_yin.png` in front of duck's lower body
                AssetSprite(
                    path = "sprites/result_box1.png",
                    modifier = Modifier
                        .width(136.dp)
                        .height(68.dp)
                        .offset(y = 16.dp)
                )
            }

            // Center Coin Pile Reward (`Reward` -> `shop_coin1.png` + `+20`)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AssetSprite(
                    path = "sprites/shop_coin1.png",
                    modifier = Modifier.width(108.dp).height(74.dp)
                )
                OutlinedGameText(
                    text = "+20",
                    fontSize = 30.sp,
                    fillColor = Color(0xFFFFE042),
                    strokeWidthPx = 7.5f
                )
            }

            // Bottom `NextLevelButton` (`ui_level_button.png` -> `Level {N+1}`) with pulse
            val nextBtnPulse = 1f + 0.04f * sin(globalTimeSec * 4f)
            BouncySpriteButton(
                onClick = onNextLevel,
                modifier = Modifier
                    .width(240.dp)
                    .height(104.dp)
                    .scale(nextBtnPulse)
            ) {
                AssetSprite(
                    path = "sprites/ui_level_button.png",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds
                )
                OutlinedGameText(
                    text = "Level $nextLevelNumber",
                    fontSize = 28.sp,
                    strokeWidthPx = 7.5f
                )
            }
        }

        // `FlyAnimation_Icon` (`Ivy.FlyAnimator`): 10 spinning 3D coins flying from center reward pile to top-left `CoinUI`
        if (flyCoinsProgress.value in 0.01f..0.98f) {
            Canvas(modifier = Modifier.fillMaxSize().zIndex(50f)) {
                val w = size.width
                val h = size.height
                val startPos = Offset(w * 0.5f, h * 0.72f)
                val endPos = Offset(w * 0.14f, h * 0.065f)

                for (i in 0 until 10) {
                    val delayFrac = i * 0.055f
                    val rawT = ((flyCoinsProgress.value - delayFrac) / (1f - 9 * 0.055f)).coerceIn(0f, 1f)
                    if (rawT <= 0f || rawT >= 1f) continue
                    val t = rawT * rawT * (3f - 2f * rawT)
                    val ctrl = Offset(
                        w * (0.18f + (i % 4) * 0.16f),
                        h * (0.48f - (i % 3) * 0.08f)
                    )
                    // Quadratic Bezier curve
                    val oneMinusT = 1f - t
                    val cx = oneMinusT * oneMinusT * startPos.x + 2f * oneMinusT * t * ctrl.x + t * t * endPos.x
                    val cy = oneMinusT * oneMinusT * startPos.y + 2f * oneMinusT * t * ctrl.y + t * t * endPos.y

                    val frameIdx = ((globalTimeSec * 24f + i * 2) % 11f).toInt().coerceIn(0, 10)
                    val coinBmp = coinFrames[frameIdx]
                    if (coinBmp != null) {
                        withTransform({
                            translate(left = cx - 22f, top = cy - 22f)
                            scale(scaleX = 44f / coinBmp.width, scaleY = 44f / coinBmp.height, pivot = Offset.Zero)
                        }) {
                            drawImage(coinBmp)
                        }
                    } else {
                        drawCircle(color = Color(0xFFFFD700), radius = 16f, center = Offset(cx, cy))
                    }
                }
            }
        }
    }
}

/**
 * Exact `Bg_Shop` / `SimpleShopUI` / `ShopUI` from `ui_hierarchy.txt` (lines 1106-1204):
 * - Background: `textures/main_shop_bg.png`
 * - Top bar: `sprites/home_topbg.png` + `mainui_coiniconbg.png` (9-sliced) + `mainui_coinicon.png` + `mainui_addicon.png`
 * - No Ads Banner (`gift1`): `shop_gift1bg.png` + `shop_gift1bg2.png` + `shop_gift1icon.png` + `shop_button1.png` (9-sliced)
 * - Super Value & Mega Bundles (`gift2_2`): `shop_gift2bg2.png` (9-sliced) + `shop_mainbg1diguang.png` + `shop_gift2biaoqian.png` +
 *   `shop_gift2icon.png` / `shop_gift3icon.png` + 3 booster sub-cards (`shop_gift2bg1.png` + `shop_daojuicon1..3.png`) + `shop_button2.png` (9-sliced)
 * - WatchAD & Coin Rows (`coin1..3`): `shop_coinbg.png` (9-sliced parchment with coin-bag watermark) + `shop_coin1..3.png` + `shop_button3.png` (9-sliced)
 * - Card Pack Row (`Card`): `shop_coinbg.png` + `shop_card1..4.png` + `shop_cardbutton1.png`
 */
@Composable
private fun OriginalShopTab(
    coins: Int,
    onBuyCoins: (Int) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        AssetSprite(
            path = "textures/${stringResource(R.string.asset_tex_shop_bg)}",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = 88.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Header (`home_topbg.png` + `mainui_coiniconbg.png`)
            Box(
                modifier = Modifier.fillMaxWidth().height(72.dp),
                contentAlignment = Alignment.Center
            ) {
                AssetSprite(
                    path = "sprites/${stringResource(R.string.asset_sprite_top_bar_bg)}",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds
                )
                OutlinedGameText(
                    text = stringResource(R.string.shop_title).uppercase(),
                    fontSize = 25.sp,
                    fillColor = colorResource(R.color.ui_text_gold),
                    outlineColor = colorResource(R.color.ui_stroke_purple_heavy),
                    strokeWidthPx = 7f,
                    modifier = Modifier.align(Alignment.Center).padding(start = 68.dp)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 16.dp)
                        .width(118.dp)
                        .height(38.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    NineSliceAssetSprite(
                        path = "sprites/${stringResource(R.string.asset_sprite_coin_pill_bg)}",
                        modifier = Modifier.fillMaxSize(),
                        sliceFraction = 0.40f,
                        horizontalOnly = true
                    )
                    AssetSprite(
                        path = "sprites/${stringResource(R.string.asset_sprite_coin_icon)}",
                        modifier = Modifier.size(38.dp).offset(x = (-4).dp)
                    )
                    CreamPillCounterText(
                        text = coins.toString(),
                        fontSize = 15.sp,
                        modifier = Modifier.align(Alignment.Center).padding(start = 10.dp, end = 12.dp)
                    )
                    AssetSprite(
                        path = "sprites/${stringResource(R.string.asset_sprite_add_icon)}",
                        modifier = Modifier.size(22.dp).align(Alignment.CenterEnd).offset(x = 4.dp)
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 10.dp)
            ) {
                // 1. No Ads Banner (`gift1` -> `shop_gift1bg.png` + `shop_gift1bg2.png` + `shop_gift1icon.png` + `shop_button1.png`)
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(84.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AssetSprite(
                            path = "sprites/${stringResource(R.string.asset_sprite_shop_noads_banner)}",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.FillBounds
                        )
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(modifier = Modifier.size(68.dp), contentAlignment = Alignment.Center) {
                                AssetSprite(
                                    path = "sprites/${stringResource(R.string.asset_sprite_shop_noads_badge)}",
                                    modifier = Modifier.fillMaxSize()
                                )
                                AssetSprite(
                                    path = "sprites/${stringResource(R.string.asset_sprite_shop_noads_icon)}",
                                    modifier = Modifier.size(56.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f).padding(horizontal = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                OutlinedGameText(
                                    text = stringResource(R.string.shop_bundle_no_ads_title),
                                    fontSize = 18.sp,
                                    fillColor = colorResource(R.color.ui_text_gold),
                                    outlineColor = colorResource(R.color.ui_stroke_brown_heavy),
                                    strokeWidthPx = 6f,
                                    textAlign = TextAlign.Start
                                )
                                OutlinedGameText(
                                    text = "Remove Interstitial Ads + 500 Coins",
                                    fontSize = 11.sp,
                                    fillColor = colorResource(R.color.ui_text_white),
                                    outlineColor = colorResource(R.color.ui_stroke_brown_heavy),
                                    strokeWidthPx = 4.5f,
                                    textAlign = TextAlign.Start
                                )
                            }
                            BouncySpriteButton(
                                onClick = { onBuyCoins(500) },
                                modifier = Modifier.width(98.dp).height(48.dp)
                            ) {
                                NineSliceAssetSprite(
                                    path = "sprites/${stringResource(R.string.asset_sprite_shop_btn_pink)}",
                                    modifier = Modifier.fillMaxSize(),
                                    sliceFraction = 0.38f,
                                    horizontalOnly = true
                                )
                                OutlinedGameText(
                                    text = "$2.99",
                                    fontSize = 16.sp,
                                    strokeWidthPx = 6f
                                )
                            }
                        }
                    }
                }

                // 2. Super Value Pack (`gift2_2` -> `shop_gift2bg2.png` 9-sliced two-tone card!)
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(198.dp)
                    ) {
                        NineSliceAssetSprite(
                            path = "sprites/${stringResource(R.string.asset_sprite_shop_bundle_card)}",
                            modifier = Modifier.fillMaxSize(),
                            sliceFraction = 0.38f,
                            horizontalOnly = true
                        )
                        // Top-left discount ribbon (`shop_gift2biaoqian.png`)
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .offset(x = (-2).dp, y = (-2).dp)
                                .width(68.dp)
                                .height(54.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            AssetSprite(
                                path = "sprites/${stringResource(R.string.asset_sprite_shop_bundle_tag)}",
                                modifier = Modifier.fillMaxSize()
                            )
                            OutlinedGameText(
                                text = "-80%",
                                fontSize = 12.sp,
                                fillColor = colorResource(R.color.ui_text_gold),
                                strokeWidthPx = 5f,
                                modifier = Modifier.rotate(-22f).offset(x = (-4).dp, y = (-4).dp)
                            )
                        }
                        // Bundle Title at top center of cream section
                        OutlinedGameText(
                            text = stringResource(R.string.shop_bundle_super_title),
                            fontSize = 18.sp,
                            fillColor = colorResource(R.color.ui_text_gold),
                            outlineColor = colorResource(R.color.ui_stroke_brown_heavy),
                            strokeWidthPx = 6.5f,
                            modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp)
                        )
                        // Middle Content inside cream section: Left Chest + Right 3 Booster Sub-cards (`shop_gift2bg1.png`)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 34.dp, start = 16.dp, end = 16.dp)
                                .height(98.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier.width(126.dp).fillMaxHeight(),
                                contentAlignment = Alignment.Center
                            ) {
                                AssetSprite(
                                    path = "sprites/${stringResource(R.string.asset_sprite_shop_bundle_glow)}",
                                    modifier = Modifier.size(110.dp)
                                )
                                AssetSprite(
                                    path = "sprites/shop_gift2icon.png",
                                    modifier = Modifier.size(86.dp).offset(y = (-6).dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .width(104.dp)
                                        .height(26.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    NineSliceAssetSprite(
                                        path = "sprites/${stringResource(R.string.asset_sprite_coin_pill_bg)}",
                                        modifier = Modifier.fillMaxSize(),
                                        sliceFraction = 0.40f,
                                        horizontalOnly = true
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        AssetSprite(path = "sprites/mainui_coinicon.png", modifier = Modifier.size(20.dp))
                                        CreamPillCounterText(text = "1,500", fontSize = 12.sp)
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.weight(1f).padding(start = 8.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val props = listOf(
                                    Pair("sprites/shop_daojuicon1.png", "x3"),
                                    Pair("sprites/shop_daojuicon2.png", "x3"),
                                    Pair("sprites/shop_maxlife.png", "2h")
                                )
                                props.forEach { prop ->
                                    Box(
                                        modifier = Modifier.width(56.dp).height(78.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        NineSliceAssetSprite(
                                            path = "sprites/${stringResource(R.string.asset_sprite_shop_bundle_inner)}",
                                            modifier = Modifier.fillMaxSize(),
                                            sliceFraction = 0.36f
                                        )
                                        AssetSprite(
                                            path = prop.first,
                                            modifier = Modifier.size(36.dp).offset(y = (-8).dp)
                                        )
                                        OutlinedGameText(
                                            text = prop.second,
                                            fontSize = 12.sp,
                                            fillColor = colorResource(R.color.ui_text_white),
                                            outlineColor = colorResource(R.color.ui_stroke_brown_heavy),
                                            strokeWidthPx = 5f,
                                            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                        // Bottom Buy Button inside the royal-blue lower section (`shop_button2.png` 9-sliced)
                        BouncySpriteButton(
                            onClick = { onBuyCoins(1500) },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 10.dp)
                                .width(156.dp)
                                .height(46.dp)
                        ) {
                            NineSliceAssetSprite(
                                path = "sprites/${stringResource(R.string.asset_sprite_shop_btn_gold)}",
                                modifier = Modifier.fillMaxSize(),
                                sliceFraction = 0.38f,
                                horizontalOnly = true
                            )
                            OutlinedGameText(
                                text = "$1.99",
                                fontSize = 18.sp,
                                fillColor = colorResource(R.color.ui_text_white),
                                outlineColor = colorResource(R.color.ui_stroke_brown_heavy),
                                strokeWidthPx = 6.5f
                            )
                        }
                    }
                }

                // 3. Watch Ad & Coin Pack Rows (`WatchAD`, `coin1`, `coin2`, `coin3` using `shop_coinbg.png` + `shop_button3.png`)
                val coinRows = listOf(
                    Quadruple("Free Daily Coins", "+100", 100, "sprites/shop_coin1.png"),
                    Quadruple("Pouch of Coins", "500", 500, "sprites/shop_coin1.png"),
                    Quadruple("Bucket of Coins", "1,200", 1200, "sprites/shop_coin2.png"),
                    Quadruple("Royal Treasury", "3,000", 3000, "sprites/shop_coin3.png")
                )
                itemsIndexed(coinRows) { idx, row ->
                    Box(
                        modifier = Modifier.fillMaxWidth().height(78.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        NineSliceAssetSprite(
                            path = "sprites/${stringResource(R.string.asset_sprite_shop_coin_row_bg)}",
                            modifier = Modifier.fillMaxSize(),
                            sliceFraction = 0.16f,
                            horizontalOnly = true
                        )
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            AssetSprite(
                                path = row.fourth,
                                modifier = Modifier.size(62.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                OutlinedGameText(
                                    text = row. second,
                                    fontSize = 20.sp,
                                    fillColor = colorResource(R.color.ui_text_gold),
                                    outlineColor = colorResource(R.color.ui_stroke_brown_heavy),
                                    strokeWidthPx = 6.5f,
                                    textAlign = TextAlign.Start
                                )
                                Text(
                                    text = row.first,
                                    style = TextStyle(
                                        color = colorResource(R.color.ui_text_brown_dark),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                )
                            }
                            BouncySpriteButton(
                                onClick = { onBuyCoins(row.third) },
                                modifier = Modifier.width(106.dp).height(44.dp)
                            ) {
                                NineSliceAssetSprite(
                                    path = "sprites/${stringResource(R.string.asset_sprite_shop_btn_green)}",
                                    modifier = Modifier.fillMaxSize(),
                                    sliceFraction = 0.38f,
                                    horizontalOnly = true
                                )
                                if (idx == 0) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        AssetSprite(path = "sprites/ADicon.png", modifier = Modifier.size(20.dp))
                                        OutlinedGameText(
                                            text = stringResource(R.string.shop_watch_ad_free),
                                            fontSize = 15.sp,
                                            outlineColor = colorResource(R.color.ui_stroke_green_heavy),
                                            strokeWidthPx = 5.5f
                                        )
                                    }
                                } else {
                                    val price = when (idx) {
                                        1 -> "$0.99"
                                        2 -> "$2.99"
                                        else -> "$4.99"
                                    }
                                    OutlinedGameText(
                                        text = price,
                                        fontSize = 16.sp,
                                        outlineColor = colorResource(R.color.ui_stroke_green_heavy),
                                        strokeWidthPx = 6f
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. Card Pack Row (`shop_card1..4.png` + `shop_cardbutton1.png`)
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(92.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        NineSliceAssetSprite(
                            path = "sprites/${stringResource(R.string.asset_sprite_shop_coin_row_bg)}",
                            modifier = Modifier.fillMaxSize(),
                            sliceFraction = 0.16f,
                            horizontalOnly = true
                        )
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy((-14).dp)) {
                                AssetSprite(path = "sprites/shop_card1.png", modifier = Modifier.size(54.dp))
                                AssetSprite(path = "sprites/shop_card3.png", modifier = Modifier.size(54.dp))
                                AssetSprite(path = "sprites/shop_card4.png", modifier = Modifier.size(54.dp))
                            }
                            Column(
                                modifier = Modifier.weight(1f).padding(horizontal = 10.dp)
                            ) {
                                OutlinedGameText(
                                    text = "Mystery Card Pack",
                                    fontSize = 16.sp,
                                    fillColor = colorResource(R.color.ui_text_gold),
                                    outlineColor = colorResource(R.color.ui_stroke_brown_heavy),
                                    strokeWidthPx = 5.5f,
                                    textAlign = TextAlign.Start
                                )
                                Text(
                                    text = "Guaranteed 4-Star Magic Card",
                                    style = TextStyle(
                                        color = colorResource(R.color.ui_text_brown_dark),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            BouncySpriteButton(
                                onClick = { onBuyCoins(250) },
                                modifier = Modifier.width(102.dp).height(44.dp)
                            ) {
                                NineSliceAssetSprite(
                                    path = "sprites/shop_cardbutton1.png",
                                    modifier = Modifier.fillMaxSize(),
                                    sliceFraction = 0.36f,
                                    horizontalOnly = true
                                )
                                OutlinedGameText(
                                    text = "OPEN",
                                    fontSize = 15.sp,
                                    strokeWidthPx = 5.5f
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

/**
 * Exact `Bg_Rank` / `RankPanel` / `RankItem` from `ui_hierarchy.txt` (lines 82-155, 691-750):
 * - Background: `textures/main_rank_bg.png`
 * - Top bar: `sprites/home_topbg.png`
 * - Area / World Switcher (`TopArea`): `rank_buttonbg.png` (9-sliced) -> `rank_buttonbg2.png` (9-sliced) ->
 *   `rank_button1.png` (9-sliced) -> active tab `rank_button2.png` (9-sliced) + `rank_buttontiao.png`
 * - Leaderboard Rows (`RankItem`):
 *   - Normal player row: `rank_mainbg1.png` (9-sliced) + right level badge `rank_mainbg1_2.png` (9-sliced)
 *   - Owner row (`PlayerRankItem`): `rank_mainbg2.png` (9-sliced green 3D row) + right level badge `rank_mainbg2_2.png` (9-sliced)
 *   - Top 3 rank emblems: `rank_levelicon1bg.png`+`rank_levelicon1.png`, `rank_levelicon2bg.png`+`rank_levelicon2.png`, `rank_levelicon3bg.png`+`rank_levelicon3.png`
 *   - Avatars: `Head_1.png`..`Head_9.png` + `Profile_hidebg.png`
 */
@Composable
private fun OriginalRankTab(
    playerLevel: Int
) {
    var selectedWorldTab by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        AssetSprite(
            path = "textures/${stringResource(R.string.asset_tex_rank_bg)}",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = 88.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Top Header (`home_topbg.png`)
            Box(
                modifier = Modifier.fillMaxWidth().height(68.dp),
                contentAlignment = Alignment.Center
            ) {
                AssetSprite(
                    path = "sprites/${stringResource(R.string.asset_sprite_top_bar_bg)}",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds
                )
                OutlinedGameText(
                    text = stringResource(R.string.rank_title).uppercase(),
                    fontSize = 24.sp,
                    fillColor = colorResource(R.color.ui_text_gold),
                    outlineColor = colorResource(R.color.ui_stroke_purple_heavy),
                    strokeWidthPx = 7f
                )
            }

            // 2. Authentic Area / World Switcher (`rank_buttonbg.png` -> `rank_buttonbg2.png` -> `rank_button1.png` -> `rank_button2.png`)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .height(64.dp),
                contentAlignment = Alignment.Center
            ) {
                NineSliceAssetSprite(
                    path = "sprites/${stringResource(R.string.asset_sprite_rank_switch_outer)}",
                    modifier = Modifier.fillMaxSize(),
                    sliceFraction = 0.38f,
                    horizontalOnly = true
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.90f)
                        .height(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    NineSliceAssetSprite(
                        path = "sprites/${stringResource(R.string.asset_sprite_rank_switch_inner)}",
                        modifier = Modifier.fillMaxSize(),
                        sliceFraction = 0.38f,
                        horizontalOnly = true
                    )
                    NineSliceAssetSprite(
                        path = "sprites/${stringResource(R.string.asset_sprite_rank_switch_track)}",
                        modifier = Modifier.fillMaxSize().padding(3.dp),
                        sliceFraction = 0.38f,
                        horizontalOnly = true
                    )
                    Row(
                        modifier = Modifier.fillMaxSize().padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Area Tab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable { selectedWorldTab = false },
                            contentAlignment = Alignment.Center
                        ) {
                            if (!selectedWorldTab) {
                                NineSliceAssetSprite(
                                    path = "sprites/${stringResource(R.string.asset_sprite_rank_switch_active)}",
                                    modifier = Modifier.fillMaxSize(),
                                    sliceFraction = 0.38f,
                                    horizontalOnly = true
                                )
                            }
                            OutlinedGameText(
                                text = stringResource(R.string.rank_tab_area),
                                fontSize = 17.sp,
                                fillColor = if (!selectedWorldTab) colorResource(R.color.ui_text_gold) else colorResource(R.color.ui_text_white),
                                strokeWidthPx = 6f
                            )
                        }
                        AssetSprite(
                            path = "sprites/${stringResource(R.string.asset_sprite_rank_switch_divider)}",
                            modifier = Modifier.width(3.dp).height(32.dp)
                        )
                        // World Tab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable { selectedWorldTab = true },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selectedWorldTab) {
                                NineSliceAssetSprite(
                                    path = "sprites/${stringResource(R.string.asset_sprite_rank_switch_active)}",
                                    modifier = Modifier.fillMaxSize(),
                                    sliceFraction = 0.38f,
                                    horizontalOnly = true
                                )
                            }
                            OutlinedGameText(
                                text = stringResource(R.string.rank_tab_world),
                                fontSize = 17.sp,
                                fillColor = if (selectedWorldTab) colorResource(R.color.ui_text_gold) else colorResource(R.color.ui_text_white),
                                strokeWidthPx = 6f
                            )
                        }
                    }
                }
            }

            // 3. Leaderboard List (`RankItem` using `rank_mainbg1.png` + `rank_mainbg1_2.png` and `rank_mainbg2.png` + `rank_mainbg2_2.png`)
            val leaders = if (!selectedWorldTab) {
                listOf(
                    Quadruple(1, "AlchemyKing", 240, "sprites/Head_2.png"),
                    Quadruple(2, "WaterMaster", 198, "sprites/Head_3.png"),
                    Quadruple(3, "MagicQueen", 175, "sprites/Head_4.png"),
                    Quadruple(4, "You (Player)", playerLevel, "sprites/Head_1.png"),
                    Quadruple(5, "PotionCrafter", 92, "sprites/Head_5.png"),
                    Quadruple(6, "CrystalMage", 84, "sprites/Head_6.png"),
                    Quadruple(7, "ElixirSage", 71, "sprites/Head_7.png")
                )
            } else {
                listOf(
                    Quadruple(1, "GrandWizard", 520, "sprites/Head_8.png"),
                    Quadruple(2, "StarAlchemist", 485, "sprites/Head_9.png"),
                    Quadruple(3, "AquaLegend", 440, "sprites/Head_5.png"),
                    Quadruple(4, "MysticBottle", 390, "sprites/Head_2.png"),
                    Quadruple(5, "You (Player)", playerLevel, "sprites/Head_1.png"),
                    Quadruple(6, "RubyBrewer", 210, "sprites/Head_4.png")
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 6.dp)
            ) {
                itemsIndexed(leaders) { _, row ->
                    val isOwner = row.second.startsWith("You")
                    OriginalRankItemRow(
                        rank = row.first,
                        playerName = row.second,
                        level = row.third,
                        avatarPath = row.fourth,
                        isOwner = isOwner
                    )
                }
            }

            // 4. Sticky Bottom Owner Rank Bar (`PlayerRankItem` in `ui_hierarchy.txt` line 732)
            Box(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                OriginalRankItemRow(
                    rank = if (!selectedWorldTab) 4 else 5,
                    playerName = "You (Player)",
                    level = playerLevel,
                    avatarPath = "sprites/Head_1.png",
                    isOwner = true
                )
            }
        }
    }
}

@Composable
private fun OriginalRankItemRow(
    rank: Int,
    playerName: String,
    level: Int,
    avatarPath: String,
    isOwner: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp),
        contentAlignment = Alignment.Center
    ) {
        // Authentic 9-sliced row background (`rank_mainbg2.png` for Owner, `rank_mainbg1.png` for Others)
        NineSliceAssetSprite(
            path = if (isOwner) {
                "sprites/${stringResource(R.string.asset_sprite_rank_row_owner)}"
            } else {
                "sprites/${stringResource(R.string.asset_sprite_rank_row_normal)}"
            },
            modifier = Modifier.fillMaxSize(),
            sliceFraction = 0.38f,
            horizontalOnly = true
        )
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Rank Emblem (`rank_levelicon1..3bg.png` + `rank_levelicon1..3.png`)
            Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                when (rank) {
                    1 -> {
                        AssetSprite("sprites/rank_levelicon1bg.png", Modifier.size(46.dp))
                        AssetSprite("sprites/rank_levelicon1.png", Modifier.size(38.dp))
                    }
                    2 -> {
                        AssetSprite("sprites/rank_levelicon2bg.png", Modifier.size(46.dp))
                        AssetSprite("sprites/rank_levelicon2.png", Modifier.size(38.dp))
                    }
                    3 -> {
                        AssetSprite("sprites/rank_levelicon3bg.png", Modifier.size(46.dp))
                        AssetSprite("sprites/rank_levelicon3.png", Modifier.size(38.dp))
                    }
                    else -> {
                        OutlinedGameText(
                            text = rank.toString(),
                            fontSize = 20.sp,
                            fillColor = if (isOwner) colorResource(R.color.ui_text_gold) else colorResource(R.color.ui_text_white),
                            outlineColor = if (isOwner) colorResource(R.color.ui_stroke_green_heavy) else colorResource(R.color.ui_stroke_brown_heavy),
                            strokeWidthPx = 6f
                        )
                    }
                }
            }
            // Avatar (`Head_1..9.png` + `Profile_hidebg.png`)
            Box(modifier = Modifier.size(46.dp), contentAlignment = Alignment.Center) {
                AssetSprite(avatarPath, Modifier.size(38.dp).clip(CircleShape))
                AssetSprite("sprites/Profile_hidebg.png", Modifier.fillMaxSize())
            }
            // Player Name
            OutlinedGameText(
                text = playerName,
                fontSize = 17.sp,
                fillColor = if (isOwner) colorResource(R.color.ui_text_white) else colorResource(R.color.ui_text_brown_dark),
                outlineColor = if (isOwner) colorResource(R.color.ui_stroke_green_heavy) else colorResource(R.color.ui_text_cream),
                strokeWidthPx = if (isOwner) 6f else 4f,
                textAlign = TextAlign.Start,
                modifier = Modifier.weight(1f).padding(horizontal = 10.dp)
            )
            // Right Level Badge (`rank_mainbg2_2.png` for Owner, `rank_mainbg1_2.png` for Others)
            Box(
                modifier = Modifier.width(82.dp).height(38.dp),
                contentAlignment = Alignment.Center
            ) {
                NineSliceAssetSprite(
                    path = if (isOwner) {
                        "sprites/${stringResource(R.string.asset_sprite_rank_row_owner_lvl)}"
                    } else {
                        "sprites/${stringResource(R.string.asset_sprite_rank_row_normal_lvl)}"
                    },
                    modifier = Modifier.fillMaxSize(),
                    sliceFraction = 0.36f,
                    horizontalOnly = true
                )
                OutlinedGameText(
                    text = "Lv.$level",
                    fontSize = 15.sp,
                    fillColor = colorResource(R.color.ui_text_gold),
                    outlineColor = if (isOwner) colorResource(R.color.ui_stroke_green_heavy) else colorResource(R.color.ui_stroke_brown_heavy),
                    strokeWidthPx = 5.5f
                )
            }
        }
    }
}

/**
 * Exact `Bg_Journey` / `JourneyUI` / `JourneyBgItem` / `JourneyPropItem` from `ui_hierarchy.txt` (lines 252-262, 426-483, 670-690, 1205-1304):
 * - Background: `textures/journeybg2.png` + `textures/journeybg.png`
 * - Top bar: `sprites/home_topbg.png` + `sprites/journey_tpzhuangshi.png`
 * - Milestone Prop Cards (`JourneyPropItem`): `journey_smallbg1.png` (unlocked) / `journey_smallbg2.png` (locked) +
 *   `shop_maxlife.png` / booster icons + `journey_jinduover.png` checkmark + `journey_jindubiaoqian.png`
 * - Scenic Chapter Doors (`JourneyBgItem`): `door.png` + `journey_theme1..4.png` + `journey_bigbg2.png` banner +
 *   `journey_wancheng.png` completed badge or `journey_bigbgsuo2.png` lock + `journey_tiaozhuanbg.png`
 */
@Composable
private fun OriginalJourneyTab(
    currentLevel: Int,
    onPlayLevel: () -> Unit
) {
    var selectedChapterIdx by remember { mutableIntStateOf(0) }
    val chapters = listOf(
        Triple("Chapter 1: Magic Study", "sprites/journey_theme1.png", 1),
        Triple("Chapter 2: Starry Conservatory", "sprites/journey_theme2.png", 15),
        Triple("Chapter 3: Crystal Sanctum", "sprites/journey_theme3.png", 30),
        Triple("Chapter 4: Royal Alchemy Hall", "sprites/journey_theme4.png", 50)
    )
    val activeChapter = chapters[selectedChapterIdx.coerceIn(0, chapters.lastIndex)]
    val isUnlocked = currentLevel >= activeChapter.third

    Box(modifier = Modifier.fillMaxSize()) {
        AssetSprite(
            path = "textures/${stringResource(R.string.asset_tex_journey_bg2)}",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = 88.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. Top Header (`home_topbg.png` + `journey_tpzhuangshi.png`)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(68.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AssetSprite(
                        path = "sprites/${stringResource(R.string.asset_sprite_top_bar_bg)}",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.FillBounds
                    )
                    OutlinedGameText(
                        text = stringResource(R.string.journey_title).uppercase(),
                        fontSize = 24.sp,
                        fillColor = colorResource(R.color.ui_text_gold),
                        outlineColor = colorResource(R.color.ui_stroke_purple_heavy),
                        strokeWidthPx = 7f
                    )
                }
                AssetSprite(
                    path = "sprites/${stringResource(R.string.asset_sprite_journey_top_decor)}",
                    modifier = Modifier.fillMaxWidth().height(22.dp),
                    contentScale = ContentScale.FillBounds
                )
            }

            // 2. Milestone Prop Cards Row (`JourneyPropItem` -> `journey_smallbg1.png` / `journey_smallbg2.png`)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val milestones = listOf(
                    Triple("Lv.1", "sprites/shop_maxlife.png", currentLevel >= 1),
                    Triple("Lv.10", "sprites/icon_PropRollback.png", currentLevel >= 10),
                    Triple("Lv.20", "sprites/icon_PropFaucet.png", currentLevel >= 20),
                    Triple("Lv.35", "sprites/icon_PropAddBottle.png", currentLevel >= 35)
                )
                milestones.forEachIndexed { idx, ms ->
                    BouncySpriteButton(
                        onClick = { selectedChapterIdx = idx },
                        modifier = Modifier.width(74.dp).height(92.dp)
                    ) {
                        NineSliceAssetSprite(
                            path = if (ms.third) {
                                "sprites/${stringResource(R.string.asset_sprite_journey_prop_done)}"
                            } else {
                                "sprites/${stringResource(R.string.asset_sprite_journey_prop_locked)}"
                            },
                            modifier = Modifier.fillMaxSize(),
                            sliceFraction = 0.36f
                        )
                        AssetSprite(
                            path = ms.second,
                            modifier = Modifier.size(38.dp).offset(y = (-8).dp)
                        )
                        if (ms.third) {
                            AssetSprite(
                                path = "sprites/${stringResource(R.string.asset_sprite_journey_check)}",
                                modifier = Modifier
                                    .size(22.dp)
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-4).dp, y = 4.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 6.dp)
                                .width(56.dp)
                                .height(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            AssetSprite(
                                path = "sprites/journey_jindubiaoqian.png",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.FillBounds
                            )
                            OutlinedGameText(
                                text = ms.first,
                                fontSize = 11.sp,
                                fillColor = colorResource(R.color.ui_text_white),
                                strokeWidthPx = 4.5f
                            )
                        }
                    }
                }
            }

            // 3. Center Scenic Theme Door (`JourneyBgItem` -> `themeicon` (`journey_theme1..4.png`) BEHIND `door.png` + `Level` text on stone pedestal + `journey_wancheng.png`)
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                // Layer 1 (Back): `themeicon` (`journey_theme1..4.png` sz: 409x533 inside the arch opening)
                AssetSprite(
                    path = activeChapter.second,
                    modifier = Modifier
                        .width(174.dp)
                        .height(226.dp)
                        .offset(x = (-7).dp, y = (-30).dp)
                )
                // Layer 2 (Front): `door` (`door.png` sz: 588x821 stone arch + carved stone pedestal at bottom)
                AssetSprite(
                    path = "sprites/${stringResource(R.string.asset_sprite_journey_door_frame)}",
                    modifier = Modifier.width(254.dp).height(354.dp)
                )
                // Layer 3: `Finishedicon` (`journey_wancheng.png`) or `lock` (`journey_bigbgsuo2.png`)
                if (isUnlocked) {
                    AssetSprite(
                        path = "sprites/journey_wancheng.png",
                        modifier = Modifier
                            .size(54.dp)
                            .align(Alignment.TopEnd)
                            .offset(x = (-58).dp, y = 22.dp)
                    )
                } else {
                    AssetSprite(
                        path = "sprites/journey_bigbgsuo2.png",
                        modifier = Modifier.size(68.dp).offset(y = (-24).dp)
                    )
                }
                // Layer 4: `Level` (`Txt_LeveText` + `Txt_LeveNumber` + `Txt_ThemeName`) carved on the stone pedestal base of `door.png`
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(x = (-6).dp, y = (-52).dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    OutlinedGameText(
                        text = "Unlock Lv.${activeChapter.third}",
                        fontSize = 15.sp,
                        fillColor = colorResource(R.color.ui_text_gold),
                        outlineColor = colorResource(R.color.ui_stroke_brown_heavy),
                        strokeWidthPx = 6f
                    )
                    OutlinedGameText(
                        text = activeChapter.first,
                        fontSize = 13.sp,
                        fillColor = colorResource(R.color.ui_text_white),
                        outlineColor = colorResource(R.color.ui_stroke_brown_heavy),
                        strokeWidthPx = 5.5f
                    )
                }
            }

            // 4. Bottom Play Level Button (`mainbutton1bg.png` + `mainbutton1.png`)
            BouncySpriteButton(
                onClick = onPlayLevel,
                modifier = Modifier
                    .width(220.dp)
                    .height(94.dp)
                    .padding(bottom = 8.dp)
            ) {
                NineSliceAssetSprite(
                    path = "sprites/${stringResource(R.string.asset_sprite_play_btn_frame)}",
                    modifier = Modifier.fillMaxSize(),
                    sliceFraction = 0.40f,
                    horizontalOnly = true
                )
                NineSliceAssetSprite(
                    path = "sprites/${stringResource(R.string.asset_sprite_play_btn_face)}",
                    modifier = Modifier.fillMaxSize().padding(horizontal = 9.dp, vertical = 8.dp),
                    sliceFraction = 0.40f,
                    horizontalOnly = true
                )
                OutlinedGameText(
                    text = stringResource(R.string.home_play_level_format, currentLevel),
                    fontSize = 24.sp,
                    outlineColor = colorResource(R.color.ui_stroke_green_heavy),
                    strokeWidthPx = 7f
                )
            }
        }
    }
}

/**
 * Exact `Bg_Card` / `CardPanel` / `CardThemeUI` / `CardItem` from `ui_hierarchy.txt` (lines 565-601, 847-925, 1305-1347, 1570-1745):
 * - Background: `textures/card_buttombg.png` + top `textures/card_topbg.png`
 * - Top Banner (`TopArea`):
 *   - Left & right torches: `sprites/card_zhuhuo.png`
 *   - Top-right star chest button: `sprites/card_fenchengrukou.png`
 *   - Title ribbon with ruby water-drop crown: `sprites/card_biaotibg.png`
 *   - Grand Prize Banner: `sprites/card_rewardbg.png` + `sprites/card_rewardbg2.png` + `sprites/shop_gift3icon.png`
 * - Mid Progress Bar (`MidArea`):
 *   - `sprites/card_midbg.png` + `DC_jingdubg.png` (9-sliced) + `liansheng_jingdutiao.png` (9-sliced) + `card_jinduicon.png` + timer `liansheng_jiesuan_jingdu1.png`
 * - Bottom 3x3 Theme Sets Grid (`SmallThemeItem` 1..9 using `card_theme1_2.png`..`card_theme9_2.png`, `theme_1.png`..`theme_9.png`, `card_theme1bg.png`..`card_theme9bg.png`, `card_jindubg.png` + `card_jindu.png`)
 * - Interactive `CardThemeUI` sub-screen when tapping any Theme Set: renders all 9 `CardItem`s (`theme1_1.png`..`theme1_9.png` on `card_kamian1..3.png` / `card_kabei.png` with water-drop stars `card_kabeishuidi2.png` and name ribbon `card_theme1_weizidi1.png`)!
 */
@Composable
private fun OriginalCardTab(
    currentLevel: Int
) {
    var selectedThemeSet by remember { mutableStateOf<Int?>(null) }
    val themeNames = listOf(
        "Magic Potions", "Crystal Vials", "Starlight Herbs",
        "Royal Elixirs", "Enchanted Woods", "Arcane Gems",
        "Moonlit Study", "Golden Cauldrons", "Celestial Crown"
    )
    val collectedTotal = (currentLevel * 3).coerceIn(6, 81)

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Original Card Collection Background (`textures/card_buttombg.png`)
        AssetSprite(
            path = "textures/${stringResource(R.string.asset_tex_card_bg)}",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        // Top Stone Arch Background (`textures/card_topbg.png`)
        AssetSprite(
            path = "textures/${stringResource(R.string.asset_tex_card_top_bg)}",
            modifier = Modifier
                .fillMaxWidth()
                .height(255.dp)
                .align(Alignment.TopCenter),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = 88.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 2. Top Banner Area (`card_zhuhuo.png` torches + `card_biaotibg.png` ruby ribbon + `card_fenchengrukou.png` + `card_rewardbg.png`)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(196.dp)
                    .padding(horizontal = 8.dp)
            ) {
                // Left & Right Wall Torches (`card_zhuhuo.png`)
                AssetSprite(
                    path = "sprites/${stringResource(R.string.asset_sprite_card_torch)}",
                    modifier = Modifier
                        .size(58.dp)
                        .align(Alignment.TopStart)
                        .offset(x = 2.dp, y = 14.dp)
                )
                AssetSprite(
                    path = "sprites/${stringResource(R.string.asset_sprite_card_torch)}",
                    modifier = Modifier
                        .size(58.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = (-2).dp, y = 14.dp)
                )
                // Star Exchange Chest Button (`card_fenchengrukou.png`)
                AssetSprite(
                    path = "sprites/${stringResource(R.string.asset_sprite_card_dust_btn)}",
                    modifier = Modifier
                        .size(52.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = (-8).dp, y = 2.dp)
                )

                // Ruby Water-Drop Title Ribbon (`card_biaotibg.png`)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .width(248.dp)
                        .height(68.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AssetSprite(
                        path = "sprites/${stringResource(R.string.asset_sprite_card_title_ribbon)}",
                        modifier = Modifier.fillMaxSize()
                    )
                    OutlinedGameText(
                        text = if (selectedThemeSet == null) {
                            stringResource(R.string.card_title).uppercase()
                        } else {
                            themeNames[(selectedThemeSet ?: 1) - 1]
                        },
                        fontSize = 17.sp,
                        fillColor = colorResource(R.color.ui_text_gold),
                        outlineColor = colorResource(R.color.ui_stroke_purple_heavy),
                        strokeWidthPx = 6f,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                }

                // Grand Prize Reward Banner (`card_rewardbg.png` + `card_rewardbg2.png` + `shop_gift3icon.png`)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(124.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AssetSprite(
                        path = "sprites/${stringResource(R.string.asset_sprite_card_reward_banner)}",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.FillBounds
                    )
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Grand Chest (`shop_gift3icon.png`)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(86.dp)
                        ) {
                            AssetSprite(
                                path = "sprites/shop_gift3icon.png",
                                modifier = Modifier.size(68.dp)
                            )
                            OutlinedGameText(
                                text = stringResource(R.string.card_grand_prize),
                                fontSize = 10.sp,
                                fillColor = colorResource(R.color.ui_text_gold),
                                strokeWidthPx = 4.5f
                            )
                        }
                        // Reward Slots (`card_rewardbg2.png`)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.size(64.dp), contentAlignment = Alignment.Center) {
                                AssetSprite(
                                    path = "sprites/${stringResource(R.string.asset_sprite_card_reward_slot)}",
                                    modifier = Modifier.fillMaxSize()
                                )
                                AssetSprite(path = "sprites/shop_coin2.png", modifier = Modifier.size(42.dp).offset(y = (-6).dp))
                                OutlinedGameText(
                                    text = "5,000",
                                    fontSize = 11.sp,
                                    fillColor = colorResource(R.color.ui_text_gold),
                                    strokeWidthPx = 4.5f,
                                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp)
                                )
                            }
                            Box(modifier = Modifier.size(64.dp), contentAlignment = Alignment.Center) {
                                AssetSprite(
                                    path = "sprites/${stringResource(R.string.asset_sprite_card_reward_slot)}",
                                    modifier = Modifier.fillMaxSize()
                                )
                                AssetSprite(path = "sprites/shop_maxlife.png", modifier = Modifier.size(40.dp).offset(y = (-6).dp))
                                OutlinedGameText(
                                    text = "24h",
                                    fontSize = 11.sp,
                                    fillColor = colorResource(R.color.ui_text_gold),
                                    strokeWidthPx = 4.5f,
                                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp)
                                )
                            }
                            Box(modifier = Modifier.size(64.dp), contentAlignment = Alignment.Center) {
                                AssetSprite(
                                    path = "sprites/${stringResource(R.string.asset_sprite_card_reward_slot)}",
                                    modifier = Modifier.fillMaxSize()
                                )
                                AssetSprite(path = "sprites/icon_card4.png", modifier = Modifier.size(42.dp).offset(y = (-6).dp))
                                OutlinedGameText(
                                    text = "x2",
                                    fontSize = 11.sp,
                                    fillColor = colorResource(R.color.ui_text_gold),
                                    strokeWidthPx = 4.5f,
                                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 3. Mid Season Progress Bar (`card_midbg.png` + `DC_jingdubg.png` + `liansheng_jingdutiao.png` + `card_jinduicon.png`)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                AssetSprite(
                    path = "sprites/card_midbg.png",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds
                )
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Season Progress Bar
                    Box(
                        modifier = Modifier.weight(1f).height(26.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        NineSliceAssetSprite(
                            path = "sprites/DC_jingdubg.png",
                            modifier = Modifier.fillMaxSize().padding(start = 12.dp),
                            sliceFraction = 0.38f,
                            horizontalOnly = true
                        )
                        NineSliceAssetSprite(
                            path = "sprites/liansheng_jingdutiao.png",
                            modifier = Modifier
                                .padding(start = 16.dp, end = 4.dp)
                                .fillMaxWidth((collectedTotal / 81f).coerceIn(0.12f, 1f))
                                .height(18.dp),
                            sliceFraction = 0.38f,
                            horizontalOnly = true
                        )
                        AssetSprite(
                            path = "sprites/card_jinduicon.png",
                            modifier = Modifier.size(34.dp)
                        )
                        OutlinedGameText(
                            text = "$collectedTotal / 81",
                            fontSize = 12.sp,
                            strokeWidthPx = 5f,
                            modifier = Modifier.align(Alignment.Center).padding(start = 12.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    // Season Timer Pill (`liansheng_jiesuan_jingdu1.png` + `Task_time.png`)
                    Box(
                        modifier = Modifier.width(108.dp).height(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        NineSliceAssetSprite(
                            path = "sprites/liansheng_jiesuan_jingdu1.png",
                            modifier = Modifier.fillMaxSize(),
                            sliceFraction = 0.36f,
                            horizontalOnly = true
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            AssetSprite(path = "sprites/Task_time.png", modifier = Modifier.size(16.dp))
                            OutlinedGameText(
                                text = "29d 14h",
                                fontSize = 11.sp,
                                fillColor = colorResource(R.color.ui_text_gold),
                                strokeWidthPx = 4.5f
                            )
                        }
                    }
                }
            }

            // 4. Bottom Decorative Frame + 3x3 Theme Sets Grid (`SmallThemeItem`) OR 3x3 Individual Cards (`CardThemeUI`)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                NineSliceAssetSprite(
                    path = "sprites/card_buttombg2.png",
                    modifier = Modifier.fillMaxSize(),
                    sliceFraction = 0.35f
                )

                val activeSet = selectedThemeSet
                if (activeSet == null) {
                    // 3x3 Grid of the 9 Card Theme Sets (`card_theme1_2.png`..`card_theme9_2.png` + `theme_1.png`..`theme_9.png` + `card_theme1bg.png`..`card_theme9bg.png`)
                    Column(
                        modifier = Modifier.fillMaxSize().padding(8.dp),
                        verticalArrangement = Arrangement.SpaceEvenly
                    ) {
                        for (rowIdx in 0 until 3) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                for (colIdx in 0 until 3) {
                                    val setNum = rowIdx * 3 + colIdx + 1
                                    val setCollected = if (setNum == 1) 9 else (10 - setNum).coerceIn(2, 8)
                                    BouncySpriteButton(
                                        onClick = { selectedThemeSet = setNum },
                                        modifier = Modifier.width(102.dp).height(110.dp)
                                    ) {
                                        // Royal Crest Frame (`card_theme1_2.png` .. `card_theme9_2.png`)
                                        AssetSprite(
                                            path = "sprites/card_theme${setNum}_2.png",
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        // Theme Set Artwork (`theme_1.png` .. `theme_9.png`)
                                        AssetSprite(
                                            path = "sprites/theme_$setNum.png",
                                            modifier = Modifier.size(62.dp).offset(y = (-12).dp)
                                        )
                                        // Set Title Ribbon (`card_theme1bg.png` .. `card_theme9bg.png`)
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomCenter)
                                                .offset(y = (-14).dp)
                                                .width(92.dp)
                                                .height(26.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            AssetSprite(
                                                path = "sprites/card_theme${setNum}bg.png",
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.FillBounds
                                            )
                                            OutlinedGameText(
                                                text = themeNames[setNum - 1],
                                                fontSize = 9.sp,
                                                fillColor = colorResource(R.color.ui_text_white),
                                                strokeWidthPx = 4f
                                            )
                                        }
                                        // Mini Progress Bar (`card_jindubg.png` + `card_jindu.png` or `card_wanchengicon.png`)
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomCenter)
                                                .width(78.dp)
                                                .height(15.dp),
                                            contentAlignment = Alignment.CenterStart
                                        ) {
                                            AssetSprite(
                                                path = "sprites/card_jindubg.png",
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.FillBounds
                                            )
                                            AssetSprite(
                                                path = "sprites/card_jindu.png",
                                                modifier = Modifier
                                                    .fillMaxWidth(setCollected / 9f)
                                                    .height(11.dp)
                                                    .padding(horizontal = 2.dp),
                                                contentScale = ContentScale.FillBounds
                                            )
                                            OutlinedGameText(
                                                text = "$setCollected/9",
                                                fontSize = 9.sp,
                                                strokeWidthPx = 4f,
                                                modifier = Modifier.align(Alignment.Center)
                                            )
                                        }
                                        if (setNum <= 2) {
                                            AssetSprite(
                                                path = "sprites/card_newsbg.png",
                                                modifier = Modifier
                                                    .width(36.dp)
                                                    .height(18.dp)
                                                    .align(Alignment.TopEnd)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // `CardThemeUI` Detail View: 3x3 Collectible Cards (`theme{N}_1.png`..`theme{N}_9.png` on `card_kamian1..3.png` / `card_kabei.png`)
                    Column(
                        modifier = Modifier.fillMaxSize().padding(8.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BouncySpriteButton(
                                onClick = { selectedThemeSet = null },
                                modifier = Modifier.size(38.dp)
                            ) {
                                AssetSprite(path = "sprites/card_fanyebg.png", modifier = Modifier.fillMaxSize())
                                AssetSprite(path = "sprites/card_fanye.png", modifier = Modifier.size(22.dp))
                            }
                            OutlinedGameText(
                                text = "${themeNames[activeSet - 1]} (Tap card or arrow to return)",
                                fontSize = 12.sp,
                                fillColor = colorResource(R.color.ui_text_gold),
                                strokeWidthPx = 5f
                            )
                            Spacer(modifier = Modifier.size(38.dp))
                        }

                        for (r in 0 until 3) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                for (c in 0 until 3) {
                                    val cardNum = r * 3 + c + 1
                                    val isCardUnlocked = cardNum <= 7 || activeSet == 1
                                    val frameSprite = when {
                                        !isCardUnlocked -> "sprites/card_kabei.png"
                                        cardNum >= 8 -> "sprites/card_kamian2.png"
                                        cardNum >= 5 -> "sprites/card_kamian3.png"
                                        else -> "sprites/card_kamian1.png"
                                    }
                                    BouncySpriteButton(
                                        onClick = { selectedThemeSet = null },
                                        modifier = Modifier.width(92.dp).height(102.dp)
                                    ) {
                                        AssetSprite(
                                            path = frameSprite,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.FillBounds
                                        )
                                        if (isCardUnlocked) {
                                            AssetSprite(
                                                path = "sprites/theme${activeSet}_$cardNum.png",
                                                modifier = Modifier.size(56.dp).offset(y = (-6).dp)
                                            )
                                            // Water-drop stars at top (`card_kabeishuidi2.png`)
                                            Row(
                                                modifier = Modifier.align(Alignment.TopCenter).padding(top = 5.dp),
                                                horizontalArrangement = Arrangement.spacedBy(1.dp)
                                            ) {
                                                val stars = (cardNum / 3 + 1).coerceIn(1, 4)
                                                repeat(stars) {
                                                    AssetSprite(
                                                        path = "sprites/card_kabeishuidi2.png",
                                                        modifier = Modifier.size(11.dp)
                                                    )
                                                }
                                            }
                                            // Bottom Name Ribbon (`card_theme{N}_weizidi1.png`)
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.BottomCenter)
                                                    .padding(bottom = 5.dp)
                                                    .width(80.dp)
                                                    .height(18.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                AssetSprite(
                                                    path = "sprites/card_theme${activeSet}_weizidi1.png",
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentScale = ContentScale.FillBounds
                                                )
                                                OutlinedGameText(
                                                    text = "Card #$cardNum",
                                                    fontSize = 8.sp,
                                                    strokeWidthPx = 3.5f
                                                )
                                            }
                                        } else {
                                            // Locked Card Back Water Drops (`card_kabeishuidi.png`)
                                            Row(
                                                modifier = Modifier.align(Alignment.TopCenter).padding(top = 6.dp),
                                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                repeat(3) {
                                                    AssetSprite(
                                                        path = "sprites/card_kabeishuidi.png",
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Exact `SettingUI`, `TaskUI`, `DaliyChallengeUI`, `WinStreakUI`, `TowerClimbUI`, and `TimedChallengePopupUI`
 * from `ui_hierarchy.txt` (lines 1474-1508):
 * - Outer Frame: `NineSliceAssetSprite("sprites/tongyongbg1.png")` (988x391 9-sliced royal purple & gold frame!)
 * - Inner Board: `NineSliceAssetSprite("sprites/tongyongbg3.png")` (206x203 9-sliced glossy cream inner board!)
 * - Sub-Cards: `NineSliceAssetSprite("sprites/tongyongbg3_2.png")`
 * - Top Header Ribbon: `sprites/tongyongbg1biatoubg.png` + `sprites/closebutton.png`
 */
@Composable
private fun OriginalPopupOverlay(
    modal: ActiveModal,
    musicEnabled: Boolean,
    soundEnabled: Boolean,
    vibrationEnabled: Boolean,
    winStreak: Int,
    currentLevel: Int,
    onToggleMusic: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleVibration: () -> Unit,
    onPlayEventLevel: () -> Unit,
    onClose: () -> Unit
) {
    val popScale = remember(modal) { Animatable(0.78f) }
    LaunchedEffect(modal) {
        popScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.scrim_modal_overlay))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClose
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(344.dp)
                .height(446.dp)
                .scale(popScale.value)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            contentAlignment = Alignment.TopCenter
        ) {
            // 1. Authentic 9-Sliced Royal Purple & Gold Popup Frame (`tongyongbg1.png`)
            NineSliceAssetSprite(
                path = "sprites/${stringResource(R.string.asset_sprite_popup_outer_frame)}",
                modifier = Modifier.fillMaxSize(),
                sliceFraction = 0.38f
            )

            // 2. Authentic 9-Sliced Glossy Cream Inner Board (`tongyongbg3.png`)
            NineSliceAssetSprite(
                path = "sprites/${stringResource(R.string.asset_sprite_popup_inner_board)}",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 54.dp, bottom = 22.dp, start = 18.dp, end = 18.dp),
                sliceFraction = 0.38f
            )

            // 3. Top Header Ribbon (`tongyongbg1biatoubg.png`)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .offset(y = (-18).dp),
                contentAlignment = Alignment.Center
            ) {
                AssetSprite(
                    path = "sprites/${stringResource(R.string.asset_sprite_popup_header_ribbon)}",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds
                )
                val title = when (modal) {
                    ActiveModal.SETTINGS -> stringResource(R.string.popup_settings_title).uppercase()
                    ActiveModal.DAILY_TASK -> "DAILY TASKS"
                    ActiveModal.DAILY_CHALLENGE -> "DAILY CHALLENGE"
                    ActiveModal.WIN_STREAK -> "WIN STREAK"
                    ActiveModal.TOWER_CLIMB -> "WORLD TREE"
                    ActiveModal.TIMED_CHALLENGE -> "TIMED RACE"
                    ActiveModal.NONE -> ""
                }
                OutlinedGameText(
                    text = title,
                    fontSize = 22.sp,
                    fillColor = colorResource(R.color.ui_text_gold),
                    outlineColor = colorResource(R.color.ui_stroke_purple_heavy),
                    strokeWidthPx = 6.5f
                )
            }

            // 4. Close Button (`closebutton.png`)
            BouncySpriteButton(
                onClick = onClose,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 6.dp, y = (-16).dp)
                    .size(46.dp)
            ) {
                AssetSprite(
                    path = "sprites/${stringResource(R.string.asset_sprite_popup_close_btn)}",
                    modifier = Modifier.fillMaxSize()
                )
            }

            // 5. Modal Body Content using 100% Authentic Original Sprites
            if (modal == ActiveModal.SETTINGS) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 68.dp, bottom = 32.dp, start = 28.dp, end = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Sub-panel 1: Sound / Music / Vibration (`tongyongbg3_2.png` + `tongyong_sz_bg1..3.png`)
                    Box(
                        modifier = Modifier.fillMaxWidth().height(126.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        NineSliceAssetSprite(
                            path = "sprites/${stringResource(R.string.asset_sprite_popup_sub_card)}",
                            modifier = Modifier.fillMaxSize(),
                            sliceFraction = 0.36f
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SettingIconToggle(
                                iconPath = "sprites/icon_music.png",
                                label = stringResource(R.string.popup_settings_music),
                                enabled = musicEnabled,
                                onClick = onToggleMusic
                            )
                            SettingIconToggle(
                                iconPath = "sprites/icon_sound.png",
                                label = stringResource(R.string.popup_settings_sound),
                                enabled = soundEnabled,
                                onClick = onToggleSound
                            )
                            SettingIconToggle(
                                iconPath = "sprites/icon_vibration.png",
                                label = stringResource(R.string.popup_settings_vibration),
                                enabled = vibrationEnabled,
                                onClick = onToggleVibration
                            )
                        }
                    }

                    // Sub-panel 2: Color Symbols / Mark Water (`tongyongbg3_2.png` + `tongyong_sz_icon1..3.png`)
                    Box(
                        modifier = Modifier.fillMaxWidth().height(68.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        NineSliceAssetSprite(
                            path = "sprites/${stringResource(R.string.asset_sprite_popup_sub_card)}",
                            modifier = Modifier.fillMaxSize(),
                            sliceFraction = 0.36f
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            AssetSprite(path = "sprites/tongyong_sz_icon1.png", modifier = Modifier.size(42.dp))
                            Text(
                                text = stringResource(R.string.popup_settings_colorblind),
                                style = TextStyle(
                                    color = colorResource(R.color.ui_text_brown_dark),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black
                                ),
                                modifier = Modifier.weight(1f).padding(horizontal = 10.dp)
                            )
                            Box(modifier = Modifier.width(56.dp).height(28.dp), contentAlignment = Alignment.CenterEnd) {
                                AssetSprite(
                                    path = "sprites/tongyong_sz_bg2.png",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.FillBounds
                                )
                                AssetSprite(
                                    path = "sprites/tongyong_sz_button.png",
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }

                    // Bottom Action Buttons (`setting_button1.png` & `setting_button3.png` 9-sliced)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BouncySpriteButton(
                            onClick = onClose,
                            modifier = Modifier.width(124.dp).height(56.dp)
                        ) {
                            NineSliceAssetSprite(
                                path = "sprites/setting_button1.png",
                                modifier = Modifier.fillMaxSize(),
                                sliceFraction = 0.38f,
                                horizontalOnly = true
                            )
                            OutlinedGameText(
                                text = stringResource(R.string.popup_settings_home),
                                fontSize = 17.sp,
                                strokeWidthPx = 6f
                            )
                        }
                        BouncySpriteButton(
                            onClick = onClose,
                            modifier = Modifier.width(124.dp).height(56.dp)
                        ) {
                            NineSliceAssetSprite(
                                path = "sprites/setting_button3.png",
                                modifier = Modifier.fillMaxSize(),
                                sliceFraction = 0.38f,
                                horizontalOnly = true
                            )
                            OutlinedGameText(
                                text = stringResource(R.string.victory_continue),
                                fontSize = 17.sp,
                                outlineColor = colorResource(R.color.ui_stroke_green_heavy),
                                strokeWidthPx = 6f
                            )
                        }
                    }
                }
            } else {
                // Authentic Event Popup Content (`TaskUI`, `DaliyChallengeUI`, `WinStreakUI`, `TowerClimbUI`, `TimedChallengePopupUI`)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 66.dp, bottom = 30.dp, start = 26.dp, end = 26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Event Banner Card (`Task_mainbg6.png` 9-sliced)
                    Box(
                        modifier = Modifier.fillMaxWidth().height(132.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        NineSliceAssetSprite(
                            path = "sprites/Task_mainbg6.png",
                            modifier = Modifier.fillMaxSize(),
                            sliceFraction = 0.36f
                        )
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val centerIcon = when (modal) {
                                ActiveModal.DAILY_TASK -> "sprites/Task_box2.png"
                                ActiveModal.DAILY_CHALLENGE -> "sprites/DC_icon.png"
                                ActiveModal.WIN_STREAK -> "sprites/liansheng_mainicon.png"
                                ActiveModal.TOWER_CLIMB -> "sprites/WorldTree_cat.png"
                                ActiveModal.TIMED_CHALLENGE -> "sprites/tc_rukou_jieduan1icon.png"
                                else -> "sprites/Task_box1.png"
                            }
                            AssetSprite(
                                path = centerIcon,
                                modifier = Modifier.size(84.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f).padding(start = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Complete Level $currentLevel to claim event chest!",
                                    style = TextStyle(
                                        color = colorResource(R.color.ui_text_brown_dark),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                )
                                // Progress Bar (`Task_jindubg2.png` + `Task_jindutiao2.png`)
                                Box(
                                    modifier = Modifier.fillMaxWidth().height(24.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    NineSliceAssetSprite(
                                        path = "sprites/Task_jindubg2.png",
                                        modifier = Modifier.fillMaxSize(),
                                        sliceFraction = 0.38f,
                                        horizontalOnly = true
                                    )
                                    NineSliceAssetSprite(
                                        path = "sprites/Task_jindutiao2.png",
                                        modifier = Modifier
                                            .fillMaxWidth((winStreak.coerceIn(1, 5) / 5f))
                                            .height(18.dp)
                                            .padding(horizontal = 3.dp),
                                        sliceFraction = 0.38f,
                                        horizontalOnly = true
                                    )
                                    OutlinedGameText(
                                        text = "$winStreak / 5",
                                        fontSize = 11.sp,
                                        strokeWidthPx = 4.5f,
                                        modifier = Modifier.align(Alignment.Center)
                                    )
                                }
                            }
                        }
                    }

                    // 3 Stage Milestones (`tc_rukou_jieduan1icon..3icon.png` + `Task_box1..2.png`)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val stages = listOf(
                            Pair("sprites/tc_rukou_jieduan1icon.png", "+200"),
                            Pair("sprites/tc_rukou_jieduan2icon.png", "+500"),
                            Pair("sprites/tc_rukou_jieduan3icon.png", "+1,000")
                        )
                        stages.forEach { st ->
                            Box(
                                modifier = Modifier.width(82.dp).height(86.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                NineSliceAssetSprite(
                                    path = "sprites/${stringResource(R.string.asset_sprite_popup_sub_card)}",
                                    modifier = Modifier.fillMaxSize(),
                                    sliceFraction = 0.36f
                                )
                                AssetSprite(
                                    path = st.first,
                                    modifier = Modifier.size(48.dp).offset(y = (-8).dp)
                                )
                                OutlinedGameText(
                                    text = st.second,
                                    fontSize = 12.sp,
                                    fillColor = colorResource(R.color.ui_text_gold),
                                    strokeWidthPx = 4.5f,
                                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 6.dp)
                                )
                            }
                        }
                    }

                    // Play Event Level Button (`mainbutton1bg.png` + `mainbutton1.png`)
                    BouncySpriteButton(
                        onClick = onPlayEventLevel,
                        modifier = Modifier
                            .width(206.dp)
                            .height(82.dp)
                    ) {
                        NineSliceAssetSprite(
                            path = "sprites/${stringResource(R.string.asset_sprite_play_btn_frame)}",
                            modifier = Modifier.fillMaxSize(),
                            sliceFraction = 0.40f,
                            horizontalOnly = true
                        )
                        NineSliceAssetSprite(
                            path = "sprites/${stringResource(R.string.asset_sprite_play_btn_face)}",
                            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 7.dp),
                            sliceFraction = 0.40f,
                            horizontalOnly = true
                        )
                        OutlinedGameText(
                            text = stringResource(R.string.home_play_level_format, currentLevel),
                            fontSize = 22.sp,
                            outlineColor = colorResource(R.color.ui_stroke_green_heavy),
                            strokeWidthPx = 7f
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingIconToggle(
    iconPath: String,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        BouncySpriteButton(
            onClick = onClick,
            modifier = Modifier.size(60.dp)
        ) {
            AssetSprite(
                path = "sprites/tongyong_sz_bg1.png",
                modifier = Modifier.fillMaxSize()
            )
            AssetSprite(
                path = iconPath,
                modifier = Modifier.size(32.dp)
            )
        }
        // Authentic Switch Track (`tongyong_sz_bg2.png` ON / `tongyong_sz_bg3.png` OFF) + Knob (`tongyong_sz_button.png`)
        Box(
            modifier = Modifier
                .width(54.dp)
                .height(24.dp)
                .clickable(onClick = onClick),
            contentAlignment = if (enabled) Alignment.CenterEnd else Alignment.CenterStart
        ) {
            AssetSprite(
                path = if (enabled) "sprites/tongyong_sz_bg2.png" else "sprites/tongyong_sz_bg3.png",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds
            )
            AssetSprite(
                path = "sprites/tongyong_sz_button.png",
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = label,
            style = TextStyle(
                color = colorResource(R.color.ui_text_brown_dark),
                fontSize = 11.sp,
                fontWeight = FontWeight.Black
            )
        )
    }
}
