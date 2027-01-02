package com.rafiq.app

import android.Manifest
import android.app.TimePickerDialog
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.text.format.DateFormat
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch

import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.rafiq.app.core.designsystem.RafiqTheme
import com.rafiq.app.core.domain.localizeDigits
import com.rafiq.app.core.domain.schedule.EssentialOccasion
import com.rafiq.app.core.domain.schedule.QuietChoice
import com.rafiq.app.core.domain.schedule.ReminderChoice
import com.rafiq.app.core.domain.schedule.ReminderNotice
import com.rafiq.app.core.domain.schedule.reminderNotice
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

const val REMINDER_SWITCH_TAG = "reminder_switch_"

const val REMINDER_QUIET_KEY = "quiet"

/** Loads and saves through the scheduler, and asks for the notification permission when a reminder is turned on. */
@Composable
internal fun RemindersRoute(
    scheduler: ReminderScheduler,
    notificationsAllowed: Boolean,
    exactAlarmsAllowed: Boolean,
) {
    var view by remember { mutableStateOf<ReminderView?>(null) }
    LaunchedEffect(scheduler) { scheduler.view { view = it } }
    val context = LocalContext.current
    // The reminder is already saved: whatever the answer, only arm again.
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        scheduler.refresh()
    }

    val shown = view ?: return
    RemindersScreen(
        view = shown,
        notice = reminderNotice(shown.choices.any { it.on }, notificationsAllowed, exactAlarmsAllowed),
        onToggle = { choice, on ->
            scheduler.set(choice.copy(on = on)) { view = it }
            if (on && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                permission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        },
        onChangeTime = { choice ->
            pickTime(context, choice.time) { time -> scheduler.set(choice.copy(time = time)) { view = it } }
        },
        onQuiet = { quiet -> scheduler.setQuiet(quiet) { view = it } },
        onPickQuiet = { from, pick -> pickTime(context, from, pick) },
        onOpenSettings = {
            context.startActivity(
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
            )
        },
        onAllowExact = { openExactAlarmSettings(context) },
    )
}

/** "Alarms & reminders" for this app. The line that leads here shows only where Android 12 or later refuses. */
private fun openExactAlarmSettings(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    try {
        context.startActivity(
            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}")),
        )
    } catch (e: ActivityNotFoundException) {
        Log.e("RafiqReminder", "no exact alarm settings screen on this phone", e)
    }
}

private fun pickTime(context: Context, from: LocalTime, onPick: (LocalTime) -> Unit) {
    TimePickerDialog(
        context,
        { _, hour, minute -> onPick(LocalTime.of(hour, minute)) },
        from.hour,
        from.minute,
        DateFormat.is24HourFormat(context),
    ).show()
}

/** One switch and one time for each essential occasion, then the quiet hours. Back is the system gesture. */
@Composable
private fun RemindersScreen(
    view: ReminderView,
    notice: ReminderNotice,
    onToggle: (ReminderChoice, Boolean) -> Unit,
    onChangeTime: (ReminderChoice) -> Unit,
    onQuiet: (QuietChoice) -> Unit,
    onPickQuiet: (LocalTime, (LocalTime) -> Unit) -> Unit,
    onOpenSettings: () -> Unit,
    onAllowExact: () -> Unit,
) {
    val locales = LocalConfiguration.current.locales
    val language = if (locales.isEmpty) "" else locales[0].language
    Surface(modifier = Modifier.fillMaxSize(), color = RafiqTheme.colors.background) {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(RafiqTheme.spacing.gutter),
            verticalArrangement = Arrangement.spacedBy(RafiqTheme.spacing.medium),
        ) {
            Text(text = stringResource(R.string.reminder_channel), style = RafiqTheme.typography.titleLarge)
            Note(stringResource(R.string.reminders_explain))
            view.choices.forEach { choice ->
                Column {
                    SwitchRow(
                        label = stringResource(occasionName(choice.occasion)),
                        key = choice.occasion.key,
                        checked = choice.on,
                        onToggle = { onToggle(choice, it) },
                    )
                    TimeButton(R.string.reminders_time, choice.time, language) { onChangeTime(choice) }
                    if (choice.on && view.quiet.silences(choice.time)) {
                        Note(stringResource(R.string.reminders_in_quiet))
                    }
                }
            }
            Column {
                val quiet = view.quiet
                SwitchRow(
                    label = stringResource(R.string.reminders_quiet),
                    key = REMINDER_QUIET_KEY,
                    checked = quiet.on,
                    onToggle = { onQuiet(quiet.copy(on = it)) },
                )
                Note(stringResource(R.string.reminders_quiet_explain))

                if (quiet.on) {
                    TimeButton(R.string.reminders_quiet_from, quiet.start, language) {
                        onPickQuiet(quiet.start) { onQuiet(quiet.copy(start = it)) }
                    }
                    TimeButton(R.string.reminders_quiet_to, quiet.end, language) {
                        onPickQuiet(quiet.end) { onQuiet(quiet.copy(end = it)) }
                    }
                }
            }
            // Until the Today screen exists, this is where plan 19.1's "not delivered" list is (0060).
            if (view.missed.isNotEmpty()) {
                Column {
                    Text(
                        text = stringResource(R.string.reminders_not_delivered),
                        style = RafiqTheme.typography.titleMedium,
                    )
                    view.missed.forEach { missed ->
                        Note(
                            stringResource(
                                if (missed.yesterday) {
                                    R.string.reminders_not_delivered_yesterday
                                } else {
                                    R.string.reminders_not_delivered_today
                                },
                                stringResource(occasionName(missed.occasion)),
                                clockTime(missed.time, language),
                            ),
                        )
                    }
                }
            }
            when (notice) {
                ReminderNotice.NONE -> Unit
                ReminderNotice.NOTIFICATIONS_OFF -> Problem(R.string.reminders_blocked, onOpenSettings)
                ReminderNotice.MAY_BE_LATE -> Problem(R.string.reminders_may_be_late, onAllowExact)
            }
        }
    }
}

/** One line on what is wrong, and the way to the system setting that puts it right. */
@Composable
private fun Problem(line: Int, onOpenSettings: () -> Unit) {
    Text(text = stringResource(line), style = RafiqTheme.typography.bodyMedium)
    TextButton(
        onClick = onOpenSettings,
        modifier = Modifier.heightIn(min = RafiqTheme.spacing.minTouchTarget),
    ) {
        Text(text = stringResource(R.string.reminders_open_settings))
    }
}

@Composable
private fun SwitchRow(label: String, key: String, checked: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = RafiqTheme.spacing.minTouchTarget)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onToggle)
            .testTag(REMINDER_SWITCH_TAG + key),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, style = RafiqTheme.typography.titleMedium)
        Switch(checked = checked, onCheckedChange = null)
    }
}

/** [label] has one place for the time. */
@Composable
private fun TimeButton(label: Int, time: LocalTime, language: String, onClick: () -> Unit) {
    val shown = clockTime(time, language)
    TextButton(onClick = onClick, modifier = Modifier.heightIn(min = RafiqTheme.spacing.minTouchTarget)) {
        Text(
            text = stringResource(label, shown),
            style = RafiqTheme.typography.bodyLarge,
        )
    }
}

/**
 * The device's own 12- or 24-hour choice decides how a time is written, as the time picker above already does, and
 * the digits then follow the app language (0010).
 */
@Composable
internal fun clockTime(time: LocalTime, language: String): String {
    val context = LocalContext.current
    // The app language, not the device's: reading the system default here is not observable (lint), and the
    // digits are rewritten for the language afterwards anyway.
    val locale = Locale.forLanguageTag(language)
    val pattern = stringResource(
        if (DateFormat.is24HourFormat(context)) R.string.time_format_24 else R.string.time_format_12,
    )
    return localizeDigits(time.format(DateTimeFormatter.ofPattern(pattern, locale)), language)
}

@Composable
private fun Note(text: String) {
    Text(text = text, style = RafiqTheme.typography.bodyMedium, color = RafiqTheme.colors.onSurfaceVariant)
}

internal fun occasionName(occasion: EssentialOccasion): Int = when (occasion) {
    EssentialOccasion.MORNING -> R.string.reminders_morning
    EssentialOccasion.EVENING -> R.string.reminders_evening
    EssentialOccasion.BEFORE_SLEEP -> R.string.reminders_sleep
}
