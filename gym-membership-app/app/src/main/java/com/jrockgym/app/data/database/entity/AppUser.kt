package com.jrockgym.app.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_users")
data class AppUser(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val username: String,
    val passwordHash: String,
    val role: String = "STAFF",             // ADMIN, STAFF
    val fullName: String,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
