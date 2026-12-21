package com.nadinee.christmasapi.core.util

import com.nadinee.christmasapi.core.model.ApiRequestDraft
import java.util.Locale


object UrlValidator {
    fun normalize(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ""
        return if (trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true)
        ) {
            trimmed
        } else {
            "https://$trimmed"
        }
    }

    fun validate(raw: String): Result<String> {
        val normalized = normalize(raw)
        if (normalized.isEmpty()) {
            return Result.failure(IllegalArgumentException("Введите URL для отправки запроса."))
        }
        val withoutScheme = normalized.substringAfter("://", "")
        val hostPart = withoutScheme.substringBefore('/').substringBefore('?').substringBefore('#')
        if (hostPart.isBlank() || hostPart.contains(' ')) {
            return Result.failure(IllegalArgumentException("Проверьте адрес сервера: \"$normalized\""))
        }
        return Result.success(normalized)
    }

    fun extractHostAndPath(url: String): Pair<String, String> {
        val withoutScheme = url.substringAfter("://", url)
        val slashIndex = withoutScheme.indexOf('/')
        return if (slashIndex == -1) {
            withoutScheme to "/"
        } else {
            withoutScheme.substring(0, slashIndex) to withoutScheme.substring(slashIndex)
        }
    }
}

object CurlBuilder {
    fun build(draft: ApiRequestDraft): String {
        val url = UrlValidator.normalize(draft.url).ifEmpty { "https://example.com" }
        val parts = mutableListOf<String>()
        parts.add("curl -X ${draft.method.name} \"${escape(url)}\"")
        draft.headers
            .filter { it.enabled && it.key.isNotBlank() }
            .forEach { header ->
                parts.add("  -H \"${escape(header.key.trim())}: ${escape(header.value.trim())}\"")
            }
        if (draft.method.supportsBody && draft.body.isNotBlank()) {
            val singleLine = draft.body.trim().replace("\n", " ")
            parts.add("  -d '${singleLine.replace("'", "'\"'\"'")}'")
        }
        return parts.joinToString(" \\\n")
    }

    private fun escape(value: String): String =
        value.replace("\\", "\\\\").replace("\"", "\\\"")
}

object Formatters {
    fun formatBytes(bytes: Long): String {
        if (bytes < 1024L) return "$bytes Б"
        val kb = bytes / 1024.0
        if (kb < 1024.0) return String.format(Locale.US, "%.1f КБ", kb)
        val mb = kb / 1024.0
        return String.format(Locale.US, "%.2f МБ", mb)
    }

    fun formatDuration(ms: Long): String {
        if (ms < 1000L) return "$ms мс"
        return String.format(Locale.US, "%.2f с", ms / 1000.0)
    }

    fun formatRelativeTime(timestampMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
        val diffSec = ((nowMillis - timestampMillis) / 1000L).coerceAtLeast(0L)
        return when {
            diffSec < 10 -> "только что"
            diffSec < 60 -> "$diffSec с назад"
            diffSec < 3600 -> "${diffSec / 60} мин назад"
            diffSec < 86400 -> "${diffSec / 3600} ч назад"
            else -> "${diffSec / 86400} дн назад"
        }
    }

    fun pluralizeDays(days: Long): String {
        val abs = kotlin.math.abs(days) % 100
        val last = abs % 10
        return when {
            abs in 11..19 -> "$days дней"
            last == 1L -> "$days день"
            last in 2..4 -> "$days дня"
            else -> "$days дней"
        }
    }
}
