package ch.cluf.boilmyegg.data

import android.content.Context
import ch.cluf.boilmyegg.core.TimerSettings

/**
 * Stockage local (SharedPreferences privées de l'app) des derniers réglages utilisés.
 * Aucune donnée personnelle, aucun accès réseau.
 */
class TimerSettingsStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun get(): TimerSettings {
        val values = prefs.all.mapValues { (_, value) -> value as? String }
        return TimerSettings.fromStorage(values)
    }

    fun save(settings: TimerSettings) {
        val editor = prefs.edit().clear()
        for ((key, value) in settings.sanitized().toStorage()) {
            editor.putString(key, value)
        }
        editor.apply()
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    companion object {
        const val PREFS_NAME = "last_settings"
    }
}
