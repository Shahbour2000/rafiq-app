package com.rafiq.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.rafiq.app.core.designsystem.RafiqTheme
import com.rafiq.app.core.domain.localizeDigits
import com.rafiq.app.core.domain.prayer.AsrConvention
import com.rafiq.app.core.domain.prayer.CalculationMethod
import com.rafiq.app.core.domain.schedule.Prayer

const val PRAYER_LATITUDE_TAG = "prayer_latitude"

const val PRAYER_LONGITUDE_TAG = "prayer_longitude"

const val PRAYER_METHOD_TAG = "prayer_method_"

const val PRAYER_SAVE_TAG = "prayer_save"

const val PRAYER_REMOVE_TAG = "prayer_remove"

const val PRAYER_TIME_TAG = "prayer_time_"

@Composable
internal fun PrayerRoute(scheduler: ReminderScheduler) {
    var view by remember { mutableStateOf<PrayerView?>(null) }
    var refused by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(scheduler) { scheduler.prayerView { view = it } }
    val shown = view ?: return
    PrayerScreen(
        view = shown,
        refused = refused,
        onSave = { latitude, longitude, method, asr ->
            scheduler.savePrayers(latitude, longitude, method, asr) { saved, ok ->
                view = saved
                refused = !ok
            }
        },
        onRemove = {
            scheduler.forgetPlace { view = it }
            refused = false
        },
    )
}

/** The place, the method and Asr, then the day's times once a place is stored. Back is the system gesture. */
@Composable
private fun PrayerScreen(
    view: PrayerView,
    refused: Boolean,
    onSave: (String, String, CalculationMethod, AsrConvention) -> Unit,
    onRemove: () -> Unit,
) {
    val locales = LocalConfiguration.current.locales
    val language = if (locales.isEmpty) "" else locales[0].language
    val stored = view.settings
    fun typed(value: Double?) = value?.let { localizeDigits(it.toString(), language) } ?: ""
    // Filled from what is stored, and again when that changes.
    var latitude by rememberSaveable(stored) { mutableStateOf(typed(stored?.latitude)) }
    var longitude by rememberSaveable(stored) { mutableStateOf(typed(stored?.longitude)) }
    // No method is chosen for the user: the times depend on it.
    var method by rememberSaveable(stored) { mutableStateOf(stored?.method) }
    var asr by rememberSaveable(stored) { mutableStateOf(stored?.asr ?: AsrConvention.STANDARD) }

    Surface(modifier = Modifier.fillMaxSize(), color = RafiqTheme.colors.background) {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(RafiqTheme.spacing.gutter),
            verticalArrangement = Arrangement.spacedBy(RafiqTheme.spacing.medium),
        ) {
            Text(text = stringResource(R.string.prayer_title), style = RafiqTheme.typography.titleLarge)
            Text(
                text = stringResource(R.string.prayer_explain),
                style = RafiqTheme.typography.bodyMedium,
                color = RafiqTheme.colors.onSurfaceVariant,
            )
            DegreesField(R.string.prayer_latitude, latitude, PRAYER_LATITUDE_TAG) { latitude = it }
            DegreesField(R.string.prayer_longitude, longitude, PRAYER_LONGITUDE_TAG) { longitude = it }

            Text(text = stringResource(R.string.prayer_method), style = RafiqTheme.typography.titleMedium)
            Column(modifier = Modifier.selectableGroup()) {
                CalculationMethod.values().forEach {
                    Option(stringResource(methodName(it)), method == it, PRAYER_METHOD_TAG + it.name) { method = it }
                }
            }
            Text(text = stringResource(R.string.prayer_asr), style = RafiqTheme.typography.titleMedium)
            Column(modifier = Modifier.selectableGroup()) {
                AsrConvention.values().forEach {
                    Option(stringResource(asrName(it)), asr == it, "prayer_asr_" + it.name) { asr = it }
                }
            }

            if (refused) {
                Text(text = stringResource(R.string.prayer_bad_place), style = RafiqTheme.typography.bodyMedium)
            }
            Button(
                onClick = { method?.let { onSave(latitude, longitude, it, asr) } },
                enabled = method != null && latitude.isNotBlank() && longitude.isNotBlank(),
                shape = RafiqTheme.shapes.interactive,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = RafiqTheme.spacing.minTouchTarget)
                    .testTag(PRAYER_SAVE_TAG),
            ) {
                Text(text = stringResource(R.string.prayer_save))
            }

            if (stored != null) {
                DayTimes(view, stringResource(methodName(stored.method)), language)
                TextButton(
                    onClick = onRemove,
                    modifier = Modifier
                        .heightIn(min = RafiqTheme.spacing.minTouchTarget)
                        .testTag(PRAYER_REMOVE_TAG),
                ) {
                    Text(text = stringResource(R.string.prayer_remove))
                }
            }
        }
    }
}

/** The method is always named beside the times it gave (plan 18). */
@Composable
private fun DayTimes(view: PrayerView, method: String, language: String) {
    Column {
        Text(text = stringResource(R.string.prayer_today), style = RafiqTheme.typography.titleMedium)
        Text(
            text = stringResource(R.string.prayer_method_used, method),
            style = RafiqTheme.typography.bodyMedium,
            color = RafiqTheme.colors.onSurfaceVariant,
        )
        view.times.forEach { (prayer, time) ->
            Text(
                text = stringResource(
                    R.string.prayer_time_line,
                    stringResource(prayerName(prayer)),
                    time?.let { clockTime(it, language) } ?: stringResource(R.string.prayer_no_time),
                ),
                style = RafiqTheme.typography.bodyLarge,
                modifier = Modifier.testTag(PRAYER_TIME_TAG + prayer.name),
            )
        }
    }
}

// A text keyboard: not every number pad has the minus sign that half the world's coordinates need.
@Composable
private fun DegreesField(label: Int, value: String, tag: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(text = stringResource(label)) },
        singleLine = true,
        textStyle = RafiqTheme.typography.bodyLarge,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag),
    )
}

@Composable
private fun Option(label: String, selected: Boolean, tag: String, onSelect: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = RafiqTheme.spacing.minTouchTarget)
            .selectable(selected = selected, onClick = onSelect, role = Role.RadioButton)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RafiqTheme.spacing.small),
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(text = label, style = RafiqTheme.typography.bodyLarge)
    }
}

private fun methodName(method: CalculationMethod): Int = when (method) {
    CalculationMethod.MUSLIM_WORLD_LEAGUE -> R.string.prayer_method_muslim_world_league
    CalculationMethod.EGYPTIAN -> R.string.prayer_method_egyptian
    CalculationMethod.KARACHI -> R.string.prayer_method_karachi
    CalculationMethod.UMM_AL_QURA -> R.string.prayer_method_umm_al_qura
    CalculationMethod.DUBAI -> R.string.prayer_method_dubai
    CalculationMethod.QATAR -> R.string.prayer_method_qatar
    CalculationMethod.KUWAIT -> R.string.prayer_method_kuwait
    CalculationMethod.MOONSIGHTING_COMMITTEE -> R.string.prayer_method_moonsighting_committee
    CalculationMethod.SINGAPORE -> R.string.prayer_method_singapore
    CalculationMethod.TURKEY -> R.string.prayer_method_turkey
    CalculationMethod.NORTH_AMERICA -> R.string.prayer_method_north_america
}

private fun asrName(asr: AsrConvention): Int = when (asr) {
    AsrConvention.STANDARD -> R.string.prayer_asr_standard
    AsrConvention.HANAFI -> R.string.prayer_asr_hanafi
}

private fun prayerName(prayer: Prayer): Int = when (prayer) {
    Prayer.FAJR -> R.string.prayer_fajr
    Prayer.DHUHR -> R.string.prayer_dhuhr
    Prayer.ASR -> R.string.prayer_asr_name
    Prayer.MAGHRIB -> R.string.prayer_maghrib
    Prayer.ISHA -> R.string.prayer_isha
}
