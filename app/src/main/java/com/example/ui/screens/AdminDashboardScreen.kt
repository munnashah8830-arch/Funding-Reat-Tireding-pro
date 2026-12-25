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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AccountStatus
import com.example.data.model.Exchange
import com.example.data.model.ExecutionStatus
import com.example.data.model.GatewayStatus
import com.example.data.model.UserRole
import com.example.ui.FundingUiState
import com.example.ui.components.ExchangeBadge
import com.example.ui.components.StatusPill
import com.example.ui.components.TradingCard
import com.example.ui.theme.NumericTextStyles
import com.example.ui.theme.TradingTheme
import com.example.util.Formatters

@Composable
fun AdminDashboardScreen(
    state: FundingUiState,
    onToggleSuspend: (String) -> Unit,
    onToggleDryRun: (String) -> Unit,
) {
    val colors = TradingTheme.colors
    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf<AccountStatus?>(null) }

    val filteredUsers = remember(state.adminUsers, searchQuery, statusFilter) {
        state.adminUsers.filter { user ->
            val matchesQuery = searchQuery.isBlank() ||
                user.name.contains(searchQuery, ignoreCase = true) ||
                user.email.contains(searchQuery, ignoreCase = true)
            val matchesStatus = statusFilter == null || user.status == statusFilter
            matchesQuery && matchesStatus
        }
    }

    val totalVolume = state.adminUsers.sumOf { it.simulatedVolumeUsd }
    val activeHedges = state.adminUsers.sumOf { it.openPositions }
    val blockedOrders = state.tradeHistory.count { it.status == ExecutionStatus.SAFEGUARD_BLOCKED }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.surfaceDeep),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Header Notice
        item {
            TradingCard(
                borderColor = colors.gold.copy(alpha = 0.5f),
                containerColor = colors.goldContainer.copy(alpha = 0.4f),
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = "Admin dashboard",
                        tint = colors.gold,
                        modifier = Modifier.size(26.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Admin Console · Server-Gated Role",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.goldBright,
                        )
                        Text(
                            text = "Admin roles are verified server-side via JWT app_metadata claims. Actions below simulate backend moderation policies.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                    }
                }
            }
        }

        // Platform KPIs
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AdminKpiTile("Users", "${state.adminUsers.size}", colors.blueBright, Modifier.weight(1f))
                AdminKpiTile("Open Hedges", "$activeHedges", colors.profitBright, Modifier.weight(1f))
                AdminKpiTile("Sim Volume", Formatters.usdCompact(totalVolume), colors.goldBright, Modifier.weight(1f))
                AdminKpiTile("Blocked", "$blockedOrders", colors.lossBright, Modifier.weight(1f))
            }
        }

        // Search & Filter Controls
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search users by name or email...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = colors.textMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.blue,
                        unfocusedBorderColor = colors.border,
                        focusedContainerColor = colors.surfaceCard,
                        unfocusedContainerColor = colors.surfaceCard,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_user_search"),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        null to "All",
                        AccountStatus.ACTIVE to "Active",
                        AccountStatus.SUSPENDED to "Suspended",
                        AccountStatus.KYC_PENDING to "KYC",
                    ).forEach { (status, label) ->
                        val selected = statusFilter == status
                        Surface(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { statusFilter = status },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) colors.blueContainer else colors.surfaceCard,
                            border = BorderStroke(1.dp, if (selected) colors.blue else colors.borderSubtle),
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) colors.blueBright else colors.textSecondary,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Managed User Cards
        items(filteredUsers, key = { it.id }) { user ->
            val (statusAccent, statusBg) = when (user.status) {
                AccountStatus.ACTIVE -> colors.profitBright to colors.profitContainer
                AccountStatus.SUSPENDED -> colors.lossBright to colors.lossContainer
                AccountStatus.KYC_PENDING -> colors.goldBright to colors.goldContainer
            }
            TradingCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = user.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            if (user.role == UserRole.ADMIN) {
                                StatusPill(text = "ADMIN", accentColor = colors.goldBright, containerColor = colors.goldContainer)
                            }
                        }
                        Text(
                            text = user.email,
                            style = NumericTextStyles.MicroValue,
                            color = colors.textMuted,
                        )
                    }
                    StatusPill(text = user.status.label, accentColor = statusAccent, containerColor = statusBg)
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "${user.exchangeA.shortCode} ↔ ${user.exchangeB.shortCode}",
                        style = NumericTextStyles.MicroValue,
                        color = colors.blueBright,
                    )
                    Text(
                        text = "Vol ${Formatters.usdCompact(user.simulatedVolumeUsd)}",
                        style = NumericTextStyles.MicroValue,
                        color = colors.textSecondary,
                    )
                    Text(
                        text = "P&L ${Formatters.usd(user.netPnlUsd, showSign = true)}",
                        style = NumericTextStyles.MicroValue.copy(fontWeight = FontWeight.Bold),
                        color = if (user.netPnlUsd >= 0) colors.profitBright else colors.lossBright,
                    )
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = { onToggleDryRun(user.id) },
                        border = BorderStroke(1.dp, if (user.dryRunEnforced) colors.gold.copy(alpha = 0.5f) else colors.border),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = colors.gold, modifier = Modifier.size(15.dp))
                        Text(
                            text = if (user.dryRunEnforced) " Dry-Run ON" else " Dry-Run OFF",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.goldBright,
                        )
                    }

                    if (user.role != UserRole.ADMIN) {
                        val isSuspended = user.status == AccountStatus.SUSPENDED
                        Button(
                            onClick = { onToggleSuspend(user.id) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSuspended) colors.profit else colors.lossContainer,
                                contentColor = if (isSuspended) Color(0xFF06101B) else colors.lossBright,
                            ),
                            border = if (isSuspended) null else BorderStroke(1.dp, colors.loss.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("admin_toggle_suspend_${user.id}"),
                        ) {
                            Icon(
                                imageVector = if (isSuspended) Icons.Default.CheckCircle else Icons.Default.Block,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = if (isSuspended) " Activate" else " Suspend",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                    }
                }
            }
        }

        // Exchange Gateway Health Monitor
        item {
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Exchange Gateway Health (Simulated)",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        items(Exchange.entries.chunked(2)) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                pair.forEach { ex ->
                    val statusColor = when (ex.gatewayStatus) {
                        GatewayStatus.ONLINE_SIM -> colors.profitBright
                        GatewayStatus.DEGRADED_SIM -> colors.goldBright
                        GatewayStatus.PAUSED_SIM -> colors.lossBright
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        color = colors.surfaceCard,
                        border = BorderStroke(1.dp, colors.border),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ExchangeBadge(exchange = ex, sizeDp = 32)
                            Column {
                                Text(
                                    text = ex.displayName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                )
                                Text(
                                    text = "${ex.avgLatencyMs}ms · ${ex.gatewayStatus.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = statusColor,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun AdminKpiTile(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    val colors = TradingTheme.colors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = colors.surfaceCard,
        border = BorderStroke(1.dp, colors.border),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = colors.textMuted,
                maxLines = 1,
            )
            Text(
                text = value,
                style = NumericTextStyles.TableValue.copy(fontWeight = FontWeight.Bold),
                color = valueColor,
                maxLines = 1,
            )
        }
    }
}
