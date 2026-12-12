package com.guwenstudy.app.ui

import android.content.Intent
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

private val DETAIL_TABS = listOf("原文", "注释", "译文", "赏析", "作者")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkDetailScreen(
    work: com.guwenstudy.app.model.Work,
    isFavorite: Boolean,
    isMemorized: Boolean,
    fontSize: Float,
    pinyin: Map<String, String>,
    showPinyin: Boolean,
    playlists: Map<String, List<String>>,
    onToggleFavorite: () -> Unit,
    onToggleMemorized: () -> Unit,
    onAddToPlaylist: (String) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var selectedTab by remember(work.id) { mutableStateOf(0) }
    var reciteMode by remember(work.id) { mutableStateOf(false) }
    var speaking by remember(work.id) { mutableStateOf(false) }
    var speechEngine by remember { mutableStateOf<TextToSpeech?>(null) }
    var speechReady by remember { mutableStateOf(false) }
    var showPlaylistDialog by remember { mutableStateOf(false) }
    var playlistName by remember { mutableStateOf("") }
    var showRateDialog by remember { mutableStateOf(false) }
    var speechRate by remember { mutableStateOf(1.0f) }

    DisposableEffect(Unit) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.setLanguage(Locale.SIMPLIFIED_CHINESE)
                speechReady = true
            }
        }
        speechEngine = engine
        onDispose {
            engine?.stop()
            engine?.shutdown()
            speechEngine = null
            speechReady = false
            speaking = false
        }
    }

    fun speakOrStop() {
        val engine = speechEngine
        if (engine == null || !speechReady) {
            Toast.makeText(context, "朗读引擎尚未准备好", Toast.LENGTH_SHORT).show()
            return
        }
        if (speaking) {
            engine.stop()
            speaking = false
            return
        }
        engine.setSpeechRate(speechRate)
        val result = engine.speak(work.fullText, TextToSpeech.QUEUE_FLUSH, null, "guwen-${work.id}")
        if (result == TextToSpeech.SUCCESS) speaking = true
        else Toast.makeText(context, "无法朗读本篇", Toast.LENGTH_SHORT).show()
    }

    fun shareWork() {
        val body = buildString {
            append(work.title).append('\n')
            append(work.dynasty).append(" · ").append(work.author).append("\n\n")
            append(work.fullText)
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, work.title)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        context.startActivity(Intent.createChooser(intent, "分享诗文"))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(work.title, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    IconButton(onClick = onToggleMemorized) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = if (isMemorized) "取消已背诵" else "标记已背诵",
                            tint = if (isMemorized) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                    }
                    IconButton(onClick = { showPlaylistDialog = true }) {
                        Text("单", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    }
                    IconButton(onClick = { speakOrStop(); showRateDialog = speaking }) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = if (speaking) "停止朗读" else "朗读原文",
                            tint = if (speaking) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                    }
                    IconButton(onClick = { shareWork() }) {
                        Icon(Icons.Rounded.Share, contentDescription = "分享")
                    }
                    IconButton(onClick = onToggleFavorite) {
                        Icon(if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, "收藏",
                            tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                    }
                },
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = selectedTab) {
                DETAIL_TABS.forEachIndexed { index, label ->
                    Tab(selected = selectedTab == index, onClick = { selectedTab = index },
                        text = { Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1) })
                }
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp),
            ) {
                item {
                    Text(work.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                    Spacer(Modifier.height(6.dp))
                    Text("${work.dynasty} · ${work.author}", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                    if (work.subtitle.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(work.subtitle, style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                    }
                    Spacer(Modifier.height(12.dp))
                }
                when (selectedTab) {
                    0 -> {
                        item {
                            Card(modifier = Modifier.fillMaxWidth().clickable { reciteMode = !reciteMode },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                                Text(if (reciteMode) "背诵模式：点击显示原文" else "点击开启背诵模式（隐藏文字）",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(12.dp))
                            }
                            if (work.tags.isNotEmpty()) {
                                Spacer(Modifier.height(8.dp))
                                Text("标签：" + work.tags.joinToString(" · "), style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        items(work.paragraphs.size) { index ->
                            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))) {
                                Column(Modifier.padding(16.dp)) {
                                    if (showPinyin && !reciteMode) {
                                        Text(pinyinFor(work.paragraphs[index], pinyin),
                                            fontSize = (fontSize * 0.55f).sp,
                                            color = MaterialTheme.colorScheme.primary,
                                            lineHeight = (fontSize * 0.9f).sp)
                                        Spacer(Modifier.height(4.dp))
                                    }
                                    Text(if (reciteMode) maskForRecitation(work.paragraphs[index]) else work.paragraphs[index],
                                        fontSize = fontSize.sp, lineHeight = (fontSize * 1.7f).sp)
                                }
                            }
                        }
                    }
                    1 -> {
                        if (work.notes.isEmpty()) item { EmptyHint("本篇暂无注释") }
                        else items(work.notes.size) { index ->
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text("${index + 1}.", style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(8.dp))
                                Text(work.notes[index], style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                    2 -> {
                        if (work.translation.isEmpty()) item { EmptyHint("本篇暂无译文") }
                        else if (work.translation.size == work.paragraphs.size) {
                            items(work.translation.size) { index ->
                                SectionCard("原文", work.paragraphs[index], fontSize * 0.9f)
                                SectionCard("译文", work.translation[index], fontSize * 0.9f)
                            }
                        } else {
                            items(work.translation) { line -> SectionCard("译文", line, fontSize * 0.95f) }
                        }
                    }
                    3 -> {
                        if (work.appreciation.isEmpty()) item { EmptyHint("本篇暂无赏析") }
                        else items(work.appreciation) { paragraph ->
                            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))) {
                                Text(paragraph, fontSize = (fontSize * 0.9f).sp,
                                    lineHeight = (fontSize * 1.6f).sp, modifier = Modifier.padding(16.dp))
                            }
                        }
                    }
                    else -> {
                        item {
                            Text(work.author, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text("${work.dynasty} · 作者介绍", style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(12.dp))
                            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))) {
                                Text(work.authorIntro.ifBlank { "暂无作者介绍。" }, fontSize = (fontSize * 0.9f).sp,
                                    lineHeight = (fontSize * 1.6f).sp, modifier = Modifier.padding(16.dp))
                            }
                        }
                    }
                }
                item {
                    HorizontalDivider()
                    Text("—— 全文完 ——", style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth().padding(12.dp), textAlign = TextAlign.Center)
                }
            }
        }
    }

    if (showPlaylistDialog) {
        AlertDialog(
            onDismissRequest = { showPlaylistDialog = false },
            title = { Text("加入诗单") },
            text = {
                Column {
                    OutlinedTextField(value = playlistName, onValueChange = { playlistName = it },
                        label = { Text("诗单名称") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    if (playlists.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text("已有诗单：" + playlists.keys.joinToString("、"), style = MaterialTheme.typography.bodySmall)
                        playlists.keys.forEach { name ->
                            TextButton(onClick = { onAddToPlaylist(name); showPlaylistDialog = false }) {
                                Text("加入「$name」")
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (playlistName.isNotBlank()) { onAddToPlaylist(playlistName); playlistName = "" }
                    showPlaylistDialog = false
                }) { Text("新建并加入") }
            },
            dismissButton = { TextButton(onClick = { showPlaylistDialog = false }) { Text("取消") } },
        )
    }

    if (showRateDialog) {
        AlertDialog(
            onDismissRequest = { showRateDialog = false },
            title = { Text("朗读语速") },
            text = {
                Column {
                    listOf(0.75f, 1.0f, 1.25f, 1.5f).forEach { rate ->
                        TextButton(onClick = { speechRate = rate; showRateDialog = false }) {
                            Text("${rate}x" + if (rate == speechRate) "（当前）" else "")
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showRateDialog = false }) { Text("关闭") } },
        )
    }
}

private fun maskForRecitation(text: String): String {
    if (text.isEmpty()) return ""
    return buildString {
        for (ch in text) append(if (ch in listOf(' ', '\n', '\r', '\t', '，', '。', '！', '？', '；', '：', '、')) ch else '　')
    }
}

private fun pinyinFor(text: String, map: Map<String, String>): String =
    buildString {
        for (ch in text) {
            if (ch.isWhitespace()) continue
            append(map[ch.toString()] ?: ch.toString())
            append(' ')
        }
    }.trim()

@Composable
private fun SectionCard(label: String, text: String, size: Float) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))) {
        Column(Modifier.padding(14.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(4.dp))
            Text(text, fontSize = size.sp, lineHeight = (size * 1.6f).sp)
        }
    }
}

@Composable
private fun EmptyHint(message: String) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
        Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(20.dp))
    }
}
