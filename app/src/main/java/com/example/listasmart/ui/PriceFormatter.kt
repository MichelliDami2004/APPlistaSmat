package com.example.listasmart.ui

import java.text.NumberFormat
import java.util.Locale

object PriceFormatter {

    private val brazilianReal: NumberFormat =
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"))

    fun format(cents: Long): String = brazilianReal.format(cents / 100.0)
}
