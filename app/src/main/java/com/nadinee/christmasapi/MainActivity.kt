package com.nadinee.christmasapi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nadinee.christmasapi.ui.screens.ExplorerScreen
import com.nadinee.christmasapi.ui.screens.HistoryScreen
import com.nadinee.christmasapi.ui.screens.PresetsScreen
import com.nadinee.christmasapi.ui.state.ExplorerTab
import com.nadinee.christmasapi.ui.state.MainViewModel
import com.nadinee.christmasapi.ui.theme.ChristmasApiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel(
                factory = MainViewModel.Factory(application)
            )
            val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()

            SideEffect {
                val style = if (isDarkTheme) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    )
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            ChristmasApiTheme(darkTheme = isDarkTheme) {
                ChristmasApiApp(viewModel = viewModel, isDarkTheme = isDarkTheme)
            }
        }
    }
}

@Composable
private fun ChristmasApiApp(
    viewModel: MainViewModel,
    isDarkTheme: Boolean
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val historyItems by viewModel.historyItems.collectAsStateWithLifecycle()
    val wrapLines by viewModel.wrapLines.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        val message = uiState.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.consumeSnackbar()
    }

    val navItems = listOf(
        Triple(
            ExplorerTab.EXPLORER,
            stringResource(R.string.tab_explorer),
            Icons.Filled.Code to Icons.Outlined.Code
        ),
        Triple(
            ExplorerTab.PRESETS,
            stringResource(R.string.tab_presets),
            Icons.Filled.Explore to Icons.Outlined.Explore
        ),
        Triple(
            ExplorerTab.HISTORY,
            stringResource(R.string.tab_history),
            Icons.Filled.History to Icons.Outlined.History
        )
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 700.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!isWideScreen) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        navItems.forEach { (tab, label, icons) ->
                            val selected = uiState.activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) icons.first else icons.second,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWideScreen) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        navItems.forEach { (tab, label, icons) ->
                            val selected = uiState.activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) icons.first else icons.second,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag("rail_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Crossfade(
                    targetState = uiState.activeTab,
                    label = "screen_crossfade",
                    modifier = Modifier.weight(1f)
                ) { tab ->
                    when (tab) {
                        ExplorerTab.EXPLORER -> ExplorerScreen(
                            uiState = uiState,
                            isDarkTheme = isDarkTheme,
                            wrapLines = wrapLines,
                            isWideScreen = isWideScreen,
                            onToggleTheme = viewModel::toggleDarkTheme,
                            onToggleWrapLines = viewModel::toggleWrapLines,
                            onUrlChange = viewModel::updateUrl,
                            onMethodChange = viewModel::updateMethod,
                            onSend = viewModel::sendRequest,
                            onCancel = viewModel::cancelRequest,
                            onToggleOptions = viewModel::toggleOptionsExpanded,
                            onSelectRequestTab = viewModel::selectRequestConfigTab,
                            onSelectResponseTab = viewModel::selectResponseViewTab,
                            onToggleHeader = viewModel::toggleHeader,
                            onUpdateHeader = viewModel::updateHeader,
                            onAddHeader = viewModel::addHeader,
                            onRemoveHeader = viewModel::removeHeader,
                            onBodyChange = viewModel::updateBody,
                            onApplyPreset = { viewModel.applyPreset(it, autoSend = true) },
                            onApplyPresetById = { viewModel.applyPresetById(it, autoSend = true) },
                            onJsonSearchChange = viewModel::updateJsonSearchQuery,
                            onCopyMessage = viewModel::showMessage
                        )

                        ExplorerTab.PRESETS -> PresetsScreen(
                            onSelectPreset = { viewModel.applyPreset(it, autoSend = true) },
                            onBack = { viewModel.selectTab(ExplorerTab.EXPLORER) }
                        )

                        ExplorerTab.HISTORY -> HistoryScreen(
                            items = historyItems,
                            searchQuery = uiState.historySearchQuery,
                            bookmarksOnly = uiState.historyBookmarksOnly,
                            onSearchChange = viewModel::updateHistorySearchQuery,
                            onToggleBookmarksOnly = viewModel::toggleHistoryBookmarksOnly,
                            onOpenItem = { viewModel.loadFromHistory(it, autoSend = false) },
                            onToggleBookmark = viewModel::toggleBookmark,
                            onDeleteItem = viewModel::deleteHistoryItem,
                            onClearHistory = viewModel::clearHistory,
                            onBack = { viewModel.selectTab(ExplorerTab.EXPLORER) }
                        )
                    }
                }
            }
        }
    }
}
