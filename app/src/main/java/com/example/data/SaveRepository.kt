package com.example.data

import com.example.model.AppLanguage
import com.example.model.BoosterInventory
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest

/**
 * Atomic, corruption-resistant local JSON storage with .bak backup and SHA-256 integrity checksum.
 * Works purely offline using app internal filesDir (no external storage permissions needed).
 */
class SaveRepository(private val baseDir: File) {

    private val primaryFile = File(baseDir, "velqora_save.json")
    private val backupFile = File(baseDir, "velqora_save.bak")
    private val tempFile = File(baseDir, "velqora_save.tmp")

    @Volatile
    var recoveredFromBackup: Boolean = false
        private set

    fun load(): SaveData {
        baseDir.mkdirs()
        recoveredFromBackup = false

        readVerified(primaryFile)?.let { return normalizeDay(it) }
        readVerified(backupFile)?.let {
            recoveredFromBackup = true
            save(it)
            return normalizeDay(it)
        }
        return normalizeDay(SaveData())
    }

    fun save(data: SaveData) {
        baseDir.mkdirs()
        val sanitized = data.copy(
            gems = data.gems.coerceAtLeast(0),
            unlockedLevel = data.unlockedLevel.coerceIn(1, 1000)
        )
        val payload = encodePayload(sanitized).toString()
        val envelope = JSONObject().apply {
            put("checksum", sha256(payload))
            put("payload", payload)
        }.toString()

        try {
            tempFile.writeText(envelope, Charsets.UTF_8)
            if (primaryFile.exists() && readVerified(primaryFile) != null) {
                primaryFile.copyTo(backupFile, overwrite = true)
            }
            if (!tempFile.renameTo(primaryFile)) {
                tempFile.copyTo(primaryFile, overwrite = true)
                tempFile.delete()
            }
        } catch (_: Throwable) {
            runCatching { tempFile.delete() }
        }
    }

    fun reset(): SaveData {
        runCatching { primaryFile.delete() }
        runCatching { backupFile.delete() }
        runCatching { tempFile.delete() }
        val fresh = normalizeDay(SaveData())
        save(fresh)
        return fresh
    }

    private fun normalizeDay(data: SaveData): SaveData {
        val today = currentEpochDay()
        return if (data.questDayKey != today) {
            data.copy(
                questDayKey = today,
                questWins = 0,
                questCrystals = 0,
                questSpecials = 0,
                questStars = 0,
                claimedQuestIds = emptySet()
            )
        } else {
            data
        }
    }

    fun currentEpochDay(): Long = System.currentTimeMillis() / 86_400_000L

    private fun readVerified(file: File): SaveData? {
        if (!file.exists()) return null
        return runCatching {
            val raw = file.readText(Charsets.UTF_8)
            val env = JSONObject(raw)
            val expectedHash = env.getString("checksum")
            val payload = env.getString("payload")
            if (sha256(payload) != expectedHash) return null
            decodePayload(JSONObject(payload))
        }.getOrNull()
    }

    private fun encodePayload(d: SaveData): JSONObject = JSONObject().apply {
        put("version", d.version)
        put("gems", d.gems.coerceAtLeast(0))
        put("unlockedLevel", d.unlockedLevel.coerceIn(1, 1000))
        put("starsByLevel", JSONObject().apply {
            d.starsByLevel.forEach { (k, v) -> put(k.toString(), v.coerceIn(0, 3)) }
        })
        put("bestScoreByLevel", JSONObject().apply {
            d.bestScoreByLevel.forEach { (k, v) -> put(k.toString(), v.coerceAtLeast(0)) }
        })
        put("boosters", JSONObject().apply {
            put("extraMoves", d.boosters.extraMoves.coerceAtLeast(0))
            put("crystalBomb", d.boosters.crystalBomb.coerceAtLeast(0))
            put("lightBeam", d.boosters.lightBeam.coerceAtLeast(0))
            put("rainbowCore", d.boosters.rainbowCore.coerceAtLeast(0))
            put("shuffle", d.boosters.shuffle.coerceAtLeast(0))
        })
        put("language", d.language.code)
        put("musicEnabled", d.musicEnabled)
        put("sfxEnabled", d.sfxEnabled)
        put("adsRemoved", d.adsRemoved)
        put("tutorialSeen", d.tutorialSeen)
        put("totalCombos", d.totalCombos)
        put("bossesDefeated", d.bossesDefeated)
        put("dailyStreak", d.dailyStreak)
        put("lastDailyClaimDay", d.lastDailyClaimDay)
        put("questDayKey", d.questDayKey)
        put("questWins", d.questWins)
        put("questCrystals", d.questCrystals)
        put("questSpecials", d.questSpecials)
        put("questStars", d.questStars)
        put("claimedQuestIds", JSONArray(d.claimedQuestIds.toList()))
        put("claimedAchievementIds", JSONArray(d.claimedAchievementIds.toList()))
        put("claimedRealmBonusIds", JSONArray(d.claimedRealmBonusIds.toList()))
        put("verifiedSkus", JSONArray(d.verifiedSkus.toList()))
    }

    private fun decodePayload(o: JSONObject): SaveData {
        val starsMap = mutableMapOf<Int, Int>()
        o.optJSONObject("starsByLevel")?.let { obj ->
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                k.toIntOrNull()?.let { starsMap[it] = obj.optInt(k, 0).coerceIn(0, 3) }
            }
        }
        val bestMap = mutableMapOf<Int, Int>()
        o.optJSONObject("bestScoreByLevel")?.let { obj ->
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                k.toIntOrNull()?.let { bestMap[it] = obj.optInt(k, 0).coerceAtLeast(0) }
            }
        }
        val b = o.optJSONObject("boosters")
        val boosters = BoosterInventory(
            extraMoves = (b?.optInt("extraMoves", 3) ?: 3).coerceAtLeast(0),
            crystalBomb = (b?.optInt("crystalBomb", 2) ?: 2).coerceAtLeast(0),
            lightBeam = (b?.optInt("lightBeam", 2) ?: 2).coerceAtLeast(0),
            rainbowCore = (b?.optInt("rainbowCore", 1) ?: 1).coerceAtLeast(0),
            shuffle = (b?.optInt("shuffle", 3) ?: 3).coerceAtLeast(0)
        )
        val langCode = o.optString("language", AppLanguage.FA.code)
        return SaveData(
            version = o.optInt("version", 1),
            gems = o.optInt("gems", 120).coerceAtLeast(0),
            unlockedLevel = o.optInt("unlockedLevel", 1).coerceIn(1, 1000),
            starsByLevel = starsMap,
            bestScoreByLevel = bestMap,
            boosters = boosters,
            language = if (langCode == AppLanguage.EN.code) AppLanguage.EN else AppLanguage.FA,
            musicEnabled = o.optBoolean("musicEnabled", true),
            sfxEnabled = o.optBoolean("sfxEnabled", true),
            adsRemoved = o.optBoolean("adsRemoved", false),
            tutorialSeen = o.optBoolean("tutorialSeen", false),
            totalCombos = o.optInt("totalCombos", 0).coerceAtLeast(0),
            bossesDefeated = o.optInt("bossesDefeated", 0).coerceAtLeast(0),
            dailyStreak = o.optInt("dailyStreak", 0).coerceAtLeast(0),
            lastDailyClaimDay = o.optLong("lastDailyClaimDay", 0L),
            questDayKey = o.optLong("questDayKey", 0L),
            questWins = o.optInt("questWins", 0).coerceAtLeast(0),
            questCrystals = o.optInt("questCrystals", 0).coerceAtLeast(0),
            questSpecials = o.optInt("questSpecials", 0).coerceAtLeast(0),
            questStars = o.optInt("questStars", 0).coerceAtLeast(0),
            claimedQuestIds = readStringSet(o.optJSONArray("claimedQuestIds")),
            claimedAchievementIds = readStringSet(o.optJSONArray("claimedAchievementIds")),
            claimedRealmBonusIds = readIntSet(o.optJSONArray("claimedRealmBonusIds")),
            verifiedSkus = readStringSet(o.optJSONArray("verifiedSkus"))
        )
    }

    private fun readStringSet(arr: JSONArray?): Set<String> {
        if (arr == null) return emptySet()
        val set = mutableSetOf<String>()
        for (i in 0 until arr.length()) set.add(arr.optString(i))
        return set
    }

    private fun readIntSet(arr: JSONArray?): Set<Int> {
        if (arr == null) return emptySet()
        val set = mutableSetOf<Int>()
        for (i in 0 until arr.length()) set.add(arr.optInt(i))
        return set
    }

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
