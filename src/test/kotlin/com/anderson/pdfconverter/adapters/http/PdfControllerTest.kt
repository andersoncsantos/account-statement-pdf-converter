package com.anderson.pdfconverter.adapters.http

import com.anderson.pdfconverter.application.service.PdfStatementService
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Test
import org.springframework.mock.web.MockMultipartFile
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.header
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import java.io.IOException

class PdfControllerTest {

    private val pdfStatementService = mockk<PdfStatementService>()
    private val mockMvc = MockMvcBuilders.standaloneSetup(PdfController(pdfStatementService)).build()

    @Test
    fun `convertPdf should return 400 when uploaded file is empty`() {
        val emptyFile = MockMultipartFile("file", "empty.pdf", "application/pdf", ByteArray(0))

        mockMvc.perform(multipart("/api/pdf/convert").file(emptyFile))
            .andExpect(status().isBadRequest)
            .andExpect(content().string("O arquivo enviado está vazio"))
    }

    @Test
    fun `convertPdf should return 200 with UTF-8 CSV when PDF is valid`() {
        val file = MockMultipartFile("file", "extrato.pdf", "application/pdf", "%PDF-1.4".toByteArray())
        val csv = "Data,Descrição,Valor (R$)\n09/07/2025,Pix,10.00\n"
        every { pdfStatementService.convertPdfToCsv(any()) } returns csv

        mockMvc.perform(multipart("/api/pdf/convert").file(file))
            .andExpect(status().isOk)
            .andExpect(header().string("Content-Disposition", "attachment; filename=extrato.csv"))
            .andExpect(content().contentType("text/csv;charset=UTF-8"))
            .andExpect(content().string(csv))
    }

    @Test
    fun `convertPdf should return 400 when no parser supports the PDF`() {
        val file = MockMultipartFile("file", "unknown.pdf", "application/pdf", "%PDF-1.4".toByteArray())
        every { pdfStatementService.convertPdfToCsv(any()) } throws IllegalArgumentException("Nenhum parser disponível para este PDF")

        mockMvc.perform(multipart("/api/pdf/convert").file(file))
            .andExpect(status().isBadRequest)
            .andExpect(content().string("Nenhum parser disponível para este PDF"))
    }

    @Test
    fun `convertPdf should return 400 when PDF is corrupt`() {
        val file = MockMultipartFile("file", "corrupt.pdf", "application/pdf", "not-a-pdf".toByteArray())
        every { pdfStatementService.convertPdfToCsv(any()) } throws IOException("Missing root object")

        mockMvc.perform(multipart("/api/pdf/convert").file(file))
            .andExpect(status().isBadRequest)
            .andExpect(content().string("Arquivo PDF inválido ou corrompido"))
    }

    @Test
    fun `convertPdf should return generic 500 without leaking exception message`() {
        val file = MockMultipartFile("file", "boom.pdf", "application/pdf", "%PDF-1.4".toByteArray())
        every { pdfStatementService.convertPdfToCsv(any()) } throws RuntimeException("secret internal path /var/data")

        mockMvc.perform(multipart("/api/pdf/convert").file(file))
            .andExpect(status().isInternalServerError)
            .andExpect(content().string("Erro interno ao processar o PDF"))
    }
}
