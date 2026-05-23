package com.jrockgym.app.util

import android.content.Context
import android.util.Log
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import com.google.api.services.sheets.v4.Sheets
import com.google.api.services.sheets.v4.model.*
import com.google.auth.http.HttpCredentialsAdapter
import com.google.auth.oauth2.ServiceAccountCredentials
import com.jrockgym.app.data.database.entity.CheckIn
import com.jrockgym.app.data.database.entity.Member
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStream

object GoogleSheetsHelper {
    private const val TAG = "GoogleSheetsHelper"
    private const val APP_NAME = "JRock Gym Management"
    private val SCOPES = listOf("https://www.googleapis.com/auth/spreadsheets")

    // Load credentials from assets/service_account.json
    private fun getCredentials(context: Context): ServiceAccountCredentials? {
        return try {
            val inputStream: InputStream = context.assets.open("service_account.json")
            ServiceAccountCredentials.fromStream(inputStream).createScoped(SCOPES)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load service account credentials", e)
            null
        }
    }

    private fun getSheetsService(context: Context): Sheets? {
        val credentials = getCredentials(context) ?: return null
        return Sheets.Builder(
            GoogleNetHttpTransport.newTrustedTransport(),
            GsonFactory.getDefaultInstance(),
            HttpCredentialsAdapter(credentials)
        ).setApplicationName(APP_NAME).build()
    }

    suspend fun syncToSheets(
        context: Context,
        spreadsheetId: String,
        members: List<Member>,
        checkIns: List<CheckIn>,
        syncDate: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val service = getSheetsService(context)
                ?: return@withContext Result.failure(Exception("Tidak dapat terhubung ke Google Sheets"))

            ensureSheets(service, spreadsheetId)
            writeMembershipSheet(service, spreadsheetId, members)
            writeDailyCheckInSheet(service, spreadsheetId, checkIns, syncDate)
            writeSummarySheet(service, spreadsheetId, members, checkIns, syncDate)

            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Sync failed", e)
            Result.failure(e)
        }
    }

    private fun ensureSheets(service: Sheets, spreadsheetId: String) {
        val spreadsheet = service.spreadsheets().get(spreadsheetId).execute()
        val existingTitles = spreadsheet.sheets.map { it.properties.title }
        val needed = listOf("Keanggotaan", "Absensi Harian", "Ringkasan")
        val requests = needed
            .filter { it !in existingTitles }
            .map { title ->
                Request().setAddSheet(
                    AddSheetRequest().setProperties(SheetProperties().setTitle(title))
                )
            }
        if (requests.isNotEmpty()) {
            service.spreadsheets().batchUpdate(
                spreadsheetId,
                BatchUpdateSpreadsheetRequest().setRequests(requests)
            ).execute()
        }
    }

    private fun writeMembershipSheet(service: Sheets, spreadsheetId: String, members: List<Member>) {
        val headers = listOf(listOf(
            "Kode", "Nama", "No. HP", "Email", "Jenis Kelamin",
            "Jenis Keanggotaan", "Tgl Daftar", "Berlaku Mulai", "Berlaku Sampai",
            "Biaya Daftar", "Biaya Keanggotaan", "Status"
        ))
        val rows = members.map { m ->
            listOf(
                m.memberCode, m.fullName, m.phoneNumber, m.email,
                if (m.gender == "L") "Laki-laki" else "Perempuan",
                MembershipType.getDisplayName(m.membershipType),
                DateUtils.formatDate(m.registrationDate),
                DateUtils.formatDate(m.membershipStartDate),
                if (m.membershipEndDate == 0L) "Seumur hidup" else DateUtils.formatDate(m.membershipEndDate),
                CurrencyUtils.format(m.registrationFee),
                CurrencyUtils.format(m.membershipFee),
                if (m.isActive) "Aktif" else "Tidak Aktif"
            )
        }
        val data = (headers + rows).map { row ->
            RowData().setValues(row.map { cell ->
                CellData().setUserEnteredValue(ExtendedValue().setStringValue(cell.toString()))
            })
        }
        service.spreadsheets().values().update(
            spreadsheetId, "Keanggotaan!A1",
            ValueRange().setValues(headers + rows)
        ).setValueInputOption("RAW").execute()
    }

    private fun writeDailyCheckInSheet(
        service: Sheets,
        spreadsheetId: String,
        checkIns: List<CheckIn>,
        date: String
    ) {
        val headers = listOf(listOf("Tanggal", "Kode Member", "Nama", "Jam Masuk", "Jam Keluar", "Durasi", "Metode"))
        val rows = checkIns.map { c ->
            listOf(
                date, c.memberCode, c.memberName,
                DateUtils.formatTime(c.checkInTime),
                DateUtils.formatTime(c.checkOutTime),
                DateUtils.formatDuration(c.checkInTime, c.checkOutTime),
                c.method
            )
        }
        service.spreadsheets().values().update(
            spreadsheetId, "Absensi Harian!A1",
            ValueRange().setValues(headers + rows)
        ).setValueInputOption("RAW").execute()
    }

    private fun writeSummarySheet(
        service: Sheets, spreadsheetId: String,
        members: List<Member>, checkIns: List<CheckIn>, date: String
    ) {
        val activeCount = members.count { it.isActive }
        val todayCount = checkIns.size
        val stillInside = checkIns.count { it.checkOutTime == 0L }
        val data = listOf(
            listOf("Ringkasan per $date"),
            listOf("Total Member Aktif", activeCount.toString()),
            listOf("Kunjungan Hari Ini", todayCount.toString()),
            listOf("Masih di Dalam Gym", stillInside.toString()),
            listOf(""),
            listOf("Distribusi Keanggotaan"),
            listOf("Bulanan", members.count { it.membershipType == MembershipType.MONTHLY && it.isActive }.toString()),
            listOf("3 Bulan", members.count { it.membershipType == MembershipType.THREE_MONTHS && it.isActive }.toString()),
            listOf("1 Tahun", members.count { it.membershipType == MembershipType.YEARLY && it.isActive }.toString()),
            listOf("Per Datang", members.count { it.membershipType == MembershipType.PER_VISIT && it.isActive }.toString()),
            listOf("Personal Training 8 Sesi", members.count { it.membershipType == MembershipType.PERSONAL_8 && it.isActive }.toString()),
            listOf("Personal Training 1 Sesi", members.count { it.membershipType == MembershipType.PERSONAL_1 && it.isActive }.toString()),
        )
        service.spreadsheets().values().update(
            spreadsheetId, "Ringkasan!A1",
            ValueRange().setValues(data)
        ).setValueInputOption("RAW").execute()
    }
}
