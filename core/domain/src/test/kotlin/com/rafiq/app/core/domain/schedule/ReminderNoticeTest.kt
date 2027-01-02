package com.rafiq.app.core.domain.schedule

import org.junit.Assert.assertEquals
import org.junit.Test

class ReminderNoticeTest {

    @Test
    fun withNoReminderOnThereIsNothingToSay() {
        assertEquals(ReminderNotice.NONE, reminderNotice(anyOn = false, notificationsAllowed = false, exact = false))
    }

    @Test
    fun withoutExactAlarmsTheUserIsToldRemindersMayBeLate() {
        assertEquals(ReminderNotice.MAY_BE_LATE, reminderNotice(true, notificationsAllowed = true, exact = false))
    }

    /** One thing at a time: how late hardly matters while nothing shows at all. */
    @Test
    fun notificationsBeingOffComesFirst() {
        assertEquals(ReminderNotice.NOTIFICATIONS_OFF, reminderNotice(true, false, exact = false))
        assertEquals(ReminderNotice.NOTIFICATIONS_OFF, reminderNotice(true, false, exact = true))
    }

    @Test
    fun withBothAllowedThereIsNothingToSay() {
        assertEquals(ReminderNotice.NONE, reminderNotice(true, true, exact = true))

    }
}
