package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderCode: String,
    val kitchenId: String,
    val kitchenName: String,
    val itemsSummary: String,
    val firstItemId: String,
    val totalPaid: Double,
    val discountSaved: Double,
    val paymentMethod: String,
    val status: String,
    val deliverySlot: String,
    val deliveryAddress: String,
    val driverName: String,
    val driverRating: Double,
    val etaMinutes: Int,
    val routeProgress: Float,
    val pointsEarned: Int,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "reviews")
data class ReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val kitchenId: String,
    val kitchenName: String,
    val authorName: String,
    val rating: Int,
    val comment: String,
    val dishName: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val senderRole: String, // "USER" or "AGENT"
    val text: String,
    val orderCodeRef: String? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val body: String,
    val category: String, // "ORDER", "OFFER", "REWARD"
    val isRead: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "redeemed_vouchers")
data class RedeemedVoucherEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val rewardId: String,
    val code: String,
    val title: String,
    val discountAmount: Double,
    val isUsed: Boolean = false,
    val redeemedAtMillis: Long = System.currentTimeMillis()
)
