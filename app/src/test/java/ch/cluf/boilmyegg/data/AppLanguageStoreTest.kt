package ch.cluf.boilmyegg.data

import ch.cluf.boilmyegg.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLanguageStoreTest {

    @Test
    fun defaultsToSystemWhenMissingOrUnknown() {
        assertEquals(AppLanguage.SYSTEM, AppLanguagePreferences.resolve(null))
        assertEquals(AppLanguage.SYSTEM, AppLanguagePreferences.resolve(""))
        assertEquals(AppLanguage.SYSTEM, AppLanguagePreferences.resolve("garbage"))
        assertEquals(AppLanguage.SYSTEM, AppLanguagePreferences.resolve("fr"))
    }

    @Test
    fun allLanguageNamesRoundTrip() {
        for (language in AppLanguage.entries) {
            assertEquals(language, AppLanguagePreferences.resolve(language.name))
        }
        assertEquals(AppLanguage.SYSTEM, AppLanguagePreferences.resolve("SYSTEM"))
    }

    @Test
    fun languageTagsMapToExplicitLanguages() {
        assertEquals(AppLanguage.FRENCH, AppLanguagePreferences.fromLanguageTag("fr"))
        assertEquals(AppLanguage.ENGLISH, AppLanguagePreferences.fromLanguageTag("en"))
        assertEquals(AppLanguage.GERMAN, AppLanguagePreferences.fromLanguageTag("de"))
        assertEquals(AppLanguage.ITALIAN, AppLanguagePreferences.fromLanguageTag("it"))
        assertEquals(AppLanguage.SPANISH, AppLanguagePreferences.fromLanguageTag("es"))
        assertEquals(AppLanguage.GERMAN, AppLanguagePreferences.fromLanguageTag("DE-at"))
        assertEquals(AppLanguage.SPANISH, AppLanguagePreferences.fromLanguageTag(" es "))
        assertNull(AppLanguagePreferences.fromLanguageTag(null))
        assertNull(AppLanguagePreferences.fromLanguageTag(""))
        assertNull(AppLanguagePreferences.fromLanguageTag("pt"))
    }

    @Test
    fun systemHasNoTagAndExplicitLanguagesHaveDistinctTags() {
        assertNull(AppLanguage.SYSTEM.languageTag)
        val tags = AppLanguage.entries.mapNotNull { it.languageTag }
        assertEquals(5, tags.size)
        assertEquals(tags.size, tags.distinct().size)
        assertEquals(setOf("fr", "en", "de", "it", "es"), tags.toSet())
    }

    @Test
    fun labelsAreDistinctAndDefined() {
        val labels = AppLanguage.entries.map { it.labelRes }
        assertEquals(labels.size, labels.distinct().size)
        assertTrue(labels.all { it != 0 })
        assertNotNull(AppLanguagePreferences.KEY_LANGUAGE)
    }
}
