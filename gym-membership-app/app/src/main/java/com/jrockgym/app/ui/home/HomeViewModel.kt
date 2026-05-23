package com.jrockgym.app.ui.home

import android.app.Application
import androidx.lifecycle.*
import com.jrockgym.app.data.database.GymDatabase
import com.jrockgym.app.data.repository.CheckInRepository
import com.jrockgym.app.data.repository.MemberRepository
import com.jrockgym.app.util.DateUtils

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val db = GymDatabase.getDatabase(application)
    private val memberRepo = MemberRepository(db.memberDao())
    private val checkInRepo = CheckInRepository(db.checkInDao())

    val activeMemberCount = memberRepo.activeMemberCount

    private val todayBounds = checkInRepo.getTodayBounds()
    val todayVisitorCount = checkInRepo.getTodayVisitorCount(todayBounds.first, todayBounds.second)
    val currentlyInsideCount = checkInRepo.getCurrentlyInsideCount(todayBounds.first, todayBounds.second)
    val recentCheckIns = checkInRepo.recentCheckIns
}
