package com.rafiq.app.core.domain.schedule

import com.rafiq.app.core.domain.prayer.PrayerSettings
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Test

/** The cadence rule over the stored level and the notification log (plan 19.2, decision 0013). */
class CadenceRunTest {

    private val today = LocalDate.parse("2027-01-01")
    private val installed = today.minusDays(60)

    private class Settings(var stored: Cadence? = null) : ReminderSettingsStore {
        var saves = 0

        override fun cadence() = stored

        override fun saveCadence(cadence: Cadence) {
            stored = cadence
            saves++
        }

        override fun prayerSettings(): PrayerSettings? = null
        override fun savePrayerSettings(settings: PrayerSettings?) = Unit
        override fun quietHours(): QuietHours? = null
        override fun lastQuietHours(): QuietHours? = null
        override fun saveQuietHours(quiet: QuietHours?) = Unit
    }

    private class Log(private val rows: List<ReminderEntry>) : ReminderLog {
        override fun find(scheduleId: String, plannedAt: Instant): ReminderEntry? = null
        override fun save(entry: ReminderEntry) = Unit
        override fun since(date: LocalDate) = rows.filter { it.date >= date }
    }

    /** One reminder shown on each of the [days] before today, all with [outcome]. */
    private fun log(days: Int, outcome: ReminderOutcome) = Log(
        (1..days).map {
            val date = today.minusDays(it.toLong())
            val at = Instant.parse("${date}T06:00:00Z")
            ReminderEntry("$it", "morning", PriorityClass.P2, date, at, at, outcome, null, 0)
        },
    )

    @Test
    fun aUserWhoKeepsUpMovesUpAndItIsStored() {
        val settings = Settings()

        val level = runCadence(today, installed, settings, log(14, ReminderOutcome.DONE))

        assertEquals(Cadence(1, today), level)
        assertEquals(Cadence(1, today), settings.stored)
    }

    @Test
    fun aNewInstallStartsAtTheFirstLevelCountedFromItsInstallDay() {
        val settings = Settings()

        runCadence(today, today.minusDays(3), settings, log(3, ReminderOutcome.DONE))

        assertEquals(Cadence(0, today.minusDays(3)), settings.stored)
    }

    @Test
    fun nothingIsWrittenWhenNothingMoves() {
        val settings = Settings(Cadence(0, installed))

        runCadence(today, installed, settings, log(3, ReminderOutcome.DONE))

        assertEquals(0, settings.saves)
    }

    @Test
    fun theWholeLongerWindowAfterAnEasingIsRead() {
        val eased = Cadence(0, today.minusDays(28), eased = true)
        // Done for the last 14 days, ignored for the 14 before: the last half alone would raise it.
        val rows = (1..28).map {
            val date = today.minusDays(it.toLong())
            val at = Instant.parse("${date}T06:00:00Z")
            val outcome = if (it <= 14) ReminderOutcome.DONE else ReminderOutcome.IGNORED
            ReminderEntry("$it", "morning", PriorityClass.P2, date, at, at, outcome, null, 0)
        }

        assertEquals(eased, runCadence(today, installed, Settings(eased), Log(rows)))
    }

    /** The owner, 2027-01-02: the essential reminders stay whatever the user does with them (0066). */
    @Test
    fun ignoringTheEssentialRemindersNeverLowersTheLevel() {
        val saved = mutableListOf<Schedule>()
        val schedules = object : ScheduleStore {
            override fun schedules() = saved
            override fun save(schedule: Schedule) {
                saved += schedule
            }
            override fun overridesSince(date: LocalDate) = emptyList<DayOverride>()
            override fun save(change: DayOverride) = Unit
            override fun delete(scheduleId: String) = Unit
            override fun removeOverride(scheduleId: String, date: LocalDate) = Unit
        }
        EssentialReminders(schedules).set(ReminderChoice(EssentialOccasion.MORNING, LocalTime.of(7, 0), true))
        val essential = saved.single()
        val rows = (1..14).map {
            val date = today.minusDays(it.toLong())
            val at = Instant.parse("${date}T07:00:00Z")
            ReminderEntry("$it", essential.id, essential.priority, date, at, at, ReminderOutcome.IGNORED, null, 0)
        }
        val settings = Settings(Cadence(1, installed))

        assertEquals(Cadence(1, installed), runCadence(today, installed, settings, Log(rows)))
        assertEquals(0, settings.saves)
    }
}
