package com.nextai.global.watersort

import com.nextai.global.watersort.domain.WaterSortEngine
import com.nextai.global.watersort.model.GameModeType
import com.nextai.global.watersort.model.NextAiDesignCatalog
import com.nextai.global.watersort.model.TubeState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * NextAI Water Sort Magic Suite — Automated Unit Test Suite (JUnit 4)
 * Owner: Agent 6 (TESTER)
 */
class WaterSortEngineTest {

    @Test
    fun `bfs solver finds exact minimum steps for 2-color swap`() {
        val tubes = listOf(
            TubeState(id = 0, layers = listOf(1, 1, 2, 2)),
            TubeState(id = 1, layers = listOf(2, 2, 1, 1)),
            TubeState(id = 2, layers = emptyList())
        )
        val result = WaterSortEngine.solveBfs(tubes, capacity = 4)
        assertTrue(result.solvable)
        assertEquals(3, result.minSteps)
        assertNotNull(result.nextMove)
    }

    @Test
    fun `mystery layer reveals and curtain lock opens on matching tube completion`() {
        val tubes = listOf(
            TubeState(id = 0, layers = listOf(2, 1, 1, 1), mysteryIndices = setOf(0)),
            TubeState(id = 1, layers = listOf(1)),
            TubeState(id = 2, layers = emptyList(), curtainColorId = 1)
        )
        assertFalse(WaterSortEngine.canPour(tubes, 0, 2, 4))
        val outcome = WaterSortEngine.executePour(tubes, 0, 1, 4)
        assertEquals(3, outcome.movedCount)
        assertTrue(outcome.completedTargetTube)
        assertTrue(outcome.nextTubes[0].mysteryIndices.isEmpty())
        assertNull(outcome.nextTubes[2].curtainColorId)
    }

    @Test
    fun `all 10 game modes generate valid levels and 8-layer big pipe topology`() {
        for (mode in GameModeType.values()) {
            val lvl = WaterSortEngine.generateLevelForMode(mode, levelId = 10)
            assertEquals(mode, lvl.mode)
            val expectedCap = if (mode == GameModeType.SPECIAL_BIG_PIPE) 8 else 4
            assertEquals(expectedCap, lvl.tubeCapacity)
            assertTrue(lvl.tubes.size >= 5)
        }
    }

    @Test
    fun `design catalog enforces 13 liquid colors, 13 NextAI IAP SKUs, and Google test ad keys`() {
        assertEquals(13, NextAiDesignCatalog.LIQUIDS_13.size)
        assertEquals(13, NextAiDesignCatalog.IAP_CATALOG_13.size)
        assertTrue(
            NextAiDesignCatalog.IAP_CATALOG_13.all {
                it.skuCode.startsWith("com.nextai.global.watersort.pack")
            }
        )
        assertEquals("ca-app-pub-3940256099942544~3347511713", NextAiDesignCatalog.ADMOB_TEST_APP_ID)
    }
}
