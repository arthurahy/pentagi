package com.jrockgym.app.ui.members

import android.app.Application
import androidx.lifecycle.*
import com.jrockgym.app.data.database.GymDatabase
import com.jrockgym.app.data.database.entity.Member
import com.jrockgym.app.data.repository.MemberRepository
import com.jrockgym.app.util.DateUtils
import com.jrockgym.app.util.MembershipType
import kotlinx.coroutines.launch

class AddEditMemberViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = MemberRepository(GymDatabase.getDatabase(application).memberDao())

    private val _member = MutableLiveData<Member?>()
    val member: LiveData<Member?> = _member

    private val _saveResult = MutableLiveData<Result<Long>>()
    val saveResult: LiveData<Result<Long>> = _saveResult

    fun loadMember(id: Long) = viewModelScope.launch {
        _member.postValue(repo.getMemberById(id))
    }

    fun saveMember(
        memberId: Long?,
        fullName: String, phoneNumber: String, email: String,
        address: String, dateOfBirth: Long, gender: String,
        membershipType: String, membershipStartDate: Long, photoPath: String, notes: String
    ) = viewModelScope.launch {
        try {
            val now = System.currentTimeMillis()
            val fee = MembershipType.getFee(membershipType)
            val durationMonths = MembershipType.getDurationMonths(membershipType)
            val endDate = if (durationMonths > 0) DateUtils.addMonths(membershipStartDate, durationMonths) else 0L

            val member = if (memberId != null && memberId > 0) {
                val existing = repo.getMemberById(memberId)!!
                existing.copy(
                    fullName = fullName, phoneNumber = phoneNumber, email = email,
                    address = address, dateOfBirth = dateOfBirth, gender = gender,
                    membershipType = membershipType, membershipStartDate = membershipStartDate,
                    membershipEndDate = endDate, membershipFee = fee,
                    photoPath = photoPath, notes = notes, updatedAt = now
                )
            } else {
                Member(
                    memberCode = repo.generateMemberCode(),
                    fullName = fullName, phoneNumber = phoneNumber, email = email,
                    address = address, dateOfBirth = dateOfBirth, gender = gender,
                    membershipType = membershipType,
                    registrationDate = now, membershipStartDate = membershipStartDate,
                    membershipEndDate = endDate,
                    registrationFee = 50_000L, membershipFee = fee,
                    photoPath = photoPath, notes = notes
                )
            }
            val id = if (memberId != null && memberId > 0) {
                repo.updateMember(member)
                memberId
            } else {
                repo.insertMember(member)
            }
            _saveResult.postValue(Result.success(id))
        } catch (e: Exception) {
            _saveResult.postValue(Result.failure(e))
        }
    }
}
