package ch.cluf.boilmyegg.data

import android.content.Context
import androidx.annotation.StringRes
import ch.cluf.boilmyegg.R

/**
 * Langue de l'interface choisie dans l'app. SYSTEM suit la langue du système
 * (ou la langue par app Android 13+) ; les autres forcent une locale.
 * Les noms de langues sont des autonymes (« Français », « English »…).
 */
enum class AppLanguage(
    val languageTag: String?,
    @StringRes val labelRes: Int,
) {
    SYSTEM(null, R.string.language_system),
    FRENCH("fr", R.string.language_french),
    ENGLISH("en", R.string.language_english),
    GERMAN("de", R.string.language_german),
    ITALIAN("it", R.string.language_italian),
    SPANISH("es", R.string.language_spanish),
}

/**
 * Logique pure de lecture de la préférence de langue, testable sans Android.
 * Les valeurs stockées sont les noms d'énumération ; une valeur inconnue ou
 * absente retombe sur SYSTEM (comportement historique : langue du système).
 */
object AppLanguagePreferences {
    const val KEY_LANGUAGE = "app_language"

    fun resolve(raw: String?): AppLanguage =
        AppLanguage.entries.firstOrNull { it.name == raw } ?: AppLanguage.SYSTEM

    /** Associe un tag de langue (« fr », « de-DE », « FR ») à une langue explicite. */
    fun fromLanguageTag(tag: String?): AppLanguage? {
        val normalized = tag?.trim()?.lowercase()?.takeIf { it.isNotEmpty() } ?: return null
        val language = normalized.substringBefore('-')
        return AppLanguage.entries.firstOrNull { it.languageTag == language }
    }
}

/**
 * Préférence locale de langue (SharedPreferences privées `app_settings`, comme
 * la sonnerie de fin). Aucune donnée personnelle, aucun accès réseau.
 */
class AppLanguageStore(context: Context) {

    private val prefs = (context.applicationContext ?: context)
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun get(): AppLanguage = AppLanguagePreferences.resolve(
        prefs.getString(AppLanguagePreferences.KEY_LANGUAGE, null),
    )

    fun set(language: AppLanguage) {
        prefs.edit().putString(AppLanguagePreferences.KEY_LANGUAGE, language.name).apply()
    }

    companion object {
        const val PREFS_NAME = "app_settings"
    }
}
