package com.anderson.pdfconverter

import com.anderson.pdfconverter.application.service.parser.NubankParser
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.PDPage
import org.apache.pdfbox.pdmodel.PDPageContentStream
import org.apache.pdfbox.pdmodel.font.PDType1Font
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

class NubankParserTest {

    private fun createPdf(lines: List<String>): ByteArray {
        PDDocument().use { doc ->
            val page = PDPage()
            doc.addPage(page)
            PDPageContentStream(doc, page).use { cs ->
                var y = 700f
                for (line in lines) {
                    cs.beginText()
                    cs.setFont(PDType1Font.HELVETICA, 10f)
                    cs.newLineAtOffset(20f, y)
                    cs.showText(line)
                    cs.endText()
                    y -= 14f
                }
            }
            val baos = ByteArrayOutputStream()
            doc.save(baos)
            return baos.toByteArray()
        }
    }

    @Test
    fun `canParse should return true only when Nubank markers are present`() {
        val parser = NubankParser()

        assertTrue(parser.canParse("Extrato\nMovimentações\nnubank.com.br"))
        assertFalse(parser.canParse("Movimentações sem dominio"))
        assertFalse(parser.canParse("nubank.com.br sem titulo"))
    }

    @Test
    fun `parse should extract single-line, multi-line, negative, and mixed-case date transactions`() {
        val parser = NubankParser()
        val pdfBytes = createPdf(
            listOf(
                "Movimentacoes",
                "nubank.com.br",
                "04 Ago 2025",
                "Transferência enviada pelo Pix - João 150,00",
                "Compra no débito",
                "Supermercado Central",
                "-42,90",
                "Total de saídas 192,90"
            )
        )

        val transactions = parser.parse(ByteArrayInputStream(pdfBytes))

        assertEquals(2, transactions.size)
        assertEquals("04 Ago 2025", transactions[0].date)
        assertEquals("Transferência enviada pelo Pix - João", transactions[0].description)
        assertEquals("150.00", transactions[0].amount)

        assertEquals("04 Ago 2025", transactions[1].date)
        assertEquals("Compra no débito Supermercado Central", transactions[1].description)
        assertEquals("-42.90", transactions[1].amount)
    }
}
