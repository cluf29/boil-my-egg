package ch.cluf.boilmyegg.data

import android.content.Context
import ch.cluf.boilmyegg.core.TimerSettings
import ch.cluf.boilmyegg.timer.QuickTimerRefresh

/**
 * Stockage local (SharedPreferences privées de l'app) des derniers réglages utilisés.
 * Aucune donnée personnelle, aucun accès réseau.
 */
class TimerSettingsStore(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun get(): TimerSettings {
        val values = prefs.all.mapValues { (_, value) -> value as? String }
        return TimerSettings.fromStorage(values)
    }

    /** Vrai si un dernier minuteur a déjà été enregistré (sinon le widget ouvre l'app). */
    fun hasSaved(): Boolean = prefs.contains(TimerSettings.KEY_DONENESS)

    fun save(settings: TimerSettings) {
        val editor = prefs.edit().clear()
        for ((key, value) in settings.sanitized().toStorage()) {
            editor.putString(key, value)
        }
        editor.apply()
        QuickTimerRefresh.refresh(appContext)
    }

    fun clear() {
        prefs.edit().clear().apply()
        QuickTimerRefresh.refresh(appContext)
    }

    companion object {
        const val PREFS_NAME = "last_settings"
    }
}
