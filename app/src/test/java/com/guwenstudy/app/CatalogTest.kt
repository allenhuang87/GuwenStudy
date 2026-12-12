package com.guwenstudy.app

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import com.guwenstudy.app.model.Work

/** Tests the catalog format without needing Android. */
class CatalogTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun parses_sample_work() {
        val raw = """{"id":"x","title":"关雎","author":"佚名","dynasty":"先秦","category":"诗经","subtitle":"国风·周南","paragraphs":["关关雎鸠，在河之洲。"]}"""
        val w = json.decodeFromString<Work>(raw)
        assertEquals("关雎", w.title)
        assertEquals("诗经", w.category)
        assertEquals(1, w.paragraphs.size)
    }

    @Test
    fun ignores_unknown_fields() {
        val raw = """{"id":"x","title":"a","author":"b","category":"c","extra":123}"""
        val w = json.decodeFromString<Work>(raw)
        assertEquals("a", w.title)
        assertTrue(w.paragraphs.isEmpty())
    }
}
