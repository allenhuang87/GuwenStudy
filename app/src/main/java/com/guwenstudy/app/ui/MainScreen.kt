package com.guwenstudy.app.ui

import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.guwenstudy.app.R
import com.guwenstudy.app.model.CATEGORIES
import com.guwenstudy.app.model.DYNASTIES
import com.guwenstudy.app.model.Work

private enum class Tab { Home, Browse, Game, Favorites, Settings }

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
            isMemorized = current.id in ui.memorized,
            fontSize = ui.fontSize,
            pinyin = ui.pinyin,
            showPinyin = ui.showPinyin,
            playlists = ui.playlists,
            onToggleFavorite = { viewModel.toggleFavorite(current.id) },
            onToggleMemorized = { viewModel.toggleMemorized(current.id) },
            onAddToPlaylist = { name -> viewModel.addToPlaylist(name, current.id) },
            onBack = { selectedWork = null },
        )
        return
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("古文学习") },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                actions = {
                    IconButton(onClick = { tab = Tab.Settings }) {
                        Icon(Icons.Rounded.Settings, contentDescription = "设置")
                    }
                },
            )
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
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
                    selected = tab == Tab.Game,
                    onClick = { tab = Tab.Game },
                    icon = { Icon(Icons.Rounded.AutoAwesome, null) },
                    label = { Text("飞花令") },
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
        // Apply Scaffold insets to every tab to avoid the home-page overlay bug.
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
                    Tab.Game -> GameTab(ui, viewModel, onOpen = ::openWork)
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
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.ic_brand),
                        contentDescription = "古文学习",
                        modifier = Modifier.size(72.dp).clip(RoundedCornerShape(12.dp)),
                    )
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text("古文学习", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text("每日一篇 · 注释译文赏析 · 完全离线", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
            }
        }
        item {
            ui.dailyWork?.let { daily ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onOpen(daily) },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Text("每日一篇", style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer)
                        Spacer(Modifier.height(8.dp))
                        Text(daily.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer)
                        Text("${daily.dynasty} · ${daily.author}", style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer)
                        Spacer(Modifier.height(12.dp))
                        Text(daily.paragraphs.firstOrNull() ?: "", style = MaterialTheme.typography.bodyLarge,
                            maxLines = 3, overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                }
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onBrowse() },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("教材必背", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer)
                        Text("小学 / 初中 / 高中 / 文言文 专项", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer)
                    }
                    Icon(Icons.Rounded.ChevronRight, null, tint = MaterialTheme.colorScheme.onTertiaryContainer)
                }
            }
        }
        if (recentWorks.isNotEmpty()) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.History, null, modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(6.dp))
                    Text("最近阅读", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
            items(recentWorks) { work ->
                Card(modifier = Modifier.fillMaxWidth().clickable { onOpen(work) }, shape = RoundedCornerShape(12.dp)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(work.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                            Text("${work.dynasty} · ${work.author} · ${work.category}", style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.Rounded.ChevronRight, null)
                    }
                }
            }
        }
        item { Text("分类浏览", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        items(CATEGORIES) { category ->
            val count = ui.works.count { it.category == category }
            Card(modifier = Modifier.fillMaxWidth().clickable { vm.selectCategory(category); onBrowse() },
                shape = RoundedCornerShape(14.dp)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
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
            val memorizedCount = ui.memorized.size
            val checkInCount = ui.checkInDays.size
            Text("已收录 ${ui.works.size} 篇 · 已背诵 $memorizedCount 篇 · 打卡 $checkInCount 天",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GameTab(ui: MainUiState, vm: MainViewModel, onOpen: (Work) -> Unit) {
    var keyword by remember { mutableStateOf("月") }
    var revealed by remember { mutableStateOf(false) }
    var challengeIndex by remember { mutableStateOf(0) }
    val lines = remember(keyword, ui.works) { vm.feiFeiLingLines(keyword) }
    // A "challenge" hides the source so users can recall the next line themselves.
    val challenge = lines.getOrNull(challengeIndex % lines.size.coerceAtLeast(1))

    Column(Modifier.fillMaxSize()) {
        Text(
            "飞花令", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp),
        )
        Text(
            "选一个字，找出所有含这个字的诗句；点「出题」随机抽一句考考自己。",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 8.dp),
        )
        OutlinedTextField(
            value = keyword,
            onValueChange = { keyword = it; revealed = false; challengeIndex = 0 },
            label = { Text("关键字，如 月 / 花 / 春") },
            leadingIcon = { Icon(Icons.Rounded.AutoAwesome, null) },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            singleLine = true,
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(FeiFeiLing.SUGGESTED) { word ->
                FilterChip(
                    selected = keyword == word,
                    onClick = { keyword = word; revealed = false; challengeIndex = 0 },
                    label = { Text(word) },
                )
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = {
                    if (lines.isNotEmpty()) {
                        challengeIndex = (challengeIndex + 1 + (0..23).random()) % lines.size
                        revealed = false
                    }
                },
                enabled = lines.isNotEmpty(),
                modifier = Modifier.weight(1f),
            ) { Text("出一题") }
            OutlinedButton(
                onClick = { revealed = !revealed },
                enabled = lines.isNotEmpty(),
                modifier = Modifier.weight(1f),
            ) { Text(if (revealed) "隐藏出处" else "公布出处") }
        }
        Text(
            "含「$keyword」的诗句共 ${lines.size} 句",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        )
        if (challenge != null) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("来句含「$keyword」的：", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer)
                    Spacer(Modifier.height(6.dp))
                    HighlightedText(
                        text = challenge.line,
                        query = keyword,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (revealed) "—— ${challenge.title} · ${challenge.author}" else "—— ？ · ？ （点「公布出处」揭晓）",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                    TextButton(onClick = {
                        ui.works.firstOrNull { it.id == challenge.workId }?.let(onOpen)
                    }) { Text("读原诗") }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(lines.take(1000)) { line ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable {
                        ui.works.firstOrNull { it.id == line.workId }?.let(onOpen)
                    },
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Column(Modifier.padding(12.dp)) {
                        HighlightedText(line.line, keyword, style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(2.dp))
                        Text("—— ${line.title} · ${line.author}", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BrowseTab(ui: MainUiState, vm: MainViewModel, onOpen: (Work) -> Unit) {
    var dynasty by remember { mutableStateOf("全部") }
    var onlyFavorites by remember { mutableStateOf(false) }
    var onlyUnmemorized by remember { mutableStateOf(false) }
    val dynasties = remember(ui.works) {
        listOf("全部") + DYNASTIES.filter { d -> ui.works.any { it.dynasty == d } }
    }
    val list = remember(ui.works, ui.query, ui.category, dynasty, ui.favorites, onlyFavorites, onlyUnmemorized, ui.memorized) {
        var result = vm.visibleWorks()
        if (dynasty != "全部") result = result.filter { it.dynasty == dynasty }
        if (onlyFavorites) result = result.filter { it.id in ui.favorites }
        if (onlyUnmemorized) result = result.filter { it.id !in ui.memorized }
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
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(TextBookFilter.OPTIONS) { item ->
                FilterChip(selected = ui.category == item || (ui.category == null && item == TextBookFilter.ALL),
                    onClick = { vm.selectCategory(if (item == TextBookFilter.ALL) null else item) },
                    label = { Text(item) })
            }
            items(dynasties) { item ->
                FilterChip(selected = dynasty == item, onClick = { dynasty = item }, label = { Text(item) })
            }
            item {
                FilterChip(selected = onlyFavorites, onClick = { onlyFavorites = !onlyFavorites }, label = { Text("仅看收藏") })
            }
            item {
                FilterChip(selected = onlyUnmemorized, onClick = { onlyUnmemorized = !onlyUnmemorized }, label = { Text("未背诵") })
            }
        }
        Text(
            buildString {
                ui.category?.let { append("分类：$it · ") }
                if (dynasty != "全部") append("朝代：$dynasty · ")
                append("共 ${list.size} 篇")
            },
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(list.take(1000)) { work ->
                WorkRow(work = work, isFavorite = work.id in ui.favorites, isMemorized = work.id in ui.memorized,
                    query = ui.query, onOpen = onOpen, onToggleFavorite = { vm.toggleFavorite(work.id) })
            }
        }
    }
}

@Composable
private fun FavoritesTab(ui: MainUiState, vm: MainViewModel, onOpen: (Work) -> Unit) {
    val favs = remember(ui.works, ui.favorites) { ui.works.filter { it.id in ui.favorites } }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Text("我的收藏（${favs.size}）", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        if (favs.isEmpty()) {
            item { Text("还没有收藏。在诗文详情页点右上角的星标即可收藏。", style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        items(favs) { work ->
            WorkRow(work, true, work.id in ui.memorized, "", onOpen, { vm.toggleFavorite(work.id) })
        }
        if (ui.playlists.isNotEmpty()) {
            item {
                Spacer(Modifier.height(8.dp))
                Text("我的诗单", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            ui.playlists.forEach { (name, ids) ->
                item {
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                        Column(Modifier.padding(14.dp)) {
                            Text("$name（${ids.size}）", style = MaterialTheme.typography.titleMedium)
                            ids.forEach { id ->
                                ui.works.firstOrNull { it.id == id }?.let { w ->
                                    Text("· ${w.title}", style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.clickable { onOpen(w) })
                                }
                            }
                        }
                    }
                }
            }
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
    isMemorized: Boolean,
    query: String,
    onOpen: (Work) -> Unit,
    onToggleFavorite: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth().clickable { onOpen(work) }, shape = RoundedCornerShape(12.dp)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                HighlightedText(
                    text = work.title + if (isMemorized) " ✓" else "",
                    query = query,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                )
                HighlightedText(
                    text = "${work.dynasty} · ${work.author} · ${work.category}",
                    query = query,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                HighlightedText(
                    text = snippetFor(work, query),
                    query = query,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, "收藏",
                    tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun SettingsTab(ui: MainUiState, vm: MainViewModel) {
    var showPlaylistDialog by remember { mutableStateOf(false) }
    var newPlaylist by remember { mutableStateOf("") }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)) {
        item {
            Text("阅读设置", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("正文字号：${ui.fontSize.toInt()} sp", style = MaterialTheme.typography.bodyMedium)
            Slider(value = ui.fontSize, onValueChange = { vm.setFontSize(it) }, valueRange = 14f..32f)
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
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("显示拼音", style = MaterialTheme.typography.bodyMedium)
                    Text("在原文上方标注读音", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = ui.showPinyin, onCheckedChange = { vm.setShowPinyin(it) })
            }
        }
        item {
            HorizontalDivider()
            Text("背诵计划", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("已背诵 ${ui.memorized.size} 篇 · 连续打卡 ${ui.checkInDays.size} 天",
                style = MaterialTheme.typography.bodyMedium)
            Button(onClick = { vm.checkInToday() }, enabled = ui.today !in ui.checkInDays) {
                Text(if (ui.today in ui.checkInDays) "今日已打卡" else "今日打卡")
            }
        }
        item {
            HorizontalDivider()
            Text("诗单管理", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("在诗文详情页可加入诗单。当前诗单：${ui.playlists.keys.joinToString("、").ifBlank { "无" }}",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedButton(onClick = { showPlaylistDialog = true }) { Text("在详情页添加诗文到诗单") }
        }
        item {
            HorizontalDivider()
            Text("关于", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("古文学习 v0.5.0", style = MaterialTheme.typography.bodyMedium)
            Text("作者：Allen Huang", style = MaterialTheme.typography.bodyMedium)
            Text("全部诗文、注释、译文、赏析与作者介绍内置于应用中，无需联网即可阅读。" +
                "数据整理自 chinese-poetry-annotated（MIT）、chinese-classics、古诗文衍生开源数据与古文岛。",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    if (showPlaylistDialog) {
        AlertDialog(
            onDismissRequest = { showPlaylistDialog = false },
            title = { Text("使用说明") },
            text = { Text("打开任意诗文详情页，点顶部“诗单”按钮，输入诗单名称即可加入。诗单会保存在本机。") },
            confirmButton = { TextButton(onClick = { showPlaylistDialog = false }) { Text("知道了") } },
        )
    }
}
