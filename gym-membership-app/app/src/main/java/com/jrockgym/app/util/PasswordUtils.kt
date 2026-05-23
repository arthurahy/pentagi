package com.jrockgym.app.util

import java.security.MessageDigest
import java.security.SecureRandom
import android.util.Base64

object PasswordUtils {

    fun hashPassword(password: String): String {
        val salt = generateSalt()
        val hash = hash(password + salt)
        return "$salt:$hash"
    }

    fun verifyPassword(password: String, storedHash: String): Boolean {
        val parts = storedHash.split(":")
        if (parts.size != 2) return false
        val salt = parts[0]
        val expectedHash = parts[1]
        return hash(password + salt) == expectedHash
    }

    fun validatePasswordStrength(password: String): PasswordValidationResult {
        if (password.length < 12) {
            return PasswordValidationResult(false, "Password harus minimal 12 karakter")
        }
        if (!password.any { it.isUpperCase() }) {
            return PasswordValidationResult(false, "Password harus mengandung huruf kapital")
        }
        if (!password.any { it.isLowerCase() }) {
            return PasswordValidationResult(false, "Password harus mengandung huruf kecil")
        }
        if (!password.any { it.isDigit() }) {
            return PasswordValidationResult(false, "Password harus mengandung angka")
        }
        if (!password.any { !it.isLetterOrDigit() }) {
            return PasswordValidationResult(false, "Password harus mengandung karakter khusus")
        }
        val weakPasswords = listOf("password", "123456", "qwerty", "abc123", "password123")
        if (weakPasswords.any { password.lowercase().contains(it) }) {
            return PasswordValidationResult(false, "Password terlalu lemah")
        }
        return PasswordValidationResult(true, "Password valid")
    }

    private fun generateSalt(): String {
        val random = SecureRandom()
        val bytes = ByteArray(16)
        random.nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    private fun hash(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(input.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    data class PasswordValidationResult(val isValid: Boolean, val message: String)
}
