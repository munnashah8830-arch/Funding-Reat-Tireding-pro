package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CandlestickChart
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.CandlestickChart
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.UserRole
import com.example.ui.AppDestination
import com.example.ui.FundingUiState
import com.example.ui.MainViewModel
import com.example.ui.components.AppTopHeader
import com.example.ui.components.AtomicPreflightDialog
import com.example.ui.components.CloseHedgeDialog
import com.example.ui.components.FloatingStatusBanner
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.FundingRatesScreen
import com.example.ui.screens.PositionsScreen
import com.example.ui.screens.SecurityScreen
import com.example.ui.screens.TradeDashboardScreen
import com.example.ui.theme.FundingRateTraderTheme
import com.example.ui.theme.TradingTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FundingRateTraderTheme {
                FundingRateTraderApp()
            }
        }
    }
}

private data class NavItemSpec(
    val destination: AppDestination,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

@Composable
fun FundingRateTraderApp(
    viewModel: MainViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val session = state.session

    if (session == null) {
        AuthScreen(
            providerMode = state.authProviderMode,
            demoCredentials = state.demoCredentials,
            isLoading = state.authLoading,
            errorMessage = state.authError,
            onSignIn = viewModel::signIn,
            onRegister = viewModel::register,
            onClearError = viewModel::clearAuthError,
        )
        return
    }

    // Back button returns from secondary screens to Trade Dashboard
    BackHandler(enabled = state.currentDestination != AppDestination.DASHBOARD) {
        viewModel.navigateTo(AppDestination.DASHBOARD)
    }

    val navItems = buildList {
        add(NavItemSpec(AppDestination.DASHBOARD, Icons.Filled.SwapHoriz, Icons.Outlined.SwapHoriz))
        add(NavItemSpec(AppDestination.RATES, Icons.Filled.CandlestickChart, Icons.Outlined.CandlestickChart))
        add(NavItemSpec(AppDestination.POSITIONS, Icons.Filled.Layers, Icons.Outlined.Layers))
        add(NavItemSpec(AppDestination.SECURITY, Icons.Filled.Shield, Icons.Outlined.Shield))
        if (session.user.role == UserRole.ADMIN) {
            add(NavItemSpec(AppDestination.ADMIN, Icons.Filled.AdminPanelSettings, Icons.Outlined.AdminPanelSettings))
        }
    }

    val colors = TradingTheme.colors

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.surfaceDeep),
    ) {
        val useRail = maxWidth >= 600.dp

        if (useRail) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars),
            ) {
                NavigationRail(
                    containerColor = colors.surfaceCard,
                    contentColor = colors.textSecondary,
                    modifier = Modifier.fillMaxHeight(),
                ) {
                    navItems.forEach { item ->
                        val selected = state.currentDestination == item.destination
                        NavigationRailItem(
                            selected = selected,
                            onClick = { viewModel.navigateTo(item.destination) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.destination.label,
                                )
                            },
                            label = { Text(item.destination.label) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = colors.blueBright,
                                selectedTextColor = colors.blueBright,
                                indicatorColor = colors.blueContainer,
                                unselectedIconColor = colors.textMuted,
                                unselectedTextColor = colors.textMuted,
                            ),
                            modifier = Modifier.testTag("nav_${item.destination.name.lowercase()}"),
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    AppTopHeader(
                        user = session.user,
                        nextFundingSeconds = state.nextFundingSeconds,
                        screenTitle = destinationTitle(state.currentDestination),
                        onSignOut = viewModel::signOut,
                    )
                    FloatingStatusBanner(
                        message = state.statusBannerMessage,
                        onDismiss = viewModel::dismissBanner,
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .widthIn(max = 1040.dp)
                            .align(Alignment.CenterHorizontally),
                    ) {
                        ScreenContent(state = state, viewModel = viewModel)
                    }
                }
            }
        } else {
            Scaffold(
                containerColor = colors.surfaceDeep,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    Box(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
                        AppTopHeader(
                            user = session.user,
                            nextFundingSeconds = state.nextFundingSeconds,
                            screenTitle = destinationTitle(state.currentDestination),
                            onSignOut = viewModel::signOut,
                        )
                    }
                },
                bottomBar = {
                    NavigationBar(
                        containerColor = colors.surfaceCard,
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        navItems.forEach { item ->
                            val selected = state.currentDestination == item.destination
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.navigateTo(item.destination) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.destination.label,
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.destination.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = colors.blueBright,
                                    selectedTextColor = colors.blueBright,
                                    indicatorColor = colors.blueContainer,
                                    unselectedIconColor = colors.textMuted,
                                    unselectedTextColor = colors.textMuted,
                                ),
                                modifier = Modifier.testTag("nav_${item.destination.name.lowercase()}"),
                            )
                        }
                    }
                },
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    FloatingStatusBanner(
                        message = state.statusBannerMessage,
                        onDismiss = viewModel::dismissBanner,
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        ScreenContent(state = state, viewModel = viewModel)
                    }
                }
            }
        }
    }

    // Atomic Dual-Leg Preflight Safeguard Dialog (OPEN)
    val preflight = state.activePreflight
    if (preflight != null) {
        AtomicPreflightDialog(
            preflight = preflight,
            symbol = state.orderDraft.symbol,
            coinQuantity = state.orderDraft.coinQuantity,
            onConfirm = viewModel::confirmSimulatedOpen,
            onDismiss = viewModel::dismissOpenPreflight,
        )
    }

    // Close Hedge Confirmation Dialog (CLOSE)
    val pendingClose = state.pendingClosePosition
    if (pendingClose != null) {
        CloseHedgeDialog(
            position = pendingClose,
            onConfirm = viewModel::confirmSimulatedClose,
            onDismiss = viewModel::dismissCloseDialog,
        )
    }
}

@Composable
private fun ScreenContent(
    state: FundingUiState,
    viewModel: MainViewModel,
) {
    Crossfade(targetState = state.currentDestination, label = "screen_crossfade") { destination ->
        when (destination) {
            AppDestination.DASHBOARD -> TradeDashboardScreen(
                state = state,
                onSelectSymbol = viewModel::selectSymbol,
                onSelectExchangeA = viewModel::selectExchangeA,
                onSelectExchangeB = viewModel::selectExchangeB,
                onSelectSideA = viewModel::selectSideA,
                onSelectSideB = viewModel::selectSideB,
                onSelectLeverageA = viewModel::selectLeverageA,
                onSelectLeverageB = viewModel::selectLeverageB,
                onUpdateQuantity = viewModel::updateCoinQuantity,
                onRequestOpen = viewModel::requestOpenPreflight,
                onJumpToPositions = { viewModel.navigateTo(AppDestination.POSITIONS) },
            )
            AppDestination.RATES -> FundingRatesScreen(
                state = state,
                onRefresh = viewModel::manualRefreshRates,
                onLoadOpportunity = viewModel::loadOpportunityIntoDraft,
            )
            AppDestination.POSITIONS -> PositionsScreen(
                state = state,
                onSelectTab = viewModel::selectPositionsTab,
                onRequestClose = viewModel::requestClosePosition,
                onGoToTrade = { viewModel.navigateTo(AppDestination.DASHBOARD) },
            )
            AppDestination.SECURITY -> SecurityScreen(
                state = state,
                onUpdateSlippage = viewModel::updateSlippageCap,
                onUpdateTimeoutMs = viewModel::updateLegTimeoutMs,
                onToggleAutoUnwind = viewModel::toggleAutoUnwind,
            )
            AppDestination.ADMIN -> AdminDashboardScreen(
                state = state,
                onToggleSuspend = viewModel::toggleUserSuspension,
                onToggleDryRun = viewModel::toggleUserDryRunLock,
            )
        }
    }
}

private fun destinationTitle(destination: AppDestination): String = when (destination) {
    AppDestination.DASHBOARD -> "Funding Rate Trader"
    AppDestination.RATES -> "Funding Rates"
    AppDestination.POSITIONS -> "Positions & Ledger"
    AppDestination.SECURITY -> "Security & Vault"
    AppDestination.ADMIN -> "Admin Console"
}
