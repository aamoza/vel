package com.example.engine

import com.example.model.Cell
import com.example.model.CrystalColor
import com.example.model.GravityDir
import com.example.model.LevelSpec
import com.example.model.MatchEffectEvent
import com.example.model.MoveResult
import com.example.model.ObstacleType
import com.example.model.SpecialComboType
import com.example.model.SpecialType
import kotlin.math.abs
import kotlin.random.Random

/**
 * Pure Kotlin deterministic Match-3 gameplay engine for Velqora.
 * Supports:
 * - 5 Special Crystal types (Light Beam H/V, Crystal Bomb, Rainbow Core, Prism Blast)
 * - 15 Special Combinations
 * - 20 Obstacle/Floor/Mirror/Portal mechanics
 * - Beam reflection across Mirror '/' and '\' tiles
 * - Portal crystal teleportation
 * - 4 Gravity shift directions
 * - Chain reaction cascades & automatic dead-board shuffling
 */
class Match3Engine(val level: LevelSpec) {

    val rows: Int = level.rows
    val cols: Int = level.cols

    private val rng = Random(level.seed)
    private var nextCellId = 1L

    var grid: Array<Array<Cell>> = Array(rows) { r ->
        Array(cols) { c -> Cell(nextCellId++, r, c, null) }
    }
        private set

    init {
        initializeBoard()
    }

    private fun randomColor(): CrystalColor =
        CrystalColor.entries[rng.nextInt(level.colorCount)]

    private fun initializeBoard() {
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                grid[r][c] = Cell(
                    id = nextCellId++,
                    row = r,
                    col = c,
                    color = null,
                    obstacle = ObstacleType.NONE,
                    obstacleHp = 0,
                    underLayer = ObstacleType.NONE,
                    underHp = 0
                )
            }
        }

        // Apply layout obstacles
        level.obstaclesLayout.forEach { (r, c, type) ->
            if (inBounds(r, c)) {
                grid[r][c] = grid[r][c].copy(obstacle = type, obstacleHp = type.baseHp)
            }
        }

        // Apply under-layers (moss, glass, sand)
        level.underLayout.forEach { (r, c, type) ->
            if (inBounds(r, c) && grid[r][c].obstacle != ObstacleType.VOID_BLOCK) {
                grid[r][c] = grid[r][c].copy(underLayer = type, underHp = type.baseHp)
            }
        }

        // Apply mirrors
        level.mirrorsLayout.forEach { (r, c, type) ->
            if (inBounds(r, c) && grid[r][c].obstacle == ObstacleType.NONE) {
                grid[r][c] = grid[r][c].copy(obstacle = type, obstacleHp = 0)
            }
        }

        // Apply portals
        level.portals.forEachIndexed { idx, pair ->
            if (inBounds(pair.fromRow, pair.fromCol) && inBounds(pair.toRow, pair.toCol)) {
                grid[pair.fromRow][pair.fromCol] = grid[pair.fromRow][pair.fromCol].copy(portalPairId = idx)
                grid[pair.toRow][pair.toCol] = grid[pair.toRow][pair.toCol].copy(portalPairId = idx)
            }
        }

        // Fill initial crystals without creating pre-existing matches
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val cell = grid[r][c]
                if (!cell.obstacle.blocksMatch) {
                    val forbidden = mutableSetOf<CrystalColor>()
                    if (c >= 2 && grid[r][c - 1].color != null && grid[r][c - 1].color == grid[r][c - 2].color) {
                        forbidden.add(grid[r][c - 1].color!!)
                    }
                    if (r >= 2 && grid[r - 1][c].color != null && grid[r - 1][c].color == grid[r - 2][c].color) {
                        forbidden.add(grid[r - 1][c].color!!)
                    }
                    val candidates = CrystalColor.entries.take(level.colorCount).filterNot { it in forbidden }
                    val chosen = if (candidates.isNotEmpty()) candidates[rng.nextInt(candidates.size)] else randomColor()
                    grid[r][c] = cell.copy(color = chosen)
                }
            }
        }

        // Guarantee a valid opening move
        if (!hasValidMove()) {
            forceGuaranteedOpeningMove()
        }
    }

    private fun forceGuaranteedOpeningMove() {
        // Find a 3-cell horizontal window + 1 neighbor swap that isn't blocked
        val color = CrystalColor.entries[0]
        for (r in 0 until rows) {
            for (c in 0 until cols - 2) {
                if (canSwapCell(r, c) && canSwapCell(r, c + 1) && !grid[r][c + 2].obstacle.blocksMatch) {
                    if (r + 1 < rows && canSwapCell(r + 1, c + 2)) {
                        grid[r][c] = grid[r][c].copy(color = color)
                        grid[r][c + 1] = grid[r][c + 1].copy(color = color)
                        grid[r + 1][c + 2] = grid[r + 1][c + 2].copy(color = color)
                        return
                    }
                }
            }
        }
        // Fallback: unlock and assign safe colors on row 1
        shuffleCrystals()
    }

    fun inBounds(r: Int, c: Int): Boolean = r in 0 until rows && c in 0 until cols

    fun canSwapCell(r: Int, c: Int): Boolean {
        if (!inBounds(r, c)) return false
        val cell = grid[r][c]
        return cell.color != null && !cell.obstacle.blocksSwap
    }

    fun snapshotGrid(): List<List<Cell>> = grid.map { row -> row.toList() }

    /**
     * Checks whether two adjacent cells can form a legal swap (either a match or special combo).
     */
    fun isValidSwap(r1: Int, c1: Int, r2: Int, c2: Int): Boolean {
        if (!inBounds(r1, c1) || !inBounds(r2, c2)) return false
        if (abs(r1 - r2) + abs(c1 - c2) != 1) return false
        if (!canSwapCell(r1, c1) || !canSwapCell(r2, c2)) return false

        val a = grid[r1][c1]
        val b = grid[r2][c2]

        // Special + Special or Rainbow + anything is always valid
        if (a.special != SpecialType.NONE && b.special != SpecialType.NONE) return true
        if (a.special == SpecialType.RAINBOW_CORE || b.special == SpecialType.RAINBOW_CORE) return true
        if (a.special == SpecialType.PRISM_BLAST || b.special == SpecialType.PRISM_BLAST) return true

        swapRaw(r1, c1, r2, c2)
        val hasMatch = findMatchGroups().isNotEmpty()
        swapRaw(r1, c1, r2, c2)
        return hasMatch
    }

    fun findHintMove(): Pair<Pair<Int, Int>, Pair<Int, Int>>? {
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                if (!canSwapCell(r, c)) continue
                if (c + 1 < cols && isValidSwap(r, c, r, c + 1)) {
                    return (r to c) to (r to c + 1)
                }
                if (r + 1 < rows && isValidSwap(r, c, r + 1, c)) {
                    return (r to c) to (r + 1 to c)
                }
            }
        }
        return null
    }

    fun hasValidMove(): Boolean = findHintMove() != null

    /**
     * Executes a player swap between (r1,c1) and (r2,c2), resolves all special combos,
     * beam mirror reflections, portal transfers, gravity shifts, and chain reactions.
     */
    fun trySwap(r1: Int, c1: Int, r2: Int, c2: Int): MoveResult {
        if (!isValidSwap(r1, c1, r2, c2)) return MoveResult(valid = false)

        val aBefore = grid[r1][c1]
        val bBefore = grid[r2][c2]
        swapRaw(r1, c1, r2, c2)

        val clearedByColor = mutableMapOf<CrystalColor, Int>()
        val effects = mutableListOf<MatchEffectEvent>()
        var totalScore = 0
        var totalObstaclesCleared = 0
        var totalSpecialsTriggered = 0
        var totalMirrorsReflected = 0
        var totalPortalsUsed = 0
        var newSpecialsCreated = 0
        var comboLabel: String? = null

        // Check special combination activation first
        val combo = detectSpecialCombo(aBefore.special, bBefore.special)
        if (combo != null) {
            comboLabel = combo.name
            val toClear = mutableSetOf<Pair<Int, Int>>()
            val targetColor = if (aBefore.special == SpecialType.RAINBOW_CORE) bBefore.color else aBefore.color
            val ctx = EffectStats()
            resolveSpecialCombo(combo, r2, c2, targetColor, toClear, effects, ctx)
            totalSpecialsTriggered += 2
            totalMirrorsReflected += ctx.mirrorsReflected
            val step = clearCells(toClear, clearedByColor, effects, ctx)
            totalObstaclesCleared += step.obstaclesCleared
            totalSpecialsTriggered += step.specialsTriggered
            totalMirrorsReflected += step.mirrorsReflected
            totalScore += (step.clearedCount * 65) + 450
            val pUsed = applyGravityAndRefill()
            totalPortalsUsed += pUsed
        }

        // Resolve cascading match-3 waves
        var chainDepth = if (combo != null) 1 else 0
        var guard = 0
        while (guard < 25) {
            guard++
            val groups = findMatchGroups()
            if (groups.isEmpty()) break

            chainDepth++
            val toClear = mutableSetOf<Pair<Int, Int>>()
            val spawns = mutableMapOf<Pair<Int, Int>, Pair<CrystalColor, SpecialType>>()

            groups.forEach { group ->
                val anchor = if ((r2 to c2) in group.cells) (r2 to c2)
                else if ((r1 to c1) in group.cells) (r1 to c1)
                else group.cells.first()

                val spawnSpecial = when {
                    group.cells.size >= 6 -> SpecialType.PRISM_BLAST
                    group.maxLineLen >= 5 -> SpecialType.RAINBOW_CORE
                    group.isCrossOrCorner -> SpecialType.CRYSTAL_BOMB
                    group.maxLineLen == 4 && group.horizontalDominant -> SpecialType.LIGHT_BEAM_H
                    group.maxLineLen == 4 -> SpecialType.LIGHT_BEAM_V
                    else -> SpecialType.NONE
                }

                if (spawnSpecial != SpecialType.NONE && !grid[anchor.first][anchor.second].obstacle.blocksMatch) {
                    spawns[anchor] = group.color to spawnSpecial
                    newSpecialsCreated++
                }
                toClear.addAll(group.cells)
            }

            val ctx = EffectStats()
            val step = clearCells(toClear, clearedByColor, effects, ctx, preserve = spawns.keys)
            totalObstaclesCleared += step.obstaclesCleared
            totalSpecialsTriggered += step.specialsTriggered
            totalMirrorsReflected += ctx.mirrorsReflected + step.mirrorsReflected

            // Place newly forged special crystals
            spawns.forEach { (pos, pair) ->
                val cell = grid[pos.first][pos.second]
                grid[pos.first][pos.second] = cell.copy(
                    color = pair.first,
                    special = pair.second
                )
                effects.add(MatchEffectEvent(pos.first, pos.second, pair.first.primaryHex, isSpecial = true))
            }

            val multiplier = 1.0 + ((chainDepth - 1) * 0.45)
            totalScore += (step.clearedCount * 50 * multiplier).toInt() + (step.obstaclesCleared * 90)
            totalPortalsUsed += applyGravityAndRefill()
        }

        // Prevent deadlock automatically
        var shuffled = false
        if (!hasValidMove()) {
            shuffled = shuffleCrystals()
        }

        return MoveResult(
            valid = true,
            scoreGained = totalScore.coerceAtLeast(60),
            chainDepth = chainDepth.coerceAtLeast(1),
            comboLabel = comboLabel,
            clearedByColor = clearedByColor,
            obstaclesCleared = totalObstaclesCleared,
            specialsTriggered = totalSpecialsTriggered,
            mirrorsReflected = totalMirrorsReflected,
            portalsUsed = totalPortalsUsed,
            effects = effects.take(80),
            shuffled = shuffled,
            newSpecialsCreated = newSpecialsCreated
        )
    }

    /** Activates an in-game booster targeting a cell (or full board for shuffle). */
    fun activateBooster(
        type: com.example.model.BoosterType,
        targetRow: Int,
        targetCol: Int
    ): MoveResult {
        if (type == com.example.model.BoosterType.SHUFFLE) {
            shuffleCrystals()
            return MoveResult(valid = true, shuffled = true)
        }
        if (!inBounds(targetRow, targetCol)) return MoveResult(valid = false)

        val toClear = mutableSetOf<Pair<Int, Int>>()
        val effects = mutableListOf<MatchEffectEvent>()
        val clearedByColor = mutableMapOf<CrystalColor, Int>()
        val ctx = EffectStats()

        when (type) {
            com.example.model.BoosterType.CRYSTAL_BOMB -> {
                for (dr in -1..1) {
                    for (dc in -1..1) {
                        val nr = targetRow + dr
                        val nc = targetCol + dc
                        if (inBounds(nr, nc)) toClear.add(nr to nc)
                    }
                }
                effects.add(MatchEffectEvent(targetRow, targetCol, 0xFFFFB74D, isSpecial = true))
            }
            com.example.model.BoosterType.LIGHT_BEAM -> {
                traceBeamWithMirrors(targetRow, targetCol, horizontal = true, toClear, effects, ctx, 0)
                traceBeamWithMirrors(targetRow, targetCol, horizontal = false, toClear, effects, ctx, 0)
            }
            com.example.model.BoosterType.RAINBOW_CORE -> {
                val color = grid[targetRow][targetCol].color ?: CrystalColor.entries[0]
                for (r in 0 until rows) {
                    for (c in 0 until cols) {
                        if (grid[r][c].color == color) toClear.add(r to c)
                    }
                }
                effects.add(MatchEffectEvent(targetRow, targetCol, color.primaryHex, isSpecial = true))
            }
            else -> return MoveResult(valid = false)
        }

        val step = clearCells(toClear, clearedByColor, effects, ctx)
        val portalsUsed = applyGravityAndRefill()
        var totalScore = step.clearedCount * 65 + step.obstaclesCleared * 90 + 200
        var totalObs = step.obstaclesCleared
        var totalSpec = step.specialsTriggered + 1
        var chain = 1
        var guard = 0
        while (guard < 15) {
            guard++
            val groups = findMatchGroups()
            if (groups.isEmpty()) break
            chain++
            val nextClear = mutableSetOf<Pair<Int, Int>>()
            groups.forEach { nextClear.addAll(it.cells) }
            val cascade = clearCells(nextClear, clearedByColor, effects, ctx)
            totalScore += (cascade.clearedCount * 50 * (1.0 + chain * 0.25)).toInt()
            totalObs += cascade.obstaclesCleared
            totalSpec += cascade.specialsTriggered
            applyGravityAndRefill()
        }
        if (!hasValidMove()) shuffleCrystals()

        return MoveResult(
            valid = true,
            scoreGained = totalScore,
            chainDepth = chain,
            clearedByColor = clearedByColor,
            obstaclesCleared = totalObs,
            specialsTriggered = totalSpec,
            mirrorsReflected = ctx.mirrorsReflected,
            portalsUsed = portalsUsed,
            effects = effects.take(80)
        )
    }

    fun shuffleCrystals(): Boolean {
        val positions = mutableListOf<Pair<Int, Int>>()
        val colors = mutableListOf<CrystalColor>()
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val cell = grid[r][c]
                if (cell.color != null && !cell.obstacle.blocksSwap && cell.special == SpecialType.NONE) {
                    positions.add(r to c)
                    colors.add(cell.color)
                }
            }
        }
        if (positions.size < 4) return false

        repeat(10) {
            colors.shuffle(rng)
            positions.forEachIndexed { idx, (r, c) ->
                grid[r][c] = grid[r][c].copy(color = colors[idx])
            }
            if (hasValidMove()) return true
        }
        // Guaranteed move injection
        val pick = CrystalColor.entries[0]
        if (positions.size >= 3) {
            val (r, c) = positions[0]
            if (inBounds(r, c)) grid[r][c] = grid[r][c].copy(color = pick)
            if (inBounds(r, c + 1) && canSwapCell(r, c + 1)) grid[r][c + 1] = grid[r][c + 1].copy(color = pick)
            if (inBounds(r + 1, c + 2) && canSwapCell(r + 1, c + 2)) grid[r + 1][c + 2] = grid[r + 1][c + 2].copy(color = pick)
        }
        return true
    }

    private fun detectSpecialCombo(a: SpecialType, b: SpecialType): SpecialComboType? {
        if (a == SpecialType.NONE && b == SpecialType.NONE) return null
        val pair = setOf(a, b)
        return when {
            a == SpecialType.RAINBOW_CORE && b == SpecialType.RAINBOW_CORE -> SpecialComboType.RAINBOW_PLUS_RAINBOW_AURORA_FINALE
            a == SpecialType.PRISM_BLAST && b == SpecialType.PRISM_BLAST -> SpecialComboType.PRISM_PLUS_PRISM_BOARD_CLEAR
            pair == setOf(SpecialType.RAINBOW_CORE, SpecialType.PRISM_BLAST) -> SpecialComboType.RAINBOW_PLUS_PRISM_SPECTRUM_STORM
            pair == setOf(SpecialType.RAINBOW_CORE, SpecialType.CRYSTAL_BOMB) -> SpecialComboType.RAINBOW_PLUS_BOMB_ALL_BOMBS
            SpecialType.RAINBOW_CORE in pair && (SpecialType.LIGHT_BEAM_H in pair || SpecialType.LIGHT_BEAM_V in pair) ->
                SpecialComboType.RAINBOW_PLUS_BEAM_ALL_BEAMS
            pair == setOf(SpecialType.RAINBOW_CORE, SpecialType.NONE) -> SpecialComboType.RAINBOW_PLUS_NORMAL_COLOR_SWEEP
            pair == setOf(SpecialType.PRISM_BLAST, SpecialType.CRYSTAL_BOMB) -> SpecialComboType.PRISM_PLUS_BOMB_NOVA_WAVE
            SpecialType.PRISM_BLAST in pair && (SpecialType.LIGHT_BEAM_H in pair || SpecialType.LIGHT_BEAM_V in pair) ->
                SpecialComboType.PRISM_PLUS_BEAM_STARBURST
            a == SpecialType.CRYSTAL_BOMB && b == SpecialType.CRYSTAL_BOMB -> SpecialComboType.BOMB_PLUS_BOMB_SUPERNOVA
            SpecialType.CRYSTAL_BOMB in pair && (SpecialType.LIGHT_BEAM_H in pair || SpecialType.LIGHT_BEAM_V in pair) ->
                SpecialComboType.LIGHT_BEAM_PLUS_BOMB_MEGA_CROSS
            a == SpecialType.LIGHT_BEAM_H && b == SpecialType.LIGHT_BEAM_H -> SpecialComboType.LIGHT_BEAM_H_PLUS_LIGHT_BEAM_H_TRIPLE
            a == SpecialType.LIGHT_BEAM_V && b == SpecialType.LIGHT_BEAM_V -> SpecialComboType.LIGHT_BEAM_V_PLUS_LIGHT_BEAM_V_TRIPLE
            (a == SpecialType.LIGHT_BEAM_H || a == SpecialType.LIGHT_BEAM_V) &&
                (b == SpecialType.LIGHT_BEAM_H || b == SpecialType.LIGHT_BEAM_V) ->
                SpecialComboType.LIGHT_BEAM_PLUS_LIGHT_BEAM_CROSS
            else -> null
        }
    }

    private fun resolveSpecialCombo(
        combo: SpecialComboType,
        centerR: Int,
        centerC: Int,
        targetColor: CrystalColor?,
        outClear: MutableSet<Pair<Int, Int>>,
        effects: MutableList<MatchEffectEvent>,
        ctx: EffectStats
    ) {
        when (combo) {
            SpecialComboType.RAINBOW_PLUS_RAINBOW_AURORA_FINALE,
            SpecialComboType.PRISM_PLUS_PRISM_BOARD_CLEAR -> {
                for (r in 0 until rows) for (c in 0 until cols) outClear.add(r to c)
                effects.add(MatchEffectEvent(centerR, centerC, 0xFFFFD659, isSpecial = true, beamHorizontal = true, beamVertical = true))
            }
            SpecialComboType.RAINBOW_PLUS_PRISM_SPECTRUM_STORM -> {
                val c1 = targetColor ?: CrystalColor.TURQUOISE
                val c2 = CrystalColor.entries[(c1.index + 1) % level.colorCount]
                for (r in 0 until rows) for (c in 0 until cols) {
                    if (grid[r][c].color == c1 || grid[r][c].color == c2 || abs(r - centerR) <= 1 || abs(c - centerC) <= 1) {
                        outClear.add(r to c)
                    }
                }
            }
            SpecialComboType.RAINBOW_PLUS_BOMB_ALL_BOMBS -> {
                val color = targetColor ?: CrystalColor.TURQUOISE
                for (r in 0 until rows) for (c in 0 until cols) {
                    if (grid[r][c].color == color) {
                        for (dr in -1..1) for (dc in -1..1) {
                            if (inBounds(r + dr, c + dc)) outClear.add((r + dr) to (c + dc))
                        }
                    }
                }
            }
            SpecialComboType.RAINBOW_PLUS_BEAM_ALL_BEAMS -> {
                val color = targetColor ?: CrystalColor.TURQUOISE
                for (r in 0 until rows) for (c in 0 until cols) {
                    if (grid[r][c].color == color) {
                        traceBeamWithMirrors(r, c, horizontal = (r + c) % 2 == 0, outClear, effects, ctx, 0)
                    }
                }
            }
            SpecialComboType.RAINBOW_PLUS_NORMAL_COLOR_SWEEP -> {
                val color = targetColor ?: CrystalColor.TURQUOISE
                for (r in 0 until rows) for (c in 0 until cols) {
                    if (grid[r][c].color == color) outClear.add(r to c)
                }
                effects.add(MatchEffectEvent(centerR, centerC, color.primaryHex, isSpecial = true))
            }
            SpecialComboType.BOMB_PLUS_BOMB_SUPERNOVA -> {
                for (dr in -2..2) for (dc in -2..2) {
                    if (inBounds(centerR + dr, centerC + dc)) outClear.add((centerR + dr) to (centerC + dc))
                }
                effects.add(MatchEffectEvent(centerR, centerC, 0xFFFF6B7A, isSpecial = true))
            }
            SpecialComboType.LIGHT_BEAM_PLUS_BOMB_MEGA_CROSS -> {
                for (d in -1..1) {
                    if (inBounds(centerR + d, centerC)) traceBeamWithMirrors(centerR + d, centerC, true, outClear, effects, ctx, 0)
                    if (inBounds(centerR, centerC + d)) traceBeamWithMirrors(centerR, centerC + d, false, outClear, effects, ctx, 0)
                }
            }
            SpecialComboType.LIGHT_BEAM_H_PLUS_LIGHT_BEAM_H_TRIPLE -> {
                for (d in -1..1) if (inBounds(centerR + d, centerC)) {
                    traceBeamWithMirrors(centerR + d, centerC, true, outClear, effects, ctx, 0)
                }
            }
            SpecialComboType.LIGHT_BEAM_V_PLUS_LIGHT_BEAM_V_TRIPLE -> {
                for (d in -1..1) if (inBounds(centerR, centerC + d)) {
                    traceBeamWithMirrors(centerR, centerC + d, false, outClear, effects, ctx, 0)
                }
            }
            SpecialComboType.PRISM_PLUS_BEAM_STARBURST,
            SpecialComboType.PRISM_PLUS_BOMB_NOVA_WAVE,
            SpecialComboType.LIGHT_BEAM_PLUS_LIGHT_BEAM_CROSS -> {
                traceBeamWithMirrors(centerR, centerC, true, outClear, effects, ctx, 0)
                traceBeamWithMirrors(centerR, centerC, false, outClear, effects, ctx, 0)
                for (k in -rows..rows) {
                    if (inBounds(centerR + k, centerC + k)) outClear.add((centerR + k) to (centerC + k))
                    if (inBounds(centerR + k, centerC - k)) outClear.add((centerR + k) to (centerC - k))
                }
            }
            else -> {
                outClear.add(centerR to centerC)
            }
        }
    }

    private fun traceBeamWithMirrors(
        startR: Int,
        startC: Int,
        horizontal: Boolean,
        outClear: MutableSet<Pair<Int, Int>>,
        effects: MutableList<MatchEffectEvent>,
        ctx: EffectStats,
        depth: Int
    ) {
        if (depth > 3) return
        effects.add(MatchEffectEvent(startR, startC, 0xFF1ED6C4, isSpecial = true, beamHorizontal = horizontal, beamVertical = !horizontal))

        if (horizontal) {
            for (c in 0 until cols) {
                outClear.add(startR to c)
                val obs = grid[startR][c].obstacle
                if (obs == ObstacleType.MIRROR_SLASH || obs == ObstacleType.MIRROR_BACKSLASH) {
                    ctx.mirrorsReflected++
                    traceBeamWithMirrors(startR, c, horizontal = false, outClear, effects, ctx, depth + 1)
                }
            }
        } else {
            for (r in 0 until rows) {
                outClear.add(r to startC)
                val obs = grid[r][startC].obstacle
                if (obs == ObstacleType.MIRROR_SLASH || obs == ObstacleType.MIRROR_BACKSLASH) {
                    ctx.mirrorsReflected++
                    traceBeamWithMirrors(r, startC, horizontal = true, outClear, effects, ctx, depth + 1)
                }
            }
        }
    }

    private data class MatchGroup(
        val color: CrystalColor,
        val cells: Set<Pair<Int, Int>>,
        val maxLineLen: Int,
        val horizontalDominant: Boolean,
        val isCrossOrCorner: Boolean
    )

    private fun findMatchGroups(): List<MatchGroup> {
        val runs = mutableListOf<Triple<CrystalColor, List<Pair<Int, Int>>, Boolean>>()

        // Horizontal runs
        for (r in 0 until rows) {
            var c = 0
            while (c < cols) {
                val color = if (!grid[r][c].obstacle.blocksMatch) grid[r][c].color else null
                if (color == null) {
                    c++
                    continue
                }
                var end = c + 1
                while (end < cols && !grid[r][end].obstacle.blocksMatch && grid[r][end].color == color) {
                    end++
                }
                if (end - c >= 3) {
                    runs.add(Triple(color, (c until end).map { r to it }, true))
                }
                c = end
            }
        }

        // Vertical runs
        for (c in 0 until cols) {
            var r = 0
            while (r < rows) {
                val color = if (!grid[r][c].obstacle.blocksMatch) grid[r][c].color else null
                if (color == null) {
                    r++
                    continue
                }
                var end = r + 1
                while (end < rows && !grid[end][c].obstacle.blocksMatch && grid[end][c].color == color) {
                    end++
                }
                if (end - r >= 3) {
                    runs.add(Triple(color, (r until end).map { it to c }, false))
                }
                r = end
            }
        }

        if (runs.isEmpty()) return emptyList()

        // Merge intersecting same-color runs
        val visited = BooleanArray(runs.size)
        val result = mutableListOf<MatchGroup>()

        for (i in runs.indices) {
            if (visited[i]) continue
            visited[i] = true
            val color = runs[i].first
            val combined = runs[i].second.toMutableSet()
            var maxLen = runs[i].second.size
            var hCount = if (runs[i].third) 1 else 0
            var vCount = if (!runs[i].third) 1 else 0

            val queue = ArrayDeque<Int>()
            queue.add(i)
            while (queue.isNotEmpty()) {
                val cur = queue.removeFirst()
                val curCells = runs[cur].second.toSet()
                for (j in runs.indices) {
                    if (visited[j] || runs[j].first != color) continue
                    if (runs[j].second.any { it in curCells }) {
                        visited[j] = true
                        combined.addAll(runs[j].second)
                        if (runs[j].second.size > maxLen) maxLen = runs[j].second.size
                        if (runs[j].third) hCount++ else vCount++
                        queue.add(j)
                    }
                }
            }

            result.add(
                MatchGroup(
                    color = color,
                    cells = combined,
                    maxLineLen = maxLen,
                    horizontalDominant = hCount >= vCount,
                    isCrossOrCorner = hCount > 0 && vCount > 0
                )
            )
        }
        return result
    }

    private data class ClearStepResult(
        val clearedCount: Int,
        val obstaclesCleared: Int,
        val specialsTriggered: Int,
        val mirrorsReflected: Int
    )

    private class EffectStats(var mirrorsReflected: Int = 0)

    private fun clearCells(
        initialTargets: Set<Pair<Int, Int>>,
        clearedByColor: MutableMap<CrystalColor, Int>,
        effects: MutableList<MatchEffectEvent>,
        ctx: EffectStats,
        preserve: Set<Pair<Int, Int>> = emptySet()
    ): ClearStepResult {
        val queue = ArrayDeque<Pair<Int, Int>>()
        val expanded = mutableSetOf<Pair<Int, Int>>()
        initialTargets.forEach {
            if (inBounds(it.first, it.second) && expanded.add(it)) queue.add(it)
        }

        var specialsTriggered = 0
        // Chain-detonate any special crystals inside blast radius
        while (queue.isNotEmpty()) {
            val (r, c) = queue.removeFirst()
            val cell = grid[r][c]
            if (cell.special != SpecialType.NONE) {
                specialsTriggered++
                val secondary = mutableSetOf<Pair<Int, Int>>()
                when (cell.special) {
                    SpecialType.LIGHT_BEAM_H -> traceBeamWithMirrors(r, c, true, secondary, effects, ctx, 0)
                    SpecialType.LIGHT_BEAM_V -> traceBeamWithMirrors(r, c, false, secondary, effects, ctx, 0)
                    SpecialType.CRYSTAL_BOMB -> {
                        for (dr in -1..1) for (dc in -1..1) {
                            if (inBounds(r + dr, c + dc)) secondary.add((r + dr) to (c + dc))
                        }
                        effects.add(MatchEffectEvent(r, c, 0xFFFFB74D, isSpecial = true))
                    }
                    SpecialType.PRISM_BLAST -> {
                        traceBeamWithMirrors(r, c, true, secondary, effects, ctx, 0)
                        traceBeamWithMirrors(r, c, false, secondary, effects, ctx, 0)
                        for (dr in -1..1) for (dc in -1..1) {
                            if (inBounds(r + dr, c + dc)) secondary.add((r + dr) to (c + dc))
                        }
                    }
                    SpecialType.RAINBOW_CORE -> {
                        val color = cell.color ?: CrystalColor.entries[rng.nextInt(level.colorCount)]
                        for (rr in 0 until rows) for (cc in 0 until cols) {
                            if (grid[rr][cc].color == color) secondary.add(rr to cc)
                        }
                    }
                    SpecialType.NONE -> Unit
                }
                secondary.forEach { p ->
                    if (expanded.add(p)) queue.add(p)
                }
            }
        }

        var clearedCount = 0
        var obstaclesCleared = 0
        val adjacentHits = mutableSetOf<Pair<Int, Int>>()

        expanded.forEach { (r, c) ->
            val cell = grid[r][c]
            if (cell.obstacle == ObstacleType.VOID_BLOCK ||
                cell.obstacle == ObstacleType.MIRROR_SLASH ||
                cell.obstacle == ObstacleType.MIRROR_BACKSLASH
            ) {
                return@forEach
            }

            // Record adjacent positions for adjacent-clearable blockers
            listOf(r - 1 to c, r + 1 to c, r to c - 1, r to c + 1).forEach {
                if (inBounds(it.first, it.second)) adjacentHits.add(it)
            }

            // Damage obstacle covering this cell
            if (cell.obstacle != ObstacleType.NONE && cell.obstacleHp > 0) {
                val newHp = cell.obstacleHp - 1
                if (newHp <= 0) {
                    obstaclesCleared++
                    grid[r][c] = grid[r][c].copy(obstacle = ObstacleType.NONE, obstacleHp = 0)
                } else {
                    grid[r][c] = grid[r][c].copy(obstacleHp = newHp)
                }
            }

            // Damage under-layer (glass, moss, sand)
            if (cell.underLayer != ObstacleType.NONE && cell.underHp > 0) {
                val newUnderHp = cell.underHp - 1
                if (newUnderHp <= 0) {
                    obstaclesCleared++
                    grid[r][c] = grid[r][c].copy(underLayer = ObstacleType.NONE, underHp = 0)
                } else {
                    grid[r][c] = grid[r][c].copy(underHp = newUnderHp)
                }
            }

            if ((r to c) !in preserve && cell.color != null) {
                clearedByColor[cell.color] = (clearedByColor[cell.color] ?: 0) + 1
                effects.add(MatchEffectEvent(r, c, cell.color.primaryHex))
                grid[r][c] = grid[r][c].copy(color = null, special = SpecialType.NONE)
                clearedCount++
            }
        }

        // Adjacent obstacle damage (stone seal, crate, frost, ember, coral, totem, etc.)
        adjacentHits.forEach { (r, c) ->
            if ((r to c) in expanded) return@forEach
            val cell = grid[r][c]
            if (cell.obstacle != ObstacleType.NONE && cell.obstacle.clearsByAdjacent && cell.obstacleHp > 0) {
                val newHp = cell.obstacleHp - 1
                if (newHp <= 0) {
                    obstaclesCleared++
                    grid[r][c] = cell.copy(obstacle = ObstacleType.NONE, obstacleHp = 0)
                } else {
                    grid[r][c] = cell.copy(obstacleHp = newHp)
                }
            }
        }

        return ClearStepResult(clearedCount, obstaclesCleared, specialsTriggered, ctx.mirrorsReflected)
    }

    /**
     * Shifts crystals according to the level's GravityDir and teleports through Moving Portals.
     */
    private fun applyGravityAndRefill(): Int {
        var portalsUsed = 0

        fun isMoveable(cell: Cell): Boolean =
            cell.color != null && !cell.obstacle.blocksMatch

        fun canReceive(cell: Cell): Boolean =
            cell.color == null && !cell.obstacle.blocksMatch

        when (level.gravityDir) {
            GravityDir.DOWN -> {
                for (c in 0 until cols) {
                    var write = rows - 1
                    for (r in rows - 1 downTo 0) {
                        while (write >= 0 && grid[write][c].obstacle.blocksMatch) write--
                        if (r > write) continue
                        if (isMoveable(grid[r][c])) {
                            if (write != r && canReceive(grid[write][c])) {
                                moveCrystal(r, c, write, c)
                                write--
                            } else {
                                write = r - 1
                            }
                        }
                    }
                    for (r in rows - 1 downTo 0) {
                        if (canReceive(grid[r][c])) {
                            grid[r][c] = grid[r][c].copy(id = nextCellId++, color = randomColor(), special = SpecialType.NONE)
                        }
                    }
                }
            }
            GravityDir.UP -> {
                for (c in 0 until cols) {
                    var write = 0
                    for (r in 0 until rows) {
                        while (write < rows && grid[write][c].obstacle.blocksMatch) write++
                        if (r < write) continue
                        if (isMoveable(grid[r][c])) {
                            if (write != r && canReceive(grid[write][c])) {
                                moveCrystal(r, c, write, c)
                                write++
                            } else {
                                write = r + 1
                            }
                        }
                    }
                    for (r in 0 until rows) {
                        if (canReceive(grid[r][c])) {
                            grid[r][c] = grid[r][c].copy(id = nextCellId++, color = randomColor(), special = SpecialType.NONE)
                        }
                    }
                }
            }
            GravityDir.LEFT -> {
                for (r in 0 until rows) {
                    var write = 0
                    for (c in 0 until cols) {
                        while (write < cols && grid[r][write].obstacle.blocksMatch) write++
                        if (c < write) continue
                        if (isMoveable(grid[r][c])) {
                            if (write != c && canReceive(grid[r][write])) {
                                moveCrystal(r, c, r, write)
                                write++
                            } else {
                                write = c + 1
                            }
                        }
                    }
                    for (c in 0 until cols) {
                        if (canReceive(grid[r][c])) {
                            grid[r][c] = grid[r][c].copy(id = nextCellId++, color = randomColor(), special = SpecialType.NONE)
                        }
                    }
                }
            }
            GravityDir.RIGHT -> {
                for (r in 0 until rows) {
                    var write = cols - 1
                    for (c in cols - 1 downTo 0) {
                        while (write >= 0 && grid[r][write].obstacle.blocksMatch) write--
                        if (c > write) continue
                        if (isMoveable(grid[r][c])) {
                            if (write != c && canReceive(grid[r][write])) {
                                moveCrystal(r, c, r, write)
                                write--
                            } else {
                                write = c - 1
                            }
                        }
                    }
                    for (c in cols - 1 downTo 0) {
                        if (canReceive(grid[r][c])) {
                            grid[r][c] = grid[r][c].copy(id = nextCellId++, color = randomColor(), special = SpecialType.NONE)
                        }
                    }
                }
            }
        }

        // Portal swap pass: gently exchanges crystal energy between linked portals
        level.portals.forEach { pair ->
            val from = grid[pair.fromRow][pair.fromCol]
            val to = grid[pair.toRow][pair.toCol]
            if (isMoveable(from) && isMoveable(to) && from.color != to.color) {
                if (rng.nextInt(3) == 0) {
                    swapRaw(pair.fromRow, pair.fromCol, pair.toRow, pair.toCol)
                    portalsUsed++
                }
            }
        }

        return portalsUsed
    }

    private fun moveCrystal(fromR: Int, fromC: Int, toR: Int, toC: Int) {
        val src = grid[fromR][fromC]
        val dst = grid[toR][toC]
        grid[toR][toC] = dst.copy(id = src.id, color = src.color, special = src.special)
        grid[fromR][fromC] = src.copy(id = nextCellId++, color = null, special = SpecialType.NONE)
    }

    private fun swapRaw(r1: Int, c1: Int, r2: Int, c2: Int) {
        val a = grid[r1][c1]
        val b = grid[r2][c2]
        grid[r1][c1] = a.copy(id = b.id, color = b.color, special = b.special)
        grid[r2][c2] = b.copy(id = a.id, color = a.color, special = a.special)
    }
}
