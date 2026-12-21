package com.nadinee.christmasapi.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nadinee.christmasapi.core.model.PresetCategory
import com.nadinee.christmasapi.core.model.PresetEndpoint
import com.nadinee.christmasapi.core.preset.ChristmasPresets
import com.nadinee.christmasapi.core.util.UrlValidator
import com.nadinee.christmasapi.ui.components.MethodBadge
import com.nadinee.christmasapi.ui.theme.ExplorerTheme
import com.nadinee.christmasapi.ui.theme.MonoFontFamily

@Composable
fun PresetsScreen(
    onSelectPreset: (PresetEndpoint) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val grouped = remember {
        PresetCategory.entries.map { category ->
            category to ChristmasPresets.all.filter { it.category == category }
        }.filter { it.second.isNotEmpty() }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(bottom = 4.dp)) {
                Text(
                    text = "Подборка API",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Реальные открытые эндпоинты без API-ключей. Нажмите, чтобы сразу отправить запрос.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        grouped.forEach { (category, presets) ->
            item(key = "header_${category.name}") {
                Text(
                    text = category.title.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = ExplorerTheme.colors.goldAccent,
                    modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                )
            }
            items(presets, key = { it.id }) { preset ->
                PresetCard(
                    preset = preset,
                    onClick = { onSelectPreset(preset) }
                )
            }
        }
    }
}

@Composable
private fun PresetCard(
    preset: PresetEndpoint,
    onClick: () -> Unit
) {
    val palette = ExplorerTheme.colors
    val (host, path) = remember(preset.url) { UrlValidator.extractHostAndPath(preset.url) }
    val isErrorDemo = preset.id.startsWith("error_")

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("preset_card_${preset.id}"),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            1.dp,
            if (isErrorDemo) palette.errorColor.copy(alpha = 0.35f) else palette.borderSubtle
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MethodBadge(method = preset.method)
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = if (isErrorDemo) palette.errorBg else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = preset.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isErrorDemo) palette.errorColor else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = preset.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = preset.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "$host$path",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                color = palette.jsonKey,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
