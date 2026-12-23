package com.anderson.pdfconverter.common.util

object CsvEscapeUtil {
    private val FORMULA_TRIGGERS = charArrayOf('=', '+', '-', '@', '\t', '\r')

    fun escape(value: String): String {
        val sanitized = if (value.isNotEmpty() && value[0] in FORMULA_TRIGGERS) {
            "'$value"
        } else {
            value
        }
        val needsQuotes = sanitized.contains(',') ||
            sanitized.contains('"') ||
            sanitized.contains('\n') ||
            sanitized.contains('\r')
        return if (needsQuotes) "\"${sanitized.replace("\"", "\"\"")}\"" else sanitized
    }
}
