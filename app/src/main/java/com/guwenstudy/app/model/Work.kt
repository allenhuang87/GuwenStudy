package com.guwenstudy.app.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** One classical work loaded from assets/data/catalog.json. */
@Serializable
data class Work(
    @SerialName("id") val id: String,
    @SerialName("title") val title: String,
    @SerialName("author") val author: String,
    @SerialName("dynasty") val dynasty: String = "",
    @SerialName("category") val category: String,
    @SerialName("subtitle") val subtitle: String = "",
    @SerialName("paragraphs") val paragraphs: List<String> = emptyList(),
) {
    val fullText: String get() = paragraphs.joinToString("")
}

val CATEGORIES = listOf("诗经", "楚辞", "宋词", "古文")
