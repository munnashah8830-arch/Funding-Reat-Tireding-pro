package com.example.data.model

import androidx.compose.ui.graphics.Color

enum class Exchange(
    val displayName: String,
    val shortCode: String,
    val brandColor: Color,
    val takerFeePct: Double,
    val makerFeePct: Double,
    val avgLatencyMs: Int,
    val gatewayStatus: GatewayStatus,
) {
    BINANCE("Binance", "BNB", Color(0xFFF3BA2F), 0.04, 0.02, 28, GatewayStatus.ONLINE_SIM),
    KUCOIN("KuCoin", "KCS", Color(0xFF23AF91), 0.06, 0.02, 41, GatewayStatus.ONLINE_SIM),
    MUDREX("Mudrex", "MDX", Color(0xFF5B8DEF), 0.05, 0.02, 56, GatewayStatus.ONLINE_SIM),
    BYBIT("Bybit", "BYB", Color(0xFFF7A600), 0.055, 0.02, 31, GatewayStatus.ONLINE_SIM),
    BITGET("Bitget", "BGT", Color(0xFF00D4C8), 0.06, 0.02, 38, GatewayStatus.ONLINE_SIM),
    SHARK_EXCHANGE("Shark Exchange", "SHK", Color(0xFF38BDF8), 0.05, 0.015, 64, GatewayStatus.ONLINE_SIM),
    COINDCX("CoinDCX", "CDX", Color(0xFF818CF8), 0.05, 0.02, 72, GatewayStatus.DEGRADED_SIM),
    DELTA_EXCHANGE("Delta Exchange", "DLT", Color(0xFF34D399), 0.05, 0.02, 49, GatewayStatus.ONLINE_SIM),
}

enum class GatewayStatus(val label: String) {
    ONLINE_SIM("Simulated OK"),
    DEGRADED_SIM("High Latency (Sim)"),
    PAUSED_SIM("Paused"),
}

enum class PositionSide(val label: String) {
    LONG("LONG"),
    SHORT("SHORT"),
}

/**
 * Security boundary: UserRole is strictly assigned server-side (e.g., Supabase JWT app_metadata).
 * Client registration forms can never request or elevate to [ADMIN].
 */
enum class UserRole(val badgeLabel: String) {
    TRADER("TRADER · SERVER ROLE"),
    ADMIN("ADMIN · SERVER ROLE"),
}

enum class AccountStatus(val label: String) {
    ACTIVE("Active"),
    SUSPENDED("Suspended"),
    KYC_PENDING("KYC Pending"),
}

enum class AuthProviderMode(val label: String) {
    SUPABASE_LIVE("Supabase Auth Live"),
    PROTOTYPE_LOCAL("Prototype Auth Mode"),
}

data class UserProfile(
    val id: String,
    val email: String,
    val displayName: String,
    val role: UserRole,
    val status: AccountStatus,
    val preferredExchangeA: Exchange = Exchange.BINANCE,
    val preferredExchangeB: Exchange = Exchange.BYBIT,
)

data class AuthSession(
    val user: UserProfile,
    val providerMode: AuthProviderMode,
    val accessTokenPreview: String,
)

data class FundingRateQuote(
    val symbol: String,
    val exchange: Exchange,
    /** 8-hour funding rate expressed in percentage (e.g. 0.0125 means +0.0125% per 8h). */
    val rate8hPercent: Double,
    val markPrice: Double,
    val indexPrice: Double,
    val openInterestUsd: Double,
    val sparkline: List<Double>,
) {
    val annualizedAprPercent: Double
        get() = rate8hPercent * 3.0 * 365.0
}

data class SpreadOpportunity(
    val symbol: String,
    val longExchange: Exchange,
    val shortExchange: Exchange,
    val longRate8hPct: Double,
    val shortRate8hPct: Double,
    val markPrice: Double,
) {
    /** Net 8h funding yield received when LONG pays negative / receives negative and SHORT receives positive. */
    val netYield8hPct: Double
        get() = shortRate8hPct - longRate8hPct

    val annualizedAprPct: Double
        get() = netYield8hPct * 3.0 * 365.0
}

data class SafeguardConfig(
    val maxSlippagePct: Double = 0.15,
    val maxLegTimeoutMs: Int = 600,
    val maxPriceDivergenceBps: Int = 25,
    val autoUnwindOnPartialFill: Boolean = true,
    /** Always locked ON in frontend prototype so no real orders are ever submitted. */
    val dryRunSimulationOnly: Boolean = true,
)

data class HedgeLeg(
    val exchange: Exchange,
    val side: PositionSide,
    val leverage: Int,
    val entryPrice: Double,
    val markPrice: Double,
    val coinQuantity: Double,
    val fundingRate8hPct: Double,
    val feePaidUsd: Double,
) {
    val notionalUsd: Double
        get() = coinQuantity * markPrice

    val marginRequiredUsd: Double
        get() = (coinQuantity * entryPrice) / leverage.coerceAtLeast(1)

    val unrealizedPnlUsd: Double
        get() = if (side == PositionSide.LONG) {
            (markPrice - entryPrice) * coinQuantity
        } else {
            (entryPrice - markPrice) * coinQuantity
        }

    /** Positive means user receives funding at settlement. */
    val expectedFundingPayoutUsd: Double
        get() = if (side == PositionSide.SHORT) {
            notionalUsd * (fundingRate8hPct / 100.0)
        } else {
            -notionalUsd * (fundingRate8hPct / 100.0)
        }
}

data class OpenHedgePosition(
    val id: String,
    val symbol: String,
    val legA: HedgeLeg,
    val legB: HedgeLeg,
    val openedAtLabel: String,
    val fundingCollectedUsd: Double,
    val safeguardStatus: String = "DELTA LOCKED · EQUAL QTY",
) {
    val equalCoinQuantity: Double
        get() = legA.coinQuantity

    val netUnrealizedPnlUsd: Double
        get() = legA.unrealizedPnlUsd + legB.unrealizedPnlUsd

    val netTotalPnlUsd: Double
        get() = netUnrealizedPnlUsd + fundingCollectedUsd - legA.feePaidUsd - legB.feePaidUsd

    val totalMarginUsd: Double
        get() = legA.marginRequiredUsd + legB.marginRequiredUsd

    val netSpread8hPct: Double
        get() {
            val contributionA = if (legA.side == PositionSide.SHORT) legA.fundingRate8hPct else -legA.fundingRate8hPct
            val contributionB = if (legB.side == PositionSide.SHORT) legB.fundingRate8hPct else -legB.fundingRate8hPct
            return contributionA + contributionB
        }

    val estimatedAprPct: Double
        get() = netSpread8hPct * 3.0 * 365.0
}

data class FundingPaymentRecord(
    val id: String,
    val timestampLabel: String,
    val symbol: String,
    val exchange: Exchange,
    val side: PositionSide,
    val coinQuantity: Double,
    val rate8hPct: Double,
    val payoutUsd: Double,
)

enum class ExecutionStatus(val label: String) {
    ATOMIC_FILLED("ATOMIC FILL (SIM)"),
    SIMULATED_CLOSED("CLOSED (SIM)"),
    SAFEGUARD_BLOCKED("SAFEGUARD BLOCKED"),
}

data class TradeExecutionRecord(
    val id: String,
    val timestampLabel: String,
    val action: String,
    val symbol: String,
    val legADesc: String,
    val legBDesc: String,
    val coinQuantity: Double,
    val status: ExecutionStatus,
    val slippagePct: Double,
    val feesUsd: Double,
    val realizedPnlUsd: Double,
    val note: String,
)

data class ExchangeCredentialStatus(
    val exchange: Exchange,
    val vaultConnected: Boolean,
    val keyFingerprint: String?,
    val withdrawalPermissionEnabled: Boolean = false,
    val tradingMode: String = "Backend Encrypted Vault (Read-Only Spec)",
)

data class AdminManagedUser(
    val id: String,
    val name: String,
    val email: String,
    val role: UserRole,
    val status: AccountStatus,
    val exchangeA: Exchange,
    val exchangeB: Exchange,
    val openPositions: Int,
    val simulatedVolumeUsd: Double,
    val netPnlUsd: Double,
    val lastActiveLabel: String,
    val dryRunEnforced: Boolean = true,
)

data class ExecutionPreflightResult(
    val allowed: Boolean,
    val checks: List<PreflightCheck>,
    val blockingReason: String? = null,
)

data class PreflightCheck(
    val label: String,
    val passed: Boolean,
    val detail: String,
)

data class OrderDraft(
    val symbol: String = "BTC/USDT",
    val exchangeA: Exchange = Exchange.BINANCE,
    val exchangeB: Exchange = Exchange.BYBIT,
    val sideA: PositionSide = PositionSide.LONG,
    val sideB: PositionSide = PositionSide.SHORT,
    val leverageA: Int = 5,
    val leverageB: Int = 5,
    val coinQuantity: Double = 0.25,
)
