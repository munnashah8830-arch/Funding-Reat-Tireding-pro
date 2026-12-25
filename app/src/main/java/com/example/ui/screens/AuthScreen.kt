package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.auth.DemoCredentialHint
import com.example.data.model.AuthProviderMode
import com.example.data.model.UserRole
import com.example.ui.components.StatusPill
import com.example.ui.components.TradingCard
import com.example.ui.theme.NumericTextStyles
import com.example.ui.theme.TradingTheme

@Composable
fun AuthScreen(
    providerMode: AuthProviderMode,
    demoCredentials: List<DemoCredentialHint>,
    isLoading: Boolean,
    errorMessage: String?,
    onSignIn: (email: String, password: String) -> Unit,
    onRegister: (displayName: String, email: String, password: String) -> Unit,
    onClearError: () -> Unit,
) {
    val colors = TradingTheme.colors
    var isRegisterMode by remember { mutableStateOf(false) }
    var displayName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("trader@fundingtrader.demo") }
    var password by remember { mutableStateOf("TraderDemo#2026") }
    var passwordVisible by remember { mutableStateOf(false) }

    val heroPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_trading_hero) else null
    val iconPreview = if (LocalInspectionMode.current) painterResource(R.drawable.app_icon_fg) else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.surfaceDeep)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 540.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            // Hero Header Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 8.5f),
            ) {
                AsyncImage(
                    model = R.drawable.img_trading_hero,
                    contentDescription = "Funding Rate Trader abstract trading banner",
                    placeholder = heroPreview,
                    error = heroPreview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    colors.surfaceDeep.copy(alpha = 0.25f),
                                    colors.surfaceDeep.copy(alpha = 0.78f),
                                    colors.surfaceDeep,
                                ),
                            ),
                        ),
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        AsyncImage(
                            model = R.drawable.app_icon_fg,
                            contentDescription = "App icon",
                            placeholder = iconPreview,
                            error = iconPreview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(12.dp)),
                        )
                        Column {
                            Text(
                                text = "Funding Rate Trader",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = "Delta-Neutral Perpetual Arbitrage",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.goldBright,
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusPill(
                            text = if (providerMode == AuthProviderMode.SUPABASE_LIVE) {
                                "SUPABASE LIVE"
                            } else {
                                "PROTOTYPE · SIMULATED"
                            },
                            accentColor = if (providerMode == AuthProviderMode.SUPABASE_LIVE) colors.profitBright else colors.goldBright,
                            containerColor = if (providerMode == AuthProviderMode.SUPABASE_LIVE) colors.profitContainer else colors.goldContainer,
                            leadingDot = true,
                        )
                        StatusPill(
                            text = "8 EXCHANGES",
                            accentColor = colors.blueBright,
                            containerColor = colors.blueContainer,
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                TradingCard {
                    // Sign In / Register Segmented Tabs
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = colors.surfaceDeep,
                        border = BorderStroke(1.dp, colors.borderSubtle),
                    ) {
                        Row(modifier = Modifier.padding(4.dp)) {
                            listOf(false to "Sign In", true to "Register").forEach { (regTab, label) ->
                                val selected = isRegisterMode == regTab
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .clickable {
                                            isRegisterMode = regTab
                                            onClearError()
                                            if (regTab && email.endsWith(".demo")) {
                                                email = ""
                                                password = ""
                                            }
                                        }
                                        .testTag(if (regTab) "auth_tab_register" else "auth_tab_signin"),
                                    color = if (selected) colors.blueContainer else Color.Transparent,
                                    border = if (selected) BorderStroke(1.dp, colors.blue.copy(alpha = 0.55f)) else null,
                                    shape = RoundedCornerShape(9.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) colors.blueBright else colors.textSecondary,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    val textFieldColors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.blue,
                        unfocusedBorderColor = colors.border,
                        focusedLabelColor = colors.blueBright,
                        unfocusedLabelColor = colors.textSecondary,
                        cursorColor = colors.gold,
                        focusedContainerColor = colors.surfaceDeep,
                        unfocusedContainerColor = colors.surfaceDeep,
                    )

                    if (isRegisterMode) {
                        OutlinedTextField(
                            value = displayName,
                            onValueChange = { displayName = it },
                            label = { Text("Display Name") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = colors.textMuted) },
                            singleLine = true,
                            colors = textFieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_name_input"),
                        )
                        Spacer(Modifier.height(10.dp))
                    }

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = colors.textMuted) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = textFieldColors,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_email_input"),
                    )

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = colors.textMuted) },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                    tint = colors.textSecondary,
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        colors = textFieldColors,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_password_input"),
                    )

                    if (isRegisterMode) {
                        Spacer(Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = colors.gold,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "New accounts receive TRADER role only. Admin access is server-assigned.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textMuted,
                            )
                        }
                    }

                    if (errorMessage != null) {
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = colors.lossContainer,
                            border = BorderStroke(1.dp, colors.loss.copy(alpha = 0.5f)),
                        ) {
                            Text(
                                text = errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.lossBright,
                                modifier = Modifier.padding(10.dp),
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (isRegisterMode) {
                                onRegister(displayName, email, password)
                            } else {
                                onSignIn(email, password)
                            }
                        },
                        enabled = !isLoading,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.blue,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("auth_submit_button"),
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp),
                            )
                        } else {
                            Text(
                                text = if (isRegisterMode) "Create Trader Account" else "Sign In to Terminal",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                    }
                }

                // Demo Quick-Access Cards (shown when running in Prototype Auth Mode)
                if (demoCredentials.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "PROTOTYPE QUICK ACCESS",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textMuted,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            demoCredentials.forEach { demo ->
                                val isAdmin = demo.role == UserRole.ADMIN
                                val accent = if (isAdmin) colors.gold else colors.profit
                                val bg = if (isAdmin) colors.goldContainer else colors.profitContainer
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            isRegisterMode = false
                                            email = demo.email
                                            password = demo.passwordPreview
                                            onSignIn(demo.email, demo.passwordPreview)
                                        }
                                        .testTag(if (isAdmin) "demo_admin_button" else "demo_trader_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    color = bg.copy(alpha = 0.65f),
                                    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Icon(
                                                imageVector = if (isAdmin) Icons.Default.AdminPanelSettings else Icons.Default.Person,
                                                contentDescription = null,
                                                tint = accent,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Text(
                                                text = demo.label,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onBackground,
                                            )
                                        }
                                        Text(
                                            text = demo.email,
                                            style = NumericTextStyles.MicroValue,
                                            color = accent,
                                            maxLines = 1,
                                        )
                                        Text(
                                            text = demo.roleNote,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.textSecondary,
                                            maxLines = 2,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Security Architecture Footer
                TradingCard(
                    containerColor = colors.surfaceElevated.copy(alpha = 0.65f),
                    borderColor = colors.borderSubtle,
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = "Security architecture notice",
                            tint = colors.blueBright,
                            modifier = Modifier.size(18.dp).padding(top = 2.dp),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Supabase Auth Ready · Zero Live Trading",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = "This prototype runs simulated market data with no exchange API keys in the app. Connecting SUPABASE_URL & SUPABASE_ANON_KEY activates live Supabase Auth automatically.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textMuted,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
