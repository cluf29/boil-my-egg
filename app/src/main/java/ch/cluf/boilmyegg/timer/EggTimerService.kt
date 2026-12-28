package ch.cluf.boilmyegg.timer

import android.annotation.SuppressLint
import android.app.Notification
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import ch.cluf.boilmyegg.R
import ch.cluf.boilmyegg.data.AppLocale
import ch.cluf.boilmyegg.data.FinishSoundPlayer
import ch.cluf.boilmyegg.data.FinishSoundStore

/**
 * Minuteur fiable en arrière-plan :
 * - foreground service (notification chronomètre native, type specialUse) ;
 * - partial wakelock pendant la durée courte de la cuisson pour que le CPU
 *   ne s'endorme pas (Doze) avant la fin ;
 * - échéance calculée sur SystemClock.elapsedRealtime() ;
 * - son + vibration explicites à la fin, puis arrêt propre du service.
 */
class EggTimerService : Service() {

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var wakeLock: PowerManager.WakeLock
    private var activeLabel: String = ""
    private var activeDurationMs: Long = 0L
    private lateinit var alertPlayer: FinishSoundPlayer

    private val finishRunnable = Runnable { finishTimer() }

    private val stopSelfRunnable = Runnable {
        releaseAlertSound()
        releaseWakeLock()
        stopSelf()
    }

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.ensureChannels(AppLocale.localizedContext(this))
        alertPlayer = FinishSoundPlayer(this)
        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "BoilMyEgg:eggTimer")
        wakeLock.setReferenceCounted(false)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> startTimer(intent)
            ACTION_STOP -> stopTimer()
            else -> stopSelf()
        }
        return START_NOT_STICKY
    }

    private fun startTimer(intent: Intent) {
        // Contexte localisé relu à chaque minuteur : un changement de langue dans
        // l'app s'applique immédiatement aux notifications, même service déjà créé.
        val localized = AppLocale.localizedContext(this)
        val requestedDurationMs = intent.getLongExtra(EXTRA_DURATION_MS, 0L)
        val label = intent.getStringExtra(EXTRA_LABEL) ?: localized.getString(R.string.app_name)
        if (requestedDurationMs <= 0L) {
            // Contrat FGS (5 s) : appeler startForeground même en cas de durée invalide,
            // avec une notification neutre, avant de s'arrêter proprement.
            startForegroundWith(NotificationHelper.buildNeutralNotification(localized))
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
            EggTimerState.setIdle()
            stopSelf()
            return
        }
        val durationMs = requestedDurationMs.coerceIn(MIN_DURATION_MS, MAX_DURATION_MS)

        handler.removeCallbacks(finishRunnable)
        handler.removeCallbacks(stopSelfRunnable)
        releaseAlertSound()
        NotificationManagerCompat.from(this).cancel(NotificationHelper.NOTIFICATION_ID_DONE)

        activeLabel = label
        activeDurationMs = durationMs
        val endElapsedMs = SystemClock.elapsedRealtime() + durationMs
        val endWallClockMs = System.currentTimeMillis() + durationMs
        EggTimerState.setRunning(endElapsedMs, durationMs, label)

        NotificationHelper.ensureChannels(localized)
        val notification = NotificationHelper.buildRunningNotification(localized, label, endWallClockMs)
        startForegroundWith(notification)

        if (wakeLock.isHeld) {
            wakeLock.release()
        }
        wakeLock.acquire(durationMs + 10_000L)
        handler.postDelayed(finishRunnable, durationMs)
    }

    private fun startForegroundWith(notification: Notification) {
        val foregroundType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        } else {
            0
        }
        ServiceCompat.startForeground(
            this,
            NotificationHelper.NOTIFICATION_ID_RUNNING,
            notification,
            foregroundType,
        )
    }

    @SuppressLint("MissingPermission")
    private fun finishTimer() {
        val label = activeLabel
        EggTimerState.setFinished(label)
        playAlert()
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        val localized = AppLocale.localizedContext(this)
        NotificationHelper.ensureChannels(localized)
        val notification = NotificationHelper.buildDoneNotification(localized, label, activeDurationMs)
        NotificationManagerCompat.from(this).notify(NotificationHelper.NOTIFICATION_ID_DONE, notification)
        releaseWakeLock()
        // Laisse le son/vibreur finir quelques secondes avant de détruire le service.
        handler.postDelayed(stopSelfRunnable, ALERT_DURATION_MS)
    }

    private fun stopTimer() {
        handler.removeCallbacks(finishRunnable)
        handler.removeCallbacks(stopSelfRunnable)
        releaseAlertSound()
        EggTimerState.setIdle()
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        NotificationManagerCompat.from(this).cancel(NotificationHelper.NOTIFICATION_ID_DONE)
        releaseWakeLock()
        stopSelf()
    }

    private fun playAlert() {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                manager.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            if (vibrator.hasVibrator()) {
                vibrator.vibrate(
                    VibrationEffect.createWaveform(
                        longArrayOf(0L, 500L, 250L, 500L, 250L, 800L),
                        -1,
                    ),
                )
            }
        }
        // Relu ici, au moment où le son est joué : un changement dans l'UI s'applique
        // même à un minuteur déjà lancé.
        val store = FinishSoundStore(this)
        alertPlayer.play(store.get(), store.getPhoneUri())
    }

    private fun releaseAlertSound() {
        if (::alertPlayer.isInitialized) {
            alertPlayer.stop()
        }
    }

    private fun releaseWakeLock() {
        if (::wakeLock.isInitialized && wakeLock.isHeld) {
            wakeLock.release()
        }
    }

    override fun onDestroy() {
        handler.removeCallbacks(finishRunnable)
        handler.removeCallbacks(stopSelfRunnable)
        releaseAlertSound()
        releaseWakeLock()
        if (EggTimerState.state.value is EggTimerState.State.Running) {
            EggTimerState.setIdle()
        }
        super.onDestroy()
    }

    companion object {
        const val ACTION_START = "ch.cluf.boilmyegg.action.START"
        const val ACTION_STOP = "ch.cluf.boilmyegg.action.STOP"
        private const val EXTRA_DURATION_MS = "extra_duration_ms"
        private const val EXTRA_LABEL = "extra_label"
        private const val ALERT_DURATION_MS = 4_500L
        private const val MIN_DURATION_MS = 1_000L
        private const val MAX_DURATION_MS = 60L * 60L * 1_000L

        fun startIntent(context: Context, durationMs: Long, label: String): Intent {
            return Intent(context, EggTimerService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_DURATION_MS, durationMs)
                putExtra(EXTRA_LABEL, label)
            }
        }

        fun start(context: Context, durationMs: Long, label: String) {
            ContextCompat.startForegroundService(context, startIntent(context, durationMs, label))
        }

        fun cancel(context: Context) {
            val intent = Intent(context, EggTimerService::class.java).setAction(ACTION_STOP)
            context.startService(intent)
        }
    }
}
