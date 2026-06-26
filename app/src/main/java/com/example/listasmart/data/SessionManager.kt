package com.example.listasmart.data

import android.content.Context

class SessionManager(context: Context) {

    private val prefs =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveLoggedInUser(userId: String, name: String) {
        prefs.edit()
            .putString(KEY_USER_ID, userId)
            .putString(KEY_USER_NAME, name)
            .apply()
    }

    fun loggedInUserId(): String? = prefs.getString(KEY_USER_ID, null)

    fun loggedInUserName(): String? = prefs.getString(KEY_USER_NAME, null)

    fun isLoggedIn(): Boolean = loggedInUserId() != null

    fun logout() {
        prefs.edit()
            .remove(KEY_USER_ID)
            .remove(KEY_USER_NAME)
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "lista_smart_session"
        const val KEY_USER_ID = "logged_in_user_api_id"
        const val KEY_USER_NAME = "logged_in_user_name"
    }
}
