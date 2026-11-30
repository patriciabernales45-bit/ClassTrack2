package com.example.classtrack

import com.google.gson.annotations.SerializedName

/** One class entry. The @SerializedName names must match the column names the PHP server sends. */
data class ClassItem(
    val id: Int = 0,
    val subject: String = "",
    val days: String = "",                         // e.g. "2,4" = Monday + Wednesday (1=Sun ... 7=Sat)
    @SerializedName("start_min") val startMin: Int = 480,   // minutes after midnight
    @SerializedName("end_min") val endMin: Int = 540,
    val room: String = "",
    val instructor: String = "",
    val section: String = "",
    val year: String = "",
    val sem: String = "",
    val code: String = "",
    @SerializedName("from_date") val from: String = "",     // first valid day  (yyyy-MM-dd)
    @SerializedName("until_date") val until: String = "",   // "Valid Until"    (yyyy-MM-dd)
    @SerializedName("lead_sec") val leadSec: Int = 600,      // reminder lead time in SECONDS (minimum 30)
    val remind: Int = 1
) {
    fun dayList(): List<Int> = days.split(",").mapNotNull { it.trim().toIntOrNull() }
    fun hasDay(d: Int) = d in dayList()
}

/** One note of a subject */
data class NoteItem(
    val id: Int = 0,
    @SerializedName("class_id") val classId: Int = 0,
    val text: String = "",
    val pinned: Int = 0,
    @SerializedName("remind_at") val remindAt: Long = 0,    // related date/time in milliseconds (0 = none)
    @SerializedName("lead_sec") val leadSec: Int = 0,      // seconds before remindAt (0 = no reminder, minimum 30)
    val subject: String = ""                                // only filled for the Home "Pinned notes"
)

data class User(val id: Int = 0, val name: String = "", val email: String = "")
