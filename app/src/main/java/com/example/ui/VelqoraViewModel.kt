package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ProgressionCatalog
import com.example.data.SaveData
import com.example.data.SaveRepository
import com.example.engine.GameAudioEngine
import com.example.engine.LevelCatalog
import com.example.engine.Match3Engine
import com.example.model.AchievementDef
import com.example.model.AchievementKind
import com.example.model.AppLanguage
import com.example.model.BillingResult
import com.example.model.BoosterType
import com.example.model.Cell
import com.example.model.ChallengeMode
import com.example.model.CrystalColor
import com.example.model.DailyQuestDef
import com.example.model.GemShopBoosterOffer
import com.example.model.GoalKind
import com.example.model.LevelSpec
import com.example.model.LevelTier
import com.example.model.Localization
import com.example.model.MatchEffectEvent
import com.example.model.QuestKind
import com.example.model.StoreBillingAdapter
import com.example.model.UnconfiguredStoreBillingAdapter
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class AppScreen {
    HOME,
    WORLD_MAP,
    SHOP,
    PROGRESS_HUB,
    GAME
}

enum class GameOutcome {
    PLAYING,
    VICTORY,
    DEFEAT
}

data class ActiveGameState(
    val level: LevelSpec,
    val grid: List<List<Cell>>,
    val score: Int = 0,
    val movesLeft: Int = 20,
    val secondsLeft: Int = 90,
    val colorProgress: Map<CrystalColor, Int> = emptyMap(),
    val obstaclesCleared: Int = 0,
    val specialsTriggered: Int = 0,
    val selectedCell: Pair<Int, Int>? = null,
    val hintPair: Pair<Pair<Int, Int>, Pair<Int, Int>>? = null,
    val armedBooster: BoosterType? = null,
    val outcome: GameOutcome = GameOutcome.PLAYING,
    val earnedStars: Int = 0,
    val earnedGems: Int = 0,
    val lastEffects: List<MatchEffectEvent> = emptyList(),
    val effectBurstId: Long = 0L,
    val comboBanner: String? = null,
    val isShaking: Boolean = false
)

data class VelqoraUiState(
    val screen: AppScreen = AppScreen.HOME,
    val save: SaveData = SaveData(),
    val selectedRealmId: Int = 1,
    val activeGame: ActiveGameState? = null,
    val showSettings: Boolean = false,
    val showResetConfirm: Boolean = false,
    val toastMessage: String? = null,
    val recoveredBackupNotice: Boolean = false
)

class VelqoraViewModel(application: Application) : AndroidViewModel(application) {

    private val saveRepo = SaveRepository(application.filesDir)
    private val audio = GameAudioEngine()
    val billingAdapter: StoreBillingAdapter = UnconfiguredStoreBillingAdapter()

    private val _uiState = MutableStateFlow(VelqoraUiState())
    val uiState: StateFlow<VelqoraUiState> = _uiState.asStateFlow()

    private var engine: Match3Engine? = null
    private var timerJob: Job? = null
    private var toastJob: Job? = null
    private var comboClearJob: Job? = null
    private var burstSeq = 1L

    init {
        val loaded = saveRepo.load()
        audio.musicEnabled = loaded.musicEnabled
        audio.sfxEnabled = loaded.sfxEnabled
        audio.setMusicContext(261.63, isBoss = false)
        _uiState.value = VelqoraUiState(
            save = loaded,
            selectedRealmId = LevelCatalog.realmForLevel(loaded.unlockedLevel).id,
            recoveredBackupNotice = saveRepo.recoveredFromBackup
        )
    }

    fun onAppPause() = audio.pause()
    fun onAppResume() = audio.resume()

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        audio.release()
    }

    private fun lang(): AppLanguage = _uiState.value.save.language

    private fun updateSave(transform: (SaveData) -> SaveData) {
        val next = transform(_uiState.value.save)
        val sanitized = next.copy(
            gems = next.gems.coerceAtLeast(0),
            unlockedLevel = next.unlockedLevel.coerceIn(1, LevelCatalog.TOTAL_LEVELS)
        )
        saveRepo.save(sanitized)
        _uiState.update { it.copy(save = sanitized) }
    }

    private fun showToast(text: String) {
        toastJob?.cancel()
        _uiState.update { it.copy(toastMessage = text) }
        toastJob = viewModelScope.launch {
            delay(2500)
            _uiState.update { it.copy(toastMessage = null) }
        }
    }

    fun navigateTo(screen: AppScreen) {
        audio.playClick()
        if (screen != AppScreen.GAME) {
            timerJob?.cancel()
            val realm = LevelCatalog.realmForId(_uiState.value.selectedRealmId)
            audio.setMusicContext(if (screen == AppScreen.HOME) 261.63 else realm.baseFreqHz, isBoss = false)
        }
        _uiState.update { it.copy(screen = screen) }
    }

    fun selectRealm(realmId: Int) {
        audio.playClick()
        val realm = LevelCatalog.realmForId(realmId)
        audio.setMusicContext(realm.baseFreqHz, isBoss = false)
        _uiState.update { it.copy(selectedRealmId = realm.id) }
    }

    fun startLevel(levelId: Int) {
        val safeId = levelId.coerceIn(1, _uiState.value.save.unlockedLevel.coerceAtLeast(1))
        val spec = LevelCatalog.getLevel(safeId)
        val newEngine = Match3Engine(spec)
        engine = newEngine

        val realm = LevelCatalog.realmForId(spec.realmId)
        val isBoss = spec.tier == LevelTier.BOSS || spec.tier == LevelTier.FINALE
        audio.setMusicContext(realm.baseFreqHz, isBoss = isBoss)
        audio.playClick()

        val initialGame = ActiveGameState(
            level = spec,
            grid = newEngine.snapshotGrid(),
            movesLeft = spec.moveLimit,
            secondsLeft = spec.timeLimitSeconds
        )
        _uiState.update {
            it.copy(
                screen = AppScreen.GAME,
                selectedRealmId = spec.realmId,
                activeGame = initialGame
            )
        }
        startTimerIfNeeded(spec)
    }

    private fun startTimerIfNeeded(spec: LevelSpec) {
        timerJob?.cancel()
        if (spec.challengeMode != ChallengeMode.TIME) return
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                val g = _uiState.value.activeGame ?: break
                if (g.outcome != GameOutcome.PLAYING) break
                val nextSec = (g.secondsLeft - 1).coerceAtLeast(0)
                if (nextSec == 0) {
                    audio.playDefeat()
                    _uiState.update { it.copy(activeGame = g.copy(secondsLeft = 0, outcome = GameOutcome.DEFEAT)) }
                    break
                } else {
                    _uiState.update { it.copy(activeGame = g.copy(secondsLeft = nextSec)) }
                }
            }
        }
    }

    fun onCellTapped(row: Int, col: Int) {
        val current = _uiState.value.activeGame ?: return
        val eng = engine ?: return
        if (current.outcome != GameOutcome.PLAYING) return

        // Armed targeted booster
        val armed = current.armedBooster
        if (armed != null && armed != BoosterType.EXTRA_MOVES && armed != BoosterType.SHUFFLE) {
            consumeAndTriggerBooster(armed, row, col)
            return
        }

        val prev = current.selectedCell
        if (prev == null) {
            if (eng.canSwapCell(row, col)) {
                audio.playClick()
                _uiState.update { it.copy(activeGame = current.copy(selectedCell = row to col, hintPair = null)) }
            }
            return
        }

        if (prev == (row to col)) {
            _uiState.update { it.copy(activeGame = current.copy(selectedCell = null)) }
            return
        }

        val dist = kotlin.math.abs(prev.first - row) + kotlin.math.abs(prev.second - col)
        if (dist == 1) {
            executeSwap(prev.first, prev.second, row, col)
        } else if (eng.canSwapCell(row, col)) {
            audio.playClick()
            _uiState.update { it.copy(activeGame = current.copy(selectedCell = row to col)) }
        } else {
            _uiState.update { it.copy(activeGame = current.copy(selectedCell = null)) }
        }
    }

    fun onCellSwiped(fromRow: Int, fromCol: Int, toRow: Int, toCol: Int) {
        val current = _uiState.value.activeGame ?: return
        if (current.outcome != GameOutcome.PLAYING) return
        if (current.armedBooster != null) return
        executeSwap(fromRow, fromCol, toRow, toCol)
    }

    private fun executeSwap(r1: Int, c1: Int, r2: Int, c2: Int) {
        val current = _uiState.value.activeGame ?: return
        val eng = engine ?: return
        val result = eng.trySwap(r1, c1, r2, c2)

        if (!result.valid) {
            audio.playInvalidSwap()
            _uiState.update {
                it.copy(activeGame = current.copy(selectedCell = null, isShaking = true))
            }
            viewModelScope.launch {
                delay(180)
                _uiState.update { st ->
                    st.copy(activeGame = st.activeGame?.copy(isShaking = false))
                }
            }
            return
        }

        if (result.specialsTriggered > 0 || result.comboLabel != null) audio.playBlast()
        else {
            audio.playSwap()
            audio.playMatch(result.chainDepth)
        }

        applyMoveResult(current, result, spendMove = current.level.challengeMode == ChallengeMode.MOVES)
    }

    private fun applyMoveResult(current: ActiveGameState, result: com.example.model.MoveResult, spendMove: Boolean) {
        val eng = engine ?: return
        val updatedColors = current.colorProgress.toMutableMap()
        result.clearedByColor.forEach { (color, count) ->
            updatedColors[color] = (updatedColors[color] ?: 0) + count
        }

        val newScore = current.score + result.scoreGained
        val newMoves = if (spendMove) (current.movesLeft - 1).coerceAtLeast(0) else current.movesLeft
        val newObs = current.obstaclesCleared + result.obstaclesCleared
        val newSpecs = current.specialsTriggered + result.specialsTriggered

        val matchedCount = result.clearedByColor.values.sum()
        updateSave { s ->
            s.copy(
                tutorialSeen = true,
                questCrystals = s.questCrystals + matchedCount,
                questSpecials = s.questSpecials + result.specialsTriggered,
                totalCombos = s.totalCombos + if (result.chainDepth >= 2) 1 else 0
            )
        }

        val comboText = when {
            result.comboLabel != null -> "${Localization.t("combo", lang())} ✨"
            result.chainDepth >= 3 -> "${Localization.t("chain", lang())} x${result.chainDepth}!"
            result.chainDepth == 2 -> "${Localization.t("chain", lang())} x2"
            else -> null
        }

        val spec = current.level
        val nextStateBase = current.copy(
            grid = eng.snapshotGrid(),
            score = newScore,
            movesLeft = newMoves,
            colorProgress = updatedColors,
            obstaclesCleared = newObs,
            specialsTriggered = newSpecs,
            selectedCell = null,
            hintPair = null,
            armedBooster = null,
            lastEffects = result.effects,
            effectBurstId = ++burstSeq,
            comboBanner = comboText
        )

        val goalsMet = areGoalsMet(nextStateBase)
        if (goalsMet) {
            timerJob?.cancel()
            val bonusFromMoves = if (spec.challengeMode == ChallengeMode.MOVES) newMoves * 120 else nextStateBase.secondsLeft * 25
            val finalScore = newScore + bonusFromMoves
            val stars = computeStars(spec, finalScore)
            val prevStars = _uiState.value.save.starsByLevel[spec.id] ?: 0
            val firstTimeClear = prevStars == 0
            val gemGain = if (firstTimeClear) spec.gemReward else (spec.gemReward / 4).coerceAtLeast(4)

            updateSave { s ->
                val newStarsMap = s.starsByLevel.toMutableMap()
                if (stars > (newStarsMap[spec.id] ?: 0)) newStarsMap[spec.id] = stars
                val newBestMap = s.bestScoreByLevel.toMutableMap()
                if (finalScore > (newBestMap[spec.id] ?: 0)) newBestMap[spec.id] = finalScore
                val isBoss = spec.tier == LevelTier.BOSS || spec.tier == LevelTier.FINALE
                s.copy(
                    gems = s.gems + gemGain,
                    unlockedLevel = maxOf(s.unlockedLevel, (spec.id + 1).coerceAtMost(LevelCatalog.TOTAL_LEVELS)),
                    starsByLevel = newStarsMap,
                    bestScoreByLevel = newBestMap,
                    questWins = s.questWins + 1,
                    questStars = s.questStars + (stars - prevStars).coerceAtLeast(0),
                    bossesDefeated = s.bossesDefeated + if (firstTimeClear && isBoss) 1 else 0
                )
            }
            audio.playVictory()
            _uiState.update {
                it.copy(
                    activeGame = nextStateBase.copy(
                        score = finalScore,
                        outcome = GameOutcome.VICTORY,
                        earnedStars = stars,
                        earnedGems = gemGain
                    )
                )
            }
        } else if (spec.challengeMode == ChallengeMode.MOVES && newMoves == 0) {
            timerJob?.cancel()
            audio.playDefeat()
            _uiState.update { it.copy(activeGame = nextStateBase.copy(outcome = GameOutcome.DEFEAT)) }
        } else {
            _uiState.update { it.copy(activeGame = nextStateBase) }
            if (result.shuffled) {
                showToast(Localization.t("shuffled_msg", lang()))
            }
            if (comboText != null) {
                comboClearJob?.cancel()
                comboClearJob = viewModelScope.launch {
                    delay(1200)
                    _uiState.update { st -> st.copy(activeGame = st.activeGame?.copy(comboBanner = null)) }
                }
            }
        }
    }

    private fun areGoalsMet(state: ActiveGameState): Boolean {
        return state.level.goals.all { goal ->
            when (goal.kind) {
                GoalKind.SCORE -> state.score >= goal.targetAmount
                GoalKind.CLEAR_OBSTACLES -> state.obstaclesCleared >= goal.targetAmount
                GoalKind.ACTIVATE_SPECIALS -> state.specialsTriggered >= goal.targetAmount
                GoalKind.COLOR_MATCH -> (state.colorProgress[goal.color] ?: 0) >= goal.targetAmount
            }
        }
    }

    private fun computeStars(spec: LevelSpec, score: Int): Int = when {
        score >= spec.starThresholds.third -> 3
        score >= spec.starThresholds.second -> 2
        else -> 1
    }

    fun requestHint() {
        val current = _uiState.value.activeGame ?: return
        val eng = engine ?: return
        if (current.outcome != GameOutcome.PLAYING) return
        audio.playClick()
        val hint = eng.findHintMove()
        _uiState.update { it.copy(activeGame = current.copy(hintPair = hint)) }
    }

    fun onBoosterClicked(type: BoosterType) {
        val current = _uiState.value.activeGame ?: return
        if (current.outcome != GameOutcome.PLAYING) return
        val inv = _uiState.value.save.boosters
        val count = when (type) {
            BoosterType.EXTRA_MOVES -> inv.extraMoves
            BoosterType.CRYSTAL_BOMB -> inv.crystalBomb
            BoosterType.LIGHT_BEAM -> inv.lightBeam
            BoosterType.RAINBOW_CORE -> inv.rainbowCore
            BoosterType.SHUFFLE -> inv.shuffle
        }
        if (count <= 0) {
            showToast(Localization.t("insufficient_gems", lang()))
            return
        }
        audio.playClick()
        when (type) {
            BoosterType.EXTRA_MOVES -> {
                updateSave { s -> s.copy(boosters = s.boosters.copy(extraMoves = (s.boosters.extraMoves - 1).coerceAtLeast(0))) }
                _uiState.update {
                    it.copy(
                        activeGame = current.copy(
                            movesLeft = current.movesLeft + 5,
                            secondsLeft = current.secondsLeft + 20,
                            armedBooster = null
                        )
                    )
                }
                audio.playReward()
            }
            BoosterType.SHUFFLE -> {
                consumeAndTriggerBooster(BoosterType.SHUFFLE, 0, 0)
            }
            else -> {
                val toggle = if (current.armedBooster == type) null else type
                _uiState.update { it.copy(activeGame = current.copy(armedBooster = toggle)) }
                if (toggle != null) showToast(Localization.t("select_booster_target", lang()))
            }
        }
    }

    private fun consumeAndTriggerBooster(type: BoosterType, row: Int, col: Int) {
        val current = _uiState.value.activeGame ?: return
        val eng = engine ?: return
        val result = eng.activateBooster(type, row, col)
        if (!result.valid) return

        updateSave { s ->
            val b = s.boosters
            val nextB = when (type) {
                BoosterType.CRYSTAL_BOMB -> b.copy(crystalBomb = (b.crystalBomb - 1).coerceAtLeast(0))
                BoosterType.LIGHT_BEAM -> b.copy(lightBeam = (b.lightBeam - 1).coerceAtLeast(0))
                BoosterType.RAINBOW_CORE -> b.copy(rainbowCore = (b.rainbowCore - 1).coerceAtLeast(0))
                BoosterType.SHUFFLE -> b.copy(shuffle = (b.shuffle - 1).coerceAtLeast(0))
                BoosterType.EXTRA_MOVES -> b
            }
            s.copy(boosters = nextB)
        }
        audio.playBlast()
        applyMoveResult(current, result, spendMove = false)
    }

    fun buyWithGems(offer: GemShopBoosterOffer) {
        val gems = _uiState.value.save.gems
        if (gems < offer.gemCost) {
            audio.playInvalidSwap()
            showToast(Localization.t("insufficient_gems", lang()))
            return
        }
        updateSave { s ->
            var nextB = s.boosters
            var bonusGems = 0
            if (offer.isChest) {
                val roll = Random.nextInt(3)
                nextB = nextB.copy(
                    extraMoves = nextB.extraMoves + 1,
                    crystalBomb = nextB.crystalBomb + if (roll == 0) 2 else 1,
                    lightBeam = nextB.lightBeam + if (roll == 1) 2 else 1,
                    rainbowCore = nextB.rainbowCore + if (roll == 2) 1 else 0
                )
                bonusGems = 35
            } else {
                when (offer.boosterType) {
                    BoosterType.EXTRA_MOVES -> nextB = nextB.copy(extraMoves = nextB.extraMoves + offer.quantity)
                    BoosterType.CRYSTAL_BOMB -> nextB = nextB.copy(crystalBomb = nextB.crystalBomb + offer.quantity)
                    BoosterType.LIGHT_BEAM -> nextB = nextB.copy(lightBeam = nextB.lightBeam + offer.quantity)
                    BoosterType.RAINBOW_CORE -> nextB = nextB.copy(rainbowCore = nextB.rainbowCore + offer.quantity)
                    BoosterType.SHUFFLE -> nextB = nextB.copy(shuffle = nextB.shuffle + offer.quantity)
                    null -> Unit
                }
            }
            s.copy(
                gems = (s.gems - offer.gemCost + bonusGems).coerceAtLeast(0),
                boosters = nextB
            )
        }
        audio.playReward()
        showToast(Localization.t(if (offer.isChest) "chest_opened" else "bought_ok", lang()))
    }

    fun attemptRealMoneyPurchase(sku: String) {
        billingAdapter.purchase(sku) { result ->
            when (result) {
                is BillingResult.Error -> showToast(Localization.t(result.messageKey, lang()))
                BillingResult.Cancelled -> Unit
                is BillingResult.VerifiedPurchase -> {
                    // Only executes when a real store SDK verifies signature + purchase token
                    if (result.sku in _uiState.value.save.verifiedSkus) return@purchase
                    val product = billingAdapter.queryProducts().firstOrNull { it.sku == result.sku } ?: return@purchase
                    updateSave { s ->
                        s.copy(
                            gems = s.gems + product.gemAmount,
                            adsRemoved = s.adsRemoved || product.isNonConsumable,
                            verifiedSkus = if (product.isNonConsumable) s.verifiedSkus + product.sku else s.verifiedSkus
                        )
                    }
                    audio.playReward()
                }
            }
        }
    }

    fun claimDailyReward() {
        val today = saveRepo.currentEpochDay()
        val save = _uiState.value.save
        if (save.lastDailyClaimDay == today) return

        val nextStreak = if (save.lastDailyClaimDay == today - 1) (save.dailyStreak % 7) + 1 else 1
        val reward = ProgressionCatalog.dailyRewardGems[(nextStreak - 1).coerceIn(0, 6)]
        updateSave { s ->
            s.copy(
                gems = s.gems + reward,
                dailyStreak = nextStreak,
                lastDailyClaimDay = today
            )
        }
        audio.playReward()
        showToast("+$reward 💎")
    }

    fun canClaimDaily(): Boolean = _uiState.value.save.lastDailyClaimDay != saveRepo.currentEpochDay()

    fun questProgressValue(def: DailyQuestDef): Int {
        val s = _uiState.value.save
        return when (def.kind) {
            QuestKind.WIN_LEVELS -> s.questWins
            QuestKind.MATCH_CRYSTALS -> s.questCrystals
            QuestKind.USE_SPECIALS -> s.questSpecials
            QuestKind.EARN_STARS -> s.questStars
        }
    }

    fun claimQuest(def: DailyQuestDef) {
        val s = _uiState.value.save
        if (def.id in s.claimedQuestIds || questProgressValue(def) < def.target) return
        updateSave { cur ->
            cur.copy(
                gems = cur.gems + def.gemReward,
                claimedQuestIds = cur.claimedQuestIds + def.id
            )
        }
        audio.playReward()
        showToast("+${def.gemReward} 💎")
    }

    fun achievementProgressValue(def: AchievementDef): Int {
        val s = _uiState.value.save
        return when (def.kind) {
            AchievementKind.REACH_LEVEL -> s.unlockedLevel
            AchievementKind.TOTAL_STARS -> s.totalStars
            AchievementKind.TOTAL_COMBOS -> s.totalCombos
            AchievementKind.REALMS_COMPLETED -> s.realmsCompletedCount
            AchievementKind.BOSSES_DEFEATED -> s.bossesDefeated
        }
    }

    fun claimAchievement(def: AchievementDef) {
        val s = _uiState.value.save
        if (def.id in s.claimedAchievementIds || achievementProgressValue(def) < def.target) return
        updateSave { cur ->
            cur.copy(
                gems = cur.gems + def.gemReward,
                claimedAchievementIds = cur.claimedAchievementIds + def.id
            )
        }
        audio.playReward()
        showToast("+${def.gemReward} 💎")
    }

    fun claimRealmBonus(realmId: Int) {
        val s = _uiState.value.save
        if (realmId in s.claimedRealmBonusIds || s.completedLevelsInRealm(realmId) < 100) return
        updateSave { cur ->
            cur.copy(
                gems = cur.gems + 250,
                claimedRealmBonusIds = cur.claimedRealmBonusIds + realmId
            )
        }
        audio.playReward()
        showToast("+250 💎")
    }

    fun toggleSettings(open: Boolean) {
        audio.playClick()
        _uiState.update { it.copy(showSettings = open, showResetConfirm = false) }
    }

    fun toggleLanguage() {
        audio.playClick()
        updateSave { s -> s.copy(language = if (s.language == AppLanguage.FA) AppLanguage.EN else AppLanguage.FA) }
    }

    fun toggleMusic() {
        val next = !_uiState.value.save.musicEnabled
        audio.musicEnabled = next
        updateSave { it.copy(musicEnabled = next) }
    }

    fun toggleSfx() {
        val next = !_uiState.value.save.sfxEnabled
        audio.sfxEnabled = next
        if (next) audio.playClick()
        updateSave { it.copy(sfxEnabled = next) }
    }

    fun quickToggleSound() {
        val s = _uiState.value.save
        val enable = !(s.musicEnabled || s.sfxEnabled)
        audio.musicEnabled = enable
        audio.sfxEnabled = enable
        if (enable) audio.playClick()
        updateSave { it.copy(musicEnabled = enable, sfxEnabled = enable) }
    }

    fun requestResetConfirm(show: Boolean) {
        audio.playClick()
        _uiState.update { it.copy(showResetConfirm = show) }
    }

    fun confirmResetProgress() {
        timerJob?.cancel()
        val fresh = saveRepo.reset()
        audio.musicEnabled = fresh.musicEnabled
        audio.sfxEnabled = fresh.sfxEnabled
        _uiState.update {
            it.copy(
                save = fresh,
                selectedRealmId = 1,
                activeGame = null,
                screen = AppScreen.HOME,
                showSettings = false,
                showResetConfirm = false
            )
        }
    }

    fun dismissBackupNotice() {
        _uiState.update { it.copy(recoveredBackupNotice = false) }
    }
}
