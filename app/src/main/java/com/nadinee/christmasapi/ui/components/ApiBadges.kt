package com.nadinee.christmasapi.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DataObject
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nadinee.christmasapi.core.model.ApiResponseData
import com.nadinee.christmasapi.core.model.HttpMethod
import com.nadinee.christmasapi.core.util.Formatters
import com.nadinee.christmasapi.ui.theme.ExplorerTheme
import com.nadinee.christmasapi.ui.theme.MonoFontFamily

@Composable
fun methodColors(method: HttpMethod): Pair<Color, Color> {
    val c = ExplorerTheme.colors
    return when (method) {
        HttpMethod.GET -> c.getColor to c.getBg
        HttpMethod.POST -> c.postColor to c.postBg
        HttpMethod.PUT -> c.putColor to c.putBg
        HttpMethod.PATCH -> c.patchColor to c.patchBg
        HttpMethod.DELETE -> c.deleteColor to c.deleteBg
    }
}

@Composable
fun statusColors(statusCode: Int?): Pair<Color, Color> {
    val c = ExplorerTheme.colors
    return when {
        statusCode == null -> c.errorColor to c.errorBg
        statusCode in 200..299 -> c.successColor to c.successBg
        statusCode in 300..399 -> c.warningColor to c.warningBg
        else -> c.errorColor to c.errorBg
    }
}

@Composable
fun MethodBadge(
    method: HttpMethod,
    modifier: Modifier = Modifier
) {
    val (fg, bg) = methodColors(method)
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.25f))
    ) {
        Text(
            text = method.name,
            color = fg,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold
            ),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun StatusPill(
    statusCode: Int?,
    label: String,
    modifier: Modifier = Modifier
) {
    val (fg, bg) = statusColors(statusCode)
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.30f))
    ) {
        Text(
            text = label,
            color = fg,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.SemiBold
            ),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun ResponseTelemetryStrip(
    response: ApiResponseData,
    modifier: Modifier = Modifier
) {
    val statusLabel = buildString {
        append(response.statusCode)
        if (response.statusMessage.isNotBlank()) {
            append(' ')
            append(response.statusMessage)
        }
    }
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StatusPill(statusCode = response.statusCode, label = statusLabel)
        MetricChip(icon = Icons.Outlined.Schedule, text = Formatters.formatDuration(response.durationMs))
        MetricChip(icon = Icons.Outlined.Storage, text = Formatters.formatBytes(response.sizeBytes))
        MetricChip(
            icon = Icons.Outlined.DataObject,
            text = if (response.isJson) "JSON" else response.contentType.substringBefore(';').ifBlank { "text" }
        )
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(999.dp)
        ) {
            Text(
                text = response.protocol,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun MetricChip(
    icon: ImageVector,
    text: String
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(999.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = text,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}
