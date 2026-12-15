package com.example.talkingalarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Срабатывает в назначенное время и запускает сервис со звуком и голосом. */
class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (AlarmPrefs.repeat(context)) {
            AlarmScheduler.schedule(context) // на следующие сутки
        } else {
            AlarmPrefs.setEnabled(context, false)
        }
        context.startForegroundService(Intent(context, AlarmService::class.java))
    }
}

/** После перезагрузки телефона заново ставит будильник. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED && AlarmPrefs.enabled(context)) {
            AlarmScheduler.schedule(context)
        }
    }
}
