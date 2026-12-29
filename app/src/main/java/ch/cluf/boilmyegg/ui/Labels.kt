package ch.cluf.boilmyegg.ui

import android.content.Context
import ch.cluf.boilmyegg.R
import ch.cluf.boilmyegg.core.AdjustmentKey
import ch.cluf.boilmyegg.core.Doneness
import ch.cluf.boilmyegg.core.EggSize
import ch.cluf.boilmyegg.core.PlateType
import ch.cluf.boilmyegg.core.WaterMode
import java.util.Locale

/** Description localisée d'une clé d'ajustement (libellés d'enums + pluriel d'œufs). */
fun AdjustmentKey.describe(context: Context): String {
    val eggText = context.resources.getQuantityString(R.plurals.egg_count, eggCount, eggCount)
    return context.getString(
        R.string.adjustment_summary_format,
        context.getString(doneness.labelRes),
        context.getString(size.labelRes),
        context.getString(startTemp.labelRes),
        context.getString(waterMode.labelRes),
        context.getString(plate.labelRes),
        eggText,
    )
}

/** Libellé localisé du minuteur, identique à celui construit par l'écran principal. */
fun timerLabel(
    context: Context,
    doneness: Doneness,
    eggSize: EggSize,
    waterMode: WaterMode,
    plate: PlateType,
    eggCount: Int,
): String {
    val donenessLabel = context.getString(doneness.labelRes)
    val sizeLabel = context.getString(eggSize.labelRes)
    return if (waterMode == WaterMode.COLD_WATER) {
        context.getString(
            R.string.timer_label_cold,
            donenessLabel,
            sizeLabel,
            context.getString(plate.labelRes),
            context.resources.getQuantityString(R.plurals.egg_count, eggCount, eggCount),
        )
    } else {
        context.getString(R.string.timer_label_base, donenessLabel, sizeLabel)
    }
}

/** Formats a duration in seconds as m:ss (or mm:ss above 59 minutes). */
fun formatTime(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.getDefault(), "%d:%02d", minutes, seconds)
}
