package com.nadinee.christmasapi.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Compress
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nadinee.christmasapi.R
import com.nadinee.christmasapi.core.json.JsonProcessor
import com.nadinee.christmasapi.core.json.JsonValidationResult
import com.nadinee.christmasapi.core.model.HeaderPair
import com.nadinee.christmasapi.ui.theme.ExplorerTheme
import com.nadinee.christmasapi.ui.theme.MonoFontFamily

@Composable
fun HeadersEditor(
    headers: List<HeaderPair>,
    onToggleHeader: (String) -> Unit,
    onUpdateHeader: (String, String, String) -> Unit,
    onRemoveHeader: (String) -> Unit,
    onAddHeader: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = ExplorerTheme.colors
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        headers.forEach { header ->
            Surface(
                color = palette.codeBackground,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, palette.borderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 4.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = header.enabled,
                        onCheckedChange = { onToggleHeader(header.id) }
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        CompactMonoField(
                            value = header.key,
                            placeholder = "Header (например, Authorization)",
                            onValueChange = { onUpdateHeader(header.id, it, header.value) }
                        )
                        CompactMonoField(
                            value = header.value,
                            placeholder = "Значение",
                            onValueChange = { onUpdateHeader(header.id, header.key, it) },
                            muted = true
                        )
                    }
                    IconButton(onClick = { onRemoveHeader(header.id) }) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Удалить заголовок",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
        TextButton(
            onClick = onAddHeader,
            modifier = Modifier
                .align(Alignment.Start)
                .testTag("add_header_button")
        ) {
            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Добавить заголовок")
        }
    }
}

@Composable
private fun CompactMonoField(
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
    muted: Boolean = false
) {
    val palette = ExplorerTheme.colors
    Box(modifier = Modifier.fillMaxWidth()) {
        if (value.isEmpty()) {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                color = palette.codeGutter
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodySmall.copy(
                fontFamily = MonoFontFamily,
                color = if (muted) MaterialTheme.colorScheme.onSurfaceVariant else palette.jsonKey
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun BodyEditor(
    body: String,
    supportsBody: Boolean,
    onBodyChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = ExplorerTheme.colors
    if (!supportsBody) {
        Surface(
            color = palette.codeBackground,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, palette.borderSubtle),
            modifier = modifier.fillMaxWidth()
        ) {
            Text(
                text = "Метод GET не отправляет тело запроса. Переключите метод на POST / PUT / PATCH, чтобы добавить JSON.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(14.dp)
            )
        }
        return
    }

    val validation = remember(body) {
        if (body.isBlank()) null else JsonProcessor.parseAndFormat(body)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            when (validation) {
                null -> Text(
                    text = "JSON (необязательно)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                is JsonValidationResult.Valid -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = palette.successColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Валидный JSON (${validation.stats.keyCount} кл.)",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.successColor
                    )
                }
                is JsonValidationResult.Invalid -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.ErrorOutline,
                        contentDescription = null,
                        tint = palette.errorColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = validation.message,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.errorColor,
                        maxLines = 1
                    )
                }
            }

            Row {
                TextButton(
                    onClick = {
                        JsonProcessor.tryPrettyPrint(body)?.let(onBodyChange)
                    },
                    enabled = validation is JsonValidationResult.Valid
                ) {
                    Icon(Icons.Outlined.AutoFixHigh, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Формат")
                }
                TextButton(
                    onClick = {
                        JsonProcessor.tryMinify(body)?.let(onBodyChange)
                    },
                    enabled = validation is JsonValidationResult.Valid
                ) {
                    Icon(Icons.Outlined.Compress, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Сжать")
                }
            }
        }

        Surface(
            color = palette.codeBackground,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(
                1.dp,
                when (validation) {
                    is JsonValidationResult.Invalid -> palette.errorColor.copy(alpha = 0.6f)
                    else -> palette.borderSubtle
                }
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                if (body.isEmpty()) {
                    Text(
                        text = "{\n  \"wish\": \"Happy Holidays\"\n}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = MonoFontFamily,
                            lineHeight = 18.sp
                        ),
                        color = palette.codeGutter
                    )
                }
                BasicTextField(
                    value = body,
                    onValueChange = onBodyChange,
                    minLines = 4,
                    maxLines = 12,
                    textStyle = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = MonoFontFamily,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("request_body_input")
                )
            }
        }
    }
}

@Composable
fun CurlPreviewCard(
    curlCommand: String,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = ExplorerTheme.colors
    Surface(
        color = palette.codeBackground,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, palette.borderSubtle),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "cURL команда",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.goldAccent
                )
                TextButton(onClick = onCopy) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = stringResource(R.string.cd_copy_payload),
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.action_copy))
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = curlCommand,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = MonoFontFamily,
                    fontSize = 11.sp,
                    lineHeight = 17.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
