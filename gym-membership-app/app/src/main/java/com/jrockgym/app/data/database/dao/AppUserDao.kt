package com.jrockgym.app.data.database.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.jrockgym.app.data.database.entity.AppUser

@Dao
interface AppUserDao {
    @Query("SELECT * FROM app_users WHERE isActive = 1")
    fun getAllUsers(): LiveData<List<AppUser>>

    @Query("SELECT * FROM app_users WHERE username = :username AND isActive = 1 LIMIT 1")
    suspend fun getUserByUsername(username: String): AppUser?

    @Query("SELECT * FROM app_users WHERE id = :id")
    suspend fun getUserById(id: Long): AppUser?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: AppUser): Long

    @Update
    suspend fun updateUser(user: AppUser)

    @Query("UPDATE app_users SET isActive = 0 WHERE id = :id")
    suspend fun deactivateUser(id: Long)

    @Query("SELECT COUNT(*) FROM app_users WHERE role = 'ADMIN'")
    suspend fun getAdminCount(): Int
}
