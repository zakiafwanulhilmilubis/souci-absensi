package com.example.souci_absensi.data.utils

import android.content.Context
import androidx.core.content.edit

class SessionManager(context: Context) {

    companion object {
        const val KEY_REMEMBER_ME = "REMEMBER_ME"
        const val KEY_USERNAME = "USERNAME"
    }

    private val prefs =
        context.getSharedPreferences("AUTH_PREF", Context.MODE_PRIVATE)

    fun saveToken(token: String) {
        prefs.edit { putString("TOKEN", token) }
    }

    fun getToken(): String? {
        return prefs.getString("TOKEN", null)
    }

    fun logout() {
        val remember = getBoolean(KEY_REMEMBER_ME)
        val username = getString(KEY_USERNAME)

        prefs.edit { clear() }

        // restore kalau remember aktif
        if (remember) {
            saveBoolean(KEY_REMEMBER_ME, true)
            username?.let { saveString(KEY_USERNAME, it) }
        }
    }

    fun saveBoolean(key: String, value: Boolean) {
        prefs.edit { putBoolean(key, value) }
    }

    fun getBoolean(key: String): Boolean {
        return prefs.getBoolean(key, false)
    }

    fun saveString(key: String, value: String) {
        prefs.edit { putString(key, value) }
    }

    fun getString(key: String): String? {
        return prefs.getString(key, null)
    }

    fun saveUserId(userId: Int) {
        prefs.edit { putInt("USER_ID", userId) }
    }

    fun getUserId(): Int {
        return prefs.getInt("USER_ID", -1)
    }

}