package com.guwenstudy.app.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import com.guwenstudy.app.model.Work

/**
 * Loads the bundled catalog from assets and keeps all user state in SharedPreferences.
 * Everything is local: the app works fully offline.
 */
class WorkRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }
    private val prefs: SharedPreferences
        get() = context.getSharedPreferences("guwen_prefs", Context.MODE_PRIVATE)

    private var cache: List<Work>? = null
    private var pinyinCache: Map<String, String>? = null

    suspend fun allWorks(): List<Work> = withContext(Dispatchers.IO) {
        cache ?: run {
            val text = context.assets.open("data/catalog.json").bufferedReader().use { it.readText() }
            val list = json.decodeFromString<List<Work>>(text)
            cache = list
            list
        }
    }

    /** Normalized-title -> pinyin map, bundled as a compact asset. */
    suspend fun pinyinMap(): Map<String, String> = withContext(Dispatchers.IO) {
        pinyinCache ?: run {
            try {
                val text = context.assets.open("data/pinyin.json").bufferedReader().use { it.readText() }
                val map = json.decodeFromString<Map<String, String>>(text)
                pinyinCache = map
                map
            } catch (e: Exception) {
                emptyMap()
            }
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

    fun showPinyin(): Boolean = prefs.getBoolean("show_pinyin", false)

    fun setShowPinyin(enabled: Boolean) {
        prefs.edit().putBoolean("show_pinyin", enabled).apply()
    }

    // Recitation progress: works the user has marked as memorized.
    fun memorized(): Set<String> =
        prefs.getStringSet("memorized", emptySet()) ?: emptySet()

    fun toggleMemorized(id: String) {
        val current = memorized().toMutableSet()
        if (!current.add(id)) current.remove(id)
        prefs.edit().putStringSet("memorized", current).apply()
    }

    // Custom playlists (诗单): name -> ordered work ids.
    fun playlists(): Map<String, List<String>> {
        val raw = prefs.getString("playlists", "") ?: ""
        if (raw.isBlank()) return emptyMap()
        return try {
            json.decodeFromString<Map<String, List<String>>>(raw)
        } catch (e: Exception) {
            emptyMap()
        }
    }

    fun savePlaylists(playlists: Map<String, List<String>>) {
        prefs.edit().putString("playlists", json.encodeToString(playlists)).apply()
    }

    fun addToPlaylist(name: String, workId: String) {
        val all = playlists().toMutableMap()
        val list = (all[name] ?: emptyList()).toMutableList()
        if (!list.contains(workId)) list.add(workId)
        all[name] = list
        savePlaylists(all)
    }

    fun removeFromPlaylist(name: String, workId: String) {
        val all = playlists().toMutableMap()
        val list = (all[name] ?: emptyList()).filterNot { it == workId }
        if (list.isEmpty()) all.remove(name) else all[name] = list
        savePlaylists(all)
    }

    // Reading streak / daily check-in for the recite plan.
    fun checkInDays(): Set<String> =
        prefs.getStringSet("checkin_days", emptySet()) ?: emptySet()

    fun checkInToday(day: String) {
        val current = checkInDays().toMutableSet()
        current.add(day)
        prefs.edit().putStringSet("checkin_days", current).apply()
    }
}
