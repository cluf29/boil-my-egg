package ch.cluf.boilmyegg.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.SystemClock
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import ch.cluf.boilmyegg.core.AdjustmentKey
import ch.cluf.boilmyegg.core.CookingAdjustments
import ch.cluf.boilmyegg.core.CookingCalculator
import ch.cluf.boilmyegg.core.Doneness
import ch.cluf.boilmyegg.core.EggSize
import ch.cluf.boilmyegg.core.PlateType
import ch.cluf.boilmyegg.core.StartTemperature
import ch.cluf.boilmyegg.core.WaterMode
import ch.cluf.boilmyegg.data.CookingAdjustmentStore
import ch.cluf.boilmyegg.data.FinishSound
import ch.cluf.boilmyegg.data.FinishSoundStore
import ch.cluf.boilmyegg.location.AltitudeProvider
import ch.cluf.boilmyegg.timer.EggTimerService
import ch.cluf.boilmyegg.timer.EggTimerState
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

@Composable
fun EggTimerScreen(onOpenRecipes: (Double) -> Unit = {}) {
    val context = LocalContext.current
    val altitudeProvider = remember { AltitudeProvider(context) }
    val adjustmentStore = remember { CookingAdjustmentStore(context) }
    val soundStore = remember { FinishSoundStore(context) }
    val timerState by EggTimerState.state.collectAsState()

    var doneness by rememberSaveable { mutableStateOf(Doneness.MEDIUM) }
    var eggSize by rememberSaveable { mutableStateOf(EggSize.M) }
    var startTemp by rememberSaveable { mutableStateOf(StartTemperature.ROOM) }
    var waterMode by rememberSaveable { mutableStateOf(WaterMode.BOILING_WATER) }
    var plate by rememberSaveable { mutableStateOf(PlateType.VITROCERAMIQUE) }
    var eggCount by rememberSaveable { mutableStateOf(1) }
    var altitudeText by rememberSaveable { mutableStateOf("0") }
    var altitudeFeedback by remember { mutableStateOf<String?>(null) }
    var adjustments by remember { mutableStateOf(adjustmentStore.allFactors()) }
    var showAdjustDialog by remember { mutableStateOf(false) }
    var showAdjustmentsDialog by remember { mutableStateOf(false) }
    var adjustInputText by remember { mutableStateOf("") }
    var adjustError by remember { mutableStateOf<String?>(null) }
    var finishSound by rememberSaveable { mutableStateOf(soundStore.get()) }

    val isIdle = timerState is EggTimerState.State.Idle

    val parsedAltitude = altitudeText.replace(',', '.').toDoubleOrNull()
    val effectiveAltitude = (parsedAltitude ?: 0.0)
        .coerceIn(CookingCalculator.MIN_ALTITUDE_METERS, CookingCalculator.MAX_ALTITUDE_METERS)
    val altitudeInputFeedback = when {
        parsedAltitude == null -> "Altitude invalide : 0 m utilisé."
        parsedAltitude < CookingCalculator.MIN_ALTITUDE_METERS ||
            parsedAltitude > CookingCalculator.MAX_ALTITUDE_METERS ->
            "Altitude bornée à ${effectiveAltitude.roundToInt()} m (plage −500 à 5000 m)."
        else -> null
    }
    val boilingPoint = CookingCalculator.boilingPointCelsius(effectiveAltitude)
    val adjustmentKey = AdjustmentKey(doneness, eggSize, startTemp, waterMode, plate, eggCount)
    val modelTimeSeconds = remember(
        doneness,
        eggSize,
        startTemp,
        effectiveAltitude,
        waterMode,
        eggCount,
        plate,
    ) {
        CookingCalculator.cookingTimeSeconds(
            doneness,
            eggSize,
            startTemp,
            effectiveAltitude,
            waterMode,
            eggCount,
            plate,
        )
    }
    val currentFactor = adjustments[adjustmentKey]
    val timeSeconds = CookingAdjustments.adjustedSeconds(modelTimeSeconds, currentFactor)
    val timerLabel = buildString {
        append("${doneness.label} (${eggSize.label})")
        if (waterMode == WaterMode.COLD_WATER) {
            append(" · eau froide · ${plate.label} · $eggCount œuf")
            if (eggCount > 1) append("s")
        }
    }

    fun detectAltitude() {
        altitudeFeedback = "Recherche de la position…"
        altitudeProvider.requestAltitude { altitude ->
            if (altitude != null && altitude.isFinite()) {
                val bounded = altitude.coerceIn(
                    CookingCalculator.MIN_ALTITUDE_METERS,
                    CookingCalculator.MAX_ALTITUDE_METERS,
                )
                val rounded = bounded.roundToInt()
                altitudeText = rounded.toString()
                altitudeFeedback = if (rounded != altitude.roundToInt()) {
                    "Altitude GPS bornée à $rounded m (plage −500 à 5000 m)."
                } else {
                    "Altitude détectée : $rounded m"
                }
            } else {
                altitudeFeedback = "Position indisponible : saisissez l'altitude à la main."
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            detectAltitude()
        } else {
            altitudeFeedback = "Localisation refusée : saisissez l'altitude à la main."
        }
    }

    var pendingTimer by remember { mutableStateOf<Pair<Int, String>?>(null) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) {
        pendingTimer?.let { (seconds, label) ->
            EggTimerService.start(context, seconds * 1000L, label)
        }
        pendingTimer = null
    }

    val startTimer = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            pendingTimer = timeSeconds to timerLabel
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            EggTimerService.start(context, timeSeconds * 1000L, timerLabel)
        }
    }

    val running = timerState as? EggTimerState.State.Running
    var nowElapsed by remember { mutableStateOf(SystemClock.elapsedRealtime()) }
    LaunchedEffect(running != null) {
        if (running != null) {
            while (true) {
                nowElapsed = SystemClock.elapsedRealtime()
                delay(200L)
            }
        }
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Boil My Egg",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = { onOpenRecipes(effectiveAltitude) }) {
                        Text("Recettes")
                    }
                }
                Text(
                    text = "Minuteur d'œufs ajusté à l'altitude",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Altitude", style = MaterialTheme.typography.titleMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = altitudeText,
                        onValueChange = { value ->
                            altitudeText = value.filter { ch ->
                                ch.isDigit() || ch == '-' || ch == '.' || ch == ','
                            }.take(8)
                        },
                        modifier = Modifier.weight(1f),
                        enabled = isIdle,
                        singleLine = true,
                        label = { Text("Altitude (m)") },
                        isError = parsedAltitude == null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                    Spacer(Modifier.width(12.dp))
                    Button(
                        onClick = {
                            if (altitudeProvider.hasPermission()) {
                                detectAltitude()
                            } else {
                                locationPermissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION,
                                    ),
                                )
                            }
                        },
                        enabled = isIdle,
                    ) {
                        Text("Détecter")
                    }
                }
                Text(
                    text = String.format(
                        Locale.getDefault(),
                        "Ébullition de l'eau : %.1f °C",
                        boilingPoint,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
                altitudeInputFeedback?.let { message ->
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                altitudeFeedback?.let { message ->
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            ChipRow(
                title = "Cuisson",
                options = Doneness.entries,
                selected = doneness,
                enabled = isIdle,
                label = { it.label },
                onSelect = { doneness = it },
            )

            ChipRow(
                title = "Taille",
                options = EggSize.entries,
                selected = eggSize,
                enabled = isIdle,
                label = { it.label },
                onSelect = { eggSize = it },
            )

            ChipRow(
                title = "Température de l'œuf",
                options = StartTemperature.entries,
                selected = startTemp,
                enabled = isIdle,
                label = { it.label },
                onSelect = { startTemp = it },
            )

            ChipRow(
                title = "Départ",
                options = WaterMode.entries,
                selected = waterMode,
                enabled = isIdle,
                label = { it.label },
                onSelect = { waterMode = it },
            )
            Text(
                text = if (waterMode == WaterMode.COLD_WATER) {
                    "Eau froide : œufs déposés avant l'allumage, décompte depuis l'allumage. " +
                        "Calibré sur : plaque vitrocéramique à fond, petite casserole, eau juste à couvert. " +
                        "Facteurs plaque estimés : induction ×0,85 · vitrocéramique ×1,00 · gaz ×1,05."
                } else {
                    "Eau bouillante : le nombre d'œufs et la plaque ne changent pas le temps."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (waterMode == WaterMode.COLD_WATER) {
                ChipRow(
                    title = "Plaque",
                    options = PlateType.entries,
                    selected = plate,
                    enabled = isIdle,
                    label = { it.label },
                    onSelect = { plate = it },
                )
            }

            EggCountRow(
                selected = eggCount,
                enabled = isIdle,
                onSelect = { eggCount = it },
            )

            Text(
                text = "Œufs peu cuits (à la coque, mollet, pochés) déconseillés aux personnes " +
                    "fragiles : femmes enceintes, jeunes enfants, personnes âgées ou " +
                    "immunodéprimées (recommandation Santé publique France / OFSP).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    when (val state = timerState) {
                        is EggTimerState.State.Running -> {
                            val remainingMs = (state.endElapsedMs - nowElapsed).coerceAtLeast(0L)
                            val remainingSeconds = ((remainingMs + 999L) / 1000L).toInt()
                            Text(
                                text = formatTime(remainingSeconds),
                                fontSize = 64.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(state.label, style = MaterialTheme.typography.bodyLarge)
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = { EggTimerService.cancel(context) },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text("Annuler")
                            }
                        }

                        is EggTimerState.State.Finished -> {
                            Text(
                                text = "0:00",
                                fontSize = 64.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Text("C'est prêt !", style = MaterialTheme.typography.titleLarge)
                            Text(state.label, style = MaterialTheme.typography.bodyLarge)
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = { EggTimerState.dismissFinished() },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text("Nouveau minuteur")
                            }
                        }

                        EggTimerState.State.Idle -> {
                            Text(
                                text = formatTime(timeSeconds),
                                fontSize = 64.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            if (currentFactor != null) {
                                Text(
                                    text = "ajusté ×" + String.format(Locale.getDefault(), "%.2f", currentFactor),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                TextButton(
                                    onClick = {
                                        adjustmentStore.remove(adjustmentKey)
                                        adjustments = adjustmentStore.allFactors()
                                    },
                                ) {
                                    Text("Revenir au modèle")
                                }
                            } else {
                                Text("Temps estimé", style = MaterialTheme.typography.bodyLarge)
                            }
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = startTimer,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text("Démarrer")
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(
                                    onClick = {
                                        adjustInputText = formatTime(timeSeconds)
                                        adjustError = null
                                        showAdjustDialog = true
                                    },
                                ) {
                                    Text("Ajuster")
                                }
                                TextButton(
                                    onClick = { showAdjustmentsDialog = true },
                                ) {
                                    Text("Mes ajustements (${adjustments.size})")
                                }
                            }
                        }
                    }
                }
            }

            ChipRow(
                title = "Sonnerie de fin",
                options = FinishSound.entries,
                selected = finishSound,
                enabled = true,
                label = { it.label },
                onSelect = { selected ->
                    finishSound = selected
                    soundStore.set(selected)
                },
            )
        }
    }

    if (showAdjustDialog) {
        AlertDialog(
            onDismissRequest = { showAdjustDialog = false },
            title = { Text("Ajuster le temps") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = adjustmentKey.describe() + " — modèle : " + formatTime(modelTimeSeconds),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = adjustInputText,
                        onValueChange = { value ->
                            adjustInputText = value
                            adjustError = null
                        },
                        singleLine = true,
                        label = { Text("Temps constaté (mm:ss)") },
                        isError = adjustError != null,
                    )
                    Text(
                        text = "Facteur borné entre ×0,50 et ×2,00. Saisir le temps du modèle supprime l'ajustement.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    adjustError?.let { message ->
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val observedSeconds = CookingAdjustments.parseDurationSeconds(adjustInputText)
                        if (observedSeconds == null || observedSeconds <= 0) {
                            adjustError = "Format attendu : mm:ss (ex. 8:30)"
                        } else {
                            val factor = CookingAdjustments.factorForObservedSeconds(
                                modelTimeSeconds,
                                observedSeconds,
                            )
                            if (factor == null) {
                                adjustmentStore.remove(adjustmentKey)
                            } else {
                                adjustmentStore.setFactor(adjustmentKey, factor)
                            }
                            adjustments = adjustmentStore.allFactors()
                            showAdjustDialog = false
                        }
                    },
                ) {
                    Text("Enregistrer")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAdjustDialog = false }) {
                    Text("Annuler")
                }
            },
        )
    }

    if (showAdjustmentsDialog) {
        AlertDialog(
            onDismissRequest = { showAdjustmentsDialog = false },
            title = { Text("Mes ajustements") },
            text = {
                if (adjustments.isEmpty()) {
                    Text("Aucun ajustement enregistré.")
                } else {
                    Column(
                        modifier = Modifier
                            .heightIn(max = 360.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "Temps à l'altitude actuelle (${effectiveAltitude.roundToInt()} m) :",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        adjustments.entries.sortedBy { it.key.describe() }.forEach { (key, factor) ->
                            val keyModelSeconds = CookingCalculator.cookingTimeSeconds(
                                key.doneness,
                                key.size,
                                key.startTemp,
                                effectiveAltitude,
                                key.waterMode,
                                key.eggCount,
                                key.plate,
                            )
                            val keyAdjustedSeconds = CookingAdjustments.adjustedSeconds(
                                keyModelSeconds,
                                factor,
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = key.describe(),
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                    Text(
                                        text = "→ " + formatTime(keyAdjustedSeconds) +
                                            " (×" + String.format(Locale.getDefault(), "%.2f", factor) + ")",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                TextButton(
                                    onClick = {
                                        adjustmentStore.remove(key)
                                        adjustments = adjustmentStore.allFactors()
                                    },
                                ) {
                                    Text("Supprimer")
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAdjustmentsDialog = false }) {
                    Text("Fermer")
                }
            },
            dismissButton = {
                if (adjustments.isNotEmpty()) {
                    TextButton(
                        onClick = {
                            adjustmentStore.clearAll()
                            adjustments = adjustmentStore.allFactors()
                        },
                    ) {
                        Text("Tout effacer")
                    }
                }
            },
        )
    }
}

@Composable
private fun <T> ChipRow(
    title: String,
    options: List<T>,
    selected: T,
    enabled: Boolean,
    label: (T) -> String,
    onSelect: (T) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { option ->
                FilterChip(
                    selected = option == selected,
                    onClick = { onSelect(option) },
                    enabled = enabled,
                    label = { Text(label(option)) },
                )
            }
        }
    }
}

@Composable
private fun EggCountRow(
    selected: Int,
    enabled: Boolean,
    onSelect: (Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("Nb œufs", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (count in CookingCalculator.MIN_EGG_COUNT..CookingCalculator.MAX_EGG_COUNT) {
                FilterChip(
                    selected = count == selected,
                    onClick = { onSelect(count) },
                    enabled = enabled,
                    label = { Text(count.toString()) },
                )
            }
        }
    }
}

private fun formatTime(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.getDefault(), "%d:%02d", minutes, seconds)
}
