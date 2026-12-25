package com.example.data.repository

import com.example.data.model.AccountStatus
import com.example.data.model.AdminManagedUser
import com.example.data.model.Exchange
import com.example.data.model.ExchangeCredentialStatus
import com.example.data.model.ExecutionPreflightResult
import com.example.data.model.ExecutionStatus
import com.example.data.model.FundingPaymentRecord
import com.example.data.model.FundingRateQuote
import com.example.data.model.HedgeLeg
import com.example.data.model.OpenHedgePosition
import com.example.data.model.OrderDraft
import com.example.data.model.PositionSide
import com.example.data.model.PreflightCheck
import com.example.data.model.SafeguardConfig
import com.example.data.model.SpreadOpportunity
import com.example.data.model.TradeExecutionRecord
import com.example.data.model.UserRole
import kotlin.math.abs
import kotlin.random.Random

/**
 * Clean repository abstraction ready to be replaced by a secure encrypted backend proxy.
 * Never place exchange API secrets or direct order execution keys inside the Android client.
 */
interface TradingRepository {
    val supportedSymbols: List<String>
    val leverageOptions: List<Int>
    fun initialFundingRates(): List<FundingRateQuote>
    fun tickSimulatedRates(current: List<FundingRateQuote>): List<FundingRateQuote>
    fun computeBestOpportunities(quotes: List<FundingRateQuote>): List<SpreadOpportunity>
    fun initialPositions(): List<OpenHedgePosition>
    fun initialFundingHistory(): List<FundingPaymentRecord>
    fun initialTradeHistory(): List<TradeExecutionRecord>
    fun initialExchangeVaultStatuses(): List<ExchangeCredentialStatus>
    fun initialAdminUsers(): List<AdminManagedUser>
    fun runPartialFillPreflight(
        draft: OrderDraft,
        quotes: List<FundingRateQuote>,
        safeguards: SafeguardConfig,
    ): ExecutionPreflightResult
}

class SampleTradingRepository : TradingRepository {
    override val supportedSymbols: List<String> = listOf(
        "BTC/USDT", "ETH/USDT", "SOL/USDT", "BNB/USDT", "AVAX/USDT", "XRP/USDT",
    )

    override val leverageOptions: List<Int> = listOf(1, 2, 3, 5, 10, 20)

    private val basePrices = mapOf(
        "BTC/USDT" to 96420.50,
        "ETH/USDT" to 3482.80,
        "SOL/USDT" to 218.45,
        "BNB/USDT" to 694.20,
        "AVAX/USDT" to 42.65,
        "XRP/USDT" to 2.4820,
    )

    override fun initialFundingRates(): List<FundingRateQuote> {
        // Realistic sample funding spreads across all 8 required exchanges (in % per 8h)
        val matrix: Map<String, Map<Exchange, Double>> = mapOf(
            "BTC/USDT" to mapOf(
                Exchange.BINANCE to 0.0112,
                Exchange.KUCOIN to 0.0185,
                Exchange.MUDREX to 0.0084,
                Exchange.BYBIT to 0.0294,
                Exchange.BITGET to 0.0246,
                Exchange.SHARK_EXCHANGE to 0.0062,
                Exchange.COINDCX to 0.0328,
                Exchange.DELTA_EXCHANGE to 0.0149,
            ),
            "ETH/USDT" to mapOf(
                Exchange.BINANCE to 0.0096,
                Exchange.KUCOIN to 0.0221,
                Exchange.MUDREX to 0.0045,
                Exchange.BYBIT to 0.0278,
                Exchange.BITGET to 0.0195,
                Exchange.SHARK_EXCHANGE to -0.0038,
                Exchange.COINDCX to 0.0264,
                Exchange.DELTA_EXCHANGE to 0.0132,
            ),
            "SOL/USDT" to mapOf(
                Exchange.BINANCE to 0.0184,
                Exchange.KUCOIN to 0.0392,
                Exchange.MUDREX to 0.0108,
                Exchange.BYBIT to 0.0415,
                Exchange.BITGET to 0.0310,
                Exchange.SHARK_EXCHANGE to 0.0074,
                Exchange.COINDCX to 0.0462,
                Exchange.DELTA_EXCHANGE to 0.0218,
            ),
            "BNB/USDT" to mapOf(
                Exchange.BINANCE to 0.0042,
                Exchange.KUCOIN to 0.0156,
                Exchange.MUDREX to 0.0091,
                Exchange.BYBIT to 0.0188,
                Exchange.BITGET to 0.0144,
                Exchange.SHARK_EXCHANGE to -0.0021,
                Exchange.COINDCX to 0.0192,
                Exchange.DELTA_EXCHANGE to 0.0110,
            ),
            "AVAX/USDT" to mapOf(
                Exchange.BINANCE to 0.0124,
                Exchange.KUCOIN to 0.0285,
                Exchange.MUDREX to 0.0076,
                Exchange.BYBIT to 0.0342,
                Exchange.BITGET to 0.0268,
                Exchange.SHARK_EXCHANGE to 0.0052,
                Exchange.COINDCX to 0.0314,
                Exchange.DELTA_EXCHANGE to 0.0169,
            ),
            "XRP/USDT" to mapOf(
                Exchange.BINANCE to 0.0148,
                Exchange.KUCOIN to 0.0264,
                Exchange.MUDREX to -0.0055,
                Exchange.BYBIT to 0.0318,
                Exchange.BITGET to 0.0212,
                Exchange.SHARK_EXCHANGE to 0.0048,
                Exchange.COINDCX to 0.0294,
                Exchange.DELTA_EXCHANGE to 0.0176,
            ),
        )

        val result = mutableListOf<FundingRateQuote>()
        var seed = 42
        for (symbol in supportedSymbols) {
            val basePrice = basePrices[symbol] ?: 100.0
            val exchangeRates = matrix[symbol].orEmpty()
            for (exchange in Exchange.entries) {
                val rng = Random(seed++)
                val rate = exchangeRates[exchange] ?: 0.01
                val priceOffsetPct = (rng.nextDouble() - 0.5) * 0.0018
                val markPrice = basePrice * (1.0 + priceOffsetPct)
                val indexPrice = basePrice * (1.0 + priceOffsetPct * 0.35)
                val oi = when (symbol) {
                    "BTC/USDT" -> 180_000_000.0 + rng.nextDouble() * 950_000_000.0
                    "ETH/USDT" -> 95_000_000.0 + rng.nextDouble() * 520_000_000.0
                    else -> 28_000_000.0 + rng.nextDouble() * 180_000_000.0
                }
                val sparkline = List(10) { idx ->
                    rate + (rng.nextDouble() - 0.5) * 0.0085 + (idx - 5) * 0.0004
                }
                result.add(
                    FundingRateQuote(
                        symbol = symbol,
                        exchange = exchange,
                        rate8hPercent = rate,
                        markPrice = markPrice,
                        indexPrice = indexPrice,
                        openInterestUsd = oi,
                        sparkline = sparkline,
                    ),
                )
            }
        }
        return result
    }

    override fun tickSimulatedRates(current: List<FundingRateQuote>): List<FundingRateQuote> {
        return current.map { q ->
            val drift = (Random.nextDouble() - 0.5) * 0.0018
            val priceDrift = (Random.nextDouble() - 0.5) * 0.0009
            val newRate = (q.rate8hPercent + drift).coerceIn(-0.045, 0.095)
            val newMark = q.markPrice * (1.0 + priceDrift)
            val updatedSpark = (q.sparkline.drop(1) + newRate)
            q.copy(
                rate8hPercent = newRate,
                markPrice = newMark,
                sparkline = updatedSpark,
            )
        }
    }

    override fun computeBestOpportunities(quotes: List<FundingRateQuote>): List<SpreadOpportunity> {
        return quotes.groupBy { it.symbol }.mapNotNull { (symbol, list) ->
            if (list.size < 2) return@mapNotNull null
            val lowest = list.minByOrNull { it.rate8hPercent } ?: return@mapNotNull null
            val highest = list.maxByOrNull { it.rate8hPercent } ?: return@mapNotNull null
            if (lowest.exchange == highest.exchange) return@mapNotNull null
            SpreadOpportunity(
                symbol = symbol,
                longExchange = lowest.exchange,
                shortExchange = highest.exchange,
                longRate8hPct = lowest.rate8hPercent,
                shortRate8hPct = highest.rate8hPercent,
                markPrice = (lowest.markPrice + highest.markPrice) / 2.0,
            )
        }.sortedByDescending { it.netYield8hPct }
    }

    override fun initialPositions(): List<OpenHedgePosition> = listOf(
        OpenHedgePosition(
            id = "pos_btc_01",
            symbol = "BTC/USDT",
            legA = HedgeLeg(
                exchange = Exchange.SHARK_EXCHANGE,
                side = PositionSide.LONG,
                leverage = 5,
                entryPrice = 96120.00,
                markPrice = 96410.50,
                coinQuantity = 0.30,
                fundingRate8hPct = 0.0062,
                feePaidUsd = 14.42,
            ),
            legB = HedgeLeg(
                exchange = Exchange.BYBIT,
                side = PositionSide.SHORT,
                leverage = 4,
                entryPrice = 96185.00,
                markPrice = 96452.20,
                coinQuantity = 0.30,
                fundingRate8hPct = 0.0294,
                feePaidUsd = 15.87,
            ),
            openedAtLabel = "Today · 02:14 UTC",
            fundingCollectedUsd = 48.62,
            safeguardStatus = "DELTA LOCKED · EQUAL QTY",
        ),
        OpenHedgePosition(
            id = "pos_sol_02",
            symbol = "SOL/USDT",
            legA = HedgeLeg(
                exchange = Exchange.MUDREX,
                side = PositionSide.LONG,
                leverage = 3,
                entryPrice = 216.80,
                markPrice = 218.42,
                coinQuantity = 60.0,
                fundingRate8hPct = 0.0108,
                feePaidUsd = 6.50,
            ),
            legB = HedgeLeg(
                exchange = Exchange.COINDCX,
                side = PositionSide.SHORT,
                leverage = 5,
                entryPrice = 217.12,
                markPrice = 218.60,
                coinQuantity = 60.0,
                fundingRate8hPct = 0.0462,
                feePaidUsd = 6.51,
            ),
            openedAtLabel = "Yesterday · 18:05 UTC",
            fundingCollectedUsd = 71.40,
            safeguardStatus = "DELTA LOCKED · EQUAL QTY",
        ),
        OpenHedgePosition(
            id = "pos_eth_03",
            symbol = "ETH/USDT",
            legA = HedgeLeg(
                exchange = Exchange.BINANCE,
                side = PositionSide.LONG,
                leverage = 5,
                entryPrice = 3495.40,
                markPrice = 3482.80,
                coinQuantity = 4.5,
                fundingRate8hPct = 0.0096,
                feePaidUsd = 6.29,
            ),
            legB = HedgeLeg(
                exchange = Exchange.KUCOIN,
                side = PositionSide.SHORT,
                leverage = 5,
                entryPrice = 3498.10,
                markPrice = 3485.10,
                coinQuantity = 4.5,
                fundingRate8hPct = 0.0221,
                feePaidUsd = 9.44,
            ),
            openedAtLabel = "Dec 23 · 08:00 UTC",
            fundingCollectedUsd = 39.18,
            safeguardStatus = "DELTA LOCKED · EQUAL QTY",
        ),
    )

    override fun initialFundingHistory(): List<FundingPaymentRecord> = listOf(
        FundingPaymentRecord("fh_1", "Today 08:00", "SOL/USDT", Exchange.COINDCX, PositionSide.SHORT, 60.0, 0.0462, 6.06),
        FundingPaymentRecord("fh_2", "Today 08:00", "SOL/USDT", Exchange.MUDREX, PositionSide.LONG, 60.0, 0.0108, -1.41),
        FundingPaymentRecord("fh_3", "Today 08:00", "BTC/USDT", Exchange.BYBIT, PositionSide.SHORT, 0.30, 0.0294, 8.51),
        FundingPaymentRecord("fh_4", "Today 08:00", "BTC/USDT", Exchange.SHARK_EXCHANGE, PositionSide.LONG, 0.30, 0.0062, -1.79),
        FundingPaymentRecord("fh_5", "Today 00:00", "ETH/USDT", Exchange.KUCOIN, PositionSide.SHORT, 4.5, 0.0221, 3.47),
        FundingPaymentRecord("fh_6", "Today 00:00", "ETH/USDT", Exchange.BINANCE, PositionSide.LONG, 4.5, 0.0096, -1.50),
        FundingPaymentRecord("fh_7", "Yesterday 16:00", "BTC/USDT", Exchange.BYBIT, PositionSide.SHORT, 0.30, 0.0312, 9.02),
        FundingPaymentRecord("fh_8", "Yesterday 16:00", "SOL/USDT", Exchange.COINDCX, PositionSide.SHORT, 60.0, 0.0439, 5.76),
    )

    override fun initialTradeHistory(): List<TradeExecutionRecord> = listOf(
        TradeExecutionRecord(
            id = "tr_101",
            timestampLabel = "Today · 02:14 UTC",
            action = "OPEN HEDGE",
            symbol = "BTC/USDT",
            legADesc = "Shark Exchange · LONG 5x",
            legBDesc = "Bybit · SHORT 4x",
            coinQuantity = 0.30,
            status = ExecutionStatus.ATOMIC_FILLED,
            slippagePct = 0.04,
            feesUsd = 30.29,
            realizedPnlUsd = 0.0,
            note = "Both legs matched equal quantity (0.3000 BTC) inside 240ms window.",
        ),
        TradeExecutionRecord(
            id = "tr_102",
            timestampLabel = "Yesterday · 21:42 UTC",
            action = "OPEN HEDGE",
            symbol = "AVAX/USDT",
            legADesc = "Binance · LONG 10x",
            legBDesc = "CoinDCX · SHORT 10x",
            coinQuantity = 250.0,
            status = ExecutionStatus.SAFEGUARD_BLOCKED,
            slippagePct = 0.31,
            feesUsd = 0.0,
            realizedPnlUsd = 0.0,
            note = "Blocked by partial-fill guard: CoinDCX latency exceeded 600ms cap.",
        ),
        TradeExecutionRecord(
            id = "tr_103",
            timestampLabel = "Yesterday · 18:05 UTC",
            action = "OPEN HEDGE",
            symbol = "SOL/USDT",
            legADesc = "Mudrex · LONG 3x",
            legBDesc = "CoinDCX · SHORT 5x",
            coinQuantity = 60.0,
            status = ExecutionStatus.ATOMIC_FILLED,
            slippagePct = 0.06,
            feesUsd = 13.01,
            realizedPnlUsd = 0.0,
            note = "Simulated dual-leg lock confirmed with auto-unwind armed.",
        ),
        TradeExecutionRecord(
            id = "tr_104",
            timestampLabel = "Dec 22 · 11:30 UTC",
            action = "CLOSE HEDGE",
            symbol = "XRP/USDT",
            legADesc = "Mudrex · LONG 3x",
            legBDesc = "Bybit · SHORT 3x",
            coinQuantity = 4500.0,
            status = ExecutionStatus.SIMULATED_CLOSED,
            slippagePct = 0.05,
            feesUsd = 11.74,
            realizedPnlUsd = 128.45,
            note = "Captured 5 funding settlements before closing spread.",
        ),
    )

    override fun initialExchangeVaultStatuses(): List<ExchangeCredentialStatus> = listOf(
        ExchangeCredentialStatus(Exchange.BINANCE, true, "enc_kms_bin•••9a4f", false),
        ExchangeCredentialStatus(Exchange.KUCOIN, true, "enc_kms_kcs•••3d1c", false),
        ExchangeCredentialStatus(Exchange.MUDREX, false, null, false),
        ExchangeCredentialStatus(Exchange.BYBIT, true, "enc_kms_byb•••7e2b", false),
        ExchangeCredentialStatus(Exchange.BITGET, true, "enc_kms_bgt•••5c8a", false),
        ExchangeCredentialStatus(Exchange.SHARK_EXCHANGE, false, null, false),
        ExchangeCredentialStatus(Exchange.COINDCX, true, "enc_kms_cdx•••1f6e", false),
        ExchangeCredentialStatus(Exchange.DELTA_EXCHANGE, false, null, false),
    )

    override fun initialAdminUsers(): List<AdminManagedUser> = listOf(
        AdminManagedUser(
            id = "usr_trader_001",
            name = "Aarav Mehta",
            email = "trader@fundingtrader.demo",
            role = UserRole.TRADER,
            status = AccountStatus.ACTIVE,
            exchangeA = Exchange.BINANCE,
            exchangeB = Exchange.BYBIT,
            openPositions = 3,
            simulatedVolumeUsd = 482_500.0,
            netPnlUsd = 284.12,
            lastActiveLabel = "2m ago",
        ),
        AdminManagedUser(
            id = "usr_trader_002",
            name = "Sofia Lindqvist",
            email = "sofia.l@quantdesk.demo",
            role = UserRole.TRADER,
            status = AccountStatus.ACTIVE,
            exchangeA = Exchange.KUCOIN,
            exchangeB = Exchange.BITGET,
            openPositions = 5,
            simulatedVolumeUsd = 1_120_400.0,
            netPnlUsd = 942.85,
            lastActiveLabel = "6m ago",
        ),
        AdminManagedUser(
            id = "usr_trader_003",
            name = "Rohan Kulkarni",
            email = "rohan.k@alphahedge.demo",
            role = UserRole.TRADER,
            status = AccountStatus.KYC_PENDING,
            exchangeA = Exchange.MUDREX,
            exchangeB = Exchange.COINDCX,
            openPositions = 0,
            simulatedVolumeUsd = 64_200.0,
            netPnlUsd = 41.30,
            lastActiveLabel = "1h ago",
        ),
        AdminManagedUser(
            id = "usr_trader_004",
            name = "Marcus Chen",
            email = "m.chen@neutralfund.demo",
            role = UserRole.TRADER,
            status = AccountStatus.SUSPENDED,
            exchangeA = Exchange.SHARK_EXCHANGE,
            exchangeB = Exchange.DELTA_EXCHANGE,
            openPositions = 1,
            simulatedVolumeUsd = 318_000.0,
            netPnlUsd = -87.40,
            lastActiveLabel = "3d ago",
        ),
        AdminManagedUser(
            id = "usr_admin_001",
            name = "Elena Vance",
            email = "admin@fundingtrader.demo",
            role = UserRole.ADMIN,
            status = AccountStatus.ACTIVE,
            exchangeA = Exchange.BINANCE,
            exchangeB = Exchange.DELTA_EXCHANGE,
            openPositions = 2,
            simulatedVolumeUsd = 790_000.0,
            netPnlUsd = 612.18,
            lastActiveLabel = "Online",
        ),
    )

    override fun runPartialFillPreflight(
        draft: OrderDraft,
        quotes: List<FundingRateQuote>,
        safeguards: SafeguardConfig,
    ): ExecutionPreflightResult {
        val quoteA = quotes.find { it.symbol == draft.symbol && it.exchange == draft.exchangeA }
        val quoteB = quotes.find { it.symbol == draft.symbol && it.exchange == draft.exchangeB }
        val checks = mutableListOf<PreflightCheck>()

        val distinct = draft.exchangeA != draft.exchangeB
        checks.add(
            PreflightCheck(
                label = "Distinct Exchanges",
                passed = distinct,
                detail = if (distinct) "${draft.exchangeA.displayName} ↔ ${draft.exchangeB.displayName}" else "Select two different exchanges",
            ),
        )

        val validQty = draft.coinQuantity > 0.0
        checks.add(
            PreflightCheck(
                label = "Equal Quantity Lock",
                passed = validQty,
                detail = "Leg A & Leg B locked identically at ${draft.coinQuantity} ${draft.symbol.substringBefore("/")}",
            ),
        )

        val divergenceBps = if (quoteA != null && quoteB != null && quoteA.markPrice > 0.0) {
            (abs(quoteA.markPrice - quoteB.markPrice) / quoteA.markPrice) * 10_000.0
        } else {
            0.0
        }
        val divergenceOk = divergenceBps <= safeguards.maxPriceDivergenceBps
        checks.add(
            PreflightCheck(
                label = "Price Divergence Guard",
                passed = divergenceOk,
                detail = "${String.format(java.util.Locale.US, "%.1f", divergenceBps)} bps (limit ${safeguards.maxPriceDivergenceBps} bps)",
            ),
        )

        val maxLatency = maxOf(draft.exchangeA.avgLatencyMs, draft.exchangeB.avgLatencyMs)
        val latencyOk = maxLatency <= safeguards.maxLegTimeoutMs
        checks.add(
            PreflightCheck(
                label = "Leg Timeout & Sync",
                passed = latencyOk,
                detail = "Worst latency ${maxLatency}ms / cap ${safeguards.maxLegTimeoutMs}ms",
            ),
        )

        val estSlippage = 0.04 + (maxLatency / 1200.0) * 0.06
        val slippageOk = estSlippage <= safeguards.maxSlippagePct
        checks.add(
            PreflightCheck(
                label = "Slippage Ceiling",
                passed = slippageOk,
                detail = "Est. ${String.format(java.util.Locale.US, "%.2f", estSlippage)}% / max ${String.format(java.util.Locale.US, "%.2f", safeguards.maxSlippagePct)}%",
            ),
        )

        checks.add(
            PreflightCheck(
                label = "Auto-Unwind Safeguard",
                passed = safeguards.autoUnwindOnPartialFill,
                detail = if (safeguards.autoUnwindOnPartialFill) "Rollback Leg A if Leg B fails" else "Disabled (risk higher)",
            ),
        )

        checks.add(
            PreflightCheck(
                label = "Dry-Run Simulation Lock",
                passed = safeguards.dryRunSimulationOnly,
                detail = "Zero real exchange orders sent",
            ),
        )

        val blocking = checks.firstOrNull { !it.passed && it.label != "Auto-Unwind Safeguard" }
        return ExecutionPreflightResult(
            allowed = blocking == null,
            checks = checks,
            blockingReason = blocking?.let { "${it.label} failed: ${it.detail}" },
        )
    }
}
