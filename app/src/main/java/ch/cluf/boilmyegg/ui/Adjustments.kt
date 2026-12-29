package ch.cluf.boilmyegg.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ch.cluf.boilmyegg.R
import ch.cluf.boilmyegg.core.AdjustmentKey
import ch.cluf.boilmyegg.core.CookingAdjustments
import ch.cluf.boilmyegg.core.CookingCalculator
import kotlin.math.roundToInt

/**
 * Liste des temps personnels (onglet Réglages) : combinaison localisée, temps
 * personnel et temps estimé à l'altitude courante, suppression individuelle.
 */
@Composable
fun AdjustmentsList(
    adjustments: Map<AdjustmentKey, Double>,
    altitudeMeters: Double,
    onRemove: (AdjustmentKey) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    if (adjustments.isEmpty()) {
        Text(stringResource(R.string.adjustments_empty))
        return
    }
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = stringResource(
                R.string.adjustments_altitude_header,
                altitudeMeters.roundToInt(),
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        adjustments.entries.sortedBy { it.key.storageKey() }.forEach { (key, factor) ->
            val keyModelSeconds = CookingCalculator.cookingTimeSeconds(
                key.doneness,
                key.size,
                key.startTemp,
                altitudeMeters,
                key.waterMode,
                key.eggCount,
                key.plate,
            )
            val keyAdjustedSeconds = CookingAdjustments.adjustedSeconds(keyModelSeconds, factor)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = key.describe(context),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = stringResource(
                            R.string.personal_time_list_entry,
                            formatTime(keyAdjustedSeconds),
                            formatTime(keyModelSeconds),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                TextButton(onClick = { onRemove(key) }) {
                    Text(stringResource(R.string.action_delete))
                }
            }
        }
    }
}
