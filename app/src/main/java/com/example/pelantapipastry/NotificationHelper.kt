package com.example.pelantapipastry

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object NotificationHelper {

    private const val CHANNEL_ID = "pastry_stock_channel"

    fun buatNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notification_channel_description)
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    // Helper utama: Simpan ke Room Database DAN Tampilkan System Notification
    fun saveAndShowNotification(
        context: Context,
        title: String,
        message: String,
        type: String, // "STOCK", "SALES", "INVENTORY"
        notificationId: Int = System.currentTimeMillis().toInt()
    ) {
        // 1. Simpan ke Room Database di background thread
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = AppDatabase.getDatabase(context)
                db.notificationDao().insertNotification(
                    NotificationEntity(
                        title = title,
                        message = message,
                        type = type,
                        timestamp = System.currentTimeMillis(),
                        isRead = false
                    )
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // 2. Tampilkan System Notification jika ada izin
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }

    // Backward compatibility wrapper
    fun tampilkanNotifikasiStok(
        context: Context,
        namaProduk: String,
        stok: Int,
        notificationId: Int
    ) {
        val title = context.getString(R.string.notification_stock_title)
        val message = context.getString(R.string.notification_stock_short, namaProduk, stok)
        saveAndShowNotification(context, title, message, "STOCK", notificationId)
    }
}
