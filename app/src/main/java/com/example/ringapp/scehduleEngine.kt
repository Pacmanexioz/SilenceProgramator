package com.example.ringapp

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Build
import android.util.Log
import java.util.Calendar

object ScheduleEngine {

    private const val TAG = "RingApp"
    private const val PREFS = "engine"
    private const val KEY_SILENCED_BY_APP = "silencedByApp"
    private const val REQUEST_CODE = 1001
    private const val ACTION_SYNC = "com.example.ringapp.SYNC"

    fun sync(context: Context) {
        val app = context.applicationContext
        val list = CronogramRepository(app).getAll()
        applyRinger(app, list)
        scheduleNext(app, list)
    }
    private fun applyRinger(context: Context, list: List<Cronogram>) {
        val shouldSilence = silenceEndNow(list) != null
        Log.d(TAG, "sync: toca silencio = $shouldSilence")

        val nm = context.getSystemService(NotificationManager::class.java)
        if (!nm.isNotificationPolicyAccessGranted) {
            Log.d(TAG, "sync: falta el permiso de No molestar")
            return
        }
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val silencedByApp = prefs.getBoolean(KEY_SILENCED_BY_APP, false)

        if (shouldSilence) {
            if (audio.ringerMode != AudioManager.RINGER_MODE_SILENT) {
                audio.ringerMode = AudioManager.RINGER_MODE_SILENT
                prefs.edit().putBoolean(KEY_SILENCED_BY_APP, true).apply()
            }
        } else if (silencedByApp) {
            audio.ringerMode = AudioManager.RINGER_MODE_NORMAL
            prefs.edit().putBoolean(KEY_SILENCED_BY_APP, false).apply()
        }
    }
    private fun scheduleNext(context: Context, list: List<Cronogram>) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        val pending = pendingIntent(context)
        alarmManager.cancel(pending)

        val next = nextBoundary(list)
        if (next == null) {
            Log.d(TAG, "sync: no hay próximos cambios")
            return
        }
        Log.d(TAG, "sync: próxima alarma = ${java.util.Date(next)}")

        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                alarmManager.canScheduleExactAlarms()
        if (canExact) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, pending)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, pending)
        }
    }
    private fun nextBoundary(list: List<Cronogram>): Long? {
        val now = System.currentTimeMillis()
        var best: Long? = null

        for (c in list.filter { it.active }) {
            for (offset in -1..7) {
                val day = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                    add(Calendar.DAY_OF_YEAR, offset)
                }
                val weekday = (day.get(Calendar.DAY_OF_WEEK) + 5) % 7 + 1
                if (weekday !in c.days) continue

                val start = (day.clone() as Calendar).apply {
                    set(Calendar.HOUR_OF_DAY, c.startMinutes / 60)
                    set(Calendar.MINUTE, c.startMinutes % 60)
                }
                val end = (day.clone() as Calendar).apply {
                    if (c.endMinutes <= c.startMinutes) add(Calendar.DAY_OF_YEAR, 1)
                    set(Calendar.HOUR_OF_DAY, c.endMinutes / 60)
                    set(Calendar.MINUTE, c.endMinutes % 60)
                }

                for (t in listOf(start.timeInMillis, end.timeInMillis)) {
                    val current = best
                    if (t > now && (current == null || t < current)) best = t
                }
            }
        }
        return best
    }

    private fun pendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, SilenceReceiver::class.java).setAction(ACTION_SYNC)
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}