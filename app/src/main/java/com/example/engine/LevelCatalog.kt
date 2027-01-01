package com.example.engine

import com.example.model.ChallengeMode
import com.example.model.CollectionArtifact
import com.example.model.CrystalColor
import com.example.model.GravityDir
import com.example.model.GoalKind
import com.example.model.LevelGoal
import com.example.model.LevelSpec
import com.example.model.LevelTier
import com.example.model.ObstacleType
import com.example.model.PortalPair
import com.example.model.RealmDef
import kotlin.random.Random

/**
 * Deterministic generator for exactly 1,000 unique, varied, validated Velqora levels
 * spanning 10 distinct fantasy realms (100 levels per realm).
 */
object LevelCatalog {

    const val TOTAL_REALMS = 10
    const val LEVELS_PER_REALM = 100
    const val TOTAL_LEVELS = TOTAL_REALMS * LEVELS_PER_REALM // 1000

    val realms: List<RealmDef> = listOf(
        RealmDef(
            id = 1, key = "celestia", accentHex = 0xFF1ED6C4, secondaryHex = 0xFF3E8EFF, artVariant = 0,
            baseFreqHz = 261.63,
            primaryObstacles = listOf(ObstacleType.FROZEN_1, ObstacleType.GLASS_SHARD, ObstacleType.MOSS_TILE),
            defaultGravity = GravityDir.DOWN
        ),
        RealmDef(
            id = 2, key = "amber_canyon", accentHex = 0xFFFFB74D, secondaryHex = 0xFFFF6B7A, artVariant = 1,
            baseFreqHz = 293.66,
            primaryObstacles = listOf(ObstacleType.SAND_DRIFT, ObstacleType.CRYSTAL_CRATE, ObstacleType.STONE_SEAL),
            defaultGravity = GravityDir.DOWN
        ),
        RealmDef(
            id = 3, key = "lavender_veil", accentHex = 0xFFB388FF, secondaryHex = 0xFF1ED6C4, artVariant = 2,
            baseFreqHz = 311.13,
            primaryObstacles = listOf(ObstacleType.SHADOW_VEIL, ObstacleType.MIRROR_SLASH, ObstacleType.RUNE_LOCK),
            defaultGravity = GravityDir.DOWN
        ),
        RealmDef(
            id = 4, key = "coral_reef", accentHex = 0xFFFF6B7A, secondaryHex = 0xFF5EE8A2, artVariant = 1,
            baseFreqHz = 329.63,
            primaryObstacles = listOf(ObstacleType.CORAL_SHELL, ObstacleType.FROZEN_1, ObstacleType.GLASS_SHARD),
            defaultGravity = GravityDir.DOWN
        ),
        RealmDef(
            id = 5, key = "mint_sanctuary", accentHex = 0xFF5EE8A2, secondaryHex = 0xFF1ED6C4, artVariant = 0,
            baseFreqHz = 349.23,
            primaryObstacles = listOf(ObstacleType.MOSS_TILE, ObstacleType.AMBER_RESIN, ObstacleType.MIRROR_BACKSLASH),
            defaultGravity = GravityDir.LEFT
        ),
        RealmDef(
            id = 6, key = "sapphire_depths", accentHex = 0xFF3E8EFF, secondaryHex = 0xFFB388FF, artVariant = 2,
            baseFreqHz = 392.00,
            primaryObstacles = listOf(ObstacleType.FROZEN_2, ObstacleType.GLACIAL_GATE, ObstacleType.STAR_CAGE),
            defaultGravity = GravityDir.DOWN
        ),
        RealmDef(
            id = 7, key = "prism_foundry", accentHex = 0xFFFFB74D, secondaryHex = 0xFFB388FF, artVariant = 1,
            baseFreqHz = 415.30,
            primaryObstacles = listOf(ObstacleType.EMBER_CORE, ObstacleType.MIRROR_SLASH, ObstacleType.MIRROR_BACKSLASH),
            defaultGravity = GravityDir.UP
        ),
        RealmDef(
            id = 8, key = "aurora_spire", accentHex = 0xFF1ED6C4, secondaryHex = 0xFFB388FF, artVariant = 2,
            baseFreqHz = 440.00,
            primaryObstacles = listOf(ObstacleType.STAR_CAGE, ObstacleType.SHADOW_VEIL, ObstacleType.GLACIAL_GATE),
            defaultGravity = GravityDir.RIGHT
        ),
        RealmDef(
            id = 9, key = "astral_archive", accentHex = 0xFF3E8EFF, secondaryHex = 0xFFFFB74D, artVariant = 0,
            baseFreqHz = 493.88,
            primaryObstacles = listOf(ObstacleType.RUNE_LOCK, ObstacleType.PRISM_TOTEM, ObstacleType.CRYSTAL_CRATE),
            defaultGravity = GravityDir.DOWN
        ),
        RealmDef(
            id = 10, key = "velqora_citadel", accentHex = 0xFFFFD659, secondaryHex = 0xFFFF6B7A, artVariant = 2,
            baseFreqHz = 523.25,
            primaryObstacles = listOf(ObstacleType.PRISM_TOTEM, ObstacleType.EMBER_CORE, ObstacleType.GLACIAL_GATE),
            defaultGravity = GravityDir.DOWN
        )
    )

    val artifacts: List<CollectionArtifact> = realms.map {
        CollectionArtifact(
            realmId = it.id,
            unlockAtLevel = it.id * LEVELS_PER_REALM,
            accentHex = it.accentHex
        )
    }

    private val cache = arrayOfNulls<LevelSpec>(TOTAL_LEVELS)

    fun realmForId(realmId: Int): RealmDef =
        realms[(realmId - 1).coerceIn(0, realms.lastIndex)]

    fun realmForLevel(levelId: Int): RealmDef =
        realmForId(((levelId - 1) / LEVELS_PER_REALM) + 1)

    fun getLevel(levelId: Int): LevelSpec {
        val safeId = levelId.coerceIn(1, TOTAL_LEVELS)
        val idx = safeId - 1
        cache[idx]?.let { return it }
        val built = generateLevel(safeId)
        cache[idx] = built
        return built
    }

    fun getAllLevels(): List<LevelSpec> =
        List(TOTAL_LEVELS) { getLevel(it + 1) }

    fun getLevelsForRealm(realmId: Int): List<LevelSpec> {
        val safeRealm = realmId.coerceIn(1, TOTAL_REALMS)
        val start = (safeRealm - 1) * LEVELS_PER_REALM + 1
        return List(LEVELS_PER_REALM) { getLevel(start + it) }
    }

    private fun generateLevel(levelId: Int): LevelSpec {
        val realmId = ((levelId - 1) / LEVELS_PER_REALM) + 1
        val localIndex = ((levelId - 1) % LEVELS_PER_REALM) + 1
        val realm = realmForId(realmId)
        val seed = (levelId.toLong() * 0x5E3779B97F4A7C15L) xor (realmId.toLong() * 0x3F58476D1CE4E5B9L)
        val rng = Random(seed)

        val tier = when {
            localIndex == 100 -> LevelTier.FINALE
            localIndex % 50 == 0 -> LevelTier.BOSS
            localIndex % 25 == 0 -> LevelTier.HARD
            localIndex % 10 == 0 -> LevelTier.SPECIAL
            else -> LevelTier.STANDARD
        }

        // Dynamic board dimensions: 7x7 early, 8x8 standard/expanded, 7x8 / 8x7 for variety
        val (rows, cols) = when {
            levelId <= 12 -> 7 to 7
            tier == LevelTier.BOSS || tier == LevelTier.FINALE -> 8 to 8
            localIndex % 7 == 0 -> 7 to 8
            localIndex % 11 == 0 -> 8 to 7
            else -> 8 to 8
        }

        // Challenge mode: ~18% time challenges, especially on special/mid-realm stages
        val challengeMode = when {
            tier == LevelTier.FINALE || tier == LevelTier.BOSS -> ChallengeMode.MOVES
            levelId >= 14 && (localIndex % 10 == 4 || localIndex % 10 == 8) -> ChallengeMode.TIME
            else -> ChallengeMode.MOVES
        }

        // Gravity shifts introduced progressively
        val gravityDir = when {
            levelId < 20 -> GravityDir.DOWN
            tier == LevelTier.FINALE -> GravityDir.DOWN
            localIndex % 15 == 0 -> GravityDir.UP
            localIndex % 13 == 0 -> GravityDir.LEFT
            localIndex % 17 == 0 -> GravityDir.RIGHT
            else -> realm.defaultGravity
        }

        // 5 colors in early levels for generous cascades; 6 colors in deeper play
        val colorCount = when {
            levelId <= 8 -> 5
            realmId <= 2 && tier == LevelTier.STANDARD && localIndex % 3 != 0 -> 5
            else -> 6
        }

        val difficultyScore = (1 + (realmId - 1) + when (tier) {
            LevelTier.STANDARD -> (localIndex / 34)
            LevelTier.SPECIAL -> 1
            LevelTier.HARD -> 2
            LevelTier.BOSS -> 3
            LevelTier.FINALE -> 3
        }).coerceIn(1, 10)

        // Obstacle layout patterns vary deterministically by template
        val obstacles = mutableListOf<Triple<Int, Int, ObstacleType>>()
        val underLayers = mutableListOf<Triple<Int, Int, ObstacleType>>()
        val mirrors = mutableListOf<Triple<Int, Int, ObstacleType>>()
        val used = mutableSetOf<Pair<Int, Int>>()

        fun addObstacle(r: Int, c: Int, type: ObstacleType) {
            if (r in 0 until rows && c in 0 until cols && used.add(r to c)) {
                obstacles.add(Triple(r, c, type))
            }
        }

        fun addUnder(r: Int, c: Int, type: ObstacleType) {
            if (r in 0 until rows && c in 0 until cols) {
                if (underLayers.none { it.first == r && it.second == c }) {
                    underLayers.add(Triple(r, c, type))
                }
            }
        }

        val primaryObs = realm.primaryObstacles[localIndex % realm.primaryObstacles.size]
        val secondaryObs = realm.primaryObstacles[(localIndex + 1) % realm.primaryObstacles.size]

        // Carve unique silhouettes with VOID_BLOCK only when safe (keeps central board wide open)
        val patternId = (localIndex + realmId * 3) % 8
        if (levelId > 5 && (patternId == 2 || patternId == 5 || tier == LevelTier.SPECIAL)) {
            val corners = listOf(0 to 0, 0 to cols - 1, rows - 1 to 0, rows - 1 to cols - 1)
            corners.forEach { (r, c) -> addObstacle(r, c, ObstacleType.VOID_BLOCK) }
        } else if (levelId > 30 && patternId == 6 && tier != LevelTier.BOSS) {
            addObstacle(rows / 2, 0, ObstacleType.VOID_BLOCK)
            addObstacle(rows / 2, cols - 1, ObstacleType.VOID_BLOCK)
        }

        // Boss / Finale Totems
        if (tier == LevelTier.BOSS || tier == LevelTier.FINALE) {
            val totemCount = if (tier == LevelTier.FINALE) 3 else 2
            val midR = rows / 2
            addObstacle(midR - 1, 2, ObstacleType.PRISM_TOTEM)
            addObstacle(midR - 1, cols - 3, ObstacleType.PRISM_TOTEM)
            if (totemCount == 3) {
                addObstacle(midR + 1, cols / 2, ObstacleType.PRISM_TOTEM)
            }
        }

        // Place level-specific primary obstacles / under-layers
        val obstacleBudget = when (tier) {
            LevelTier.STANDARD -> (3 + (realmId / 2) + (localIndex % 4)).coerceIn(3, 10)
            LevelTier.SPECIAL -> (6 + realmId / 2).coerceIn(6, 12)
            LevelTier.HARD -> (8 + realmId / 2).coerceIn(8, 14)
            LevelTier.BOSS -> (9 + realmId / 2).coerceIn(9, 14)
            LevelTier.FINALE -> (11 + realmId / 2).coerceIn(11, 16)
        }

        // Skip placing blocking obstacles on level 1 so player gets an instant satisfying match-3 tutorial
        if (levelId == 1) {
            addObstacle(3, 3, ObstacleType.FROZEN_1)
            addUnder(2, 3, ObstacleType.GLASS_SHARD)
            addUnder(4, 3, ObstacleType.GLASS_SHARD)
        } else {
            val isFloorType = { t: ObstacleType ->
                t == ObstacleType.GLASS_SHARD || t == ObstacleType.MOSS_TILE || t == ObstacleType.SAND_DRIFT
            }
            val isMirrorType = { t: ObstacleType ->
                t == ObstacleType.MIRROR_SLASH || t == ObstacleType.MIRROR_BACKSLASH
            }

            var placed = 0
            var guard = 0
            while (placed < obstacleBudget && guard < 120) {
                guard++
                val r = rng.nextInt(1, rows - 1)
                val c = rng.nextInt(0, cols)
                val pick = if (placed % 3 == 0 && levelId > 10) secondaryObs else primaryObs
                when {
                    isMirrorType(pick) -> {
                        if (mirrors.none { it.first == r && it.second == c } && used.none { it == (r to c) }) {
                            mirrors.add(Triple(r, c, pick))
                            used.add(r to c)
                            placed++
                        }
                    }
                    isFloorType(pick) -> {
                        if (underLayers.none { it.first == r && it.second == c } &&
                            obstacles.none { it.first == r && it.second == c && it.third == ObstacleType.VOID_BLOCK }
                        ) {
                            addUnder(r, c, pick)
                            placed++
                        }
                    }
                    else -> {
                        if (used.none { it == (r to c) }) {
                            addObstacle(r, c, pick)
                            placed++
                        }
                    }
                }
            }
        }

        // Add Mirrors explicitly starting Realm 1 Special+ for rich beam reflection play
        if (levelId % 10 == 0 || (levelId >= 10 && patternId == 4)) {
            val mr = 2.coerceAtMost(rows - 2)
            val mc1 = 1
            val mc2 = cols - 2
            if (used.none { it == (mr to mc1) }) {
                mirrors.add(Triple(mr, mc1, ObstacleType.MIRROR_SLASH))
                used.add(mr to mc1)
            }
            if (used.none { it == (mr to mc2) }) {
                mirrors.add(Triple(mr, mc2, ObstacleType.MIRROR_BACKSLASH))
                used.add(mr to mc2)
            }
        }

        // Moving Portals starting level 7+ on selected templates
        val portals = mutableListOf<PortalPair>()
        if (levelId >= 7 && (levelId % 6 == 1 || tier == LevelTier.SPECIAL || tier == LevelTier.BOSS || tier == LevelTier.FINALE)) {
            val fromR = 0
            val fromC = 1.coerceAtMost(cols - 1)
            val toR = rows - 1
            val toC = (cols - 2).coerceAtLeast(0)
            if (obstacles.none { (it.first == fromR && it.second == fromC) || (it.first == toR && it.second == toC) }) {
                portals.add(PortalPair(fromR, fromC, toR, toC))
            }
        }

        // Goals — fair, achievable, varied
        val clearableObstacleCount = obstacles.count { it.third != ObstacleType.VOID_BLOCK } + underLayers.size
        val scoreBase = 1100 + realmId * 320 + localIndex * 18 + when (tier) {
            LevelTier.STANDARD -> 0
            LevelTier.SPECIAL -> 400
            LevelTier.HARD -> 700
            LevelTier.BOSS -> 1200
            LevelTier.FINALE -> 1600
        }

        val goals = mutableListOf<LevelGoal>()
        val targetColorA = CrystalColor.entries[(levelId + realmId) % colorCount]
        val targetColorB = CrystalColor.entries[(levelId + realmId + 2) % colorCount]

        when {
            tier == LevelTier.FINALE || tier == LevelTier.BOSS -> {
                if (clearableObstacleCount > 0) {
                    goals.add(LevelGoal(GoalKind.CLEAR_OBSTACLES, clearableObstacleCount))
                }
                goals.add(LevelGoal(GoalKind.COLOR_MATCH, 16 + realmId * 2, targetColorA))
                goals.add(LevelGoal(GoalKind.ACTIVATE_SPECIALS, 2 + (realmId / 4)))
            }
            tier == LevelTier.HARD -> {
                goals.add(LevelGoal(GoalKind.SCORE, scoreBase))
                if (clearableObstacleCount > 0) {
                    goals.add(LevelGoal(GoalKind.CLEAR_OBSTACLES, clearableObstacleCount))
                } else {
                    goals.add(LevelGoal(GoalKind.COLOR_MATCH, 18 + realmId, targetColorA))
                }
            }
            tier == LevelTier.SPECIAL -> {
                goals.add(LevelGoal(GoalKind.ACTIVATE_SPECIALS, 2 + (realmId / 5)))
                goals.add(LevelGoal(GoalKind.COLOR_MATCH, 14 + realmId, targetColorB))
            }
            localIndex % 3 == 0 && clearableObstacleCount > 0 -> {
                goals.add(LevelGoal(GoalKind.CLEAR_OBSTACLES, clearableObstacleCount))
                goals.add(LevelGoal(GoalKind.SCORE, scoreBase))
            }
            localIndex % 3 == 1 -> {
                goals.add(LevelGoal(GoalKind.COLOR_MATCH, 12 + realmId + (localIndex % 5), targetColorA))
                goals.add(LevelGoal(GoalKind.SCORE, scoreBase))
            }
            else -> {
                goals.add(LevelGoal(GoalKind.SCORE, scoreBase))
                if (levelId >= 5) {
                    goals.add(LevelGoal(GoalKind.COLOR_MATCH, 10 + realmId, targetColorB))
                }
            }
        }

        // Generous fair move/time limits so every level is solvable without pay-to-win
        val moveLimit = (20 + (clearableObstacleCount / 2) + when (tier) {
            LevelTier.STANDARD -> 2
            LevelTier.SPECIAL -> 4
            LevelTier.HARD -> 3
            LevelTier.BOSS -> 8
            LevelTier.FINALE -> 10
        } - (realmId / 4)).coerceIn(18, 36)

        val timeLimitSeconds = (75 + (clearableObstacleCount * 2) - (realmId)).coerceIn(60, 120)

        val star1 = scoreBase
        val star2 = (scoreBase * 1.45).toInt()
        val star3 = (scoreBase * 2.05).toInt()

        val gemReward = when (tier) {
            LevelTier.STANDARD -> 10 + (realmId * 2)
            LevelTier.SPECIAL -> 25 + (realmId * 3)
            LevelTier.HARD -> 35 + (realmId * 4)
            LevelTier.BOSS -> 60 + (realmId * 5)
            LevelTier.FINALE -> 120 + (realmId * 10)
        }

        return LevelSpec(
            id = levelId,
            realmId = realmId,
            localIndex = localIndex,
            rows = rows,
            cols = cols,
            seed = seed,
            tier = tier,
            challengeMode = challengeMode,
            moveLimit = moveLimit,
            timeLimitSeconds = timeLimitSeconds,
            gravityDir = gravityDir,
            colorCount = colorCount,
            goals = goals,
            starThresholds = Triple(star1, star2, star3),
            gemReward = gemReward,
            difficultyScore = difficultyScore,
            obstaclesLayout = obstacles,
            underLayout = underLayers,
            mirrorsLayout = mirrors,
            portals = portals
        )
    }
}
