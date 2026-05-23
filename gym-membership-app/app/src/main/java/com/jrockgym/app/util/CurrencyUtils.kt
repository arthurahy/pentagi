package com.jrockgym.app.util

import java.text.NumberFormat
import java.util.Locale

object CurrencyUtils {
    private val formatter = NumberFormat.getInstance(Locale("id", "ID"))

    fun format(amount: Long): String = "Rp ${formatter.format(amount)}"

    fun formatShort(amount: Long): String {
        return when {
            amount >= 1_000_000 -> "Rp ${amount / 1_000_000}jt"
            amount >= 1_000 -> "Rp ${amount / 1_000}rb"
            else -> "Rp $amount"
        }
    }
}

object MembershipType {
    const val MONTHLY = "MONTHLY"
    const val THREE_MONTHS = "THREE_MONTHS"
    const val YEARLY = "YEARLY"
    const val PER_VISIT = "PER_VISIT"
    const val PERSONAL_8 = "PERSONAL_8"
    const val PERSONAL_1 = "PERSONAL_1"

    fun getDisplayName(type: String): String = when (type) {
        MONTHLY -> "Bulanan"
        THREE_MONTHS -> "3 Bulan"
        YEARLY -> "1 Tahun"
        PER_VISIT -> "Insidentil / Per Datang"
        PERSONAL_8 -> "Personal Training 8 Sesi"
        PERSONAL_1 -> "Personal Training 1 Sesi"
        else -> type
    }

    fun getFee(type: String): Long = when (type) {
        MONTHLY -> 200_000L
        THREE_MONTHS -> 500_000L
        YEARLY -> 1_600_000L
        PER_VISIT -> 30_000L
        PERSONAL_8 -> 1_000_000L
        PERSONAL_1 -> 150_000L
        else -> 0L
    }

    fun getDurationMonths(type: String): Int = when (type) {
        MONTHLY -> 1
        THREE_MONTHS -> 3
        YEARLY -> 12
        PER_VISIT -> 0
        PERSONAL_8 -> 1
        PERSONAL_1 -> 0
        else -> 0
    }

    fun all() = listOf(MONTHLY, THREE_MONTHS, YEARLY, PER_VISIT, PERSONAL_8, PERSONAL_1)
}
