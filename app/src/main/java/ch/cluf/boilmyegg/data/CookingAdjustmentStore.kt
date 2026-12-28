package ch.cluf.boilmyegg.data

import android.content.Context
import ch.cluf.boilmyegg.core.AdjustmentKey
import ch.cluf.boilmyegg.core.CookingAdjustments
import ch.cluf.boilmyegg.timer.QuickTimerRefresh

/**
 * Stockage local (SharedPreferences privées de l'app) des ajustements utilisateur.
 * Format : clé "DONENESS|SIZE|START|WATERMODE|EGGCOUNT" → valeur texte du facteur double.
 * Aucune donnée personnelle, aucun accès réseau.
 */
class CookingAdjustmentStore(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun allFactors(): Map<AdjustmentKey, Double> {
        val result = linkedMapOf<AdjustmentKey, Double>()
        for ((rawKey, rawValue) in prefs.all) {
            val key = AdjustmentKey.fromStorageKey(rawKey) ?: continue
            val value = (rawValue as? String)?.toDoubleOrNull() ?: continue
            if (!value.isFinite()) continue
            val bounded = value.coerceIn(CookingAdjustments.MIN_FACTOR, CookingAdjustments.MAX_FACTOR)
            if (bounded == 1.0) continue
            result[key] = bounded
        }
        return result
    }

    fun setFactor(key: AdjustmentKey, factor: Double) {
        if (!factor.isFinite()) return
        val bounded = factor.coerceIn(CookingAdjustments.MIN_FACTOR, CookingAdjustments.MAX_FACTOR)
        if (bounded == 1.0) {
            remove(key)
            return
        }
        prefs.edit().putString(key.storageKey(), bounded.toString()).apply()
        QuickTimerRefresh.refresh(appContext)
    }

    fun remove(key: AdjustmentKey) {
        prefs.edit().remove(key.storageKey()).apply()
        QuickTimerRefresh.refresh(appContext)
    }

    fun clearAll() {
        prefs.edit().clear().apply()
        QuickTimerRefresh.refresh(appContext)
    }

    companion object {
        const val PREFS_NAME = "cooking_adjustments"
    }
}
