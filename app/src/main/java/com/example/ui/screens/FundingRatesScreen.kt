package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import com.example.data.model.SpreadOpportunity
import com.example.ui.FundingUiState
import com.example.ui.components.ExchangeBadge
import com.example.ui.components.SparklineChart
import com.example.ui.components.StatusPill
import com.example.ui.components.TradingCard
import com.example.ui.theme.NumericTextStyles
import com.example.ui.theme.TradingTheme
import com.example.util.Formatters

@Composable
fun FundingRatesScreen(
    state: FundingUiState,
    onRefresh: () -> Unit,
    onLoadOpportunity: (SpreadOpportunity) -> Unit,
) {
    val colors = TradingTheme.colors
    var selectedSymbol by remember { mutableStateOf("BTC/USDT") }
    var sortByHighestRate by remember { mutableStateOf(true) }

    val filteredQuotes = remember(state.fundingQuotes, selectedSymbol, sortByHighestRate) {
        val list = state.fundingQuotes.filter { it.symbol == selectedSymbol }
        if (sortByHighestRate) list.sortedByDescending { it.rate8hPercent } else list.sortedBy { it.exchange.displayName }
    }
    val bestForSymbol = state.bestOpportunities.find { it.symbol == selectedSymbol }
        ?: state.bestOpportunities.firstOrNull()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.surfaceDeep),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Header Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Live Funding Matrix (Sim)",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "8 supported exchanges · updates every 4s (sample data)",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textMuted,
                    )
                }
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier
                        .background(colors.surfaceElevated, RoundedCornerShape(12.dp))
                        .testTag("refresh_rates_button"),
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh simulated rates",
                        tint = colors.blueBright,
                    )
                }
            }
        }

        // Best Spread Highlight Banner
        if (bestForSymbol != null) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.large)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(colors.goldContainer, colors.surfaceCard, colors.profitContainer),
                            ),
                        ),
                ) {
                    Surface(
                        color = Color.Transparent,
                        shape = MaterialTheme.shapes.large,
                        border = BorderStroke(1.dp, colors.gold.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(Icons.Default.Bolt, contentDescription = null, tint = colors.gold, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "BEST ${bestForSymbol.symbol} SPREAD",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.goldBright,
                                    )
                                }
                                StatusPill(
                                    text = "${Formatters.apr(bestForSymbol.annualizedAprPct)} APR",
                                    accentColor = colors.goldBright,
                                    containerColor = colors.goldContainer,
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text(
                                        text = "LONG ${bestForSymbol.longExchange.displayName}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.profitBright,
                                    )
                                    Text(
                                        text = Formatters.fundingRate(bestForSymbol.longRate8hPct),
                                        style = NumericTextStyles.TableValue,
                                        color = colors.textSecondary,
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = colors.gold,
                                )
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "SHORT ${bestForSymbol.shortExchange.displayName}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.lossBright,
                                    )
                                    Text(
                                        text = Formatters.fundingRate(bestForSymbol.shortRate8hPct),
                                        style = NumericTextStyles.TableValue,
                                        color = colors.textSecondary,
                                    )
                                }
                            }

                            Button(
                                onClick = { onLoadOpportunity(bestForSymbol) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.gold,
                                    contentColor = Color(0xFF06101B),
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("load_best_spread_button"),
                            ) {
                                Text(
                                    text = "Load Pair into Trading Terminal",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Pair Filter Chips + Sort Switch
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.supportedSymbols) { sym ->
                        val active = sym == selectedSymbol
                        Surface(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedSymbol = sym },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) colors.blueContainer else colors.surfaceCard,
                            border = BorderStroke(1.dp, if (active) colors.blue else colors.border),
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = sym.substringBefore("/"),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) colors.blueBright else colors.textSecondary,
                                )
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(true to "Highest Rate", false to "Exchange A–Z").forEach { (isRate, label) ->
                        val active = sortByHighestRate == isRate
                        Surface(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { sortByHighestRate = isRate },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) colors.surfaceElevated else Color.Transparent,
                            border = BorderStroke(1.dp, if (active) colors.blue.copy(alpha = 0.6f) else colors.borderSubtle),
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) colors.blueBright else colors.textMuted,
                                )
                            }
                        }
                    }
                }
            }
        }

        // All 8 Exchange Rate Cards
        items(filteredQuotes, key = { "${it.symbol}_${it.exchange.name}" }) { quote ->
            val rateColor = if (quote.rate8hPercent >= 0) colors.profitBright else colors.lossBright
            TradingCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1.1f),
                    ) {
                        ExchangeBadge(exchange = quote.exchange, sizeDp = 38)
                        Column {
                            Text(
                                text = quote.exchange.displayName,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = "OI ${Formatters.usdCompact(quote.openInterestUsd)} · ${quote.exchange.avgLatencyMs}ms",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textMuted,
                            )
                        }
                    }

                    SparklineChart(
                        values = quote.sparkline,
                        lineColor = rateColor,
                        modifier = Modifier
                            .width(68.dp)
                            .height(30.dp),
                    )

                    Spacer(Modifier.width(10.dp))

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = Formatters.fundingRate(quote.rate8hPercent),
                            style = NumericTextStyles.TableValue.copy(fontWeight = FontWeight.Bold),
                            color = rateColor,
                        )
                        Text(
                            text = "${Formatters.apr(quote.annualizedAprPercent)} APR",
                            style = NumericTextStyles.MicroValue,
                            color = colors.goldBright,
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Mark ${Formatters.price(quote.markPrice)}",
                        style = NumericTextStyles.MicroValue,
                        color = colors.textSecondary,
                    )
                    Text(
                        text = "Index ${Formatters.price(quote.indexPrice)}",
                        style = NumericTextStyles.MicroValue,
                        color = colors.textMuted,
                    )
                    Text(
                        text = quote.exchange.gatewayStatus.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.blueBright,
                    )
                }
            }
        }

        // Cross-Pair Spread Scanner Section
        item {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Cross-Market Spread Opportunities",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        items(state.bestOpportunities, key = { "opp_${it.symbol}" }) { opp ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onLoadOpportunity(opp) },
                shape = RoundedCornerShape(14.dp),
                color = colors.surfaceCard,
                border = BorderStroke(1.dp, colors.border),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = opp.symbol,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "L ${opp.longExchange.shortCode}  ·  S ${opp.shortExchange.shortCode}",
                            style = NumericTextStyles.MicroValue,
                            color = colors.textSecondary,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = Formatters.fundingRate(opp.netYield8hPct),
                            style = NumericTextStyles.TableValue.copy(fontWeight = FontWeight.Bold),
                            color = colors.profitBright,
                        )
                        Text(
                            text = "${Formatters.apr(opp.annualizedAprPct)} APR",
                            style = NumericTextStyles.MicroValue,
                            color = colors.goldBright,
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}
