package com.example.myapplication.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String?,
    val body: String?,
    val data: String?, // JSON string for additional data
    val receivedAt: Long = System.currentTimeMillis()
)
