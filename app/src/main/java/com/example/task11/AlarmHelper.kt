package com.example.task11

import android.app.Activity
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log

object AlarmHelper {
    private const val REQUEST_CODE = 1001

    fun setAlarm(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // Проверка прав на точные будильники (Android 12+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!alarmManager.canScheduleExactAlarms()) {
                if (context is Activity) {
                    val intent = Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                    context.startActivity(intent)
                }
                return
            }
        }

        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context, REQUEST_CODE, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // ТЕСТ: Текущее время + 10 секунд
        val triggerTime = System.currentTimeMillis() + 10_000

        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerTime,
            pendingIntent
        )

        // val calendar = Calendar.getInstance().apply {
        //    set(Calendar.HOUR_OF_DAY, 20)
        //    set(Calendar.MINUTE, 0)
        //    set(Calendar.SECOND, 0)
        //    set(Calendar.MILLISECOND, 0)
        //
        //    // Если 20:00 сегодня уже прошло, ставим на завтра
        //    if (timeInMillis <= System.currentTimeMillis()) {
        //        add(Calendar.DAY_OF_YEAR, 1)
        //    }
        //}
        //
        //alarmManager.setExactAndAllowWhileIdle(
        //    AlarmManager.RTC_WAKEUP,
        //    calendar.timeInMillis,
        //    pendingIntent
        //)

        Log.d("ALARM_DEBUG", "Будильник установлен на: $triggerTime")
    }

    fun cancelAlarm(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context, REQUEST_CODE, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
}