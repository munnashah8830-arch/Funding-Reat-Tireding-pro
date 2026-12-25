package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.auth.AuthRepository
import com.example.data.auth.AuthRepositoryProvider
import com.example.data.auth.DemoCredentialHint
import com.example.data.model.AccountStatus
import com.example.data.model.AdminManagedUser
import com.example.data.model.AuthProviderMode
import com.example.data.model.AuthSession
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
import com.example.data.model.SafeguardConfig
import com.example.data.model.SpreadOpportunity
import com.example.data.model.TradeExecutionRecord
import com.example.data.model.UserRole
import com.example.data.repository.SampleTradingRepository
import com.example.data.repository.TradingRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

enum class AppDestination(val label: String) {
    DASHBOARD("Trade"),
    RATES("Rates"),
    POSITIONS("Positions"),
    SECURITY("Vault"),
    ADMIN("Admin"),
}

enum class PositionsTab(val label: String) {
    OPEN("Open"),
    FUNDING("Funding"),
    TRADES("Trades"),
}

data class FundingUiState(
    val session: AuthSession? = null,
    val authProviderMode: AuthProviderMode = AuthProviderMode.PROTOTYPE_LOCAL,
    val authLoading: Boolean = false,
    val authError: String? = null,
    val demoCredentials: List<DemoCredentialHint> = emptyList(),
    val currentDestination: AppDestination = AppDestination.DASHBOARD,
    val positionsTab: PositionsTab = PositionsTab.OPEN,
    val supportedSymbols: List<String> = emptyList(),
    val leverageOptions: List<Int> = emptyList(),
    val fundingQuotes: List<FundingRateQuote> = emptyList(),
    val bestOpportunities: List<SpreadOpportunity> = emptyList(),
    val orderDraft: OrderDraft = OrderDraft(),
    val safeguards: SafeguardConfig = SafeguardConfig(),
    val openPositions: List<OpenHedgePosition> = emptyList(),
    val fundingHistory: List<FundingPaymentRecord> = emptyList(),
    val tradeHistory: List<TradeExecutionRecord> = emptyList(),
    val vaultStatuses: List<ExchangeCredentialStatus> = emptyList(),
    val adminUsers: List<AdminManagedUser> = emptyList(),
    val nextFundingSeconds: Long = 13_428L,
    val statusBannerMessage: String? = null,
    val simulatedAccountEquityUsd: Double = 25_000.0,
    val activePreflight: ExecutionPreflightResult? = null,
    val pendingClosePosition: OpenHedgePosition? = null,
)

class MainViewModel(
    private val authRepository: AuthRepository = AuthRepositoryProvider.create(),
    private val tradingRepository: TradingRepository = SampleTradingRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<FundingUiState> = _uiState.asStateFlow()

    init {
        startSimulatedTicker()
    }

    private fun createInitialState(): FundingUiState {
        val quotes = tradingRepository.initialFundingRates()
        val opportunities = tradingRepository.computeBestOpportunities(quotes)
        val initialDraft = opportunities.firstOrNull()?.let { best ->
            OrderDraft(
                symbol = best.symbol,
                exchangeA = best.longExchange,
                exchangeB = best.shortExchange,
                sideA = PositionSide.LONG,
                sideB = PositionSide.SHORT,
                leverageA = 5,
                leverageB = 5,
                coinQuantity = defaultQuantityFor(best.symbol),
            )
        } ?: OrderDraft()
        return FundingUiState(
            authProviderMode = authRepository.providerMode,
            demoCredentials = authRepository.demoAccounts(),
            supportedSymbols = tradingRepository.supportedSymbols,
            leverageOptions = tradingRepository.leverageOptions,
            fundingQuotes = quotes,
            bestOpportunities = opportunities,
            orderDraft = initialDraft,
            openPositions = tradingRepository.initialPositions(),
            fundingHistory = tradingRepository.initialFundingHistory(),
            tradeHistory = tradingRepository.initialTradeHistory(),
            vaultStatuses = tradingRepository.initialExchangeVaultStatuses(),
            adminUsers = tradingRepository.initialAdminUsers(),
        )
    }

    private fun startSimulatedTicker() {
        viewModelScope.launch {
            var tickCounter = 0
            while (true) {
                delay(1_000L)
                tickCounter++
                _uiState.update { state ->
                    val nextCountdown = if (state.nextFundingSeconds > 0L) {
                        state.nextFundingSeconds - 1L
                    } else {
                        28_800L
                    }
                    if (tickCounter % 4 == 0) {
                        val updatedQuotes = tradingRepository.tickSimulatedRates(state.fundingQuotes)
                        val updatedPositions = state.openPositions.map { pos ->
                            val qA = updatedQuotes.find { it.symbol == pos.symbol && it.exchange == pos.legA.exchange }
                            val qB = updatedQuotes.find { it.symbol == pos.symbol && it.exchange == pos.legB.exchange }
                            pos.copy(
                                legA = if (qA != null) pos.legA.copy(markPrice = qA.markPrice, fundingRate8hPct = qA.rate8hPercent) else pos.legA,
                                legB = if (qB != null) pos.legB.copy(markPrice = qB.markPrice, fundingRate8hPct = qB.rate8hPercent) else pos.legB,
                            )
                        }
                        state.copy(
                            nextFundingSeconds = nextCountdown,
                            fundingQuotes = updatedQuotes,
                            bestOpportunities = tradingRepository.computeBestOpportunities(updatedQuotes),
                            openPositions = updatedPositions,
                        )
                    } else {
                        state.copy(nextFundingSeconds = nextCountdown)
                    }
                }
            }
        }
    }

    // --- Authentication ---

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(authLoading = true, authError = null) }
            val result = authRepository.signIn(email, password)
            result.fold(
                onSuccess = { session ->
                    _uiState.update {
                        it.copy(
                            session = session,
                            authLoading = false,
                            authError = null,
                            currentDestination = AppDestination.DASHBOARD,
                            statusBannerMessage = "Signed in (${session.providerMode.label})",
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            authLoading = false,
                            authError = error.message ?: "Unable to sign in.",
                        )
                    }
                },
            )
        }
    }

    fun register(displayName: String, email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(authLoading = true, authError = null) }
            val result = authRepository.register(displayName, email, password)
            result.fold(
                onSuccess = { session ->
                    _uiState.update {
                        it.copy(
                            session = session,
                            authLoading = false,
                            authError = null,
                            currentDestination = AppDestination.DASHBOARD,
                            statusBannerMessage = "Account created · role assigned server-side: TRADER",
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            authLoading = false,
                            authError = error.message ?: "Registration failed.",
                        )
                    }
                },
            )
        }
    }

    fun signOut() {
        val currentSession = _uiState.value.session
        viewModelScope.launch {
            authRepository.signOut(currentSession)
            _uiState.update {
                it.copy(
                    session = null,
                    currentDestination = AppDestination.DASHBOARD,
                    activePreflight = null,
                    pendingClosePosition = null,
                    authError = null,
                )
            }
        }
    }

    fun clearAuthError() {
        _uiState.update { it.copy(authError = null) }
    }

    fun dismissBanner() {
        _uiState.update { it.copy(statusBannerMessage = null) }
    }

    // --- Navigation ---

    fun navigateTo(destination: AppDestination) {
        _uiState.update { state ->
            // Enforce role guard so traders cannot enter Admin view.
            if (destination == AppDestination.ADMIN && state.session?.user?.role != UserRole.ADMIN) {
                state.copy(statusBannerMessage = "Admin access requires server-assigned ADMIN role.")
            } else {
                state.copy(currentDestination = destination)
            }
        }
    }

    fun selectPositionsTab(tab: PositionsTab) {
        _uiState.update { it.copy(positionsTab = tab) }
    }

    // --- Rates & Order Draft Builder ---

    fun manualRefreshRates() {
        _uiState.update { state ->
            val updated = tradingRepository.tickSimulatedRates(state.fundingQuotes)
            state.copy(
                fundingQuotes = updated,
                bestOpportunities = tradingRepository.computeBestOpportunities(updated),
                statusBannerMessage = "Simulated funding rates refreshed across 8 exchanges.",
            )
        }
    }

    fun loadOpportunityIntoDraft(opportunity: SpreadOpportunity) {
        _uiState.update { state ->
            state.copy(
                orderDraft = state.orderDraft.copy(
                    symbol = opportunity.symbol,
                    exchangeA = opportunity.longExchange,
                    exchangeB = opportunity.shortExchange,
                    sideA = PositionSide.LONG,
                    sideB = PositionSide.SHORT,
                    coinQuantity = defaultQuantityFor(opportunity.symbol),
                ),
                currentDestination = AppDestination.DASHBOARD,
                statusBannerMessage = "Loaded ${opportunity.symbol}: LONG ${opportunity.longExchange.displayName} / SHORT ${opportunity.shortExchange.displayName}",
            )
        }
    }

    fun selectSymbol(symbol: String) {
        _uiState.update { state ->
            state.copy(
                orderDraft = state.orderDraft.copy(
                    symbol = symbol,
                    coinQuantity = defaultQuantityFor(symbol),
                ),
            )
        }
    }

    fun selectExchangeA(exchange: Exchange) {
        _uiState.update { state ->
            val adjustedB = if (state.orderDraft.exchangeB == exchange) {
                Exchange.entries.first { it != exchange }
            } else {
                state.orderDraft.exchangeB
            }
            state.copy(orderDraft = state.orderDraft.copy(exchangeA = exchange, exchangeB = adjustedB))
        }
    }

    fun selectExchangeB(exchange: Exchange) {
        _uiState.update { state ->
            val adjustedA = if (state.orderDraft.exchangeA == exchange) {
                Exchange.entries.first { it != exchange }
            } else {
                state.orderDraft.exchangeA
            }
            state.copy(orderDraft = state.orderDraft.copy(exchangeA = adjustedA, exchangeB = exchange))
        }
    }

    fun selectSideA(side: PositionSide) {
        _uiState.update { it.copy(orderDraft = it.orderDraft.copy(sideA = side)) }
    }

    fun selectSideB(side: PositionSide) {
        _uiState.update { it.copy(orderDraft = it.orderDraft.copy(sideB = side)) }
    }

    fun selectLeverageA(leverage: Int) {
        _uiState.update { it.copy(orderDraft = it.orderDraft.copy(leverageA = leverage)) }
    }

    fun selectLeverageB(leverage: Int) {
        _uiState.update { it.copy(orderDraft = it.orderDraft.copy(leverageB = leverage)) }
    }

    fun updateCoinQuantity(quantity: Double) {
        val safeQty = quantity.coerceAtLeast(0.0)
        _uiState.update { it.copy(orderDraft = it.orderDraft.copy(coinQuantity = safeQty)) }
    }

    // --- Open / Close Simulated Atomic Dual-Leg Positions ---

    fun requestOpenPreflight() {
        val state = _uiState.value
        val result = tradingRepository.runPartialFillPreflight(
            draft = state.orderDraft,
            quotes = state.fundingQuotes,
            safeguards = state.safeguards,
        )
        _uiState.update { it.copy(activePreflight = result) }
    }

    fun dismissOpenPreflight() {
        _uiState.update { it.copy(activePreflight = null) }
    }

    fun confirmSimulatedOpen() {
        val state = _uiState.value
        val preflight = state.activePreflight ?: return
        val draft = state.orderDraft
        val qA = state.fundingQuotes.find { it.symbol == draft.symbol && it.exchange == draft.exchangeA } ?: return
        val qB = state.fundingQuotes.find { it.symbol == draft.symbol && it.exchange == draft.exchangeB } ?: return

        if (!preflight.allowed) {
            val blockedRecord = TradeExecutionRecord(
                id = "tr_${UUID.randomUUID().toString().take(6)}",
                timestampLabel = "Just now",
                action = "OPEN HEDGE",
                symbol = draft.symbol,
                legADesc = "${draft.exchangeA.displayName} · ${draft.sideA.label} ${draft.leverageA}x",
                legBDesc = "${draft.exchangeB.displayName} · ${draft.sideB.label} ${draft.leverageB}x",
                coinQuantity = draft.coinQuantity,
                status = ExecutionStatus.SAFEGUARD_BLOCKED,
                slippagePct = 0.0,
                feesUsd = 0.0,
                realizedPnlUsd = 0.0,
                note = preflight.blockingReason ?: "Blocked by partial execution safeguard.",
            )
            _uiState.update {
                it.copy(
                    activePreflight = null,
                    tradeHistory = listOf(blockedRecord) + it.tradeHistory,
                    statusBannerMessage = "Safeguard blocked order: no real trade executed.",
                )
            }
            return
        }

        val feeA = draft.coinQuantity * qA.markPrice * (draft.exchangeA.takerFeePct / 100.0)
        val feeB = draft.coinQuantity * qB.markPrice * (draft.exchangeB.takerFeePct / 100.0)
        val deltaNote = if (draft.sideA != draft.sideB) "DELTA LOCKED · EQUAL QTY" else "DIRECTIONAL · EQUAL QTY"

        val newPosition = OpenHedgePosition(
            id = "pos_${UUID.randomUUID().toString().take(6)}",
            symbol = draft.symbol,
            legA = HedgeLeg(
                exchange = draft.exchangeA,
                side = draft.sideA,
                leverage = draft.leverageA,
                entryPrice = qA.markPrice,
                markPrice = qA.markPrice,
                coinQuantity = draft.coinQuantity,
                fundingRate8hPct = qA.rate8hPercent,
                feePaidUsd = feeA,
            ),
            legB = HedgeLeg(
                exchange = draft.exchangeB,
                side = draft.sideB,
                leverage = draft.leverageB,
                entryPrice = qB.markPrice,
                markPrice = qB.markPrice,
                coinQuantity = draft.coinQuantity,
                fundingRate8hPct = qB.rate8hPercent,
                feePaidUsd = feeB,
            ),
            openedAtLabel = "Just now (Sim)",
            fundingCollectedUsd = 0.0,
            safeguardStatus = deltaNote,
        )

        val tradeRecord = TradeExecutionRecord(
            id = "tr_${UUID.randomUUID().toString().take(6)}",
            timestampLabel = "Just now",
            action = "OPEN HEDGE",
            symbol = draft.symbol,
            legADesc = "${draft.exchangeA.displayName} · ${draft.sideA.label} ${draft.leverageA}x",
            legBDesc = "${draft.exchangeB.displayName} · ${draft.sideB.label} ${draft.leverageB}x",
            coinQuantity = draft.coinQuantity,
            status = ExecutionStatus.ATOMIC_FILLED,
            slippagePct = 0.04,
            feesUsd = feeA + feeB,
            realizedPnlUsd = 0.0,
            note = "Simulated atomic open completed with equal quantity on both legs.",
        )

        _uiState.update {
            it.copy(
                activePreflight = null,
                openPositions = listOf(newPosition) + it.openPositions,
                tradeHistory = listOf(tradeRecord) + it.tradeHistory,
                currentDestination = AppDestination.POSITIONS,
                positionsTab = PositionsTab.OPEN,
                statusBannerMessage = "Simulated ${draft.symbol} hedge opened (dry-run only).",
            )
        }
    }

    fun requestClosePosition(position: OpenHedgePosition) {
        _uiState.update { it.copy(pendingClosePosition = position) }
    }

    fun dismissCloseDialog() {
        _uiState.update { it.copy(pendingClosePosition = null) }
    }

    fun confirmSimulatedClose() {
        val position = _uiState.value.pendingClosePosition ?: return
        val realized = position.netTotalPnlUsd
        val closeFee = position.legA.notionalUsd * (position.legA.exchange.takerFeePct / 100.0) +
            position.legB.notionalUsd * (position.legB.exchange.takerFeePct / 100.0)

        val closeRecord = TradeExecutionRecord(
            id = "tr_${UUID.randomUUID().toString().take(6)}",
            timestampLabel = "Just now",
            action = "CLOSE HEDGE",
            symbol = position.symbol,
            legADesc = "${position.legA.exchange.displayName} · ${position.legA.side.label} ${position.legA.leverage}x",
            legBDesc = "${position.legB.exchange.displayName} · ${position.legB.side.label} ${position.legB.leverage}x",
            coinQuantity = position.equalCoinQuantity,
            status = ExecutionStatus.SIMULATED_CLOSED,
            slippagePct = 0.05,
            feesUsd = closeFee,
            realizedPnlUsd = realized,
            note = "Simulated dual-leg atomic close confirmed. No real trades executed.",
        )

        _uiState.update { state ->
            state.copy(
                pendingClosePosition = null,
                openPositions = state.openPositions.filterNot { it.id == position.id },
                tradeHistory = listOf(closeRecord) + state.tradeHistory,
                simulatedAccountEquityUsd = state.simulatedAccountEquityUsd + realized,
                positionsTab = PositionsTab.TRADES,
                statusBannerMessage = "Closed ${position.symbol} simulated hedge.",
            )
        }
    }

    // --- Safeguards & Security Settings ---

    fun updateSlippageCap(pct: Double) {
        _uiState.update { it.copy(safeguards = it.safeguards.copy(maxSlippagePct = pct.coerceIn(0.05, 1.0))) }
    }

    fun updateLegTimeoutMs(ms: Int) {
        _uiState.update { it.copy(safeguards = it.safeguards.copy(maxLegTimeoutMs = ms.coerceIn(150, 2000))) }
    }

    fun toggleAutoUnwind(enabled: Boolean) {
        _uiState.update { it.copy(safeguards = it.safeguards.copy(autoUnwindOnPartialFill = enabled)) }
    }

    // --- Admin User Management (Simulated Server Actions, Role-Gated) ---

    fun toggleUserSuspension(userId: String) {
        val current = _uiState.value
        if (current.session?.user?.role != UserRole.ADMIN) return
        _uiState.update { state ->
            val updated = state.adminUsers.map { u ->
                if (u.id == userId && u.role != UserRole.ADMIN) {
                    val nextStatus = if (u.status == AccountStatus.SUSPENDED) AccountStatus.ACTIVE else AccountStatus.SUSPENDED
                    u.copy(status = nextStatus)
                } else {
                    u
                }
            }
            state.copy(
                adminUsers = updated,
                statusBannerMessage = "Simulated backend policy updated for user $userId.",
            )
        }
    }

    fun toggleUserDryRunLock(userId: String) {
        val current = _uiState.value
        if (current.session?.user?.role != UserRole.ADMIN) return
        _uiState.update { state ->
            val updated = state.adminUsers.map { u ->
                if (u.id == userId) u.copy(dryRunEnforced = !u.dryRunEnforced) else u
            }
            state.copy(
                adminUsers = updated,
                statusBannerMessage = "Dry-run guard toggled (prototype stays simulated).",
            )
        }
    }

    private fun defaultQuantityFor(symbol: String): Double = when (symbol) {
        "BTC/USDT" -> 0.25
        "ETH/USDT" -> 3.0
        "SOL/USDT" -> 40.0
        "BNB/USDT" -> 12.0
        "AVAX/USDT" -> 180.0
        else -> 3500.0
    }
}
