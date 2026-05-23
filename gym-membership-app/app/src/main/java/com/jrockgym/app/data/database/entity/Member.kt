package com.jrockgym.app.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "members")
data class Member(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val memberCode: String,
    val fullName: String,
    val phoneNumber: String,
    val email: String = "",
    val address: String = "",
    val dateOfBirth: Long = 0,
    val gender: String = "L",
    val photoPath: String = "",
    val faceEmbedding: String = "",         // JSON array of float embeddings
    val membershipType: String,              // MONTHLY, THREE_MONTHS, YEARLY, PER_VISIT, PERSONAL_8, PERSONAL_1
    val registrationDate: Long,
    val membershipStartDate: Long,
    val membershipEndDate: Long,             // 0 for per-visit
    val registrationFee: Long = 50000,
    val membershipFee: Long,
    val isActive: Boolean = true,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
