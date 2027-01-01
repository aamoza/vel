package com.example.engine

import com.example.model.GoalKind
import com.example.model.LevelSpec
import com.example.model.ObstacleType

data class LevelValidationReport(
    val levelId: Int,
    val valid: Boolean,
    val issues: List<String>
)

data class FullValidationSummary(
    val totalChecked: Int,
    val passed: Int,
    val failed: Int,
    val uniqueSignatures: Int,
    val firstFailure: LevelValidationReport?
)

/**
 * Validates every level in the 1000-level catalog for structural soundness,
 * fair limits, obstacle bounds, clearable goal reachability, and opening valid moves.
 */
object LevelValidator {

    fun validateLevel(spec: LevelSpec): LevelValidationReport {
        val issues = mutableListOf<String>()

        if (spec.id !in 1..LevelCatalog.TOTAL_LEVELS) issues.add("Invalid id ${spec.id}")
        if (spec.realmId !in 1..LevelCatalog.TOTAL_REALMS) issues.add("Invalid realmId ${spec.realmId}")
        if (spec.rows < 6 || spec.cols < 6) issues.add("Board too small: ${spec.rows}x${spec.cols}")
        if (spec.colorCount !in 4..6) issues.add("Invalid colorCount ${spec.colorCount}")
        if (spec.moveLimit < 12) issues.add("Move limit too tight: ${spec.moveLimit}")
        if (spec.timeLimitSeconds < 45) issues.add("Time limit too tight: ${spec.timeLimitSeconds}")
        if (spec.goals.isEmpty()) issues.add("Missing goals")
        if (spec.starThresholds.first >= spec.starThresholds.second ||
            spec.starThresholds.second >= spec.starThresholds.third
        ) {
            issues.add("Non-monotonic star thresholds")
        }

        // Bounds check
        spec.obstaclesLayout.forEach { (r, c, _) ->
            if (r !in 0 until spec.rows || c !in 0 until spec.cols) {
                issues.add("Obstacle out of bounds: ($r,$c)")
            }
        }
        spec.underLayout.forEach { (r, c, _) ->
            if (r !in 0 until spec.rows || c !in 0 until spec.cols) {
                issues.add("Under-layer out of bounds: ($r,$c)")
            }
        }
        spec.mirrorsLayout.forEach { (r, c, _) ->
            if (r !in 0 until spec.rows || c !in 0 until spec.cols) {
                issues.add("Mirror out of bounds: ($r,$c)")
            }
        }

        // Goal reachability
        val clearableCount = spec.obstaclesLayout.count { it.third != ObstacleType.VOID_BLOCK } +
            spec.underLayout.size
        spec.goals.forEach { goal ->
            if (goal.targetAmount <= 0) issues.add("Non-positive goal target")
            if (goal.kind == GoalKind.CLEAR_OBSTACLES && goal.targetAmount > clearableCount) {
                issues.add("Unreachable obstacle goal: ${goal.targetAmount} > $clearableCount")
            }
        }

        // Verify playable cell ratio & guaranteed opening legal move
        val voidCount = spec.obstaclesLayout.count { it.third == ObstacleType.VOID_BLOCK }
        val playableCells = (spec.rows * spec.cols) - voidCount
        if (playableCells < 30) {
            issues.add("Too few playable cells: $playableCells")
        }

        val engine = Match3Engine(spec)
        if (!engine.hasValidMove()) {
            issues.add("No valid opening move")
        }

        return LevelValidationReport(spec.id, issues.isEmpty(), issues)
    }

    fun validateAll(): FullValidationSummary {
        var passed = 0
        var failed = 0
        var firstFail: LevelValidationReport? = null
        val signatures = HashSet<String>(LevelCatalog.TOTAL_LEVELS)

        for (id in 1..LevelCatalog.TOTAL_LEVELS) {
            val spec = LevelCatalog.getLevel(id)
            signatures.add("${spec.rows}x${spec.cols}|${spec.seed}|${spec.tier}|${spec.goals}")
            val report = validateLevel(spec)
            if (report.valid) {
                passed++
            } else {
                failed++
                if (firstFail == null) firstFail = report
            }
        }

        return FullValidationSummary(
            totalChecked = LevelCatalog.TOTAL_LEVELS,
            passed = passed,
            failed = failed,
            uniqueSignatures = signatures.size,
            firstFailure = firstFail
        )
    }
}
