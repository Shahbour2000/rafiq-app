package com.rafiq.app

import android.Manifest
import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.text.format.DateFormat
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
import com.rafiq.app.core.domain.schedule.ReminderChoice

const val REMINDER_SWITCH_TAG = "reminder_switch_"

/** Loads and saves through the scheduler, and asks for the notification permission when a reminder is turned on. */
@Composable
internal fun RemindersRoute(scheduler: ReminderScheduler, notificationsAllowed: Boolean) {
    var choices by remember { mutableStateOf<List<ReminderChoice>>(emptyList()) }
    LaunchedEffect(scheduler) { scheduler.choices { choices = it } }
    val context = LocalContext.current
    // The reminder is already saved: whatever the answer, only arm again.
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        scheduler.refresh()
    }

    RemindersScreen(
        choices = choices,
        blocked = !notificationsAllowed && choices.any { it.on },
        onToggle = { choice, on ->
            scheduler.set(choice.copy(on = on)) { choices = it }
            if (on && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                permission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        },
        onChangeTime = { choice ->
            TimePickerDialog(
                context,
                { _, hour, minute ->
                    scheduler.set(choice.copy(time = choice.time.withHour(hour).withMinute(minute))) { choices = it }
                },
                choice.time.hour,
                choice.time.minute,
                DateFormat.is24HourFormat(context),
            ).show()
        },
        onOpenSettings = {
            context.startActivity(
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
            )
        },
    )
}


/** One switch and one time for each essential occasion. Back is the system gesture, as on the counter. */
@Composable
private fun RemindersScreen(
    choices: List<ReminderChoice>,
    blocked: Boolean,
    onToggle: (ReminderChoice, Boolean) -> Unit,
    onChangeTime: (ReminderChoice) -> Unit,
    onOpenSettings: () -> Unit,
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
            Text(
                text = stringResource(R.string.reminders_explain),
                style = RafiqTheme.typography.bodyMedium,
                color = RafiqTheme.colors.onSurfaceVariant,
            )
            choices.forEach { choice ->
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = RafiqTheme.spacing.minTouchTarget)
                            .toggleable(value = choice.on, role = Role.Switch) { onToggle(choice, it) }

                            .testTag(REMINDER_SWITCH_TAG + choice.occasion.key),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(text = stringResource(name(choice.occasion)), style = RafiqTheme.typography.titleMedium)
                        Switch(checked = choice.on, onCheckedChange = null)
                    }
                    TextButton(onClick = { onChangeTime(choice) }) {
                        Text(
                            text = stringResource(
                                R.string.reminders_time,
                                localizeDigits(choice.time.toString(), language),
                            ),
                            style = RafiqTheme.typography.bodyLarge,
                        )
                    }
                }
            }
            if (blocked) {
                Text(text = stringResource(R.string.reminders_blocked), style = RafiqTheme.typography.bodyMedium)
                TextButton(onClick = onOpenSettings) {
                    Text(text = stringResource(R.string.reminders_open_settings))
                }
            }
        }
    }
}

private fun name(occasion: EssentialOccasion): Int = when (occasion) {
    EssentialOccasion.MORNING -> R.string.reminders_morning
    EssentialOccasion.EVENING -> R.string.reminders_evening
    EssentialOccasion.BEFORE_SLEEP -> R.string.reminders_sleep

}
