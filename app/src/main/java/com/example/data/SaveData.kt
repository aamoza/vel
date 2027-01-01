package com.example.data

import com.example.model.AchievementDef
import com.example.model.AchievementKind
import com.example.model.AppLanguage
import com.example.model.BoosterInventory
import com.example.model.DailyQuestDef
import com.example.model.QuestKind

data class SaveData(
    val version: Int = 1,
    val gems: Int = 120,
    val unlockedLevel: Int = 1,
    val starsByLevel: Map<Int, Int> = emptyMap(),
    val bestScoreByLevel: Map<Int, Int> = emptyMap(),
    val boosters: BoosterInventory = BoosterInventory(),
    val language: AppLanguage = AppLanguage.FA,
    val musicEnabled: Boolean = true,
    val sfxEnabled: Boolean = true,
    val adsRemoved: Boolean = false,
    val tutorialSeen: Boolean = false,
    val totalCombos: Int = 0,
    val bossesDefeated: Int = 0,
    val dailyStreak: Int = 0,
    val lastDailyClaimDay: Long = 0L,
    val questDayKey: Long = 0L,
    val questWins: Int = 0,
    val questCrystals: Int = 0,
    val questSpecials: Int = 0,
    val questStars: Int = 0,
    val claimedQuestIds: Set<String> = emptySet(),
    val claimedAchievementIds: Set<String> = emptySet(),
    val claimedRealmBonusIds: Set<Int> = emptySet(),
    val verifiedSkus: Set<String> = emptySet()
) {
    val totalStars: Int get() = starsByLevel.values.sum()

    fun completedLevelsInRealm(realmId: Int): Int {
        val start = (realmId - 1) * 100 + 1
        val end = realmId * 100
        return (start..end).count { (starsByLevel[it] ?: 0) > 0 }
    }

    val realmsCompletedCount: Int get() = (1..10).count { completedLevelsInRealm(it) >= 100 }
}

object ProgressionCatalog {
    val dailyRewardGems = listOf(15, 25, 35, 50, 65, 85, 150)

    val dailyQuests: List<DailyQuestDef> = listOf(
        DailyQuestDef("q_win_2", target = 2, gemReward = 25, kind = QuestKind.WIN_LEVELS),
        DailyQuestDef("q_match_60", target = 60, gemReward = 30, kind = QuestKind.MATCH_CRYSTALS),
        DailyQuestDef("q_special_4", target = 4, gemReward = 35, kind = QuestKind.USE_SPECIALS),
        DailyQuestDef("q_stars_5", target = 5, gemReward = 40, kind = QuestKind.EARN_STARS)
    )

    val achievements: List<AchievementDef> = listOf(
        AchievementDef("a_lvl_10", target = 10, gemReward = 40, kind = AchievementKind.REACH_LEVEL),
        AchievementDef("a_lvl_50", target = 50, gemReward = 100, kind = AchievementKind.REACH_LEVEL),
        AchievementDef("a_lvl_100", target = 100, gemReward = 200, kind = AchievementKind.REACH_LEVEL),
        AchievementDef("a_lvl_500", target = 500, gemReward = 450, kind = AchievementKind.REACH_LEVEL),
        AchievementDef("a_lvl_1000", target = 1000, gemReward = 1000, kind = AchievementKind.REACH_LEVEL),
        AchievementDef("a_stars_25", target = 25, gemReward = 50, kind = AchievementKind.TOTAL_STARS),
        AchievementDef("a_stars_150", target = 150, gemReward = 160, kind = AchievementKind.TOTAL_STARS),
        AchievementDef("a_combos_25", target = 25, gemReward = 65, kind = AchievementKind.TOTAL_COMBOS),
        AchievementDef("a_boss_1", target = 1, gemReward = 90, kind = AchievementKind.BOSSES_DEFEATED),
        AchievementDef("a_realm_1", target = 1, gemReward = 250, kind = AchievementKind.REALMS_COMPLETED)
    )
}
