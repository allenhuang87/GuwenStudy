package com.guwenstudy.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle

/**
 * Text with every case-insensitive occurrence of [query] highlighted.
 * Used in search results so users can see why a work matched.
 */
@Composable
fun HighlightedText(
    text: String,
    query: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    color: Color = Color.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    val annotated: AnnotatedString = if (query.isBlank()) {
        AnnotatedString(text)
    } else {
        buildAnnotatedString {
            var start = 0
            val needle = query.trim()
            while (start <= text.length) {
                val at = text.indexOf(needle, start, ignoreCase = true)
                if (at < 0) break
                append(text.substring(start, at))
                withStyle(
                    SpanStyle(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        background = MaterialTheme.colorScheme.primaryContainer,
                    )
                ) {
                    append(text.substring(at, at + needle.length))
                }
                start = at + needle.length
            }
            if (start < text.length) append(text.substring(start))
        }
    }
    Text(
        text = annotated,
        modifier = modifier,
        style = style,
        color = color,
        maxLines = maxLines,
        overflow = overflow,
    )
}
