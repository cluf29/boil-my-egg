package ch.cluf.boilmyegg.core

import kotlin.math.roundToInt
import org.junit.Assert.assertEquals
import org.junit.Test

class TimerPlannerTest {

    @Test
    fun effectiveAltitudeParsesAndClampsStoredText() {
        assertEquals(172.0, TimerPlanner.effectiveAltitudeMeters(TimerSettings(altitudeText = "172")), 0.0)
        assertEquals(12.5, TimerPlanner.effectiveAltitudeMeters(TimerSettings(altitudeText = "12,5")), 0.0)
        assertEquals(0.0, TimerPlanner.effectiveAltitudeMeters(TimerSettings(altitudeText = "abc")), 0.0)
        assertEquals(
            CookingCalculator.MAX_ALTITUDE_METERS,
            TimerPlanner.effectiveAltitudeMeters(TimerSettings(altitudeText = "9999")),
            0.0,
        )
        assertEquals(
            CookingCalculator.MIN_ALTITUDE_METERS,
            TimerPlanner.effectiveAltitudeMeters(TimerSettings(altitudeText = "-9999")),
            0.0,
        )
    }

    @Test
    fun modelSecondsMatchesCalculatorForBoilingAndColdWater() {
        val boiling = TimerSettings(
            doneness = Doneness.SOFT,
            eggSize = EggSize.L,
            startTemp = StartTemperature.FRIDGE,
            waterMode = WaterMode.BOILING_WATER,
            plate = PlateType.GAZ,
            eggCount = 4,
            altitudeText = "1500",
        )
        val expectedBoiling = CookingCalculator.cookingTimeSeconds(
            Doneness.SOFT,
            EggSize.L,
            StartTemperature.FRIDGE,
            1500.0,
            WaterMode.BOILING_WATER,
            4,
            PlateType.GAZ,
        )
        assertEquals(expectedBoiling, TimerPlanner.modelSeconds(boiling))
        assertEquals(expectedBoiling, TimerPlanner.seconds(boiling, null))

        val coldAnchor = TimerSettings(
            doneness = Doneness.MEDIUM,
            eggSize = EggSize.M,
            startTemp = StartTemperature.ROOM,
            waterMode = WaterMode.COLD_WATER,
            plate = PlateType.VITROCERAMIQUE,
            eggCount = 1,
            altitudeText = "172",
        )
        assertEquals(480, TimerPlanner.modelSeconds(coldAnchor))
    }

    @Test
    fun appliesUserAdjustmentFactor() {
        val settings = TimerSettings(doneness = Doneness.HARD, altitudeText = "172")
        val model = TimerPlanner.modelSeconds(settings)
        assertEquals((model * 1.25).roundToInt(), TimerPlanner.seconds(settings, 1.25))
        assertEquals((model * 0.5).roundToInt(), TimerPlanner.seconds(settings, 0.1))
        assertEquals(model, TimerPlanner.seconds(settings, null))
    }

    @Test
    fun adjustmentKeyIgnoresAltitudeAndUsesSanitizedSettings() {
        val settings = TimerSettings(
            doneness = Doneness.HARD,
            eggSize = EggSize.L,
            startTemp = StartTemperature.FRIDGE,
            waterMode = WaterMode.COLD_WATER,
            plate = PlateType.GAZ,
            eggCount = 99,
            altitudeText = "1500",
        )
        assertEquals(
            AdjustmentKey(
                Doneness.HARD,
                EggSize.L,
                StartTemperature.FRIDGE,
                WaterMode.COLD_WATER,
                PlateType.GAZ,
                CookingCalculator.MAX_EGG_COUNT,
            ),
            TimerPlanner.adjustmentKey(settings),
        )
    }

    @Test
    fun formatTimeUsesMinutesAndTwoDigitSeconds() {
        assertEquals("6:00", TimerPlanner.formatTime(360))
        assertEquals("8:39", TimerPlanner.formatTime(519))
        assertEquals("0:00", TimerPlanner.formatTime(-5))
    }
}
