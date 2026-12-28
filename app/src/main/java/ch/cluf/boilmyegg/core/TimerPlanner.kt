package ch.cluf.boilmyegg.core

import java.util.Locale

/**
 * Calcul pur (sans Android) du minuteur associé aux derniers réglages mémorisés,
 * partagé entre l'écran principal, le widget et la tuile Quick Settings.
 */
object TimerPlanner {

    /** Altitude effective (m) : texte stocké nettoyé, converti et borné au modèle. */
    fun effectiveAltitudeMeters(settings: TimerSettings): Double {
        val cleaned = settings.sanitized().altitudeText
        val parsed = cleaned.replace(',', '.').toDoubleOrNull() ?: 0.0
        return parsed.coerceIn(
            CookingCalculator.MIN_ALTITUDE_METERS,
            CookingCalculator.MAX_ALTITUDE_METERS,
        )
    }

    fun adjustmentKey(settings: TimerSettings): AdjustmentKey {
        val sanitized = settings.sanitized()
        return AdjustmentKey(
            sanitized.doneness,
            sanitized.eggSize,
            sanitized.startTemp,
            sanitized.waterMode,
            sanitized.plate,
            sanitized.eggCount,
        )
    }

    fun modelSeconds(settings: TimerSettings): Int {
        val sanitized = settings.sanitized()
        return CookingCalculator.cookingTimeSeconds(
            sanitized.doneness,
            sanitized.eggSize,
            sanitized.startTemp,
            effectiveAltitudeMeters(sanitized),
            sanitized.waterMode,
            sanitized.eggCount,
            sanitized.plate,
        )
    }

    fun seconds(settings: TimerSettings, adjustmentFactor: Double?): Int =
        CookingAdjustments.adjustedSeconds(modelSeconds(settings), adjustmentFactor)

    fun formatTime(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        return String.format(Locale.ROOT, "%d:%02d", safe / 60, safe % 60)
    }
}
