package com.example.task11

import android.Manifest
import android.content.Context
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1)
        }
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    PillReminderScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun PillReminderScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("pill_prefs", Context.MODE_PRIVATE) }

    // Состояние включено/выключено
    var isEnabled by remember { mutableStateOf(prefs.getBoolean("reminder_enabled", false)) }

    // Разрешение на уведомления для Android 13+
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val permissionState = rememberPermissionState(Manifest.permission.POST_NOTIFICATIONS)
        LaunchedEffect(Unit) {
            if (!permissionState.status.isGranted) {
                permissionState.launchPermissionRequest()
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Напоминание о таблетке",
        style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Индикатор состояния (круг)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(if (isEnabled) Color.Green else Color.Gray, CircleShape)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = if (isEnabled) "Включено" else "Выключено",
            fontSize = 20.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Текст о времени следующего напоминания
        if (isEnabled) {
            Text(
                text = "Следующее напоминание: сегодня/завтра в 20:00",
            color = Color.DarkGray
            )
        }

        Spacer(modifier = Modifier.height(48.dp))

        // Кнопка включения/выключения
        Button(
            onClick = {
                isEnabled = !isEnabled
                prefs.edit().putBoolean("reminder_enabled", isEnabled).apply()

                if (isEnabled) {
                    AlarmHelper.setAlarm(context) // Ставим будильник
                } else {
                    AlarmHelper.cancelAlarm(context) // Отменяем
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isEnabled) Color(0xFFD32F2F) else Color(0xFF00796B)
            )
        ) {
            Text(if (isEnabled) "Выключить напоминание" else "Включить напоминание в 20:00")
        }
    }
}