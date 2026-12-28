package ch.cluf.boilmyegg.core

import org.junit.Assert.assertEquals
import org.junit.Test

class TimerSettingsTest {

    @Test
    fun defaultsMatchAppDefaults() {
        val defaults = TimerSettings()
        assertEquals(Doneness.MEDIUM, defaults.doneness)
        assertEquals(EggSize.M, defaults.eggSize)
        assertEquals(StartTemperature.ROOM, defaults.startTemp)
        assertEquals(WaterMode.BOILING_WATER, defaults.waterMode)
        assertEquals(PlateType.VITROCERAMIQUE, defaults.plate)
        assertEquals(1, defaults.eggCount)
        assertEquals("0", defaults.altitudeText)
        assertEquals(defaults, TimerSettings.fromStorage(emptyMap()))
    }

    @Test
    fun storageRoundTripsAllFields() {
        val settings = TimerSettings(
            doneness = Doneness.HARD,
            eggSize = EggSize.L,
            startTemp = StartTemperature.FRIDGE,
            waterMode = WaterMode.COLD_WATER,
            plate = PlateType.INDUCTION,
            eggCount = 4,
            altitudeText = "172",
        )
        assertEquals(settings, TimerSettings.fromStorage(settings.toStorage()))
    }

    @Test
    fun fromStorageFallsBackPerFieldOnInvalidValues() {
        val stored = mapOf(
            TimerSettings.KEY_DONENESS to "SOFT",
            TimerSettings.KEY_EGG_SIZE to "UNKNOWN",
            TimerSettings.KEY_START_TEMP to "FRIDGE",
            TimerSettings.KEY_WATER_MODE to null,
            TimerSettings.KEY_PLATE to "GAZ",
            TimerSettings.KEY_EGG_COUNT to "99",
            TimerSettings.KEY_ALTITUDE to "abc",
        )
        val settings = TimerSettings.fromStorage(stored)
        assertEquals(Doneness.SOFT, settings.doneness)
        assertEquals(EggSize.M, settings.eggSize)
        assertEquals(StartTemperature.FRIDGE, settings.startTemp)
        assertEquals(WaterMode.BOILING_WATER, settings.waterMode)
        assertEquals(PlateType.GAZ, settings.plate)
        assertEquals(CookingCalculator.MAX_EGG_COUNT, settings.eggCount)
        assertEquals("0", settings.altitudeText)
    }

    @Test
    fun sanitizedClampsEggCount() {
        assertEquals(1, TimerSettings(eggCount = 0).sanitized().eggCount)
        assertEquals(6, TimerSettings(eggCount = 42).sanitized().eggCount)
        assertEquals(3, TimerSettings(eggCount = 3).sanitized().eggCount)
    }

    @Test
    fun sanitizeAltitudeTextValidatesAndBoundsInput() {
        assertEquals("172", TimerSettings.sanitizeAltitudeText("172"))
        assertEquals("-12.5", TimerSettings.sanitizeAltitudeText("-12.5"))
        assertEquals("12,5", TimerSettings.sanitizeAltitudeText("12,5m"))
        assertEquals("0", TimerSettings.sanitizeAltitudeText(""))
        assertEquals("0", TimerSettings.sanitizeAltitudeText("-"))
        assertEquals("0", TimerSettings.sanitizeAltitudeText("abc"))
        assertEquals("12345678", TimerSettings.sanitizeAltitudeText("123456789"))
        assertEquals("0", TimerSettings.sanitizeAltitudeText("12.5.3"))
    }
}
