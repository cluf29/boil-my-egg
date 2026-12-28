package ch.cluf.boilmyegg.ui

import android.content.Context
import ch.cluf.boilmyegg.R
import ch.cluf.boilmyegg.core.AdjustmentKey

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
