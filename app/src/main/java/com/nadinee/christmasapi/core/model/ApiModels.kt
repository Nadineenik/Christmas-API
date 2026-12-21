package com.nadinee.christmasapi.core.model

/**
 * Pure Kotlin domain models (KMP-ready, no Android framework dependencies).
 */
enum class HttpMethod(val supportsBody: Boolean) {
    GET(false),
    POST(true),
    PUT(true),
    PATCH(true),
    DELETE(true);

    companion object {
        fun fromStringOrDefault(value: String): HttpMethod =
            entries.firstOrNull { it.name.equals(value.trim(), ignoreCase = true) } ?: GET
    }
}

data class HeaderPair(
    val id: String,
    val key: String,
    val value: String,
    val enabled: Boolean = true
)

data class ApiRequestDraft(
    val method: HttpMethod = HttpMethod.GET,
    val url: String = "",
    val headers: List<HeaderPair> = defaultHeaders(),
    val body: String = ""
) {
    companion object {
        fun defaultHeaders(): List<HeaderPair> = listOf(
            HeaderPair(id = "h_accept", key = "Accept", value = "application/json", enabled = true),
            HeaderPair(id = "h_agent", key = "User-Agent", value = "ChristmasAPIExplorer/1.0", enabled = true)
        )
    }
}

data class ApiResponseData(
    val requestUrl: String,
    val method: HttpMethod,
    val statusCode: Int,
    val statusMessage: String,
    val protocol: String,
    val durationMs: Long,
    val sizeBytes: Long,
    val contentType: String,
    val rawBody: String,
    val prettyJson: String?,
    val isJson: Boolean,
    val headers: List<Pair<String, String>>,
    val timestampMillis: Long
) {
    val isSuccess: Boolean get() = statusCode in 200..299
    val isRedirect: Boolean get() = statusCode in 300..399
    val isClientError: Boolean get() = statusCode in 400..499
    val isServerError: Boolean get() = statusCode in 500..599
}

enum class RequestErrorKind(val label: String) {
    INVALID_URL("Некорректный URL"),
    DNS("Сервер не найден"),
    TIMEOUT("Тайм-аут соединения"),
    NETWORK("Нет связи"),
    TLS("Ошибка TLS/SSL"),
    CANCELLED("Отменено"),
    HTTP_ERROR("Ошибка HTTP"),
    UNKNOWN("Неизвестная ошибка")
}

sealed interface RequestUiState {
    data object Idle : RequestUiState
    data class Loading(
        val method: HttpMethod,
        val url: String,
        val startedAtMillis: Long
    ) : RequestUiState

    data class Success(
        val response: ApiResponseData
    ) : RequestUiState

    data class Error(
        val kind: RequestErrorKind,
        val title: String,
        val detail: String,
        val hint: String,
        val durationMs: Long,
        val httpResponse: ApiResponseData? = null
    ) : RequestUiState
}

enum class PresetCategory(val title: String) {
    HOLIDAYS("Праздники"),
    WINTER("Зима и погода"),
    FUN("Юмор"),
    DEBUG("POST и ошибки")
}

data class PresetEndpoint(
    val id: String,
    val shortTitle: String,
    val title: String,
    val subtitle: String,
    val category: PresetCategory,
    val method: HttpMethod,
    val url: String,
    val headers: List<Pair<String, String>> = listOf("Accept" to "application/json"),
    val body: String = "",
    val badge: String
)
