package com.example.cocviewer

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import org.json.JSONArray
import org.json.JSONObject

object Notifier {
    const val CHANNEL = "upgrades"

    // seconds before finish -> message
    private val OFFSETS = listOf(
        3600L to "১ ঘণ্টা পরে শেষ হবে",
        900L to "১৫ মিনিট পরে শেষ হবে",
        0L to "আপগ্রেড শেষ হয়েছে!"
    )

    /** Text of the "finished" notification: says which queue just became free. */
    private fun doneText(k: UpKind): String = when (k) {
        UpKind.BUILDER -> "আপগ্রেড শেষ! একজন বিল্ডার ফ্রি হয়েছে"
        UpKind.LAB -> "গবেষণা শেষ! ল্যাব ফ্রি হয়েছে"
        UpKind.PET -> "পেট আপগ্রেড শেষ! পেট হাউস ফ্রি হয়েছে"
        UpKind.HERO -> "হিরো আপগ্রেড শেষ!"
        UpKind.BB -> "বিল্ডার বেসের আপগ্রেড শেষ! বিল্ডার ফ্রি"
        UpKind.OTHER -> "আপগ্রেড শেষ হয়েছে!"
    }

    fun ensureChannel(ctx: Context) {
        if (Build.VERSION.SDK_INT >= 26) {
            val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL, "Upgrade reminders", NotificationManager.IMPORTANCE_HIGH)
            )
        }
    }

    private fun pending(ctx: Context, code: Int, title: String, text: String): PendingIntent {
        val i = Intent(ctx, ReminderReceiver::class.java)
            .putExtra("id", code).putExtra("title", title).putExtra("text", text)
        return PendingIntent.getBroadcast(
            ctx, code, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun setAlarm(am: AlarmManager, atMillis: Long, pi: PendingIntent) {
        try {
            if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pi) // inexact
            } else {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pi)
            }
        } catch (e: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pi)
        }
    }

    /** Cancels old reminders, sets new ones. Returns how many were scheduled. */
    fun schedule(ctx: Context, upgrades: List<Upgrade>): Int {
        ensureChannel(ctx)
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val prefs = ctx.getSharedPreferences("reminders", Context.MODE_PRIVATE)

        prefs.getStringSet("codes", emptySet())!!.forEach { am.cancel(pending(ctx, it.toInt(), "", "")) }

        val now = System.currentTimeMillis()
        val codes = mutableSetOf<String>()
        var count = 0
        for (u in upgrades) for ((before, text) in OFFSETS) {
            val at = (u.finishEpoch - before) * 1000
            if (at <= now) continue
            // finishEpoch in the key: two Air Defenses at the same level stay separate
            val code = "${u.name}|${u.level}|${u.finishEpoch}|$before".hashCode()
            val msg = if (before == 0L) doneText(u.kind) else text
            setAlarm(am, at, pending(ctx, code, "${u.name} → L${u.level + 1}", msg))
            codes += code.toString()
            count++
        }
        // Save upgrades so BootReceiver can set the alarms again after a restart
        val saved = JSONArray()
        upgrades.forEach {
            saved.put(JSONObject().put("n", it.name).put("l", it.level).put("f", it.finishEpoch).put("k", it.kind.name))
        }
        prefs.edit().putStringSet("codes", codes).putString("upgrades", saved.toString()).apply()
        return count
    }

    /** Called after phone restart: re-creates the alarms from saved data. */
    fun restore(ctx: Context) {
        val raw = ctx.getSharedPreferences("reminders", Context.MODE_PRIVATE)
            .getString("upgrades", null) ?: return
        val arr = JSONArray(raw)
        val list = (0 until arr.length()).map {
            val o = arr.getJSONObject(it)
            val kind = try { UpKind.valueOf(o.optString("k", "OTHER")) } catch (e: Exception) { UpKind.OTHER }
            Upgrade(o.getString("n"), o.getInt("l"), 0L, o.getLong("f"), kind)
        }
        schedule(ctx, list)
    }

    /** True when exact alarms are allowed (always true below Android 12). */
    fun canExact(ctx: Context): Boolean {
        if (Build.VERSION.SDK_INT < 31) return true
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return am.canScheduleExactAlarms()
    }

    /** Opens the system page where the user can allow exact alarms for this app. */
    fun openExactAlarmSettings(ctx: Context) {
        if (Build.VERSION.SDK_INT < 31) return
        try {
            ctx.startActivity(
                Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${ctx.packageName}"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (e: Exception) {
            // No such settings page on this phone: nothing else to do, alarms stay inexact.
        }
    }

    /** Fires a test notification in 10 seconds. */
    fun test(ctx: Context) {
        ensureChannel(ctx)
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        setAlarm(am, System.currentTimeMillis() + 10_000, pending(ctx, 424242, "টেস্ট", "নোটিফিকেশন ঠিকমতো কাজ করছে ✔"))
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val title = intent.getStringExtra("title") ?: return
        val text = intent.getStringExtra("text") ?: ""
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return
        Notifier.ensureChannel(ctx)
        val open = PendingIntent.getActivity(
            ctx, 0,
            Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val n = NotificationCompat.Builder(ctx, Notifier.CHANNEL)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("⚔️ $title")
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(ctx).notify(intent.getIntExtra("id", 0), n)
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        // Alarms are lost after a restart AND after the app is updated, so set them again in both cases.
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            Notifier.restore(ctx)
        }
    }
}
