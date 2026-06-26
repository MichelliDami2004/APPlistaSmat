package com.example.listasmart.ui

import com.example.listasmart.data.MarketPriceRef
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PriceCoherenceTest {

    @Test
    fun `mesmo mercado dentro de 3x e aceito`() {
        val refs = listOf(MarketPriceRef("m1", 1800L))
        assertEquals(PriceCoherence.Result.Ok, PriceCoherence.check(1890L, "m1", refs))
        assertEquals(PriceCoherence.Result.Ok, PriceCoherence.check(600L, "m1", refs))
        assertEquals(PriceCoherence.Result.Ok, PriceCoherence.check(5400L, "m1", refs))
    }

    @Test
    fun `mesmo mercado acima de 3x bloqueia`() {
        val refs = listOf(MarketPriceRef("m1", 1800L))
        val result = PriceCoherence.check(5401L, "m1", refs)
        assertTrue(result is PriceCoherence.Result.Blocked)
        result as PriceCoherence.Result.Blocked
        assertEquals(1800L, result.referenceCents)
        assertTrue(result.sameMarket)
    }

    @Test
    fun `mesmo mercado abaixo de um terco bloqueia`() {
        val refs = listOf(MarketPriceRef("m1", 1800L))
        val result = PriceCoherence.check(599L, "m1", refs)
        assertTrue(result is PriceCoherence.Result.Blocked)
        assertTrue((result as PriceCoherence.Result.Blocked).sameMarket)
    }

    @Test
    fun `sem o mesmo mercado usa media dos outros`() {
        val refs = listOf(MarketPriceRef("m2", 1000L), MarketPriceRef("m3", 3000L))

        assertEquals(PriceCoherence.Result.Ok, PriceCoherence.check(1000L, "m1", refs))
        assertEquals(PriceCoherence.Result.Ok, PriceCoherence.check(3000L, "m1", refs))

        val low = PriceCoherence.check(999L, "m1", refs)
        assertTrue(low is PriceCoherence.Result.Blocked)
        low as PriceCoherence.Result.Blocked
        assertEquals(2000L, low.referenceCents)
        assertTrue(!low.sameMarket)
        assertTrue(PriceCoherence.check(3001L, "m1", refs) is PriceCoherence.Result.Blocked)
    }

    @Test
    fun `sem nenhuma referencia aceita`() {
        assertEquals(PriceCoherence.Result.Ok, PriceCoherence.check(9999L, "m1", emptyList()))
    }

    @Test
    fun `mesmo mercado tem prioridade sobre os outros`() {

        val refs = listOf(MarketPriceRef("m1", 1800L), MarketPriceRef("m2", 100L))
        assertEquals(PriceCoherence.Result.Ok, PriceCoherence.check(1890L, "m1", refs))
    }
}
