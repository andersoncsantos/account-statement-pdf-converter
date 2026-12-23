package com.anderson.pdfconverter.common.util

import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.text.PDFTextStripper
import java.io.InputStream

/**
 * Utility object for extracting text from PDF documents.
 * Uses Apache PDFBox to parse PDF content.
 */
object PdfTextExtractor {

    /**
     * Extracts text from a PDF input stream.
     *
     * @param inputStream The PDF input stream
     * @param startPage The starting page number (1-based, default: 1)
     * @param endPage The ending page number (inclusive, default: all pages)
     * @return The extracted text from the specified page range
     */
    fun extractText(inputStream: InputStream, startPage: Int = 1, endPage: Int? = null): String {
        return PDDocument.load(inputStream).use { document ->
            val stripper = PDFTextStripper().apply {
                this.startPage = startPage
                this.endPage = endPage ?: document.numberOfPages
            }
            stripper.getText(document)
        }
    }
}
