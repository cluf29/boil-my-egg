package ch.cluf.boilmyegg.timer

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import ch.cluf.boilmyegg.MainActivity
import ch.cluf.boilmyegg.core.Doneness
import ch.cluf.boilmyegg.core.TimerPlanner
import ch.cluf.boilmyegg.data.AppLocale
import ch.cluf.boilmyegg.data.CookingAdjustmentStore
import ch.cluf.boilmyegg.data.TimerSettingsStore
import ch.cluf.boilmyegg.tile.EggTimerTileActivity
import ch.cluf.boilmyegg.ui.timerLabel

/** Dernier minuteur prêt à démarrer : type de cuisson, durée finale et libellé localisé. */
data class LastTimerPlan(
    val doneness: Doneness,
    val durationSeconds: Int,
    val label: String,
)

/**
 * Démarre le dernier minuteur mémorisé sans ouvrir l'application (widget, tuile).
 * Sans dernier minuteur (aucun démarrage ou réglages réinitialisés), retourne null/false
 * pour que l'appelant ouvre l'application à la place.
 */
object LastTimerLauncher {
    private const val REQUEST_CODE_OPEN = 11
    private const val REQUEST_CODE_TILE_ACTION = 12

    fun plan(context: Context): LastTimerPlan? {
        val appContext = context.applicationContext
        val settingsStore = TimerSettingsStore(appContext)
        if (!settingsStore.hasSaved()) return null
        val settings = settingsStore.get()
        val key = TimerPlanner.adjustmentKey(settings)
        val factor = CookingAdjustmentStore(appContext).allFactors()[key]
        return LastTimerPlan(
            doneness = settings.doneness,
            durationSeconds = TimerPlanner.seconds(settings, factor),
            label = timerLabel(
                AppLocale.localizedContext(appContext),
                settings.doneness,
                settings.eggSize,
                settings.waterMode,
                settings.plate,
                settings.eggCount,
            ),
        )
    }

    /**
     * Démarre le dernier minuteur dans le service foreground. Retourne false s'il n'y en a pas.
     * Aucune permission n'est demandée ici (impossible sans activité) : sans POST_NOTIFICATIONS
     * sur Android 13+, le service démarre quand même et la notification reste masquée ; le son
     * et la vibration de fin sont joués directement par le service.
     */
    fun start(context: Context): Boolean {
        val plan = plan(context) ?: return false
        EggTimerService.start(context, plan.durationSeconds * 1000L, plan.label)
        return true
    }

    fun openAppIntent(context: Context): Intent =
        Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_SINGLE_TOP or
                Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

    fun openAppPendingIntent(context: Context): PendingIntent =
        PendingIntent.getActivity(
            context,
            REQUEST_CODE_OPEN,
            openAppIntent(context),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

    /** Intent vers l'activité transparente invoquée par la tuile Quick Settings. */
    fun tileActionIntent(context: Context): Intent =
        Intent(context, EggTimerTileActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }

    fun tileActionPendingIntent(context: Context): PendingIntent =
        PendingIntent.getActivity(
            context,
            REQUEST_CODE_TILE_ACTION,
            tileActionIntent(context),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
}
