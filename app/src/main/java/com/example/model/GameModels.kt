package com.example.model

enum class AppLanguage(val code: String) {
    FA("fa"),
    EN("en")
}

enum class CrystalColor(val index: Int, val primaryHex: Long, val highlightHex: Long, val darkHex: Long) {
    TURQUOISE(0, 0xFF1ED6C4, 0xFFB8FFF6, 0xFF0A6C6A),
    CORAL(1, 0xFFFF6B7A, 0xFFFFCBD1, 0xFF8C1F33),
    LAVENDER(2, 0xFFB388FF, 0xFFE9DBFF, 0xFF4C2B8C),
    AMBER(3, 0xFFFFB74D, 0xFFFFECC0, 0xFF945200),
    MINT(4, 0xFF5EE8A2, 0xFFD4FFE8, 0xFF13734A),
    SAPPHIRE(5, 0xFF3E8EFF, 0xFFC5E0FF, 0xFF0E3E8F)
}

enum class SpecialType {
    NONE,
    LIGHT_BEAM_H,   // Removes whole row (4-in-a-row horizontal)
    LIGHT_BEAM_V,   // Removes whole column (4-in-a-row vertical)
    CRYSTAL_BOMB,   // 3x3 explosive burst (L / T shape)
    RAINBOW_CORE,   // Removes all crystals of swapped color (5-in-a-row)
    PRISM_BLAST     // Multi-color cross + diagonal burst (special combo / 6-match)
}

/**
 * 20 distinct obstacle/tile mechanics across all 10 realms.
 */
enum class ObstacleType(val baseHp: Int, val blocksSwap: Boolean, val blocksMatch: Boolean, val clearsByAdjacent: Boolean) {
    NONE(0, false, false, false),
    FROZEN_1(1, true, false, true),         // 1. Thin frost shell
    FROZEN_2(2, true, false, true),         // 2. Thick glacier shell
    MIRROR_SLASH(0, false, false, false),   // 3. Mirror '/' redirects beams H<->V
    MIRROR_BACKSLASH(0, false, false, false), // 4. Mirror '\' redirects beams H<->V
    PORTAL_ENTRY(0, false, false, false),   // 5. Moving portal entry
    PORTAL_EXIT(0, false, false, false),    // 6. Moving portal exit
    VOID_BLOCK(99, true, true, false),      // 7. Solid carved void pillar (board shape)
    STONE_SEAL(1, true, true, true),        // 8. Ancient stone seal cleared adjacent
    RUNE_LOCK(1, true, false, false),       // 9. Rune chain lock (cleared by matching its crystal)
    MOSS_TILE(1, false, false, false),      // 10. Living moss plate under crystal
    CRYSTAL_CRATE(2, true, true, true),     // 11. 2-hit wooden/crystal relic crate
    GLASS_SHARD(1, false, false, false),    // 12. Reflective glass floor under crystal
    EMBER_CORE(2, true, true, true),        // 13. Hot ember stone (adjacent hits)
    SHADOW_VEIL(1, false, false, true),     // 14. Shadow mist cleared adjacent/on tile
    AMBER_RESIN(1, true, false, false),     // 15. Sticky resin holding crystal
    CORAL_SHELL(2, true, true, true),       // 16. Hardened coral reef blocker
    STAR_CAGE(1, true, false, false),       // 17. Golden star lattice over crystal
    SAND_DRIFT(1, false, false, false),     // 18. Golden sand layer underneath
    GLACIAL_GATE(2, true, false, true),     // 19. Double-sealed ice gate
    PRISM_TOTEM(3, true, true, true)        // 20. Boss/landmark totem pillar (3 hits)
}

enum class GravityDir {
    DOWN,
    UP,
    LEFT,
    RIGHT
}

enum class LevelTier {
    STANDARD,
    SPECIAL,    // Every 10th level
    HARD,       // Every 25th level
    BOSS,       // Every 50th level
    FINALE      // Every 100th level (realm climax)
}

enum class ChallengeMode {
    MOVES,
    TIME
}

enum class GoalKind {
    SCORE,
    COLOR_MATCH,
    CLEAR_OBSTACLES,
    ACTIVATE_SPECIALS
}

data class LevelGoal(
    val kind: GoalKind,
    val targetAmount: Int,
    val color: CrystalColor? = null
)

data class PortalPair(
    val fromRow: Int,
    val fromCol: Int,
    val toRow: Int,
    val toCol: Int
)

data class Cell(
    val id: Long,
    val row: Int,
    val col: Int,
    val color: CrystalColor?,
    val special: SpecialType = SpecialType.NONE,
    val obstacle: ObstacleType = ObstacleType.NONE,
    val obstacleHp: Int = 0,
    val underLayer: ObstacleType = ObstacleType.NONE,
    val underHp: Int = 0,
    val portalPairId: Int = -1
)

data class RealmDef(
    val id: Int, // 1..10
    val key: String,
    val accentHex: Long,
    val secondaryHex: Long,
    val artVariant: Int, // 0 = celestia, 1 = amber, 2 = nebula
    val baseFreqHz: Double,
    val primaryObstacles: List<ObstacleType>,
    val defaultGravity: GravityDir
)

data class LevelSpec(
    val id: Int, // 1..1000
    val realmId: Int, // 1..10
    val localIndex: Int, // 1..100
    val rows: Int,
    val cols: Int,
    val seed: Long,
    val tier: LevelTier,
    val challengeMode: ChallengeMode,
    val moveLimit: Int,
    val timeLimitSeconds: Int,
    val gravityDir: GravityDir,
    val colorCount: Int,
    val goals: List<LevelGoal>,
    val starThresholds: Triple<Int, Int, Int>,
    val gemReward: Int,
    val difficultyScore: Int, // 1..10
    val obstaclesLayout: List<Triple<Int, Int, ObstacleType>>,
    val underLayout: List<Triple<Int, Int, ObstacleType>>,
    val mirrorsLayout: List<Triple<Int, Int, ObstacleType>>,
    val portals: List<PortalPair>
)

data class BoosterInventory(
    val extraMoves: Int = 3,
    val crystalBomb: Int = 2,
    val lightBeam: Int = 2,
    val rainbowCore: Int = 1,
    val shuffle: Int = 3
)

enum class BoosterType {
    EXTRA_MOVES,
    CRYSTAL_BOMB,
    LIGHT_BEAM,
    RAINBOW_CORE,
    SHUFFLE
}

data class DailyQuestDef(
    val id: String,
    val target: Int,
    val gemReward: Int,
    val kind: QuestKind
)

enum class QuestKind {
    WIN_LEVELS,
    MATCH_CRYSTALS,
    USE_SPECIALS,
    EARN_STARS
}

data class AchievementDef(
    val id: String,
    val target: Int,
    val gemReward: Int,
    val kind: AchievementKind
)

enum class AchievementKind {
    REACH_LEVEL,
    TOTAL_STARS,
    TOTAL_COMBOS,
    REALMS_COMPLETED,
    BOSSES_DEFEATED
}

data class CollectionArtifact(
    val realmId: Int,
    val unlockAtLevel: Int,
    val accentHex: Long
)

data class MatchEffectEvent(
    val row: Int,
    val col: Int,
    val colorHex: Long,
    val isSpecial: Boolean = false,
    val beamHorizontal: Boolean = false,
    val beamVertical: Boolean = false
)

data class MoveResult(
    val valid: Boolean,
    val scoreGained: Int = 0,
    val chainDepth: Int = 0,
    val comboLabel: String? = null,
    val clearedByColor: Map<CrystalColor, Int> = emptyMap(),
    val obstaclesCleared: Int = 0,
    val specialsTriggered: Int = 0,
    val mirrorsReflected: Int = 0,
    val portalsUsed: Int = 0,
    val effects: List<MatchEffectEvent> = emptyList(),
    val shuffled: Boolean = false,
    val newSpecialsCreated: Int = 0
)

/** 15 named special combinations catalog */
enum class SpecialComboType {
    LIGHT_BEAM_PLUS_LIGHT_BEAM_CROSS,
    LIGHT_BEAM_H_PLUS_LIGHT_BEAM_H_TRIPLE,
    LIGHT_BEAM_V_PLUS_LIGHT_BEAM_V_TRIPLE,
    LIGHT_BEAM_PLUS_BOMB_MEGA_CROSS,
    BOMB_PLUS_BOMB_SUPERNOVA,
    PRISM_PLUS_BEAM_STARBURST,
    PRISM_PLUS_BOMB_NOVA_WAVE,
    PRISM_PLUS_PRISM_BOARD_CLEAR,
    RAINBOW_PLUS_NORMAL_COLOR_SWEEP,
    RAINBOW_PLUS_BEAM_ALL_BEAMS,
    RAINBOW_PLUS_BOMB_ALL_BOMBS,
    RAINBOW_PLUS_PRISM_SPECTRUM_STORM,
    RAINBOW_PLUS_RAINBOW_AURORA_FINALE,
    MIRROR_REFLECTED_BEAM_CASCADE,
    PORTAL_CHAIN_IGNITION
}
