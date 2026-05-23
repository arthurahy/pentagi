package com.jrockgym.app.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.*
import com.jrockgym.app.MainActivity
import com.jrockgym.app.R
import com.jrockgym.app.data.database.GymDatabase
import com.jrockgym.app.data.repository.MemberRepository
import java.util.concurrent.TimeUnit

class ExpirationAlertWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val db = GymDatabase.getDatabase(applicationContext)
        val repo = MemberRepository(db.memberDao())

        val expiring = repo.getExpiringMembers()
        val expired = repo.getExpiredMembers()

        createNotificationChannel()

        if (expiring.isNotEmpty()) {
            showNotification(
                id = 1001,
                title = "Keanggotaan Akan Berakhir",
                message = "${expiring.size} member keanggotaannya akan berakhir dalam 7 hari ke depan"
            )
        }

        if (expired.isNotEmpty()) {
            showNotification(
                id = 1002,
                title = "Keanggotaan Sudah Berakhir",
                message = "${expired.size} member keanggotaannya sudah berakhir"
            )
        }

        return Result.success()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "J ROCK Gym Alerts",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifikasi keanggotaan gym"
            }
            val manager = applicationContext.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun showNotification(id: Int, title: String, message: String) {
        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(applicationContext).notify(id, notification)
        } catch (e: SecurityException) {
            // Permission not granted
        }
    }

    companion object {
        private const val CHANNEL_ID = "jrock_gym_alerts"
        const val WORK_NAME = "jrock_expiration_alert"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<ExpirationAlertWorker>(
                1, TimeUnit.DAYS
            )
                .setInitialDelay(1, TimeUnit.HOURS)
                .addTag(WORK_NAME)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
