package com.example.classtrack

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

/** Android calls onReceive() when one of our alarms goes off. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val type = intent.getStringExtra("type") ?: return
        val id = intent.getIntExtra("id", 0)
        val until = intent.getStringExtra("until") ?: ""
        val lead = intent.getIntExtra("lead", 600)

        // The class is past its "Valid Until" date -> it is in History now: stop here (no more reminders)
        if (type == "class" && until.isNotEmpty() && until < Util.todayStr()) return

        val prefs = Prefs(ctx)
        val silent = prefs.flag("dnd") || (type == "class" && !prefs.flag("cr", true))   // Settings switches

        val title = if (type == "class") "Class soon: ${intent.getStringExtra("subject")}" else intent.getStringExtra("title")
        val text = if (type == "class")
            "Starts in ${Util.leadWords(lead)} • ${Util.fmt(intent.getIntExtra("startMin", 0))} • ${intent.getStringExtra("room")}"
        else intent.getStringExtra("text")

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) { // Android 8+ needs a "channel"
            ctx.getSystemService(NotificationManager::class.java)
                .createNotificationChannel(NotificationChannel("classtrack", "Class reminders", NotificationManager.IMPORTANCE_HIGH))
        }
        val allowed = Build.VERSION.SDK_INT < 33 ||
                ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        if (allowed && !silent) {
            val n = NotificationCompat.Builder(ctx, "classtrack").setSmallIcon(R.drawable.ic_bell)
                .setContentTitle(title).setContentText(text).setPriority(NotificationCompat.PRIORITY_HIGH).setAutoCancel(true).build()
            NotificationManagerCompat.from(ctx).notify(if (type == "note") 500000 + id else id * 10 + intent.getIntExtra("day", 0), n)
        }

        // Classes repeat every week -> set next week's alarm for the same weekday
        if (type == "class") {
            ReminderScheduler.scheduleDay(ctx, id, intent.getIntExtra("day", 2), intent.getIntExtra("startMin", 0),
                lead, intent.getStringExtra("subject") ?: "", intent.getStringExtra("room") ?: "", until)
        }
    }
}
