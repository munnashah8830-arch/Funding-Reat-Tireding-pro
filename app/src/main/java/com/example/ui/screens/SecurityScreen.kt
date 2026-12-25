package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.FundingUiState
import com.example.ui.components.ExchangeBadge
import com.example.ui.components.StatusPill
import com.example.ui.components.TradingCard
import com.example.ui.theme.NumericTextStyles
import com.example.ui.theme.TradingTheme
import java.util.Locale

@Composable
fun SecurityScreen(
    state: FundingUiState,
    onUpdateSlippage: (Double) -> Unit,
    onUpdateTimeoutMs: (Int) -> Unit,
    onToggleAutoUnwind: (Boolean) -> Unit,
) {
    val colors = TradingTheme.colors
    val user = state.session?.user
    val vaultPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_security_vault) else null

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.surfaceDeep),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Security Vault Visual Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 7.5f)
                    .clip(MaterialTheme.shapes.large),
            ) {
                AsyncImage(
                    model = R.drawable.img_security_vault,
                    contentDescription = "Encrypted backend vault architecture illustration",
                    placeholder = vaultPreview,
                    error = vaultPreview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    colors.surfaceDeep.copy(alpha = 0.94f),
                                    colors.surfaceDeep.copy(alpha = 0.65f),
                                    colors.surfaceDeep.copy(alpha = 0.2f),
                                ),
                            ),
                        ),
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    StatusPill(
                        text = "ZERO-SECRET CLIENT",
                        accentColor = colors.profitBright,
                        containerColor = colors.profitContainer,
                        leadingDot = true,
                    )
                    Text(
                        text = "Security & API Vault",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Exchange keys stay encrypted on backend.\nWithdrawals permanently disabled.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                    )
                }
            }
        }

        // User Profile & Server-Side Role Status
        if (user != null) {
            item {
                TradingCard(borderColor = colors.blue.copy(alpha = 0.4f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = "Verified account",
                                tint = colors.blueBright,
                                modifier = Modifier.size(28.dp),
                            )
                            Column {
                                Text(
                                    text = user.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                                Text(
                                    text = user.email,
                                    style = NumericTextStyles.MicroValue,
                                    color = colors.textSecondary,
                                )
                            }
                        }
                        StatusPill(
                            text = state.authProviderMode.label,
                            accentColor = colors.goldBright,
                            containerColor = colors.goldContainer,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = colors.surfaceElevated,
                        border = BorderStroke(1.dp, colors.borderSubtle),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Assigned Role (Server-Side Only)",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                            )
                            Text(
                                text = user.role.badgeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.blueBright,
                            )
                        }
                    }
                }
            }
        }

        // Partial Order Execution Safeguards
        item {
            TradingCard(borderColor = colors.gold.copy(alpha = 0.4f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Default.Shield, contentDescription = null, tint = colors.gold)
                    Text(
                        text = "Partial Execution Safeguards",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                Spacer(Modifier.height(12.dp))

                // Slippage Ceiling
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Max Slippage Cap", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                    Text(
                        "${String.format(Locale.US, "%.2f", state.safeguards.maxSlippagePct)}%",
                        style = NumericTextStyles.TableValue,
                        color = colors.goldBright,
                    )
                }
                Slider(
                    value = state.safeguards.maxSlippagePct.toFloat(),
                    onValueChange = { onUpdateSlippage(it.toDouble()) },
                    valueRange = 0.05f..1.0f,
                    colors = SliderDefaults.colors(thumbColor = colors.gold, activeTrackColor = colors.gold),
                )

                // Leg Fill Timeout
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Max Leg Fill Timeout", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                    Text(
                        "${state.safeguards.maxLegTimeoutMs} ms",
                        style = NumericTextStyles.TableValue,
                        color = colors.blueBright,
                    )
                }
                Slider(
                    value = state.safeguards.maxLegTimeoutMs.toFloat(),
                    onValueChange = { onUpdateTimeoutMs(it.toInt()) },
                    valueRange = 150f..2000f,
                    colors = SliderDefaults.colors(thumbColor = colors.blue, activeTrackColor = colors.blue),
                )

                // Auto-Unwind Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Auto-Unwind on Partial Fill",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "Immediately cancel or market-exit Leg A if Leg B fails to match equal quantity.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textMuted,
                        )
                    }
                    Switch(
                        checked = state.safeguards.autoUnwindOnPartialFill,
                        onCheckedChange = onToggleAutoUnwind,
                        colors = SwitchDefaults.colors(checkedThumbColor = colors.profit, checkedTrackColor = colors.profitContainer),
                        modifier = Modifier.testTag("auto_unwind_switch"),
                    )
                }

                Spacer(Modifier.height(6.dp))

                // Hard-locked dry run simulation toggle
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = colors.goldContainer.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, colors.gold.copy(alpha = 0.45f)),
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = colors.gold, modifier = Modifier.size(16.dp))
                            Column {
                                Text("Dry-Run Lock (Real Trading Disabled)", style = MaterialTheme.typography.labelLarge, color = colors.goldBright)
                                Text("Prototype mode cannot submit live exchange orders.", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                            }
                        }
                        StatusPill(text = "LOCKED ON", accentColor = colors.goldBright, containerColor = colors.surfaceDeep)
                    }
                }
            }
        }

        // Encrypted Backend Exchange Credential Slots (Never stores keys in client)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Backend Encrypted Exchange Vault (Spec)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "No raw API secrets are ever entered or persisted in this app. Withdrawals are hard-disabled at the backend policy layer.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted,
                )
            }
        }

        items(state.vaultStatuses, key = { it.exchange.name }) { status ->
            TradingCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        ExchangeBadge(exchange = status.exchange, sizeDp = 36)
                        Column {
                            Text(
                                text = status.exchange.displayName,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(Icons.Default.Key, contentDescription = null, tint = colors.textMuted, modifier = Modifier.size(12.dp))
                                Text(
                                    text = status.keyFingerprint ?: "Not linked in backend vault",
                                    style = NumericTextStyles.MicroValue,
                                    color = if (status.vaultConnected) colors.blueBright else colors.textMuted,
                                )
                            }
                        }
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        StatusPill(
                            text = if (status.vaultConnected) "ENCRYPTED (SIM)" else "UNLINKED",
                            accentColor = if (status.vaultConnected) colors.profitBright else colors.textMuted,
                            containerColor = if (status.vaultConnected) colors.profitContainer else colors.surfaceElevated,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Default.Security, contentDescription = null, tint = colors.gold, modifier = Modifier.size(12.dp))
                            Text(
                                text = "Withdrawals: OFF",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.goldBright,
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}
