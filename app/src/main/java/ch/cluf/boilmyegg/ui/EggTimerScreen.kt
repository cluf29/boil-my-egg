package ch.cluf.boilmyegg.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.net.Uri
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.IntentCompat
import ch.cluf.boilmyegg.R
import ch.cluf.boilmyegg.core.AdjustmentKey
import ch.cluf.boilmyegg.core.CookingAdjustments
import ch.cluf.boilmyegg.core.CookingCalculator
import ch.cluf.boilmyegg.core.Doneness
import ch.cluf.boilmyegg.core.EggSize
import ch.cluf.boilmyegg.core.PlateType
import ch.cluf.boilmyegg.core.StartTemperature
import ch.cluf.boilmyegg.core.TimerSettings
import ch.cluf.boilmyegg.core.WaterMode
import ch.cluf.boilmyegg.data.AppLanguage
import ch.cluf.boilmyegg.data.AppLocale
import ch.cluf.boilmyegg.data.CookingAdjustmentStore
import ch.cluf.boilmyegg.data.FinishSound
import ch.cluf.boilmyegg.data.FinishSoundPlayer
import ch.cluf.boilmyegg.data.FinishSoundStore
import ch.cluf.boilmyegg.data.TimerSettingsStore
import ch.cluf.boilmyegg.location.AltitudeProvider
import ch.cluf.boilmyegg.timer.EggTimerService
import ch.cluf.boilmyegg.timer.EggTimerState
import ch.cluf.boilmyegg.timer.QuickTimerRefresh
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

private sealed interface AltitudeFeedback {
    data object Searching : AltitudeFeedback
    data class Detected(val meters: Int) : AltitudeFeedback
    data class Clamped(val meters: Int) : AltitudeFeedback
    data object Unavailable : AltitudeFeedback
    data object PermissionDenied : AltitudeFeedback
}

@Composable
fun EggTimerScreen(
    shortcutDoneness: Doneness? = null,
    shortcutEvent: Int = 0,
    onShortcutApplied: () -> Unit = {},
    onOpenRecipes: (Double) -> Unit = {},
    onOpenAbout: () -> Unit = {},
) {
    val context = LocalContext.current
    val altitudeProvider = remember { AltitudeProvider(context) }
    val adjustmentStore = remember { CookingAdjustmentStore(context) }
    val soundStore = remember { FinishSoundStore(context) }
    val settingsStore = remember { TimerSettingsStore(context) }
    val storedSettings = remember { settingsStore.get() }
    val timerState by EggTimerState.state.collectAsState()

    var doneness by rememberSaveable { mutableStateOf(shortcutDoneness ?: storedSettings.doneness) }
    var eggSize by rememberSaveable { mutableStateOf(storedSettings.eggSize) }
    var startTemp by rememberSaveable { mutableStateOf(storedSettings.startTemp) }
    var waterMode by rememberSaveable { mutableStateOf(storedSettings.waterMode) }
    var plate by rememberSaveable { mutableStateOf(storedSettings.plate) }
    var eggCount by rememberSaveable { mutableStateOf(storedSettings.eggCount) }
    var altitudeText by rememberSaveable { mutableStateOf(storedSettings.altitudeText) }
    var altitudeFeedback by remember { mutableStateOf<AltitudeFeedback?>(null) }
    var adjustments by remember { mutableStateOf(adjustmentStore.allFactors()) }
    var showAdjustDialog by remember { mutableStateOf(false) }
    var showAdjustmentsDialog by remember { mutableStateOf(false) }
    var adjustInputText by remember { mutableStateOf("") }
    var adjustError by remember { mutableStateOf(false) }
    var finishSound by rememberSaveable { mutableStateOf(soundStore.get()) }
    var phoneSoundUri by rememberSaveable { mutableStateOf(soundStore.getPhoneUri()) }
    val configuration = LocalConfiguration.current
    var language by remember(configuration) { mutableStateOf(AppLocale.currentLanguage(context)) }
    val previewPlayer = remember { FinishSoundPlayer(context) }
    var previewTick by remember { mutableStateOf(0) }
    DisposableEffect(previewPlayer) {
        onDispose { previewPlayer.stop() }
    }
    LaunchedEffect(previewTick) {
        if (previewTick > 0) {
            delay(5_000L)
            previewPlayer.stop()
        }
    }

    LaunchedEffect(shortcutEvent) {
        if (shortcutEvent > 0) {
            shortcutDoneness?.let { doneness = it }
            onShortcutApplied()
        }
    }

    val isIdle = timerState is EggTimerState.State.Idle

    val parsedAltitude = altitudeText.replace(',', '.').toDoubleOrNull()
    val effectiveAltitude = (parsedAltitude ?: 0.0)
        .coerceIn(CookingCalculator.MIN_ALTITUDE_METERS, CookingCalculator.MAX_ALTITUDE_METERS)
    val altitudeInputFeedback = when {
        parsedAltitude == null -> stringResource(R.string.altitude_invalid_feedback)
        parsedAltitude < CookingCalculator.MIN_ALTITUDE_METERS ||
            parsedAltitude > CookingCalculator.MAX_ALTITUDE_METERS ->
            stringResource(R.string.altitude_clamped_feedback, effectiveAltitude.roundToInt())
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
    val donenessLabel = stringResource(doneness.labelRes)
    val sizeLabel = stringResource(eggSize.labelRes)
    val timerLabel = if (waterMode == WaterMode.COLD_WATER) {
        stringResource(
            R.string.timer_label_cold,
            donenessLabel,
            sizeLabel,
            stringResource(plate.labelRes),
            pluralStringResource(R.plurals.egg_count, eggCount, eggCount),
        )
    } else {
        stringResource(R.string.timer_label_base, donenessLabel, sizeLabel)
    }

    fun detectAltitude() {
        altitudeFeedback = AltitudeFeedback.Searching
        altitudeProvider.requestAltitude { altitude ->
            if (altitude != null && altitude.isFinite()) {
                val bounded = altitude.coerceIn(
                    CookingCalculator.MIN_ALTITUDE_METERS,
                    CookingCalculator.MAX_ALTITUDE_METERS,
                )
                val rounded = bounded.roundToInt()
                altitudeText = rounded.toString()
                altitudeFeedback = if (rounded != altitude.roundToInt()) {
                    AltitudeFeedback.Clamped(rounded)
                } else {
                    AltitudeFeedback.Detected(rounded)
                }
            } else {
                altitudeFeedback = AltitudeFeedback.Unavailable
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
            altitudeFeedback = AltitudeFeedback.PermissionDenied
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

    val ringtonePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val pickedUri = result.data?.let { data ->
                IntentCompat.getParcelableExtra(
                    data,
                    RingtoneManager.EXTRA_RINGTONE_PICKED_URI,
                    Uri::class.java,
                )
            }
            if (pickedUri != null) {
                val uriString = pickedUri.toString()
                soundStore.setPhoneUri(uriString)
                phoneSoundUri = uriString
                finishSound = FinishSound.PHONE
            }
        }
    }

    fun openRingtonePicker() {
        previewPlayer.stop()
        val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
            putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALL)
            putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, context.getString(R.string.section_finish_sound))
            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
            val existing = phoneSoundUri?.let { runCatching { Uri.parse(it) }.getOrNull() }
            if (existing != null) {
                putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, existing)
            }
        }
        runCatching { ringtonePickerLauncher.launch(intent) }
    }

    fun previewSound(sound: FinishSound) {
        previewPlayer.stop()
        if (previewPlayer.play(sound, phoneSoundUri)) {
            previewTick += 1
        }
    }

    val startTimer = {
        settingsStore.save(
            TimerSettings(
                doneness = doneness,
                eggSize = eggSize,
                startTemp = startTemp,
                waterMode = waterMode,
                plate = plate,
                eggCount = eggCount,
                altitudeText = altitudeText,
            ),
        )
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
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(R.string.screen_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { onOpenRecipes(effectiveAltitude) }) {
                        Text(stringResource(R.string.recipes_title))
                    }
                    TextButton(onClick = onOpenAbout) {
                        Text(stringResource(R.string.about_button))
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.altitude_title),
                    style = MaterialTheme.typography.titleMedium,
                )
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
                        label = { Text(stringResource(R.string.altitude_input_label)) },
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
                        Text(stringResource(R.string.detect_button))
                    }
                }
                Text(
                    text = stringResource(R.string.boiling_point_format, boilingPoint),
                    style = MaterialTheme.typography.bodyMedium,
                )
                altitudeInputFeedback?.let { message ->
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                altitudeFeedback?.let { feedback ->
                    val message = when (feedback) {
                        AltitudeFeedback.Searching -> stringResource(R.string.altitude_searching)
                        is AltitudeFeedback.Detected ->
                            stringResource(R.string.altitude_detected, feedback.meters)
                        is AltitudeFeedback.Clamped ->
                            stringResource(R.string.altitude_gps_clamped, feedback.meters)
                        AltitudeFeedback.Unavailable -> stringResource(R.string.altitude_unavailable)
                        AltitudeFeedback.PermissionDenied ->
                            stringResource(R.string.altitude_permission_denied)
                    }
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            ChipRow(
                title = stringResource(R.string.section_doneness),
                options = Doneness.entries,
                selected = doneness,
                enabled = isIdle,
                label = { stringResource(it.labelRes) },
                onSelect = { doneness = it },
            )

            ChipRow(
                title = stringResource(R.string.section_size),
                options = EggSize.entries,
                selected = eggSize,
                enabled = isIdle,
                label = { stringResource(it.labelRes) },
                onSelect = { eggSize = it },
            )

            ChipRow(
                title = stringResource(R.string.section_egg_temperature),
                options = StartTemperature.entries,
                selected = startTemp,
                enabled = isIdle,
                label = { stringResource(it.labelRes) },
                onSelect = { startTemp = it },
            )

            ChipRow(
                title = stringResource(R.string.section_start_mode),
                options = WaterMode.entries,
                selected = waterMode,
                enabled = isIdle,
                label = { stringResource(it.labelRes) },
                onSelect = { waterMode = it },
            )
            Text(
                text = stringResource(
                    if (waterMode == WaterMode.COLD_WATER) {
                        R.string.cold_water_help
                    } else {
                        R.string.boiling_water_help
                    },
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (waterMode == WaterMode.COLD_WATER) {
                ChipRow(
                    title = stringResource(R.string.section_plate),
                    options = PlateType.entries,
                    selected = plate,
                    enabled = isIdle,
                    label = { stringResource(it.labelRes) },
                    onSelect = { plate = it },
                )
            }

            EggCountRow(
                selected = eggCount,
                enabled = isIdle,
                onSelect = { eggCount = it },
            )

            Text(
                text = stringResource(R.string.safety_note_main),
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
                                Text(stringResource(R.string.action_cancel))
                            }
                        }

                        is EggTimerState.State.Finished -> {
                            Text(
                                text = "0:00",
                                fontSize = 64.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = stringResource(R.string.notification_done_title),
                                style = MaterialTheme.typography.titleLarge,
                            )
                            Text(state.label, style = MaterialTheme.typography.bodyLarge)
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = { EggTimerState.dismissFinished() },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(stringResource(R.string.new_timer_button))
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
                                    text = stringResource(R.string.timer_adjusted_factor, currentFactor),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                TextButton(
                                    onClick = {
                                        adjustmentStore.remove(adjustmentKey)
                                        adjustments = adjustmentStore.allFactors()
                                    },
                                ) {
                                    Text(stringResource(R.string.reset_to_model))
                                }
                            } else {
                                Text(
                                    text = stringResource(R.string.timer_estimated),
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = startTimer,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(stringResource(R.string.start_button))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(
                                    onClick = {
                                        adjustInputText = formatTime(timeSeconds)
                                        adjustError = false
                                        showAdjustDialog = true
                                    },
                                ) {
                                    Text(stringResource(R.string.adjust_button))
                                }
                                TextButton(
                                    onClick = { showAdjustmentsDialog = true },
                                ) {
                                    Text(
                                        stringResource(
                                            R.string.my_adjustments_button,
                                            adjustments.size,
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            FinishSoundSection(
                selected = finishSound,
                phoneUri = phoneSoundUri,
                onSelect = { selected ->
                    previewPlayer.stop()
                    finishSound = selected
                    soundStore.set(selected)
                },
                onChoosePhone = { openRingtonePicker() },
                onPreview = { sound -> previewSound(sound) },
            )

            LanguageSection(
                selected = language,
                onSelect = { selected ->
                    if (selected != language) {
                        AppLocale.apply(context, selected)
                        QuickTimerRefresh.refresh(context)
                        language = selected
                    }
                },
            )

            TextButton(
                onClick = {
                    settingsStore.clear()
                    val defaults = TimerSettings()
                    doneness = defaults.doneness
                    eggSize = defaults.eggSize
                    startTemp = defaults.startTemp
                    waterMode = defaults.waterMode
                    plate = defaults.plate
                    eggCount = defaults.eggCount
                    altitudeText = defaults.altitudeText
                    altitudeFeedback = null
                },
                enabled = isIdle,
            ) {
                Text(stringResource(R.string.reset_settings_button))
            }
        }
    }

    if (showAdjustDialog) {
        AlertDialog(
            onDismissRequest = { showAdjustDialog = false },
            title = { Text(stringResource(R.string.adjust_dialog_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(
                            R.string.adjust_model_summary,
                            adjustmentKey.describe(context),
                            formatTime(modelTimeSeconds),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = adjustInputText,
                        onValueChange = { value ->
                            adjustInputText = value
                            adjustError = false
                        },
                        singleLine = true,
                        label = { Text(stringResource(R.string.adjust_input_label)) },
                        isError = adjustError,
                    )
                    Text(
                        text = stringResource(R.string.adjust_factor_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (adjustError) {
                        Text(
                            text = stringResource(R.string.adjust_error_format),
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
                            adjustError = true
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
                    Text(stringResource(R.string.action_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showAdjustDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }

    if (showAdjustmentsDialog) {
        AlertDialog(
            onDismissRequest = { showAdjustmentsDialog = false },
            title = { Text(stringResource(R.string.adjustments_dialog_title)) },
            text = {
                if (adjustments.isEmpty()) {
                    Text(stringResource(R.string.adjustments_empty))
                } else {
                    Column(
                        modifier = Modifier
                            .heightIn(max = 360.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = stringResource(
                                R.string.adjustments_altitude_header,
                                effectiveAltitude.roundToInt(),
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        adjustments.entries.sortedBy { it.key.storageKey() }.forEach { (key, factor) ->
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
                                        text = key.describe(context),
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.adjustments_entry_time,
                                            formatTime(keyAdjustedSeconds),
                                            factor,
                                        ),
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
                                    Text(stringResource(R.string.action_delete))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAdjustmentsDialog = false }) {
                    Text(stringResource(R.string.action_close))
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
                        Text(stringResource(R.string.action_clear_all))
                    }
                }
            },
        )
    }
}

@Composable
private fun FinishSoundSection(
    selected: FinishSound,
    phoneUri: String?,
    onSelect: (FinishSound) -> Unit,
    onChoosePhone: () -> Unit,
    onPreview: (FinishSound) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = stringResource(R.string.section_finish_sound),
            style = MaterialTheme.typography.titleMedium,
        )
        FinishSound.entries.forEach { sound ->
            val isPhone = sound == FinishSound.PHONE
            val previewable = sound.rawRes != null ||
                sound == FinishSound.SYSTEM ||
                (isPhone && phoneUri != null)
            FinishSoundOptionRow(
                label = stringResource(sound.labelRes),
                selected = selected == sound,
                onSelect = { if (isPhone) onChoosePhone() else onSelect(sound) },
                onPreview = if (previewable) {
                    { onPreview(sound) }
                } else {
                    null
                },
                secondaryLabel = if (isPhone) {
                    stringResource(R.string.finish_sound_choose)
                } else {
                    null
                },
                onSecondary = if (isPhone) onChoosePhone else null,
            )
        }
    }
}

@Composable
private fun FinishSoundOptionRow(
    label: String,
    selected: Boolean,
    onSelect: () -> Unit,
    onPreview: (() -> Unit)?,
    secondaryLabel: String?,
    onSecondary: (() -> Unit)?,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect)
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(
            text = label,
            modifier = Modifier
                .weight(1f)
                .padding(start = 4.dp),
            style = MaterialTheme.typography.bodyLarge,
        )
        if (onPreview != null) {
            TextButton(onClick = onPreview) {
                Text(stringResource(R.string.finish_sound_preview))
            }
        }
        if (secondaryLabel != null && onSecondary != null) {
            TextButton(onClick = onSecondary) {
                Text(secondaryLabel)
            }
        }
    }
}

@Composable
private fun LanguageSection(
    selected: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = stringResource(R.string.section_language),
            style = MaterialTheme.typography.titleMedium,
        )
        AppLanguage.entries.forEach { language ->
            LanguageOptionRow(
                label = stringResource(language.labelRes),
                selected = selected == language,
                onSelect = { onSelect(language) },
            )
        }
    }
}

@Composable
private fun LanguageOptionRow(
    label: String,
    selected: Boolean,
    onSelect: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect)
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(
            text = label,
            modifier = Modifier
                .weight(1f)
                .padding(start = 4.dp),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

@Composable
private fun <T> ChipRow(
    title: String,
    options: List<T>,
    selected: T,
    enabled: Boolean,
    label: @Composable (T) -> String,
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
        Text(
            text = stringResource(R.string.section_egg_count),
            style = MaterialTheme.typography.titleMedium,
        )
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
