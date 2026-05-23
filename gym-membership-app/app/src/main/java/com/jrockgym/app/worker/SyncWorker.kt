package com.jrockgym.app.worker

import android.content.Context
import android.util.Log
import androidx.work.*
import com.jrockgym.app.data.database.GymDatabase
import com.jrockgym.app.util.DateUtils
import com.jrockgym.app.util.GoogleSheetsHelper
import com.jrockgym.app.util.SessionManager
import java.util.Calendar
import java.util.concurrent.TimeUnit

class SyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val context = applicationContext
        val session = SessionManager(context)
        val spreadsheetId = session.sheetsSpreadsheetId

        if (spreadsheetId.isBlank()) {
            Log.w(TAG, "No spreadsheet ID configured, skipping sync")
            scheduleNext(context)
            return Result.success()
        }

        if (DateUtils.isSunday()) {
            Log.i(TAG, "Sunday - skipping sync")
            scheduleNext(context)
            return Result.success()
        }

        return try {
            val db = GymDatabase.getDatabase(context)
            val members = db.memberDao().getAllActiveMembersSync()
            val (startOfDay, endOfDay) = DateUtils.startOfDay() to DateUtils.endOfDay()
            val checkIns = db.checkInDao().getCheckInsForDaySync(startOfDay, endOfDay)
            val dateStr = DateUtils.formatIso(System.currentTimeMillis())

            val result = GoogleSheetsHelper.syncToSheets(context, spreadsheetId, members, checkIns, dateStr)

            if (result.isSuccess) {
                Log.i(TAG, "Sync successful for $dateStr")
                scheduleNext(context)
                Result.success()
            } else {
                Log.e(TAG, "Sync failed: ${result.exceptionOrNull()?.message}")
                scheduleNext(context)
                Result.retry()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Sync error", e)
            scheduleNext(context)
            Result.retry()
        }
    }

    companion object {
        private const val TAG = "SyncWorker"
        const val WORK_NAME = "jrock_daily_sync"

        fun scheduleNext(context: Context) {
            val delayMs = DateUtils.millisUntilNextSyncTime(20, 15)
            val request = OneTimeWorkRequestBuilder<SyncWorker>()
                .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .addTag(WORK_NAME)
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                request
            )
            Log.i(TAG, "Next sync scheduled in ${delayMs / 60000} minutes")
        }

        fun scheduleImmediate(context: Context) {
            val request = OneTimeWorkRequestBuilder<SyncWorker>()
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .addTag("$WORK_NAME.immediate")
                .build()
            WorkManager.getInstance(context).enqueue(request)
        }
    }
}
