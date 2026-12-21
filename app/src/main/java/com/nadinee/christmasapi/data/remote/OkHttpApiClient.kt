package com.nadinee.christmasapi.data.remote

import com.nadinee.christmasapi.core.json.JsonProcessor
import com.nadinee.christmasapi.core.model.ApiRequestDraft
import com.nadinee.christmasapi.core.model.ApiResponseData
import com.nadinee.christmasapi.core.model.RequestErrorKind
import com.nadinee.christmasapi.core.model.RequestUiState
import com.nadinee.christmasapi.core.util.UrlValidator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class OkHttpApiClient(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()
) {
    companion object {
        private const val MAX_PREVIEW_BYTES = 512 * 1024L // 512 KB cap to keep UI snappy
    }

    suspend fun execute(draft: ApiRequestDraft): RequestUiState {
        val validated = UrlValidator.validate(draft.url)
        if (validated.isFailure) {
            return RequestUiState.Error(
                kind = RequestErrorKind.INVALID_URL,
                title = "Проверьте URL",
                detail = validated.exceptionOrNull()?.message ?: "Не удалось разобрать адрес.",
                hint = "Адрес должен начинаться с https:// или содержать корректное доменное имя.",
                durationMs = 0L
            )
        }
        val normalizedUrl = validated.getOrThrow()

        val requestBuilder = try {
            Request.Builder().url(normalizedUrl)
        } catch (e: IllegalArgumentException) {
            return RequestUiState.Error(
                kind = RequestErrorKind.INVALID_URL,
                title = "Некорректный адрес",
                detail = e.message ?: "OkHttp отклонил URL.",
                hint = "Убедитесь, что в адресе нет пробелов и запрещённых символов.",
                durationMs = 0L
            )
        }

        var contentTypeHeader: String? = null
        draft.headers
            .filter { it.enabled && it.key.isNotBlank() }
            .forEach { header ->
                val cleanKey = header.key.trim()
                val cleanValue = header.value.trim()
                if (cleanKey.equals("Content-Type", ignoreCase = true)) {
                    contentTypeHeader = cleanValue
                }
                try {
                    requestBuilder.addHeader(cleanKey, cleanValue)
                } catch (_: IllegalArgumentException) {
                    // Ignore malformed header characters gracefully so user can fix
                }
            }

        val bodyBytes = if (draft.method.supportsBody && draft.body.isNotBlank()) {
            val mediaType = (contentTypeHeader ?: "application/json; charset=utf-8").toMediaTypeOrNull()
            draft.body.toRequestBody(mediaType)
        } else if (draft.method.name == "POST" || draft.method.name == "PUT" || draft.method.name == "PATCH") {
            "".toRequestBody(null)
        } else {
            null
        }

        val request = requestBuilder
            .method(draft.method.name, bodyBytes)
            .build()

        val startNanos = System.nanoTime()
        return try {
            val responseData = withContext(Dispatchers.IO) {
                executeCancellable(request, draft, normalizedUrl, startNanos)
            }
            if (responseData.statusCode in 400..599) {
                val hint = when (responseData.statusCode) {
                    400 -> "Проверьте формат параметров или JSON-тело запроса."
                    401, 403 -> "Сервер требует авторизацию или ключ API в заголовках."
                    404 -> "Ресурс по этому адресу не найден на сервере."
                    429 -> "Слишком много запросов подряд — попробуйте позже."
                    in 500..599 -> "Внутренняя ошибка на стороне сервера."
                    else -> "Сервер вернул код ошибки HTTP ${responseData.statusCode}."
                }
                RequestUiState.Error(
                    kind = RequestErrorKind.HTTP_ERROR,
                    title = "HTTP ${responseData.statusCode} ${responseData.statusMessage.ifBlank { "Error" }}",
                    detail = "Сервер ответил за ${responseData.durationMs} мс. Ниже можно изучить тело и заголовки ответа.",
                    hint = hint,
                    durationMs = responseData.durationMs,
                    httpResponse = responseData
                )
            } else {
                RequestUiState.Success(responseData)
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: UnknownHostException) {
            val elapsedMs = (System.nanoTime() - startNanos) / 1_000_000L
            RequestUiState.Error(
                kind = RequestErrorKind.DNS,
                title = "Сервер не найден",
                detail = e.message ?: "Не удалось разрешить доменное имя.",
                hint = "Проверьте написание хоста и подключение к интернету.",
                durationMs = elapsedMs
            )
        } catch (e: SocketTimeoutException) {
            val elapsedMs = (System.nanoTime() - startNanos) / 1_000_000L
            RequestUiState.Error(
                kind = RequestErrorKind.TIMEOUT,
                title = "Истекло время ожидания",
                detail = e.message ?: "Сервер не ответил вовремя.",
                hint = "Попробуйте повторить запрос чуть позже.",
                durationMs = elapsedMs
            )
        } catch (e: SSLException) {
            val elapsedMs = (System.nanoTime() - startNanos) / 1_000_000L
            RequestUiState.Error(
                kind = RequestErrorKind.TLS,
                title = "Ошибка защищённого соединения",
                detail = e.message ?: "Не удалось установить TLS-сессию.",
                hint = "Проверьте сертификат сервера или системную дату устройства.",
                durationMs = elapsedMs
            )
        } catch (e: IOException) {
            val elapsedMs = (System.nanoTime() - startNanos) / 1_000_000L
            RequestUiState.Error(
                kind = RequestErrorKind.NETWORK,
                title = "Ошибка сети",
                detail = e.message ?: "Не удалось выполнить HTTP-запрос.",
                hint = "Убедитесь, что устройство онлайн и адрес доступен.",
                durationMs = elapsedMs
            )
        } catch (e: Exception) {
            val elapsedMs = (System.nanoTime() - startNanos) / 1_000_000L
            RequestUiState.Error(
                kind = RequestErrorKind.UNKNOWN,
                title = "Неожиданный сбой",
                detail = e.message ?: e::class.java.simpleName,
                hint = "Попробуйте изменить параметры запроса и отправить его снова.",
                durationMs = elapsedMs
            )
        }
    }

    private suspend fun executeCancellable(
        request: Request,
        draft: ApiRequestDraft,
        normalizedUrl: String,
        startNanos: Long
    ): ApiResponseData = suspendCancellableCoroutine { continuation ->
        val call = client.newCall(request)
        continuation.invokeOnCancellation {
            call.cancel()
        }
        call.enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                if (continuation.isActive) {
                    continuation.resumeWithException(e)
                }
            }

            override fun onResponse(call: Call, response: Response) {
                response.use { res ->
                    val elapsedMs = ((System.nanoTime() - startNanos) / 1_000_000L).coerceAtLeast(1L)
                    val contentType = res.header("Content-Type").orEmpty()
                    val bodySource = res.body
                    val rawBytes = try {
                        if (bodySource == null) {
                            ByteArray(0)
                        } else {
                            val source = bodySource.source()
                            source.request(MAX_PREVIEW_BYTES + 1)
                            val available = minOf(source.buffer.size, MAX_PREVIEW_BYTES)
                            source.buffer.readByteArray(available)
                        }
                    } catch (_: IOException) {
                        ByteArray(0)
                    }

                    val reportedLength = bodySource?.contentLength()?.takeIf { it >= 0 } ?: rawBytes.size.toLong()
                    val rawBody = String(rawBytes, Charsets.UTF_8)
                    val looksLikeJson = contentType.contains("json", ignoreCase = true) ||
                            rawBody.trimStart().let { it.startsWith("{") || it.startsWith("[") }
                    val pretty = if (looksLikeJson && rawBody.isNotBlank()) {
                        JsonProcessor.tryPrettyPrint(rawBody)
                    } else {
                        null
                    }
                    val headersList = res.headers.names()
                        .sorted()
                        .flatMap { name -> res.headers.values(name).map { name to it } }

                    val data = ApiResponseData(
                        requestUrl = normalizedUrl,
                        method = draft.method,
                        statusCode = res.code,
                        statusMessage = res.message,
                        protocol = res.protocol.toString().uppercase(),
                        durationMs = elapsedMs,
                        sizeBytes = maxOf(reportedLength, rawBytes.size.toLong()),
                        contentType = contentType.ifBlank { "text/plain" },
                        rawBody = rawBody,
                        prettyJson = pretty,
                        isJson = pretty != null,
                        headers = headersList,
                        timestampMillis = System.currentTimeMillis()
                    )
                    if (continuation.isActive) {
                        continuation.resume(data)
                    }
                }
            }
        })
    }
}
