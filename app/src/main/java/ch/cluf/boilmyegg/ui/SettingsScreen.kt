package ch.cluf.boilmyegg.ui

import android.app.Activity
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.IntentCompat
import ch.cluf.boilmyegg.R
import ch.cluf.boilmyegg.data.AppLanguage
import ch.cluf.boilmyegg.data.AppLocale
import ch.cluf.boilmyegg.data.CookingAdjustmentStore
import ch.cluf.boilmyegg.data.FinishSound
import ch.cluf.boilmyegg.data.FinishSoundPlayer
import ch.cluf.boilmyegg.data.FinishSoundStore
import ch.cluf.boilmyegg.data.TimerSettingsStore
import ch.cluf.boilmyegg.timer.EggTimerState
import ch.cluf.boilmyegg.timer.QuickTimerRefresh
import kotlinx.coroutines.delay

/**
 * Onglet « Réglages » : sonnerie de fin (aperçu + sélecteur téléphone),
 * langue, temps personnels, réinitialisation des réglages et À propos.
 */
@Composable
fun SettingsScreen(
    altitudeMeters: Double,
    onResetSettings: () -> Unit,
) {
    val context = LocalContext.current
    val adjustmentStore = remember { CookingAdjustmentStore(context) }
    val soundStore = remember { FinishSoundStore(context) }
    val timerSettingsStore = remember { TimerSettingsStore(context) }
    val timerState by EggTimerState.state.collectAsState()
    val isIdle = timerState is EggTimerState.State.Idle

    var adjustments by remember { mutableStateOf(adjustmentStore.allFactors()) }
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

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(R.string.tab_settings),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )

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

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.personal_times_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(R.string.personal_times_help),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                AdjustmentsList(
                    adjustments = adjustments,
                    altitudeMeters = altitudeMeters,
                    onRemove = { key ->
                        adjustmentStore.remove(key)
                        adjustments = adjustmentStore.allFactors()
                    },
                )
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
            }

            TextButton(
                onClick = {
                    timerSettingsStore.clear()
                    onResetSettings()
                },
                enabled = isIdle,
            ) {
                Text(stringResource(R.string.reset_settings_button))
            }

            AboutContent()
        }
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
