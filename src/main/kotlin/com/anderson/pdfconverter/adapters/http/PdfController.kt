package com.anderson.pdfconverter.adapters.http

import com.anderson.pdfconverter.application.service.PdfStatementService
import org.slf4j.LoggerFactory
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile
import java.io.IOException
import java.nio.charset.StandardCharsets

@RestController
@RequestMapping("/api/pdf")
class PdfController(
    private val pdfStatementService: PdfStatementService
) {

    private val logger = LoggerFactory.getLogger(PdfController::class.java)
    private val csvMediaType = MediaType("text", "csv", StandardCharsets.UTF_8)

    @PostMapping("/convert", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun convertPdf(
        @RequestParam("file") file: MultipartFile
    ): ResponseEntity<String> {
        if (file.isEmpty) {
            logger.warn("Arquivo PDF recebido está vazio")
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("O arquivo enviado está vazio")
        }

        return try {
            val csv = file.inputStream.use { input ->
                pdfStatementService.convertPdfToCsv(input)
            }

            ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=extrato.csv")
                .contentType(csvMediaType)
                .body(csv)
        } catch (ex: IllegalArgumentException) {
            logger.warn("PDF não suportado: {}", ex.message)
            ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ex.message ?: "Não foi possível detectar automaticamente o parser para esse PDF")
        } catch (ex: IOException) {
            logger.warn("Arquivo PDF inválido ou corrompido: {}", ex.message)
            ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Arquivo PDF inválido ou corrompido")
        } catch (ex: Exception) {
            logger.error("Erro ao processar PDF", ex)
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Erro interno ao processar o PDF")
        }
    }
}