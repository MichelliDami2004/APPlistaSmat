package com.example.listasmart.ui

import com.example.listasmart.data.MarketPriceRef
import kotlin.math.roundToLong

object PriceCoherence {

    sealed interface Result {
        data object Ok : Result

        data class Blocked(val referenceCents: Long, val sameMarket: Boolean) : Result
    }

    private const val SAME_MARKET_FACTOR = 3

    private const val AVERAGE_MARGIN = 0.5

    fun check(newPriceCents: Long, marketId: String, latest: List<MarketPriceRef>): Result {
        val sameMarket = latest.firstOrNull { it.marketId == marketId }
        if (sameMarket != null) {
            val ref = sameMarket.priceCents
            val tooLow = newPriceCents * SAME_MARKET_FACTOR < ref
            val tooHigh = newPriceCents > ref * SAME_MARKET_FACTOR
            return if (tooLow || tooHigh) Result.Blocked(ref, sameMarket = true) else Result.Ok
        }

        if (latest.isEmpty()) return Result.Ok

        val average = latest.map { it.priceCents }.average()
        val low = average * (1 - AVERAGE_MARGIN)
        val high = average * (1 + AVERAGE_MARGIN)
        return if (newPriceCents < low || newPriceCents > high) {
            Result.Blocked(average.roundToLong(), sameMarket = false)
        } else {
            Result.Ok
        }
    }
}
