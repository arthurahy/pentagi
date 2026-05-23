package com.jrockgym.app.data.database.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.jrockgym.app.data.database.entity.CheckIn

@Dao
interface CheckInDao {
    @Query("SELECT * FROM check_ins ORDER BY checkInTime DESC")
    fun getAllCheckIns(): LiveData<List<CheckIn>>

    @Query("SELECT * FROM check_ins WHERE checkInTime >= :startOfDay AND checkInTime <= :endOfDay ORDER BY checkInTime DESC")
    fun getCheckInsForDay(startOfDay: Long, endOfDay: Long): LiveData<List<CheckIn>>

    @Query("SELECT * FROM check_ins WHERE checkInTime >= :startOfDay AND checkInTime <= :endOfDay ORDER BY checkInTime DESC")
    suspend fun getCheckInsForDaySync(startOfDay: Long, endOfDay: Long): List<CheckIn>

    @Query("SELECT * FROM check_ins WHERE memberId = :memberId ORDER BY checkInTime DESC LIMIT :limit")
    suspend fun getMemberCheckIns(memberId: Long, limit: Int = 50): List<CheckIn>

    @Query("SELECT * FROM check_ins WHERE memberId = :memberId AND checkOutTime = 0 ORDER BY checkInTime DESC LIMIT 1")
    suspend fun getActiveCheckIn(memberId: Long): CheckIn?

    @Query("SELECT COUNT(DISTINCT memberId) FROM check_ins WHERE checkInTime >= :startOfDay AND checkInTime <= :endOfDay")
    fun getTodayVisitorCount(startOfDay: Long, endOfDay: Long): LiveData<Int>

    @Query("SELECT COUNT(*) FROM check_ins WHERE checkInTime >= :startOfDay AND checkInTime <= :endOfDay AND checkOutTime = 0")
    fun getCurrentlyInsideCount(startOfDay: Long, endOfDay: Long): LiveData<Int>

    @Query("SELECT * FROM check_ins WHERE checkOutTime = 0 ORDER BY checkInTime ASC")
    fun getCurrentlyCheckedIn(): LiveData<List<CheckIn>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCheckIn(checkIn: CheckIn): Long

    @Update
    suspend fun updateCheckIn(checkIn: CheckIn)

    @Query("UPDATE check_ins SET checkOutTime = :checkOutTime WHERE id = :id")
    suspend fun checkOut(id: Long, checkOutTime: Long)

    @Query("SELECT * FROM check_ins WHERE checkInTime >= :from AND checkInTime <= :to ORDER BY checkInTime ASC")
    suspend fun getCheckInsInRange(from: Long, to: Long): List<CheckIn>

    @Query("SELECT COUNT(*) FROM check_ins WHERE checkInTime >= :startOfDay AND checkInTime <= :endOfDay")
    suspend fun getDailyVisitCount(startOfDay: Long, endOfDay: Long): Int

    @Query("SELECT * FROM check_ins ORDER BY checkInTime DESC LIMIT :limit")
    fun getRecentCheckIns(limit: Int = 20): LiveData<List<CheckIn>>
}
