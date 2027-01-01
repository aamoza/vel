package com.example.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SaveData
import com.example.engine.LevelCatalog
import com.example.model.LevelSpec
import com.example.model.LevelTier
import com.example.model.Localization
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardGlass
import com.example.ui.theme.DeepSpace
import com.example.ui.theme.LalezarFontFamily
import com.example.ui.theme.MutedBlue
import com.example.ui.theme.ObsidianNavy
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.StarGold
import com.example.ui.theme.StarGoldDeep
import com.example.ui.theme.VelqoraAmber
import com.example.ui.theme.VelqoraCoral
import com.example.ui.theme.VelqoraLavender
import com.example.ui.theme.VelqoraMint
import com.example.ui.theme.VelqoraTurquoise
import kotlinx.coroutines.launch

/**
 * Returns horizontal fractional offset (0.20 .. 0.80) forming a graceful winding S-curve saga trail.
 */
private fun sagaXFraction(localIdx: Int): Float = when (localIdx % 6) {
    0 -> 0.50f
    1 -> 0.24f
    2 -> 0.30f
    3 -> 0.68f
    4 -> 0.78f
    else -> 0.44f
}

@Composable
fun WorldMapScreen(
    save: SaveData,
    selectedRealmId: Int,
    onSelectRealm: (Int) -> Unit,
    onPlayLevel: (Int) -> Unit,
    onClaimRealmBonus: (Int) -> Unit
) {
    val lang = save.language
    val selectedRealm = LevelCatalog.realmForId(selectedRealmId)
    val realmLevels = remember(selectedRealmId) { LevelCatalog.getLevelsForRealm(selectedRealmId) }
    val completedInRealm = save.completedLevelsInRealm(selectedRealmId)
    val accent = Color(selectedRealm.accentHex)
    val secondary = Color(selectedRealm.secondaryHex)
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val currentLocalIndex = remember(save.unlockedLevel, selectedRealmId) {
        val realmStart = (selectedRealmId - 1) * 100 + 1
        val realmEnd = selectedRealmId * 100
        if (save.unlockedLevel in realmStart..realmEnd) {
            (save.unlockedLevel - realmStart).coerceIn(0, 99)
        } else {
            0
        }
    }

    // Automatically scroll near the player's current frontier node in this realm
    LaunchedEffect(selectedRealmId) {
        if (currentLocalIndex > 2) {
            listState.scrollToItem((currentLocalIndex - 1).coerceAtLeast(0))
        }
    }

    val pulse by rememberInfiniteTransition(label = "saga_pulse").animateFloat(
        initialValue = 0.82f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Atmospheric realm illustration behind the entire connected path
        LocalArtImage(
            resId = realmArtRes(selectedRealm.artVariant),
            contentDescription = Localization.realmName(selectedRealm.key, lang),
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to DeepSpace.copy(alpha = 0.85f),
                        0.4f to ObsidianNavy.copy(alpha = 0.68f),
                        1.0f to DeepSpace.copy(alpha = 0.90f)
                    )
                )
        )
        AmbientFloatingParticles(accentColor = accent, secondaryColor = secondary)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // Bold Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = Localization.t("realms", lang),
                    fontFamily = LalezarFontFamily,
                    fontSize = 27.sp,
                    color = SoftWhite
                )
                PrismGemPill(gems = save.gems)
            }

            // 10-Realm selector chips with bold readable labels
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(LevelCatalog.realms, key = { it.id }) { realm ->
                    val rAccent = Color(realm.accentHex)
                    val firstLevel = (realm.id - 1) * 100 + 1
                    val unlocked = save.unlockedLevel >= firstLevel
                    val selected = realm.id == selectedRealmId
                    val done = save.completedLevelsInRealm(realm.id)
                    Surface(
                        onClick = { onSelectRealm(realm.id) },
                        shape = RoundedCornerShape(18.dp),
                        color = if (selected) rAccent.copy(alpha = 0.28f) else Color(0xFF0C1A3B).copy(alpha = 0.82f),
                        border = BorderStroke(if (selected) 2.2.dp else 1.2.dp, if (selected) rAccent else CardBorder.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .width(148.dp)
                            .testTag("realm_tab_${realm.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${realm.id}",
                                    fontFamily = LalezarFontFamily,
                                    fontSize = 17.sp,
                                    color = rAccent
                                )
                                if (!unlocked) {
                                    Icon(Icons.Filled.Lock, contentDescription = null, tint = MutedBlue, modifier = Modifier.size(16.dp))
                                } else {
                                    Text(
                                        text = "$done/100",
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = SoftWhite.copy(alpha = 0.9f)
                                    )
                                }
                            }
                            Text(
                                text = Localization.realmName(realm.key, lang),
                                fontFamily = LalezarFontFamily,
                                fontSize = 16.sp,
                                color = SoftWhite,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Compact Realm Progress Header
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF0A1736).copy(alpha = 0.86f),
                border = BorderStroke(1.5.dp, accent.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = Localization.realmName(selectedRealm.key, lang),
                            fontFamily = LalezarFontFamily,
                            fontSize = 21.sp,
                            color = SoftWhite
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LinearProgressIndicator(
                                progress = { completedInRealm / 100f },
                                modifier = Modifier
                                    .width(120.dp)
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = accent,
                                trackColor = Color.White.copy(alpha = 0.18f)
                            )
                            Text(
                                text = "$completedInRealm / 100",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = accent
                            )
                        }
                    }
                    val bonusClaimed = selectedRealm.id in save.claimedRealmBonusIds
                    if (completedInRealm >= 100 && !bonusClaimed) {
                        Button(
                            onClick = { onClaimRealmBonus(selectedRealm.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = StarGold, contentColor = DeepSpace),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Filled.CardGiftcard, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("+250", fontFamily = LalezarFontFamily, fontSize = 16.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // WINDING CONNECTED CRYSTAL SAGA PATH (instead of plain grid!)
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(top = 18.dp, bottom = 112.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 560.dp)
                    .align(Alignment.CenterHorizontally)
            ) {
                itemsIndexed(realmLevels, key = { _, spec -> spec.id }) { idx, spec ->
                    val nextSpec = realmLevels.getOrNull(idx + 1)
                    val isUnlocked = spec.id <= save.unlockedLevel
                    val isCurrent = spec.id == save.unlockedLevel
                    val stars = save.starsByLevel[spec.id] ?: 0
                    val nextUnlocked = nextSpec != null && nextSpec.id <= save.unlockedLevel

                    val startFrac = sagaXFraction(idx)
                    val endFrac = if (nextSpec != null) sagaXFraction(idx + 1) else startFrac

                    SagaNodeRow(
                        spec = spec,
                        startXFraction = startFrac,
                        endXFraction = endFrac,
                        hasNext = nextSpec != null,
                        isUnlocked = isUnlocked,
                        isCurrent = isCurrent,
                        isPathLit = isUnlocked && nextUnlocked,
                        stars = stars,
                        accent = accent,
                        pulse = pulse,
                        lang = lang,
                        onClick = { if (isUnlocked) onPlayLevel(spec.id) }
                    )
                }
            }
        }

        // Floating quick button to jump directly to active level node
        FloatingActionButton(
            onClick = {
                scope.launch {
                    listState.animateScrollToItem((currentLocalIndex - 1).coerceAtLeast(0))
                }
            },
            containerColor = StarGold,
            contentColor = DeepSpace,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(end = 18.dp, bottom = 84.dp)
                .testTag("jump_current_level_fab")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(20.dp))
                Text(
                    text = Localization.t("jump_current", lang),
                    fontFamily = LalezarFontFamily,
                    fontSize = 16.sp
                )
            }
        }
    }
}

@Composable
private fun SagaNodeRow(
    spec: LevelSpec,
    startXFraction: Float,
    endXFraction: Float,
    hasNext: Boolean,
    isUnlocked: Boolean,
    isCurrent: Boolean,
    isPathLit: Boolean,
    stars: Int,
    accent: Color,
    pulse: Float,
    lang: com.example.model.AppLanguage,
    onClick: () -> Unit
) {
    val tierColor = when (spec.tier) {
        LevelTier.FINALE -> StarGold
        LevelTier.BOSS -> VelqoraCoral
        LevelTier.HARD -> VelqoraAmber
        LevelTier.SPECIAL -> VelqoraTurquoise
        LevelTier.STANDARD -> accent
    }
    val rowHeight = if (spec.tier != LevelTier.STANDARD) 136.dp else 112.dp
    val nodeSize = when {
        spec.tier == LevelTier.FINALE -> 88.dp
        spec.tier == LevelTier.BOSS -> 82.dp
        isCurrent -> 80.dp
        spec.tier != LevelTier.STANDARD -> 74.dp
        else -> 68.dp
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(rowHeight)
    ) {
        val totalWidth = maxWidth
        val totalHeight = maxHeight

        // 1. Curved glowing energy spline linking THIS node to the NEXT node
        if (hasNext) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val x1 = size.width * startXFraction
                val y1 = size.height * 0.42f
                val x2 = size.width * endXFraction
                val y2 = size.height * 1.42f

                val cpY = (y1 + y2) / 2f
                val path = Path().apply {
                    moveTo(x1, y1)
                    cubicTo(x1, cpY, x2, cpY, x2, y2)
                }

                // Soft outer glow bridge
                drawPath(
                    path = path,
                    color = if (isPathLit) accent.copy(alpha = 0.42f) else Color.White.copy(alpha = 0.12f),
                    style = Stroke(width = 16f, cap = StrokeCap.Round)
                )
                // Inner shimmering trail
                drawPath(
                    path = path,
                    color = if (isPathLit) StarGold.copy(alpha = 0.92f) else MutedBlue.copy(alpha = 0.36f),
                    style = Stroke(
                        width = if (isPathLit) 6.5f else 5f,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 14f), 0f)
                    )
                )
                // Tiny pearl stepping beads along curve
                val midX = (x1 + x2) / 2f
                val midY = (y1 + y2) / 2f
                drawCircle(
                    color = if (isPathLit) StarGold else MutedBlue.copy(alpha = 0.45f),
                    radius = if (isPathLit) 6f else 4f,
                    center = Offset(midX, midY)
                )
            }
        }

        val nodeCenterOffsetX = totalWidth * startXFraction - (nodeSize / 2)
        val nodeCenterOffsetY = totalHeight * 0.42f - (nodeSize / 2)

        // 2. Milestone side banner badge for Special / Hard / Boss / Finale levels
        if (spec.tier != LevelTier.STANDARD) {
            val milestoneText = when (spec.tier) {
                LevelTier.FINALE -> Localization.t("crown_milestone", lang)
                LevelTier.BOSS -> Localization.t("boss_milestone", lang)
                LevelTier.HARD -> Localization.t("gate_milestone", lang)
                LevelTier.SPECIAL -> Localization.t("shrine_milestone", lang)
                else -> ""
            }
            val placeRightOfNode = startXFraction < 0.55f
            val badgeX = if (placeRightOfNode) {
                (totalWidth * startXFraction + nodeSize / 2 + 10.dp).coerceAtMost(totalWidth - 130.dp)
            } else {
                (totalWidth * startXFraction - nodeSize / 2 - 122.dp).coerceAtLeast(8.dp)
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = DeepSpace.copy(alpha = 0.90f),
                border = BorderStroke(1.5.dp, tierColor.copy(alpha = 0.85f)),
                modifier = Modifier.offset(x = badgeX, y = totalHeight * 0.42f - 18.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = when (spec.tier) {
                            LevelTier.FINALE -> Icons.Filled.WorkspacePremium
                            LevelTier.BOSS -> Icons.Filled.Shield
                            else -> Icons.Filled.AutoAwesome
                        },
                        contentDescription = null,
                        tint = tierColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = milestoneText,
                        fontFamily = LalezarFontFamily,
                        fontSize = 14.sp,
                        color = tierColor
                    )
                }
            }
        }

        // 3. Stars crown floating ABOVE cleared node
        if (stars > 0) {
            StarRow(
                stars = stars,
                size = 18.dp,
                modifier = Modifier.offset(
                    x = totalWidth * startXFraction - 29.dp,
                    y = (nodeCenterOffsetY - 19.dp).coerceAtLeast(0.dp)
                )
            )
        }

        // 4. Current pulsing outer beacon ring
        if (isCurrent) {
            Box(
                modifier = Modifier
                    .offset(
                        x = totalWidth * startXFraction - (nodeSize * 0.62f),
                        y = totalHeight * 0.42f - (nodeSize * 0.62f)
                    )
                    .size(nodeSize * 1.24f)
                    .border(3.dp, StarGold.copy(alpha = pulse), CircleShape)
            )
        }

        // 5. Circular 3D Jeweled Level Medallion
        Box(
            modifier = Modifier
                .offset(x = nodeCenterOffsetX, y = nodeCenterOffsetY)
                .size(nodeSize)
                .shadow(
                    elevation = if (isCurrent) 14.dp else if (isUnlocked) 8.dp else 2.dp,
                    shape = CircleShape,
                    spotColor = tierColor
                )
                .clip(CircleShape)
                .background(
                    when {
                        isCurrent -> Brush.radialGradient(listOf(Color(0xFFFFEC9E), StarGold, StarGoldDeep))
                        stars >= 3 -> Brush.radialGradient(listOf(Color(0xFF91FFD1), VelqoraMint, Color(0xFF0A7D56)))
                        isUnlocked -> Brush.radialGradient(listOf(tierColor.copy(alpha = 0.92f), Color(0xFF172C60)))
                        else -> Brush.radialGradient(listOf(Color(0xFF28375A), Color(0xFF101B36)))
                    }
                )
                .border(
                    width = if (isCurrent) 3.dp else 2.dp,
                    color = when {
                        isCurrent -> Color.White
                        isUnlocked -> Color.White.copy(alpha = 0.72f)
                        else -> MutedBlue.copy(alpha = 0.35f)
                    },
                    shape = CircleShape
                )
                .clickable(enabled = isUnlocked, onClick = onClick)
                .testTag("level_node_${spec.id}"),
            contentAlignment = Alignment.Center
        ) {
            if (!isUnlocked) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.Lock, contentDescription = null, tint = MutedBlue.copy(alpha = 0.6f), modifier = Modifier.size(19.dp))
                    Text(
                        text = "${spec.id}",
                        fontFamily = LalezarFontFamily,
                        fontSize = 15.sp,
                        color = MutedBlue.copy(alpha = 0.75f)
                    )
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${spec.id}",
                        fontFamily = LalezarFontFamily,
                        fontSize = if (isCurrent || spec.tier == LevelTier.FINALE) 26.sp else 23.sp,
                        color = if (isCurrent || stars >= 3) DeepSpace else SoftWhite,
                        textAlign = TextAlign.Center
                    )
                    if (isCurrent) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = DeepSpace,
                            modifier = Modifier.size(18.dp)
                        )
                    } else if (spec.tier == LevelTier.BOSS || spec.tier == LevelTier.FINALE) {
                        Icon(
                            imageVector = Icons.Filled.Diamond,
                            contentDescription = null,
                            tint = if (stars >= 3) DeepSpace else StarGold,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }
    }
}
