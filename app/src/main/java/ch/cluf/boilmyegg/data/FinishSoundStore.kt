package ch.cluf.boilmyegg.data

import android.content.Context
import androidx.annotation.StringRes
import ch.cluf.boilmyegg.R

enum class FinishSound(@StringRes val labelRes: Int) {
    CHICKEN(R.string.finish_sound_chicken),
    SYSTEM(R.string.finish_sound_system),
}

/**
 * Préférence locale de la sonnerie de fin de cuisson.
 * Relue par le service au moment où le son est joué (changement à chaud possible).
 */
class FinishSoundStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun get(): FinishSound {
        val raw = prefs.getString(KEY_FINISH_SOUND, null)
        return FinishSound.entries.firstOrNull { it.name == raw } ?: FinishSound.CHICKEN
    }

    fun set(sound: FinishSound) {
        prefs.edit().putString(KEY_FINISH_SOUND, sound.name).apply()
    }

    companion object {
        const val PREFS_NAME = "app_settings"
        private const val KEY_FINISH_SOUND = "finish_sound"
    }
}
