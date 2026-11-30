
package com.example.classtrack

import android.content.Context

class Prefs(ctx: Context) {

    private val sp = ctx.getSharedPreferences(
        "classtrack",
        Context.MODE_PRIVATE
    )

    // ================= ACCOUNT =================

    var userId: Int
        get() = sp.getInt("uid", 0)
        set(value) {
            sp.edit().putInt("uid", value).apply()
        }

    var token: String
        get() = sp.getString("token", "") ?: ""
        set(value) {
            sp.edit().putString("token", value).apply()
        }

    // ================= REMINDER SETTINGS =================

    var lead: Int
        get() = sp.getInt("lead", 600)
        set(value) {
            sp.edit().putInt("lead", value).apply()
        }

    fun flag(key: String, def: Boolean = false): Boolean {
        return sp.getBoolean(key, def)
    }

    fun setFlag(key: String, value: Boolean) {
        sp.edit().putBoolean(key, value).apply()
    }

    // ================= GENERAL SETTINGS =================

    fun intValue(key: String, def: Int = 0): Int {
        return sp.getInt(key, def)
    }

    fun setIntValue(key: String, value: Int) {
        sp.edit().putInt(key, value).apply()
    }

    fun stringValue(key: String, def: String = ""): String {
        return sp.getString(key, def) ?: def
    }

    fun setStringValue(key: String, value: String) {
        sp.edit().putString(key, value).apply()
    }

    // ================= LOGOUT =================

    // Removes login information only.
    // User settings remain saved.
    fun clear() {
        sp.edit()
            .remove("uid")
            .remove("token")
            .apply()
    }
}
