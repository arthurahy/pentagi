package com.jrockgym.app.ui.checkin

import android.app.Application
import androidx.lifecycle.*
import com.jrockgym.app.data.database.GymDatabase
import com.jrockgym.app.data.database.entity.CheckIn
import com.jrockgym.app.data.database.entity.Member
import com.jrockgym.app.data.repository.CheckInRepository
import com.jrockgym.app.data.repository.MemberRepository
import kotlinx.coroutines.launch

class CheckInViewModel(application: Application) : AndroidViewModel(application) {
    private val db = GymDatabase.getDatabase(application)
    private val memberRepo = MemberRepository(db.memberDao())
    private val checkInRepo = CheckInRepository(db.checkInDao())

    val currentlyCheckedIn = checkInRepo.currentlyCheckedIn

    private val todayBounds = checkInRepo.getTodayBounds()
    val todayCheckIns = checkInRepo.getCheckInsForDay(todayBounds.first, todayBounds.second)
    val todayVisitorCount = checkInRepo.getTodayVisitorCount(todayBounds.first, todayBounds.second)

    private val _searchResult = MutableLiveData<Member?>()
    val searchResult: LiveData<Member?> = _searchResult

    private val _checkInResult = MutableLiveData<String?>()
    val checkInResult: LiveData<String?> = _checkInResult

    fun searchMember(query: String) = viewModelScope.launch {
        val member = memberRepo.getMemberByCode(query)
            ?: memberRepo.getAllActiveMembersSync().firstOrNull {
                it.fullName.contains(query, ignoreCase = true) ||
                it.phoneNumber == query
            }
        _searchResult.postValue(member)
    }

    fun checkIn(member: Member, method: String = "MANUAL") = viewModelScope.launch {
        val existing = checkInRepo.getActiveCheckIn(member.id)
        if (existing != null) {
            _checkInResult.postValue("${member.fullName} sudah check-in, belum check-out")
            return@launch
        }
        val checkIn = CheckIn(
            memberId = member.id,
            memberCode = member.memberCode,
            memberName = member.fullName,
            checkInTime = System.currentTimeMillis(),
            method = method
        )
        checkInRepo.insertCheckIn(checkIn)
        _checkInResult.postValue("✓ ${member.fullName} berhasil check-in")
    }

    fun checkOut(checkIn: CheckIn) = viewModelScope.launch {
        checkInRepo.checkOut(checkIn.id)
        _checkInResult.postValue("✓ ${checkIn.memberName} berhasil check-out")
    }

    fun clearResult() { _checkInResult.value = null }
}
