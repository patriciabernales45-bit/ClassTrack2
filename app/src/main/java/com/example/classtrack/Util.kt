package com.example.classtrack

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** Small helpers used by many screens. */
object Util {
    val DAYS = listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
    val SHORT = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    // Reminder lead times in SECONDS. The shortest allowed is 30 seconds.
    const val MIN_LEAD_SEC = 30
    val LEAD_LABELS = listOf("30 sec", "1 min", "5 min", "10 min", "15 min", "30 min", "1 hour", "2 hours", "1 day")
    val LEAD_VALUES = listOf(30, 60, 300, 600, 900, 1800, 3600, 7200, 86400)
    private val COLORS = listOf(Color(0xFF10198C), Color(0xFFE04B4F), Color(0xFF14A3A0),
        Color(0xFF6657E8), Color(0xFFE67E22), Color(0xFF2E9E5B))

    /** Same subject name -> always the same color (subject color-coding) */
    fun colorFor(subject: String): Color = COLORS[(subject.trim().lowercase().hashCode() and 0x7fffffff) % COLORS.size]

    fun leadLabel(seconds: Int) = LEAD_LABELS.getOrElse(LEAD_VALUES.indexOf(seconds)) { "10 min" }

    /** 30 -> "30 seconds", 600 -> "10 minutes" (used in the notification text) */
    fun leadWords(seconds: Int): String = when {
        seconds < 60 -> "$seconds seconds"
        seconds < 3600 -> "${seconds / 60} minute${if (seconds / 60 > 1) "s" else ""}"
        seconds < 86400 -> "${seconds / 3600} hour${if (seconds / 3600 > 1) "s" else ""}"
        else -> "${seconds / 86400} day${if (seconds / 86400 > 1) "s" else ""}"
    }

    /** 540 -> "9:00 AM" */
    fun fmt(min: Int): String {
        val h = min / 60
        val h12 = if (h % 12 == 0) 12 else h % 12
        return "$h12:${"%02d".format(min % 60)} ${if (h >= 12) "PM" else "AM"}"
    }

    fun todayStr(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    fun ymd(y: Int, m: Int, d: Int) = "%04d-%02d-%02d".format(y, m + 1, d)   // m = 0..11 like Calendar

    /** "2026-12-18" -> "Dec 18, 2026" */
    fun niceDate(ymd: String): String = try {
        SimpleDateFormat("MMM d, yyyy", Locale.US).format(SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(ymd)!!)
    } catch (e: Exception) { ymd }

    /** "Academic Year 2026-2027 / 1st Semester" (History group name) */
    fun term(c: ClassItem) = (if (c.year.isEmpty()) "Academic Year" else "Academic Year ${c.year}") +
            (if (c.sem.isEmpty()) "" else " / ${c.sem}")

    /** Is this class happening at [nowMillis]? (pink "Now" badge) */
    fun isNow(c: ClassItem, nowMillis: Long): Boolean {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val m = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        return c.hasDay(cal.get(Calendar.DAY_OF_WEEK)) && c.startMin <= m && m < c.endMin
    }

    // ----- checking what the user typed: each returns a WARNING text, or null when the value is valid -----
    fun nameError(n: String): String? =
        if (n.isBlank()) "Please enter your username"
        else if (n.trim().length < 3) "Username must be at least 3 characters"
        else if (n.trim().length > 30) "Username can be at most 30 characters"
        else if (!Regex("^[A-Za-z0-9 ._-]+$").matches(n.trim())) "Use only letters, numbers, spaces and . _ -"
        else null

    fun emailError(e: String): String? =
        if (e.isBlank()) "Please enter your email"
        else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(e.trim()).matches()) "Enter a valid email address (example: name@gmail.com)"
        else null

    fun passwordError(p: String): String? =
        if (p.isEmpty()) "Please enter a password"
        else if (p.length < 8) "Password must be at least 8 characters"
        else if (!p.any { it.isLetter() } || !p.any { it.isDigit() }) "Password must have at least one letter and one number"
        else null

    /**
     * OVERLAP CHECK. Returns the existing class that uses the SAME day at an OVERLAPPING time
     * (while both are valid), or null when the new class fits.
     * A class that ends exactly when another starts is allowed.
     */
    fun findConflict(existing: List<ClassItem>, c: ClassItem): ClassItem? = existing.firstOrNull { o ->
        o.id != c.id && o.startMin < c.endMin && o.endMin > c.startMin &&
                o.from <= c.until && o.until >= c.from && o.dayList().any { it in c.dayList() }
    }

    fun conflictText(o: ClassItem, c: ClassItem): String {
        val shared = o.dayList().filter { it in c.dayList() }.joinToString(", ") { SHORT[it - 1] }
        return "Schedule conflict: \"${o.subject}\" already uses $shared ${fmt(o.startMin)} - ${fmt(o.endMin)}. Please choose a different time."
    }

    // ----- Android's ready-made time / date pop-ups -----
    fun pickTime(ctx: Context, current: Int, onPick: (Int) -> Unit) {
        TimePickerDialog(ctx, { _, h, m -> onPick(h * 60 + m) },
            if (current < 0) 8 else current / 60, if (current < 0) 0 else current % 60, false).show()
    }

    /** month, day and year; past dates are not allowed when [futureOnly] is true */
    fun pickDate(ctx: Context, futureOnly: Boolean = true, onPick: (Int, Int, Int) -> Unit) {
        val c = Calendar.getInstance()
        val d = DatePickerDialog(ctx, { _, y, m, day -> onPick(y, m, day) },
            c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH))
        if (futureOnly) d.datePicker.minDate = System.currentTimeMillis() - 1000
        d.show()
    }

    // ----- profile picture (kept on the phone) -----
    fun avatarFile(c: Context, uid: Int) = File(c.filesDir, "avatar_$uid.jpg")

    fun loadAvatar(c: Context, uid: Int): ImageBitmap? {
        val f = avatarFile(c, uid)
        return if (f.exists()) BitmapFactory.decodeFile(f.absolutePath)?.asImageBitmap() else null
    }

    /** Reads the picked photo, shrinks it so it never uses too much memory, and saves it. */
    fun saveAvatar(c: Context, uri: Uri, uid: Int): Boolean = try {
        val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }   // first only measure it
        c.contentResolver.openInputStream(uri).use { BitmapFactory.decodeStream(it, null, o) }
        var sample = 1
        while (o.outWidth / sample > 1000 || o.outHeight / sample > 1000) sample *= 2
        val o2 = BitmapFactory.Options().apply { inSampleSize = sample }
        val b = c.contentResolver.openInputStream(uri).use { BitmapFactory.decodeStream(it, null, o2) }!!
        val s = minOf(1f, 480f / maxOf(b.width, b.height))
        val small = Bitmap.createScaledBitmap(b, Math.round(b.width * s), Math.round(b.height * s), true)
        FileOutputStream(avatarFile(c, uid)).use { small.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        true
    } catch (e: Exception) { false }
}
