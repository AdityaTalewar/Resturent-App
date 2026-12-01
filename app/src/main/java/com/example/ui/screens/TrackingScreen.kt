package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.OrderEntity
import com.example.data.model.OrderStatus
import com.example.data.repository.TiffinCatalog
import com.example.localization.AppStrings
import com.example.ui.components.InteractiveDeliveryMap
import com.example.ui.components.OrderTimelineCard
import com.example.ui.theme.GoldStar
import com.example.ui.theme.gsapStaggerReveal

@Composable
fun TrackingScreen(
    orders: List<OrderEntity>,
    strings: AppStrings,
    onAdvanceOrderStatus: (OrderEntity) -> Unit,
    onOpenSupport: () -> Unit,
    onBrowseMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeOrders = orders.filter { it.status != OrderStatus.DELIVERED.name }
    val displayList = activeOrders.ifEmpty { orders }

    var selectedOrderId by remember(displayList.firstOrNull()?.id) {
        mutableLongStateOf(displayList.firstOrNull()?.id ?: -1L)
    }
    val currentOrder = displayList.firstOrNull { it.id == selectedOrderId } ?: displayList.firstOrNull()

    if (currentOrder == null) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.DeliveryDining,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(64.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text(strings.noActiveOrders, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(14.dp))
            Button(onClick = onBrowseMenu) {
                Text(strings.browseMealsBtn)
            }
        }
        return
    }

    val kitchen = TiffinCatalog.kitchens.firstOrNull { it.id == currentOrder.kitchenId }
        ?: TiffinCatalog.kitchens.first()
    val status = OrderStatus.entries.firstOrNull { it.name == currentOrder.status } ?: OrderStatus.CONFIRMED

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(strings.liveTrackingTitle, style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = "Order #${currentOrder.orderCode} • ${currentOrder.deliverySlot}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (displayList.size > 1) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(displayList, key = { it.id }) { ord ->
                        FilterChip(
                            selected = ord.id == currentOrder.id,
                            onClick = { selectedOrderId = ord.id },
                            label = { Text("#${ord.orderCode} • ${ord.status.replace('_', ' ')}") }
                        )
                    }
                }
            }
        }

        // Interactive Driver Tracking Map
        item {
            Column(
                modifier = Modifier.gsapStaggerReveal(0),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(strings.liveMapTitle, style = MaterialTheme.typography.titleMedium)
                InteractiveDeliveryMap(
                    kitchenName = currentOrder.kitchenName,
                    kitchenX = kitchen.mapX,
                    kitchenY = kitchen.mapY,
                    routeProgress = currentOrder.routeProgress,
                    etaMinutes = currentOrder.etaMinutes,
                    driverName = currentOrder.driverName
                )
            }
        }

        // Driver Profile & Quick Support Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .gsapStaggerReveal(1)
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
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = CircleShape,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeliveryDining,
                                contentDescription = strings.driverLabel,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(11.dp)
                            )
                        }
                        Column {
                            Text(currentOrder.driverName, style = MaterialTheme.typography.titleSmall)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = GoldStar, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = "${currentOrder.driverRating} • Thermal Dabba Bag",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = if (currentOrder.etaMinutes > 0) "${strings.etaLabel}: ${currentOrder.etaMinutes} mins" else strings.statusDelivered,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onOpenSupport,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("tracking_support_btn")
                    ) {
                        Icon(Icons.Default.Forum, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.navSupport)
                    }
                }
            }
        }

        // 5-Stage Timeline
        item {
            OrderTimelineCard(
                status = status,
                strings = strings,
                modifier = Modifier.gsapStaggerReveal(2)
            )
        }

        // Order Summary & Interactive Live Simulation Button
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .gsapStaggerReveal(3)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(currentOrder.itemsSummary, style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "${currentOrder.deliveryAddress} • Paid via ${currentOrder.paymentMethod} ($${String.format("%.2f", currentOrder.totalPaid)})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (status != OrderStatus.DELIVERED) {
                        Button(
                            onClick = { onAdvanceOrderStatus(currentOrder) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("advance_order_status_btn")
                        ) {
                            Icon(Icons.Default.FastForward, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(strings.simulateNextStep)
                        }
                    }
                }
            }
        }
    }
}
