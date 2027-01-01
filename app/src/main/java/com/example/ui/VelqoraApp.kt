package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppLanguage
import com.example.ui.theme.DeepSpace
import com.example.ui.theme.ObsidianNavy
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.VelqoraTurquoise

@Composable
fun VelqoraApp(viewModel: VelqoraViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val direction = if (state.save.language == AppLanguage.FA) LayoutDirection.Rtl else LayoutDirection.Ltr

    // Handle Android Back button cleanly across sub-screens
    BackHandler(enabled = state.showSettings || state.screen != AppScreen.HOME) {
        when {
            state.showSettings -> viewModel.toggleSettings(false)
            state.screen == AppScreen.GAME -> viewModel.navigateTo(AppScreen.WORLD_MAP)
            else -> viewModel.navigateTo(AppScreen.HOME)
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides direction) {
        Box(modifier = Modifier.fillMaxSize()) {
            when (state.screen) {
                AppScreen.HOME -> HomeScreen(
                    save = state.save,
                    canClaimDaily = viewModel.canClaimDaily(),
                    onContinueLevel = { viewModel.startLevel(it) },
                    onOpenWorldMap = { viewModel.navigateTo(AppScreen.WORLD_MAP) },
                    onOpenShop = { viewModel.navigateTo(AppScreen.SHOP) },
                    onOpenHub = { viewModel.navigateTo(AppScreen.PROGRESS_HUB) },
                    onOpenSettings = { viewModel.toggleSettings(true) },
                    onQuickToggleSound = { viewModel.quickToggleSound() }
                )

                AppScreen.WORLD_MAP -> WorldMapScreen(
                    save = state.save,
                    selectedRealmId = state.selectedRealmId,
                    onSelectRealm = { viewModel.selectRealm(it) },
                    onPlayLevel = { viewModel.startLevel(it) },
                    onClaimRealmBonus = { viewModel.claimRealmBonus(it) }
                )

                AppScreen.SHOP -> ShopScreen(
                    save = state.save,
                    onBuyWithGems = { viewModel.buyWithGems(it) },
                    onAttemptRealPurchase = { viewModel.attemptRealMoneyPurchase(it) }
                )

                AppScreen.PROGRESS_HUB -> ProgressHubScreen(
                    save = state.save,
                    canClaimDaily = viewModel.canClaimDaily(),
                    onClaimDaily = { viewModel.claimDailyReward() },
                    questProgress = { viewModel.questProgressValue(it) },
                    onClaimQuest = { viewModel.claimQuest(it) },
                    achievementProgress = { viewModel.achievementProgressValue(it) },
                    onClaimAchievement = { viewModel.claimAchievement(it) }
                )

                AppScreen.GAME -> {
                    val game = state.activeGame
                    if (game != null) {
                        GameScreen(
                            game = game,
                            save = state.save,
                            onBack = { viewModel.navigateTo(AppScreen.WORLD_MAP) },
                            onCellTap = { r, c -> viewModel.onCellTapped(r, c) },
                            onCellSwipe = { r1, c1, r2, c2 -> viewModel.onCellSwiped(r1, c1, r2, c2) },
                            onHint = { viewModel.requestHint() },
                            onBoosterClick = { viewModel.onBoosterClicked(it) },
                            onRetry = { viewModel.startLevel(game.level.id) },
                            onNextLevel = {
                                val next = (game.level.id + 1).coerceAtMost(1000)
                                viewModel.startLevel(next)
                            }
                        )
                    }
                }
            }

            // Bottom navigation shown on hub screens (hidden during active Match-3 board)
            if (state.screen != AppScreen.GAME) {
                Box(modifier = Modifier.align(Alignment.BottomCenter)) {
                    VelqoraBottomNav(
                        current = state.screen,
                        lang = state.save.language,
                        hasDailyBadge = viewModel.canClaimDaily(),
                        onSelect = { viewModel.navigateTo(it) }
                    )
                }
            }

            // Settings Dialog
            if (state.showSettings) {
                SettingsDialog(
                    save = state.save,
                    showResetConfirm = state.showResetConfirm,
                    onDismiss = { viewModel.toggleSettings(false) },
                    onToggleLanguage = { viewModel.toggleLanguage() },
                    onToggleMusic = { viewModel.toggleMusic() },
                    onToggleSfx = { viewModel.toggleSfx() },
                    onRequestReset = { viewModel.requestResetConfirm(it) },
                    onConfirmReset = { viewModel.confirmResetProgress() }
                )
            }

            // Non-blocking floating toast message
            AnimatedVisibility(
                visible = state.toastMessage != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 74.dp, start = 24.dp, end = 24.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ObsidianNavy.copy(alpha = 0.96f),
                    border = BorderStroke(1.dp, VelqoraTurquoise)
                ) {
                    Text(
                        text = state.toastMessage ?: "",
                        style = MaterialTheme.typography.titleMedium,
                        color = SoftWhite,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}
