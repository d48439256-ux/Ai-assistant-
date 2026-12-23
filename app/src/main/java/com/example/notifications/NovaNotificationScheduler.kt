package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.NovaPreferencesRepository
import com.example.data.model.UserSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar

object NovaNotificationScheduler {
    const val CHANNEL_ID = "nova_daily_briefing"
    private const val REQ_MORNING = 1001
    private const val REQ_EVENING = 1002
    const val EXTRA_TYPE = "briefing_type"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.notification_channel_desc)
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    fun syncSchedules(context: Context, settings: UserSettings) {
        ensureChannel(context)
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        if (settings.morningBriefingEnabled) {
            scheduleDaily(alarm, context, REQ_MORNING, settings.morningHour, settings.morningMinute, "morning")
        } else {
            cancel(alarm, context, REQ_MORNING, "morning")
        }

        if (settings.eveningSummaryEnabled) {
            scheduleDaily(alarm, context, REQ_EVENING, settings.eveningHour, settings.eveningMinute, "evening")
        } else {
            cancel(alarm, context, REQ_EVENING, "evening")
        }
    }

    private fun scheduleDaily(
        alarm: AlarmManager,
        context: Context,
        requestCode: Int,
        hour: Int,
        minute: Int,
        type: String
    ) {
        val intent = Intent(context, NovaBriefingReceiver::class.java).apply {
            putExtra(EXTRA_TYPE, type)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        alarm.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            cal.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pi
        )
    }

    private fun cancel(alarm: AlarmManager, context: Context, requestCode: Int, type: String) {
        val intent = Intent(context, NovaBriefingReceiver::class.java).apply {
            putExtra(EXTRA_TYPE, type)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) alarm.cancel(pi)
    }

    fun showBriefingNotification(context: Context, type: String) {
        ensureChannel(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val (title, body, id) = when (type) {
            "evening" -> Triple(
                "NOVA Evening Summary",
                "Catch up on today's global science, space, AI, and market highlights.",
                2002
            )
            "test" -> Triple(
                "NOVA Intelligence Active",
                "Daily briefings are configured. Tap to open your live command center.",
                2003
            )
            else -> Triple(
                "NOVA Morning Intelligence Briefing",
                "Your daily window to the future is ready — top 10 updates, sky events & AI briefs.",
                2001
            )
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPi = PendingIntent.getActivity(
            context,
            id,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentPi)
            .build()

        runCatching { NotificationManagerCompat.from(context).notify(id, notif) }
    }
}

class NovaBriefingReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val type = intent.getStringExtra(NovaNotificationScheduler.EXTRA_TYPE) ?: "morning"
        NovaNotificationScheduler.showBriefingNotification(context, type)
    }
}

class NovaBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val settings = NovaPreferencesRepository(context).settingsFlow.first()
                    NovaNotificationScheduler.syncSchedules(context, settings)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
