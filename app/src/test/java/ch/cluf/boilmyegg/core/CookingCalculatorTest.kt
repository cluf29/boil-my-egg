package ch.cluf.boilmyegg.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CookingCalculatorTest {

    private fun assertSeconds(expected: Int, actual: Int, tolerance: Int = 2) {
        assertEquals(expected.toDouble(), actual.toDouble(), tolerance.toDouble())
    }

    @Test
    fun boilingPointAtSeaLevelIsAbout100C() {
        val boiling = CookingCalculator.boilingPointCelsius(0.0)
        assertEquals(100.0, boiling, 0.1)
    }

    @Test
    fun boilingPointDropsAbout033Per100mNearSeaLevel() {
        val dropPer100m = (CookingCalculator.boilingPointCelsius(0.0) -
            CookingCalculator.boilingPointCelsius(1000.0)) / 10.0
        assertEquals(0.33, dropPer100m, 0.02)
    }

    @Test
    fun boilingPointAtReferenceAltitudes() {
        assertEquals(95.0, CookingCalculator.boilingPointCelsius(1500.0), 0.1)
        assertEquals(90.0, CookingCalculator.boilingPointCelsius(3000.0), 0.2)
        assertEquals(83.3, CookingCalculator.boilingPointCelsius(5000.0), 0.3)
    }

    @Test
    fun boilingPointDecreasesWithAltitude() {
        val altitudes = listOf(-500.0, 0.0, 500.0, 1000.0, 1500.0, 2000.0, 3000.0, 4000.0, 5000.0)
        val points = altitudes.map { CookingCalculator.boilingPointCelsius(it) }
        for (i in 1 until points.size) {
            assertTrue("Le point d'ébullition doit baisser avec l'altitude", points[i] < points[i - 1])
        }
    }

    @Test
    fun referenceTimesAtSeaLevelAmbientMediumEgg() {
        // Échelle française (CNPO / lesoeufs.fr) : 3 / 6 / 9 min depuis la reprise de l'ébullition.
        assertSeconds(180, CookingCalculator.cookingTimeSeconds(Doneness.SOFT, EggSize.M, StartTemperature.ROOM, 0.0))
        assertSeconds(360, CookingCalculator.cookingTimeSeconds(Doneness.MEDIUM, EggSize.M, StartTemperature.ROOM, 0.0))
        assertSeconds(540, CookingCalculator.cookingTimeSeconds(Doneness.HARD, EggSize.M, StartTemperature.ROOM, 0.0))
    }

    @Test
    fun hardFridgeEggAtSeaLevelStaysAroundTenMinutes() {
        // Contrôle demandé : dur M frigo 0 m ≈ 10 min (616 s = 10:16 avec l'échelle 3/6/9).
        val seconds = CookingCalculator.cookingTimeSeconds(Doneness.HARD, EggSize.M, StartTemperature.FRIDGE, 0.0)
        assertSeconds(616, seconds, 3)
        assertTrue("Dur M frigo 0 m doit rester proche de 10 min", seconds in 570..660)
    }

    @Test
    fun referenceTimesAt1500m() {
        // Œuf M, ambiant : +6 % à +15 % selon la cuisson
        assertSeconds(199, CookingCalculator.cookingTimeSeconds(Doneness.SOFT, EggSize.M, StartTemperature.ROOM, 1500.0), 3)
        assertSeconds(403, CookingCalculator.cookingTimeSeconds(Doneness.MEDIUM, EggSize.M, StartTemperature.ROOM, 1500.0), 3)
        assertSeconds(620, CookingCalculator.cookingTimeSeconds(Doneness.HARD, EggSize.M, StartTemperature.ROOM, 1500.0), 3)
    }

    @Test
    fun referenceTimesAt3000m() {
        assertSeconds(224, CookingCalculator.cookingTimeSeconds(Doneness.SOFT, EggSize.M, StartTemperature.ROOM, 3000.0), 4)
        assertSeconds(459, CookingCalculator.cookingTimeSeconds(Doneness.MEDIUM, EggSize.M, StartTemperature.ROOM, 3000.0), 4)
        assertSeconds(737, CookingCalculator.cookingTimeSeconds(Doneness.HARD, EggSize.M, StartTemperature.ROOM, 3000.0), 6)
    }

    @Test
    fun fridgeEggTakesLongerThanAmbientEgg() {
        val altitudes = listOf(0.0, 1500.0, 3000.0)
        for (altitude in altitudes) {
            for (doneness in Doneness.entries) {
                for (size in EggSize.entries) {
                    val ambient = CookingCalculator.cookingTimeSeconds(doneness, size, StartTemperature.ROOM, altitude)
                    val fridge = CookingCalculator.cookingTimeSeconds(doneness, size, StartTemperature.FRIDGE, altitude)
                    assertTrue("Frigo doit être plus long que ambiant ($doneness, $size, $altitude)", fridge > ambient)
                }
            }
        }
    }

    @Test
    fun sizeOrderingIsRespected() {
        for (doneness in Doneness.entries) {
            for (start in StartTemperature.entries) {
                val small = CookingCalculator.cookingTimeSeconds(doneness, EggSize.S, start, 500.0)
                val medium = CookingCalculator.cookingTimeSeconds(doneness, EggSize.M, start, 500.0)
                val large = CookingCalculator.cookingTimeSeconds(doneness, EggSize.L, start, 500.0)
                assertTrue(small < medium && medium < large)
            }
        }
    }

    @Test
    fun donenessOrderingIsRespected() {
        for (size in EggSize.entries) {
            for (start in StartTemperature.entries) {
                val soft = CookingCalculator.cookingTimeSeconds(Doneness.SOFT, size, start, 1000.0)
                val medium = CookingCalculator.cookingTimeSeconds(Doneness.MEDIUM, size, start, 1000.0)
                val hard = CookingCalculator.cookingTimeSeconds(Doneness.HARD, size, start, 1000.0)
                assertTrue(soft < medium && medium < hard)
            }
        }
    }

    @Test
    fun higherAltitudeAlwaysTakesLonger() {
        val altitudes = listOf(0.0, 300.0, 600.0, 1000.0, 1500.0, 2000.0, 3000.0, 4000.0, 5000.0)
        for (doneness in Doneness.entries) {
            for (size in EggSize.entries) {
                for (start in StartTemperature.entries) {
                    val times = altitudes.map {
                        CookingCalculator.cookingTimeSeconds(doneness, size, start, it)
                    }
                    for (i in 1 until times.size) {
                        assertTrue(
                            "Monotonicité altitude ($doneness, $size, $start) vers ${altitudes[i]} m",
                            times[i] > times[i - 1],
                        )
                    }
                }
            }
        }
    }

    @Test
    fun altitudeIsClampedToDocumentedRange() {
        assertEquals(
            CookingCalculator.boilingPointCelsius(-500.0),
            CookingCalculator.boilingPointCelsius(-2000.0),
            1e-9,
        )
        assertEquals(
            CookingCalculator.boilingPointCelsius(5000.0),
            CookingCalculator.boilingPointCelsius(9000.0),
            1e-9,
        )
        assertEquals(
            CookingCalculator.cookingTimeSeconds(Doneness.HARD, EggSize.M, StartTemperature.ROOM, 5000.0),
            CookingCalculator.cookingTimeSeconds(Doneness.HARD, EggSize.M, StartTemperature.ROOM, 12000.0),
        )
    }

    @Test
    fun nonFiniteAltitudeFallsBackSafely() {
        assertEquals(
            CookingCalculator.boilingPointCelsius(0.0),
            CookingCalculator.boilingPointCelsius(Double.NaN),
            1e-9,
        )
        assertSeconds(
            360,
            CookingCalculator.cookingTimeSeconds(Doneness.MEDIUM, EggSize.M, StartTemperature.ROOM, Double.NaN),
            1,
        )
        assertEquals(
            CookingCalculator.boilingPointCelsius(5000.0),
            CookingCalculator.boilingPointCelsius(Double.POSITIVE_INFINITY),
            1e-9,
        )
    }

    @Test
    fun timesStayFiniteAndPositiveAcrossFullRange() {
        val altitudes = listOf(-500.0, -100.0, 0.0, 1500.0, 3000.0, 5000.0)
        for (altitude in altitudes) {
            for (doneness in Doneness.entries) {
                for (size in EggSize.entries) {
                    for (start in StartTemperature.entries) {
                        val seconds = CookingCalculator.cookingTimeSeconds(doneness, size, start, altitude)
                        assertTrue(
                            "Temps invalide à $altitude m ($doneness, $size, $start): $seconds",
                            seconds in 1..3600,
                        )
                    }
                }
            }
        }
    }

    @Test
    fun effectIsSmallAtLowAltitudeAndGrowsWithAltitude() {
        val at0 = CookingCalculator.cookingTimeSeconds(Doneness.MEDIUM, EggSize.M, StartTemperature.ROOM, 0.0)
        val at400 = CookingCalculator.cookingTimeSeconds(Doneness.MEDIUM, EggSize.M, StartTemperature.ROOM, 400.0)
        val at1500 = CookingCalculator.cookingTimeSeconds(Doneness.MEDIUM, EggSize.M, StartTemperature.ROOM, 1500.0)
        val at3000 = CookingCalculator.cookingTimeSeconds(Doneness.MEDIUM, EggSize.M, StartTemperature.ROOM, 3000.0)

        assertTrue("En plaine l'effet reste marginal (< 30 s à 400 m)", at400 - at0 < 30)
        assertTrue(at1500 - at0 > at400 - at0)
        assertTrue(at3000 - at1500 > at1500 - at0)
    }

    // --- Mode eau froide (calibré sur les mesures Lucas 2026-12-28) ---

    @Test
    fun coldWaterReproducesMeasuredValuesAt172m() {
        // Mesures : 172 m, M, ambiant, eau froide dès l'allumage, MOLLET (MEDIUM),
        // plaque vitrocéramique, 1 œuf = 8:00, 2 œufs = 8:30.
        val oneEgg = CookingCalculator.cookingTimeSeconds(
            Doneness.MEDIUM, EggSize.M, StartTemperature.ROOM, 172.0, WaterMode.COLD_WATER, 1, PlateType.VITROCERAMIQUE,
        )
        val twoEggs = CookingCalculator.cookingTimeSeconds(
            Doneness.MEDIUM, EggSize.M, StartTemperature.ROOM, 172.0, WaterMode.COLD_WATER, 2, PlateType.VITROCERAMIQUE,
        )
        val sixEggs = CookingCalculator.cookingTimeSeconds(
            Doneness.MEDIUM, EggSize.M, StartTemperature.ROOM, 172.0, WaterMode.COLD_WATER, 6, PlateType.VITROCERAMIQUE,
        )
        assertEquals(480, oneEgg)
        assertEquals(510, twoEggs)
        assertEquals(630, sixEggs)
    }

    @Test
    fun coldWaterExtrapolatesSoftAndHardWithMeasuredHeatingOffset() {
        // Non mesuré : même temps de chauffe additif que le mollet à l'ancre
        // (offset = 480 − 364 = 116 s) → coque 298 s, dur 664 s à 172 m, M, ambiant, 1 œuf.
        assertSeconds(
            298,
            CookingCalculator.cookingTimeSeconds(Doneness.SOFT, EggSize.M, StartTemperature.ROOM, 172.0, WaterMode.COLD_WATER, 1),
            2,
        )
        assertSeconds(
            664,
            CookingCalculator.cookingTimeSeconds(Doneness.HARD, EggSize.M, StartTemperature.ROOM, 172.0, WaterMode.COLD_WATER, 1),
            3,
        )
        val softBoiling = CookingCalculator.cookingTimeSeconds(Doneness.SOFT, EggSize.M, StartTemperature.ROOM, 172.0)
        val mediumBoiling = CookingCalculator.cookingTimeSeconds(Doneness.MEDIUM, EggSize.M, StartTemperature.ROOM, 172.0)
        val hardBoiling = CookingCalculator.cookingTimeSeconds(Doneness.HARD, EggSize.M, StartTemperature.ROOM, 172.0)
        val softCold = CookingCalculator.cookingTimeSeconds(Doneness.SOFT, EggSize.M, StartTemperature.ROOM, 172.0, WaterMode.COLD_WATER, 1)
        val mediumCold = CookingCalculator.cookingTimeSeconds(Doneness.MEDIUM, EggSize.M, StartTemperature.ROOM, 172.0, WaterMode.COLD_WATER, 1)
        val hardCold = CookingCalculator.cookingTimeSeconds(Doneness.HARD, EggSize.M, StartTemperature.ROOM, 172.0, WaterMode.COLD_WATER, 1)
        // Temps de chauffe mesuré = 480 − 364 = 116 s (≈ 1:56).
        assertEquals(116, mediumCold - mediumBoiling)
        assertEquals(116.0, (softCold - softBoiling).toDouble(), 1.0)
        assertEquals(116.0, (hardCold - hardBoiling).toDouble(), 1.0)
    }

    @Test
    fun boilingWaterIgnoresPlate() {
        for (doneness in Doneness.entries) {
            for (size in EggSize.entries) {
                for (start in StartTemperature.entries) {
                    for (altitude in listOf(0.0, 172.0, 1500.0, 3000.0)) {
                        val legacy = CookingCalculator.cookingTimeSeconds(doneness, size, start, altitude)
                        for (plate in PlateType.entries) {
                            val withPlate = CookingCalculator.cookingTimeSeconds(
                                doneness, size, start, altitude, WaterMode.BOILING_WATER, 1, plate,
                            )
                            assertEquals(legacy, withPlate)
                        }
                    }
                }
            }
        }
    }

    @Test
    fun coldWaterPlateAffectsOnlyHeatingOffset() {
        // Valeurs à 172 m, M, ambiant, 1 œuf (mollet) : induction 7:43, vitrocéramique 8:00, gaz 8:06.
        assertSeconds(
            463,
            CookingCalculator.cookingTimeSeconds(Doneness.MEDIUM, EggSize.M, StartTemperature.ROOM, 172.0, WaterMode.COLD_WATER, 1, PlateType.INDUCTION),
            2,
        )
        assertEquals(
            480,
            CookingCalculator.cookingTimeSeconds(Doneness.MEDIUM, EggSize.M, StartTemperature.ROOM, 172.0, WaterMode.COLD_WATER, 1, PlateType.VITROCERAMIQUE),
        )
        assertSeconds(
            486,
            CookingCalculator.cookingTimeSeconds(Doneness.MEDIUM, EggSize.M, StartTemperature.ROOM, 172.0, WaterMode.COLD_WATER, 1, PlateType.GAZ),
            2,
        )

        for (doneness in Doneness.entries) {
            for (size in EggSize.entries) {
                for (start in StartTemperature.entries) {
                    for (altitude in listOf(0.0, 172.0, 1500.0, 3000.0, 5000.0)) {
                        val boiling = CookingCalculator.cookingTimeSeconds(doneness, size, start, altitude)
                        val byPlate = PlateType.entries.associateWith { plate ->
                            CookingCalculator.cookingTimeSeconds(
                                doneness, size, start, altitude, WaterMode.COLD_WATER, 2, plate,
                            )
                        }
                        for ((plate, seconds) in byPlate) {
                            // La plaque ne multiplie que l'offset de chauffe (116 s × facteur) ;
                            // s'y ajoute le forfait de 30 s du 2e œuf (eggCount = 2 ci-dessus).
                            assertEquals(
                                116.0 * plate.heatingFactor + 30.0,
                                (seconds - boiling).toDouble(),
                                2.0,
                            )
                        }
                        val induction = byPlate.getValue(PlateType.INDUCTION)
                        val vitro = byPlate.getValue(PlateType.VITROCERAMIQUE)
                        val gaz = byPlate.getValue(PlateType.GAZ)
                        assertTrue(
                            "Ordre plaque induction < vitrocéramique < gaz ($doneness, $size, $start, $altitude)",
                            induction < vitro && vitro < gaz,
                        )
                    }
                }
            }
        }
    }

    @Test
    fun coldWaterIsMonotoneInEggCountAndClamped() {
        val altitudes = listOf(0.0, 172.0, 1500.0, 3000.0)
        for (altitude in altitudes) {
            for (doneness in Doneness.entries) {
                for (size in EggSize.entries) {
                    for (start in StartTemperature.entries) {
                        val times = (1..6).map { count ->
                            CookingCalculator.cookingTimeSeconds(
                                doneness, size, start, altitude, WaterMode.COLD_WATER, count,
                            )
                        }
                        for (i in 1 until times.size) {
                            assertTrue(
                                "+30 s par œuf attendu ($doneness, $size, $start, $altitude, ${i + 1} œufs)",
                                times[i] > times[i - 1],
                            )
                        }
                    }
                }
            }
        }
        val one = CookingCalculator.cookingTimeSeconds(
            Doneness.MEDIUM, EggSize.M, StartTemperature.ROOM, 172.0, WaterMode.COLD_WATER, 1,
        )
        val six = CookingCalculator.cookingTimeSeconds(
            Doneness.MEDIUM, EggSize.M, StartTemperature.ROOM, 172.0, WaterMode.COLD_WATER, 6,
        )
        assertEquals(480, one)
        assertEquals(630, six)
        assertEquals(one, CookingCalculator.cookingTimeSeconds(Doneness.MEDIUM, EggSize.M, StartTemperature.ROOM, 172.0, WaterMode.COLD_WATER, 0))
        assertEquals(one, CookingCalculator.cookingTimeSeconds(Doneness.MEDIUM, EggSize.M, StartTemperature.ROOM, 172.0, WaterMode.COLD_WATER, -3))
        assertEquals(six, CookingCalculator.cookingTimeSeconds(Doneness.MEDIUM, EggSize.M, StartTemperature.ROOM, 172.0, WaterMode.COLD_WATER, 7))
        assertEquals(six, CookingCalculator.cookingTimeSeconds(Doneness.MEDIUM, EggSize.M, StartTemperature.ROOM, 172.0, WaterMode.COLD_WATER, 99))
    }

    @Test
    fun boilingWaterModeIsUnaffectedByEggCount() {
        for (doneness in Doneness.entries) {
            for (size in EggSize.entries) {
                for (start in StartTemperature.entries) {
                    for (altitude in listOf(0.0, 172.0, 3000.0)) {
                        val legacy = CookingCalculator.cookingTimeSeconds(doneness, size, start, altitude)
                        val explicit = CookingCalculator.cookingTimeSeconds(
                            doneness, size, start, altitude, WaterMode.BOILING_WATER, 1,
                        )
                        assertEquals(legacy, explicit)
                        for (count in 2..6) {
                            assertEquals(
                                legacy,
                                CookingCalculator.cookingTimeSeconds(
                                    doneness, size, start, altitude, WaterMode.BOILING_WATER, count,
                                ),
                            )
                        }
                    }
                }
            }
        }
    }

    @Test
    fun coldWaterIsMonotoneInAltitudeWithReferenceValues() {
        // M, ambiant, vitrocéramique, 1 œuf / 2 œufs à 1500 m et 3000 m.
        assertSeconds(
            315,
            CookingCalculator.cookingTimeSeconds(Doneness.SOFT, EggSize.M, StartTemperature.ROOM, 1500.0, WaterMode.COLD_WATER, 1),
            3,
        )
        assertSeconds(
            345,
            CookingCalculator.cookingTimeSeconds(Doneness.SOFT, EggSize.M, StartTemperature.ROOM, 1500.0, WaterMode.COLD_WATER, 2),
            3,
        )
        assertSeconds(
            519,
            CookingCalculator.cookingTimeSeconds(Doneness.MEDIUM, EggSize.M, StartTemperature.ROOM, 1500.0, WaterMode.COLD_WATER, 1),
            3,
        )
        assertSeconds(
            736,
            CookingCalculator.cookingTimeSeconds(Doneness.HARD, EggSize.M, StartTemperature.ROOM, 1500.0, WaterMode.COLD_WATER, 1),
            4,
        )
        assertSeconds(
            340,
            CookingCalculator.cookingTimeSeconds(Doneness.SOFT, EggSize.M, StartTemperature.ROOM, 3000.0, WaterMode.COLD_WATER, 1),
            4,
        )
        assertSeconds(
            370,
            CookingCalculator.cookingTimeSeconds(Doneness.SOFT, EggSize.M, StartTemperature.ROOM, 3000.0, WaterMode.COLD_WATER, 2),
            4,
        )

        val altitudes = listOf(0.0, 172.0, 300.0, 600.0, 1000.0, 1500.0, 2000.0, 3000.0, 4000.0, 5000.0)
        for (doneness in Doneness.entries) {
            for (size in EggSize.entries) {
                for (start in StartTemperature.entries) {
                    for (count in listOf(1, 3, 6)) {
                        val times = altitudes.map {
                            CookingCalculator.cookingTimeSeconds(
                                doneness, size, start, it, WaterMode.COLD_WATER, count,
                            )
                        }
                        for (i in 1 until times.size) {
                            assertTrue(
                                "Monotonicité altitude eau froide ($doneness, $size, $start, $count œufs) vers ${altitudes[i]} m",
                                times[i] > times[i - 1],
                            )
                        }
                    }
                }
            }
        }
    }

    @Test
    fun coldWaterPreservesSizeFridgeAndDonenessOrderings() {
        for (altitude in listOf(172.0, 1500.0, 3000.0)) {
            for (doneness in Doneness.entries) {
                for (start in StartTemperature.entries) {
                    val small = CookingCalculator.cookingTimeSeconds(doneness, EggSize.S, start, altitude, WaterMode.COLD_WATER, 2)
                    val medium = CookingCalculator.cookingTimeSeconds(doneness, EggSize.M, start, altitude, WaterMode.COLD_WATER, 2)
                    val large = CookingCalculator.cookingTimeSeconds(doneness, EggSize.L, start, altitude, WaterMode.COLD_WATER, 2)
                    assertTrue("Taille S < M < L en eau froide", small < medium && medium < large)
                }
                for (size in EggSize.entries) {
                    val ambient = CookingCalculator.cookingTimeSeconds(doneness, size, StartTemperature.ROOM, altitude, WaterMode.COLD_WATER, 2)
                    val fridge = CookingCalculator.cookingTimeSeconds(doneness, size, StartTemperature.FRIDGE, altitude, WaterMode.COLD_WATER, 2)
                    assertTrue("Frigo > ambiant en eau froide", fridge > ambient)
                }
            }
            for (size in EggSize.entries) {
                for (start in StartTemperature.entries) {
                    val soft = CookingCalculator.cookingTimeSeconds(Doneness.SOFT, size, start, altitude, WaterMode.COLD_WATER, 2)
                    val medium = CookingCalculator.cookingTimeSeconds(Doneness.MEDIUM, size, start, altitude, WaterMode.COLD_WATER, 2)
                    val hard = CookingCalculator.cookingTimeSeconds(Doneness.HARD, size, start, altitude, WaterMode.COLD_WATER, 2)
                    assertTrue("Coque < mollet < dur en eau froide", soft < medium && medium < hard)
                }
            }
        }
    }

    @Test
    fun coldWaterTimesStayBoundedAcrossFullRange() {
        val altitudes = listOf(-500.0, 0.0, 172.0, 1500.0, 3000.0, 5000.0)
        for (altitude in altitudes) {
            for (doneness in Doneness.entries) {
                for (size in EggSize.entries) {
                    for (start in StartTemperature.entries) {
                        for (count in 1..6) {
                            val seconds = CookingCalculator.cookingTimeSeconds(
                                doneness, size, start, altitude, WaterMode.COLD_WATER, count,
                            )
                            assertTrue(
                                "Temps eau froide invalide à $altitude m ($doneness, $size, $start, $count): $seconds",
                                seconds in 1..3600,
                            )
                        }
                    }
                }
            }
        }
    }
}
