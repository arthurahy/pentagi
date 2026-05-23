package com.jrockgym.app.ui.login

import android.app.Application
import androidx.lifecycle.*
import com.jrockgym.app.data.database.GymDatabase
import com.jrockgym.app.util.PasswordUtils
import com.jrockgym.app.util.SessionManager
import kotlinx.coroutines.launch

class LoginViewModel(application: Application) : AndroidViewModel(application) {
    private val db = GymDatabase.getDatabase(application)
    private val session = SessionManager(application)

    private val _loginResult = MutableLiveData<LoginResult>()
    val loginResult: LiveData<LoginResult> = _loginResult

    fun login(username: String, password: String) = viewModelScope.launch {
        if (username.isBlank() || password.isBlank()) {
            _loginResult.postValue(LoginResult(false, "Username dan password wajib diisi"))
            return@launch
        }
        val user = db.appUserDao().getUserByUsername(username)
        if (user == null || !PasswordUtils.verifyPassword(password, user.passwordHash)) {
            _loginResult.postValue(LoginResult(false, "Username atau password salah"))
            return@launch
        }
        session.isLoggedIn = true
        session.currentUserId = user.id
        session.currentUserName = user.username
        session.currentUserRole = user.role
        session.currentUserFullName = user.fullName
        _loginResult.postValue(LoginResult(true, "Berhasil login"))
    }

    data class LoginResult(val success: Boolean, val message: String)
}
