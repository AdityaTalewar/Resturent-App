package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.DeliveryDining
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.TiffinDatabase
import com.example.data.local.UserPreferencesStore
import com.example.data.model.Kitchen
import com.example.data.model.OrderStatus
import com.example.data.model.TiffinItem
import com.example.data.repository.TiffinRepository
import com.example.localization.stringsFor
import com.example.notifications.TiffinNotificationHelper
import com.example.ui.components.AuthScreen
import com.example.ui.components.CheckoutBottomSheet
import com.example.ui.components.DishDetailBottomSheet
import com.example.ui.components.FloatingCartBar
import com.example.ui.components.KitchenReviewsSheet
import com.example.ui.components.NotificationsSheet
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.MenuScreen
import com.example.ui.screens.RewardsAndPassScreen
import com.example.ui.screens.SupportChatScreen
import com.example.ui.screens.TrackingScreen
import com.example.ui.theme.TiffinDashTheme
import com.example.ui.viewmodel.TiffinViewModel
import com.example.ui.viewmodel.TiffinViewModelFactory

enum class AppTab {
    MENU, TRACK, REWARDS, SUPPORT, DASHBOARD
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = TiffinDatabase.getInstance(applicationContext)
        val prefsStore = UserPreferencesStore(applicationContext)
        val notificationHelper = TiffinNotificationHelper(applicationContext)
        val repository = TiffinRepository(db, prefsStore, notificationHelper)
        val vmFactory = TiffinViewModelFactory(repository)

        setContent {
            val vm: TiffinViewModel = viewModel(factory = vmFactory)
            val prefs by vm.preferences.collectAsStateWithLifecycle()
            val strings = remember(prefs.language) { stringsFor(prefs.language) }

            TiffinDashTheme(
                themeMode = prefs.themeMode,
                highContrast = prefs.highContrast,
                largeText = prefs.largeText,
                reduceMotion = prefs.reduceMotion
            ) {
                if (!prefs.isSignedIn) {
                    AuthScreen(
                        strings = strings,
                        currentLanguage = prefs.language,
                        initialName = prefs.userName,
                        onLanguageSelected = vm::setLanguage,
                        onSignIn = vm::signIn
                    )
                } else {
                    TiffinMainApp(vm = vm)
                }
            }
        }
    }
}

@Composable
private fun TiffinMainApp(vm: TiffinViewModel) {
    val context = LocalContext.current
    val prefs by vm.preferences.collectAsStateWithLifecycle()
    val strings = remember(prefs.language) { stringsFor(prefs.language) }

    val orders by vm.orders.collectAsStateWithLifecycle()
    val reviews by vm.reviews.collectAsStateWithLifecycle()
    val chatMessages by vm.chatMessages.collectAsStateWithLifecycle()
    val notifications by vm.notifications.collectAsStateWithLifecycle()
    val availableVouchers by vm.availableVouchers.collectAsStateWithLifecycle()
    val cart by vm.cart.collectAsStateWithLifecycle()
    val selectedCategory by vm.selectedCategory.collectAsStateWithLifecycle()
    val selectedKitchenId by vm.selectedKitchenId.collectAsStateWithLifecycle()
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val vegOnly by vm.vegOnly.collectAsStateWithLifecycle()
    val selectedPaymentMethod by vm.selectedPaymentMethod.collectAsStateWithLifecycle()
    val selectedVoucher by vm.selectedVoucher.collectAsStateWithLifecycle()
    val isAgentTyping by vm.isAgentTyping.collectAsStateWithLifecycle()
    val snackbarMessage by vm.snackbarMessage.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(AppTab.MENU) }
    var activeDishSheet by remember { mutableStateOf<TiffinItem?>(null) }
    var activeReviewsKitchen by remember { mutableStateOf<Kitchen?>(null) }
    var showCheckoutSheet by remember { mutableStateOf(false) }
    var showNotificationsSheet by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    // Request runtime notification permission on Android 13+
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            if (!granted) {
                vm.setPushNotifications(false)
            }
        }
    )

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && prefs.pushNotificationsEnabled) {
            val status = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            if (status != PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            vm.clearSnackbar()
        }
    }

    BackHandler(enabled = currentTab != AppTab.MENU) {
        currentTab = AppTab.MENU
    }

    val activeOrdersCount = orders.count { it.status != OrderStatus.DELIVERED.name }
    val unreadNotifications = notifications.count { !it.isRead }
    val cartItemCount = cart.sumOf { it.quantity }
    val cartSubtotal = cart.sumOf { it.lineTotal }

    val navItems = listOf(
        Triple(AppTab.MENU, strings.navMenu, Icons.Filled.RestaurantMenu to Icons.Outlined.RestaurantMenu),
        Triple(AppTab.TRACK, strings.navTrack, Icons.Filled.DeliveryDining to Icons.Outlined.DeliveryDining),
        Triple(AppTab.REWARDS, strings.navRewards, Icons.Filled.CardGiftcard to Icons.Outlined.CardGiftcard),
        Triple(AppTab.SUPPORT, strings.navSupport, Icons.Filled.Forum to Icons.Outlined.Forum),
        Triple(AppTab.DASHBOARD, strings.navDashboard, Icons.Filled.Person to Icons.Outlined.Person)
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(windowInsets = WindowInsets.navigationBars) {
                        navItems.forEach { (tab, label, icons) ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    NavTabIcon(
                                        tab = tab,
                                        icon = if (selected) icons.first else icons.second,
                                        label = label,
                                        activeOrdersCount = activeOrdersCount
                                    )
                                },
                                label = { Text(label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${tab.name}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail {
                        navItems.forEach { (tab, label, icons) ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    NavTabIcon(
                                        tab = tab,
                                        icon = if (selected) icons.first else icons.second,
                                        label = label,
                                        activeOrdersCount = activeOrdersCount
                                    )
                                },
                                label = { Text(label, maxLines = 1) },
                                modifier = Modifier.testTag("rail_${tab.name}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    Crossfade(
                        targetState = currentTab,
                        animationSpec = tween(durationMillis = if (prefs.reduceMotion) 0 else 220),
                        label = "tabCrossfade"
                    ) { tab ->
                        when (tab) {
                            AppTab.MENU -> MenuScreen(
                                prefs = prefs,
                                strings = strings,
                                searchQuery = searchQuery,
                                selectedCategory = selectedCategory,
                                selectedKitchenId = selectedKitchenId,
                                vegOnly = vegOnly,
                                unreadNotifications = unreadNotifications,
                                reviews = reviews,
                                onSearchChanged = vm::updateSearchQuery,
                                onCategorySelected = vm::selectCategory,
                                onKitchenToggle = vm::selectKitchen,
                                onVegOnlyToggle = vm::toggleVegOnly,
                                onOpenKitchenReviews = { activeReviewsKitchen = it },
                                onOpenDishDetail = { activeDishSheet = it },
                                onQuickAddDish = { vm.addToCart(it) },
                                onOpenNotifications = { showNotificationsSheet = true },
                                onGoToRewards = { currentTab = AppTab.REWARDS }
                            )

                            AppTab.TRACK -> TrackingScreen(
                                orders = orders,
                                strings = strings,
                                onAdvanceOrderStatus = vm::advanceOrderStatus,
                                onOpenSupport = { currentTab = AppTab.SUPPORT },
                                onBrowseMenu = { currentTab = AppTab.MENU }
                            )

                            AppTab.REWARDS -> RewardsAndPassScreen(
                                prefs = prefs,
                                vouchers = availableVouchers,
                                strings = strings,
                                onRedeemReward = vm::redeemReward,
                                onSelectSubscription = vm::setSubscriptionTier
                            )

                            AppTab.SUPPORT -> SupportChatScreen(
                                messages = chatMessages,
                                latestOrder = orders.firstOrNull(),
                                isAgentTyping = isAgentTyping,
                                strings = strings,
                                onSendMessage = vm::sendChatMessage
                            )

                            AppTab.DASHBOARD -> DashboardScreen(
                                prefs = prefs,
                                orders = orders,
                                strings = strings,
                                onTopUpWallet = vm::topUpWallet,
                                onReorder = { order ->
                                    vm.reorder(order)
                                    showCheckoutSheet = true
                                },
                                onRateKitchen = { activeReviewsKitchen = it },
                                onLanguageSelected = vm::setLanguage,
                                onThemeSelected = vm::setThemeMode,
                                onToggleHighContrast = vm::setHighContrast,
                                onToggleLargeText = vm::setLargeText,
                                onToggleReduceMotion = vm::setReduceMotion,
                                onTogglePushNotifications = vm::setPushNotifications,
                                onTriggerPromoAlert = vm::triggerPromoPushNotification,
                                onSignOut = vm::signOut
                            )
                        }
                    }

                    if (currentTab == AppTab.MENU || currentTab == AppTab.REWARDS) {
                        FloatingCartBar(
                            itemCount = cartItemCount,
                            subtotal = cartSubtotal,
                            strings = strings,
                            onOpenCart = { showCheckoutSheet = true },
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }
            }
        }
    }

    activeDishSheet?.let { dish ->
        DishDetailBottomSheet(
            item = dish,
            strings = strings,
            onDismiss = { activeDishSheet = null },
            onAddConfigured = { spice, slot, extraRoti ->
                vm.addToCart(dish, spicePreference = spice, deliverySlot = slot, extraRoti = extraRoti)
            }
        )
    }

    activeReviewsKitchen?.let { kitchen ->
        KitchenReviewsSheet(
            kitchen = kitchen,
            reviews = reviews,
            strings = strings,
            onSubmitReview = { rating, comment, dishName ->
                vm.submitReview(kitchen, rating, comment, dishName)
            },
            onDismiss = { activeReviewsKitchen = null }
        )
    }

    if (showCheckoutSheet) {
        CheckoutBottomSheet(
            cart = cart,
            prefs = prefs,
            vouchers = availableVouchers,
            selectedVoucher = selectedVoucher,
            selectedPaymentMethod = selectedPaymentMethod,
            strings = strings,
            onUpdateQuantity = vm::updateCartQuantity,
            onAddressChanged = vm::updateDeliveryAddress,
            onSelectPayment = vm::selectPaymentMethod,
            onSelectVoucher = vm::selectVoucher,
            onPlaceOrder = {
                vm.placeOrder {
                    showCheckoutSheet = false
                    currentTab = AppTab.TRACK
                }
            },
            onDismiss = { showCheckoutSheet = false }
        )
    }

    if (showNotificationsSheet) {
        NotificationsSheet(
            notifications = notifications,
            strings = strings,
            onMarkAllRead = vm::markAllNotificationsRead,
            onDismiss = { showNotificationsSheet = false }
        )
    }
}

@Composable
private fun NavTabIcon(
    tab: AppTab,
    icon: ImageVector,
    label: String,
    activeOrdersCount: Int
) {
    if (tab == AppTab.TRACK && activeOrdersCount > 0) {
        BadgedBox(badge = { Badge { Text("$activeOrdersCount") } }) {
            Icon(imageVector = icon, contentDescription = label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = label)
    }
}
