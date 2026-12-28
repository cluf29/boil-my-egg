package ch.cluf.boilmyegg.data

import ch.cluf.boilmyegg.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FinishSoundStoreTest {

    @Test
    fun defaultsToChickenWhenMissingOrUnknown() {
        assertEquals(FinishSound.CHICKEN, FinishSoundPreferences.resolve(null, null))
        assertEquals(FinishSound.CHICKEN, FinishSoundPreferences.resolve("garbage", null))
        assertEquals(FinishSound.CHICKEN, FinishSoundPreferences.resolve("", ""))
    }

    @Test
    fun legacyAndAllSoundNamesRoundTrip() {
        for (sound in FinishSound.entries) {
            val uri = if (sound == FinishSound.PHONE) {
                "content://media/internal/audio/media/1"
            } else {
                null
            }
            assertEquals(sound, FinishSoundPreferences.resolve(sound.name, uri))
        }
        // Anciennes valeurs déjà enregistrées avant l'ajout des sons.
        assertEquals(FinishSound.CHICKEN, FinishSoundPreferences.resolve("CHICKEN", null))
        assertEquals(FinishSound.SYSTEM, FinishSoundPreferences.resolve("SYSTEM", null))
    }

    @Test
    fun phoneRequiresNormalizedUri() {
        assertEquals(
            FinishSound.PHONE,
            FinishSoundPreferences.resolve("PHONE", "  content://media/internal/audio/media/42  "),
        )
        assertEquals("content://x", FinishSoundPreferences.normalizePhoneUri("  content://x \n"))
        assertNull(FinishSoundPreferences.normalizePhoneUri("   "))
        assertNull(FinishSoundPreferences.normalizePhoneUri(null))
        assertEquals(FinishSound.CHICKEN, FinishSoundPreferences.resolve("PHONE", null))
        assertEquals(FinishSound.CHICKEN, FinishSoundPreferences.resolve("PHONE", "  "))
    }

    @Test
    fun bundledSoundsHaveRawResourcesAndPhoneAndSystemDoNot() {
        assertEquals(R.raw.poule, FinishSound.CHICKEN.rawRes)
        assertEquals(R.raw.caquetement, FinishSound.HEN.rawRes)
        assertEquals(R.raw.coq, FinishSound.ROOSTER.rawRes)
        assertEquals(R.raw.poules, FinishSound.HENS.rawRes)
        assertNotNull(FinishSound.CHICKEN.rawRes)
        assertNull(FinishSound.PHONE.rawRes)
        assertNull(FinishSound.SYSTEM.rawRes)
    }

    @Test
    fun labelsAreDistinctAndDefined() {
        val labels = FinishSound.entries.map { it.labelRes }
        assertEquals(labels.size, labels.distinct().size)
        assertTrue(labels.all { it != 0 })
    }
}
