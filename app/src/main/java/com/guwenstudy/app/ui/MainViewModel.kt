package com.guwenstudy.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.guwenstudy.app.data.WorkRepository
import com.guwenstudy.app.model.Work
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class MainUiState(
    val works: List<Work> = emptyList(),
    val query: String = "",
    val category: String? = null,
    val favorites: Set<String> = emptySet(),
    val showFavoritesOnly: Boolean = false,
    val loading: Boolean = true,
    val fontSize: Float = 20f,
    val darkTheme: Boolean = false,
    val dailyWork: Work? = null,
    val pinyin: Map<String, String> = emptyMap(),
    val showPinyin: Boolean = false,
    val memorized: Set<String> = emptySet(),
    val playlists: Map<String, List<String>> = emptyMap(),
    val checkInDays: Set<String> = emptySet(),
    val today: String = "",
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = WorkRepository(application)
    private val _ui = MutableStateFlow(MainUiState())
    val ui: StateFlow<MainUiState> = _ui.asStateFlow()

    init {
        viewModelScope.launch {
            val works = repo.allWorks()
            val daily = if (works.isEmpty()) null
                        else works[Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % works.size]
            _ui.value = _ui.value.copy(
                works = works,
                favorites = repo.favorites(),
                loading = false,
                fontSize = repo.fontSize(),
                darkTheme = repo.darkTheme(),
                dailyWork = daily,
                pinyin = repo.pinyinMap(),
                showPinyin = repo.showPinyin(),
                memorized = repo.memorized(),
                playlists = repo.playlists(),
                checkInDays = repo.checkInDays(),
                today = todayKey(),
            )
        }
    }

    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Calendar.getInstance().time)

    /** 飞花令：找出所有含关键字的诗句（离线计算，数据来自内置目录）。 */
    fun feiFeiLingLines(keyword: String): List<FeiFeiLine> =
        FeiFeiLing.lines(keyword, _ui.value.works)

    fun onQueryChange(value: String) {
        _ui.value = _ui.value.copy(query = value)
    }

    fun selectCategory(category: String?) {
        _ui.value = _ui.value.copy(category = category, showFavoritesOnly = false)
    }

    fun toggleFavoritesOnly() {
        _ui.value = _ui.value.copy(
            showFavoritesOnly = !_ui.value.showFavoritesOnly,
            category = null,
        )
    }

    fun toggleFavorite(id: String) {
        repo.toggleFavorite(id)
        _ui.value = _ui.value.copy(favorites = repo.favorites())
    }

    fun setFontSize(value: Float) {
        repo.setFontSize(value)
        _ui.value = _ui.value.copy(fontSize = value)
    }

    fun setDarkTheme(enabled: Boolean) {
        repo.setDarkTheme(enabled)
        _ui.value = _ui.value.copy(darkTheme = enabled)
    }

    fun setShowPinyin(enabled: Boolean) {
        repo.setShowPinyin(enabled)
        _ui.value = _ui.value.copy(showPinyin = enabled)
    }

    fun toggleMemorized(id: String) {
        repo.toggleMemorized(id)
        _ui.value = _ui.value.copy(memorized = repo.memorized())
    }

    fun checkInToday() {
        repo.checkInToday(_ui.value.today)
        _ui.value = _ui.value.copy(checkInDays = repo.checkInDays())
    }

    fun addToPlaylist(name: String, workId: String) {
        repo.addToPlaylist(name.trim(), workId)
        _ui.value = _ui.value.copy(playlists = repo.playlists())
    }

    fun removeFromPlaylist(name: String, workId: String) {
        repo.removeFromPlaylist(name, workId)
        _ui.value = _ui.value.copy(playlists = repo.playlists())
    }

    fun visibleWorks(): List<Work> {
        val s = _ui.value
        var result = if (s.category == null || s.category == TextBookFilter.ALL) {
            s.works
        } else if (TextBookFilter.OPTIONS.contains(s.category)) {
            // Textbook virtual filters (小学必背 / 初中必背 / ...).
            s.works.filter { TextBookFilter.matches(s.category, it) }
        } else {
            // Ordinary category tabs such as 唐诗 / 诗经 / 毛泽东诗词.
            s.works.filter { it.category == s.category }
        }
        if (s.showFavoritesOnly) result = result.filter { it.id in s.favorites }
        val q = s.query.trim()
        if (q.isNotEmpty()) {
            result = result.filter {
                it.title.contains(q, true) ||
                    it.author.contains(q, true) ||
                    it.dynasty.contains(q, true) ||
                    it.category.contains(q, true) ||
                    it.fullText.contains(q, true) ||
                    it.notes.any { n -> n.contains(q, true) } ||
                    it.translation.any { n -> n.contains(q, true) } ||
                    it.appreciation.any { n -> n.contains(q, true) } ||
                    it.authorIntro.contains(q, true) ||
                    it.tags.any { n -> n.contains(q, true) }
            }
        }
        return result
    }
}

/** Virtual textbook filters derived from tags added by fetch_gwd_missing.py. */
object TextBookFilter {
    const val ALL = "全部诗文"
    val OPTIONS = listOf(ALL, "小学必背", "初中必背", "高中必背", "文言文", "古文观止")

    fun matches(filter: String, work: Work): Boolean {
        val tags = work.tags.map { it.trim() }
        return when (filter) {
            "小学必背" -> tags.any { it.contains("小学") }
            "初中必背" -> tags.any { it.contains("初中") }
            "高中必背" -> tags.any { it.contains("高中") }
            "文言文" -> tags.any { it.contains("文言文") } || work.category == "古文"
            "古文观止" -> tags.any { it.contains("古文观止") }
            else -> false
        }
    }
}
