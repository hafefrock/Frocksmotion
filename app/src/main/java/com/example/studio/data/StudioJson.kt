package com.example.studio.data

/**
 * Lightweight, zero-dependency RFC-8259 JSON reader & writer usable on both Android and JVM tests.
 */
object StudioJson {

    class JsonObj(internal val map: LinkedHashMap<String, Any?> = linkedMapOf()) {
        fun put(key: String, value: Any?) {
            map[key] = value
        }

        fun has(key: String): Boolean = map.containsKey(key)

        fun isNull(key: String): Boolean = !map.containsKey(key) || map[key] == null

        fun opt(key: String): Any? = map[key]

        fun optJsonObj(key: String): JsonObj? = map[key] as? JsonObj

        fun optJsonArr(key: String): JsonArr? = map[key] as? JsonArr

        fun optString(key: String, fallback: String = ""): String {
            val v = map[key] ?: return fallback
            return v.toString()
        }

        fun optNullableString(key: String): String? {
            if (!map.containsKey(key)) return null
            val v = map[key] ?: return null
            return v.toString().takeIf { it.isNotBlank() && it != "null" }
        }

        fun optLong(key: String, fallback: Long = 0L): Long {
            val v = map[key] ?: return fallback
            return when (v) {
                is Number -> v.toLong()
                is String -> v.trim().toLongOrNull() ?: v.trim().toDoubleOrNull()?.toLong() ?: fallback
                else -> fallback
            }
        }

        fun optDouble(key: String, fallback: Double = 0.0): Double {
            val v = map[key] ?: return fallback
            return when (v) {
                is Number -> v.toDouble()
                is String -> v.trim().toDoubleOrNull() ?: fallback
                else -> fallback
            }
        }

        fun optBoolean(key: String, fallback: Boolean = false): Boolean {
            val v = map[key] ?: return fallback
            return when (v) {
                is Boolean -> v
                is String -> v.trim().lowercase().let {
                    when (it) {
                        "true" -> true
                        "false" -> false
                        else -> fallback
                    }
                }
                else -> fallback
            }
        }

        fun toJsonString(indentSpaces: Int = 0): String = buildString {
            appendObj(this, this@JsonObj, indentSpaces, depth = 0)
        }
    }

    class JsonArr(internal val list: MutableList<Any?> = mutableListOf()) {
        val length: Int get() = list.size

        fun put(value: Any?) {
            list.add(value)
        }

        fun optJsonObj(index: Int): JsonObj? = list.getOrNull(index) as? JsonObj
    }

    fun parseObject(json: String): JsonObj {
        val reader = Reader(json)
        reader.skipWhitespace()
        val obj = reader.readObject()
        reader.skipWhitespace()
        if (!reader.isEnd()) {
            throw IllegalArgumentException("Karakter berlebih di akhir JSON pada indeks ${reader.pos}")
        }
        return obj
    }

    private fun appendObj(sb: StringBuilder, obj: JsonObj, indent: Int, depth: Int) {
        if (obj.map.isEmpty()) {
            sb.append("{}")
            return
        }
        sb.append('{')
        var first = true
        for ((k, v) in obj.map) {
            if (!first) sb.append(',')
            first = false
            if (indent > 0) {
                sb.append('\n')
                appendIndent(sb, indent * (depth + 1))
            }
            appendEscapedString(sb, k)
            sb.append(if (indent > 0) ": " else ":")
            appendValue(sb, v, indent, depth + 1)
        }
        if (indent > 0) {
            sb.append('\n')
            appendIndent(sb, indent * depth)
        }
        sb.append('}')
    }

    private fun appendArr(sb: StringBuilder, arr: JsonArr, indent: Int, depth: Int) {
        if (arr.list.isEmpty()) {
            sb.append("[]")
            return
        }
        sb.append('[')
        var first = true
        for (item in arr.list) {
            if (!first) sb.append(',')
            first = false
            if (indent > 0) {
                sb.append('\n')
                appendIndent(sb, indent * (depth + 1))
            }
            appendValue(sb, item, indent, depth + 1)
        }
        if (indent > 0) {
            sb.append('\n')
            appendIndent(sb, indent * depth)
        }
        sb.append(']')
    }

    private fun appendValue(sb: StringBuilder, value: Any?, indent: Int, depth: Int) {
        when (value) {
            null -> sb.append("null")
            is JsonObj -> appendObj(sb, value, indent, depth)
            is JsonArr -> appendArr(sb, value, indent, depth)
            is Boolean -> sb.append(if (value) "true" else "false")
            is Byte, is Short, is Int, is Long -> sb.append(value.toString())
            is Float -> {
                if (value.isNaN() || value.isInfinite()) sb.append("0.0") else sb.append(value.toString())
            }
            is Double -> {
                if (value.isNaN() || value.isInfinite()) sb.append("0.0") else sb.append(value.toString())
            }
            is Number -> sb.append(value.toString())
            else -> appendEscapedString(sb, value.toString())
        }
    }

    private fun appendIndent(sb: StringBuilder, spaces: Int) {
        repeat(spaces) { sb.append(' ') }
    }

    private fun appendEscapedString(sb: StringBuilder, s: String) {
        sb.append('"')
        for (ch in s) {
            when (ch) {
                '"' -> sb.append("\\\"")
                '\\' -> sb.append("\\\\")
                '\b' -> sb.append("\\b")
                '\u000C' -> sb.append("\\f")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                else -> {
                    if (ch.code < 0x20) {
                        sb.append("\\u")
                        sb.append(ch.code.toString(16).padStart(4, '0'))
                    } else {
                        sb.append(ch)
                    }
                }
            }
        }
        sb.append('"')
    }

    private class Reader(private val input: String) {
        var pos: Int = 0
        private val len: Int = input.length

        fun isEnd(): Boolean = pos >= len

        fun skipWhitespace() {
            while (pos < len) {
                val c = input[pos]
                if (c == ' ' || c == '\t' || c == '\n' || c == '\r') pos++ else break
            }
        }

        private fun expect(expected: Char) {
            if (pos >= len || input[pos] != expected) {
                val found = if (pos < len) "'${input[pos]}'" else "EOF"
                throw IllegalArgumentException("Diharapkan '$expected' pada posisi $pos, ditemukan $found")
            }
            pos++
        }

        fun readValue(): Any? {
            skipWhitespace()
            if (pos >= len) throw IllegalArgumentException("Akhir JSON tidak terduga pada posisi $pos")
            return when (val c = input[pos]) {
                '{' -> readObject()
                '[' -> readArray()
                '"' -> readString()
                't' -> readLiteral("true", true)
                'f' -> readLiteral("false", false)
                'n' -> readLiteral("null", null)
                '-', in '0'..'9' -> readNumber()
                else -> throw IllegalArgumentException("Token tidak valid '$c' pada posisi $pos")
            }
        }

        fun readObject(): JsonObj {
            expect('{')
            val obj = JsonObj()
            skipWhitespace()
            if (pos < len && input[pos] == '}') {
                pos++
                return obj
            }
            while (true) {
                skipWhitespace()
                if (pos >= len || input[pos] != '"') {
                    throw IllegalArgumentException("Kunci objek harus berupa string pada posisi $pos")
                }
                val key = readString()
                skipWhitespace()
                expect(':')
                val value = readValue()
                obj.put(key, value)
                skipWhitespace()
                if (pos >= len) throw IllegalArgumentException("Objek belum ditutup dengan '}'")
                when (input[pos]) {
                    ',' -> pos++
                    '}' -> {
                        pos++
                        return obj
                    }
                    else -> throw IllegalArgumentException("Diharapkan ',' atau '}' pada posisi $pos")
                }
            }
        }

        private fun readArray(): JsonArr {
            expect('[')
            val arr = JsonArr()
            skipWhitespace()
            if (pos < len && input[pos] == ']') {
                pos++
                return arr
            }
            while (true) {
                arr.put(readValue())
                skipWhitespace()
                if (pos >= len) throw IllegalArgumentException("Array belum ditutup dengan ']'")
                when (input[pos]) {
                    ',' -> pos++
                    ']' -> {
                        pos++
                        return arr
                    }
                    else -> throw IllegalArgumentException("Diharapkan ',' atau ']' pada posisi $pos")
                }
            }
        }

        private fun readString(): String {
            expect('"')
            val sb = StringBuilder()
            while (pos < len) {
                val c = input[pos++]
                when (c) {
                    '"' -> return sb.toString()
                    '\\' -> {
                        if (pos >= len) throw IllegalArgumentException("Escape string belum selesai")
                        when (val esc = input[pos++]) {
                            '"' -> sb.append('"')
                            '\\' -> sb.append('\\')
                            '/' -> sb.append('/')
                            'b' -> sb.append('\b')
                            'f' -> sb.append('\u000C')
                            'n' -> sb.append('\n')
                            'r' -> sb.append('\r')
                            't' -> sb.append('\t')
                            'u' -> {
                                if (pos + 4 > len) throw IllegalArgumentException("Unicode escape tidak lengkap")
                                val hex = input.substring(pos, pos + 4)
                                pos += 4
                                sb.append(hex.toInt(16).toChar())
                            }
                            else -> throw IllegalArgumentException("Escape tidak valid '\\$esc' pada posisi ${pos - 1}")
                        }
                    }
                    else -> sb.append(c)
                }
            }
            throw IllegalArgumentException("String belum ditutup dengan tanda kutip")
        }

        private fun readLiteral(expected: String, value: Any?): Any? {
            if (!input.startsWith(expected, pos)) {
                throw IllegalArgumentException("Token literal tidak valid pada posisi $pos")
            }
            pos += expected.length
            return value
        }

        private fun readNumber(): Number {
            val start = pos
            if (input[pos] == '-') pos++
            var hasDigits = false
            while (pos < len && input[pos] in '0'..'9') {
                hasDigits = true
                pos++
            }
            if (!hasDigits) throw IllegalArgumentException("Angka tidak valid pada posisi $start")
            var isFloat = false
            if (pos < len && input[pos] == '.') {
                isFloat = true
                pos++
                var fracDigits = false
                while (pos < len && input[pos] in '0'..'9') {
                    fracDigits = true
                    pos++
                }
                if (!fracDigits) throw IllegalArgumentException("Angka desimal tidak valid pada posisi $start")
            }
            if (pos < len && (input[pos] == 'e' || input[pos] == 'E')) {
                isFloat = true
                pos++
                if (pos < len && (input[pos] == '+' || input[pos] == '-')) pos++
                var expDigits = false
                while (pos < len && input[pos] in '0'..'9') {
                    expDigits = true
                    pos++
                }
                if (!expDigits) throw IllegalArgumentException("Eksponen angka tidak valid pada posisi $start")
            }
            val raw = input.substring(start, pos)
            return if (isFloat) {
                raw.toDouble()
            } else {
                raw.toLongOrNull() ?: raw.toDouble()
            }
        }
    }
}
