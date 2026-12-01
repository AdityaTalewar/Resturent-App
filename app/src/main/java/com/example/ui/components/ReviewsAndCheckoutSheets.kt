package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.RedeemedVoucherEntity
import com.example.data.local.ReviewEntity
import com.example.data.model.CartEntry
import com.example.data.model.Kitchen
import com.example.data.model.PaymentMethod
import com.example.data.model.SubscriptionTier
import com.example.data.model.UserPreferences
import com.example.localization.AppStrings
import com.example.ui.theme.GoldStar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KitchenReviewsSheet(
    kitchen: Kitchen,
    reviews: List<ReviewEntity>,
    strings: AppStrings,
    onSubmitReview: (rating: Int, comment: String, dishName: String) -> Unit,
    onDismiss: () -> Unit
) {
    val kitchenReviews = reviews.filter { it.kitchenId == kitchen.id }
    val avgRating = if (kitchenReviews.isEmpty()) kitchen.baseRating
    else ((kitchen.baseRating * 5 + kitchenReviews.sumOf { it.rating }) / (5 + kitchenReviews.size))

    var newRating by remember { mutableIntStateOf(5) }
    var comment by remember { mutableStateOf("") }
    var dishName by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(kitchen.name, style = MaterialTheme.typography.headlineSmall)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Default.Star, contentDescription = null, tint = GoldStar)
                Text(
                    text = "${String.format("%.1f", avgRating)} (${kitchen.baseReviewCount + kitchenReviews.size} ${strings.reviewsLabel})",
                    style = MaterialTheme.typography.titleSmall
                )
            }
            Text(
                text = kitchen.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Rate & Review form
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(strings.rateReviewBtn, style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (star in 1..5) {
                            IconButton(
                                onClick = { newRating = star },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = if (star <= newRating) Icons.Default.Star else Icons.Default.StarBorder,
                                    contentDescription = "$star stars",
                                    tint = GoldStar
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = dishName,
                        onValueChange = { dishName = it },
                        label = { Text("Dish ordered (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = comment,
                        onValueChange = { comment = it },
                        label = { Text("Share your tiffin experience...") },
                        minLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("review_comment_input")
                    )
                    Button(
                        onClick = {
                            if (comment.isNotBlank()) {
                                onSubmitReview(newRating, comment, dishName)
                                comment = ""
                                dishName = ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("submit_review_btn")
                    ) {
                        Text(strings.submitReviewBtn)
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.height(210.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(kitchenReviews, key = { it.id }) { rev ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(rev.authorName, style = MaterialTheme.typography.titleSmall)
                                Text("${rev.rating}.0 ★", style = MaterialTheme.typography.labelMedium, color = GoldStar)
                            }
                            Text(rev.dishName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Text(rev.comment, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CheckoutBottomSheet(
    cart: List<CartEntry>,
    prefs: UserPreferences,
    vouchers: List<RedeemedVoucherEntity>,
    selectedVoucher: RedeemedVoucherEntity?,
    selectedPaymentMethod: PaymentMethod,
    strings: AppStrings,
    onUpdateQuantity: (CartEntry, Int) -> Unit,
    onAddressChanged: (String) -> Unit,
    onSelectPayment: (PaymentMethod) -> Unit,
    onSelectVoucher: (RedeemedVoucherEntity?) -> Unit,
    onPlaceOrder: () -> Unit,
    onDismiss: () -> Unit
) {
    var addressInput by remember(prefs.deliveryAddress) { mutableStateOf(prefs.deliveryAddress) }
    val subtotal = cart.sumOf { it.lineTotal }
    val passDiscount = subtotal * (prefs.subscriptionTier.discountPercent / 100.0)
    val voucherDiscount = selectedVoucher?.discountAmount ?: 0.0
    val deliveryFee = if (prefs.subscriptionTier != SubscriptionTier.NONE) 0.0 else 2.49
    val totalPayable = (subtotal - passDiscount - voucherDiscount + deliveryFee).coerceAtLeast(0.0)

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.checkoutTitle, style = MaterialTheme.typography.headlineSmall)
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Security, contentDescription = null, modifier = Modifier.size(14.dp))
                        Text("256-bit Secure", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            // Cart Items
            cart.forEach { entry ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(entry.item.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "${entry.spicePreference.label} • ${entry.deliverySlot.label}${if (entry.extraRoti) " • +2 Phulkas" else ""}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "$${String.format("%.2f", entry.lineTotal)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onUpdateQuantity(entry, -1) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = if (entry.quantity == 1) Icons.Default.DeleteOutline else Icons.Default.Remove,
                                    contentDescription = "Decrease quantity"
                                )
                            }
                            Text("${entry.quantity}", style = MaterialTheme.typography.titleSmall)
                            IconButton(
                                onClick = { onUpdateQuantity(entry, 1) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Increase quantity")
                            }
                        }
                    }
                }
            }

            // Address
            OutlinedTextField(
                value = addressInput,
                onValueChange = {
                    addressInput = it
                    onAddressChanged(it)
                },
                label = { Text(strings.deliveryAddress) },
                leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // Vouchers
            if (vouchers.isNotEmpty()) {
                Text(strings.applyVoucher, style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    vouchers.forEach { v ->
                        FilterChip(
                            selected = selectedVoucher?.id == v.id,
                            onClick = { onSelectVoucher(if (selectedVoucher?.id == v.id) null else v) },
                            label = { Text("${v.code} (-$${String.format("%.2f", v.discountAmount)})") }
                        )
                    }
                }
            }

            // Digital Wallets & Payment Methods
            Text(strings.paymentMethod, style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PaymentMethod.entries.forEach { method ->
                    val icon = when (method) {
                        PaymentMethod.TIFFIN_WALLET -> Icons.Default.AccountBalanceWallet
                        PaymentMethod.CARD -> Icons.Default.CreditCard
                        else -> Icons.Default.Payments
                    }
                    FilterChip(
                        selected = selectedPaymentMethod == method,
                        onClick = { onSelectPayment(method) },
                        leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = {
                            val extra = if (method == PaymentMethod.TIFFIN_WALLET) " ($${String.format("%.2f", prefs.walletBalance)})" else ""
                            Text("${method.label}$extra")
                        },
                        modifier = Modifier.testTag("pay_method_${method.name}")
                    )
                }
            }

            HorizontalDivider()

            // Totals breakdown
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                PriceLine("Subtotal", "$${String.format("%.2f", subtotal)}")
                if (passDiscount > 0) {
                    PriceLine(
                        label = "${strings.tiffinPassDiscount} (${prefs.subscriptionTier.discountPercent}%)",
                        value = "-$${String.format("%.2f", passDiscount)}",
                        highlight = true
                    )
                }
                if (voucherDiscount > 0) {
                    PriceLine(
                        label = "Loyalty Voucher (${selectedVoucher?.code})",
                        value = "-$${String.format("%.2f", voucherDiscount)}",
                        highlight = true
                    )
                }
                PriceLine(
                    label = strings.deliveryFee,
                    value = if (deliveryFee == 0.0) strings.freeDelivery else "$${String.format("%.2f", deliveryFee)}",
                    highlight = deliveryFee == 0.0
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(strings.totalLabel, style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "$${String.format("%.2f", totalPayable)}",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Button(
                onClick = onPlaceOrder,
                enabled = cart.isNotEmpty(),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("place_order_button")
            ) {
                Text("${strings.placeOrderBtn} • $${String.format("%.2f", totalPayable)}")
            }
        }
    }
}

@Composable
private fun PriceLine(label: String, value: String, highlight: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (highlight) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = if (highlight) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
        )
    }
}
