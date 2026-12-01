package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.R

class TiffinNotificationHelper(private val context: Context) {

    companion object {
        const val CHANNEL_ORDERS = "tiffindash_orders"
        const val CHANNEL_OFFERS = "tiffindash_offers"
    }

    init {
        ensureChannels()
    }

    private fun ensureChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val orderChannel = NotificationChannel(
                CHANNEL_ORDERS,
                "Order & Delivery Updates",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Real-time kitchen prep and courier delivery status alerts"
            }
            val offerChannel = NotificationChannel(
                CHANNEL_OFFERS,
                "Special Offers & Rewards",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "TiffinPass discounts and loyalty reward alerts"
            }
            manager.createNotificationChannel(orderChannel)
            manager.createNotificationChannel(offerChannel)
        }
    }

    fun postNotification(title: String, body: String, isOffer: Boolean = false) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val channelId = if (isOffer) CHANNEL_OFFERS else CHANNEL_ORDERS
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(if (isOffer) NotificationCompat.PRIORITY_DEFAULT else NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        runCatching {
            NotificationManagerCompat.from(context)
                .notify((System.currentTimeMillis() % 100000).toInt(), notification)
        }
    }
}
