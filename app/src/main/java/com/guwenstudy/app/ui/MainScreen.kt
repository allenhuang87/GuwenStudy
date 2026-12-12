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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.unit.sp
import com.guwenstudy.app.model.Work
import com.guwenstudy.app.model.CATEGORIES

private enum class Tab { Home, Browse, Favorites, Settings }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: MainViewModel) {
    val ui by viewModel.ui.collectAsState()
    var tab by remember { mutableStateOf(Tab.Home) }
    var selectedWork by remember { mutableStateOf<Work?>(null) }

    if (selectedWork != null) {
        WorkDetailScreen(
            work = selectedWork!!,
            isFavorite = selectedWork!!.id in ui.favorites,
            fontSize = ui.fontSize,
            onToggleFavorite = { viewModel.toggleFavorite(selectedWork!!.id) },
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
        if (ui.loading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }
        when (tab) {
            Tab.Home -> HomeTab(ui, viewModel, onOpen = { selectedWork = it }, onBrowse = { tab = Tab.Browse })
            Tab.Browse -> BrowseTab(ui, viewModel, onOpen = { selectedWork = it })
            Tab.Favorites -> FavoritesTab(ui, viewModel, onOpen = { selectedWork = it })
            Tab.Settings -> SettingsTab(ui, viewModel)
        }
    }
}

@Composable
private fun HomeTab(
    ui: MainUiState,
    vm: MainViewModel,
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
                        Text("每日一篇", style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Spacer(Modifier.height(8.dp))
                        Text(daily.title, style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text("${daily.dynasty} · ${daily.author}", style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer)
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
                    Text("$count 篇", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.weight(1f))
                    Icon(Icons.Rounded.ChevronRight, null)
                }
            }
        }
        item {
            Text("共收录 ${ui.works.size} 篇诗文", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun BrowseTab(ui: MainUiState, vm: MainViewModel, onOpen: (Work) -> Unit) {
    val list = remember(ui.works, ui.query, ui.category) { vm.visibleWorks() }
    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = ui.query,
            onValueChange = { vm.onQueryChange(it) },
            label = { Text("搜索标题、作者或原文") },
            leadingIcon = { Icon(Icons.Rounded.Search, null) },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            singleLine = true,
        )
        if (ui.category != null) {
            Text(
                "当前分类：${ui.category}（共 ${list.size} 篇）",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(list.take(500)) { work ->
                WorkRow(work, work.id in ui.favorites, onOpen, { vm.toggleFavorite(work.id) })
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
            Text("我的收藏（${favs.size}）", style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold)
        }
        if (favs.isEmpty()) {
            item {
                Text("还没有收藏。在诗文详情页点右上角的星标即可收藏。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        items(favs) { work ->
            WorkRow(work, true, onOpen, { vm.toggleFavorite(work.id) })
        }
    }
}

@Composable
private fun WorkRow(
    work: Work,
    isFavorite: Boolean,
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
                Text("${work.dynasty} · ${work.author} · ${work.category}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    work.paragraphs.firstOrNull() ?: "",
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
                "全部诗文内置于应用中，无需联网即可阅读。数据来源为 chinese-poetry 开源项目及公版古文。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
