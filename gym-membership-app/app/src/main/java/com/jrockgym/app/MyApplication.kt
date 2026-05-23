package com.jrockgym.app

import android.app.Application
import com.jrockgym.app.data.database.GymDatabase
import com.jrockgym.app.worker.ExpirationAlertWorker
import com.jrockgym.app.worker.SyncWorker

class MyApplication : Application() {
    val database by lazy { GymDatabase.getDatabase(this) }

    override fun onCreate() {
        super.onCreate()
        SyncWorker.scheduleNext(this)
        ExpirationAlertWorker.schedule(this)
    }
}
