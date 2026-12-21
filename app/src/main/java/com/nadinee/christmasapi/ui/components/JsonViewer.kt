package com.nadinee.christmasapi.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nadinee.christmasapi.R
import com.nadinee.christmasapi.core.json.JsonProcessor
import com.nadinee.christmasapi.core.json.JsonTokenType
import com.nadinee.christmasapi.ui.theme.ExplorerSemanticColors
import com.nadinee.christmasapi.ui.theme.ExplorerTheme
import com.nadinee.christmasapi.ui.theme.MonoFontFamily

@Composable
fun JsonSyntaxViewer(
    content: String,
    isJson: Boolean,
    wrapLines: Boolean,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = ExplorerTheme.colors
    val lines = remember(content) { content.split('\n') }
    val lineNumWidth = remember(lines.size) {
        val digits = lines.size.toString().length.coerceAtLeast(2)
        (digits * 8 + 14).dp
    }
    val matchCount = remember(lines, searchQuery) {
        if (searchQuery.isBlank()) {
            0
        } else {
            val q = searchQuery.trim()
            lines.count { it.contains(q, ignoreCase = true) }
        }
    }
    val displayedLines = remember(lines) { lines.take(1200) }
    val isTruncated = lines.size > displayedLines.size

    val highlightedLines = remember(displayedLines, isJson, searchQuery, palette) {
        val q = searchQuery.trim()
        displayedLines.map { line ->
            if (isJson) {
                buildHighlightedJsonLine(line, q, palette)
            } else {
                buildPlainSearchLine(line, q, palette)
            }
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        // Inline compact search bar for response payload
        Surface(
            color = palette.codeBackground,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, palette.borderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    tint = palette.codeGutter,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 11.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = stringResource(R.string.search_json_placeholder),
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                            color = palette.codeGutter
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = MonoFontFamily,
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("json_search_input")
                    )
                }
                if (searchQuery.isNotBlank()) {
                    Text(
                        text = "$matchCount стр.",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (matchCount > 0) palette.goldAccent else palette.errorColor,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = stringResource(R.string.cd_clear_search),
                            tint = palette.codeGutter,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Syntax-highlighted code canvas
        Surface(
            color = palette.codeBackground,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, palette.borderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            val hScroll = rememberScrollState()
            val bodyModifier = if (wrapLines) {
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp, horizontal = 8.dp)
            } else {
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(hScroll)
                    .padding(vertical = 12.dp, horizontal = 8.dp)
            }

            SelectionContainer {
                Column(modifier = bodyModifier) {
                    if (content.isBlank()) {
                        Text(
                            text = "// Пустое тело ответа",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                            color = palette.codeGutter,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                    } else {
                        val trimmedQuery = searchQuery.trim()
                        highlightedLines.forEachIndexed { index, annotated ->
                            val isHit = trimmedQuery.isNotEmpty() &&
                                    displayedLines[index].contains(trimmedQuery, ignoreCase = true)
                            Row(
                                modifier = Modifier
                                    .then(
                                        if (isHit) {
                                            Modifier.background(
                                                palette.searchHighlightBg.copy(alpha = 0.25f),
                                                RoundedCornerShape(4.dp)
                                            )
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .padding(vertical = 1.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = (index + 1).toString(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = MonoFontFamily,
                                        fontSize = 11.sp,
                                        lineHeight = 18.sp
                                    ),
                                    color = if (isHit) palette.goldAccent else palette.codeGutter,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier
                                        .width(lineNumWidth)
                                        .padding(end = 10.dp)
                                )
                                Text(
                                    text = annotated,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = MonoFontFamily,
                                        fontSize = 12.sp,
                                        lineHeight = 18.sp
                                    ),
                                    softWrap = wrapLines
                                )
                            }
                        }
                        if (isTruncated) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "… показаны первые ${displayedLines.size} из ${lines.size} строк",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.goldAccent,
                                modifier = Modifier.padding(start = 10.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun buildHighlightedJsonLine(
    line: String,
    searchQuery: String,
    palette: ExplorerSemanticColors
): AnnotatedString = buildAnnotatedString {
    val tokens = JsonProcessor.tokenizeLine(line)
    if (tokens.isEmpty()) return@buildAnnotatedString
    tokens.forEach { token ->
        val color = when (token.type) {
            JsonTokenType.KEY -> palette.jsonKey
            JsonTokenType.STRING -> palette.jsonString
            JsonTokenType.NUMBER -> palette.jsonNumber
            JsonTokenType.BOOLEAN -> palette.jsonBoolean
            JsonTokenType.NULL -> palette.jsonNull
            JsonTokenType.PUNCTUATION -> palette.jsonPunctuation
            JsonTokenType.PLAIN -> palette.jsonPunctuation
        }
        val weight = when (token.type) {
            JsonTokenType.KEY, JsonTokenType.BOOLEAN, JsonTokenType.NULL -> FontWeight.SemiBold
            else -> FontWeight.Normal
        }
        withStyle(SpanStyle(color = color, fontWeight = weight)) {
            append(token.text)
        }
    }
    if (searchQuery.isNotEmpty()) {
        val raw = line
        var from = 0
        while (true) {
            val idx = raw.indexOf(searchQuery, from, ignoreCase = true)
            if (idx < 0) break
            addStyle(
                style = SpanStyle(
                    background = palette.searchHighlightBg,
                    color = palette.searchHighlightFg,
                    fontWeight = FontWeight.Bold
                ),
                start = idx,
                end = idx + searchQuery.length
            )
            from = idx + searchQuery.length
        }
    }
}

private fun buildPlainSearchLine(
    line: String,
    searchQuery: String,
    palette: ExplorerSemanticColors
): AnnotatedString = buildAnnotatedString {
    withStyle(SpanStyle(color = palette.jsonPunctuation)) {
        append(line)
    }
    if (searchQuery.isNotEmpty()) {
        var from = 0
        while (true) {
            val idx = line.indexOf(searchQuery, from, ignoreCase = true)
            if (idx < 0) break
            addStyle(
                style = SpanStyle(
                    background = palette.searchHighlightBg,
                    color = palette.searchHighlightFg,
                    fontWeight = FontWeight.Bold
                ),
                start = idx,
                end = idx + searchQuery.length
            )
            from = idx + searchQuery.length
        }
    }
}
