package com.example.classtrack

import android.content.Context

object SessionManager {

    private const val PREF_NAME = "classtrack_session"
    private const val KEY_LOGGED_IN = "is_logged_in"
    private const val KEY_HAS_ACCOUNT = "has_account"

    private fun prefs(context: Context) =
        context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

    fun isLoggedIn(context: Context): Boolean {
        return prefs(context).getBoolean(KEY_LOGGED_IN, false)
    }

    fun setLoggedIn(context: Context, value: Boolean) {
        prefs(context).edit()
            .putBoolean(KEY_LOGGED_IN, value)
            .apply()
    }

    fun hasAccount(context: Context): Boolean {
        return prefs(context).getBoolean(KEY_HAS_ACCOUNT, false)
    }

    fun setHasAccount(context: Context, value: Boolean) {
        prefs(context).edit()
            .putBoolean(KEY_HAS_ACCOUNT, value)
            .apply()
    }

    fun clearAccount(context: Context) {
        prefs(context).edit()
            .putBoolean(KEY_LOGGED_IN, false)
            .putBoolean(KEY_HAS_ACCOUNT, false)
            .apply()
    }
}