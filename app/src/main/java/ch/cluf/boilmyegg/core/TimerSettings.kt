package ch.cluf.boilmyegg.core

/**
 * Derniers réglages de l'écran principal, mémorisés localement entre deux lancements.
 * Modèle pur (sans dépendance Android) : encodage/décodage testable en JUnit.
 */
data class TimerSettings(
    val doneness: Doneness = Doneness.MEDIUM,
    val eggSize: EggSize = EggSize.M,
    val startTemp: StartTemperature = StartTemperature.ROOM,
    val waterMode: WaterMode = WaterMode.BOILING_WATER,
    val plate: PlateType = PlateType.VITROCERAMIQUE,
    val eggCount: Int = 1,
    val altitudeText: String = "0",
) {
    fun sanitized(): TimerSettings = copy(
        eggCount = eggCount.coerceIn(
            CookingCalculator.MIN_EGG_COUNT,
            CookingCalculator.MAX_EGG_COUNT,
        ),
        altitudeText = sanitizeAltitudeText(altitudeText),
    )

    fun toStorage(): Map<String, String> = mapOf(
        KEY_DONENESS to doneness.name,
        KEY_EGG_SIZE to eggSize.name,
        KEY_START_TEMP to startTemp.name,
        KEY_WATER_MODE to waterMode.name,
        KEY_PLATE to plate.name,
        KEY_EGG_COUNT to eggCount.toString(),
        KEY_ALTITUDE to altitudeText,
    )

    companion object {
        const val KEY_DONENESS = "doneness"
        const val KEY_EGG_SIZE = "egg_size"
        const val KEY_START_TEMP = "start_temp"
        const val KEY_WATER_MODE = "water_mode"
        const val KEY_PLATE = "plate"
        const val KEY_EGG_COUNT = "egg_count"
        const val KEY_ALTITUDE = "altitude"

        fun fromStorage(values: Map<String, String?>): TimerSettings {
            val defaults = TimerSettings()
            return TimerSettings(
                doneness = parseEnum<Doneness>(values[KEY_DONENESS]) ?: defaults.doneness,
                eggSize = parseEnum<EggSize>(values[KEY_EGG_SIZE]) ?: defaults.eggSize,
                startTemp = parseEnum<StartTemperature>(values[KEY_START_TEMP]) ?: defaults.startTemp,
                waterMode = parseEnum<WaterMode>(values[KEY_WATER_MODE]) ?: defaults.waterMode,
                plate = parseEnum<PlateType>(values[KEY_PLATE]) ?: defaults.plate,
                eggCount = values[KEY_EGG_COUNT]?.toIntOrNull() ?: defaults.eggCount,
                altitudeText = values[KEY_ALTITUDE] ?: defaults.altitudeText,
            ).sanitized()
        }

        fun sanitizeAltitudeText(raw: String): String {
            val cleaned = raw.filter { ch ->
                ch.isDigit() || ch == '-' || ch == '.' || ch == ','
            }.take(8)
            val parsed = cleaned.replace(',', '.').toDoubleOrNull()
            return if (cleaned.isNotEmpty() && parsed != null && parsed.isFinite()) cleaned else "0"
        }

        private inline fun <reified T : Enum<T>> parseEnum(raw: String?): T? =
            raw?.let { name -> enumValues<T>().firstOrNull { it.name == name } }
    }
}
