package com.example.classtrack

import android.content.Context

/** Small settings saved on the phone (who is logged in + the Settings switches). */
class Prefs(ctx: Context) {
    private val sp = ctx.getSharedPreferences("classtrack", Context.MODE_PRIVATE)

    var userId: Int
        get() = sp.getInt("uid", 0)
        set(v) { sp.edit().putInt("uid", v).apply() }
    var token: String
        get() = sp.getString("token", "") ?: ""
        set(v) { sp.edit().putString("token", v).apply() }
    var lead: Int                                   // default reminder lead time in SECONDS
        get() = sp.getInt("lead_sec", 600)
        set(v) { sp.edit().putInt("lead_sec", v).apply() }

    // switches: "cr" = class reminders, "hap" = haptics, "dnd" = do not disturb
    fun flag(key: String, def: Boolean = false) = sp.getBoolean(key, def)
    fun setFlag(key: String, v: Boolean) { sp.edit().putBoolean(key, v).apply() }

    fun clear() { sp.edit().remove("uid").remove("token").apply() }
}
