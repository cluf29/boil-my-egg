package ch.cluf.boilmyegg.tile

import android.app.Activity
import android.os.Bundle
import ch.cluf.boilmyegg.timer.LastTimerLauncher

/**
 * Activité transparente lancée par la tuile Quick Settings via startActivityAndCollapse :
 * démarrer le foreground service depuis une activité évite les restrictions Android 12+
 * de démarrage FGS depuis l'arrière-plan (TileService.onClick n'est pas une exemption
 * fiable, notamment sur Android 14+). Sans dernier minuteur, ouvre l'application.
 */
class EggTimerTileActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!LastTimerLauncher.start(this)) {
            startActivity(LastTimerLauncher.openAppIntent(this))
        }
        finish()
    }
}
