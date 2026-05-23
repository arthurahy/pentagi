package com.jrockgym.app.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.jrockgym.app.data.database.dao.AppUserDao
import com.jrockgym.app.data.database.dao.CheckInDao
import com.jrockgym.app.data.database.dao.MemberDao
import com.jrockgym.app.data.database.entity.AppUser
import com.jrockgym.app.data.database.entity.CheckIn
import com.jrockgym.app.data.database.entity.Member
import com.jrockgym.app.util.PasswordUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [Member::class, CheckIn::class, AppUser::class],
    version = 1,
    exportSchema = false
)
abstract class GymDatabase : RoomDatabase() {
    abstract fun memberDao(): MemberDao
    abstract fun checkInDao(): CheckInDao
    abstract fun appUserDao(): AppUserDao

    companion object {
        @Volatile
        private var INSTANCE: GymDatabase? = null

        fun getDatabase(context: Context): GymDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GymDatabase::class.java,
                    "jrock_gym_database"
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Seed default admin user
                            CoroutineScope(Dispatchers.IO).launch {
                                INSTANCE?.appUserDao()?.insertUser(
                                    AppUser(
                                        username = "admin",
                                        passwordHash = PasswordUtils.hashPassword("Admin@JRock123"),
                                        role = "ADMIN",
                                        fullName = "Administrator"
                                    )
                                )
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
