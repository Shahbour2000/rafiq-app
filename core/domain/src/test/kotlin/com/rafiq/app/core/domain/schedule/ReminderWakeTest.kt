package com.rafiq.app.core.domain.schedule

import java.time.Duration
import java.time.Instant
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReminderWakeTest {

    private val cairo = ZoneId.of("Africa/Cairo")
    private val roomy = Limits(perDay = 20, perHour = 20, contextualPerDay = 20, contextualPerHour = 20)
    private val night = QuietHours(LocalTime.parse("22:00"), LocalTime.parse("06:00"))
    private val none = PrayerTimes { _, _ -> null }

    private fun at(text: String, zone: ZoneId = cairo): Instant = LocalDateTime.parse(text).atZone(zone).toInstant()

    private fun daily(
        id: String,
        time: String,
        priority: PriorityClass = PriorityClass.P3,
        catchUp: Boolean = false,
    ) = Schedule(id, id, TimeRule.Fixed(LocalTime.parse(time)), priority, EVERY_DAY, true, "fixture_occasion",
        catchUp)

    /** A log that lasts between wakes, as on the phone. */
    private inner class Phone(private vararg val schedules: Schedule) {
        val log = mutableListOf<ReminderEntry>()

        fun wake(
            now: Instant,
            zone: ZoneId = cairo,
            notBefore: Instant = at("2026-12-28T00:00"),
            limits: Limits = roomy,
            quiet: QuietHours? = null,
            overrides: List<DayOverride> = emptyList(),
        ): ReminderWake {
            val wake = wakeReminders(now, notBefore, schedules.toList(), overrides, none, zone, limits, quiet,
                log.toList()) { Duration.ofHours(1) }
            log += wake.record
            return wake
        }
    }

    private fun ReminderWake.ids() = show.map { n -> n.items.map { it.schedule.id } }

    private fun ReminderWake.suppressed() = record.filter { it.suppressed != null }.associate {
        it.scheduleId to it.suppressed
    }

    @Test
    fun theAlarmShowsWhatIsDueAndAsksForTheNextOne() {
        val phone = Phone(daily("morning", "07:00"), daily("evening", "17:00"))
        val wake = phone.wake(at("2026-12-28T07:00"))
        assertEquals(listOf(listOf("morning")), wake.ids())
        assertEquals(at("2026-12-28T17:00"), wake.next)
        assertEquals(at("2026-12-28T07:00"), wake.record.single().shownAt)
    }

    @Test
    fun wakingAgainShowsNothingAndWritesNothing() {
        val phone = Phone(daily("morning", "07:00"))
        phone.wake(at("2026-12-28T07:00"))
        val again = phone.wake(at("2026-12-28T07:01"))
        assertEquals(emptyList<List<String>>(), again.ids())
        assertEquals(emptyList<ReminderEntry>(), again.record)
        assertEquals(at("2026-12-29T07:00"), again.next)
    }

    @Test
    fun afterARestartALateOneShowsInsideItsWindowAndIsLoggedOutsideIt() {
        val phone = Phone(daily("morning", "07:00"), daily("noon", "12:00"))
        val wake = phone.wake(at("2026-12-28T12:40"))
        assertEquals(listOf(listOf("noon")), wake.ids())
        assertEquals(mapOf("morning" to DropReason.LATE), wake.suppressed())
        assertEquals(at("2026-12-28T12:00"), wake.record.single { it.scheduleId == "noon" }.plannedAt)
    }

    @Test
    fun nothingBeforeTheSchedulesTookEffectCountsAsMissed() {
        val phone = Phone(daily("morning", "07:00"))
        val wake = phone.wake(at("2026-12-28T09:00"), notBefore = at("2026-12-28T08:00"))
        assertEquals(emptyList<ReminderEntry>(), wake.record)
        assertEquals(at("2026-12-29T07:00"), wake.next)
    }

    @Test
    fun aChangeOfTimeZoneDoesNotShowTheSameDayTwice() {
        val phone = Phone(daily("morning", "07:00"))
        phone.wake(at("2026-12-28T07:00"))
        val london = ZoneId.of("Europe/London")
        val wake = phone.wake(at("2026-12-28T07:00", london), zone = london)
        assertEquals(emptyList<List<String>>(), wake.ids())
        assertEquals(at("2026-12-29T07:00", london), wake.next)
    }

    @Test
    fun aDayShownAndThenMovedLaterIsNotShownAgain() {
        val phone = Phone(daily("morning", "07:00"))
        phone.wake(at("2026-12-28T07:00"))
        val moved = DayOverride("morning", LocalDateTime.parse("2026-12-28T00:00").toLocalDate(),
            LocalDateTime.parse("2026-12-28T09:00"))
        assertEquals(emptyList<List<String>>(), phone.wake(at("2026-12-28T09:00"), overrides = listOf(moved)).ids())
    }

    @Test
    fun anAlarmDeliveredIntoQuietHoursShowsNothing() {
        val phone = Phone(daily("late", "21:50"))
        val wake = phone.wake(at("2026-12-28T22:05"), quiet = night)
        assertEquals(emptyList<List<String>>(), wake.ids())
        assertEquals(mapOf("late" to DropReason.QUIET_HOURS), wake.suppressed())
    }

    @Test
    fun aCatchUpItemHeldByQuietHoursShowsWhenTheyEnd() {
        val phone = Phone(daily("late", "21:50", catchUp = true))
        val held = phone.wake(at("2026-12-28T22:05"), quiet = night)
        assertEquals(emptyList<ReminderEntry>(), held.record)
        assertEquals(at("2026-12-29T06:00"), held.next)
        val morning = phone.wake(at("2026-12-29T06:00"), quiet = night)
        assertEquals(listOf(listOf("late")), morning.ids())
        assertEquals(at("2026-12-28T21:50"), morning.record.single().plannedAt)
    }

    @Test
    fun aCatchUpItemDueInQuietHoursKeepsItsOwnTimeInTheLog() {
        val phone = Phone(daily("night", "23:00", catchUp = true))
        val before = phone.wake(at("2026-12-28T23:00"), quiet = night)
        assertEquals(at("2026-12-29T06:00"), before.next)
        val wake = phone.wake(at("2026-12-29T06:00"), quiet = night)
        assertEquals(listOf(listOf("night")), wake.ids())
        assertEquals(at("2026-12-28T23:00"), wake.record.single().plannedAt)
    }

    @Test
    fun aTimeMovedByHandIntoQuietHoursShowsWhenTheyEndAndSaysWhy() {
        val phone = Phone(daily("evening", "17:00"))
        val day = LocalDateTime.parse("2026-12-28T00:00").toLocalDate()
        val moved = listOf(DayOverride("evening", day, LocalDateTime.parse("2026-12-28T23:00")))
        val before = phone.wake(at("2026-12-28T23:00"), quiet = night, overrides = moved)
        assertEquals(emptyList<List<String>>(), before.ids())
        assertEquals(at("2026-12-29T06:00"), before.next)
        val morning = phone.wake(at("2026-12-29T06:00"), quiet = night, overrides = moved)
        assertEquals(listOf(listOf("evening")), morning.ids())
        assertEquals(true, morning.show.single().items.single().heldForQuiet)
        assertEquals(at("2026-12-28T23:00"), morning.record.single().plannedAt)
    }

    @Test
    fun aTimeMovedByHandOutsideQuietHoursHasNoNote() {
        val phone = Phone(daily("evening", "17:00"))
        val day = LocalDateTime.parse("2026-12-28T00:00").toLocalDate()
        val moved = listOf(DayOverride("evening", day, LocalDateTime.parse("2026-12-28T18:00")))
        val wake = phone.wake(at("2026-12-28T18:00"), quiet = night, overrides = moved)
        assertEquals(false, wake.show.single().items.single().heldForQuiet)
    }

    @Test
    fun theLimitsCountWhatTheLogSaysWasShown() {
        val phone = Phone(daily("morning", "07:00"), daily("evening", "17:00"))
        val one = roomy.copy(perDay = 1)
        phone.wake(at("2026-12-28T07:00"), limits = one)
        val wake = phone.wake(at("2026-12-28T17:00"), limits = one)
        assertEquals(emptyList<List<String>>(), wake.ids())
        assertEquals(mapOf("evening" to DropReason.DAY_LIMIT), wake.suppressed())
    }

    @Test
    fun aMissedOneTakesNoPlaceUnderTheLimit() {
        val phone = Phone(daily("morning", "07:00"), daily("evening", "17:00"))
        val wake = phone.wake(at("2026-12-28T17:00"), limits = roomy.copy(perDay = 1))
        assertEquals(listOf(listOf("evening")), wake.ids())
    }

    @Test
    fun aMergedNotificationWaitsForItsTitlesTime() {
        val phone = Phone(daily("occasion", "07:00"), daily("own", "07:05", PriorityClass.P1))
        val early = phone.wake(at("2026-12-28T07:00"))
        assertEquals(emptyList<List<String>>(), early.ids())
        assertEquals(at("2026-12-28T07:05"), early.next)
        assertEquals(listOf(listOf("own", "occasion")), phone.wake(at("2026-12-28T07:05")).ids())
    }

    private fun own(id: String, time: String) = daily(id, time, PriorityClass.P1)

    @Test
    fun oneOfTheUsersOwnShowsHoweverLateAndKeepsItsTime() {
        val phone = Phone(own("morning", "07:00"))
        val wake = phone.wake(at("2026-12-28T15:00"))
        assertEquals(listOf(listOf("morning")), wake.ids())
        assertEquals(at("2026-12-28T07:00"), wake.show.single().items.single().at)
        assertEquals(emptyMap<String, DropReason?>(), wake.suppressed())
    }

    @Test
    fun severalLateOnesOfHisOwnComeAsOneNotification() {
        val phone = Phone(own("morning", "07:00"), own("noon", "12:00"))
        val wake = phone.wake(at("2026-12-28T18:00"))
        assertEquals(listOf(listOf("morning", "noon")), wake.ids())
        assertEquals(emptyList<List<String>>(), phone.wake(at("2026-12-28T18:01")).ids())
    }

    @Test
    fun anOlderOneOfHisOwnGivesWayToTheNextAndIsLoggedLate() {
        val phone = Phone(own("morning", "07:00"))
        val wake = phone.wake(at("2026-12-29T09:00"))
        assertEquals(listOf(listOf("morning")), wake.ids())
        assertEquals(at("2026-12-29T07:00"), wake.show.single().items.single().at)
        assertEquals(DropReason.LATE, wake.record.single { it.plannedAt == at("2026-12-28T07:00") }.suppressed)
    }

    @Test
    fun oneOfHisOwnDeliveredIntoQuietHoursWaitsForTheirEnd() {
        val phone = Phone(own("late", "21:50"))
        val held = phone.wake(at("2026-12-28T22:05"), quiet = night)
        assertEquals(emptyList<ReminderEntry>(), held.record)
        assertEquals(at("2026-12-29T06:00"), held.next)
        assertEquals(listOf(listOf("late")), phone.wake(at("2026-12-29T06:00"), quiet = night).ids())
    }

    @Test
    fun oneOfHisOwnDueInsideQuietHoursIsStillSilenced() {
        val phone = Phone(own("night", "23:00"))
        val wake = phone.wake(at("2026-12-28T23:00"), quiet = night)
        assertEquals(mapOf("night" to DropReason.QUIET_HOURS), wake.suppressed())
    }

    private fun snoozed(priority: PriorityClass, until: String) = ReminderEntry(
        "row", "morning", priority, at("2026-12-28T07:00").atZone(cairo).toLocalDate(), at("2026-12-28T07:00"),
        at("2026-12-28T07:00"), null, null, 1, at(until),
    )

    @Test
    fun aSnoozedOneOfHisOwnComesBackHoweverLate() {
        val phone = Phone(own("morning", "07:00"))
        phone.log += snoozed(PriorityClass.P1, "2026-12-28T07:30")
        assertEquals(listOf(listOf("morning")), phone.wake(at("2026-12-28T15:00")).ids())
    }

    @Test
    fun aSnoozedOneOfHisOwnThatLandsInQuietHoursWaits() {
        val phone = Phone(own("morning", "07:00"))
        phone.log += snoozed(PriorityClass.P1, "2026-12-28T22:30")
        val wake = phone.wake(at("2026-12-28T22:30"), quiet = night)
        assertEquals(emptyList<ReminderEntry>(), wake.record)
        assertEquals(at("2026-12-29T06:00"), wake.next)
    }

    @Test
    fun withNoSchedulesThereIsNoNextAlarm() {
        assertNull(Phone().wake(at("2026-12-28T07:00")).next)
    }
}
