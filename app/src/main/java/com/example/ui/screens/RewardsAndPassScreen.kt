package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.RedeemedVoucherEntity
import com.example.data.model.LoyaltyRewardOption
import com.example.data.model.SubscriptionTier
import com.example.data.model.UserPreferences
import com.example.data.repository.TiffinCatalog
import com.example.localization.AppStrings
import com.example.ui.theme.GsapEase
import com.example.ui.theme.gsapBouncePress
import com.example.ui.theme.gsapStaggerReveal

@Composable
fun RewardsAndPassScreen(
    prefs: UserPreferences,
    vouchers: List<RedeemedVoucherEntity>,
    strings: AppStrings,
    onRedeemReward: (LoyaltyRewardOption) -> Unit,
    onSelectSubscription: (SubscriptionTier) -> Unit,
    modifier: Modifier = Modifier
) {
    val tierName = when {
        prefs.loyaltyPoints >= 800 -> "Gold Maharaja"
        prefs.loyaltyPoints >= 400 -> "Silver Thali"
        else -> "Bronze Dabba"
    }
    val tierGoal = if (prefs.loyaltyPoints >= 800) 1000 else if (prefs.loyaltyPoints >= 400) 800 else 400
    val animatedTierProgress by animateFloatAsState(
        targetValue = (prefs.loyaltyPoints.toFloat() / tierGoal.toFloat()).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 700, easing = GsapEase.Power3Out),
        label = "tierProgress"
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(strings.rewardsTitle, style = MaterialTheme.typography.headlineMedium)
        }

        // Spice Points Hero Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.tertiary
                            )
                        )
                    )
                    .gsapStaggerReveal(0)
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Stars, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                            Text(
                                text = "${prefs.loyaltyPoints} ${strings.spicePoints}",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White
                            )
                        }
                        Surface(color = Color.White.copy(alpha = 0.22f), shape = RoundedCornerShape(50)) {
                            Text(
                                text = tierName,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { animatedTierProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.3f)
                    )

                    Text(
                        text = "${(tierGoal - prefs.loyaltyPoints).coerceAtLeast(0)} pts to next tier • Earn ${prefs.subscriptionTier.pointsMultiplier}x pts on every order",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }
            }
        }

        // Active Redeemed Vouchers
        if (vouchers.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Your Ready-to-Use Vouchers (${vouchers.size})", style = MaterialTheme.typography.titleMedium)
                    vouchers.forEach { v ->
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(v.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                    Text("Code: ${v.code} • Select at Checkout", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                }
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            }
                        }
                    }
                }
            }
        }

        // Redeem Rewards Catalog
        item {
            Text("Redeem Spice Points", style = MaterialTheme.typography.titleLarge)
        }

        itemsIndexed(TiffinCatalog.rewardOptions, key = { _, it -> it.id }) { idx, option ->
            val canAfford = prefs.loyaltyPoints >= option.pointsCost
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .gsapStaggerReveal(idx + 1)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.size(46.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CardGiftcard,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        Column {
                            Text(option.title, style = MaterialTheme.typography.titleSmall)
                            Text(option.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${option.pointsCost} pts", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    Button(
                        onClick = { onRedeemReward(option) },
                        enabled = canAfford,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("redeem_${option.id}")
                    ) {
                        Text(strings.redeemBtn)
                    }
                }
            }
        }

        // Monthly Subscription Plans
        item {
            Spacer(Modifier.height(6.dp))
            Text(strings.subscriptionTitle, style = MaterialTheme.typography.titleLarge)
        }

        val plans = listOf(SubscriptionTier.LUNCH_SAVER, SubscriptionTier.ALL_DAY_FEAST)
        itemsIndexed(plans) { idx, tier ->
            val isActive = prefs.subscriptionTier == tier
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    else MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isActive) 4.dp else 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .gsapStaggerReveal(idx + 3)
                    .gsapBouncePress()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(tier.title, style = MaterialTheme.typography.titleMedium)
                        }
                        if (isActive) {
                            Surface(color = MaterialTheme.colorScheme.secondary, shape = RoundedCornerShape(50)) {
                                Text(
                                    text = strings.activePassBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        } else {
                            Text(
                                text = "$${String.format("%.2f", tier.monthlyPrice)}/mo",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Text(tier.tagline, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    if (isActive) {
                        OutlinedButton(
                            onClick = { onSelectSubscription(SubscriptionTier.NONE) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("cancel_pass_btn")
                        ) {
                            Text(strings.cancelPassBtn)
                        }
                    } else {
                        Button(
                            onClick = { onSelectSubscription(tier) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("subscribe_${tier.name}")
                        ) {
                            Text("${strings.subscribeBtn} ($${String.format("%.2f", tier.monthlyPrice)}/mo)")
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(80.dp)) }
    }
}
