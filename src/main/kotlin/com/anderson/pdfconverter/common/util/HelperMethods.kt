package com.anderson.pdfconverter.common.util

fun String?.capitalizeFirstLetter(): String? {
    if (this.isNullOrEmpty()) return this
    return this?.substring(0, 1)?.uppercase() + this?.substring(1)
}