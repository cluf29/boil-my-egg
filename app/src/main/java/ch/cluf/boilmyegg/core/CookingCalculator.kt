package ch.cluf.boilmyegg.core

import androidx.annotation.StringRes
import ch.cluf.boilmyegg.R
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Type de cuisson. Les temps et températures cibles sont les paramètres du modèle
 * documenté dans docs/cooking-model.md (hypothèses de calibration, pas des constantes physiques).
 */
enum class Doneness(
    @StringRes val labelRes: Int,
    val baseMinutes: Double,
    val targetTempC: Double,
) {
    // Échelle française de référence (CNPO / lesoeufs.fr), depuis la reprise de l'ébullition.
    SOFT(R.string.doneness_soft, 3.0, 65.0),
    MEDIUM(R.string.doneness_medium, 6.0, 70.0),
    HARD(R.string.doneness_hard, 9.0, 78.0),
}

/**
 * Taille d'œuf. Le facteur approxime le temps de diffusion thermique (masse^(2/3)).
 */
enum class EggSize(@StringRes val labelRes: Int, val timeFactor: Double) {
    S(R.string.egg_size_s, 0.9),
    M(R.string.egg_size_m, 1.0),
    L(R.string.egg_size_l, 1.1),
}

/**
 * Température initiale de l'œuf au moment où il est plongé dans l'eau.
 */
enum class StartTemperature(@StringRes val labelRes: Int, val initialTempC: Double) {
    FRIDGE(R.string.start_temp_fridge, 4.0),
    ROOM(R.string.start_temp_room, 20.0),
}

/**
 * Mode de départ de la cuisson.
 * - BOILING_WATER : œuf plongé dans l'eau déjà bouillante (modèle historique, inchangé).
 * - COLD_WATER : œuf dans l'eau froide, plaque à fond, décompte depuis l'allumage.
 */
enum class WaterMode(@StringRes val labelRes: Int) {
    BOILING_WATER(R.string.water_mode_boiling),
    COLD_WATER(R.string.water_mode_cold),
}

/**
 * Type de plaque, utilisé uniquement pour le temps de chauffe du mode COLD_WATER.
 * Facteurs approximatifs (non mesurés) appliqués à l'offset de chauffe ;
 * VITROCERAMIQUE est la référence mesurée (×1,00). Effet nul en BOILING_WATER.
 */
enum class PlateType(@StringRes val labelRes: Int, val heatingFactor: Double) {
    VITROCERAMIQUE(R.string.plate_vitro, 1.0),
    INDUCTION(R.string.plate_induction, 0.85),
    GAZ(R.string.plate_gas, 1.05),
}

/**
 * Calcul pur (Kotlin/JVM, sans dépendance Android) du point d'ébullition et du
 * temps de cuisson estimé. Voir docs/cooking-model.md pour les formules et limites.
 */
object CookingCalculator {
    const val MIN_ALTITUDE_METERS = -500.0
    const val MAX_ALTITUDE_METERS = 5000.0
    const val MIN_EGG_COUNT = 1
    const val MAX_EGG_COUNT = 6

    // Ancrage mesuré par Lucas (2026-12-28) : 172 m, taille M, ambiant, eau froide,
    // MOLLET (MEDIUM, corrigé par Lucas), plaque vitrocéramique, 1 œuf = 8 min 00 s,
    // 2 œufs = 8 min 30 s. La différence avec le temps eau bouillante MOLLET à 172 m
    // donne le temps de chauffe de référence (480 − 364 = 116 s ≈ 1 min 56 s),
    // multiplié par le facteur de plaque ; ajouté à toutes les cuissons
    // (SOFT/HARD non mesurés : extrapolation additive).
    const val COLD_WATER_ANCHOR_ALTITUDE_METERS = 172.0
    const val COLD_WATER_ANCHOR_SECONDS = 480
    const val COLD_WATER_SECONDS_PER_EXTRA_EGG = 30

    // Atmosphère standard (troposphère) : P = 1013,25 * (1 - 2,25577e-5 * h)^5,25588 hPa
    private const val SEA_LEVEL_PRESSURE_HPA = 1013.25
    private const val TROPOSPHERE_COEFF = 2.25577e-5
    private const val TROPOSPHERE_EXPONENT = 5.25588

    // Équation d'Antoine pour l'eau (1–100 °C, P en mmHg, T en °C)
    private const val HPA_TO_MMHG = 0.750061683
    private const val ANTOINE_A = 8.07131
    private const val ANTOINE_B = 1730.63
    private const val ANTOINE_C = 233.426
    private const val SEA_LEVEL_BOILING_C = 100.0

    // Garde-fou numérique : avec l'altitude bornée, T_b >= 83,3 °C > cible max 78 °C.
    // Ce plancher rend une division par zéro ou un log non défini structurellement impossible.
    private const val MIN_TEMP_MARGIN_C = 0.5

    /**
     * Point d'ébullition de l'eau (°C) à l'altitude donnée (m), bornée à
     * [MIN_ALTITUDE_METERS, MAX_ALTITUDE_METERS]. Environ 100 °C à 0 m et
     * -0,33 °C par 100 m au voisinage du niveau de la mer.
     */
    fun boilingPointCelsius(altitudeMeters: Double): Double {
        val safeAltitude = if (altitudeMeters.isNaN()) 0.0 else altitudeMeters
        val altitude = safeAltitude.coerceIn(MIN_ALTITUDE_METERS, MAX_ALTITUDE_METERS)
        val pressureHpa = SEA_LEVEL_PRESSURE_HPA *
            (1.0 - TROPOSPHERE_COEFF * altitude).pow(TROPOSPHERE_EXPONENT)
        val pressureMmHg = pressureHpa * HPA_TO_MMHG
        return ANTOINE_B / (ANTOINE_A - log10(pressureMmHg)) - ANTOINE_C
    }

    /**
     * Temps de cuisson estimé en secondes.
     *
     * BOILING_WATER (défaut) : eau déjà bouillante, comportement historique strictement
     * inchangé, `eggCount` ignoré.
     *
     * COLD_WATER : eau froide au départ, décompte depuis l'allumage. Le temps est
     * le temps eau bouillante (altitude, taille, température, cuisson) auquel on
     * ajoute le temps de chauffe mesuré à l'ancre MOLLET (480 s − t_boiling(MEDIUM,
     * M, AMBIANT, 172 m) = 116 s) multiplié par le facteur de plaque, puis 30 s
     * par œuf au-delà du premier. En BOILING_WATER, `eggCount` et `plate` sont ignorés.
     */
    fun cookingTimeSeconds(
        doneness: Doneness,
        size: EggSize,
        start: StartTemperature,
        altitudeMeters: Double,
        waterMode: WaterMode = WaterMode.BOILING_WATER,
        eggCount: Int = 1,
        plate: PlateType = PlateType.VITROCERAMIQUE,
    ): Int {
        val boilingSeconds = boilingWaterSeconds(doneness, size, start, altitudeMeters)
        if (waterMode == WaterMode.BOILING_WATER) {
            return boilingSeconds
        }

        val count = eggCount.coerceIn(MIN_EGG_COUNT, MAX_EGG_COUNT)
        val anchorBoilingSeconds = boilingWaterSeconds(
            Doneness.MEDIUM,
            EggSize.M,
            StartTemperature.ROOM,
            COLD_WATER_ANCHOR_ALTITUDE_METERS,
        ).coerceAtLeast(1)
        val heatingOffsetSeconds =
            (COLD_WATER_ANCHOR_SECONDS - anchorBoilingSeconds).coerceAtLeast(0) * plate.heatingFactor
        val extraEggs = COLD_WATER_SECONDS_PER_EXTRA_EGG.toDouble() * (count - 1)
        return (boilingSeconds.toDouble() + heatingOffsetSeconds + extraEggs)
            .roundToInt()
            .coerceAtLeast(1)
    }

    /**
     * Modèle historique eau bouillante :
     * temps ∝ ln((T_ébullition - T_départ) / (T_ébullition - T_cible)),
     * normalisé sur les valeurs de référence à 0 m, eau bouillante, œuf ambiant,
     * puis multiplié par le facteur de taille.
     */
    private fun boilingWaterSeconds(
        doneness: Doneness,
        size: EggSize,
        start: StartTemperature,
        altitudeMeters: Double,
    ): Int {
        val boiling = boilingPointCelsius(altitudeMeters)
        val target = doneness.targetTempC
        val referenceNumerator = (SEA_LEVEL_BOILING_C - StartTemperature.ROOM.initialTempC)
            .coerceAtLeast(MIN_TEMP_MARGIN_C)
        val referenceDenominator = (SEA_LEVEL_BOILING_C - target)
            .coerceAtLeast(MIN_TEMP_MARGIN_C)
        val referenceLog = ln(referenceNumerator / referenceDenominator).coerceAtLeast(MIN_TEMP_MARGIN_C)
        val currentNumerator = (boiling - start.initialTempC).coerceAtLeast(MIN_TEMP_MARGIN_C)
        val currentDenominator = (boiling - target).coerceAtLeast(MIN_TEMP_MARGIN_C)
        val currentLog = ln(currentNumerator / currentDenominator)
        val minutes = doneness.baseMinutes * size.timeFactor * (currentLog / referenceLog)
        return (minutes * 60.0).roundToInt().coerceAtLeast(1)
    }
}
