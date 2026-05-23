package com.jrockgym.app.data.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "check_ins",
    foreignKeys = [
        ForeignKey(
            entity = Member::class,
            parentColumns = ["id"],
            childColumns = ["memberId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("memberId"), Index("checkInTime")]
)
data class CheckIn(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val memberId: Long,
    val memberCode: String,
    val memberName: String,
    val checkInTime: Long,
    val checkOutTime: Long = 0,             // 0 = not checked out yet
    val method: String = "MANUAL",          // MANUAL, FACE, QR
    val notes: String = ""
)
