package com.jrockgym.app.data.database.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.jrockgym.app.data.database.entity.Member

@Dao
interface MemberDao {
    @Query("SELECT * FROM members ORDER BY fullName ASC")
    fun getAllMembers(): LiveData<List<Member>>

    @Query("SELECT * FROM members WHERE isActive = 1 ORDER BY fullName ASC")
    fun getActiveMembers(): LiveData<List<Member>>

    @Query("SELECT * FROM members WHERE id = :id")
    suspend fun getMemberById(id: Long): Member?

    @Query("SELECT * FROM members WHERE memberCode = :code LIMIT 1")
    suspend fun getMemberByCode(code: String): Member?

    @Query("SELECT * FROM members WHERE fullName LIKE '%' || :query || '%' OR memberCode LIKE '%' || :query || '%' OR phoneNumber LIKE '%' || :query || '%'")
    fun searchMembers(query: String): LiveData<List<Member>>

    @Query("SELECT * FROM members WHERE membershipEndDate > 0 AND membershipEndDate <= :alertDate AND membershipEndDate >= :today AND isActive = 1")
    suspend fun getExpiringMembers(today: Long, alertDate: Long): List<Member>

    @Query("SELECT * FROM members WHERE membershipEndDate < :today AND isActive = 1 AND membershipType != 'PER_VISIT'")
    suspend fun getExpiredMembers(today: Long): List<Member>

    @Query("SELECT COUNT(*) FROM members WHERE isActive = 1")
    fun getActiveMemberCount(): LiveData<Int>

    @Query("SELECT * FROM members WHERE membershipType = :type AND isActive = 1")
    fun getMembersByType(type: String): LiveData<List<Member>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: Member): Long

    @Update
    suspend fun updateMember(member: Member)

    @Delete
    suspend fun deleteMember(member: Member)

    @Query("UPDATE members SET isActive = 0 WHERE id = :id")
    suspend fun deactivateMember(id: Long)

    @Query("SELECT * FROM members WHERE isActive = 1")
    suspend fun getAllActiveMembersSync(): List<Member>

    @Query("UPDATE members SET faceEmbedding = :embedding, updatedAt = :time WHERE id = :id")
    suspend fun updateFaceEmbedding(id: Long, embedding: String, time: Long = System.currentTimeMillis())

    @Query("SELECT * FROM members WHERE faceEmbedding != '' AND isActive = 1")
    suspend fun getMembersWithFaceData(): List<Member>

    @Query("SELECT * FROM members ORDER BY createdAt DESC LIMIT :limit")
    suspend fun getRecentMembers(limit: Int = 10): List<Member>
}
