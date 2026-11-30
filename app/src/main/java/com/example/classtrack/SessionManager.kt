package com.example.classtrack

import android.content.Context

object SessionManager {

    private const val PREFS = "classtrack_session"
    private const val LOGGED_IN = "is_logged_in"

    fun isLoggedIn(context: Context): Boolean {
        return context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        ).getBoolean(LOGGED_IN, false)
    }

    fun setLoggedIn(context: Context, value: Boolean) {
        context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        ).edit()
            .putBoolean(LOGGED_IN, value)
            .apply()
    }
}
