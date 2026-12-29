package com.protvlive.app

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build

/** Step 4 — Match reminder: sirf user ke tap par, match se 30 min pehle (PSL: aik din pehle).
 *  Exact-alarm permission nahi mangte; inexact allow-while-idle use hota hai. */
object Reminders {
    private const val CHANNEL_ID = "match_reminders"

    private fun pending(ctx: Context, m: Match): PendingIntent {
        val intent = Intent(ctx, ReminderReceiver::class.java).apply {
            putExtra("id", m.id); putExtra("title", m.title); putExtra("watch", m.watch)
        }
        return PendingIntent.getBroadcast(
            ctx, m.id.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    fun schedule(ctx: Context, m: Match): Boolean {
        if (m.remindMillis <= System.currentTimeMillis()) return false
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, m.remindMillis, pending(ctx, m))
        return true
    }

    fun cancel(ctx: Context, m: Match) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(pending(ctx, m))
    }

    /** Phone restart ke baad user ke save kiye reminders dobara lagana. */
    fun rescheduleAll(ctx: Context) {
        val prefs = ctx.getSharedPreferences("protv", Context.MODE_PRIVATE)
        val ids = prefs.getStringSet("reminders", emptySet()) ?: emptySet()
        SportsData.matches.filter { ids.contains(it.id) }.forEach { schedule(ctx, it) }
    }

    fun showNotification(ctx: Context, title: String, watch: String) {
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(NotificationChannel(
                CHANNEL_ID, "Match reminders", NotificationManager.IMPORTANCE_DEFAULT))
        }
        val open = PendingIntent.getActivity(
            ctx, title.hashCode(),
            Intent(ctx, MainActivity::class.java).apply {
                putExtra("tab", "Sports")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val builder = if (Build.VERSION.SDK_INT >= 26)
            Notification.Builder(ctx, CHANNEL_ID) else @Suppress("DEPRECATION") Notification.Builder(ctx)
        val n = builder
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("🏏 $title")
            .setContentText(watch)
            .setStyle(Notification.BigTextStyle().bigText(watch))
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        try { nm.notify(title.hashCode(), n) } catch (e: SecurityException) { /* permission nahi to khamoshi */ }
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) { Reminders.rescheduleAll(ctx); return }
        val title = intent.getStringExtra("title") ?: return
        val watch = intent.getStringExtra("watch") ?: ""
        Reminders.showNotification(ctx, title, watch)
    }
}
