package com.nadinee.christmasapi.core.json

/**
 * Pure Kotlin JSON parser, formatter, validator, and syntax tokenizer (no Android dependencies).
 * Designed to live seamlessly inside a Kotlin Multiplatform commonMain source set.
 */
enum class JsonTokenType {
    KEY,
    STRING,
    NUMBER,
    BOOLEAN,
    NULL,
    PUNCTUATION,
    PLAIN
}

data class JsonToken(
    val text: String,
    val type: JsonTokenType
)

data class JsonStats(
    val objectCount: Int,
    val arrayCount: Int,
    val keyCount: Int,
    val maxDepth: Int,
    val lineCount: Int
)

sealed interface JsonValidationResult {
    data class Valid(val pretty: String, val minified: String, val stats: JsonStats) : JsonValidationResult
    data class Invalid(val message: String, val position: Int) : JsonValidationResult
}

object JsonProcessor {

    fun parseAndFormat(input: String, indentSize: Int = 2): JsonValidationResult {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) {
            return JsonValidationResult.Invalid("Пустое тело JSON", 0)
        }
        return try {
            val parser = RecursiveParser(trimmed)
            val node = parser.parse()
            val statsBuilder = StatsAccumulator()
            collectStats(node, depth = 1, acc = statsBuilder)
            val pretty = buildString { writePretty(node, this, 0, " ".repeat(indentSize)) }
            val minified = buildString { writeMinified(node, this) }
            val lines = pretty.count { it == '\n' } + 1
            JsonValidationResult.Valid(
                pretty = pretty,
                minified = minified,
                stats = JsonStats(
                    objectCount = statsBuilder.objects,
                    arrayCount = statsBuilder.arrays,
                    keyCount = statsBuilder.keys,
                    maxDepth = statsBuilder.maxDepth,
                    lineCount = lines
                )
            )
        } catch (e: JsonParseException) {
            JsonValidationResult.Invalid(e.message ?: "Ошибка синтаксиса JSON", e.position)
        }
    }

    fun tryPrettyPrint(input: String, indentSize: Int = 2): String? =
        (parseAndFormat(input, indentSize) as? JsonValidationResult.Valid)?.pretty

    fun tryMinify(input: String): String? =
        (parseAndFormat(input) as? JsonValidationResult.Valid)?.minified

    fun tokenizeLine(line: String): List<JsonToken> {
        if (line.isEmpty()) return emptyList()
        val tokens = mutableListOf<JsonToken>()
        var i = 0
        val n = line.length
        while (i < n) {
            val ch = line[i]
            when {
                ch.isWhitespace() -> {
                    val start = i
                    while (i < n && line[i].isWhitespace()) i++
                    tokens.add(JsonToken(line.substring(start, i), JsonTokenType.PLAIN))
                }
                ch == '"' -> {
                    val start = i
                    i++
                    while (i < n) {
                        val c = line[i]
                        if (c == '\\' && i + 1 < n) {
                            i += 2
                        } else if (c == '"') {
                            i++
                            break
                        } else {
                            i++
                        }
                    }
                    val tokenText = line.substring(start, i)
                    var look = i
                    while (look < n && line[look].isWhitespace()) look++
                    val isKey = look < n && line[look] == ':'
                    tokens.add(
                        JsonToken(
                            tokenText,
                            if (isKey) JsonTokenType.KEY else JsonTokenType.STRING
                        )
                    )
                }
                ch == '-' || ch.isDigit() -> {
                    val start = i
                    if (ch == '-') i++
                    while (i < n && (line[i].isDigit() || line[i] == '.' || line[i] == 'e' || line[i] == 'E' || line[i] == '+' || line[i] == '-')) {
                        if ((line[i] == '+' || line[i] == '-') && i > start && line[i - 1] != 'e' && line[i - 1] != 'E') {
                            break
                        }
                        i++
                    }
                    tokens.add(JsonToken(line.substring(start, i), JsonTokenType.NUMBER))
                }
                line.startsWith("true", i) && isWordBoundary(line, i + 4) -> {
                    tokens.add(JsonToken("true", JsonTokenType.BOOLEAN))
                    i += 4
                }
                line.startsWith("false", i) && isWordBoundary(line, i + 5) -> {
                    tokens.add(JsonToken("false", JsonTokenType.BOOLEAN))
                    i += 5
                }
                line.startsWith("null", i) && isWordBoundary(line, i + 4) -> {
                    tokens.add(JsonToken("null", JsonTokenType.NULL))
                    i += 4
                }
                ch in "{}[]:," -> {
                    tokens.add(JsonToken(ch.toString(), JsonTokenType.PUNCTUATION))
                    i++
                }
                else -> {
                    val start = i
                    i++
                    while (i < n && line[i] !in "\"{}[]:," && !line[i].isWhitespace()) i++
                    tokens.add(JsonToken(line.substring(start, i), JsonTokenType.PLAIN))
                }
            }
        }
        return tokens
    }

    private fun isWordBoundary(line: String, index: Int): Boolean =
        index >= line.length || line[index] in " ,}]):\t\r\n"

    private sealed interface JsonNode {
        data class Obj(val entries: List<Pair<String, JsonNode>>) : JsonNode
        data class Arr(val items: List<JsonNode>) : JsonNode
        data class Str(val value: String) : JsonNode
        data class Num(val raw: String) : JsonNode
        data class Bool(val value: Boolean) : JsonNode
        data object Null : JsonNode
    }

    private class StatsAccumulator {
        var objects = 0
        var arrays = 0
        var keys = 0
        var maxDepth = 0
    }

    private fun collectStats(node: JsonNode, depth: Int, acc: StatsAccumulator) {
        if (depth > acc.maxDepth) acc.maxDepth = depth
        when (node) {
            is JsonNode.Obj -> {
                acc.objects++
                acc.keys += node.entries.size
                node.entries.forEach { (_, v) -> collectStats(v, depth + 1, acc) }
            }
            is JsonNode.Arr -> {
                acc.arrays++
                node.items.forEach { collectStats(it, depth + 1, acc) }
            }
            else -> Unit
        }
    }

    private fun writePretty(node: JsonNode, out: StringBuilder, depth: Int, indentUnit: String) {
        val pad = indentUnit.repeat(depth)
        val childPad = indentUnit.repeat(depth + 1)
        when (node) {
            is JsonNode.Obj -> {
                if (node.entries.isEmpty()) {
                    out.append("{}")
                } else {
                    out.append("{\n")
                    node.entries.forEachIndexed { idx, (k, v) ->
                        out.append(childPad)
                        appendEscapedString(k, out)
                        out.append(": ")
                        writePretty(v, out, depth + 1, indentUnit)
                        if (idx < node.entries.lastIndex) out.append(',')
                        out.append('\n')
                    }
                    out.append(pad).append('}')
                }
            }
            is JsonNode.Arr -> {
                if (node.items.isEmpty()) {
                    out.append("[]")
                } else {
                    out.append("[\n")
                    node.items.forEachIndexed { idx, item ->
                        out.append(childPad)
                        writePretty(item, out, depth + 1, indentUnit)
                        if (idx < node.items.lastIndex) out.append(',')
                        out.append('\n')
                    }
                    out.append(pad).append(']')
                }
            }
            is JsonNode.Str -> appendEscapedString(node.value, out)
            is JsonNode.Num -> out.append(node.raw)
            is JsonNode.Bool -> out.append(if (node.value) "true" else "false")
            JsonNode.Null -> out.append("null")
        }
    }

    private fun writeMinified(node: JsonNode, out: StringBuilder) {
        when (node) {
            is JsonNode.Obj -> {
                out.append('{')
                node.entries.forEachIndexed { idx, (k, v) ->
                    appendEscapedString(k, out)
                    out.append(':')
                    writeMinified(v, out)
                    if (idx < node.entries.lastIndex) out.append(',')
                }
                out.append('}')
            }
            is JsonNode.Arr -> {
                out.append('[')
                node.items.forEachIndexed { idx, item ->
                    writeMinified(item, out)
                    if (idx < node.items.lastIndex) out.append(',')
                }
                out.append(']')
            }
            is JsonNode.Str -> appendEscapedString(node.value, out)
            is JsonNode.Num -> out.append(node.raw)
            is JsonNode.Bool -> out.append(if (node.value) "true" else "false")
            JsonNode.Null -> out.append("null")
        }
    }

    private fun appendEscapedString(value: String, out: StringBuilder) {
        out.append('"')
        for (ch in value) {
            when (ch) {
                '"' -> out.append("\\\"")
                '\\' -> out.append("\\\\")
                '\b' -> out.append("\\b")
                '\u000C' -> out.append("\\f")
                '\n' -> out.append("\\n")
                '\r' -> out.append("\\r")
                '\t' -> out.append("\\t")
                else -> {
                    if (ch.code < 0x20) {
                        out.append("\\u")
                        out.append(ch.code.toString(16).padStart(4, '0'))
                    } else {
                        out.append(ch)
                    }
                }
            }
        }
        out.append('"')
    }

    private class JsonParseException(message: String, val position: Int) : RuntimeException(message)

    private class RecursiveParser(private val s: String) {
        private var pos = 0

        fun parse(): JsonNode {
            skipWhitespace()
            val value = parseValue()
            skipWhitespace()
            if (pos != s.length) {
                throw JsonParseException("Лишний символ '${s[pos]}' на позиции $pos", pos)
            }
            return value
        }

        private fun skipWhitespace() {
            while (pos < s.length && s[pos].isWhitespace()) pos++
        }

        private fun parseValue(): JsonNode {
            skipWhitespace()
            if (pos >= s.length) {
                throw JsonParseException("Ожидалось значение на позиции $pos", pos)
            }
            return when (s[pos]) {
                '{' -> parseObject()
                '[' -> parseArray()
                '"' -> JsonNode.Str(parseString())
                't' -> parseLiteral("true", JsonNode.Bool(true))
                'f' -> parseLiteral("false", JsonNode.Bool(false))
                'n' -> parseLiteral("null", JsonNode.Null)
                '-', in '0'..'9' -> parseNumber()
                else -> throw JsonParseException("Неожиданный символ '${s[pos]}' на позиции $pos", pos)
            }
        }

        private fun parseObject(): JsonNode.Obj {
            pos++ // '{'
            val entries = mutableListOf<Pair<String, JsonNode>>()
            skipWhitespace()
            if (pos < s.length && s[pos] == '}') {
                pos++
                return JsonNode.Obj(entries)
            }
            while (true) {
                skipWhitespace()
                if (pos >= s.length || s[pos] != '"') {
                    throw JsonParseException("Ожидался строковый ключ объекта на позиции $pos", pos)
                }
                val key = parseString()
                skipWhitespace()
                if (pos >= s.length || s[pos] != ':') {
                    throw JsonParseException("Ожидалось ':' после ключа \"$key\" на позиции $pos", pos)
                }
                pos++
                val value = parseValue()
                entries.add(key to value)
                skipWhitespace()
                if (pos >= s.length) {
                    throw JsonParseException("Незакрытый объект '{'", pos)
                }
                when (s[pos]) {
                    ',' -> pos++
                    '}' -> {
                        pos++
                        return JsonNode.Obj(entries)
                    }
                    else -> throw JsonParseException("Ожидалось ',' или '}' на позиции $pos", pos)
                }
            }
        }

        private fun parseArray(): JsonNode.Arr {
            pos++ // '['
            val items = mutableListOf<JsonNode>()
            skipWhitespace()
            if (pos < s.length && s[pos] == ']') {
                pos++
                return JsonNode.Arr(items)
            }
            while (true) {
                items.add(parseValue())
                skipWhitespace()
                if (pos >= s.length) {
                    throw JsonParseException("Незакрытый массив '['", pos)
                }
                when (s[pos]) {
                    ',' -> pos++
                    ']' -> {
                        pos++
                        return JsonNode.Arr(items)
                    }
                    else -> throw JsonParseException("Ожидалось ',' или ']' на позиции $pos", pos)
                }
            }
        }

        private fun parseString(): String {
            pos++ // '"'
            val out = StringBuilder()
            while (pos < s.length) {
                val ch = s[pos++]
                when (ch) {
                    '"' -> return out.toString()
                    '\\' -> {
                        if (pos >= s.length) {
                            throw JsonParseException("Незавершённая escape-последовательность", pos)
                        }
                        when (val esc = s[pos++]) {
                            '"' -> out.append('"')
                            '\\' -> out.append('\\')
                            '/' -> out.append('/')
                            'b' -> out.append('\b')
                            'f' -> out.append('\u000C')
                            'n' -> out.append('\n')
                            'r' -> out.append('\r')
                            't' -> out.append('\t')
                            'u' -> {
                                if (pos + 4 > s.length) {
                                    throw JsonParseException("Некорректный unicode escape на позиции $pos", pos)
                                }
                                val hex = s.substring(pos, pos + 4)
                                val code = hex.toIntOrNull(16)
                                    ?: throw JsonParseException("Некорректный unicode escape '\\u$hex'", pos)
                                out.append(code.toChar())
                                pos += 4
                            }
                            else -> throw JsonParseException("Неизвестный escape '\\$esc' на позиции $pos", pos)
                        }
                    }
                    else -> out.append(ch)
                }
            }
            throw JsonParseException("Незакрытая строка '\"'", pos)
        }

        private fun parseLiteral(literal: String, node: JsonNode): JsonNode {
            if (!s.startsWith(literal, pos)) {
                throw JsonParseException("Ожидалось '$literal' на позиции $pos", pos)
            }
            pos += literal.length
            return node
        }

        private fun parseNumber(): JsonNode.Num {
            val start = pos
            if (s[pos] == '-') pos++
            if (pos >= s.length || !s[pos].isDigit()) {
                throw JsonParseException("Некорректное число на позиции $pos", pos)
            }
            if (s[pos] == '0') {
                pos++
            } else {
                while (pos < s.length && s[pos].isDigit()) pos++
            }
            if (pos < s.length && s[pos] == '.') {
                pos++
                if (pos >= s.length || !s[pos].isDigit()) {
                    throw JsonParseException("Некорректная дробная часть числа на позиции $pos", pos)
                }
                while (pos < s.length && s[pos].isDigit()) pos++
            }
            if (pos < s.length && (s[pos] == 'e' || s[pos] == 'E')) {
                pos++
                if (pos < s.length && (s[pos] == '+' || s[pos] == '-')) pos++
                if (pos >= s.length || !s[pos].isDigit()) {
                    throw JsonParseException("Некорректная экспонента числа на позиции $pos", pos)
                }
                while (pos < s.length && s[pos].isDigit()) pos++
            }
            return JsonNode.Num(s.substring(start, pos))
        }
    }
}
