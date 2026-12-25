package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Exchange
import com.example.data.model.FundingRateQuote
import com.example.data.model.PositionSide
import com.example.ui.FundingUiState
import com.example.ui.components.ExchangeBadge
import com.example.ui.components.StatusPill
import com.example.ui.components.TradingCard
import com.example.ui.theme.NumericTextStyles
import com.example.ui.theme.TradingTheme
import com.example.util.Formatters
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TradeDashboardScreen(
    state: FundingUiState,
    onSelectSymbol: (String) -> Unit,
    onSelectExchangeA: (Exchange) -> Unit,
    onSelectExchangeB: (Exchange) -> Unit,
    onSelectSideA: (PositionSide) -> Unit,
    onSelectSideB: (PositionSide) -> Unit,
    onSelectLeverageA: (Int) -> Unit,
    onSelectLeverageB: (Int) -> Unit,
    onUpdateQuantity: (Double) -> Unit,
    onRequestOpen: () -> Unit,
    onJumpToPositions: () -> Unit,
) {
    val colors = TradingTheme.colors
    val draft = state.orderDraft
    val baseAsset = Formatters.baseAsset(draft.symbol)
    val quoteA = state.fundingQuotes.find { it.symbol == draft.symbol && it.exchange == draft.exchangeA }
    val quoteB = state.fundingQuotes.find { it.symbol == draft.symbol && it.exchange == draft.exchangeB }

    var pickingExchangeForLeg by remember { mutableStateOf<Int?>(null) }

    val totalUnrealizedPnl = state.openPositions.sumOf { it.netUnrealizedPnlUsd }
    val totalFundingEarned = state.openPositions.sumOf { it.fundingCollectedUsd }
    val topApr = state.bestOpportunities.firstOrNull()?.annualizedAprPct ?: 0.0

    val notionalA = draft.coinQuantity * (quoteA?.markPrice ?: 0.0)
    val notionalB = draft.coinQuantity * (quoteB?.markPrice ?: 0.0)
    val marginA = notionalA / draft.leverageA.coerceAtLeast(1)
    val marginB = notionalB / draft.leverageB.coerceAtLeast(1)
    val contribA = if (draft.sideA == PositionSide.SHORT) (quoteA?.rate8hPercent ?: 0.0) else -(quoteA?.rate8hPercent ?: 0.0)
    val contribB = if (draft.sideB == PositionSide.SHORT) (quoteB?.rate8hPercent ?: 0.0) else -(quoteB?.rate8hPercent ?: 0.0)
    val netSpread8hPct = contribA + contribB
    val netSpreadAprPct = netSpread8hPct * 3.0 * 365.0
    val estPayout8hUsd = ((notionalA + notionalB) / 2.0) * (netSpread8hPct / 100.0)
    val estOpenFeesUsd = notionalA * (draft.exchangeA.takerFeePct / 100.0) + notionalB * (draft.exchangeB.takerFeePct / 100.0)
    val isDeltaNeutral = draft.sideA != draft.sideB

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.surfaceDeep),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // 1. Portfolio Summary Hero Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.large)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                colors.blueContainer.copy(alpha = 0.82f),
                                colors.surfaceCard,
                                colors.profitContainer.copy(alpha = 0.45f),
                            ),
                        ),
                    ),
            ) {
                Surface(
                    color = Color.Transparent,
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, colors.blue.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = "SIMULATED EQUITY",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary,
                                )
                                Text(
                                    text = Formatters.usd(state.simulatedAccountEquityUsd + totalUnrealizedPnl),
                                    style = NumericTextStyles.HeroValue,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = colors.goldContainer,
                                border = BorderStroke(1.dp, colors.gold.copy(alpha = 0.5f)),
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalAlignment = Alignment.End,
                                ) {
                                    Text(
                                        text = "TOP APR",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.gold,
                                    )
                                    Text(
                                        text = Formatters.apr(topApr),
                                        style = NumericTextStyles.TableValue.copy(fontWeight = FontWeight.Bold),
                                        color = colors.goldBright,
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            MiniKpiBox(
                                label = "Unrealized P&L",
                                value = Formatters.usd(totalUnrealizedPnl, showSign = true),
                                valueColor = if (totalUnrealizedPnl >= 0) colors.profitBright else colors.lossBright,
                                modifier = Modifier.weight(1f),
                            )
                            MiniKpiBox(
                                label = "Funding Earned",
                                value = Formatters.usd(totalFundingEarned, showSign = true),
                                valueColor = colors.profitBright,
                                modifier = Modifier.weight(1f),
                            )
                            MiniKpiBox(
                                label = "Active Hedges",
                                value = "${state.openPositions.size} pairs",
                                valueColor = colors.blueBright,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onJumpToPositions() },
                            )
                        }
                    }
                }
            }
        }

        // 2. Symbol Selector Row
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Dual-Exchange Hedge Terminal",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    StatusPill(
                        text = if (isDeltaNeutral) "DELTA NEUTRAL" else "DIRECTIONAL",
                        accentColor = if (isDeltaNeutral) colors.profitBright else colors.goldBright,
                        containerColor = if (isDeltaNeutral) colors.profitContainer else colors.goldContainer,
                    )
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.supportedSymbols) { symbol ->
                        val selected = draft.symbol == symbol
                        Surface(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectSymbol(symbol) }
                                .testTag("symbol_chip_${symbol.substringBefore("/")}"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) colors.blueContainer else colors.surfaceCard,
                            border = BorderStroke(1.dp, if (selected) colors.blue else colors.border),
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = symbol,
                                    style = NumericTextStyles.TableValue.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                    color = if (selected) colors.blueBright else colors.textSecondary,
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Leg A & Leg B Exchange Controls (Responsive Side-by-Side on Wide Screens)
        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val wide = maxWidth >= 640.dp
                if (wide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        LegConfigCard(
                            legLabel = "LEG A",
                            exchange = draft.exchangeA,
                            side = draft.sideA,
                            leverage = draft.leverageA,
                            leverageOptions = state.leverageOptions,
                            quote = quoteA,
                            marginRequiredUsd = marginA,
                            equalQtyDisplay = Formatters.coinQty(draft.coinQuantity, baseAsset),
                            onPickExchange = { pickingExchangeForLeg = 0 },
                            onSelectSide = onSelectSideA,
                            onSelectLeverage = onSelectLeverageA,
                            modifier = Modifier.weight(1f),
                        )
                        LegConfigCard(
                            legLabel = "LEG B",
                            exchange = draft.exchangeB,
                            side = draft.sideB,
                            leverage = draft.leverageB,
                            leverageOptions = state.leverageOptions,
                            quote = quoteB,
                            marginRequiredUsd = marginB,
                            equalQtyDisplay = Formatters.coinQty(draft.coinQuantity, baseAsset),
                            onPickExchange = { pickingExchangeForLeg = 1 },
                            onSelectSide = onSelectSideB,
                            onSelectLeverage = onSelectLeverageB,
                            modifier = Modifier.weight(1f),
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        LegConfigCard(
                            legLabel = "LEG A",
                            exchange = draft.exchangeA,
                            side = draft.sideA,
                            leverage = draft.leverageA,
                            leverageOptions = state.leverageOptions,
                            quote = quoteA,
                            marginRequiredUsd = marginA,
                            equalQtyDisplay = Formatters.coinQty(draft.coinQuantity, baseAsset),
                            onPickExchange = { pickingExchangeForLeg = 0 },
                            onSelectSide = onSelectSideA,
                            onSelectLeverage = onSelectLeverageA,
                        )
                        LegConfigCard(
                            legLabel = "LEG B",
                            exchange = draft.exchangeB,
                            side = draft.sideB,
                            leverage = draft.leverageB,
                            leverageOptions = state.leverageOptions,
                            quote = quoteB,
                            marginRequiredUsd = marginB,
                            equalQtyDisplay = Formatters.coinQty(draft.coinQuantity, baseAsset),
                            onPickExchange = { pickingExchangeForLeg = 1 },
                            onSelectSide = onSelectSideB,
                            onSelectLeverage = onSelectLeverageB,
                        )
                    }
                }
            }
        }

        // 4. Equal Coin Quantity Lock Control
        item {
            EqualQuantityLockCard(
                symbol = draft.symbol,
                quantity = draft.coinQuantity,
                exchangeA = draft.exchangeA,
                exchangeB = draft.exchangeB,
                notionalPerLegUsd = (notionalA + notionalB) / 2.0,
                onQuantityChange = onUpdateQuantity,
            )
        }

        // 5. Net Funding Spread Summary + OPEN / CLOSE Buttons
        item {
            TradingCard(
                borderColor = if (netSpread8hPct >= 0) colors.gold.copy(alpha = 0.55f) else colors.loss.copy(alpha = 0.45f),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "PROJECTED 8H NET YIELD",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary,
                        )
                        Text(
                            text = "${Formatters.fundingRate(netSpread8hPct)}  (${Formatters.usd(estPayout8hUsd, showSign = true)})",
                            style = NumericTextStyles.CardValue,
                            color = if (netSpread8hPct >= 0) colors.profitBright else colors.lossBright,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "EST. APR",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.gold,
                        )
                        Text(
                            text = Formatters.apr(netSpreadAprPct),
                            style = NumericTextStyles.CardValue,
                            color = colors.goldBright,
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    MetricPair("Combined Margin", Formatters.usd(marginA + marginB))
                    MetricPair("Est. Open Fees", Formatters.usd(estOpenFeesUsd))
                    MetricPair("Execution Mode", "Dry-Run Guard")
                }

                Spacer(Modifier.height(12.dp))

                // Partial Execution Safeguard Strip
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = colors.surfaceElevated,
                    border = BorderStroke(1.dp, colors.borderSubtle),
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = "Safeguards active",
                            tint = colors.blueBright,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Atomic guard active: max ${String.format(Locale.US, "%.2f", state.safeguards.maxSlippagePct)}% slippage · ${state.safeguards.maxLegTimeoutMs}ms leg sync · auto-unwind ON",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Primary OPEN & CLOSE action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = onRequestOpen,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.profit,
                            contentColor = Color(0xFF06101B),
                        ),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(52.dp)
                            .testTag("open_position_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "OPEN (SIM)",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        )
                    }

                    Button(
                        onClick = onJumpToPositions,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.lossContainer,
                            contentColor = colors.lossBright,
                        ),
                        border = BorderStroke(1.dp, colors.loss.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("close_positions_shortcut_button"),
                    ) {
                        Text(
                            text = "CLOSE (${state.openPositions.size})",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    // Exchange Picker Modal Bottom Sheet listing all 8 supported exchanges
    if (pickingExchangeForLeg != null) {
        val isLegA = pickingExchangeForLeg == 0
        val currentSelection = if (isLegA) draft.exchangeA else draft.exchangeB
        val otherSelection = if (isLegA) draft.exchangeB else draft.exchangeA
        ModalBottomSheet(
            onDismissRequest = { pickingExchangeForLeg = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = colors.surfaceCard,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Select ${if (isLegA) "Leg A" else "Leg B"} Exchange",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "Simulated funding rates for ${draft.symbol} across all 8 supported venues.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
                Spacer(Modifier.height(4.dp))
                Exchange.entries.forEach { exchange ->
                    val quote = state.fundingQuotes.find { it.symbol == draft.symbol && it.exchange == exchange }
                    val isSelected = exchange == currentSelection
                    val isOther = exchange == otherSelection
                    val rate = quote?.rate8hPercent ?: 0.0
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                if (isLegA) onSelectExchangeA(exchange) else onSelectExchangeB(exchange)
                                pickingExchangeForLeg = null
                            }
                            .testTag("exchange_option_${exchange.name.lowercase()}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) colors.blueContainer else colors.surfaceElevated,
                        border = BorderStroke(1.dp, if (isSelected) colors.blue else colors.borderSubtle),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                ExchangeBadge(exchange = exchange)
                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = exchange.displayName,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onBackground,
                                        )
                                        if (isOther) {
                                            StatusPill(
                                                text = if (isLegA) "LEG B" else "LEG A",
                                                accentColor = colors.goldBright,
                                                containerColor = colors.goldContainer,
                                            )
                                        }
                                    }
                                    Text(
                                        text = "Taker ${exchange.takerFeePct}% · Latency ${exchange.avgLatencyMs}ms",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textMuted,
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = Formatters.fundingRate(rate),
                                        style = NumericTextStyles.TableValue.copy(fontWeight = FontWeight.Bold),
                                        color = if (rate >= 0) colors.profitBright else colors.lossBright,
                                    )
                                    Text(
                                        text = Formatters.price(quote?.markPrice ?: 0.0),
                                        style = NumericTextStyles.MicroValue,
                                        color = colors.textMuted,
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = colors.blueBright,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegConfigCard(
    legLabel: String,
    exchange: Exchange,
    side: PositionSide,
    leverage: Int,
    leverageOptions: List<Int>,
    quote: FundingRateQuote?,
    marginRequiredUsd: Double,
    equalQtyDisplay: String,
    onPickExchange: () -> Unit,
    onSelectSide: (PositionSide) -> Unit,
    onSelectLeverage: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TradingTheme.colors
    val rate = quote?.rate8hPercent ?: 0.0

    TradingCard(
        modifier = modifier,
        borderColor = if (side == PositionSide.LONG) colors.profit.copy(alpha = 0.45f) else colors.loss.copy(alpha = 0.45f),
    ) {
        // Leg Header + Rate
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StatusPill(
                text = "$legLabel · ${exchange.shortCode}",
                accentColor = if (side == PositionSide.LONG) colors.profitBright else colors.lossBright,
                containerColor = if (side == PositionSide.LONG) colors.profitContainer else colors.lossContainer,
            )
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = Formatters.fundingRate(rate),
                    style = NumericTextStyles.TableValue.copy(fontWeight = FontWeight.Bold),
                    color = if (rate >= 0) colors.profitBright else colors.lossBright,
                )
                Text(
                    text = "8h Rate · ${Formatters.apr(rate * 3.0 * 365.0)} APR",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.gold,
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Exchange Selector Button
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable { onPickExchange() }
                .testTag("${legLabel.lowercase().replace(" ", "_")}_exchange_picker"),
            shape = RoundedCornerShape(12.dp),
            color = colors.surfaceElevated,
            border = BorderStroke(1.dp, colors.border),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ExchangeBadge(exchange = exchange, sizeDp = 32)
                    Column {
                        Text(
                            text = exchange.displayName,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Mark ${Formatters.price(quote?.markPrice ?: 0.0)}",
                            style = NumericTextStyles.MicroValue,
                            color = colors.textMuted,
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Choose exchange",
                    tint = colors.textSecondary,
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Independent LONG / SHORT toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PositionSide.entries.forEach { option ->
                val active = side == option
                val accent = if (option == PositionSide.LONG) colors.profit else colors.loss
                val container = if (option == PositionSide.LONG) colors.profitContainer else colors.lossContainer
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .clickable { onSelectSide(option) }
                        .testTag("${legLabel.lowercase().replace(" ", "_")}_${option.name.lowercase()}_btn"),
                    shape = RoundedCornerShape(11.dp),
                    color = if (active) accent else container.copy(alpha = 0.35f),
                    border = BorderStroke(1.dp, if (active) accent else accent.copy(alpha = 0.35f)),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (active) Color(0xFF06101B) else accent,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Independent Leverage Selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Leverage",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
            )
            Text(
                text = "${leverage}x  ·  Margin ${Formatters.usd(marginRequiredUsd)}",
                style = NumericTextStyles.MicroValue,
                color = colors.blueBright,
            )
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            leverageOptions.forEach { lev ->
                val selected = lev == leverage
                Surface(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectLeverage(lev) }
                        .testTag("${legLabel.lowercase().replace(" ", "_")}_lev_${lev}x"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) colors.blueContainer else colors.surfaceDeep,
                    border = BorderStroke(1.dp, if (selected) colors.blue else colors.borderSubtle),
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 13.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "${lev}x",
                            style = NumericTextStyles.MicroValue.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) colors.blueBright else colors.textSecondary,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Locked Qty",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textMuted,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Quantity synchronized",
                    tint = colors.gold,
                    modifier = Modifier.size(12.dp),
                )
                Text(
                    text = equalQtyDisplay,
                    style = NumericTextStyles.MicroValue,
                    color = colors.goldBright,
                )
            }
        }
    }
}

@Composable
private fun EqualQuantityLockCard(
    symbol: String,
    quantity: Double,
    exchangeA: Exchange,
    exchangeB: Exchange,
    notionalPerLegUsd: Double,
    onQuantityChange: (Double) -> Unit,
) {
    val colors = TradingTheme.colors
    val base = Formatters.baseAsset(symbol)
    val maxQty = when (base) {
        "BTC" -> 2.0
        "ETH" -> 25.0
        "SOL" -> 300.0
        "BNB" -> 80.0
        "AVAX" -> 1200.0
        else -> 25_000.0
    }
    val step = maxQty / 40.0
    var textInput by remember(symbol) {
        mutableStateOf(formatPlainQty(quantity, base))
    }
    LaunchedEffect(quantity) {
        val parsed = textInput.toDoubleOrNull()
        if (parsed == null || kotlin.math.abs(parsed - quantity) > step * 0.05) {
            textInput = formatPlainQty(quantity, base)
        }
    }

    TradingCard(
        borderColor = colors.gold.copy(alpha = 0.4f),
        containerColor = colors.surfaceCard,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Balance,
                    contentDescription = "Equal coin quantity lock",
                    tint = colors.gold,
                    modifier = Modifier.size(18.dp),
                )
                Column {
                    Text(
                        text = "Equal Coin Quantity Lock",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Synced identically on ${exchangeA.shortCode} & ${exchangeB.shortCode}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textMuted,
                    )
                }
            }
            Text(
                text = "${Formatters.usd(notionalPerLegUsd)} / leg",
                style = NumericTextStyles.MicroValue,
                color = colors.goldBright,
            )
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            IconButton(
                onClick = { onQuantityChange((quantity - step).coerceAtLeast(step)) },
                modifier = Modifier
                    .background(colors.surfaceElevated, RoundedCornerShape(10.dp))
                    .testTag("qty_decrease_button"),
            ) {
                Icon(Icons.Default.Remove, contentDescription = "Decrease quantity", tint = colors.textSecondary)
            }
            OutlinedTextField(
                value = textInput,
                onValueChange = { raw ->
                    textInput = raw
                    raw.toDoubleOrNull()?.takeIf { it > 0.0 }?.let { onQuantityChange(it.coerceAtMost(maxQty * 5)) }
                },
                singleLine = true,
                suffix = { Text(base, style = NumericTextStyles.MicroValue, color = colors.gold) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                textStyle = NumericTextStyles.CardValue.copy(color = MaterialTheme.colorScheme.onBackground),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.gold,
                    unfocusedBorderColor = colors.border,
                    focusedContainerColor = colors.surfaceDeep,
                    unfocusedContainerColor = colors.surfaceDeep,
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("equal_qty_input"),
            )
            IconButton(
                onClick = { onQuantityChange((quantity + step).coerceAtMost(maxQty)) },
                modifier = Modifier
                    .background(colors.surfaceElevated, RoundedCornerShape(10.dp))
                    .testTag("qty_increase_button"),
            ) {
                Icon(Icons.Default.Add, contentDescription = "Increase quantity", tint = colors.textSecondary)
            }
        }

        Slider(
            value = quantity.toFloat().coerceIn(0f, maxQty.toFloat()),
            onValueChange = { onQuantityChange(it.toDouble().coerceAtLeast(step)) },
            valueRange = step.toFloat()..maxQty.toFloat(),
            colors = SliderDefaults.colors(
                thumbColor = colors.gold,
                activeTrackColor = colors.gold,
                inactiveTrackColor = colors.surfaceHighestSafe(),
            ),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun com.example.ui.theme.TradingColors.surfaceHighestSafe(): Color = Color(0xFF1C2E47)

@Composable
private fun MiniKpiBox(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    val colors = TradingTheme.colors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = colors.surfaceDeep.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, colors.borderSubtle),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                style = NumericTextStyles.TableValue.copy(fontWeight = FontWeight.Bold),
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun MetricPair(label: String, value: String) {
    val colors = TradingTheme.colors
    Column {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = colors.textMuted)
        Text(text = value, style = NumericTextStyles.TableValue, color = MaterialTheme.colorScheme.onBackground)
    }
}

private fun formatPlainQty(value: Double, base: String): String = when (base) {
    "BTC" -> String.format(Locale.US, "%.4f", value)
    "ETH", "BNB" -> String.format(Locale.US, "%.3f", value)
    "SOL", "AVAX" -> String.format(Locale.US, "%.2f", value)
    else -> String.format(Locale.US, "%.0f", value)
}
