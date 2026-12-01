package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY createdAtMillis DESC")
    fun observeAllOrders(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE id = :id LIMIT 1")
    suspend fun getOrderById(id: Long): OrderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity): Long

    @Query("UPDATE orders SET status = :status, etaMinutes = :etaMinutes, routeProgress = :routeProgress WHERE id = :orderId")
    suspend fun updateOrderTracking(orderId: Long, status: String, etaMinutes: Int, routeProgress: Float)

    @Query("SELECT COUNT(*) FROM orders")
    suspend fun countOrders(): Int
}

@Dao
interface ReviewDao {
    @Query("SELECT * FROM reviews ORDER BY createdAtMillis DESC")
    fun observeAllReviews(): Flow<List<ReviewEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: ReviewEntity)

    @Query("SELECT COUNT(*) FROM reviews")
    suspend fun countReviews(): Int
}

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_messages ORDER BY createdAtMillis ASC")
    fun observeMessages(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity)

    @Query("SELECT COUNT(*) FROM chat_messages")
    suspend fun countMessages(): Int
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY createdAtMillis DESC")
    fun observeNotifications(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllRead()

    @Query("SELECT COUNT(*) FROM notifications")
    suspend fun countNotifications(): Int
}

@Dao
interface VoucherDao {
    @Query("SELECT * FROM redeemed_vouchers WHERE isUsed = 0 ORDER BY redeemedAtMillis DESC")
    fun observeAvailableVouchers(): Flow<List<RedeemedVoucherEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVoucher(voucher: RedeemedVoucherEntity)

    @Query("UPDATE redeemed_vouchers SET isUsed = 1 WHERE id = :id")
    suspend fun markVoucherUsed(id: Long)
}
