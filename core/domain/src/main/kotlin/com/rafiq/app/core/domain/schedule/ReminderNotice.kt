package com.rafiq.app.core.domain.schedule

/** What the reminders screen says about this phone's permissions, at most one thing (docs/DECISIONS/0069). */
enum class ReminderNotice { NONE, NOTIFICATIONS_OFF, MAY_BE_LATE }

fun reminderNotice(anyOn: Boolean, notificationsAllowed: Boolean, exact: Boolean): ReminderNotice = when {
    !anyOn -> ReminderNotice.NONE
    !notificationsAllowed -> ReminderNotice.NOTIFICATIONS_OFF
    !exact -> ReminderNotice.MAY_BE_LATE
    else -> ReminderNotice.NONE
}
