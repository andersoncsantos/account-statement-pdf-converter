package com.anderson.pdfconverter

import com.anderson.pdfconverter.common.util.CsvEscapeUtil
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class CsvEscapeUtilTest {

    @Test
    fun `escape should leave plain text unchanged`() {
        assertEquals("Compra no débito", CsvEscapeUtil.escape("Compra no débito"))
    }

    @Test
    fun `escape should quote values containing commas, quotes, or line breaks`() {
        assertEquals("\"Cafe, Padaria\"", CsvEscapeUtil.escape("Cafe, Padaria"))
        assertEquals("\"Loja \"\"Central\"\"\"", CsvEscapeUtil.escape("Loja \"Central\""))
        assertEquals("\"Linha 1\nLinha 2\"", CsvEscapeUtil.escape("Linha 1\nLinha 2"))
        assertEquals("\"Linha 1\rLinha 2\"", CsvEscapeUtil.escape("Linha 1\rLinha 2"))
    }

    @Test
    fun `escape should neutralize CSV formula injection prefixes`() {
        assertEquals("'=SUM(A1:A2)", CsvEscapeUtil.escape("=SUM(A1:A2)"))
        assertEquals("'+1+1", CsvEscapeUtil.escape("+1+1"))
        assertEquals("'-1+1", CsvEscapeUtil.escape("-1+1"))
        assertEquals("'@cmd", CsvEscapeUtil.escape("@cmd"))
        assertEquals("'\tcmd", CsvEscapeUtil.escape("\tcmd"))
        assertEquals("\"'=A1,B1\"", CsvEscapeUtil.escape("=A1,B1"))
    }
}
