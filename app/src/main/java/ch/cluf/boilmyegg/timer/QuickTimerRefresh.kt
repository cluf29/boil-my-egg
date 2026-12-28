package ch.cluf.boilmyegg.timer

import android.content.Context
import ch.cluf.boilmyegg.tile.EggTimerTileService
import ch.cluf.boilmyegg.widget.EggTimerWidgetProvider

/**
 * Rafraîchit le widget et la tuile quand les réglages mémorisés ou les ajustements
 * changent, pour que l'aperçu et l'action restent cohérents avec le dernier minuteur.
 */
object QuickTimerRefresh {
    fun refresh(context: Context) {
        val appContext = context.applicationContext
        EggTimerWidgetProvider.updateAll(appContext)
        EggTimerTileService.requestUpdate(appContext)
    }
}
