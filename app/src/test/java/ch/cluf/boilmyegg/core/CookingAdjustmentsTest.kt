package ch.cluf.boilmyegg.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CookingAdjustmentsTest {

    @Test
    fun withoutOverrideReturnsModelTime() {
        assertEquals(480, CookingAdjustments.adjustedSeconds(480, null))
        assertEquals(600, CookingAdjustments.adjustedSeconds(600, 1.0))
    }

    @Test
    fun overrideAppliesFactor() {
        assertEquals(509, CookingAdjustments.adjustedSeconds(480, 1.06))
        assertEquals(510, CookingAdjustments.adjustedSeconds(480, 1.0625))
        assertEquals(240, CookingAdjustments.adjustedSeconds(480, 0.5))
        // Facteur non fini ignoré (garde-fou)
        assertEquals(480, CookingAdjustments.adjustedSeconds(480, Double.NaN))
        assertEquals(480, CookingAdjustments.adjustedSeconds(480, Double.POSITIVE_INFINITY))
    }

    @Test
    fun roundTripObservedEqualsModelRemovesOverride() {
        val model = 480
        val sameFactor = CookingAdjustments.factorForObservedSeconds(model, 480)
        assertNull(sameFactor)
        assertEquals(model, CookingAdjustments.adjustedSeconds(model, sameFactor))

        val observed = CookingAdjustments.parseDurationSeconds("8:30")
        assertEquals(510, observed ?: -1)
        val factor = CookingAdjustments.factorForObservedSeconds(model, observed ?: 0)
        assertEquals(1.0625, factor ?: 0.0, 1e-9)
        assertEquals(510, CookingAdjustments.adjustedSeconds(model, factor))

        assertNull(CookingAdjustments.factorForObservedSeconds(model, 0))
        assertNull(CookingAdjustments.factorForObservedSeconds(model, -10))
        assertNull(CookingAdjustments.factorForObservedSeconds(0, 100))
    }

    @Test
    fun factorIsBounded() {
        assertEquals(0.5, CookingAdjustments.factorForObservedSeconds(600, 30) ?: 0.0, 1e-9)
        assertEquals(2.0, CookingAdjustments.factorForObservedSeconds(480, 5000) ?: 0.0, 1e-9)
        assertEquals(300, CookingAdjustments.adjustedSeconds(600, 0.1))
        assertEquals(960, CookingAdjustments.adjustedSeconds(480, 10.0))
        // Plafond 1 h aligné sur la borne du service
        assertEquals(3600, CookingAdjustments.adjustedSeconds(1971, 2.0))
    }

    @Test
    fun parseDurationSecondsValidatesFormat() {
        assertEquals(510, CookingAdjustments.parseDurationSeconds("8:30") ?: -1)
        assertEquals(480, CookingAdjustments.parseDurationSeconds("08:00") ?: -1)
        assertEquals(599, CookingAdjustments.parseDurationSeconds("9:59") ?: -1)
        assertEquals(0, CookingAdjustments.parseDurationSeconds("0:00") ?: -1)
        assertNull(CookingAdjustments.parseDurationSeconds("830"))
        assertNull(CookingAdjustments.parseDurationSeconds("8:60"))
        assertNull(CookingAdjustments.parseDurationSeconds("8:5"))
        assertNull(CookingAdjustments.parseDurationSeconds(""))
        assertNull(CookingAdjustments.parseDurationSeconds("abc"))
    }

    @Test
    fun stepDurationSecondsMovesByTenSecondsAndOneMinute() {
        assertEquals(490, CookingAdjustments.stepDurationSeconds("8:00", 10, 480))
        assertEquals(470, CookingAdjustments.stepDurationSeconds("8:00", -10, 480))
        assertEquals(540, CookingAdjustments.stepDurationSeconds("8:00", 60, 480))
        assertEquals(420, CookingAdjustments.stepDurationSeconds("8:00", -60, 480))
        // Saisie invalide : départ depuis le temps de repli.
        assertEquals(490, CookingAdjustments.stepDurationSeconds("abc", 10, 480))
        assertEquals(490, CookingAdjustments.stepDurationSeconds("", 10, 480))
    }

    @Test
    fun stepDurationSecondsClampsToServiceBounds() {
        assertEquals(1, CookingAdjustments.stepDurationSeconds("0:01", -10, 480))
        assertEquals(3600, CookingAdjustments.stepDurationSeconds("59:59", 60, 480))
        assertEquals(3600, CookingAdjustments.stepDurationSeconds("", 10, 5000))
        assertEquals(11, CookingAdjustments.stepDurationSeconds("", 10, 0))
    }

    @Test
    fun adjustmentKeyRoundTrips() {
        val key = AdjustmentKey(
            Doneness.SOFT,
            EggSize.M,
            StartTemperature.ROOM,
            WaterMode.COLD_WATER,
            PlateType.VITROCERAMIQUE,
            2,
        )
        assertEquals("SOFT|M|ROOM|COLD_WATER|VITROCERAMIQUE|2", key.storageKey())
        assertEquals(key, AdjustmentKey.fromStorageKey(key.storageKey()))
        assertNull(AdjustmentKey.fromStorageKey("SOFT|M|ROOM|COLD_WATER|VITROCERAMIQUE|9"))
        assertNull(AdjustmentKey.fromStorageKey("SOFT|M|ROOM|COLD_WATER|VITROCERAMIQUE|2|extra"))
        assertNull(AdjustmentKey.fromStorageKey("SOFT|M|ROOM|COLD_WATER|2"))
        assertNull(AdjustmentKey.fromStorageKey("garbage"))

        val oneEgg = AdjustmentKey(
            Doneness.HARD,
            EggSize.L,
            StartTemperature.FRIDGE,
            WaterMode.BOILING_WATER,
            PlateType.GAZ,
            1,
        )
        assertEquals(oneEgg, AdjustmentKey.fromStorageKey(oneEgg.storageKey()))
        assertTrue(oneEgg.storageKey().endsWith("|1"))
    }

    @Test
    fun plateIsPartOfAdjustmentKey() {
        val vitro = AdjustmentKey(
            Doneness.MEDIUM,
            EggSize.M,
            StartTemperature.ROOM,
            WaterMode.COLD_WATER,
            PlateType.VITROCERAMIQUE,
            1,
        )
        val induction = vitro.copy(plate = PlateType.INDUCTION)
        val gaz = vitro.copy(plate = PlateType.GAZ)
        assertTrue(vitro != induction && induction != gaz && vitro != gaz)
        assertTrue(vitro.storageKey() != induction.storageKey())
        assertEquals(induction, AdjustmentKey.fromStorageKey(induction.storageKey()))
        assertEquals(gaz, AdjustmentKey.fromStorageKey(gaz.storageKey()))
        assertTrue(induction.storageKey().contains("INDUCTION"))
        assertTrue(gaz.storageKey().contains("GAZ"))
        assertNull(AdjustmentKey.fromStorageKey("MEDIUM|M|ROOM|COLD_WATER|INCONNUE|1"))
    }
}
