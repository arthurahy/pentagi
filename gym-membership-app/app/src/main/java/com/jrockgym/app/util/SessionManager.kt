package com.jrockgym.app.util

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("jrock_gym_session", Context.MODE_PRIVATE)

    var isLoggedIn: Boolean
        get() = prefs.getBoolean(KEY_LOGGED_IN, false)
        set(v) = prefs.edit().putBoolean(KEY_LOGGED_IN, v).apply()

    var currentUserId: Long
        get() = prefs.getLong(KEY_USER_ID, -1)
        set(v) = prefs.edit().putLong(KEY_USER_ID, v).apply()

    var currentUserName: String
        get() = prefs.getString(KEY_USERNAME, "") ?: ""
        set(v) = prefs.edit().putString(KEY_USERNAME, v).apply()

    var currentUserRole: String
        get() = prefs.getString(KEY_ROLE, "STAFF") ?: "STAFF"
        set(v) = prefs.edit().putString(KEY_ROLE, v).apply()

    var currentUserFullName: String
        get() = prefs.getString(KEY_FULL_NAME, "") ?: ""
        set(v) = prefs.edit().putString(KEY_FULL_NAME, v).apply()

    var sheetsSpreadsheetId: String
        get() = prefs.getString(KEY_SHEET_ID, "") ?: ""
        set(v) = prefs.edit().putString(KEY_SHEET_ID, v).apply()

    val isAdmin: Boolean get() = currentUserRole == "ADMIN"

    fun logout() {
        prefs.edit()
            .putBoolean(KEY_LOGGED_IN, false)
            .putLong(KEY_USER_ID, -1)
            .putString(KEY_USERNAME, "")
            .putString(KEY_ROLE, "STAFF")
            .putString(KEY_FULL_NAME, "")
            .apply()
    }

    companion object {
        private const val KEY_LOGGED_IN = "logged_in"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USERNAME = "username"
        private const val KEY_ROLE = "role"
        private const val KEY_FULL_NAME = "full_name"
        private const val KEY_SHEET_ID = "sheet_id"
    }
}
