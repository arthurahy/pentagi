package com.jrockgym.app.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.jrockgym.app.worker.ExpirationAlertWorker
import com.jrockgym.app.worker.SyncWorker

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            SyncWorker.scheduleNext(context)
            ExpirationAlertWorker.schedule(context)
        }
    }
}
