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
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = WorkRepository(application)
    private val _ui = MutableStateFlow(MainUiState())
    val ui: StateFlow<MainUiState> = _ui.asStateFlow()

    init {
        viewModelScope.launch {
            val works = repo.allWorks()
            val prefs = repo.favorites()
            val daily = if (works.isEmpty()) null
                        else works[java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR) % works.size]
            _ui.value = _ui.value.copy(
                works = works,
                favorites = prefs,
                loading = false,
                fontSize = repo.fontSize(),
                darkTheme = repo.darkTheme(),
                dailyWork = daily,
            )
        }
    }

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

    fun visibleWorks(): List<Work> {
        val s = _ui.value
        var list = s.works
        if (s.showFavoritesOnly) {
            list = list.filter { it.id in s.favorites }
        } else if (s.category != null) {
            list = list.filter { it.category == s.category }
        }
        val q = s.query.trim()
        if (q.isNotEmpty()) {
            list = list.filter {
                it.title.contains(q, true) || it.author.contains(q, true) ||
                    it.fullText.contains(q, true)
            }
        }
        return list
    }
}
