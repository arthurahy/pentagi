package com.jrockgym.app.data.repository

import androidx.lifecycle.LiveData
import com.jrockgym.app.data.database.dao.CheckInDao
import com.jrockgym.app.data.database.entity.CheckIn
import java.util.Calendar

class CheckInRepository(private val checkInDao: CheckInDao) {

    val allCheckIns: LiveData<List<CheckIn>> = checkInDao.getAllCheckIns()
    val currentlyCheckedIn: LiveData<List<CheckIn>> = checkInDao.getCurrentlyCheckedIn()
    val recentCheckIns: LiveData<List<CheckIn>> = checkInDao.getRecentCheckIns()

    fun getCheckInsForDay(startOfDay: Long, endOfDay: Long) =
        checkInDao.getCheckInsForDay(startOfDay, endOfDay)

    fun getTodayVisitorCount(startOfDay: Long, endOfDay: Long) =
        checkInDao.getTodayVisitorCount(startOfDay, endOfDay)

    fun getCurrentlyInsideCount(startOfDay: Long, endOfDay: Long) =
        checkInDao.getCurrentlyInsideCount(startOfDay, endOfDay)

    suspend fun getActiveCheckIn(memberId: Long) = checkInDao.getActiveCheckIn(memberId)

    suspend fun insertCheckIn(checkIn: CheckIn): Long = checkInDao.insertCheckIn(checkIn)

    suspend fun checkOut(id: Long) = checkInDao.checkOut(id, System.currentTimeMillis())

    suspend fun getCheckInsInRange(from: Long, to: Long) = checkInDao.getCheckInsInRange(from, to)

    suspend fun getCheckInsForDaySync(startOfDay: Long, endOfDay: Long) =
        checkInDao.getCheckInsForDaySync(startOfDay, endOfDay)

    suspend fun getDailyVisitCount(startOfDay: Long, endOfDay: Long) =
        checkInDao.getDailyVisitCount(startOfDay, endOfDay)

    suspend fun getMemberCheckIns(memberId: Long, limit: Int = 50) =
        checkInDao.getMemberCheckIns(memberId, limit)

    fun getTodayBounds(): Pair<Long, Long> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val start = cal.timeInMillis
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        val end = cal.timeInMillis
        return Pair(start, end)
    }
}
