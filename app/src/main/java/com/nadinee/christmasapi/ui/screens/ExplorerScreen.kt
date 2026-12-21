package com.nadinee.christmasapi.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.automirrored.outlined.WrapText
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.nadinee.christmasapi.R
import com.nadinee.christmasapi.core.json.JsonProcessor
import com.nadinee.christmasapi.core.json.JsonValidationResult
import com.nadinee.christmasapi.core.model.ApiResponseData
import com.nadinee.christmasapi.core.model.HttpMethod
import com.nadinee.christmasapi.core.model.PresetEndpoint
import com.nadinee.christmasapi.core.model.RequestUiState
import com.nadinee.christmasapi.core.preset.ChristmasPresets
import com.nadinee.christmasapi.core.util.CurlBuilder
import com.nadinee.christmasapi.core.util.Formatters
import com.nadinee.christmasapi.ui.components.BodyEditor
import com.nadinee.christmasapi.ui.components.CurlPreviewCard
import com.nadinee.christmasapi.ui.components.ErrorResponseBanner
import com.nadinee.christmasapi.ui.components.HeadersEditor
import com.nadinee.christmasapi.ui.components.IdleResponseCard
import com.nadinee.christmasapi.ui.components.JsonSyntaxViewer
import com.nadinee.christmasapi.ui.components.LoadingResponseCard
import com.nadinee.christmasapi.ui.components.MethodBadge
import com.nadinee.christmasapi.ui.components.ResponseTelemetryStrip
import com.nadinee.christmasapi.ui.components.methodColors
import com.nadinee.christmasapi.ui.state.MainUiState
import com.nadinee.christmasapi.ui.state.RequestConfigTab
import com.nadinee.christmasapi.ui.state.ResponseViewTab
import com.nadinee.christmasapi.ui.theme.ExplorerTheme
import com.nadinee.christmasapi.ui.theme.MonoFontFamily
import java.util.Calendar

@Composable
fun ExplorerScreen(
    uiState: MainUiState,
    isDarkTheme: Boolean,
    wrapLines: Boolean,
    isWideScreen: Boolean,
    onToggleTheme: () -> Unit,
    onToggleWrapLines: () -> Unit,
    onUrlChange: (String) -> Unit,
    onMethodChange: (HttpMethod) -> Unit,
    onSend: () -> Unit,
    onCancel: () -> Unit,
    onToggleOptions: () -> Unit,
    onSelectRequestTab: (RequestConfigTab) -> Unit,
    onSelectResponseTab: (ResponseViewTab) -> Unit,
    onToggleHeader: (String) -> Unit,
    onUpdateHeader: (String, String, String) -> Unit,
    onAddHeader: () -> Unit,
    onRemoveHeader: (String) -> Unit,
    onBodyChange: (String) -> Unit,
    onApplyPreset: (PresetEndpoint) -> Unit,
    onApplyPresetById: (String) -> Unit,
    onJsonSearchChange: (String) -> Unit,
    onCopyMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    fun copyText(label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
        onCopyMessage(context.getString(R.string.action_copied))
    }

    val isLoading = uiState.requestState is RequestUiState.Loading

    if (isWideScreen) {
        Column(modifier = modifier.fillMaxSize()) {
            FestiveHeroHeader(
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                compact = true
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                LazyColumn(
                    modifier = Modifier.weight(0.46f),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        QuickPresetStrip(
                            selectedId = uiState.selectedPresetId,
                            onSelectPreset = onApplyPreset
                        )
                    }
                    item {
                        RequestComposerCard(
                            uiState = uiState,
                            isLoading = isLoading,
                            onUrlChange = onUrlChange,
                            onMethodChange = onMethodChange,
                            onSend = onSend,
                            onCancel = onCancel,
                            onToggleOptions = onToggleOptions,
                            onSelectRequestTab = onSelectRequestTab,
                            onToggleHeader = onToggleHeader,
                            onUpdateHeader = onUpdateHeader,
                            onAddHeader = onAddHeader,
                            onRemoveHeader = onRemoveHeader,
                            onBodyChange = onBodyChange,
                            onCopyCurl = { copyText("cURL", CurlBuilder.build(uiState.draft)) }
                        )
                    }
                }
                LazyColumn(
                    modifier = Modifier.weight(0.54f),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        ResponsePane(
                            requestState = uiState.requestState,
                            responseTab = uiState.responseViewTab,
                            wrapLines = wrapLines,
                            searchQuery = uiState.jsonSearchQuery,
                            onSelectTab = onSelectResponseTab,
                            onToggleWrap = onToggleWrapLines,
                            onSearchChange = onJsonSearchChange,
                            onRetry = onSend,
                            onCancel = onCancel,
                            onCopyResponse = { text -> copyText("Response", text) },
                            onTryLapland = { onApplyPresetById("lapland_weather") },
                            onTryError = { onApplyPresetById("error_404") }
                        )
                    }
                }
            }
        }
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                FestiveHeroHeader(
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = onToggleTheme,
                    compact = false
                )
            }
            item {
                QuickPresetStrip(
                    selectedId = uiState.selectedPresetId,
                    onSelectPreset = onApplyPreset,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            item {
                RequestComposerCard(
                    uiState = uiState,
                    isLoading = isLoading,
                    onUrlChange = onUrlChange,
                    onMethodChange = onMethodChange,
                    onSend = onSend,
                    onCancel = onCancel,
                    onToggleOptions = onToggleOptions,
                    onSelectRequestTab = onSelectRequestTab,
                    onToggleHeader = onToggleHeader,
                    onUpdateHeader = onUpdateHeader,
                    onAddHeader = onAddHeader,
                    onRemoveHeader = onRemoveHeader,
                    onBodyChange = onBodyChange,
                    onCopyCurl = { copyText("cURL", CurlBuilder.build(uiState.draft)) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            item {
                ResponsePane(
                    requestState = uiState.requestState,
                    responseTab = uiState.responseViewTab,
                    wrapLines = wrapLines,
                    searchQuery = uiState.jsonSearchQuery,
                    onSelectTab = onSelectResponseTab,
                    onToggleWrap = onToggleWrapLines,
                    onSearchChange = onJsonSearchChange,
                    onRetry = onSend,
                    onCancel = onCancel,
                    onCopyResponse = { text -> copyText("Response", text) },
                    onTryLapland = { onApplyPresetById("lapland_weather") },
                    onTryError = { onApplyPresetById("error_404") },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun FestiveHeroHeader(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    compact: Boolean
) {
    val palette = ExplorerTheme.colors
    val daysLeft = remember { computeDaysToChristmas() }
    val countdownLabel = when {
        daysLeft == 0L -> "С Рождеством!"
        daysLeft > 0L -> "До 25 дек: ${Formatters.pluralizeDays(daysLeft)}"
        else -> "Зимний сезон API"
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = if (compact) 8.dp else 10.dp)
            .clip(RoundedCornerShape(22.dp))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_winter_header_1797859963004),
            contentDescription = stringResource(R.string.cd_snow_background),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .matchParentSize()
        )
        // Editorial scrim ensuring high contrast text in both dark and light modes
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xE80C1513),
                            Color(0xB80E1E1A),
                            Color(0x700E1E1A)
                        )
                    )
                )
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = if (compact) 14.dp else 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = Color(0xFF423113),
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, Color(0xFFE8B85D).copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AcUnit,
                                contentDescription = null,
                                tint = Color(0xFFE8B85D),
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.brand_day_badge),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color(0xFFE8B85D)
                            )
                        }
                    }
                    Text(
                        text = countdownLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF67D4B8)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Christmas API",
                    style = if (compact) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.headlineLarge,
                    color = Color(0xFFEEF3F1)
                )
                Text(
                    text = "Запросы, JSON-инспектор, загрузка и ошибки",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFAEC2BC)
                )
            }

            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier.testTag("toggle_theme_button")
            ) {
                Surface(
                    color = Color(0x401C2F2A),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, palette.goldAccent.copy(alpha = 0.35f)),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                            contentDescription = stringResource(R.string.cd_toggle_theme),
                            tint = Color(0xFFE8B85D),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickPresetStrip(
    selectedId: String?,
    onSelectPreset: (PresetEndpoint) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ChristmasPresets.quickChips.forEach { preset ->
            val selected = preset.id == selectedId
            val isErrorPreset = preset.id.startsWith("error_")
            FilterChip(
                selected = selected,
                onClick = { onSelectPreset(preset) },
                label = {
                    Text(
                        text = preset.shortTitle,
                        style = MaterialTheme.typography.labelLarge
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = if (isErrorPreset) {
                        ExplorerTheme.colors.errorBg
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    selectedLabelColor = if (isErrorPreset) {
                        ExplorerTheme.colors.errorColor
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                ),
                modifier = Modifier.testTag("preset_chip_${preset.id}")
            )
        }
    }
}

@Composable
private fun RequestComposerCard(
    uiState: MainUiState,
    isLoading: Boolean,
    onUrlChange: (String) -> Unit,
    onMethodChange: (HttpMethod) -> Unit,
    onSend: () -> Unit,
    onCancel: () -> Unit,
    onToggleOptions: () -> Unit,
    onSelectRequestTab: (RequestConfigTab) -> Unit,
    onToggleHeader: (String) -> Unit,
    onUpdateHeader: (String, String, String) -> Unit,
    onAddHeader: () -> Unit,
    onRemoveHeader: (String) -> Unit,
    onBodyChange: (String) -> Unit,
    onCopyCurl: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = ExplorerTheme.colors
    var methodMenuOpen by remember { mutableStateOf(false) }
    val (methodFg, methodBg) = methodColors(uiState.draft.method)

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, palette.borderSubtle)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Method selector + URL input
            Surface(
                color = palette.codeBackground,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, palette.borderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box {
                        Row(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { methodMenuOpen = true }
                                .padding(start = 12.dp, end = 6.dp, top = 12.dp, bottom = 12.dp)
                                .testTag("method_selector_button"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = methodBg,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = uiState.draft.method.name,
                                    color = methodFg,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Icon(
                                imageVector = Icons.Outlined.ArrowDropDown,
                                contentDescription = stringResource(R.string.cd_select_method),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = methodMenuOpen,
                            onDismissRequest = { methodMenuOpen = false }
                        ) {
                            HttpMethod.entries.forEach { method ->
                                DropdownMenuItem(
                                    text = { MethodBadge(method = method) },
                                    onClick = {
                                        onMethodChange(method)
                                        methodMenuOpen = false
                                    }
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (uiState.draft.url.isEmpty()) {
                            Text(
                                text = stringResource(R.string.url_placeholder),
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                                color = palette.codeGutter,
                                maxLines = 1
                            )
                        }
                        BasicTextField(
                            value = uiState.draft.url,
                            onValueChange = onUrlChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = MonoFontFamily,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Uri,
                                imeAction = ImeAction.Send
                            ),
                            keyboardActions = KeyboardActions(onSend = { onSend() }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("url_input")
                        )
                    }

                    if (uiState.draft.url.isNotEmpty()) {
                        IconButton(onClick = { onUrlChange("") }) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = stringResource(R.string.cd_clear_url),
                                tint = palette.codeGutter,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Primary action bar: Parameters toggle + Send/Cancel button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val activeHeaderCount = uiState.draft.headers.count { it.enabled && it.key.isNotBlank() }
                TextButton(
                    onClick = onToggleOptions,
                    modifier = Modifier.testTag("toggle_options_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = stringResource(R.string.cd_toggle_options),
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (uiState.draft.method.supportsBody && uiState.draft.body.isNotBlank()) {
                            "Headers ($activeHeaderCount) • Body"
                        } else {
                            "Headers ($activeHeaderCount) • cURL"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = if (uiState.optionsExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }

                if (isLoading) {
                    Button(
                        onClick = onCancel,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.errorColor,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("cancel_top_button")
                    ) {
                        Icon(Icons.Outlined.Stop, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.action_cancel))
                    }
                } else {
                    Button(
                        onClick = onSend,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("send_request_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Send,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.action_send))
                    }
                }
            }

            AnimatedVisibility(
                visible = uiState.optionsExpanded,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    HorizontalDivider(color = palette.borderSubtle)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            RequestConfigTab.HEADERS to stringResource(R.string.request_headers_tab),
                            RequestConfigTab.BODY to stringResource(R.string.request_body_tab),
                            RequestConfigTab.CURL to stringResource(R.string.request_curl_tab)
                        ).forEach { (tab, title) ->
                            FilterChip(
                                selected = uiState.requestConfigTab == tab,
                                onClick = { onSelectRequestTab(tab) },
                                label = { Text(title) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    when (uiState.requestConfigTab) {
                        RequestConfigTab.HEADERS -> HeadersEditor(
                            headers = uiState.draft.headers,
                            onToggleHeader = onToggleHeader,
                            onUpdateHeader = onUpdateHeader,
                            onRemoveHeader = onRemoveHeader,
                            onAddHeader = onAddHeader
                        )
                        RequestConfigTab.BODY -> BodyEditor(
                            body = uiState.draft.body,
                            supportsBody = uiState.draft.method.supportsBody,
                            onBodyChange = onBodyChange
                        )
                        RequestConfigTab.CURL -> CurlPreviewCard(
                            curlCommand = remember(uiState.draft) { CurlBuilder.build(uiState.draft) },
                            onCopy = onCopyCurl
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ResponsePane(
    requestState: RequestUiState,
    responseTab: ResponseViewTab,
    wrapLines: Boolean,
    searchQuery: String,
    onSelectTab: (ResponseViewTab) -> Unit,
    onToggleWrap: () -> Unit,
    onSearchChange: (String) -> Unit,
    onRetry: () -> Unit,
    onCancel: () -> Unit,
    onCopyResponse: (String) -> Unit,
    onTryLapland: () -> Unit,
    onTryError: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (requestState) {
        RequestUiState.Idle -> IdleResponseCard(
            onTryPreset = onTryLapland,
            onTryError = onTryError,
            modifier = modifier
        )

        is RequestUiState.Loading -> LoadingResponseCard(
            state = requestState,
            onCancel = onCancel,
            modifier = modifier
        )

        is RequestUiState.Success -> ResponseDataCard(
            response = requestState.response,
            responseTab = responseTab,
            wrapLines = wrapLines,
            searchQuery = searchQuery,
            onSelectTab = onSelectTab,
            onToggleWrap = onToggleWrap,
            onSearchChange = onSearchChange,
            onCopy = onCopyResponse,
            modifier = modifier
        )

        is RequestUiState.Error -> Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ErrorResponseBanner(error = requestState, onRetry = onRetry)
            requestState.httpResponse?.let { httpRes ->
                ResponseDataCard(
                    response = httpRes,
                    responseTab = responseTab,
                    wrapLines = wrapLines,
                    searchQuery = searchQuery,
                    onSelectTab = onSelectTab,
                    onToggleWrap = onToggleWrap,
                    onSearchChange = onSearchChange,
                    onCopy = onCopyResponse
                )
            }
        }
    }
}

@Composable
private fun ResponseDataCard(
    response: ApiResponseData,
    responseTab: ResponseViewTab,
    wrapLines: Boolean,
    searchQuery: String,
    onSelectTab: (ResponseViewTab) -> Unit,
    onToggleWrap: () -> Unit,
    onSearchChange: (String) -> Unit,
    onCopy: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = ExplorerTheme.colors
    val jsonStats = remember(response.prettyJson) {
        response.prettyJson?.let {
            (JsonProcessor.parseAndFormat(it) as? JsonValidationResult.Valid)?.stats
        }
    }

    val payloadToCopy = when (responseTab) {
        ResponseViewTab.JSON -> response.prettyJson ?: response.rawBody
        ResponseViewTab.RAW -> response.rawBody
        ResponseViewTab.HEADERS -> response.headers.joinToString("\n") { "${it.first}: ${it.second}" }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("response_data_card"),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, palette.borderSubtle)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            ResponseTelemetryStrip(response = response)

            if (jsonStats != null && responseTab == ResponseViewTab.JSON) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Объекты: ${jsonStats.objectCount}  •  Массивы: ${jsonStats.arrayCount}  •  Ключи: ${jsonStats.keyCount}  •  Строк: ${jsonStats.lineCount}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        ResponseViewTab.JSON to stringResource(R.string.response_json_tab),
                        ResponseViewTab.RAW to stringResource(R.string.response_raw_tab),
                        ResponseViewTab.HEADERS to "${stringResource(R.string.response_headers_tab)} (${response.headers.size})"
                    ).forEach { (tab, label) ->
                        FilterChip(
                            selected = responseTab == tab,
                            onClick = { onSelectTab(tab) },
                            label = { Text(label, style = MaterialTheme.typography.labelLarge) }
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (responseTab != ResponseViewTab.HEADERS) {
                        IconButton(onClick = onToggleWrap) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.WrapText,
                                contentDescription = stringResource(R.string.cd_wrap_lines),
                                tint = if (wrapLines) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = { onCopy(payloadToCopy) },
                        modifier = Modifier.testTag("copy_response_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = stringResource(R.string.cd_copy_payload),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            when (responseTab) {
                ResponseViewTab.JSON -> JsonSyntaxViewer(
                    content = response.prettyJson ?: response.rawBody,
                    isJson = response.isJson,
                    wrapLines = wrapLines,
                    searchQuery = searchQuery,
                    onSearchQueryChange = onSearchChange
                )
                ResponseViewTab.RAW -> JsonSyntaxViewer(
                    content = response.rawBody,
                    isJson = false,
                    wrapLines = wrapLines,
                    searchQuery = searchQuery,
                    onSearchQueryChange = onSearchChange
                )
                ResponseViewTab.HEADERS -> ResponseHeadersTable(headers = response.headers)
            }
        }
    }
}

@Composable
private fun ResponseHeadersTable(headers: List<Pair<String, String>>) {
    val palette = ExplorerTheme.colors
    Surface(
        color = palette.codeBackground,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, palette.borderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            if (headers.isEmpty()) {
                Text(
                    text = "Заголовки ответа отсутствуют",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.codeGutter
                )
            } else {
                headers.forEachIndexed { idx, (key, value) ->
                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        Text(
                            text = key,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = palette.jsonKey
                        )
                        Text(
                            text = value,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (idx < headers.lastIndex) {
                        HorizontalDivider(color = palette.borderSubtle)
                    }
                }
            }
        }
    }
}

private fun computeDaysToChristmas(): Long {
    val now = Calendar.getInstance()
    val target = Calendar.getInstance().apply {
        set(Calendar.MONTH, Calendar.DECEMBER)
        set(Calendar.DAY_OF_MONTH, 25)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    if (now.get(Calendar.MONTH) == Calendar.DECEMBER && now.get(Calendar.DAY_OF_MONTH) == 25) {
        return 0L
    }
    if (now.after(target)) {
        return -1L
    }
    val diffMs = target.timeInMillis - now.timeInMillis
    return (diffMs / (1000L * 60L * 60L * 24L)) + 1L
}
