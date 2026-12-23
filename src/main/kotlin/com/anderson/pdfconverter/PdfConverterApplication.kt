package com.anderson.pdfconverter

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

@SpringBootApplication
@ConfigurationPropertiesScan
class PdfConverterApplication

fun main(args: Array<String>) {
	runApplication<PdfConverterApplication>(*args)
}
