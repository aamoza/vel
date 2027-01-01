package com.example

import com.example.data.SaveData
import com.example.data.SaveRepository
import com.example.engine.LevelCatalog
import com.example.engine.LevelValidator
import com.example.engine.Match3Engine
import com.example.model.BoosterType
import com.example.model.LevelTier
import com.example.model.ObstacleType
import com.example.model.SpecialComboType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.io.path.createTempDirectory

class VelqoraEngineTest {

    @Test
    fun all1000LevelsPassValidationAndAreUnique() {
        val summary = LevelValidator.validateAll()
        assertEquals("Expected exactly 1000 levels", 1000, summary.totalChecked)
        assertEquals("Failure found: ${summary.firstFailure}", 0, summary.failed)
        assertEquals("All 1000 levels must pass", 1000, summary.passed)
        assertEquals("All 1000 levels must have unique signatures", 1000, summary.uniqueSignatures)
    }

    @Test
    fun realmCadenceMatchesSpec() {
        assertEquals(10, LevelCatalog.realms.size)
        assertEquals(20, ObstacleType.entries.count { it != ObstacleType.NONE })
        assertEquals(15, SpecialComboType.entries.size)

        assertEquals(LevelTier.SPECIAL, LevelCatalog.getLevel(10).tier)
        assertEquals(LevelTier.HARD, LevelCatalog.getLevel(25).tier)
        assertEquals(LevelTier.BOSS, LevelCatalog.getLevel(50).tier)
        assertEquals(LevelTier.FINALE, LevelCatalog.getLevel(100).tier)
        assertEquals(LevelTier.FINALE, LevelCatalog.getLevel(1000).tier)
    }

    @Test
    fun hintMovesExecuteAndAwardScore() {
        val testLevels = listOf(1, 7, 25, 50, 100, 500, 777, 1000)
        testLevels.forEach { id ->
            val spec = LevelCatalog.getLevel(id)
            val engine = Match3Engine(spec)
            val hint = engine.findHintMove()
            assertNotNull("Level $id must have a valid move", hint)
            val (a, b) = hint!!
            val res = engine.trySwap(a.first, a.second, b.first, b.second)
            assertTrue("Hint move must be valid on level $id", res.valid)
            assertTrue("Valid move must award positive score on level $id", res.scoreGained > 0)
            assertTrue("Board must still have a valid move after swap on level $id", engine.hasValidMove())
        }
    }

    @Test
    fun boostersClearCellsAndReturnValidResult() {
        val spec = LevelCatalog.getLevel(15)
        val engine = Match3Engine(spec)
        val bombRes = engine.activateBooster(BoosterType.CRYSTAL_BOMB, 3, 3)
        assertTrue(bombRes.valid)
        assertTrue(bombRes.scoreGained > 0)
        val beamRes = engine.activateBooster(BoosterType.LIGHT_BEAM, 4, 4)
        assertTrue(beamRes.valid)
        val rainbowRes = engine.activateBooster(BoosterType.RAINBOW_CORE, 2, 2)
        assertTrue(rainbowRes.valid)
        val shuffleRes = engine.activateBooster(BoosterType.SHUFFLE, 0, 0)
        assertTrue(shuffleRes.valid)
    }
}
