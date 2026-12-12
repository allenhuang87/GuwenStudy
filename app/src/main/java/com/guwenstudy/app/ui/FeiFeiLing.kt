package com.guwenstudy.app.ui

import com.guwenstudy.app.model.Work

/** One verse line that matched a 飞花令 keyword, along with its source work. */
data class FeiFeiLine(
    val line: String,
    val workId: String,
    val title: String,
    val author: String,
)

/**
 * Classical Chinese "飞花令": given a keyword, collect every verse line
 * from the offline catalog that contains it. Works fully offline.
 */
object FeiFeiLing {
    // Chinese and ASCII punctuation used to split a paragraph into verse lines.
    private val SPLIT = Regex("[，。？！；：、,.;:!?\\n\\r]+")

    /** Common keywords to offer as quick chips. */
    val SUGGESTED = listOf("月", "花", "春", "风", "山", "水", "云", "天", "人", "江", "夜", "秋", "酒", "情", "心", "雨")

    fun lines(keyword: String, works: List<Work>): List<FeiFeiLine> {
        val key = keyword.trim()
        if (key.isEmpty()) return emptyList()
        val result = ArrayList<FeiFeiLine>()
        for (work in works) {
            for (paragraph in work.paragraphs) {
                for (raw in paragraph.split(SPLIT)) {
                    val line = raw.trim()
                    if (line.length >= 2 && line.contains(key)) {
                        result.add(FeiFeiLine(line, work.id, work.title, work.author))
                    }
                }
            }
        }
        return result
    }
}
