package com.guwenstudy.app.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import com.guwenstudy.app.model.Work

/**
 * Loads the bundled catalog from assets and keeps favorites in SharedPreferences.
 * Everything is local: the app works fully offline.
 */
class WorkRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }
    private val prefs: SharedPreferences
        get() = context.getSharedPreferences("guwen_prefs", Context.MODE_PRIVATE)

    private var cache: List<Work>? = null

    suspend fun allWorks(): List<Work> = withContext(Dispatchers.IO) {
        cache ?: run {
            val text = context.assets.open("data/catalog.json").bufferedReader().use { it.readText() }
            val list = json.decodeFromString<List<Work>>(text)
            cache = list
            list
        }
    }

    suspend fun search(query: String): List<Work> {
        val q = query.trim()
        if (q.isEmpty()) return allWorks()
        return allWorks().filter {
            it.title.contains(q, true) ||
                it.author.contains(q, true) ||
                it.dynasty.contains(q, true) ||
                it.category.contains(q, true) ||
                it.subtitle.contains(q, true) ||
                it.fullText.contains(q, true) ||
                it.translation.any { line -> line.contains(q, true) } ||
                it.notes.any { line -> line.contains(q, true) } ||
                it.appreciation.any { line -> line.contains(q, true) } ||
                it.authorIntro.contains(q, true) ||
                it.tags.any { tag -> tag.contains(q, true) }
        }
    }

    suspend fun byCategory(category: String): List<Work> =
        allWorks().filter { it.category == category }

    fun favorites(): Set<String> =
        prefs.getStringSet("favorites", emptySet()) ?: emptySet()

    fun toggleFavorite(id: String) {
        val current = favorites().toMutableSet()
        if (!current.add(id)) current.remove(id)
        prefs.edit().putStringSet("favorites", current).apply()
    }

    fun fontSize(): Float = prefs.getFloat("font_size", 20f)

    fun setFontSize(value: Float) {
        prefs.edit().putFloat("font_size", value).apply()
    }

    fun darkTheme(): Boolean = prefs.getBoolean("dark_theme", false)

    fun setDarkTheme(enabled: Boolean) {
        prefs.edit().putBoolean("dark_theme", enabled).apply()
    }
}
