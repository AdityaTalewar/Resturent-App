package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.SubscriptionTier
import com.example.data.model.ThemeMode
import com.example.data.model.UserPreferences
import com.example.localization.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "tiffindash_prefs")

class UserPreferencesStore(private val context: Context) {

    private object Keys {
        val IS_SIGNED_IN = booleanPreferencesKey("is_signed_in")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val AUTH_PROVIDER = stringPreferencesKey("auth_provider")
        val LANGUAGE = stringPreferencesKey("language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        val LARGE_TEXT = booleanPreferencesKey("large_text")
        val REDUCE_MOTION = booleanPreferencesKey("reduce_motion")
        val PUSH_NOTIFICATIONS = booleanPreferencesKey("push_notifications")
        val LOYALTY_POINTS = intPreferencesKey("loyalty_points")
        val WALLET_BALANCE = doublePreferencesKey("wallet_balance")
        val SUBSCRIPTION_TIER = stringPreferencesKey("subscription_tier")
        val DELIVERY_ADDRESS = stringPreferencesKey("delivery_address")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            isSignedIn = prefs[Keys.IS_SIGNED_IN] ?: false,
            userName = prefs[Keys.USER_NAME] ?: "Aarav Sharma",
            userEmail = prefs[Keys.USER_EMAIL] ?: "aarav@tiffindash.app",
            authProvider = prefs[Keys.AUTH_PROVIDER] ?: "Guest",
            language = prefs[Keys.LANGUAGE]?.let { code ->
                AppLanguage.entries.firstOrNull { it.name == code }
            } ?: AppLanguage.ENGLISH,
            themeMode = prefs[Keys.THEME_MODE]?.let { mode ->
                ThemeMode.entries.firstOrNull { it.name == mode }
            } ?: ThemeMode.SYSTEM,
            highContrast = prefs[Keys.HIGH_CONTRAST] ?: false,
            largeText = prefs[Keys.LARGE_TEXT] ?: false,
            reduceMotion = prefs[Keys.REDUCE_MOTION] ?: false,
            pushNotificationsEnabled = prefs[Keys.PUSH_NOTIFICATIONS] ?: true,
            loyaltyPoints = prefs[Keys.LOYALTY_POINTS] ?: 420,
            walletBalance = prefs[Keys.WALLET_BALANCE] ?: 38.50,
            subscriptionTier = prefs[Keys.SUBSCRIPTION_TIER]?.let { tier ->
                SubscriptionTier.entries.firstOrNull { it.name == tier }
            } ?: SubscriptionTier.NONE,
            deliveryAddress = prefs[Keys.DELIVERY_ADDRESS] ?: "418 Saffron Terrace, Apt 4B"
        )
    }

    suspend fun signIn(name: String, email: String, provider: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_SIGNED_IN] = true
            prefs[Keys.USER_NAME] = name.ifBlank { "Aarav Sharma" }
            prefs[Keys.USER_EMAIL] = email.ifBlank { "guest@tiffindash.app" }
            prefs[Keys.AUTH_PROVIDER] = provider
        }
    }

    suspend fun signOut() {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_SIGNED_IN] = false
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun setThemeMode(themeMode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = themeMode.name }
    }

    suspend fun setHighContrast(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HIGH_CONTRAST] = enabled }
    }

    suspend fun setLargeText(enabled: Boolean) {
        context.dataStore.edit { it[Keys.LARGE_TEXT] = enabled }
    }

    suspend fun setReduceMotion(enabled: Boolean) {
        context.dataStore.edit { it[Keys.REDUCE_MOTION] = enabled }
    }

    suspend fun setPushNotifications(enabled: Boolean) {
        context.dataStore.edit { it[Keys.PUSH_NOTIFICATIONS] = enabled }
    }

    suspend fun updateDeliveryAddress(address: String) {
        context.dataStore.edit { it[Keys.DELIVERY_ADDRESS] = address }
    }

    suspend fun updateLoyaltyPoints(delta: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.LOYALTY_POINTS] ?: 420
            prefs[Keys.LOYALTY_POINTS] = (current + delta).coerceAtLeast(0)
        }
    }

    suspend fun updateWalletBalance(delta: Double) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.WALLET_BALANCE] ?: 38.50
            prefs[Keys.WALLET_BALANCE] = (current + delta).coerceAtLeast(0.0)
        }
    }

    suspend fun setSubscriptionTier(tier: SubscriptionTier) {
        context.dataStore.edit { it[Keys.SUBSCRIPTION_TIER] = tier.name }
    }
}
