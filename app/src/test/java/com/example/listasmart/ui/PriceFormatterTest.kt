package com.example.listasmart.ui

import org.junit.Assert.assertTrue
import org.junit.Test

class PriceFormatterTest {

    @Test
    fun `formata centavos como moeda brasileira`() {
        val formatted = PriceFormatter.format(599L)
        assertTrue("esperado símbolo R$ em '$formatted'", formatted.contains("R$"))
        assertTrue("esperado valor 5,99 em '$formatted'", formatted.contains("5,99"))
    }

    @Test
    fun `formata zero com duas casas decimais`() {
        val formatted = PriceFormatter.format(0L)
        assertTrue("esperado valor 0,00 em '$formatted'", formatted.contains("0,00"))
    }

    @Test
    fun `formata valores acima de mil mantendo as duas casas`() {
        val formatted = PriceFormatter.format(123456L)
        assertTrue("esperado valor 1.234,56 em '$formatted'", formatted.contains("1.234,56"))
    }
}
