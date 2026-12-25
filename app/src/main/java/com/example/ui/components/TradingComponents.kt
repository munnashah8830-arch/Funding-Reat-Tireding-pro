package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.Exchange
import com.example.data.model.ExecutionPreflightResult
import com.example.data.model.OpenHedgePosition
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.ui.theme.NumericTextStyles
import com.example.ui.theme.TradingTheme
import com.example.util.Formatters

@Composable
fun TradingCard(
    modifier: Modifier = Modifier,
    borderColor: Color = TradingTheme.colors.border,
    containerColor: Color = TradingTheme.colors.surfaceCard,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content,
        )
    }
}

@Composable
fun StatusPill(
    text: String,
    accentColor: Color,
    containerColor: Color,
    modifier: Modifier = Modifier,
    leadingDot: Boolean = false,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = containerColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (leadingDot) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(accentColor),
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun ExchangeBadge(
    exchange: Exchange,
    modifier: Modifier = Modifier,
    sizeDp: Int = 34,
) {
    Surface(
        modifier = modifier.size(sizeDp.dp),
        shape = RoundedCornerShape(10.dp),
        color = exchange.brandColor.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, exchange.brandColor.copy(alpha = 0.45f)),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = exchange.shortCode,
                style = NumericTextStyles.MicroValue.copy(fontWeight = FontWeight.Bold),
                color = exchange.brandColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun AppTopHeader(
    user: UserProfile,
    nextFundingSeconds: Long,
    screenTitle: String,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TradingTheme.colors
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.app_icon_fg) else null

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = colors.surfaceDeep.copy(alpha = 0.96f),
        border = BorderStroke(0.5.dp, colors.borderSubtle),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
            ) {
                AsyncImage(
                    model = R.drawable.app_icon_fg,
                    contentDescription = "Funding Rate Trader logo",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(9.dp)),
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = screenTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        StatusPill(
                            text = "SIMULATED",
                            accentColor = colors.goldBright,
                            containerColor = colors.goldContainer,
                            leadingDot = true,
                        )
                        if (user.role == UserRole.ADMIN) {
                            StatusPill(
                                text = "ADMIN",
                                accentColor = colors.blueBright,
                                containerColor = colors.blueContainer,
                            )
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.surfaceElevated,
                    border = BorderStroke(1.dp, colors.border),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "Next funding countdown",
                            tint = colors.gold,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = Formatters.countdown(nextFundingSeconds),
                            style = NumericTextStyles.MicroValue,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
                IconButton(
                    onClick = onSignOut,
                    modifier = Modifier.testTag("sign_out_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Sign out",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun FloatingStatusBanner(
    message: String?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TradingTheme.colors
    AnimatedVisibility(visible = message != null, modifier = modifier) {
        if (message != null) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(12.dp),
                color = colors.blueContainer,
                border = BorderStroke(1.dp, colors.blue.copy(alpha = 0.55f)),
            ) {
                Row(
                    modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Dismiss notification",
                            tint = colors.blueBright,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SparklineChart(
    values: List<Double>,
    lineColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        if (values.size < 2) return@Canvas
        val minVal = values.minOrNull() ?: 0.0
        val maxVal = values.maxOrNull() ?: 1.0
        val range = (maxVal - minVal).takeIf { it > 1e-6 } ?: 1.0
        val stepX = size.width / (values.size - 1)
        val verticalPad = size.height * 0.14f
        val drawHeight = (size.height - verticalPad * 2).coerceAtLeast(1f)

        val linePath = Path()
        val fillPath = Path()

        values.forEachIndexed { index, value ->
            val x = index * stepX
            val normalized = ((value - minVal) / range).toFloat()
            val y = verticalPad + (1f - normalized) * drawHeight
            if (index == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, size.height)
                fillPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }
        fillPath.lineTo(size.width, size.height)
        fillPath.close()

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(lineColor.copy(alpha = 0.28f), Color.Transparent),
            ),
        )
        drawPath(
            path = linePath,
            color = lineColor,
            style = Stroke(width = 2.2f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        val lastY = verticalPad + (1f - ((values.last() - minVal) / range).toFloat()) * drawHeight
        drawCircle(
            color = lineColor,
            radius = 3.5f,
            center = Offset(size.width, lastY),
        )
    }
}

@Composable
fun AtomicPreflightDialog(
    preflight: ExecutionPreflightResult,
    symbol: String,
    coinQuantity: Double,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = TradingTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceCard,
        titleContentColor = MaterialTheme.colorScheme.onBackground,
        textContentColor = colors.textSecondary,
        icon = {
            Icon(
                imageVector = Icons.Default.Shield,
                contentDescription = "Partial execution safeguards",
                tint = if (preflight.allowed) colors.profit else colors.loss,
                modifier = Modifier.size(30.dp),
            )
        },
        title = {
            Text(
                text = if (preflight.allowed) "Atomic Dual-Leg Check" else "Safeguard Blocked Order",
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Dry-run simulation for ${Formatters.coinQty(coinQuantity, Formatters.baseAsset(symbol))} on each leg. No real exchange orders will be submitted.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
                Spacer(Modifier.height(2.dp))
                preflight.checks.forEach { check ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = if (check.passed) Icons.Default.CheckCircle else Icons.Default.ErrorOutline,
                            contentDescription = null,
                            tint = if (check.passed) colors.profit else colors.loss,
                            modifier = Modifier.size(16.dp).padding(top = 2.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = check.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = check.detail,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textMuted,
                            )
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.goldContainer,
                    border = BorderStroke(1.dp, colors.gold.copy(alpha = 0.4f)),
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = colors.gold,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Simulated execution only. Backend key vault & withdrawals stay locked.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.goldBright,
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (preflight.allowed) colors.profit else colors.loss,
                    contentColor = Color(0xFF06101B),
                ),
                modifier = Modifier.testTag("confirm_simulated_open_button"),
            ) {
                Text(if (preflight.allowed) "Simulate OPEN" else "Log Blocked Event")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                border = BorderStroke(1.dp, colors.border),
            ) {
                Text("Cancel", color = colors.textSecondary)
            }
        },
    )
}

@Composable
fun CloseHedgeDialog(
    position: OpenHedgePosition,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = TradingTheme.colors
    val netPnl = position.netTotalPnlUsd
    val pnlColor = if (netPnl >= 0.0) colors.profit else colors.loss
    val base = Formatters.baseAsset(position.symbol)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceCard,
        title = {
            Text(
                text = "Close ${position.symbol} Hedge",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Simulates atomic closing of equal quantity (${Formatters.coinQty(position.equalCoinQuantity, base)}) across both exchanges simultaneously.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = colors.surfaceElevated,
                    border = BorderStroke(1.dp, colors.border),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("Leg A", style = MaterialTheme.typography.bodySmall, color = colors.textMuted)
                            Text(
                                "${position.legA.exchange.displayName} ${position.legA.side.label}",
                                style = NumericTextStyles.MicroValue,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("Leg B", style = MaterialTheme.typography.bodySmall, color = colors.textMuted)
                            Text(
                                "${position.legB.exchange.displayName} ${position.legB.side.label}",
                                style = NumericTextStyles.MicroValue,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("Est. Net P&L (Sim)", style = MaterialTheme.typography.labelLarge, color = colors.textSecondary)
                            Text(
                                Formatters.usd(netPnl, showSign = true),
                                style = NumericTextStyles.CardValue,
                                color = pnlColor,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.loss,
                    contentColor = Color.White,
                ),
                modifier = Modifier.testTag("confirm_close_hedge_button"),
            ) {
                Text("Simulate CLOSE")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                border = BorderStroke(1.dp, colors.border),
            ) {
                Text("Keep Open", color = colors.textSecondary)
            }
        },
    )
}
