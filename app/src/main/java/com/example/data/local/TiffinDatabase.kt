package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod

@Database(
    entities = [
        OrderEntity::class,
        ReviewEntity::class,
        ChatMessageEntity::class,
        NotificationEntity::class,
        RedeemedVoucherEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class TiffinDatabase : RoomDatabase() {
    abstract fun orderDao(): OrderDao
    abstract fun reviewDao(): ReviewDao
    abstract fun chatDao(): ChatDao
    abstract fun notificationDao(): NotificationDao
    abstract fun voucherDao(): VoucherDao

    companion object {
        @Volatile
        private var INSTANCE: TiffinDatabase? = null

        fun getInstance(context: Context): TiffinDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TiffinDatabase::class.java,
                    "tiffindash_local.db"
                ).build().also { INSTANCE = it }
            }
        }

        suspend fun seedIfEmpty(db: TiffinDatabase) {
            val now = System.currentTimeMillis()
            if (db.reviewDao().countReviews() == 0) {
                val seedReviews = listOf(
                    ReviewEntity(
                        kitchenId = "k_saffron",
                        kitchenName = "Saffron & Brass Dabba Co.",
                        authorName = "Meera V.",
                        rating = 5,
                        comment = "The Royal Maharaja Paneer Dabba stayed piping hot for 40 minutes! Dal makhani tastes truly slow-simmered.",
                        dishName = "Royal Maharaja Paneer Dabba",
                        createdAtMillis = now - 86_400_000L * 3
                    ),
                    ReviewEntity(
                        kitchenId = "k_rasoi",
                        kitchenName = "Grandma's Homestyle Rasoi",
                        authorName = "Rohan P.",
                        rating = 5,
                        comment = "Authentic Satvik Jain thali without feeling oily. My parents love the bhakri and thecha combo!",
                        dishName = "Satvik Jain Homestyle Thali",
                        createdAtMillis = now - 86_400_000L * 2
                    ),
                    ReviewEntity(
                        kitchenId = "k_fitthali",
                        kitchenName = "FitThali Macro Kitchen",
                        authorName = "Elena G.",
                        rating = 5,
                        comment = "46g protein and actually tastes like homemade food. Macro breakdown is super helpful after workouts.",
                        dishName = "Tandoori Skewer & Moong Protein Box",
                        createdAtMillis = now - 86_400_000L * 5
                    ),
                    ReviewEntity(
                        kitchenId = "k_dakshin",
                        kitchenName = "Dakshin Spice Kitchen",
                        authorName = "Karthik S.",
                        rating = 5,
                        comment = "Ghee podi mini idlis arrived in 19 minutes flat. Sambar aroma filled my whole desk!",
                        dishName = "Ghee Podi Mini Idli & Vada Tiffin",
                        createdAtMillis = now - 86_400_000L
                    )
                )
                seedReviews.forEach { db.reviewDao().insertReview(it) }
            }

            if (db.orderDao().countOrders() == 0) {
                db.orderDao().insertOrder(
                    OrderEntity(
                        orderCode = "TD-4089",
                        kitchenId = "k_saffron",
                        kitchenName = "Saffron & Brass Dabba Co.",
                        itemsSummary = "1x Royal Maharaja Paneer Dabba, 1x Masala Chai Flask",
                        firstItemId = "m_1",
                        totalPaid = 15.80,
                        discountSaved = 4.68,
                        paymentMethod = PaymentMethod.GOOGLE_PAY.label,
                        status = OrderStatus.OUT_FOR_DELIVERY.name,
                        deliverySlot = "Express Hot",
                        deliveryAddress = "418 Saffron Terrace, Apt 4B",
                        driverName = "Rajesh Kumar",
                        driverRating = 4.9,
                        etaMinutes = 8,
                        routeProgress = 0.62f,
                        pointsEarned = 32,
                        createdAtMillis = now - 12 * 60_000L
                    )
                )
                db.orderDao().insertOrder(
                    OrderEntity(
                        orderCode = "TD-4021",
                        kitchenId = "k_rasoi",
                        kitchenName = "Grandma's Homestyle Rasoi",
                        itemsSummary = "1x Satvik Jain Homestyle Thali",
                        firstItemId = "m_7",
                        totalPaid = 10.79,
                        discountSaved = 3.20,
                        paymentMethod = PaymentMethod.TIFFIN_WALLET.label,
                        status = OrderStatus.DELIVERED.name,
                        deliverySlot = "Lunch Tiffin",
                        deliveryAddress = "418 Saffron Terrace, Apt 4B",
                        driverName = "Vikram Patel",
                        driverRating = 4.8,
                        etaMinutes = 0,
                        routeProgress = 1.0f,
                        pointsEarned = 22,
                        createdAtMillis = now - 86_400_000L * 4
                    )
                )
                db.orderDao().insertOrder(
                    OrderEntity(
                        orderCode = "TD-3974",
                        kitchenId = "k_fitthali",
                        kitchenName = "FitThali Macro Kitchen",
                        itemsSummary = "1x Tandoori Skewer & Moong Protein Box",
                        firstItemId = "m_4",
                        totalPaid = 14.39,
                        discountSaved = 3.60,
                        paymentMethod = PaymentMethod.APPLE_PAY.label,
                        status = OrderStatus.DELIVERED.name,
                        deliverySlot = "Dinner Tiffin",
                        deliveryAddress = "418 Saffron Terrace, Apt 4B",
                        driverName = "Anil Verma",
                        driverRating = 4.9,
                        etaMinutes = 0,
                        routeProgress = 1.0f,
                        pointsEarned = 30,
                        createdAtMillis = now - 86_400_000L * 9
                    )
                )
            }

            if (db.chatDao().countMessages() == 0) {
                db.chatDao().insertMessage(
                    ChatMessageEntity(
                        senderRole = "AGENT",
                        text = "Namaste! Welcome to TiffinDash Care. I can help track order #TD-4089, adjust spice notes, or assist with TiffinPass plans.",
                        orderCodeRef = "TD-4089",
                        createdAtMillis = now - 300_000L
                    )
                )
            }

            if (db.notificationDao().countNotifications() == 0) {
                db.notificationDao().insertNotification(
                    NotificationEntity(
                        title = "Order #TD-4089 On The Way",
                        body = "Rajesh Kumar picked up your hot dabba from Saffron & Brass. Arriving in ~8 mins.",
                        category = "ORDER",
                        isRead = false,
                        createdAtMillis = now - 180_000L
                    )
                )
                db.notificationDao().insertNotification(
                    NotificationEntity(
                        title = "TiffinPass Special Offer",
                        body = "Save up to 18% every day + $0 delivery with All-Day Feast Pro.",
                        category = "OFFER",
                        isRead = false,
                        createdAtMillis = now - 3_600_000L
                    )
                )
            }
        }
    }
}
