package com.guwenstudy.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.guwenstudy.app.model.CATEGORIES
import com.guwenstudy.app.model.DYNASTIES
import com.guwenstudy.app.model.Work

private enum class Tab { Home, Browse, Favorites, Settings }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: MainViewModel) {
    val ui by viewModel.ui.collectAsState()
    var tab by remember { mutableStateOf(Tab.Home) }
    var selectedWork by remember { mutableStateOf<Work?>(null) }
    var recentIds by remember { mutableStateOf<List<String>>(emptyList()) }

    fun openWork(work: Work) {
        recentIds = (listOf(work.id) + recentIds.filterNot { it == work.id }).take(12)
        selectedWork = work
    }

    val current = selectedWork
    if (current != null) {
        WorkDetailScreen(
            work = current,
            isFavorite = current.id in ui.favorites,
            fontSize = ui.fontSize,
            onToggleFavorite = { viewModel.toggleFavorite(current.id) },
            onBack = { selectedWork = null },
        )
        return
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("古文学习") },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(),
                actions = {
                    IconButton(onClick = { tab = Tab.Settings }) {
                        Icon(Icons.Rounded.Settings, contentDescription = "设置")
                    }
                },
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = tab == Tab.Home,
                    onClick = { tab = Tab.Home },
                    icon = { Icon(Icons.Rounded.Bookmark, null) },
                    label = { Text("首页") },
                )
                NavigationBarItem(
                    selected = tab == Tab.Browse,
                    onClick = { tab = Tab.Browse },
                    icon = { Icon(Icons.Rounded.Search, null) },
                    label = { Text("浏览") },
                )
                NavigationBarItem(
                    selected = tab == Tab.Favorites,
                    onClick = { tab = Tab.Favorites },
                    icon = { Icon(Icons.Rounded.Favorite, null) },
                    label = { Text("收藏") },
                )
                NavigationBarItem(
                    selected = tab == Tab.Settings,
                    onClick = { tab = Tab.Settings },
                    icon = { Icon(Icons.Rounded.Settings, null) },
                    label = { Text("设置") },
                )
            }
        },
    ) { padding ->
        // Apply the Scaffold insets to every tab. Without this, lazy lists are
        // drawn under the top/bottom bars and the home page looks overlaid.
        Box(Modifier.fillMaxSize().padding(padding)) {
            if (ui.loading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                when (tab) {
                    Tab.Home -> HomeTab(
                        ui = ui,
                        vm = viewModel,
                        recentWorks = recentIds.mapNotNull { id -> ui.works.firstOrNull { it.id == id } }.take(4),
                        onOpen = ::openWork,
                        onBrowse = { tab = Tab.Browse },
                    )
                    Tab.Browse -> BrowseTab(ui, viewModel, onOpen = ::openWork)
                    Tab.Favorites -> FavoritesTab(ui, viewModel, onOpen = ::openWork)
                    Tab.Settings -> SettingsTab(ui, viewModel)
                }
            }
        }
    }
}

@Composable
private fun HomeTab(
    ui: MainUiState,
    vm: MainViewModel,
    recentWorks: List<Work>,
    onOpen: (Work) -> Unit,
    onBrowse: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            ui.dailyWork?.let { daily ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onOpen(daily) },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                    ),
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Text(
                            "每日一篇",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            daily.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            "${daily.dynasty} · ${daily.author}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            daily.paragraphs.firstOrNull() ?: "",
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }
        }
        if (recentWorks.isNotEmpty()) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.History,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("最近阅读", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
            items(recentWorks) { work ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onOpen(work) },
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(work.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                            Text(
                                "${work.dynasty} · ${work.author} · ${work.category}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Icon(Icons.Rounded.ChevronRight, null)
                    }
                }
            }
        }
        item {
            Text("分类浏览", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        items(CATEGORIES) { category ->
            val count = ui.works.count { it.category == category }
            Card(
                modifier = Modifier.fillMaxWidth().clickable {
                    vm.selectCategory(category)
                    onBrowse()
                },
                shape = RoundedCornerShape(14.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(category, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "$count 篇",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.weight(1f))
                    Icon(Icons.Rounded.ChevronRight, null)
                }
            }
        }
        item {
            Text(
                "共收录 ${ui.works.size} 篇诗文，均附注释、译文与赏析",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BrowseTab(ui: MainUiState, vm: MainViewModel, onOpen: (Work) -> Unit) {
    var dynasty by remember { mutableStateOf("全部") }
    var onlyFavorites by remember { mutableStateOf(false) }
    val dynasties = remember(ui.works) {
        listOf("全部") + DYNASTIES.filter { d -> ui.works.any { it.dynasty == d } }
    }
    val list = remember(ui.works, ui.query, ui.category, dynasty, ui.favorites, onlyFavorites) {
        var result = vm.visibleWorks()
        if (dynasty != "全部") result = result.filter { it.dynasty == dynasty }
        if (onlyFavorites) result = result.filter { it.id in ui.favorites }
        result
    }
    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = ui.query,
            onValueChange = { vm.onQueryChange(it) },
            label = { Text("搜索标题、作者、原文或注释") },
            leadingIcon = { Icon(Icons.Rounded.Search, null) },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            singleLine = true,
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(dynasties) { item ->
                FilterChip(
                    selected = dynasty == item,
                    onClick = { dynasty = item },
                    label = { Text(item) },
                )
            }
            item {
                FilterChip(
                    selected = onlyFavorites,
                    onClick = { onlyFavorites = !onlyFavorites },
                    label = { Text("仅看收藏") },
                )
            }
        }
        Text(
            buildString {
                ui.category?.let { append("分类：$it · ") }
                if (dynasty != "全部") append("朝代：$dynasty · ")
                append("共 ${list.size} 篇")
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(list.take(800)) { work ->
                WorkRow(
                    work = work,
                    isFavorite = work.id in ui.favorites,
                    query = ui.query,
                    onOpen = onOpen,
                    onToggleFavorite = { vm.toggleFavorite(work.id) },
                )
            }
        }
    }
}

@Composable
private fun FavoritesTab(ui: MainUiState, vm: MainViewModel, onOpen: (Work) -> Unit) {
    val favs = remember(ui.works, ui.favorites) { ui.works.filter { it.id in ui.favorites } }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Text("我的收藏（${favs.size}）", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        if (favs.isEmpty()) {
            item {
                Text(
                    "还没有收藏。在诗文详情页点右上角的星标即可收藏。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        items(favs) { work ->
            WorkRow(work, true, "", onOpen, { vm.toggleFavorite(work.id) })
        }
    }
}

private fun snippetFor(work: Work, query: String): String {
    val q = query.trim()
    if (q.isEmpty()) return work.paragraphs.firstOrNull() ?: ""
    val text = work.fullText
    val at = text.indexOf(q, ignoreCase = true)
    if (at < 0) return work.paragraphs.firstOrNull() ?: ""
    val start = (at - 12).coerceAtLeast(0)
    val end = (at + q.length + 24).coerceAtMost(text.length)
    return (if (start > 0) "…" else "") + text.substring(start, end) + (if (end < text.length) "…" else "")
}

@Composable
private fun WorkRow(
    work: Work,
    isFavorite: Boolean,
    query: String,
    onOpen: (Work) -> Unit,
    onToggleFavorite: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onOpen(work) },
        shape = RoundedCornerShape(12.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(work.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                Text(
                    "${work.dynasty} · ${work.author} · ${work.category}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    snippetFor(work, query),
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "收藏",
                    tint = if (isFavorite) MaterialTheme.colorScheme.primary
                           else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SettingsTab(ui: MainUiState, vm: MainViewModel) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            Text("阅读设置", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("正文字号：${ui.fontSize.toInt()} sp", style = MaterialTheme.typography.bodyMedium)
            Slider(
                value = ui.fontSize,
                onValueChange = { vm.setFontSize(it) },
                valueRange = 14f..32f,
            )
        }
        item {
            HorizontalDivider()
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("深色主题", style = MaterialTheme.typography.bodyMedium)
                    Text("适合夜间阅读", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = ui.darkTheme, onCheckedChange = { vm.setDarkTheme(it) })
            }
        }
        item {
            HorizontalDivider()
            Text("数据说明", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                "全部诗文、注释、译文、赏析与作者介绍内置于应用中，无需联网即可阅读。" +
                    "数据整理自 chinese-poetry-annotated（MIT）等开源项目。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
