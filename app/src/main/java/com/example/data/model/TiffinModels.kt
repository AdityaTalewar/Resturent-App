package com.example.data.model

import androidx.annotation.DrawableRes
import com.example.localization.AppLanguage

enum class MenuCategory(val label: String) {
    ALL("All"),
    DAILY_THALIS("Daily Thalis"),
    HIGH_PROTEIN("High-Protein"),
    SOUTH_INDIAN("South Indian"),
    JAIN_PURE_VEG("Jain & Pure Veg"),
    BOWLS_WRAPS("Bowls & Wraps"),
    SWEETS_CHAI("Sweets & Chai")
}

enum class SpiceLevel(val label: String, val chilies: Int) {
    MILD("Mild", 1),
    MEDIUM("Medium", 2),
    HOT("Fiery", 3)
}

enum class DeliverySlot(val label: String, val window: String) {
    LUNCH_EXPRESS("Lunch Tiffin", "12:15 PM - 1:00 PM"),
    DINNER_WARM("Dinner Tiffin", "7:30 PM - 8:15 PM"),
    ASAP("Express Hot", "25 - 35 mins")
}

enum class OrderStatus(val stepIndex: Int) {
    CONFIRMED(0),
    COOKING(1),
    PACKED(2),
    OUT_FOR_DELIVERY(3),
    DELIVERED(4);

    fun next(): OrderStatus = when (this) {
        CONFIRMED -> COOKING
        COOKING -> PACKED
        PACKED -> OUT_FOR_DELIVERY
        OUT_FOR_DELIVERY -> DELIVERED
        DELIVERED -> DELIVERED
    }
}

enum class PaymentMethod(val label: String, val subtitle: String) {
    TIFFIN_WALLET("TiffinWallet", "Instant balance pay"),
    GOOGLE_PAY("Google Pay", "1-tap UPI / Card"),
    APPLE_PAY("Apple Pay", "Cross-platform wallet"),
    UPI("UPI Instant", "GPay / PhonePe / Paytm"),
    CARD("Credit / Debit Card", "Visa •••• 4829"),
    CASH_ON_DELIVERY("Cash on Delivery", "Pay courier at door")
}

enum class SubscriptionTier(
    val title: String,
    val monthlyPrice: Double,
    val discountPercent: Int,
    val pointsMultiplier: Int,
    val tagline: String
) {
    NONE("No Active Plan", 0.0, 0, 1, "Pay standard delivery & menu pricing"),
    LUNCH_SAVER("Lunch Saver Pass", 9.99, 10, 2, "10% off all tiffins + $0 delivery + 2x Spice Points"),
    ALL_DAY_FEAST("All-Day Feast Pro", 16.99, 18, 3, "18% off Lunch & Dinner + Priority courier + Free Chai Fridays")
}

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

data class Kitchen(
    val id: String,
    val name: String,
    val cuisine: String,
    val baseRating: Double,
    val baseReviewCount: Int,
    val deliveryMins: Int,
    val distanceKm: Double,
    val badge: String,
    val description: String,
    @DrawableRes val imageRes: Int,
    val mapX: Float,
    val mapY: Float
)

data class TiffinItem(
    val id: String,
    val kitchenId: String,
    val kitchenName: String,
    val name: String,
    val subtitle: String,
    val description: String,
    val priceUsd: Double,
    val calories: Int,
    val proteinGrams: Int,
    val prepMins: Int,
    val spiceLevel: SpiceLevel,
    val category: MenuCategory,
    val isPureVeg: Boolean,
    val isChefSpecial: Boolean = false,
    val rating: Double,
    @DrawableRes val imageRes: Int
)

data class CartEntry(
    val item: TiffinItem,
    val quantity: Int,
    val spicePreference: SpiceLevel = item.spiceLevel,
    val deliverySlot: DeliverySlot = DeliverySlot.ASAP,
    val extraRoti: Boolean = false
) {
    val lineTotal: Double
        get() = (item.priceUsd + if (extraRoti) 1.50 else 0.0) * quantity
}

data class LoyaltyRewardOption(
    val id: String,
    val title: String,
    val codePrefix: String,
    val discountAmount: Double,
    val pointsCost: Int,
    val description: String
)

data class UserPreferences(
    val isSignedIn: Boolean = false,
    val userName: String = "Aarav Sharma",
    val userEmail: String = "aarav@tiffindash.app",
    val authProvider: String = "Guest",
    val language: AppLanguage = AppLanguage.ENGLISH,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val highContrast: Boolean = false,
    val largeText: Boolean = false,
    val reduceMotion: Boolean = false,
    val pushNotificationsEnabled: Boolean = true,
    val loyaltyPoints: Int = 420,
    val walletBalance: Double = 38.50,
    val subscriptionTier: SubscriptionTier = SubscriptionTier.NONE,
    val deliveryAddress: String = "418 Saffron Terrace, Apt 4B"
)
