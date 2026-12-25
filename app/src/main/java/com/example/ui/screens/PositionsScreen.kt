package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ExecutionStatus
import com.example.data.model.FundingPaymentRecord
import com.example.data.model.HedgeLeg
import com.example.data.model.OpenHedgePosition
import com.example.data.model.PositionSide
import com.example.ui.FundingUiState
import com.example.ui.PositionsTab
import com.example.ui.components.ExchangeBadge
import com.example.ui.components.StatusPill
import com.example.ui.components.TradingCard
import com.example.ui.theme.NumericTextStyles
import com.example.ui.theme.TradingTheme
import com.example.util.Formatters
import kotlin.math.abs

@Composable
fun PositionsScreen(
    state: FundingUiState,
    onSelectTab: (PositionsTab) -> Unit,
    onRequestClose: (OpenHedgePosition) -> Unit,
    onGoToTrade: () -> Unit,
) {
    val colors = TradingTheme.colors
    val netUnrealized = state.openPositions.sumOf { it.netUnrealizedPnlUsd }
    val totalFundingHistory = state.fundingHistory.sumOf { it.payoutUsd }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.surfaceDeep),
    ) {
        // Segmented Tabs: Open | Funding | Trades
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            shape = RoundedCornerShape(12.dp),
            color = colors.surfaceCard,
            border = BorderStroke(1.dp, colors.border),
        ) {
            Row(modifier = Modifier.padding(4.dp)) {
                PositionsTab.entries.forEach { tab ->
                    val selected = state.positionsTab == tab
                    val countSuffix = when (tab) {
                        PositionsTab.OPEN -> " (${state.openPositions.size})"
                        PositionsTab.FUNDING -> " (${state.fundingHistory.size})"
                        PositionsTab.TRADES -> " (${state.tradeHistory.size})"
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .clickable { onSelectTab(tab) }
                            .testTag("positions_tab_${tab.name.lowercase()}"),
                        shape = RoundedCornerShape(9.dp),
                        color = if (selected) colors.blueContainer else Color.Transparent,
                        border = if (selected) BorderStroke(1.dp, colors.blue.copy(alpha = 0.55f)) else null,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = tab.label + countSuffix,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) colors.blueBright else colors.textSecondary,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when (state.positionsTab) {
                PositionsTab.OPEN -> {
                    item {
                        TradingCard(containerColor = colors.surfaceElevated.copy(alpha = 0.7f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column {
                                    Text("OPEN HEDGE UNREALIZED P&L", style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
                                    Text(
                                        text = Formatters.usd(netUnrealized, showSign = true),
                                        style = NumericTextStyles.HeroValue,
                                        color = if (netUnrealized >= 0) colors.profitBright else colors.lossBright,
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("TOTAL MARGIN", style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
                                    Text(
                                        text = Formatters.usd(state.openPositions.sumOf { it.totalMarginUsd }),
                                        style = NumericTextStyles.CardValue,
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                }
                            }
                        }
                    }

                    if (state.openPositions.isEmpty()) {
                        item {
                            TradingCard {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AccountBalanceWallet,
                                        contentDescription = null,
                                        tint = colors.blueBright,
                                        modifier = Modifier.size(36.dp),
                                    )
                                    Text(
                                        text = "No Active Simulated Hedges",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                    Text(
                                        text = "Open a balanced 2-exchange position from the Trade terminal.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Button(
                                        onClick = onGoToTrade,
                                        colors = ButtonDefaults.buttonColors(containerColor = colors.blue),
                                        modifier = Modifier.height(48.dp),
                                    ) {
                                        Text("Open Hedge Terminal")
                                    }
                                }
                            }
                        }
                    } else {
                        items(state.openPositions, key = { it.id }) { pos ->
                            OpenPositionCard(
                                position = pos,
                                onClose = { onRequestClose(pos) },
                            )
                        }
                    }
                }

                PositionsTab.FUNDING -> {
                    item {
                        TradingCard(borderColor = colors.gold.copy(alpha = 0.4f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top,
                            ) {
                                Column {
                                    Text("SETTLED FUNDING NET (SIM)", style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
                                    Text(
                                        text = Formatters.usd(totalFundingHistory, showSign = true),
                                        style = NumericTextStyles.HeroValue,
                                        color = if (totalFundingHistory >= 0) colors.profitBright else colors.lossBright,
                                    )
                                }
                                StatusPill(
                                    text = "8H INTERVAL",
                                    accentColor = colors.goldBright,
                                    containerColor = colors.goldContainer,
                                )
                            }
                            Spacer(Modifier.height(14.dp))
                            FundingPayoutBarChart(
                                records = state.fundingHistory,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(92.dp),
                            )
                        }
                    }

                    items(state.fundingHistory, key = { it.id }) { rec ->
                        val isCredit = rec.payoutUsd >= 0
                        TradingCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    ExchangeBadge(exchange = rec.exchange, sizeDp = 36)
                                    Column {
                                        Text(
                                            text = "${rec.symbol} · ${rec.exchange.displayName}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onBackground,
                                        )
                                        Text(
                                            text = "${rec.timestampLabel} · ${rec.side.label} ${Formatters.coinQty(rec.coinQuantity, Formatters.baseAsset(rec.symbol))}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.textMuted,
                                        )
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = Formatters.usd(rec.payoutUsd, showSign = true),
                                        style = NumericTextStyles.TableValue.copy(fontWeight = FontWeight.Bold),
                                        color = if (isCredit) colors.profitBright else colors.lossBright,
                                    )
                                    Text(
                                        text = Formatters.fundingRate(rec.rate8hPct),
                                        style = NumericTextStyles.MicroValue,
                                        color = colors.textSecondary,
                                    )
                                }
                            }
                        }
                    }
                }

                PositionsTab.TRADES -> {
                    if (state.tradeHistory.isEmpty()) {
                        item {
                            TradingCard {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(Icons.Default.History, contentDescription = null, tint = colors.textMuted)
                                    Text("No execution records yet.", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                                }
                            }
                        }
                    } else {
                        items(state.tradeHistory, key = { it.id }) { trade ->
                            val (statusColor, statusBg) = when (trade.status) {
                                ExecutionStatus.ATOMIC_FILLED -> colors.profitBright to colors.profitContainer
                                ExecutionStatus.SIMULATED_CLOSED -> colors.blueBright to colors.blueContainer
                                ExecutionStatus.SAFEGUARD_BLOCKED -> colors.lossBright to colors.lossContainer
                            }
                            TradingCard(
                                borderColor = if (trade.status == ExecutionStatus.SAFEGUARD_BLOCKED) colors.loss.copy(alpha = 0.45f) else colors.border,
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column {
                                        Text(
                                            text = "${trade.action} · ${trade.symbol}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onBackground,
                                        )
                                        Text(
                                            text = trade.timestampLabel,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.textMuted,
                                        )
                                    }
                                    StatusPill(
                                        text = trade.status.label,
                                        accentColor = statusColor,
                                        containerColor = statusBg,
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "${trade.legADesc}   ↔   ${trade.legBDesc}",
                                    style = NumericTextStyles.MicroValue,
                                    color = colors.textSecondary,
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "Qty ${Formatters.coinQty(trade.coinQuantity, Formatters.baseAsset(trade.symbol))}",
                                        style = NumericTextStyles.MicroValue,
                                        color = colors.goldBright,
                                    )
                                    Text(
                                        text = "Slip ${trade.slippagePct}% · Fee ${Formatters.usd(trade.feesUsd)}",
                                        style = NumericTextStyles.MicroValue,
                                        color = colors.textMuted,
                                    )
                                    if (trade.status == ExecutionStatus.SIMULATED_CLOSED) {
                                        Text(
                                            text = "P&L ${Formatters.usd(trade.realizedPnlUsd, showSign = true)}",
                                            style = NumericTextStyles.MicroValue.copy(fontWeight = FontWeight.Bold),
                                            color = if (trade.realizedPnlUsd >= 0) colors.profitBright else colors.lossBright,
                                        )
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = trade.note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OpenPositionCard(
    position: OpenHedgePosition,
    onClose: () -> Unit,
) {
    val colors = TradingTheme.colors
    val base = Formatters.baseAsset(position.symbol)
    val netPnl = position.netTotalPnlUsd
    val pnlColor = if (netPnl >= 0) colors.profitBright else colors.lossBright

    TradingCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = position.symbol,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = colors.gold, modifier = Modifier.size(12.dp))
                    Text(
                        text = "${Formatters.coinQty(position.equalCoinQuantity, base)} each leg",
                        style = NumericTextStyles.MicroValue,
                        color = colors.goldBright,
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = Formatters.usd(netPnl, showSign = true),
                    style = NumericTextStyles.CardValue.copy(fontWeight = FontWeight.Bold),
                    color = pnlColor,
                )
                Text(
                    text = "APR ${Formatters.apr(position.estimatedAprPct)}",
                    style = NumericTextStyles.MicroValue,
                    color = colors.gold,
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PositionLegTile(leg = position.legA, modifier = Modifier.weight(1f))
            PositionLegTile(leg = position.legB, modifier = Modifier.weight(1f))
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "Funding Earned: ${Formatters.usd(position.fundingCollectedUsd, showSign = true)}",
                    style = NumericTextStyles.MicroValue,
                    color = colors.profitBright,
                )
                Text(
                    text = "${position.openedAtLabel} · ${position.safeguardStatus}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted,
                )
            }
            Button(
                onClick = onClose,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.lossContainer,
                    contentColor = colors.lossBright,
                ),
                border = BorderStroke(1.dp, colors.loss.copy(alpha = 0.55f)),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("close_position_${position.id}"),
            ) {
                Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                Text(
                    text = " CLOSE",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                )
            }
        }
    }
}

@Composable
private fun PositionLegTile(
    leg: HedgeLeg,
    modifier: Modifier = Modifier,
) {
    val colors = TradingTheme.colors
    val isLong = leg.side == PositionSide.LONG
    val sideColor = if (isLong) colors.profitBright else colors.lossBright
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = colors.surfaceElevated,
        border = BorderStroke(1.dp, sideColor.copy(alpha = 0.3f)),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = leg.exchange.displayName,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                )
                Text(
                    text = "${leg.side.label} ${leg.leverage}x",
                    style = MaterialTheme.typography.labelSmall,
                    color = sideColor,
                )
            }
            Text(
                text = "Entry ${Formatters.price(leg.entryPrice)}",
                style = NumericTextStyles.MicroValue,
                color = colors.textMuted,
            )
            Text(
                text = "Mark ${Formatters.price(leg.markPrice)}",
                style = NumericTextStyles.MicroValue,
                color = colors.textSecondary,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = Formatters.usd(leg.unrealizedPnlUsd, showSign = true),
                    style = NumericTextStyles.MicroValue.copy(fontWeight = FontWeight.Bold),
                    color = if (leg.unrealizedPnlUsd >= 0) colors.profitBright else colors.lossBright,
                )
                Text(
                    text = Formatters.fundingRate(leg.fundingRate8hPct),
                    style = NumericTextStyles.MicroValue,
                    color = colors.goldBright,
                )
            }
        }
    }
}

@Composable
private fun FundingPayoutBarChart(
    records: List<FundingPaymentRecord>,
    modifier: Modifier = Modifier,
) {
    val colors = TradingTheme.colors
    Canvas(modifier = modifier) {
        if (records.isEmpty()) return@Canvas
        val ordered = records.reversed()
        val maxAbs = ordered.maxOf { abs(it.payoutUsd) }.coerceAtLeast(1.0)
        val midY = size.height * 0.55f
        val barWidth = (size.width / ordered.size) * 0.6f
        val gap = (size.width / ordered.size) * 0.4f

        drawLine(
            color = colors.border,
            start = Offset(0f, midY),
            end = Offset(size.width, midY),
            strokeWidth = 1.5f,
        )

        ordered.forEachIndexed { i, rec ->
            val left = i * (barWidth + gap) + gap / 2f
            val ratio = (abs(rec.payoutUsd) / maxAbs).toFloat()
            val barH = (ratio * (size.height * 0.42f)).coerceAtLeast(4f)
            val top = if (rec.payoutUsd >= 0) midY - barH else midY
            val barColor = if (rec.payoutUsd >= 0) colors.profit else colors.loss
            drawRoundRect(
                color = barColor,
                topLeft = Offset(left, top),
                size = Size(barWidth, barH),
                cornerRadius = CornerRadius(6f, 6f),
            )
        }
    }
}
