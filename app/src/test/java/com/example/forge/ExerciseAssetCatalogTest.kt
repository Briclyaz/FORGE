package com.example.forge

import com.example.forge.data.local.AssetCatalogPayload
import com.example.forge.data.local.ExerciseAssetCatalog
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ExerciseAssetCatalogTest {
    @Test
    fun catalogJsonParsesAllEntriesCleanly() {
        val file = File("src/main/assets/exercises_catalog.json").takeIf { it.exists() }
            ?: File("app/src/main/assets/exercises_catalog.json")
        assertTrue("exercises_catalog.json not found at ${file.absolutePath}", file.exists())

        val json = Json { ignoreUnknownKeys = true }
        val payload = json.decodeFromString<AssetCatalogPayload>(file.readText())
        assertEquals(121, payload.seedMedia.size)
        assertEquals(279, payload.extraExercises.size)

        val entities = payload.extraExercises.mapNotNull { ExerciseAssetCatalog.toEntity(it) }
        assertEquals("All extra exercises must map cleanly to ExerciseEntity", 279, entities.size)
        assertNotNull(payload.seedMedia["bench"]?.mediaKey)
    }
}
