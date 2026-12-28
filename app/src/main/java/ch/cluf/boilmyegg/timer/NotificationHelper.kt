package ch.cluf.boilmyegg.timer

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import ch.cluf.boilmyegg.MainActivity
import ch.cluf.boilmyegg.R

object NotificationHelper {
    const val CHANNEL_RUNNING = "egg_timer_running"
    const val CHANNEL_DONE = "egg_timer_done"
    const val NOTIFICATION_ID_RUNNING = 1001
    const val NOTIFICATION_ID_DONE = 1002

    fun ensureChannels(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return

        val running = NotificationChannel(
            CHANNEL_RUNNING,
            context.getString(R.string.notification_channel_running),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            setShowBadge(false)
            enableVibration(false)
            setSound(null, null)
        }

        // Canal silencieux : le son et la vibration de fin sont joués explicitement
        // par le service, pour fonctionner même si les notifications sont coupées.
        val done = NotificationChannel(
            CHANNEL_DONE,
            context.getString(R.string.notification_channel_done),
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            setShowBadge(true)
            enableVibration(false)
            setSound(null, null)
        }

        manager.createNotificationChannel(running)
        manager.createNotificationChannel(done)
    }

    fun contentIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    fun cancelPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, EggTimerService::class.java).setAction(EggTimerService.ACTION_STOP)
        return PendingIntent.getService(
            context,
            1,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    fun restartPendingIntent(context: Context, durationMs: Long, label: String): PendingIntent {
        val intent = EggTimerService.startIntent(context, durationMs, label)
        return PendingIntent.getForegroundService(
            context,
            2,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    fun buildRunningNotification(context: Context, label: String, endAtWallClockMs: Long): Notification {
        return NotificationCompat.Builder(context, CHANNEL_RUNNING)
            .setSmallIcon(R.drawable.ic_stat_egg)
            .setContentTitle(label)
            .setContentText(context.getString(R.string.notification_running_text))
            .setContentIntent(contentIntent(context))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setUsesChronometer(true)
            .setChronometerCountDown(true)
            .setShowWhen(true)
            .setWhen(endAtWallClockMs)
            .addAction(
                R.drawable.ic_stat_egg,
                context.getString(R.string.notification_cancel),
                cancelPendingIntent(context),
            )
            .build()
    }

    /** Notification neutre utilisée uniquement pour respecter le contrat FGS 5 s en cas d'erreur. */
    fun buildNeutralNotification(context: Context): Notification {
        return NotificationCompat.Builder(context, CHANNEL_RUNNING)
            .setSmallIcon(R.drawable.ic_stat_egg)
            .setContentTitle(context.getString(R.string.app_name))
            .setContentIntent(contentIntent(context))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .build()
    }

    fun buildDoneNotification(context: Context, label: String, durationMs: Long): Notification {
        return NotificationCompat.Builder(context, CHANNEL_DONE)
            .setSmallIcon(R.drawable.ic_stat_egg)
            .setContentTitle(context.getString(R.string.notification_done_title))
            .setContentText(label)
            .setContentIntent(contentIntent(context))
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .addAction(
                R.drawable.ic_stat_egg,
                context.getString(R.string.notification_restart),
                restartPendingIntent(context, durationMs, label),
            )
            .build()
    }
}
