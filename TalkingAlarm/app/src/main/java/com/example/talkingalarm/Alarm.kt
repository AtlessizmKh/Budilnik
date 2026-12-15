package com.example.talkingalarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.Calendar
import java.util.Locale

/** Хранение настроек будильника. */
object AlarmPrefs {
    private fun p(c: Context) = c.getSharedPreferences("alarm", Context.MODE_PRIVATE)

    fun hour(c: Context) = p(c).getInt("hour", 7)
    fun minute(c: Context) = p(c).getInt("minute", 0)
    fun enabled(c: Context) = p(c).getBoolean("enabled", false)
    fun repeat(c: Context) = p(c).getBoolean("repeat", true)

    fun save(c: Context, hour: Int, minute: Int, repeat: Boolean) {
        p(c).edit()
            .putInt("hour", hour)
            .putInt("minute", minute)
            .putBoolean("repeat", repeat)
            .apply()
    }

    fun setEnabled(c: Context, value: Boolean) {
        p(c).edit().putBoolean("enabled", value).apply()
    }
}

/** Планирование срабатывания через AlarmManager.setAlarmClock (точно, без спец. разрешений). */
object AlarmScheduler {

    private fun nextTrigger(hour: Int, minute: Int): Long {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        return cal.timeInMillis
    }

    private fun fireIntent(c: Context): PendingIntent =
        PendingIntent.getBroadcast(
            c, 1, Intent(c, AlarmReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

    fun schedule(c: Context) {
        val am = c.getSystemService(AlarmManager::class.java)
        val triggerAt = nextTrigger(AlarmPrefs.hour(c), AlarmPrefs.minute(c))
        val showIntent = PendingIntent.getActivity(
            c, 2, Intent(c, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
        )
        am.setAlarmClock(AlarmManager.AlarmClockInfo(triggerAt, showIntent), fireIntent(c))
    }

    fun cancel(c: Context) {
        c.getSystemService(AlarmManager::class.java).cancel(fireIntent(c))
    }
}

/** Фразы для голосового произнесения времени. */
object TimeSpeech {

    private fun plural(n: Int, one: String, few: String, many: String): String {
        val n100 = n % 100
        val n10 = n % 10
        return when {
            n100 in 11..14 -> many
            n10 == 1 -> one
            n10 in 2..4 -> few
            else -> many
        }
    }

    fun russian(h: Int, m: Int): String {
        val hours = "$h ${plural(h, "час", "часа", "часов")}"
        return if (m == 0) {
            "Сейчас ровно $hours"
        } else {
            "Сейчас $hours $m ${plural(m, "минута", "минуты", "минут")}"
        }
    }

    fun plain(h: Int, m: Int): String = String.format(Locale.US, "%02d:%02d", h, m)
}
