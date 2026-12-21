package com.nadinee.christmasapi.ui.state

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nadinee.christmasapi.core.model.ApiRequestDraft
import com.nadinee.christmasapi.core.model.HeaderPair
import com.nadinee.christmasapi.core.model.HttpMethod
import com.nadinee.christmasapi.core.model.PresetEndpoint
import com.nadinee.christmasapi.core.model.RequestUiState
import com.nadinee.christmasapi.core.preset.ChristmasPresets
import com.nadinee.christmasapi.data.local.ExplorerDatabase
import com.nadinee.christmasapi.data.local.RequestHistoryEntity
import com.nadinee.christmasapi.data.local.ThemePreferences
import com.nadinee.christmasapi.data.remote.OkHttpApiClient
import com.nadinee.christmasapi.data.repository.ApiExplorerRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

enum class ExplorerTab {
    EXPLORER,
    PRESETS,
    HISTORY
}

enum class RequestConfigTab {
    HEADERS,
    BODY,
    CURL
}

enum class ResponseViewTab {
    JSON,
    HEADERS,
    RAW
}

data class MainUiState(
    val activeTab: ExplorerTab = ExplorerTab.EXPLORER,
    val draft: ApiRequestDraft = ApiRequestDraft(
        method = ChristmasPresets.all.first().method,
        url = ChristmasPresets.all.first().url,
        headers = ChristmasPresets.all.first().headers.mapIndexed { idx, (k, v) ->
            HeaderPair(id = "init_$idx", key = k, value = v, enabled = true)
        },
        body = ChristmasPresets.all.first().body
    ),
    val requestState: RequestUiState = RequestUiState.Idle,
    val optionsExpanded: Boolean = false,
    val requestConfigTab: RequestConfigTab = RequestConfigTab.HEADERS,
    val responseViewTab: ResponseViewTab = ResponseViewTab.JSON,
    val jsonSearchQuery: String = "",
    val historySearchQuery: String = "",
    val historyBookmarksOnly: Boolean = false,
    val selectedPresetId: String? = ChristmasPresets.all.first().id,
    val snackbarMessage: String? = null
)

class MainViewModel(
    private val repository: ApiExplorerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    val historyItems: StateFlow<List<RequestHistoryEntity>> = repository.historyFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val isDarkTheme: StateFlow<Boolean> = repository.isDarkThemeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val wrapLines: StateFlow<Boolean> = repository.wrapLinesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private var activeRequestJob: Job? = null

    fun selectTab(tab: ExplorerTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun updateUrl(url: String) {
        _uiState.update {
            it.copy(
                draft = it.draft.copy(url = url),
                selectedPresetId = null
            )
        }
    }

    fun updateMethod(method: HttpMethod) {
        _uiState.update {
            it.copy(
                draft = it.draft.copy(method = method),
                requestConfigTab = if (method.supportsBody && it.optionsExpanded) {
                    it.requestConfigTab
                } else {
                    it.requestConfigTab
                }
            )
        }
    }

    fun toggleOptionsExpanded() {
        _uiState.update { it.copy(optionsExpanded = !it.optionsExpanded) }
    }

    fun selectRequestConfigTab(tab: RequestConfigTab) {
        _uiState.update { it.copy(requestConfigTab = tab, optionsExpanded = true) }
    }

    fun selectResponseViewTab(tab: ResponseViewTab) {
        _uiState.update { it.copy(responseViewTab = tab) }
    }

    fun updateJsonSearchQuery(query: String) {
        _uiState.update { it.copy(jsonSearchQuery = query) }
    }

    fun updateHistorySearchQuery(query: String) {
        _uiState.update { it.copy(historySearchQuery = query) }
    }

    fun toggleHistoryBookmarksOnly() {
        _uiState.update { it.copy(historyBookmarksOnly = !it.historyBookmarksOnly) }
    }

    fun toggleHeader(id: String) {
        _uiState.update { state ->
            state.copy(
                draft = state.draft.copy(
                    headers = state.draft.headers.map {
                        if (it.id == id) it.copy(enabled = !it.enabled) else it
                    }
                )
            )
        }
    }

    fun updateHeader(id: String, key: String, value: String) {
        _uiState.update { state ->
            state.copy(
                draft = state.draft.copy(
                    headers = state.draft.headers.map {
                        if (it.id == id) it.copy(key = key, value = value) else it
                    }
                )
            )
        }
    }

    fun addHeader() {
        _uiState.update { state ->
            val newHeader = HeaderPair(
                id = UUID.randomUUID().toString(),
                key = "",
                value = "",
                enabled = true
            )
            state.copy(draft = state.draft.copy(headers = state.draft.headers + newHeader))
        }
    }

    fun removeHeader(id: String) {
        _uiState.update { state ->
            state.copy(
                draft = state.draft.copy(
                    headers = state.draft.headers.filterNot { it.id == id }
                )
            )
        }
    }

    fun updateBody(body: String) {
        _uiState.update { state ->
            state.copy(draft = state.draft.copy(body = body))
        }
    }

    fun applyPreset(preset: PresetEndpoint, autoSend: Boolean = true) {
        val headers = preset.headers.mapIndexed { idx, (k, v) ->
            HeaderPair(id = "${preset.id}_$idx", key = k, value = v, enabled = true)
        }
        val newDraft = ApiRequestDraft(
            method = preset.method,
            url = preset.url,
            headers = headers,
            body = preset.body
        )
        _uiState.update {
            it.copy(
                draft = newDraft,
                selectedPresetId = preset.id,
                activeTab = ExplorerTab.EXPLORER,
                jsonSearchQuery = "",
                optionsExpanded = preset.method.supportsBody && preset.body.isNotBlank(),
                requestConfigTab = if (preset.method.supportsBody && preset.body.isNotBlank()) {
                    RequestConfigTab.BODY
                } else {
                    RequestConfigTab.HEADERS
                }
            )
        }
        if (autoSend) {
            sendRequest()
        }
    }

    fun applyPresetById(id: String, autoSend: Boolean = true) {
        ChristmasPresets.all.firstOrNull { it.id == id }?.let { applyPreset(it, autoSend) }
    }

    fun loadFromHistory(item: RequestHistoryEntity, autoSend: Boolean = false) {
        val draft = repository.historyToDraft(item)
        _uiState.update {
            it.copy(
                draft = draft,
                selectedPresetId = null,
                activeTab = ExplorerTab.EXPLORER,
                jsonSearchQuery = ""
            )
        }
        if (autoSend) {
            sendRequest()
        } else {
            showMessage("Запрос загружен из истории")
        }
    }

    fun sendRequest() {
        activeRequestJob?.cancel()
        val currentDraft = _uiState.value.draft
        _uiState.update {
            it.copy(
                requestState = RequestUiState.Loading(
                    method = currentDraft.method,
                    url = currentDraft.url.trim(),
                    startedAtMillis = System.currentTimeMillis()
                ),
                jsonSearchQuery = "",
                responseViewTab = ResponseViewTab.JSON
            )
        }
        activeRequestJob = viewModelScope.launch {
            try {
                val result = repository.sendRequest(currentDraft)
                _uiState.update { it.copy(requestState = result) }
            } catch (_: CancellationException) {
                _uiState.update {
                    it.copy(
                        requestState = RequestUiState.Idle,
                        snackbarMessage = "Запрос отменён"
                    )
                }
            }
        }
    }

    fun cancelRequest() {
        activeRequestJob?.cancel()
        activeRequestJob = null
    }

    fun toggleBookmark(item: RequestHistoryEntity) {
        viewModelScope.launch {
            repository.toggleBookmark(item.id, item.isBookmarked)
        }
    }

    fun deleteHistoryItem(item: RequestHistoryEntity) {
        viewModelScope.launch {
            repository.deleteHistoryItem(item.id)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearNonBookmarkedHistory()
            showMessage("История очищена (избранное сохранено)")
        }
    }

    fun toggleDarkTheme() {
        val next = !isDarkTheme.value
        viewModelScope.launch {
            repository.setDarkTheme(next)
        }
    }

    fun toggleWrapLines() {
        val next = !wrapLines.value
        viewModelScope.launch {
            repository.setWrapLines(next)
        }
    }

    fun showMessage(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val db = ExplorerDatabase.getInstance(application)
            val prefs = ThemePreferences(application)
            val repo = ApiExplorerRepository(
                apiClient = OkHttpApiClient(),
                historyDao = db.historyDao(),
                themePreferences = prefs
            )
            return MainViewModel(repo) as T
        }
    }
}
