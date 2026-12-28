package ch.cluf.boilmyegg.data

import android.content.Context
import androidx.annotation.RawRes
import androidx.annotation.StringRes
import ch.cluf.boilmyegg.R

enum class FinishSound(
    @StringRes val labelRes: Int,
    @RawRes val rawRes: Int? = null,
) {
    CHICKEN(R.string.finish_sound_chicken, R.raw.poule),
    HEN(R.string.finish_sound_hen, R.raw.caquetement),
    ROOSTER(R.string.finish_sound_rooster, R.raw.coq),
    HENS(R.string.finish_sound_hens, R.raw.poules),
    PHONE(R.string.finish_sound_phone),
    SYSTEM(R.string.finish_sound_system),
}

/**
 * Logique pure de lecture/écriture de la préférence de sonnerie, testable
 * sans Android. Les valeurs stockées sont les noms d'énumération ; une valeur
 * inconnue ou un choix « téléphone » sans URI retombe sur le son par défaut.
 */
object FinishSoundPreferences {
    const val KEY_FINISH_SOUND = "finish_sound"
    const val KEY_PHONE_URI = "finish_sound_uri"

    fun normalizePhoneUri(raw: String?): String? =
        raw?.trim()?.takeIf { it.isNotEmpty() }

    fun resolve(rawSound: String?, rawPhoneUri: String?): FinishSound {
        val stored = FinishSound.entries.firstOrNull { it.name == rawSound }
            ?: FinishSound.CHICKEN
        if (stored == FinishSound.PHONE && normalizePhoneUri(rawPhoneUri) == null) {
            return FinishSound.CHICKEN
        }
        return stored
    }
}

/**
 * Préférence locale de la sonnerie de fin de cuisson.
 * Relue par le service au moment où le son est joué (changement à chaud possible).
 */
class FinishSoundStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun get(): FinishSound = FinishSoundPreferences.resolve(
        prefs.getString(FinishSoundPreferences.KEY_FINISH_SOUND, null),
        getPhoneUri(),
    )

    fun set(sound: FinishSound) {
        prefs.edit().putString(FinishSoundPreferences.KEY_FINISH_SOUND, sound.name).apply()
    }

    fun getPhoneUri(): String? = FinishSoundPreferences.normalizePhoneUri(
        prefs.getString(FinishSoundPreferences.KEY_PHONE_URI, null),
    )

    /** Enregistre l'URI choisie dans le sélecteur système et la sélectionne. */
    fun setPhoneUri(uri: String) {
        val normalized = FinishSoundPreferences.normalizePhoneUri(uri) ?: return
        prefs.edit()
            .putString(FinishSoundPreferences.KEY_PHONE_URI, normalized)
            .putString(FinishSoundPreferences.KEY_FINISH_SOUND, FinishSound.PHONE.name)
            .apply()
    }

    companion object {
        const val PREFS_NAME = "app_settings"
    }
}
