package com.example.task11

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        // Проверяем действие перезагрузки
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            val prefs = context.getSharedPreferences("pill_prefs", Context.MODE_PRIVATE)
            val isEnabled = prefs.getBoolean("reminder_enabled", false)

            if (isEnabled) {
                AlarmHelper.setAlarm(context) // Восстанавливаем, если было включено
            }
        }
    }
}