package com.example

import com.example.data.SaveData
import com.example.data.SaveRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import kotlin.io.path.createTempDirectory

@RunWith(RobolectricTestRunner::class)
class VelqoraSaveRobolectricTest {

    @Test
    fun saveRepositoryRecoversFromBackupAndClampsNegativeGems() {
        val dir = createTempDirectory("velqora_save_test").toFile()
        try {
            val repo = SaveRepository(dir)
            val firstSave = SaveData(gems = 450, unlockedLevel = 37)
            repo.save(firstSave)
            // Second save rotates firstSave into .bak
            repo.save(SaveData(gems = 620, unlockedLevel = 42))

            // Corrupt primary JSON intentionally
            File(dir, "velqora_save.json").writeText("{corrupted-json!")
            val recovered = repo.load()
            assertTrue("Should recover from backup", repo.recoveredFromBackup)
            assertEquals(450, recovered.gems)
            assertEquals(37, recovered.unlockedLevel)

            // Verify negative gem clamping
            repo.save(recovered.copy(gems = -999))
            assertEquals(0, repo.load().gems)
        } finally {
            dir.deleteRecursively()
        }
    }
}
