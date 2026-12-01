package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.StarRate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.OrderEntity
import com.example.data.model.Kitchen
import com.example.data.model.ThemeMode
import com.example.data.model.UserPreferences
import com.example.data.repository.TiffinCatalog
import com.example.localization.AppLanguage
import com.example.localization.AppStrings
import com.example.ui.theme.gsapStaggerReveal

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    prefs: UserPreferences,
    orders: List<OrderEntity>,
    strings: AppStrings,
    onTopUpWallet: () -> Unit,
    onReorder: (OrderEntity) -> Unit,
    onRateKitchen: (Kitchen) -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit,
    onThemeSelected: (ThemeMode) -> Unit,
    onToggleHighContrast: (Boolean) -> Unit,
    onToggleLargeText: (Boolean) -> Unit,
    onToggleReduceMotion: (Boolean) -> Unit,
    onTogglePushNotifications: (Boolean) -> Unit,
    onTriggerPromoAlert: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalSaved = orders.sumOf { it.discountSaved }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Profile Header
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .gsapStaggerReveal(0)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_kitchen_chef),
                        contentDescription = prefs.userName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(prefs.userName, style = MaterialTheme.typography.titleLarge)
                        Text(prefs.userEmail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(50)) {
                                Text(
                                    text = prefs.authProvider,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(50)) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(Icons.Default.CloudDone, contentDescription = null, modifier = Modifier.size(12.dp))
                                    Text("Offline Ready", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Key Metrics Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .gsapStaggerReveal(1),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile(strings.totalOrdersLabel, "${orders.size}", Modifier.weight(1f))
                MetricTile(strings.totalSavedLabel, "$${String.format("%.2f", totalSaved)}", Modifier.weight(1f))
                MetricTile(strings.spicePoints, "${prefs.loyaltyPoints}", Modifier.weight(1f))
            }
        }

        // Monthly Savings Chart (Compose Canvas)
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .gsapStaggerReveal(2)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Monthly Tiffin Savings", style = MaterialTheme.typography.titleMedium)
                    SavingsBarChart(
                        values = listOf(8.5f, 12.2f, 15.8f, 19.4f, totalSaved.toFloat().coerceAtLeast(11.4f)),
                        labels = listOf("Jul", "Aug", "Sep", "Oct", "Nov")
                    )
                }
            }
        }

        // Digital Wallet Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .gsapStaggerReveal(3)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = strings.walletBalanceLabel,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(30.dp)
                        )
                        Column {
                            Text(strings.walletBalanceLabel, style = MaterialTheme.typography.labelMedium)
                            Text(
                                text = "$${String.format("%.2f", prefs.walletBalance)}",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text("Linked: Google Pay • Apple Pay • UPI", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Button(
                        onClick = onTopUpWallet,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("wallet_topup_btn")
                    ) {
                        Text(strings.topUpBtn)
                    }
                }
            }
        }

        // Order History
        item {
            Text(strings.orderHistoryLabel, style = MaterialTheme.typography.titleLarge)
        }

        items(orders.take(5), key = { it.id }) { order ->
            val kitchen = TiffinCatalog.kitchens.firstOrNull { it.id == order.kitchenId }
                ?: TiffinCatalog.kitchens.first()
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("#${order.orderCode} • ${order.kitchenName}", style = MaterialTheme.typography.titleSmall)
                        Text("$${String.format("%.2f", order.totalPaid)}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    Text(order.itemsSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onReorder(order) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("reorder_${order.id}")
                        ) {
                            Icon(Icons.Default.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.reorderBtn)
                        }
                        TextButton(
                            onClick = { onRateKitchen(kitchen) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("rate_${order.id}")
                        ) {
                            Icon(Icons.Default.StarRate, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.rateReviewBtn)
                        }
                    }
                }
            }
        }

        // Settings: Dark Mode, Multi-Language, Accessibility, Notifications
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(strings.settingsAppearance, style = MaterialTheme.typography.titleMedium)

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.DarkMode, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(strings.darkModeLabel, style = MaterialTheme.typography.titleSmall)
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = prefs.themeMode == mode,
                                onClick = { onThemeSelected(mode) },
                                label = { Text(mode.label) },
                                modifier = Modifier.testTag("theme_${mode.name}")
                            )
                        }
                    }

                    Text(strings.languageLabel, style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = prefs.language == lang,
                                onClick = { onLanguageSelected(lang) },
                                label = { Text(lang.nativeLabel) },
                                modifier = Modifier.testTag("dash_lang_${lang.code}")
                            )
                        }
                    }

                    HorizontalDivider()

                    Text(strings.accessibilityLabel, style = MaterialTheme.typography.titleMedium)
                    SettingSwitchRow(
                        label = strings.largeTextLabel,
                        checked = prefs.largeText,
                        tag = "switch_large_text",
                        onCheckedChange = onToggleLargeText
                    )
                    SettingSwitchRow(
                        label = strings.highContrastLabel,
                        checked = prefs.highContrast,
                        tag = "switch_high_contrast",
                        onCheckedChange = onToggleHighContrast
                    )
                    SettingSwitchRow(
                        label = strings.reduceMotionLabel,
                        checked = prefs.reduceMotion,
                        tag = "switch_reduce_motion",
                        onCheckedChange = onToggleReduceMotion
                    )
                    SettingSwitchRow(
                        label = strings.notificationsLabel,
                        checked = prefs.pushNotificationsEnabled,
                        tag = "switch_push_notifications",
                        onCheckedChange = onTogglePushNotifications
                    )

                    OutlinedButton(
                        onClick = onTriggerPromoAlert,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("test_promo_push_btn")
                    ) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.sendPromoAlertBtn)
                    }

                    HorizontalDivider()

                    OutlinedButton(
                        onClick = onSignOut,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("sign_out_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.signOutBtn)
                    }
                }
            }
        }

        item { Spacer(Modifier.height(70.dp)) }
    }
}

@Composable
private fun MetricTile(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SettingSwitchRow(
    label: String,
    checked: Boolean,
    tag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag)
        )
    }
}

@Composable
private fun SavingsBarChart(values: List<Float>, labels: List<String>) {
    val barColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val maxVal = (values.maxOrNull() ?: 20f).coerceAtLeast(10f)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
        ) {
            val count = values.size
            val slotWidth = size.width / count
            val barWidth = slotWidth * 0.45f
            values.forEachIndexed { idx, v ->
                val x = idx * slotWidth + (slotWidth - barWidth) / 2f
                val hRatio = (v / maxVal).coerceIn(0.1f, 1f)
                val barHeight = size.height * hRatio
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(x, 0f),
                    size = Size(barWidth, size.height),
                    cornerRadius = CornerRadius(14f, 14f)
                )
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(x, size.height - barHeight),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(14f, 14f)
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            labels.forEachIndexed { idx, lbl ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$${String.format("%.0f", values[idx])}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text(lbl, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
