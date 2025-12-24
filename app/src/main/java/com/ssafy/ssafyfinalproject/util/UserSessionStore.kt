package com.ssafy.ssafyfinalproject.util

import android.content.Context

class UserSessionStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun getUserId(): String? = prefs.getString(KEY_USER_ID, null)

    fun saveUserId(userId: String) {
        prefs.edit().putString(KEY_USER_ID, userId).apply()
    }

    fun clearUserId() {
        prefs.edit().remove(KEY_USER_ID).apply()
    }

    companion object {
        private const val PREF_NAME = "login_pref"
        private const val KEY_USER_ID = "userId"
    }
}
