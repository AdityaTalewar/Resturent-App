package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ChatMessageEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.OrderEntity
import com.example.data.local.RedeemedVoucherEntity
import com.example.data.local.ReviewEntity
import com.example.data.model.CartEntry
import com.example.data.model.DeliverySlot
import com.example.data.model.Kitchen
import com.example.data.model.LoyaltyRewardOption
import com.example.data.model.MenuCategory
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.SpiceLevel
import com.example.data.model.SubscriptionTier
import com.example.data.model.ThemeMode
import com.example.data.model.TiffinItem
import com.example.data.model.UserPreferences
import com.example.data.repository.TiffinCatalog
import com.example.data.repository.TiffinRepository
import com.example.localization.AppLanguage
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

class TiffinViewModel(private val repository: TiffinRepository) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = repository.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    val orders: StateFlow<List<OrderEntity>> = repository.ordersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reviews: StateFlow<List<ReviewEntity>> = repository.reviewsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatMessages: StateFlow<List<ChatMessageEntity>> = repository.chatMessagesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = repository.notificationsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val availableVouchers: StateFlow<List<RedeemedVoucherEntity>> = repository.availableVouchersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _cart = MutableStateFlow<List<CartEntry>>(emptyList())
    val cart: StateFlow<List<CartEntry>> = _cart.asStateFlow()

    private val _selectedCategory = MutableStateFlow(MenuCategory.ALL)
    val selectedCategory: StateFlow<MenuCategory> = _selectedCategory.asStateFlow()

    private val _selectedKitchenId = MutableStateFlow<String?>(null)
    val selectedKitchenId: StateFlow<String?> = _selectedKitchenId.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _vegOnly = MutableStateFlow(false)
    val vegOnly: StateFlow<Boolean> = _vegOnly.asStateFlow()

    private val _selectedPaymentMethod = MutableStateFlow(PaymentMethod.GOOGLE_PAY)
    val selectedPaymentMethod: StateFlow<PaymentMethod> = _selectedPaymentMethod.asStateFlow()

    private val _selectedVoucher = MutableStateFlow<RedeemedVoucherEntity?>(null)
    val selectedVoucher: StateFlow<RedeemedVoucherEntity?> = _selectedVoucher.asStateFlow()

    private val _isAgentTyping = MutableStateFlow(false)
    val isAgentTyping: StateFlow<Boolean> = _isAgentTyping.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.initializeOfflineSeed()
        }
        startLiveOrderProgressTicker()
    }

    private fun startLiveOrderProgressTicker() {
        viewModelScope.launch {
            while (true) {
                delay(12_000L)
                val currentPrefs = preferences.value
                if (!currentPrefs.isSignedIn) continue
                val activeOrders = orders.value.filter { it.status != OrderStatus.DELIVERED.name }
                activeOrders.forEach { order ->
                    repository.tickOrderRouteProgress(order, currentPrefs.pushNotificationsEnabled)
                }
            }
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun signIn(name: String, email: String, provider: String) {
        viewModelScope.launch {
            repository.signIn(name, email, provider)
        }
    }

    fun signOut() {
        viewModelScope.launch {
            repository.signOut()
        }
    }

    fun selectCategory(category: MenuCategory) {
        _selectedCategory.value = category
    }

    fun selectKitchen(kitchenId: String?) {
        _selectedKitchenId.value = if (_selectedKitchenId.value == kitchenId) null else kitchenId
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleVegOnly() {
        _vegOnly.value = !_vegOnly.value
    }

    fun addToCart(
        item: TiffinItem,
        spicePreference: SpiceLevel = item.spiceLevel,
        deliverySlot: DeliverySlot = DeliverySlot.ASAP,
        extraRoti: Boolean = false
    ) {
        _cart.update { current ->
            val existingIdx = current.indexOfFirst {
                it.item.id == item.id &&
                    it.spicePreference == spicePreference &&
                    it.deliverySlot == deliverySlot &&
                    it.extraRoti == extraRoti
            }
            if (existingIdx >= 0) {
                current.mapIndexed { idx, entry ->
                    if (idx == existingIdx) entry.copy(quantity = entry.quantity + 1) else entry
                }
            } else {
                current + CartEntry(
                    item = item,
                    quantity = 1,
                    spicePreference = spicePreference,
                    deliverySlot = deliverySlot,
                    extraRoti = extraRoti
                )
            }
        }
        _snackbarMessage.value = "${item.name} added to tiffin cart"
    }

    fun updateCartQuantity(entry: CartEntry, delta: Int) {
        _cart.update { current ->
            current.mapNotNull {
                if (it == entry) {
                    val nextQty = it.quantity + delta
                    if (nextQty <= 0) null else it.copy(quantity = nextQty)
                } else it
            }
        }
    }

    fun selectPaymentMethod(method: PaymentMethod) {
        _selectedPaymentMethod.value = method
    }

    fun selectVoucher(voucher: RedeemedVoucherEntity?) {
        _selectedVoucher.value = voucher
    }

    fun placeOrder(onOrderPlaced: () -> Unit) {
        viewModelScope.launch {
            val entries = _cart.value
            if (entries.isEmpty()) return@launch
            val prefs = repository.preferencesFlow.first()
            val subtotal = entries.sumOf { it.lineTotal }
            val passDiscount = subtotal * (prefs.subscriptionTier.discountPercent / 100.0)
            val voucher = _selectedVoucher.value
            val voucherDiscount = voucher?.discountAmount ?: 0.0
            val deliveryFee = if (prefs.subscriptionTier != SubscriptionTier.NONE) 0.0 else 2.49
            val totalPayable = (subtotal - passDiscount - voucherDiscount + deliveryFee).coerceAtLeast(0.0)

            val payMethod = _selectedPaymentMethod.value
            if (payMethod == PaymentMethod.TIFFIN_WALLET && prefs.walletBalance < totalPayable) {
                _snackbarMessage.value = "Insufficient TiffinWallet balance. Top up or choose another wallet."
                return@launch
            }
            if (payMethod == PaymentMethod.TIFFIN_WALLET) {
                repository.deductWallet(totalPayable)
            }

            val primaryItem = entries.first().item
            val summary = entries.joinToString(", ") { "${it.quantity}x ${it.item.name}" }
            val orderCode = "TD-${Random.nextInt(4100, 9899)}"
            val drivers = listOf("Rajesh Kumar" to 4.9, "Vikram Patel" to 4.8, "Priya Nair" to 5.0, "Anil Verma" to 4.9)
            val chosenDriver = drivers.random()
            val earnedPoints = (totalPayable * 2 * prefs.subscriptionTier.pointsMultiplier).toInt().coerceAtLeast(10)

            val newOrder = OrderEntity(
                orderCode = orderCode,
                kitchenId = primaryItem.kitchenId,
                kitchenName = primaryItem.kitchenName,
                itemsSummary = summary,
                firstItemId = primaryItem.id,
                totalPaid = totalPayable,
                discountSaved = passDiscount + voucherDiscount + (if (prefs.subscriptionTier != SubscriptionTier.NONE) 2.49 else 0.0),
                paymentMethod = payMethod.label,
                status = OrderStatus.CONFIRMED.name,
                deliverySlot = entries.first().deliverySlot.label,
                deliveryAddress = prefs.deliveryAddress,
                driverName = chosenDriver.first,
                driverRating = chosenDriver.second,
                etaMinutes = 24,
                routeProgress = 0.08f,
                pointsEarned = earnedPoints
            )

            repository.placeOrder(
                order = newOrder,
                voucherIdToConsume = voucher?.id,
                pushEnabled = prefs.pushNotificationsEnabled
            )
            _cart.value = emptyList()
            _selectedVoucher.value = null
            _snackbarMessage.value = "Order #$orderCode placed! +$earnedPoints Spice Points earned"
            onOrderPlaced()
        }
    }

    fun advanceOrderStatus(order: OrderEntity) {
        viewModelScope.launch {
            repository.advanceOrderStatus(order, preferences.value.pushNotificationsEnabled)
        }
    }

    fun reorder(order: OrderEntity) {
        val item = TiffinCatalog.menuItems.firstOrNull { it.id == order.firstItemId }
            ?: TiffinCatalog.menuItems.first()
        addToCart(item)
    }

    fun submitReview(kitchen: Kitchen, rating: Int, comment: String, dishName: String) {
        if (comment.isBlank()) return
        viewModelScope.launch {
            repository.addReview(
                ReviewEntity(
                    kitchenId = kitchen.id,
                    kitchenName = kitchen.name,
                    authorName = preferences.value.userName,
                    rating = rating.coerceIn(1, 5),
                    comment = comment.trim(),
                    dishName = dishName.ifBlank { "Chef Special Tiffin" }
                )
            )
            repository.adjustLoyaltyPoints(25)
            _snackbarMessage.value = "Review posted for ${kitchen.name}! +25 Spice Points"
        }
    }

    fun redeemReward(option: LoyaltyRewardOption) {
        viewModelScope.launch {
            val currentPoints = preferences.value.loyaltyPoints
            if (currentPoints < option.pointsCost) {
                _snackbarMessage.value = "Need ${option.pointsCost - currentPoints} more Spice Points"
                return@launch
            }
            val code = "${option.codePrefix}-${Random.nextInt(100, 999)}"
            repository.redeemVoucher(
                voucher = RedeemedVoucherEntity(
                    rewardId = option.id,
                    code = code,
                    title = option.title,
                    discountAmount = option.discountAmount
                ),
                pointsCost = option.pointsCost,
                pushEnabled = preferences.value.pushNotificationsEnabled
            )
            _snackbarMessage.value = "Redeemed ${option.title}! Apply it at checkout."
        }
    }

    fun setSubscriptionTier(tier: SubscriptionTier) {
        viewModelScope.launch {
            repository.setSubscriptionTier(tier)
            val msg = if (tier == SubscriptionTier.NONE) {
                "TiffinPass subscription cancelled"
            } else {
                "${tier.title} activated! Free delivery & ${tier.discountPercent}% off unlocked."
            }
            _snackbarMessage.value = msg
            if (tier != SubscriptionTier.NONE) {
                repository.sendSpecialOfferNotification(
                    title = "${tier.title} Active!",
                    body = "Enjoy ${tier.discountPercent}% off every tiffin and $0 delivery.",
                    pushEnabled = preferences.value.pushNotificationsEnabled
                )
            }
        }
    }

    fun sendChatMessage(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val latestOrder = orders.value.firstOrNull()
            repository.addChatMessage(
                ChatMessageEntity(
                    senderRole = "USER",
                    text = trimmed,
                    orderCodeRef = latestOrder?.orderCode
                )
            )
            _isAgentTyping.value = true
            delay(750L)
            _isAgentTyping.value = false
            val reply = buildContextualSupportReply(trimmed, latestOrder, preferences.value)
            repository.addChatMessage(
                ChatMessageEntity(
                    senderRole = "AGENT",
                    text = reply,
                    orderCodeRef = latestOrder?.orderCode
                )
            )
        }
    }

    private fun buildContextualSupportReply(
        query: String,
        latestOrder: OrderEntity?,
        prefs: UserPreferences
    ): String {
        val q = query.lowercase()
        return when {
            q.contains("where") || q.contains("track") || q.contains("status") || q.contains("eta") -> {
                if (latestOrder != null) {
                    "Your latest order #${latestOrder.orderCode} from ${latestOrder.kitchenName} is currently '${latestOrder.status.replace('_', ' ')}'. " +
                        if (latestOrder.etaMinutes > 0) "${latestOrder.driverName} is ~${latestOrder.etaMinutes} mins away!"
                        else "It has been delivered to ${latestOrder.deliveryAddress}."
                } else {
                    "You don't have an active order yet. Place any tiffin from the Menu tab and I can track it live for you!"
                }
            }
            q.contains("spice") || q.contains("cutlery") || q.contains("note") -> {
                "Got it! I've flagged your spice & eco-cutlery preference with ${latestOrder?.kitchenName ?: "our partner kitchen"} for your next dabba."
            }
            q.contains("pass") || q.contains("sub") || q.contains("plan") -> {
                "You're currently on '${prefs.subscriptionTier.title}'. You can switch or cancel anytime under the Rewards tab with zero lock-in fees."
            }
            q.contains("refund") || q.contains("missing") || q.contains("issue") -> {
                "I'm sorry for any inconvenience! I've issued a courtesy priority review ticket (#CARE-${Random.nextInt(1000, 9999)}) and added +50 Spice Points to your account."
            }
            else -> {
                "Thanks for reaching out, ${prefs.userName}! Our kitchen concierge received your note regarding ${latestOrder?.orderCode ?: "your account"} and is right on it."
            }
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { repository.setLanguage(language) }
    }

    fun setThemeMode(themeMode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(themeMode) }
    }

    fun setHighContrast(enabled: Boolean) {
        viewModelScope.launch { repository.setHighContrast(enabled) }
    }

    fun setLargeText(enabled: Boolean) {
        viewModelScope.launch { repository.setLargeText(enabled) }
    }

    fun setReduceMotion(enabled: Boolean) {
        viewModelScope.launch { repository.setReduceMotion(enabled) }
    }

    fun setPushNotifications(enabled: Boolean) {
        viewModelScope.launch { repository.setPushNotifications(enabled) }
    }

    fun updateDeliveryAddress(address: String) {
        if (address.isBlank()) return
        viewModelScope.launch {
            repository.updateDeliveryAddress(address.trim())
            _snackbarMessage.value = "Delivery address updated"
        }
    }

    fun topUpWallet() {
        viewModelScope.launch {
            repository.topUpWallet(20.0)
            _snackbarMessage.value = "+$20.00 added to TiffinWallet"
        }
    }

    fun triggerPromoPushNotification() {
        viewModelScope.launch {
            repository.sendSpecialOfferNotification(
                title = "Flash Tiffin Offer: Free Gulab Jamun!",
                body = "Order any Daily Thali tonight and earn 2x Spice Points on TiffinDash.",
                pushEnabled = preferences.value.pushNotificationsEnabled
            )
            _snackbarMessage.value = "Special offer notification dispatched!"
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch { repository.markAllNotificationsRead() }
    }
}

class TiffinViewModelFactory(private val repository: TiffinRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return TiffinViewModel(repository) as T
    }
}
