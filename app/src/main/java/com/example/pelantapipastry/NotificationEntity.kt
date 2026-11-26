package com.example.pelantapipastry

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val message: String,
    val type: String, // "STOCK", "SALES", "INVENTORY"
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)
