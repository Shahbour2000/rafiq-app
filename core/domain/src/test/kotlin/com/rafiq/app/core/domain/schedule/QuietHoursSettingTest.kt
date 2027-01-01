package com.rafiq.app.core.domain.schedule

import com.rafiq.app.core.domain.prayer.PrayerSettings
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuietHoursSettingTest {

    private class Store : ReminderSettingsStore {
        var active: QuietHours? = null
        var last: QuietHours? = null
        override fun quietHours() = active

        override fun lastQuietHours() = last
        override fun saveQuietHours(quiet: QuietHours?) {
            active = quiet
            if (quiet != null) last = quiet
        }
        override fun prayerSettings() = null
        override fun savePrayerSettings(settings: PrayerSettings?) = error("not used")
        override fun cadence() = null
        override fun saveCadence(cadence: Cadence) = error("not used")
    }

    private val store = Store()
    private val setting = QuietHoursSetting(store)

    private fun time(text: String) = LocalTime.parse(text)

    @Test
    fun offUntilTheUserTurnsThemOn() {
        assertEquals(QuietChoice(time("23:00"), time("06:00"), false), setting.choice())
        assertNull(store.active)
    }

    @Test
    fun turningThemOffKeepsTheChosenTimes() {
        val chosen = QuietChoice(time("22:30"), time("05:00"), true)
        setting.set(chosen)
        assertEquals(QuietHours(time("22:30"), time("05:00")), store.active)

        setting.set(chosen.copy(on = false))
        assertNull(store.active)
        assertEquals(chosen.copy(on = false), setting.choice())
    }


    @Test
    fun anEmptySpanIsNotSaved() {
        setting.set(QuietChoice(time("08:00"), time("08:00"), true))
        assertNull(store.active)
    }

    /** The times are only refused as an on span; turning them off must always take effect. */
    @Test
    fun turningThemOffWorksEvenWhenBothTimesAreTheSame() {
        setting.set(QuietChoice(time("08:00"), time("08:00"), true))
        assertNull(store.active)

        store.active = QuietHours(time("23:00"), time("06:00"))
        setting.set(QuietChoice(time("08:00"), time("08:00"), false))

        assertNull(store.active)
        assertEquals(time("08:00"), setting.choice().start)
    }

    @Test
    fun aTimeInsideThemIsSilencedOnlyWhileTheyAreOn() {
        val night = QuietChoice(time("23:00"), time("06:00"), true)
        assertTrue(night.silences(time("23:00")))
        assertTrue(night.silences(time("05:59")))
        assertFalse(night.silences(time("06:00")))
        assertFalse(night.copy(on = false).silences(time("23:30")))
    }
}
