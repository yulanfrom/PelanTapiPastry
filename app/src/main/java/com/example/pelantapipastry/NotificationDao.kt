package com.example.pelantapipastry

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getAllNotifications(): List<NotificationEntity>

    @Query("SELECT COUNT(*) FROM notifications WHERE isRead = 0")
    fun getUnreadCount(): Int

    @Insert
    fun insertNotification(notification: NotificationEntity): Long

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    fun markAsRead(id: Long): Int

    @Query("UPDATE notifications SET isRead = 1")
    fun markAllAsRead(): Int

    @Query("DELETE FROM notifications")
    fun clearAll(): Int
}
