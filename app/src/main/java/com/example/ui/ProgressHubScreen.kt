package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ProgressionCatalog
import com.example.data.SaveData
import com.example.engine.LevelCatalog
import com.example.model.AchievementDef
import com.example.model.DailyQuestDef
import com.example.model.Localization
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardGlass
import com.example.ui.theme.DeepSpace
import com.example.ui.theme.MutedBlue
import com.example.ui.theme.ObsidianNavy
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.StarGold
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.VelqoraAmber
import com.example.ui.theme.VelqoraLavender
import com.example.ui.theme.VelqoraTurquoise

@Composable
fun ProgressHubScreen(
    save: SaveData,
    canClaimDaily: Boolean,
    onClaimDaily: () -> Unit,
    questProgress: (DailyQuestDef) -> Int,
    onClaimQuest: (DailyQuestDef) -> Unit,
    achievementProgress: (AchievementDef) -> Int,
    onClaimAchievement: (AchievementDef) -> Unit
) {
    val lang = save.language
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ObsidianNavy, DeepSpace)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(Localization.t("progress", lang), style = MaterialTheme.typography.headlineMedium, color = SoftWhite)
            PrismGemPill(gems = save.gems)
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            // 7-Day Daily Rewards
            item {
                Text(Localization.t("daily_rewards", lang), style = MaterialTheme.typography.titleLarge, color = StarGold)
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(ProgressionCatalog.dailyRewardGems) { idx, reward ->
                        val dayNum = idx + 1
                        val claimed = dayNum <= save.dailyStreak && !canClaimDaily
                        val isToday = if (canClaimDaily) dayNum == ((save.dailyStreak % 7) + 1) else false
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isToday) StarGold.copy(alpha = 0.22f) else CardGlass.copy(alpha = 0.8f),
                            border = BorderStroke(if (isToday) 2.dp else 1.dp, if (isToday) StarGold else CardBorder.copy(alpha = 0.45f)),
                            modifier = Modifier.width(80.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("${Localization.t("day", lang)} $dayNum", style = MaterialTheme.typography.labelSmall, color = MutedBlue)
                                Icon(
                                    imageVector = if (claimed) Icons.Filled.CheckCircle else Icons.Filled.Diamond,
                                    contentDescription = null,
                                    tint = if (claimed) SuccessMint else StarGold,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text("+$reward", style = MaterialTheme.typography.titleMedium, color = SoftWhite, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onClaimDaily,
                    enabled = canClaimDaily,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("claim_daily_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StarGold, contentColor = DeepSpace)
                ) {
                    Icon(Icons.Filled.CardGiftcard, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(Localization.t(if (canClaimDaily) "claim" else "claimed", lang), fontWeight = FontWeight.Bold)
                }
            }

            // Daily Offline Quests
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Text(Localization.t("daily_quests", lang), style = MaterialTheme.typography.titleLarge, color = VelqoraTurquoise)
            }
            items(ProgressionCatalog.dailyQuests, key = { it.id }) { q ->
                val cur = questProgress(q).coerceAtMost(q.target)
                val claimed = q.id in save.claimedQuestIds
                val ready = cur >= q.target && !claimed
                ProgressGoalCard(
                    title = Localization.questTitle(q, lang),
                    current = cur,
                    target = q.target,
                    reward = q.gemReward,
                    claimed = claimed,
                    ready = ready,
                    accent = VelqoraTurquoise,
                    lang = lang,
                    onClaim = { onClaimQuest(q) }
                )
            }

            // Achievements
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Text(Localization.t("achievements", lang), style = MaterialTheme.typography.titleLarge, color = VelqoraLavender)
            }
            items(ProgressionCatalog.achievements, key = { it.id }) { ach ->
                val cur = achievementProgress(ach).coerceAtMost(ach.target)
                val claimed = ach.id in save.claimedAchievementIds
                val ready = cur >= ach.target && !claimed
                ProgressGoalCard(
                    title = Localization.achievementTitle(ach, lang),
                    current = cur,
                    target = ach.target,
                    reward = ach.gemReward,
                    claimed = claimed,
                    ready = ready,
                    accent = VelqoraLavender,
                    lang = lang,
                    onClaim = { onClaimAchievement(ach) }
                )
            }

            // Crystal Artifact Collection (1 per realm)
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Text(Localization.t("collection", lang), style = MaterialTheme.typography.titleLarge, color = VelqoraAmber)
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(LevelCatalog.artifacts, key = { it.realmId }) { art ->
                        val realm = LevelCatalog.realmForId(art.realmId)
                        val unlocked = save.completedLevelsInRealm(art.realmId) >= 100
                        val color = Color(art.accentHex)
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (unlocked) color.copy(alpha = 0.2f) else CardGlass.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, if (unlocked) color else CardBorder.copy(alpha = 0.35f)),
                            modifier = Modifier.width(120.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (unlocked) Icons.Filled.EmojiEvents else Icons.Filled.Lock,
                                    contentDescription = null,
                                    tint = if (unlocked) color else MutedBlue,
                                    modifier = Modifier.size(26.dp)
                                )
                                Text(
                                    text = Localization.realmName(realm.key, lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SoftWhite,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressGoalCard(
    title: String,
    current: Int,
    target: Int,
    reward: Int,
    claimed: Boolean,
    ready: Boolean,
    accent: Color,
    lang: com.example.model.AppLanguage,
    onClaim: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CardGlass.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, if (ready) StarGold else accent.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = SoftWhite)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LinearProgressIndicator(
                        progress = { (current.toFloat() / target.coerceAtLeast(1)).coerceIn(0f, 1f) },
                        modifier = Modifier.weight(1f).height(7.dp).clip(RoundedCornerShape(4.dp)),
                        color = if (claimed) SuccessMint else accent,
                        trackColor = Color.White.copy(alpha = 0.14f)
                    )
                    Text("$current/$target", style = MaterialTheme.typography.labelSmall, color = MutedBlue)
                }
            }
            Spacer(Modifier.width(10.dp))
            if (claimed) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SuccessMint, modifier = Modifier.size(26.dp))
            } else {
                Button(
                    onClick = onClaim,
                    enabled = ready,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (ready) StarGold else CardGlass,
                        contentColor = if (ready) DeepSpace else MutedBlue
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text("+$reward 💎", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
