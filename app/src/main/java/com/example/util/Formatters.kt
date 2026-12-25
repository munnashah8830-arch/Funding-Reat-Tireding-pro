package com.example.util

import java.util.Locale
import kotlin.math.abs

object Formatters {
    fun usd(amount: Double, showSign: Boolean = false): String {
        val sign = when {
            showSign && amount > 0.0 -> "+"
            amount < 0.0 -> "-"
            else -> ""
        }
        return "$sign$${String.format(Locale.US, "%,.2f", abs(amount))}"
    }

    fun usdCompact(amount: Double): String {
        val absVal = abs(amount)
        val sign = if (amount < 0) "-" else ""
        return when {
            absVal >= 1_000_000_000 -> "$sign$${String.format(Locale.US, "%.2fB", absVal / 1_000_000_000)}"
            absVal >= 1_000_000 -> "$sign$${String.format(Locale.US, "%.2fM", absVal / 1_000_000)}"
            absVal >= 1_000 -> "$sign$${String.format(Locale.US, "%.1fK", absVal / 1_000)}"
            else -> "$sign$${String.format(Locale.US, "%.2f", absVal)}"
        }
    }

    fun price(price: Double): String {
        return when {
            price >= 1_000 -> "$${String.format(Locale.US, "%,.2f", price)}"
            price >= 10 -> "$${String.format(Locale.US, "%.2f", price)}"
            else -> "$${String.format(Locale.US, "%.4f", price)}"
        }
    }

    fun fundingRate(ratePercent: Double): String {
        val sign = if (ratePercent >= 0.0) "+" else "-"
        return "$sign${String.format(Locale.US, "%.4f%%", abs(ratePercent))}"
    }

    fun apr(aprPercent: Double): String {
        val sign = if (aprPercent >= 0.0) "+" else "-"
        return "$sign${String.format(Locale.US, "%.2f%%", abs(aprPercent))}"
    }

    fun coinQty(qty: Double, baseAsset: String): String {
        val decimals = when (baseAsset) {
            "BTC" -> 4
            "ETH", "BNB" -> 3
            "SOL", "AVAX" -> 2
            else -> 0
        }
        return "${String.format(Locale.US, "%.${decimals}f", qty)} $baseAsset"
    }

    fun countdown(totalSeconds: Long): String {
        val clamped = totalSeconds.coerceAtLeast(0L)
        val hours = clamped / 3600
        val minutes = (clamped % 3600) / 60
        val seconds = clamped % 60
        return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
    }

    fun baseAsset(symbol: String): String = symbol.substringBefore("/")
}
