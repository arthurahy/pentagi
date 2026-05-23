package com.jrockgym.app.data.repository

import androidx.lifecycle.LiveData
import com.jrockgym.app.data.database.dao.MemberDao
import com.jrockgym.app.data.database.entity.Member
import java.util.Calendar

class MemberRepository(private val memberDao: MemberDao) {

    val allMembers: LiveData<List<Member>> = memberDao.getAllMembers()
    val activeMembers: LiveData<List<Member>> = memberDao.getActiveMembers()
    val activeMemberCount: LiveData<Int> = memberDao.getActiveMemberCount()

    fun searchMembers(query: String) = memberDao.searchMembers(query)
    fun getMembersByType(type: String) = memberDao.getMembersByType(type)

    suspend fun getMemberById(id: Long) = memberDao.getMemberById(id)
    suspend fun getMemberByCode(code: String) = memberDao.getMemberByCode(code)

    suspend fun insertMember(member: Member): Long = memberDao.insertMember(member)
    suspend fun updateMember(member: Member) = memberDao.updateMember(member)
    suspend fun deleteMember(member: Member) = memberDao.deleteMember(member)
    suspend fun deactivateMember(id: Long) = memberDao.deactivateMember(id)

    suspend fun updateFaceEmbedding(id: Long, embedding: String) =
        memberDao.updateFaceEmbedding(id, embedding)

    suspend fun getMembersWithFaceData() = memberDao.getMembersWithFaceData()
    suspend fun getAllActiveMembersSync() = memberDao.getAllActiveMembersSync()
    suspend fun getRecentMembers(limit: Int = 10) = memberDao.getRecentMembers(limit)

    suspend fun getExpiringMembers(): List<Member> {
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val alertDate = today + (7L * 24 * 60 * 60 * 1000) // 7 days ahead
        return memberDao.getExpiringMembers(today, alertDate)
    }

    suspend fun getExpiredMembers(): List<Member> {
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        return memberDao.getExpiredMembers(today)
    }

    fun generateMemberCode(): String {
        val timestamp = System.currentTimeMillis()
        return "JR${timestamp % 1000000}".padStart(8, '0')
    }
}
