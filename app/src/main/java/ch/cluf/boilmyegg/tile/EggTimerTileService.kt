package ch.cluf.boilmyegg.tile

import android.content.ComponentName
import android.content.Context
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import ch.cluf.boilmyegg.R
import ch.cluf.boilmyegg.data.AppLocale
import ch.cluf.boilmyegg.timer.LastTimerLauncher

/**
 * Tuile Quick Settings (Android 13+) : affiche le dernier type de cuisson et
 * démarre le minuteur en un tap. Sans dernier minuteur, ouvre l'application.
 * Le service est désactivé sous API 33 via @bool/egg_timer_tile_enabled.
 */
class EggTimerTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        updateTile()
    }

    override fun onClick() {
        super.onClick()
        unlockAndRun {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startActivityAndCollapse(LastTimerLauncher.tileActionPendingIntent(this))
            } else {
                @Suppress("DEPRECATION")
                startActivityAndCollapse(LastTimerLauncher.tileActionIntent(this))
            }
        }
    }

    private fun updateTile() {
        val tile = qsTile ?: return
        val localized = AppLocale.localizedContext(this)
        val plan = LastTimerLauncher.plan(localized)
        tile.label = localized.getString(R.string.app_name)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = plan?.let { localized.getString(it.doneness.labelRes) }
                ?: localized.getString(R.string.widget_no_last_timer)
        }
        tile.state = Tile.STATE_INACTIVE
        tile.updateTile()
    }

    companion object {
        fun requestUpdate(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                requestListeningState(
                    context,
                    ComponentName(context, EggTimerTileService::class.java),
                )
            }
        }
    }
}
