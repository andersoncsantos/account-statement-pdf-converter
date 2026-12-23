package com.anderson.pdfconverter.application.service.parser


import com.anderson.pdfconverter.domain.model.Transaction
import com.anderson.pdfconverter.common.util.MonetaryValueConverter
import com.anderson.pdfconverter.common.util.PdfTextExtractor
import java.io.InputStream
import org.springframework.stereotype.Component

@Component
class MercadoPagoParser : PdfStatementParser {

    override fun canParse(text: String): Boolean {
        return text.contains("DETALHE DOS MOVIMENTOS", ignoreCase = true)
    }

    override fun parse(inputStream: InputStream): List<Transaction> {
        val text = PdfTextExtractor.extractText(inputStream)

        // Localiza seção
        val detailStart = text.indexOf("DETALHE DOS MOVIMENTOS", ignoreCase = true)
        val detailEnd = text.length
        val detailSection = if (detailStart >= 0) text.substring(detailStart, detailEnd) else text

        // Preprocess
        var content = detailSection
        val pageMarkerRegex = Regex("(?m)\\b\\d{1,2}/\\d{1,2}\\b(?!/\\d)")
        content = pageMarkerRegex.replace(content, "\n")
        val saldoFinalInline = Regex("Saldo final:\\s*R\\$\\s*[\\d.,-]+", RegexOption.IGNORE_CASE)
        content = saldoFinalInline.replace(content, "\n")
        content = content.replace(Regex("[ \\t]{2,}"), " ")
        content = content.replace(Regex("\\n{2,}"), "\n")

        // Extrai transações usando varredura por datas
        // Aceita possíveis espaços em branco antes da data no início da linha
        val txDateLinePattern = Regex("(?m)^\\s*(\\d{2}[-/]\\d{2}[-/]\\d{4})")
        val idValuePattern = Regex("(\\d{6,})\\s+R\\$\\s*(-?[\\d.,]+)(?:\\s+R\\$\\s*-?[\\d.,]+)?")

        val transactions = mutableListOf<Transaction>()
        val dateMatches = txDateLinePattern.findAll(content).toList()
        if (dateMatches.isNotEmpty()) {
            for ((idx, dm) in dateMatches.withIndex()) {
                // usa o grupo 1 para obter a data sem espaços à esquerda
                val data = dm.groupValues[1]
                val searchStart = dm.range.last + 1
                val nextDateStart = if (idx + 1 < dateMatches.size) dateMatches[idx + 1].range.first else content.length

                val idMatch = idValuePattern.find(content, searchStart)
                if (idMatch != null && idMatch.range.first < nextDateStart) {
                    val valor = MonetaryValueConverter.convertBrazilianFormat(idMatch.groupValues[2])
                    val descricaoRaw = content.substring(searchStart, idMatch.range.first)
                    val descricao = descricaoRaw.replace(Regex("\\s+"), " ").trim()
                    transactions.add(Transaction(data, descricao, valor))
                } else {
                    val segment = content.substring(searchStart, nextDateStart)
                    val match = idValuePattern.find(segment)
                    if (match != null) {
                        val valor = MonetaryValueConverter.convertBrazilianFormat(match.groupValues[2])
                        val descricaoRaw = segment.substring(0, match.range.first)
                        val descricao = descricaoRaw.replace(Regex("\\s+"), " ").trim()
                        transactions.add(Transaction(data, descricao, valor))
                    } else {
                        val idOnly = Regex("\\b(\\d{6,})\\b").find(segment)
                        val amountOnly = Regex("R\\$\\s*(-?[\\d.,]+)").find(segment)
                        if (idOnly != null && amountOnly != null) {
                            val valor = MonetaryValueConverter.convertBrazilianFormat(amountOnly.groupValues[1])
                            val descEnd = minOf(idOnly.range.first, amountOnly.range.first)
                            val descricao = segment.substring(0, descEnd).replace(Regex("\\s+"), " ").trim()
                            transactions.add(Transaction(data, descricao, valor))
                        }
                    }
                }
            }
        }

        return transactions
    }


}
