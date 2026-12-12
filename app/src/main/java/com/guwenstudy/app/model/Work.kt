package com.guwenstudy.app.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * One classical work loaded from assets/data/catalog.json.
 * Short JSON keys keep the bundled catalog compact; the app reads all of them.
 */
@Serializable
data class Work(
    @SerialName("id") val id: String,
    @SerialName("title") val title: String,
    @SerialName("author") val author: String,
    @SerialName("dynasty") val dynasty: String = "",
    @SerialName("category") val category: String,
    @SerialName("subtitle") val subtitle: String = "",
    @SerialName("paragraphs") val paragraphs: List<String> = emptyList(),
    @SerialName("tr") val translation: List<String> = emptyList(),
    @SerialName("nt") val notes: List<String> = emptyList(),
    @SerialName("ap") val appreciation: List<String> = emptyList(),
    @SerialName("ai") val authorIntro: String = "",
    @SerialName("tg") val tags: List<String> = emptyList(),
) {
    val fullText: String get() = paragraphs.joinToString("")
    val hasStudyMaterial: Boolean
        get() = translation.isNotEmpty() || notes.isNotEmpty() ||
            appreciation.isNotEmpty() || authorIntro.isNotBlank()
}

/** Category tabs shown on the home and browse screens. */
val CATEGORIES = listOf("毛泽东诗词", "诗经", "楚辞", "唐诗", "宋词", "元曲", "古文", "古诗", "词曲")

/** Dynasty filters, derived from the catalog but kept in a stable order. */
val DYNASTIES = listOf("先秦", "两汉", "魏晋", "南北朝", "隋", "唐", "五代", "宋", "金", "元", "明", "清", "现代", "未知")
