package com.example.data.repository

import com.example.data.local.ChatMessageEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.OrderEntity
import com.example.data.local.RedeemedVoucherEntity
import com.example.data.local.ReviewEntity
import com.example.data.local.TiffinDatabase
import com.example.data.local.UserPreferencesStore
import com.example.data.model.OrderStatus
import com.example.data.model.SubscriptionTier
import com.example.data.model.ThemeMode
import com.example.data.model.UserPreferences
import com.example.localization.AppLanguage
import com.example.notifications.TiffinNotificationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class TiffinRepository(
    private val db: TiffinDatabase,
    private val prefsStore: UserPreferencesStore,
    private val notificationHelper: TiffinNotificationHelper
) {
    val preferencesFlow: Flow<UserPreferences> = prefsStore.preferencesFlow
    val ordersFlow: Flow<List<OrderEntity>> = db.orderDao().observeAllOrders()
    val reviewsFlow: Flow<List<ReviewEntity>> = db.reviewDao().observeAllReviews()
    val chatMessagesFlow: Flow<List<ChatMessageEntity>> = db.chatDao().observeMessages()
    val notificationsFlow: Flow<List<NotificationEntity>> = db.notificationDao().observeNotifications()
    val availableVouchersFlow: Flow<List<RedeemedVoucherEntity>> = db.voucherDao().observeAvailableVouchers()

    suspend fun initializeOfflineSeed() = withContext(Dispatchers.IO) {
        TiffinDatabase.seedIfEmpty(db)
    }

    suspend fun signIn(name: String, email: String, provider: String) {
        prefsStore.signIn(name, email, provider)
    }

    suspend fun signOut() {
        prefsStore.signOut()
    }

    suspend fun setLanguage(language: AppLanguage) = prefsStore.setLanguage(language)
    suspend fun setThemeMode(themeMode: ThemeMode) = prefsStore.setThemeMode(themeMode)
    suspend fun setHighContrast(enabled: Boolean) = prefsStore.setHighContrast(enabled)
    suspend fun setLargeText(enabled: Boolean) = prefsStore.setLargeText(enabled)
    suspend fun setReduceMotion(enabled: Boolean) = prefsStore.setReduceMotion(enabled)
    suspend fun setPushNotifications(enabled: Boolean) = prefsStore.setPushNotifications(enabled)
    suspend fun updateDeliveryAddress(address: String) = prefsStore.updateDeliveryAddress(address)
    suspend fun setSubscriptionTier(tier: SubscriptionTier) = prefsStore.setSubscriptionTier(tier)
    suspend fun topUpWallet(amount: Double) = prefsStore.updateWalletBalance(amount)
    suspend fun deductWallet(amount: Double) = prefsStore.updateWalletBalance(-amount)
    suspend fun adjustLoyaltyPoints(delta: Int) = prefsStore.updateLoyaltyPoints(delta)

    suspend fun placeOrder(
        order: OrderEntity,
        voucherIdToConsume: Long?,
        pushEnabled: Boolean
    ): Long = withContext(Dispatchers.IO) {
        val insertedId = db.orderDao().insertOrder(order)
        if (voucherIdToConsume != null) {
            db.voucherDao().markVoucherUsed(voucherIdToConsume)
        }
        prefsStore.updateLoyaltyPoints(order.pointsEarned)
        val title = "Order #${order.orderCode} Confirmed"
        val body = "${order.kitchenName} received your tiffin order. Earned +${order.pointsEarned} Spice Points!"
        db.notificationDao().insertNotification(
            NotificationEntity(title = title, body = body, category = "ORDER")
        )
        if (pushEnabled) {
            notificationHelper.postNotification(title, body, isOffer = false)
        }
        insertedId
    }

    suspend fun advanceOrderStatus(order: OrderEntity, pushEnabled: Boolean) = withContext(Dispatchers.IO) {
        val currentStatus = OrderStatus.entries.firstOrNull { it.name == order.status } ?: OrderStatus.CONFIRMED
        if (currentStatus == OrderStatus.DELIVERED) return@withContext
        val nextStatus = currentStatus.next()
        val (eta, progress, message) = when (nextStatus) {
            OrderStatus.CONFIRMED -> Triple(24, 0.08f, "Order #${order.orderCode} confirmed by kitchen.")
            OrderStatus.COOKING -> Triple(18, 0.25f, "Chef is freshly preparing your #${order.orderCode} tiffin.")
            OrderStatus.PACKED -> Triple(12, 0.42f, "Your dabba #${order.orderCode} is sealed hot & awaiting pickup.")
            OrderStatus.OUT_FOR_DELIVERY -> Triple(7, 0.68f, "${order.driverName} is on the way with #${order.orderCode}!")
            OrderStatus.DELIVERED -> Triple(0, 1.0f, "Delivered hot! Enjoy your tiffin #${order.orderCode}.")
        }
        db.orderDao().updateOrderTracking(order.id, nextStatus.name, eta, progress)
        val title = "Order #${order.orderCode} Update"
        db.notificationDao().insertNotification(
            NotificationEntity(title = title, body = message, category = "ORDER")
        )
        if (pushEnabled) {
            notificationHelper.postNotification(title, message, isOffer = false)
        }
    }

    suspend fun tickOrderRouteProgress(order: OrderEntity, pushEnabled: Boolean) = withContext(Dispatchers.IO) {
        val currentStatus = OrderStatus.entries.firstOrNull { it.name == order.status } ?: return@withContext
        if (currentStatus == OrderStatus.DELIVERED) return@withContext
        val newProgress = (order.routeProgress + 0.09f).coerceAtMost(1.0f)
        val newStatus = when {
            newProgress >= 0.99f -> OrderStatus.DELIVERED
            newProgress >= 0.55f -> OrderStatus.OUT_FOR_DELIVERY
            newProgress >= 0.36f -> OrderStatus.PACKED
            newProgress >= 0.18f -> OrderStatus.COOKING
            else -> OrderStatus.CONFIRMED
        }
        val newEta = ((1f - newProgress) * 24f).toInt().coerceAtLeast(if (newStatus == OrderStatus.DELIVERED) 0 else 1)
        db.orderDao().updateOrderTracking(order.id, newStatus.name, newEta, newProgress)
        if (newStatus != currentStatus) {
            val message = when (newStatus) {
                OrderStatus.COOKING -> "Kitchen started cooking #${order.orderCode}."
                OrderStatus.PACKED -> "Thermal dabba #${order.orderCode} is sealed & ready!"
                OrderStatus.OUT_FOR_DELIVERY -> "${order.driverName} picked up #${order.orderCode}."
                OrderStatus.DELIVERED -> "Order #${order.orderCode} arrived hot at your door!"
                else -> "Order #${order.orderCode} updated."
            }
            val title = "Order #${order.orderCode} Update"
            db.notificationDao().insertNotification(
                NotificationEntity(title = title, body = message, category = "ORDER")
            )
            if (pushEnabled) {
                notificationHelper.postNotification(title, message, isOffer = false)
            }
        }
    }

    suspend fun addReview(review: ReviewEntity) = withContext(Dispatchers.IO) {
        db.reviewDao().insertReview(review)
    }

    suspend fun addChatMessage(message: ChatMessageEntity) = withContext(Dispatchers.IO) {
        db.chatDao().insertMessage(message)
    }

    suspend fun redeemVoucher(voucher: RedeemedVoucherEntity, pointsCost: Int, pushEnabled: Boolean) =
        withContext(Dispatchers.IO) {
            prefsStore.updateLoyaltyPoints(-pointsCost)
            db.voucherDao().insertVoucher(voucher)
            val title = "Reward Unlocked: ${voucher.title}"
            val body = "Use code ${voucher.code} at checkout for $${String.format("%.2f", voucher.discountAmount)} off."
            db.notificationDao().insertNotification(
                NotificationEntity(title = title, body = body, category = "REWARD")
            )
            if (pushEnabled) {
                notificationHelper.postNotification(title, body, isOffer = true)
            }
        }

    suspend fun sendSpecialOfferNotification(title: String, body: String, pushEnabled: Boolean) =
        withContext(Dispatchers.IO) {
            db.notificationDao().insertNotification(
                NotificationEntity(title = title, body = body, category = "OFFER")
            )
            if (pushEnabled) {
                notificationHelper.postNotification(title, body, isOffer = true)
            }
        }

    suspend fun markAllNotificationsRead() = withContext(Dispatchers.IO) {
        db.notificationDao().markAllRead()
    }
}
