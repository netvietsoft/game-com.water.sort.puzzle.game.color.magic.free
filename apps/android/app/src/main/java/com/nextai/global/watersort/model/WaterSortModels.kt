package com.nextai.global.watersort.model

/**
 * NextAI Water Sort Magic Suite — Canonical Domain Models
 * Package: com.nextai.global.watersort.model
 */

enum class GameModeType(
    val modeId: Int,
    val code: String,
    val titleVi: String,
    val defaultCapacity: Int,
    val unlockLevel: Int
) {
    NORMAL_CAMPAIGN(1, "NORMAL_CAMPAIGN", "Chiến Dịch Cổ Điển", 4, 1),
    DAILY_CHALLENGE(2, "DAILY_CHALLENGE", "Thử Thách Hàng Ngày", 4, 8),
    SPECIAL_GOLD(3, "SPECIAL_GOLD", "Săn Vàng Đặc Biệt (x3)", 4, 15),
    SPECIAL_LIMITED_TIME(4, "SPECIAL_LIMITED_TIME", "Đếm Ngược Thời Gian", 4, 22),
    SPECIAL_BIG_PIPE(5, "SPECIAL_BIG_PIPE", "Ống Khổng Lồ (8 Tầng)", 8, 30),
    MECHANIC_MARK_HIDDEN(6, "MECHANIC_MARK_HIDDEN", "Nước Ẩn Dấu Hỏi (?)", 4, 5),
    MECHANIC_CURTAIN_CLOTH(7, "MECHANIC_CURTAIN_CLOTH", "Rèm Khóa & Chìa Khóa", 4, 18),
    MECHANIC_LINKED_SCROLL(8, "MECHANIC_LINKED_SCROLL", "Ống Xích Đôi & Băng Chuyền", 4, 35),
    META_JOURNEY_CARD(9, "META_JOURNEY_CARD", "Hành Trình & Thẻ Bài", 4, 10),
    LIVEOPS_TOWER_RANK(10, "LIVEOPS_TOWER_RANK", "Leo Tháp & Đấu Hạng Bot", 4, 12);

    companion object {
        fun fromCode(code: String): GameModeType {
            return values().firstOrNull { it.code.equals(code, ignoreCase = true) }
                ?: NORMAL_CAMPAIGN
        }
    }
}

enum class BotBehaviorType(val label: String, val hourlyRate: Int) {
    Lazy("Lazy Bot (+2/h)", 2),
    Common("Common Bot (+7/h)", 7),
    Craze("Craze Bot (+18/h)", 18)
}

data class LiquidColorToken(
    val id: Int,
    val tokenName: String,
    val bodyHex: Long,
    val meniscusLightHex: Long,
    val capNutHex: Long,
    val symbol: String,
    val displayVi: String
)

data class TubeState(
    val id: Int,
    val layers: List<Int>,
    val mysteryIndices: Set<Int> = emptySet(),
    val curtainColorId: Int? = null,
    val linkedTubeId: Int? = null,
    val isScrolling: Boolean = false
)

data class SolverStep(
    val fromTube: Int,
    val toTube: Int,
    val colorId: Int,
    val layersMoved: Int
)

data class SolverResult(
    val solvable: Boolean,
    val minSteps: Int,
    val nextMove: Pair<Int, Int>?,
    val solutionPath: List<SolverStep>,
    val statesExplored: Int
)

data class LevelConfig(
    val levelId: Int,
    val mode: GameModeType,
    val tubeCapacity: Int,
    val timeLimitSeconds: Int?,
    val bonusCoinsMultiplier: Int,
    val tubes: List<TubeState>,
    val bfsMinSteps: Int,
    val bfsHintMove: Pair<Int, Int>?
)

data class IapProduct(
    val productId: Int,
    val skuCode: String,
    val productName: String,
    val priceUsd: Double,
    val coinsGranted: Int,
    val undoGranted: Int,
    val addBottleGranted: Int,
    val removeAdsPermanent: Boolean
)

data class LeaderboardEntry(
    val rank: Int,
    val id: String,
    val name: String,
    val behaviorLabel: String,
    val score: Int
)

object NextAiDesignCatalog {
    const val ADMOB_TEST_APP_ID = "ca-app-pub-3940256099942544~3347511713"
    const val ADMOB_TEST_BANNER_ID = "ca-app-pub-3940256099942544/6300978111"
    const val ADMOB_TEST_INTERSTITIAL_ID = "ca-app-pub-3940256099942544/1033173712"
    const val ADMOB_TEST_REWARDED_ID = "ca-app-pub-3940256099942544/5224354917"

    val LIQUIDS_13: List<LiquidColorToken> = listOf(
        LiquidColorToken(1, "crimson_ruby", 0xFFDA2F3D, 0xFFDD4451, 0xFFCE2232, "♦", "Đỏ Ruby"),
        LiquidColorToken(2, "amber_gold", 0xFFFEAC1B, 0xFFFFC050, 0xFFF1C100, "★", "Vàng Hổ Phách"),
        LiquidColorToken(3, "azure_sky", 0xFF129AD5, 0xFF32BBF5, 0xFF009FF1, "●", "Xanh Lam Ngọc"),
        LiquidColorToken(4, "lime_emerald", 0xFF7AA100, 0xFF99C218, 0xFF148025, "▲", "Xanh Lục Bảo"),
        LiquidColorToken(5, "amethyst_violet", 0xFFA120EE, 0xFFBE4CFF, 0xFFD138D7, "■", "Tím Thạch Anh"),
        LiquidColorToken(6, "cobalt_royal", 0xFF2A59E1, 0xFF4370F5, 0xFF3E3EDE, "✦", "Xanh Hoàng Gia"),
        LiquidColorToken(7, "sakura_pink", 0xFFFF78DE, 0xFFFFA0E8, 0xFFFC6593, "♥", "Hồng Anh Đào"),
        LiquidColorToken(8, "tangerine_flame", 0xFFEC6914, 0xFFFE8435, 0xFFEC6226, "☀", "Cam Rực Lửa"),
        LiquidColorToken(9, "deep_forest", 0xFF00683B, 0xFF007B57, 0xFF00CAAB, "♣", "Xanh Rừng Sâu"),
        LiquidColorToken(10, "peach_nectar", 0xFFFABC9B, 0xFFFFCFB4, 0xFFBCB6D4, "⬢", "Cam Đào Nhạt"),
        LiquidColorToken(11, "lavender_mist", 0xFFC48DEE, 0xFFD8A6FF, 0xFF82CC2B, "✿", "Tím Oải Hương"),
        LiquidColorToken(12, "plum_magenta", 0xFF7D1B72, 0xFFA31E99, 0xFF9D5836, "▼", "Tím Mận Chín"),
        LiquidColorToken(13, "cocoa_bronze", 0xFFAB6048, 0xFFC97A60, 0xFF312F3E, "◈", "Nâu Đồng Cổ")
    )

    val IAP_CATALOG_13: List<IapProduct> = listOf(
        IapProduct(1, "com.nextai.global.watersort.pack2", "NextAI Coin Pack XS", 0.99, 500, 1, 0, false),
        IapProduct(2, "com.nextai.global.watersort.pack8", "NextAI Starter Bundle S", 1.99, 1200, 2, 1, false),
        IapProduct(3, "com.nextai.global.watersort.pack3", "NextAI Coin & Prop Pack M", 4.99, 3000, 5, 2, false),
        IapProduct(4, "com.nextai.global.watersort.pack9", "NextAI Special Offer Pack", 4.99, 3500, 5, 3, false),
        IapProduct(5, "com.nextai.global.watersort.pack1", "NextAI Remove Ads Forever", 5.99, 0, 0, 0, true),
        IapProduct(6, "com.nextai.global.watersort.pack4", "NextAI VIP No-Ads + Booster", 9.99, 5000, 10, 5, true),
        IapProduct(7, "com.nextai.global.watersort.pack10", "NextAI Super Value Bundle", 12.99, 8000, 12, 6, false),
        IapProduct(8, "com.nextai.global.watersort.pack5", "NextAI Mega Coin Chest", 19.99, 15000, 20, 10, false),
        IapProduct(9, "com.nextai.global.watersort.pack11", "NextAI Master Sort Bundle", 29.99, 25000, 35, 15, false),
        IapProduct(10, "com.nextai.global.watersort.pack6", "NextAI Royal Treasury Pack", 39.99, 36000, 50, 20, false),
        IapProduct(11, "com.nextai.global.watersort.pack12", "NextAI Legend Chest Pack", 49.99, 50000, 70, 30, false),
        IapProduct(12, "com.nextai.global.watersort.pack7", "NextAI Ultimate Whale A", 79.99, 90000, 120, 50, false),
        IapProduct(13, "com.nextai.global.watersort.pack13", "NextAI Ultimate Whale B", 79.99, 100000, 150, 60, false)
    )

    fun colorById(id: Int): LiquidColorToken {
        return LIQUIDS_13[(id - 1).mod(LIQUIDS_13.size)]
    }
}
