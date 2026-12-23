package com.anderson.pdfconverter.application.service.parser

import com.anderson.pdfconverter.domain.model.Transaction
import com.anderson.pdfconverter.common.util.MonetaryValueConverter
import com.anderson.pdfconverter.common.util.PdfTextExtractor
import org.springframework.stereotype.Component
import java.io.InputStream

@Component
class ItauParser : PdfStatementParser {

    override fun canParse(text: String): Boolean {
        // Heurística: extratos Itaú contêm 'EXTRATO DE CONTA' ou referências ao banco Itaú,
        // evitando falso positivo para documentos genéricos com a palavra 'EXTRATO'
        val hasItauMarker = text.contains("itau", ignoreCase = true) ||
            text.contains("itaú", ignoreCase = true)
        return (text.contains("EXTRATO DE CONTA", ignoreCase = true) && !text.contains("DETALHE DOS MOVIMENTOS", ignoreCase = true)) ||
            (hasItauMarker && text.contains("EXTRATO", ignoreCase = true))
    }

    override fun parse(inputStream: InputStream): List<Transaction> {
        val text = PdfTextExtractor.extractText(inputStream)

        val dateAtStartRegex = Regex("""^\d{2}/\d{2}/\d{4}""")
        val linhas = text.lines()
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .filter { dateAtStartRegex.containsMatchIn(it) }
            .filterNot { it.contains("SALDO ANTERIOR", ignoreCase = true) }
            .filterNot { it.contains("SALDO DO DIA", ignoreCase = true) }
            .filterNot { it.contains("SALDO TOTAL", ignoreCase = true) }

        val transactions = mutableListOf<Transaction>()
        val valorRegex = Regex("""-?\d{1,3}(?:\.\d{3})*,\d{2}""")

        for (linha in linhas) {
            val partes = linha.split(" ").filter { it.isNotBlank() }
            val data = partes.first()
            val valorIndex = partes.indexOfFirst { valorRegex.matches(it) }
            val valorRaw = if (valorIndex >= 0) partes[valorIndex] else ""
            val valor = MonetaryValueConverter.convertBrazilianFormat(valorRaw)
            val lancamento = partes
                .mapIndexedNotNull { index, token ->
                    if (index == 0 || index == valorIndex) null else token
                }
                .joinToString(" ")
            transactions.add(Transaction(data, lancamento, valor))
        }

        return transactions
    }


}
