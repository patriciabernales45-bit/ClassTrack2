package com.example.classtrack

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

/**
 * Sets / cancels alarms. AlarmManager wakes the app at a time we choose, even when the app is closed.
 * Lead times are in SECONDS (the smallest allowed is 30). To make a 30-second reminder arrive ON TIME
 * we use EXACT alarms (the manifest has the permission).
 */
object ReminderScheduler {
    private fun pending(ctx: Context, code: Int, i: Intent) =
        PendingIntent.getBroadcast(ctx, code, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

    private fun alarms(ctx: Context) = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    /** true when this phone lets the app set exact alarms (Android 12 needs the user to allow "Alarms & reminders") */
    fun canExact(ctx: Context) = Build.VERSION.SDK_INT < 31 || alarms(ctx).canScheduleExactAlarms()

    private fun setAlarm(ctx: Context, code: Int, time: Long, i: Intent) {
        val am = alarms(ctx)
        if (canExact(ctx)) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, pending(ctx, code, i))
        else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, pending(ctx, code, i))   // fallback: can be a few minutes late
    }

    private fun cancel(ctx: Context, code: Int) = alarms(ctx).cancel(pending(ctx, code, Intent(ctx, ReminderReceiver::class.java)))

    /** One alarm for ONE weekday of a class (request code = classId*10 + day). Also used by the receiver for next week. */
    fun scheduleDay(ctx: Context, id: Int, day: Int, startMin: Int, leadSec: Int, subject: String, room: String, until: String) {
        val t = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_WEEK, day); set(Calendar.HOUR_OF_DAY, startMin / 60); set(Calendar.MINUTE, startMin % 60)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            add(Calendar.SECOND, -leadSec)                       // notify BEFORE the class starts
        }
        if (t.timeInMillis <= System.currentTimeMillis()) t.add(Calendar.DAY_OF_YEAR, 7)   // already passed -> next week
        val i = Intent(ctx, ReminderReceiver::class.java).apply {
            putExtra("type", "class"); putExtra("id", id); putExtra("day", day); putExtra("startMin", startMin)
            putExtra("lead", leadSec); putExtra("subject", subject); putExtra("room", room); putExtra("until", until)
        }
        setAlarm(ctx, id * 10 + day, t.timeInMillis, i)
    }

    fun scheduleClass(ctx: Context, c: ClassItem) {
        cancelClass(ctx, c.id)
        if (c.remind != 1) return
        for (d in c.dayList()) scheduleDay(ctx, c.id, d, c.startMin, c.leadSec, c.subject, c.room, c.until)
    }

    fun scheduleAll(ctx: Context, list: List<ClassItem>) = list.forEach { scheduleClass(ctx, it) }

    fun cancelClass(ctx: Context, id: Int) { for (d in 1..7) cancel(ctx, id * 10 + d) }

    /** One-time alarm for a note that has a related date/time. Fires [leadSec] seconds before it. */
    fun scheduleNote(ctx: Context, n: NoteItem, subject: String) {
        cancel(ctx, 500000 + n.id)
        val trigger = n.remindAt - n.leadSec * 1000L
        if (n.remindAt == 0L || n.leadSec <= 0 || trigger <= System.currentTimeMillis()) return
        val i = Intent(ctx, ReminderReceiver::class.java).apply {
            putExtra("type", "note"); putExtra("id", n.id); putExtra("title", "Note: $subject")
            putExtra("text", "${n.text} (in ${Util.leadWords(n.leadSec)})")
        }
        setAlarm(ctx, 500000 + n.id, trigger, i)
    }

    fun cancelNote(ctx: Context, id: Int) = cancel(ctx, 500000 + id)
}
