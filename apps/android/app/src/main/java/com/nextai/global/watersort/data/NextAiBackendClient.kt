package com.nextai.global.watersort.data

import com.nextai.global.watersort.model.LeaderboardEntry

/**
 * NextAI Internal State & Leaderboard Provider.
 *
 * Security & Google Play Device and Network Abuse Policy Compliance:
 * - Zero cleartext HTTP endpoints or private LAN/loopback IP probing.
 * - Zero unencrypted socket transmission of user/device identifiers.
 * - Enforces HTTPS-only validation (`https://`) if an external endpoint is ever supplied.
 */
object NextAiBackendClient {

    fun isSecureHttpsEndpoint(url: String): Boolean {
        return url.startsWith("https://", ignoreCase = true)
    }

    fun defaultOfflineLeaderboard(playerScore: Int): List<LeaderboardEntry> {
        val raw = mutableListOf(
            Triple("GrandAlchemist", "Player", 4570),
            Triple("You (NextAI Player)", "Player", playerScore),
            Triple("AlphaChem_AI", "Craze Bot (+18/h)", 1420),
            Triple("NeonPours_AI", "Craze Bot (+15/h)", 1290),
            Triple("RubyFlask_AI", "Common Bot (+7/h)", 860),
            Triple("CalmDroplet_AI", "Lazy Bot (+2/h)", 390)
        )
        raw.sortByDescending { it.third }
        return raw.mapIndexed { idx, item ->
            LeaderboardEntry(
                rank = idx + 1,
                id = "ENTRY_${idx + 1}",
                name = item.first,
                behaviorLabel = item.second,
                score = item.third
            )
        }
    }

    fun syncPlayerStateAsync(
        playerId: String,
        currentLevel: Int,
        coinsBalance: Int,
        onComplete: (Boolean) -> Unit = {}
    ) {
        if (playerId.isBlank() || currentLevel < 1 || coinsBalance < 0) {
            onComplete(false)
            return
        }
        onComplete(true)
    }
}
