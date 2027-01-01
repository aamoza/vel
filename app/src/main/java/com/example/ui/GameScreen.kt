package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.SaveData
import com.example.engine.LevelCatalog
import com.example.model.AppLanguage
import com.example.model.BoosterType
import com.example.model.Cell
import com.example.model.ChallengeMode
import com.example.model.CrystalColor
import com.example.model.GoalKind
import com.example.model.LevelGoal
import com.example.model.LevelTier
import com.example.model.Localization
import com.example.model.ObstacleType
import com.example.model.SpecialType
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardGlass
import com.example.ui.theme.DangerRose
import com.example.ui.theme.DeepSpace
import com.example.ui.theme.MutedBlue
import com.example.ui.theme.ObsidianNavy
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.StarGold
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.VelqoraAmber
import com.example.ui.theme.VelqoraCoral
import com.example.ui.theme.VelqoraLavender
import com.example.ui.theme.VelqoraMint
import com.example.ui.theme.VelqoraTurquoise
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun GameScreen(
    game: ActiveGameState,
    save: SaveData,
    onBack: () -> Unit,
    onCellTap: (Int, Int) -> Unit,
    onCellSwipe: (Int, Int, Int, Int) -> Unit,
    onHint: () -> Unit,
    onBoosterClick: (BoosterType) -> Unit,
    onRetry: () -> Unit,
    onNextLevel: () -> Unit
) {
    val lang = save.language
    val spec = game.level
    val realm = LevelCatalog.realmForId(spec.realmId)
    val accent = Color(realm.accentHex)

    // Burst particle animation progress
    val burstProgress = remember { Animatable(1f) }
    LaunchedEffect(game.effectBurstId) {
        if (game.effectBurstId > 0L && game.lastEffects.isNotEmpty()) {
            burstProgress.snapTo(0f)
            burstProgress.animateTo(1f, tween(durationMillis = 480))
        }
    }

    // Invalid swap shake
    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(game.isShaking) {
        if (game.isShaking) {
            listOf(-12f, 12f, -8f, 8f, 0f).forEach { target ->
                shakeOffset.animateTo(target, tween(35))
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Realm themed atmospheric background
        LocalArtImage(
            resId = realmArtRes(realm.artVariant),
            contentDescription = Localization.realmName(realm.key, lang),
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            DeepSpace.copy(alpha = 0.78f),
                            DeepSpace.copy(alpha = 0.68f),
                            DeepSpace.copy(alpha = 0.90f)
                        )
                    )
                )
        )
        AmbientFloatingParticles(accentColor = accent, secondaryColor = Color(realm.secondaryHex))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Game Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .background(CardGlass.copy(alpha = 0.85f), RoundedCornerShape(14.dp))
                        .testTag("game_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = Localization.t("back", lang), tint = SoftWhite)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "${Localization.t("level", lang)} ${spec.id}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = SoftWhite
                        )
                        if (spec.tier != LevelTier.STANDARD) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = when (spec.tier) {
                                    LevelTier.FINALE -> StarGold
                                    LevelTier.BOSS -> VelqoraCoral
                                    LevelTier.HARD -> VelqoraAmber
                                    else -> VelqoraTurquoise
                                }
                            ) {
                                Text(
                                    text = Localization.levelTierLabel(spec.tier, lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DeepSpace,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = Localization.gravityLabel(spec.gravityDir, lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                }

                IconButton(
                    onClick = onHint,
                    modifier = Modifier
                        .background(CardGlass.copy(alpha = 0.85f), RoundedCornerShape(14.dp))
                        .testTag("game_hint_button")
                ) {
                    Icon(Icons.Filled.Lightbulb, contentDescription = Localization.t("hint", lang), tint = StarGold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // HUD Card: Moves / Time + Goals + Score/Stars
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ObsidianNavy.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Moves or Timer Counter
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if ((spec.challengeMode == ChallengeMode.MOVES && game.movesLeft <= 5) ||
                                (spec.challengeMode == ChallengeMode.TIME && game.secondsLeft <= 15)
                            ) DangerRose.copy(alpha = 0.25f) else accent.copy(alpha = 0.2f),
                            border = BorderStroke(
                                1.dp,
                                if ((spec.challengeMode == ChallengeMode.MOVES && game.movesLeft <= 5) ||
                                    (spec.challengeMode == ChallengeMode.TIME && game.secondsLeft <= 15)
                                ) DangerRose else accent
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                if (spec.challengeMode == ChallengeMode.TIME) {
                                    Icon(Icons.Filled.Timer, contentDescription = null, tint = VelqoraAmber, modifier = Modifier.size(18.dp))
                                }
                                Text(
                                    text = if (spec.challengeMode == ChallengeMode.TIME) "${game.secondsLeft}s" else "${game.movesLeft}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = SoftWhite
                                )
                                Text(
                                    text = Localization.t(if (spec.challengeMode == ChallengeMode.TIME) "time" else "moves", lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedBlue
                                )
                            }
                        }

                        // Goal chips
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            spec.goals.forEach { goal ->
                                GoalPill(goal = goal, game = game, lang = lang)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Score Progress bar toward 3 stars
                    val progress = (game.score.toFloat() / spec.starThresholds.third.toFloat()).coerceIn(0f, 1f)
                    val currentStars = when {
                        game.score >= spec.starThresholds.third -> 3
                        game.score >= spec.starThresholds.second -> 2
                        game.score >= spec.starThresholds.first -> 1
                        else -> 0
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${game.score}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = StarGold
                        )
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .weight(1f)
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = StarGold,
                            trackColor = Color.White.copy(alpha = 0.14f)
                        )
                        StarRow(stars = currentStars, size = 15.dp)
                    }
                }
            }

            // Optional brief tutorial tip on level 1
            if (spec.id == 1 && !save.tutorialSeen) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = Localization.t("tutorial_tip", lang),
                    style = MaterialTheme.typography.labelSmall,
                    color = VelqoraTurquoise,
                    textAlign = TextAlign.Center
                )
            }

            // Center Playable Match-3 Board
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                val cellSizeDp = min(
                    maxWidth.value / spec.cols.toFloat(),
                    maxHeight.value / spec.rows.toFloat()
                ).dp
                val boardWidth = cellSizeDp * spec.cols
                val boardHeight = cellSizeDp * spec.rows

                Box(
                    modifier = Modifier
                        .size(width = boardWidth, height = boardHeight)
                        .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                        .clip(RoundedCornerShape(20.dp))
                        .background(DeepSpace.copy(alpha = 0.86f))
                        .border(2.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(20.dp))
                ) {
                    Match3BoardCanvas(
                        game = game,
                        burstProgress = burstProgress.value,
                        onCellTap = onCellTap,
                        onCellSwipe = onCellSwipe,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("match3_board")
                    )

                    // Floating Combo Callout
                    this@Column.AnimatedVisibility(
                        visible = game.comboBanner != null,
                        enter = scaleIn() + fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = DeepSpace.copy(alpha = 0.9f),
                            border = BorderStroke(2.dp, StarGold)
                        ) {
                            Text(
                                text = game.comboBanner ?: "",
                                style = MaterialTheme.typography.headlineMedium,
                                color = StarGold,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Booster Bar at bottom
            val inv = save.boosters
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ObsidianNavy.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, CardBorder.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BoosterDockButton(
                        icon = Icons.Filled.AddCircle,
                        label = "+5",
                        count = inv.extraMoves,
                        color = VelqoraMint,
                        armed = false,
                        onClick = { onBoosterClick(BoosterType.EXTRA_MOVES) },
                        testTag = "booster_moves"
                    )
                    BoosterDockButton(
                        icon = Icons.Filled.LocalFireDepartment,
                        label = if (lang == AppLanguage.FA) "بمب" else "Bomb",
                        count = inv.crystalBomb,
                        color = VelqoraAmber,
                        armed = game.armedBooster == BoosterType.CRYSTAL_BOMB,
                        onClick = { onBoosterClick(BoosterType.CRYSTAL_BOMB) },
                        testTag = "booster_bomb"
                    )
                    BoosterDockButton(
                        icon = Icons.Filled.Bolt,
                        label = if (lang == AppLanguage.FA) "پرتو" else "Beam",
                        count = inv.lightBeam,
                        color = VelqoraTurquoise,
                        armed = game.armedBooster == BoosterType.LIGHT_BEAM,
                        onClick = { onBoosterClick(BoosterType.LIGHT_BEAM) },
                        testTag = "booster_beam"
                    )
                    BoosterDockButton(
                        icon = Icons.Filled.AutoAwesome,
                        label = if (lang == AppLanguage.FA) "منشور" else "Prism",
                        count = inv.rainbowCore,
                        color = VelqoraLavender,
                        armed = game.armedBooster == BoosterType.RAINBOW_CORE,
                        onClick = { onBoosterClick(BoosterType.RAINBOW_CORE) },
                        testTag = "booster_rainbow"
                    )
                    BoosterDockButton(
                        icon = Icons.Filled.Shuffle,
                        label = if (lang == AppLanguage.FA) "چیدمان" else "Shuffle",
                        count = inv.shuffle,
                        color = VelqoraCoral,
                        armed = false,
                        onClick = { onBoosterClick(BoosterType.SHUFFLE) },
                        testTag = "booster_shuffle"
                    )
                }
            }
        }

        // Victory / Defeat Overlay Dialogs
        if (game.outcome == GameOutcome.VICTORY) {
            OutcomeDialog(
                title = Localization.t("victory", lang),
                stars = game.earnedStars,
                score = game.score,
                gemsEarned = game.earnedGems,
                isVictory = true,
                lang = lang,
                onPrimary = onNextLevel,
                onSecondary = onBack
            )
        } else if (game.outcome == GameOutcome.DEFEAT) {
            OutcomeDialog(
                title = Localization.t("defeat", lang),
                stars = 0,
                score = game.score,
                gemsEarned = 0,
                isVictory = false,
                lang = lang,
                onPrimary = onRetry,
                onSecondary = onBack
            )
        }
    }
}

@Composable
private fun GoalPill(goal: LevelGoal, game: ActiveGameState, lang: AppLanguage) {
    val current = when (goal.kind) {
        GoalKind.SCORE -> game.score
        GoalKind.CLEAR_OBSTACLES -> game.obstaclesCleared
        GoalKind.ACTIVATE_SPECIALS -> game.specialsTriggered
        GoalKind.COLOR_MATCH -> game.colorProgress[goal.color] ?: 0
    }
    val remaining = (goal.targetAmount - current).coerceAtLeast(0)
    val done = remaining == 0
    val dotColor = when (goal.kind) {
        GoalKind.COLOR_MATCH -> Color(goal.color?.primaryHex ?: 0xFF1ED6C4)
        GoalKind.CLEAR_OBSTACLES -> VelqoraAmber
        GoalKind.ACTIVATE_SPECIALS -> VelqoraLavender
        GoalKind.SCORE -> StarGold
    }
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (done) SuccessMint.copy(alpha = 0.22f) else CardGlass.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, if (done) SuccessMint else dotColor.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(modifier = Modifier.size(9.dp).background(dotColor, RoundedCornerShape(50)))
            Text(
                text = if (done) "✓" else if (goal.kind == GoalKind.SCORE) "${remaining}" else "$remaining",
                style = MaterialTheme.typography.labelLarge,
                color = if (done) SuccessMint else SoftWhite,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = Localization.goalLabel(goal, lang),
                style = MaterialTheme.typography.labelSmall,
                color = MutedBlue,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun BoosterDockButton(
    icon: ImageVector,
    label: String,
    count: Int,
    color: Color,
    armed: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (armed) color.copy(alpha = 0.35f) else CardGlass.copy(alpha = 0.85f),
        border = BorderStroke(if (armed) 2.dp else 1.dp, if (armed) color else color.copy(alpha = 0.4f)),
        modifier = Modifier
            .width(62.dp)
            .height(58.dp)
            .testTag(testTag)
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(4.dp)) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(icon, contentDescription = label, tint = if (count > 0) color else MutedBlue.copy(alpha = 0.4f), modifier = Modifier.size(22.dp))
                Text(label, style = MaterialTheme.typography.labelSmall, color = SoftWhite, fontSize = 10.sp, maxLines = 1)
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = if (count > 0) DeepSpace else DangerRose.copy(alpha = 0.7f),
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = SoftWhite,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun Match3BoardCanvas(
    game: ActiveGameState,
    burstProgress: Float,
    onCellTap: (Int, Int) -> Unit,
    onCellSwipe: (Int, Int, Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val rows = game.level.rows
    val cols = game.level.cols
    val pulse by rememberInfiniteTransition(label = "hint").animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "hintPulse"
    )
    var dragStartCell by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var dragDelta by remember { mutableStateOf(Offset.Zero) }
    var swipeFired by remember { mutableStateOf(false) }

    // Smooth crystal cascade / swap animation tracking each persistent cell.id
    var previousPositions by remember(game.level.id) { mutableStateOf<Map<Long, Pair<Int, Int>>>(emptyMap()) }
    val dropAnim = remember(game.level.id) { Animatable(1f) }
    LaunchedEffect(game.effectBurstId, game.grid) {
        if (previousPositions.isNotEmpty()) {
            dropAnim.snapTo(0f)
            dropAnim.animateTo(1f, tween(durationMillis = 280, easing = androidx.compose.animation.core.FastOutSlowInEasing))
        }
        val nextMap = HashMap<Long, Pair<Int, Int>>(rows * cols)
        game.grid.forEachIndexed { r, row ->
            row.forEachIndexed { c, cell ->
                if (cell.color != null) nextMap[cell.id] = r to c
            }
        }
        previousPositions = nextMap
    }
    val animT = dropAnim.value
    val gravityDir = game.level.gravityDir

    Canvas(
        modifier = modifier
            .pointerInput(rows, cols, game.armedBooster, game.outcome) {
                detectTapGestures { offset ->
                    val cw = size.width / cols.toFloat()
                    val ch = size.height / rows.toFloat()
                    val col = (offset.x / cw).toInt().coerceIn(0, cols - 1)
                    val row = (offset.y / ch).toInt().coerceIn(0, rows - 1)
                    onCellTap(row, col)
                }
            }
            .pointerInput(rows, cols, game.armedBooster, game.outcome) {
                detectDragGestures(
                    onDragStart = { start ->
                        val cw = size.width / cols.toFloat()
                        val ch = size.height / rows.toFloat()
                        val col = (start.x / cw).toInt().coerceIn(0, cols - 1)
                        val row = (start.y / ch).toInt().coerceIn(0, rows - 1)
                        dragStartCell = row to col
                        dragDelta = Offset.Zero
                        swipeFired = false
                    },
                    onDragEnd = {
                        dragStartCell = null
                        swipeFired = false
                    },
                    onDragCancel = {
                        dragStartCell = null
                        swipeFired = false
                    },
                    onDrag = { change, amount ->
                        change.consume()
                        val origin = dragStartCell ?: return@detectDragGestures
                        if (swipeFired) return@detectDragGestures
                        dragDelta += amount
                        val threshold = (size.width / cols.toFloat()) * 0.34f
                        if (abs(dragDelta.x) >= threshold || abs(dragDelta.y) >= threshold) {
                            swipeFired = true
                            val (dr, dc) = if (abs(dragDelta.x) > abs(dragDelta.y)) {
                                0 to (if (dragDelta.x > 0) 1 else -1)
                            } else {
                                (if (dragDelta.y > 0) 1 else -1) to 0
                            }
                            onCellSwipe(origin.first, origin.second, origin.first + dr, origin.second + dc)
                        }
                    }
                )
            }
    ) {
        val cw = size.width / cols.toFloat()
        val ch = size.height / rows.toFloat()

        // 1. Draw board cells, under-layers, portals, mirrors, crystals, obstacles
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val cell = game.grid.getOrNull(r)?.getOrNull(c) ?: continue
                val left = c * cw
                val top = r * ch
                val pad = min(cw, ch) * 0.08f
                val tileColor = if ((r + c) % 2 == 0) Color(0xFF12234B) else Color(0xFF0E1D3F)

                // Void carved tile
                if (cell.obstacle == ObstacleType.VOID_BLOCK) {
                    drawRoundRect(
                        color = Color(0xFF050A18),
                        topLeft = Offset(left + 2f, top + 2f),
                        size = Size(cw - 4f, ch - 4f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    continue
                }

                // Base cell tile
                drawRoundRect(
                    color = tileColor,
                    topLeft = Offset(left + 1.5f, top + 1.5f),
                    size = Size(cw - 3f, ch - 3f),
                    cornerRadius = CornerRadius(10f, 10f)
                )

                // Under-layer floor tint (glass / moss / sand)
                if (cell.underLayer != ObstacleType.NONE) {
                    val uColor = when (cell.underLayer) {
                        ObstacleType.GLASS_SHARD -> Color(0xFF7BE8FF).copy(alpha = 0.35f)
                        ObstacleType.MOSS_TILE -> VelqoraMint.copy(alpha = 0.35f)
                        ObstacleType.SAND_DRIFT -> VelqoraAmber.copy(alpha = 0.36f)
                        else -> Color.White.copy(alpha = 0.18f)
                    }
                    drawRoundRect(
                        color = uColor,
                        topLeft = Offset(left + 3f, top + 3f),
                        size = Size(cw - 6f, ch - 6f),
                        cornerRadius = CornerRadius(9f, 9f)
                    )
                }

                // Moving Portal swirl ring
                if (cell.portalPairId >= 0) {
                    drawCircle(
                        color = VelqoraLavender.copy(alpha = 0.65f * pulse),
                        radius = min(cw, ch) * 0.44f,
                        center = Offset(left + cw / 2f, top + ch / 2f),
                        style = Stroke(width = 3.5f)
                    )
                }

                // Selection or Hint highlight
                val isSelected = game.selectedCell == (r to c)
                val isHint = game.hintPair?.first == (r to c) || game.hintPair?.second == (r to c)
                if (isSelected || isHint) {
                    drawRoundRect(
                        color = (if (isSelected) StarGold else VelqoraTurquoise).copy(alpha = if (isSelected) 0.95f else pulse),
                        topLeft = Offset(left + 2f, top + 2f),
                        size = Size(cw - 4f, ch - 4f),
                        cornerRadius = CornerRadius(11f, 11f),
                        style = Stroke(width = if (isSelected) 4.5f else 3.5f)
                    )
                }

                // Mirrors redirect beams
                if (cell.obstacle == ObstacleType.MIRROR_SLASH || cell.obstacle == ObstacleType.MIRROR_BACKSLASH) {
                    val p1 = if (cell.obstacle == ObstacleType.MIRROR_SLASH) Offset(left + pad * 1.4f, top + ch - pad * 1.4f)
                    else Offset(left + pad * 1.4f, top + pad * 1.4f)
                    val p2 = if (cell.obstacle == ObstacleType.MIRROR_SLASH) Offset(left + cw - pad * 1.4f, top + pad * 1.4f)
                    else Offset(left + cw - pad * 1.4f, top + ch - pad * 1.4f)
                    drawLine(color = Color(0xFFB8F5FF), start = p1, end = p2, strokeWidth = 7f, cap = StrokeCap.Round)
                    drawLine(color = Color.White, start = p1, end = p2, strokeWidth = 2.5f, cap = StrokeCap.Round)
                    continue
                }

                // Faceted Crystal Gem with smooth glide/drop cascade animation
                cell.color?.let { color ->
                    val prevPos = previousPositions[cell.id]
                    val startR: Float
                    val startC: Float
                    if (prevPos != null) {
                        startR = prevPos.first.toFloat()
                        startC = prevPos.second.toFloat()
                    } else if (previousPositions.isNotEmpty()) {
                        // Newly spawned crystal enters smoothly from the gravity edge!
                        startR = when (gravityDir) {
                            com.example.model.GravityDir.DOWN -> r - 2.2f
                            com.example.model.GravityDir.UP -> r + 2.2f
                            else -> r.toFloat()
                        }
                        startC = when (gravityDir) {
                            com.example.model.GravityDir.RIGHT -> c - 2.2f
                            com.example.model.GravityDir.LEFT -> c + 2.2f
                            else -> c.toFloat()
                        }
                    } else {
                        startR = r.toFloat()
                        startC = c.toFloat()
                    }
                    val drawR = startR + (r - startR) * animT
                    val drawC = startC + (c - startC) * animT
                    drawFacetedCrystal(
                        color = color,
                        special = cell.special,
                        center = Offset(drawC * cw + cw / 2f, drawR * ch + ch / 2f),
                        radius = min(cw, ch) * 0.38f,
                        pulse = pulse
                    )
                }

                // Obstacle overlay on top of crystal or blocking cell
                if (cell.obstacle != ObstacleType.NONE) {
                    drawObstacleOverlay(cell, left, top, cw, ch)
                }
            }
        }

        // 2. Draw active refraction particles & light beams
        if (burstProgress < 1f && game.lastEffects.isNotEmpty()) {
            val alpha = (1f - burstProgress).coerceIn(0f, 1f)
            game.lastEffects.forEach { ev ->
                val cx = (ev.col + 0.5f) * cw
                val cy = (ev.row + 0.5f) * ch
                val color = Color(ev.colorHex)
                if (ev.beamHorizontal) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            listOf(Color.Transparent, color.copy(alpha = alpha * 0.85f), Color.Transparent),
                            startY = cy - ch * 0.42f,
                            endY = cy + ch * 0.42f
                        ),
                        topLeft = Offset(0f, cy - ch * 0.42f),
                        size = Size(size.width, ch * 0.84f)
                    )
                }
                if (ev.beamVertical) {
                    drawRect(
                        brush = Brush.horizontalGradient(
                            listOf(Color.Transparent, color.copy(alpha = alpha * 0.85f), Color.Transparent),
                            startX = cx - cw * 0.42f,
                            endX = cx + cw * 0.42f
                        ),
                        topLeft = Offset(cx - cw * 0.42f, 0f),
                        size = Size(cw * 0.84f, size.height)
                    )
                }
                // Radial spark burst
                val sparkCount = if (ev.isSpecial) 8 else 5
                for (i in 0 until sparkCount) {
                    val angle = (i.toFloat() / sparkCount) * 6.283f
                    val dist = burstProgress * min(cw, ch) * (if (ev.isSpecial) 1.3f else 0.72f)
                    drawCircle(
                        color = color.copy(alpha = alpha),
                        radius = (if (ev.isSpecial) 6f else 4f) * (1f - burstProgress * 0.5f),
                        center = Offset(cx + cos(angle) * dist, cy + sin(angle) * dist)
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawFacetedCrystal(
    color: CrystalColor,
    special: SpecialType,
    center: Offset,
    radius: Float,
    pulse: Float
) {
    val main = Color(color.primaryHex)
    val light = Color(color.highlightHex)
    val dark = Color(color.darkHex)

    if (special == SpecialType.RAINBOW_CORE) {
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color.White, VelqoraTurquoise, VelqoraLavender, VelqoraCoral, VelqoraAmber),
                center = center,
                radius = radius * 1.1f
            ),
            radius = radius * (0.94f + 0.08f * pulse),
            center = center
        )
        drawCircle(color = Color.White, radius = radius * 0.94f, center = center, style = Stroke(3f))
        return
    }

    // Distinct silhouette per crystal color for color-blind accessibility & instant recognition!
    val path = Path().apply {
        when (color) {
            CrystalColor.TURQUOISE -> { // Tall diamond
                moveTo(center.x, center.y - radius * 1.05f)
                lineTo(center.x + radius * 0.85f, center.y)
                lineTo(center.x, center.y + radius * 1.05f)
                lineTo(center.x - radius * 0.85f, center.y)
            }
            CrystalColor.CORAL -> { // Ruby hexagon
                for (i in 0..5) {
                    val a = i * Math.PI / 3.0 - Math.PI / 6.0
                    val x = center.x + (cos(a) * radius * 0.95f).toFloat()
                    val y = center.y + (sin(a) * radius * 0.95f).toFloat()
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
            }
            CrystalColor.LAVENDER -> { // Amethyst shield / pentagon
                for (i in 0..4) {
                    val a = i * 2.0 * Math.PI / 5.0 - Math.PI / 2.0
                    val x = center.x + (cos(a) * radius * 0.98f).toFloat()
                    val y = center.y + (sin(a) * radius * 0.98f).toFloat()
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
            }
            CrystalColor.AMBER -> { // Sunlit octagon
                for (i in 0..7) {
                    val a = i * Math.PI / 4.0 + Math.PI / 8.0
                    val x = center.x + (cos(a) * radius * 0.96f).toFloat()
                    val y = center.y + (sin(a) * radius * 0.96f).toFloat()
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
            }
            CrystalColor.MINT -> { // Emerald teardrop / leaf
                moveTo(center.x, center.y - radius * 1.02f)
                lineTo(center.x + radius * 0.9f, center.y + radius * 0.1f)
                lineTo(center.x + radius * 0.55f, center.y + radius * 0.92f)
                lineTo(center.x - radius * 0.55f, center.y + radius * 0.92f)
                lineTo(center.x - radius * 0.9f, center.y + radius * 0.1f)
            }
            CrystalColor.SAPPHIRE -> { // Rounded square sapphire
                moveTo(center.x - radius * 0.65f, center.y - radius * 0.85f)
                lineTo(center.x + radius * 0.65f, center.y - radius * 0.85f)
                lineTo(center.x + radius * 0.9f, center.y - radius * 0.4f)
                lineTo(center.x + radius * 0.9f, center.y + radius * 0.5f)
                lineTo(center.x + radius * 0.55f, center.y + radius * 0.88f)
                lineTo(center.x - radius * 0.55f, center.y + radius * 0.88f)
                lineTo(center.x - radius * 0.9f, center.y + radius * 0.5f)
                lineTo(center.x - radius * 0.9f, center.y - radius * 0.4f)
            }
        }
        close()
    }

    // Drop shadow
    drawCircle(color = Color.Black.copy(alpha = 0.28f), radius = radius * 0.88f, center = Offset(center.x, center.y + radius * 0.12f))
    // 3D gradient fill
    drawPath(
        path = path,
        brush = Brush.linearGradient(
            colors = listOf(light, main, dark),
            start = Offset(center.x - radius, center.y - radius),
            end = Offset(center.x + radius, center.y + radius)
        )
    )
    // Inner specular highlight facet
    drawCircle(
        color = Color.White.copy(alpha = 0.42f),
        radius = radius * 0.34f,
        center = Offset(center.x - radius * 0.2f, center.y - radius * 0.22f)
    )
    drawPath(path = path, color = Color.White.copy(alpha = 0.48f), style = Stroke(width = 1.6f))

    // Special Crystal visual badge
    when (special) {
        SpecialType.LIGHT_BEAM_H -> {
            drawLine(Color.White, Offset(center.x - radius * 0.85f, center.y), Offset(center.x + radius * 0.85f, center.y), strokeWidth = 5f, cap = StrokeCap.Round)
        }
        SpecialType.LIGHT_BEAM_V -> {
            drawLine(Color.White, Offset(center.x, center.y - radius * 0.85f), Offset(center.x, center.y + radius * 0.85f), strokeWidth = 5f, cap = StrokeCap.Round)
        }
        SpecialType.CRYSTAL_BOMB -> {
            drawCircle(color = StarGold.copy(alpha = pulse), radius = radius * 1.04f, center = center, style = Stroke(width = 4f))
        }
        SpecialType.PRISM_BLAST -> {
            drawCircle(color = Color.White.copy(alpha = pulse), radius = radius * 1.1f, center = center, style = Stroke(width = 4.5f))
            drawLine(Color.White, Offset(center.x - radius * 0.7f, center.y - radius * 0.7f), Offset(center.x + radius * 0.7f, center.y + radius * 0.7f), 3.5f)
            drawLine(Color.White, Offset(center.x + radius * 0.7f, center.y - radius * 0.7f), Offset(center.x - radius * 0.7f, center.y + radius * 0.7f), 3.5f)
        }
        else -> Unit
    }
}

private fun DrawScope.drawObstacleOverlay(cell: Cell, left: Float, top: Float, cw: Float, ch: Float) {
    val inset = 4f
    val r = CornerRadius(10f, 10f)
    when (cell.obstacle) {
        ObstacleType.FROZEN_1, ObstacleType.FROZEN_2, ObstacleType.GLACIAL_GATE -> {
            val alpha = if (cell.obstacleHp >= 2) 0.58f else 0.34f
            drawRoundRect(Color(0xFF9BE7FF).copy(alpha = alpha), Offset(left + inset, top + inset), Size(cw - inset * 2, ch - inset * 2), r)
            drawRoundRect(Color.White.copy(alpha = 0.8f), Offset(left + inset, top + inset), Size(cw - inset * 2, ch - inset * 2), r, style = Stroke(2.5f))
        }
        ObstacleType.STONE_SEAL, ObstacleType.CRYSTAL_CRATE, ObstacleType.CORAL_SHELL, ObstacleType.EMBER_CORE, ObstacleType.PRISM_TOTEM -> {
            val body = when (cell.obstacle) {
                ObstacleType.EMBER_CORE -> Color(0xFFD4522A)
                ObstacleType.CORAL_SHELL -> Color(0xFFC44D66)
                ObstacleType.PRISM_TOTEM -> Color(0xFF7D55D6)
                ObstacleType.CRYSTAL_CRATE -> Color(0xFF9B6A3A)
                else -> Color(0xFF5D6D8A)
            }
            drawRoundRect(body, Offset(left + 4f, top + 4f), Size(cw - 8f, ch - 8f), r)
            drawRoundRect(Color.White.copy(alpha = 0.65f), Offset(left + 4f, top + 4f), Size(cw - 8f, ch - 8f), r, style = Stroke(2.5f))
            // HP pips
            val pipCount = cell.obstacleHp.coerceIn(1, 3)
            val startX = left + cw / 2f - ((pipCount - 1) * 10f) / 2f
            for (i in 0 until pipCount) {
                drawCircle(StarGold, radius = 4f, center = Offset(startX + i * 10f, top + ch / 2f))
            }
        }
        ObstacleType.RUNE_LOCK, ObstacleType.STAR_CAGE, ObstacleType.AMBER_RESIN -> {
            val c = when (cell.obstacle) {
                ObstacleType.AMBER_RESIN -> VelqoraAmber
                ObstacleType.STAR_CAGE -> StarGold
                else -> Color(0xFF9EC5FF)
            }
            drawLine(c, Offset(left + 8f, top + 8f), Offset(left + cw - 8f, top + ch - 8f), strokeWidth = 3f)
            drawLine(c, Offset(left + cw - 8f, top + 8f), Offset(left + 8f, top + ch - 8f), strokeWidth = 3f)
            drawRoundRect(c, Offset(left + 4f, top + 4f), Size(cw - 8f, ch - 8f), r, style = Stroke(2.5f))
        }
        ObstacleType.SHADOW_VEIL -> {
            drawRoundRect(Color(0xFF28194D).copy(alpha = 0.62f), Offset(left + 2f, top + 2f), Size(cw - 4f, ch - 4f), r)
        }
        else -> Unit
    }
}

@Composable
private fun OutcomeDialog(
    title: String,
    stars: Int,
    score: Int,
    gemsEarned: Int,
    isVictory: Boolean,
    lang: AppLanguage,
    onPrimary: () -> Unit,
    onSecondary: () -> Unit
) {
    Dialog(onDismissRequest = onSecondary) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = ObsidianNavy,
            border = BorderStroke(2.dp, if (isVictory) StarGold else DangerRose),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.displayMedium,
                    color = if (isVictory) StarGold else DangerRose,
                    textAlign = TextAlign.Center
                )
                if (isVictory) {
                    StarRow(stars = stars, size = 36.dp)
                }
                Text(
                    text = "${Localization.t("score", lang)}: $score",
                    style = MaterialTheme.typography.titleLarge,
                    color = SoftWhite
                )
                if (isVictory && gemsEarned > 0) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = VelqoraTurquoise.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, VelqoraTurquoise)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.Diamond, contentDescription = null, tint = VelqoraTurquoise, modifier = Modifier.size(18.dp))
                            Text("+$gemsEarned", style = MaterialTheme.typography.titleMedium, color = SoftWhite, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onPrimary,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("outcome_primary_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isVictory) VelqoraTurquoise else VelqoraAmber,
                        contentColor = DeepSpace
                    ),
                    contentPadding = PaddingValues(12.dp)
                ) {
                    if (!isVictory) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        text = Localization.t(if (isVictory) "next_level" else "retry", lang),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                OutlinedButton(
                    onClick = onSecondary,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(Localization.t("back", lang), color = SoftWhite)
                }
            }
        }
    }
}
