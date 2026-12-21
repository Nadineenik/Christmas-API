package com.nadinee.christmasapi.data.repository

import com.nadinee.christmasapi.core.model.ApiRequestDraft
import com.nadinee.christmasapi.core.model.HeaderPair
import com.nadinee.christmasapi.core.model.HttpMethod
import com.nadinee.christmasapi.core.model.RequestUiState
import com.nadinee.christmasapi.data.local.RequestHistoryDao
import com.nadinee.christmasapi.data.local.RequestHistoryEntity
import com.nadinee.christmasapi.data.local.ThemePreferences
import com.nadinee.christmasapi.data.remote.OkHttpApiClient
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

class ApiExplorerRepository(
    private val apiClient: OkHttpApiClient,
    private val historyDao: RequestHistoryDao,
    private val themePreferences: ThemePreferences
) {
    val historyFlow: Flow<List<RequestHistoryEntity>> = historyDao.observeAll()
    val isDarkThemeFlow: Flow<Boolean> = themePreferences.isDarkTheme
    val wrapLinesFlow: Flow<Boolean> = themePreferences.wrapLines

    suspend fun sendRequest(draft: ApiRequestDraft): RequestUiState {
        val result = apiClient.execute(draft)
        val statusCode = when (result) {
            is RequestUiState.Success -> result.response.statusCode
            is RequestUiState.Error -> result.httpResponse?.statusCode
            else -> null
        }
        val durationMs = when (result) {
            is RequestUiState.Success -> result.response.durationMs
            is RequestUiState.Error -> result.durationMs
            else -> 0L
        }
        val sizeBytes = when (result) {
            is RequestUiState.Success -> result.response.sizeBytes
            is RequestUiState.Error -> result.httpResponse?.sizeBytes ?: 0L
            else -> 0L
        }
        val errorKind = if (result is RequestUiState.Error) result.kind.name else null

        if (draft.url.isNotBlank()) {
            historyDao.insert(
                RequestHistoryEntity(
                    method = draft.method.name,
                    url = draft.url.trim(),
                    headersJson = encodeHeaders(draft.headers),
                    body = draft.body,
                    statusCode = statusCode,
                    errorKind = errorKind,
                    durationMs = durationMs,
                    sizeBytes = sizeBytes,
                    timestampMillis = System.currentTimeMillis()
                )
            )
        }
        return result
    }

    suspend fun toggleBookmark(id: Long, current: Boolean) {
        historyDao.setBookmarked(id, !current)
    }

    suspend fun deleteHistoryItem(id: Long) {
        historyDao.deleteById(id)
    }

    suspend fun clearNonBookmarkedHistory() {
        historyDao.clearNonBookmarked()
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        themePreferences.setDarkTheme(enabled)
    }

    suspend fun setWrapLines(enabled: Boolean) {
        themePreferences.setWrapLines(enabled)
    }

    fun historyToDraft(item: RequestHistoryEntity): ApiRequestDraft {
        return ApiRequestDraft(
            method = HttpMethod.fromStringOrDefault(item.method),
            url = item.url,
            headers = decodeHeaders(item.headersJson),
            body = item.body
        )
    }

    private fun encodeHeaders(headers: List<HeaderPair>): String {
        val arr = JSONArray()
        headers.forEach { h ->
            val obj = JSONObject()
                .put("id", h.id)
                .put("key", h.key)
                .put("value", h.value)
                .put("enabled", h.enabled)
            arr.put(obj)
        }
        return arr.toString()
    }

    private fun decodeHeaders(raw: String): List<HeaderPair> {
        if (raw.isBlank()) return ApiRequestDraft.defaultHeaders()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        HeaderPair(
                            id = obj.optString("id", "h_$i"),
                            key = obj.optString("key", ""),
                            value = obj.optString("value", ""),
                            enabled = obj.optBoolean("enabled", true)
                        )
                    )
                }
            }.ifEmpty { ApiRequestDraft.defaultHeaders() }
        } catch (_: Exception) {
            ApiRequestDraft.defaultHeaders()
        }
    }
}
