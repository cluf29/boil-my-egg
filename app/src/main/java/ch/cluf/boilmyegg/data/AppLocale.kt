package ch.cluf.boilmyegg.data

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import androidx.annotation.RequiresApi
import java.util.Locale

/**
 * Application de la langue de l'interface :
 * - Android 13+ (API 33) : `LocaleManager.setApplicationLocales` (langue par app
 *   intégrée au système, persistée par le framework ; SYSTEM = liste vide) ;
 * - API 26–32 : enveloppe de contexte (`createConfigurationContext`) + recréation
 *   de l'activité, la préférence étant relue depuis SharedPreferences.
 */
object AppLocale {

    fun localeFor(language: AppLanguage): Locale? =
        language.languageTag?.let { Locale.forLanguageTag(it) }

    /** Langue actuellement active : LocaleManager sur 33+, préférence locale sinon. */
    fun currentLanguage(context: Context): AppLanguage {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return currentLanguageFromPlatform(context) ?: AppLanguageStore(context).get()
        }
        return AppLanguageStore(context).get()
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun currentLanguageFromPlatform(context: Context): AppLanguage? {
        val locales = context.getSystemService(LocaleManager::class.java)?.applicationLocales
            ?: return null
        if (locales.isEmpty) return AppLanguage.SYSTEM
        return AppLanguagePreferences.fromLanguageTag(locales[0].language)
    }

    /** Persiste le choix et l'applique immédiatement. */
    fun apply(context: Context, language: AppLanguage) {
        AppLanguageStore(context).set(language)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            applyPlatformLocales(context, language)
        } else {
            context.findActivity()?.recreate()
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun applyPlatformLocales(context: Context, language: AppLanguage) {
        val manager = context.getSystemService(LocaleManager::class.java) ?: return
        val locales = language.languageTag
            ?.let { LocaleList.forLanguageTags(it) }
            ?: LocaleList.getEmptyLocaleList()
        manager.setApplicationLocales(locales)
    }

    /**
     * Contexte localisé à la langue choisie (SYSTEM = contexte tel quel).
     * Utilisé pour les notifications/services sur toutes les versions et comme
     * enveloppe d'activité sur API 26–32.
     */
    fun localizedContext(context: Context): Context {
        val locale = localeFor(currentLanguage(context)) ?: return context
        val configuration = Configuration(context.resources.configuration)
        configuration.setLocale(locale)
        return context.createConfigurationContext(configuration)
    }

    /** Repli API 26–32 pour `Activity.attachBaseContext` ; sur 33+ le framework gère. */
    fun wrapContext(base: Context): Context =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            base
        } else {
            localizedContext(base)
        }

    private fun Context.findActivity(): Activity? {
        var current: Context? = this
        while (current is ContextWrapper) {
            if (current is Activity) return current
            current = current.baseContext
        }
        return null
    }
}
