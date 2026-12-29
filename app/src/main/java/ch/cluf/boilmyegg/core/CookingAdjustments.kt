package ch.cluf.boilmyegg.core

import kotlin.math.roundToInt

private const val KEY_SEPARATOR = "|"
private val DURATION_REGEX = Regex("^(\\d{1,3}):([0-5]\\d)$")

/**
 * Clé d'un ajustement utilisateur : une combinaison de réglages, SANS altitude.
 * Le facteur stocké s'applique au temps du modèle calculé à l'altitude courante.
 */
data class AdjustmentKey(
    val doneness: Doneness,
    val size: EggSize,
    val startTemp: StartTemperature,
    val waterMode: WaterMode,
    val plate: PlateType,
    val eggCount: Int,
) {
    fun storageKey(): String = listOf(
        doneness.name,
        size.name,
        startTemp.name,
        waterMode.name,
        plate.name,
        eggCount.toString(),
    ).joinToString(KEY_SEPARATOR)

    companion object {
        fun fromStorageKey(raw: String): AdjustmentKey? {
            val parts = raw.split(KEY_SEPARATOR)
            if (parts.size != 6) return null
            val doneness = Doneness.entries.firstOrNull { it.name == parts[0] } ?: return null
            val size = EggSize.entries.firstOrNull { it.name == parts[1] } ?: return null
            val startTemp = StartTemperature.entries.firstOrNull { it.name == parts[2] } ?: return null
            val waterMode = WaterMode.entries.firstOrNull { it.name == parts[3] } ?: return null
            val plate = PlateType.entries.firstOrNull { it.name == parts[4] } ?: return null
            val eggCount = parts[5].toIntOrNull()
                ?.takeIf { it in CookingCalculator.MIN_EGG_COUNT..CookingCalculator.MAX_EGG_COUNT }
                ?: return null
            return AdjustmentKey(doneness, size, startTemp, waterMode, plate, eggCount)
        }
    }
}

/**
 * Application pure d'un facteur d'ajustement utilisateur (Kotlin/JVM, testable sans Android).
 * Le modèle par défaut n'est jamais modifié : temps final = temps modèle × facteur borné.
 */
object CookingAdjustments {
    const val MIN_FACTOR = 0.5
    const val MAX_FACTOR = 2.0

    // Même borne haute que le service (1 h) pour que l'affichage et le timer concordent.
    const val MAX_ADJUSTED_SECONDS = 3600

    /**
     * Facteur = temps constaté / temps modèle, borné à [MIN_FACTOR, MAX_FACTOR].
     * Retourne null si la saisie correspond exactement au temps du modèle (⇒ pas d'override),
     * ou si les durées sont invalides (≤ 0).
     */
    fun factorForObservedSeconds(modelSeconds: Int, observedSeconds: Int): Double? {
        if (modelSeconds <= 0 || observedSeconds <= 0) return null
        if (observedSeconds == modelSeconds) return null
        return (observedSeconds.toDouble() / modelSeconds.toDouble())
            .coerceIn(MIN_FACTOR, MAX_FACTOR)
    }

    /**
     * Applique le facteur (borné, ignoré si null ou non fini) au temps modèle.
     * Retourne entre 1 seconde et MAX_ADJUSTED_SECONDS (1 h).
     */
    fun adjustedSeconds(modelSeconds: Int, factor: Double?): Int {
        if (modelSeconds <= 0) return 1
        if (factor == null || !factor.isFinite()) {
            return modelSeconds.coerceIn(1, MAX_ADJUSTED_SECONDS)
        }
        val bounded = factor.coerceIn(MIN_FACTOR, MAX_FACTOR)
        if (bounded == 1.0) return modelSeconds.coerceIn(1, MAX_ADJUSTED_SECONDS)
        return (modelSeconds * bounded).roundToInt().coerceIn(1, MAX_ADJUSTED_SECONDS)
    }

    /** Parse un temps "mm:ss" (minutes 1–3 chiffres, secondes 00–59) en secondes. */
    fun parseDurationSeconds(text: String): Int? {
        val match = DURATION_REGEX.matchEntire(text.trim()) ?: return null
        val minutes = match.groupValues[1].toIntOrNull() ?: return null
        val seconds = match.groupValues[2].toIntOrNull() ?: return null
        return minutes * 60 + seconds
    }

    /**
     * Applique un pas (±10 s, ±1 min) à un temps saisi ; une saisie invalide
     * repart du temps de repli (temps estimé ou personnel affiché), borné
     * entre 1 s et MAX_ADJUSTED_SECONDS (1 h).
     */
    fun stepDurationSeconds(text: String, deltaSeconds: Int, fallbackSeconds: Int): Int {
        val base = parseDurationSeconds(text)
            ?: fallbackSeconds.coerceIn(1, MAX_ADJUSTED_SECONDS)
        return (base + deltaSeconds).coerceIn(1, MAX_ADJUSTED_SECONDS)
    }
}
