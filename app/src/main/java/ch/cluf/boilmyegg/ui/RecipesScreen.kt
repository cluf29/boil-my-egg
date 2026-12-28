package ch.cluf.boilmyegg.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import ch.cluf.boilmyegg.R
import ch.cluf.boilmyegg.core.AdjustmentKey
import ch.cluf.boilmyegg.core.CookingAdjustments
import ch.cluf.boilmyegg.core.CookingCalculator
import ch.cluf.boilmyegg.core.Doneness
import ch.cluf.boilmyegg.core.EggSize
import ch.cluf.boilmyegg.core.PlateType
import ch.cluf.boilmyegg.core.Recipe
import ch.cluf.boilmyegg.core.RecipeCatalog
import ch.cluf.boilmyegg.core.RecipeTimerPreset
import ch.cluf.boilmyegg.core.StartTemperature
import ch.cluf.boilmyegg.core.WaterMode
import ch.cluf.boilmyegg.data.CookingAdjustmentStore
import ch.cluf.boilmyegg.timer.EggTimerService
import kotlin.math.roundToInt

/**
 * Écran « Recettes » 100 % local : fiches statiques, aucune image, aucun réseau.
 * Les boutons « Lancer le minuteur » reprennent le même chemin que l'écran
 * principal (calcul M/ambiant/1 œuf à l'altitude courante + ajustement local
 * éventuel, puis EggTimerService.start).
 */
@Composable
fun RecipesScreen(
    altitudeMeters: Double,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val adjustmentStore = remember { CookingAdjustmentStore(context) }
    var pendingTimer by remember { mutableStateOf<Pair<Int, String>?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) {
        pendingTimer?.let { (seconds, label) ->
            EggTimerService.start(context, seconds * 1000L, label)
        }
        pendingTimer = null
        onBack()
    }

    fun launchTimer(seconds: Int, label: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            pendingTimer = seconds to label
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            EggTimerService.start(context, seconds * 1000L, label)
            onBack()
        }
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = onBack) {
                            Text(stringResource(R.string.recipes_back))
                        }
                    }
                    Text(
                        text = stringResource(R.string.recipes_title),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = stringResource(
                            R.string.recipes_subtitle,
                            altitudeMeters.roundToInt(),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            items(RecipeCatalog.recipes, key = { it.id }) { recipe ->
                RecipeCard(
                    recipe = recipe,
                    resolveModelTimer = { doneness, waterMode ->
                        val key = AdjustmentKey(
                            doneness,
                            EggSize.M,
                            StartTemperature.ROOM,
                            waterMode,
                            PlateType.VITROCERAMIQUE,
                            1,
                        )
                        val modelSeconds = CookingCalculator.cookingTimeSeconds(
                            doneness,
                            EggSize.M,
                            StartTemperature.ROOM,
                            altitudeMeters,
                            waterMode,
                            1,
                            PlateType.VITROCERAMIQUE,
                        )
                        val factor = adjustmentStore.allFactors()[key]
                        CookingAdjustments.adjustedSeconds(modelSeconds, factor)
                    },
                    onLaunchTimer = { seconds, label -> launchTimer(seconds, label) },
                )
            }

            item {
                Text(
                    text = stringResource(R.string.recipes_safety_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun RecipeCard(
    recipe: Recipe,
    resolveModelTimer: (Doneness, WaterMode) -> Int,
    onLaunchTimer: (Int, String) -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = stringResource(recipe.titleRes),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = stringResource(recipe.timeTextRes),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            for (stepRes in recipe.stepsRes) {
                Text(
                    text = "• " + stringResource(stepRes),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            recipe.equipmentRes?.let { equipmentRes ->
                val equipment = stringResource(equipmentRes)
                Text(
                    text = stringResource(R.string.recipe_equipment, equipment),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (recipe.safetyNote) {
                Text(
                    text = stringResource(R.string.recipe_safety_short),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            when (val preset = recipe.timerPreset) {
                is RecipeTimerPreset.Model -> {
                    val donenessLabel = stringResource(preset.doneness.labelRes)
                    val waterLabel = stringResource(
                        if (preset.waterMode == WaterMode.COLD_WATER) {
                            R.string.water_mode_cold_inline
                        } else {
                            R.string.water_mode_boiling_inline
                        },
                    )
                    val presetLabel = stringResource(
                        R.string.recipe_timer_label,
                        donenessLabel,
                        waterLabel,
                    )
                    val buttonText = stringResource(R.string.recipe_start_timer)
                    Button(
                        onClick = {
                            val seconds = resolveModelTimer(preset.doneness, preset.waterMode)
                            onLaunchTimer(seconds, presetLabel)
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(buttonText)
                    }
                }

                is RecipeTimerPreset.Fixed -> {
                    val presetLabel = stringResource(preset.labelRes)
                    val buttonText = stringResource(
                        R.string.recipe_start_timer_fixed,
                        preset.seconds / 60,
                    )
                    Button(
                        onClick = { onLaunchTimer(preset.seconds, presetLabel) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(buttonText)
                    }
                }

                null -> Unit
            }
        }
    }
}
