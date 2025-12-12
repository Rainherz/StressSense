package com.example.stresssense.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Composable that renders basic Markdown text
 * Supports: **bold**, *italic*, - lists, numbered lists, ## headers
 */
@Composable
fun MarkdownText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    val lines = text.split("\n")
    
    Column(modifier = modifier) {
        lines.forEachIndexed { index, line ->
            when {
                // Headers
                line.startsWith("### ") -> {
                    Text(
                        text = parseInlineMarkdown(line.removePrefix("### ")),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = color
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
                line.startsWith("## ") -> {
                    Text(
                        text = parseInlineMarkdown(line.removePrefix("## ")),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = color
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
                line.startsWith("# ") -> {
                    Text(
                        text = parseInlineMarkdown(line.removePrefix("# ")),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = color
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
                // Bullet lists
                line.trimStart().startsWith("- ") || line.trimStart().startsWith("• ") -> {
                    val indent = line.length - line.trimStart().length
                    val content = line.trimStart().removePrefix("- ").removePrefix("• ")
                    Text(
                        text = buildAnnotatedString {
                            append("  •  ")
                            append(parseInlineMarkdown(content))
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = color,
                        modifier = Modifier.padding(start = (indent * 4).dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }
                // Numbered lists
                line.trimStart().matches(Regex("^\\d+\\.\\s.*")) -> {
                    val indent = line.length - line.trimStart().length
                    val match = Regex("^(\\d+)\\.\\s(.*)").find(line.trimStart())
                    if (match != null) {
                        val number = match.groupValues[1]
                        val content = match.groupValues[2]
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
                                    append("$number. ")
                                }
                                append(parseInlineMarkdown(content))
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = color,
                            modifier = Modifier.padding(start = (indent * 4).dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
                // Empty line
                line.isBlank() -> {
                    Spacer(modifier = Modifier.height(8.dp))
                }
                // Regular paragraph
                else -> {
                    Text(
                        text = parseInlineMarkdown(line),
                        style = MaterialTheme.typography.bodyLarge,
                        color = color,
                        lineHeight = 24.sp
                    )
                    if (index < lines.size - 1 && lines[index + 1].isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            }
        }
    }
}

/**
 * Parse inline markdown: **bold**, *italic*, `code`
 */
private fun parseInlineMarkdown(text: String): AnnotatedString {
    return buildAnnotatedString {
        var i = 0
        while (i < text.length) {
            when {
                // Bold: **text**
                text.substring(i).startsWith("**") -> {
                    val endIndex = text.indexOf("**", i + 2)
                    if (endIndex != -1) {
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                            append(text.substring(i + 2, endIndex))
                        }
                        i = endIndex + 2
                    } else {
                        append("**")
                        i += 2
                    }
                }
                // Italic: *text* (but not **)
                text[i] == '*' && (i + 1 >= text.length || text[i + 1] != '*') -> {
                    val endIndex = text.indexOf('*', i + 1)
                    if (endIndex != -1 && (endIndex + 1 >= text.length || text[endIndex + 1] != '*')) {
                        withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                            append(text.substring(i + 1, endIndex))
                        }
                        i = endIndex + 1
                    } else {
                        append('*')
                        i++
                    }
                }
                // Code: `code`
                text[i] == '`' -> {
                    val endIndex = text.indexOf('`', i + 1)
                    if (endIndex != -1) {
                        withStyle(SpanStyle(
                            fontWeight = FontWeight.Medium,
                            background = androidx.compose.ui.graphics.Color.Gray.copy(alpha = 0.2f)
                        )) {
                            append(" ${text.substring(i + 1, endIndex)} ")
                        }
                        i = endIndex + 1
                    } else {
                        append('`')
                        i++
                    }
                }
                // Regular character
                else -> {
                    append(text[i])
                    i++
                }
            }
        }
    }
}
