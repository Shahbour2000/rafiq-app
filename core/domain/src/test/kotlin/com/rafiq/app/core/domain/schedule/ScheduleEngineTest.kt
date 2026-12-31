package com.rafiq.app.core.domain.schedule

import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class ScheduleEngineTest {

    private val cairo = ZoneId.of("Africa/Cairo")
    private val newYork = ZoneId.of("America/New_York")
    private val noPrayers = PrayerTimes { _, _ -> null }

    // 2026-12-28 is a Monday.
    private fun at(text: String, zone: ZoneId = cairo) = LocalDateTime.parse(text).atZone(zone).toInstant()

    private fun fixed(time: String, id: String = "s", days: Set<DayOfWeek> = EVERY_DAY, enabled: Boolean = true) =
        Schedule(id, "fixture_collection", TimeRule.Fixed(LocalTime.parse(time)), PriorityClass.P3, days, enabled, "fixture_occasion")

    private fun anchored(prayer: Prayer, minutes: Long, days: Set<DayOfWeek> = EVERY_DAY) =
        Schedule("p", "fixture_collection", TimeRule.AtPrayer(prayer, Duration.ofMinutes(minutes)),
            PriorityClass.P2, days, true, "fixture_occasion")

    /** Every day has the same invented clock time; these are not real prayer times. */
    private fun prayersAt(time: String) = PrayerTimes { date, _ ->
        date.atTime(LocalTime.parse(time)).atZone(cairo).toInstant()
    }

    private fun next(schedule: Schedule, after: String, prayers: PrayerTimes = noPrayers, zone: ZoneId = cairo) =
        nextOccurrence(schedule, at(after, zone), zone, prayers)?.at

    @Test
    fun aFixedTimeStillAheadIsToday() {
        assertEquals(at("2026-12-28T07:00"), next(fixed("07:00"), "2026-12-28T06:00"))
    }

    @Test
    fun theNextOccurrenceIsStrictlyLater() {
        assertEquals(at("2026-12-29T07:00"), next(fixed("07:00"), "2026-12-28T07:00"))
    }

    @Test
    fun onlyTheRepeatDaysCount() {
        val fridays = fixed("07:00", days = setOf(DayOfWeek.FRIDAY))
        assertEquals(at("2027-01-01T07:00"), next(fridays, "2026-12-28T06:00"))
        assertEquals(at("2027-01-08T07:00"), next(fridays, "2027-01-01T07:00"))
    }

    @Test
    fun aDisabledScheduleAndOneWithNoDaysNeverFire() {
        assertNull(next(fixed("07:00", enabled = false), "2026-12-28T06:00"))
        assertNull(next(fixed("07:00", days = emptySet()), "2026-12-28T06:00"))
    }

    @Test
    fun aPrayerAnchoredTimeIsThePrayerPlusTheOffset() {
        assertEquals(at("2026-12-28T05:30"), next(anchored(Prayer.FAJR, 10), "2026-12-28T04:00", prayersAt("05:20")))
        assertEquals(at("2026-12-28T05:05"), next(anchored(Prayer.FAJR, -15), "2026-12-28T04:00", prayersAt("05:20")))
    }

    @Test
    fun anOffsetThatPassesMidnightBelongsToThePrayersDay() {
        val mondays = anchored(Prayer.ISHA, 120, setOf(DayOfWeek.MONDAY))
        assertEquals(at("2026-12-29T01:00"), next(mondays, "2026-12-29T00:30", prayersAt("23:00")))
    }

    @Test
    fun aDayWithNoKnownPrayerTimeIsPassedOver() {
        val fromTheThirtieth = PrayerTimes { date, _ ->
            if (date < LocalDate.parse("2026-12-30")) null else date.atTime(5, 20).atZone(cairo).toInstant()
        }
        assertEquals(at("2026-12-30T05:30"), next(anchored(Prayer.FAJR, 10), "2026-12-28T04:00", fromTheThirtieth))
        assertNull(next(anchored(Prayer.FAJR, 10), "2026-12-28T04:00", noPrayers))
    }

    @Test
    fun anOffsetOfADayOrMoreIsRefused() {
        assertThrows(IllegalArgumentException::class.java) { TimeRule.AtPrayer(Prayer.ASR, Duration.ofHours(24)) }
        assertThrows(IllegalArgumentException::class.java) { TimeRule.AtPrayer(Prayer.ASR, Duration.ofHours(-24)) }
    }

    // In New York 02:00 to 03:00 does not exist on 2027-03-14, and 01:00 to 02:00 comes twice on 2027-11-07.
    @Test
    fun aTimeTheClockSkipsMovesToTheFirstMinuteAfter() {
        assertEquals(at("2027-03-14T03:00", newYork), next(fixed("02:30"), "2027-03-14T00:00", zone = newYork))
        assertEquals(at("2027-03-15T02:30", newYork), next(fixed("02:30"), "2027-03-14T03:00", zone = newYork))
    }

    @Test
    fun soDoesATimeMovedByHand() {
        val moved = DayOverride("s", LocalDate.parse("2027-03-14"), LocalDateTime.parse("2027-03-14T02:30"))
        val due = nextOccurrence(fixed("07:00"), at("2027-03-14T00:00", newYork), newYork, noPrayers, listOf(moved))
        assertEquals(at("2027-03-14T03:00", newYork), due?.at)
    }

    @Test
    fun soDoesTheEndOfQuietHours() {
        val quiet = QuietHours(LocalTime.parse("23:00"), LocalTime.parse("02:30"))
        assertEquals(at("2027-03-14T03:00", newYork), quiet.endsAfter(at("2027-03-14T01:00", newYork), newYork))
    }

    @Test
    fun quietHoursNeverEndBeforeTheInstantAsked() {
        val quiet = QuietHours(LocalTime.parse("23:00"), LocalTime.parse("01:30"))
        // 01:10 the first time, then 01:10 again an hour later.
        val first = java.time.Instant.parse("2027-11-07T05:10:00Z")
        val second = java.time.Instant.parse("2027-11-07T06:10:00Z")
        assertEquals(java.time.Instant.parse("2027-11-07T05:30:00Z"), quiet.endsAfter(first, newYork))
        assertEquals(java.time.Instant.parse("2027-11-07T06:30:00Z"), quiet.endsAfter(second, newYork))
    }

    @Test
    fun aTimeTheClockRepeatsFiresOnce() {
        val first = next(fixed("01:30"), "2027-11-07T00:00", zone = newYork)!!
        assertEquals(java.time.Instant.parse("2027-11-07T05:30:00Z"), first)
        assertEquals(at("2027-11-08T01:30", newYork), nextOccurrence(fixed("01:30"), first, newYork, noPrayers)?.at)
    }

    @Test
    fun aFixedTimeFollowsTheTimeZone() {
        assertEquals(at("2026-12-28T07:00", newYork), next(fixed("07:00"), "2026-12-28T00:00", zone = newYork))
    }

    @Test
    fun theSoonestInstantCarriesEverySchedulesDueThen() {
        val due = soonestOccurrences(
            listOf(fixed("09:00", "later"), fixed("07:00", "a"), fixed("07:00", "b"), fixed("06:00", "off", enabled = false)),
            at("2026-12-28T05:00"), cairo, noPrayers,
        )
        assertEquals(listOf("a", "b"), due.map { it.schedule.id })
        assertEquals(setOf(at("2026-12-28T07:00")), due.map { it.at }.toSet())
    }

    @Test
    fun everythingInASpanIsListedInOrderForThePlanner() {
        val due = occurrencesBetween(
            listOf(fixed("17:00", "evening"), fixed("07:00", "morning")),
            at("2026-12-28T07:00"), at("2026-12-29T07:00"), cairo, noPrayers,
        )
        assertEquals(listOf("evening", "morning"), due.map { it.schedule.id })
        assertEquals(listOf(at("2026-12-28T17:00"), at("2026-12-29T07:00")), due.map { it.at })
    }

    @Test
    fun nothingScheduledMeansNothingDue() {
        assertEquals(emptyList<Occurrence>(), soonestOccurrences(emptyList(), at("2026-12-28T05:00"), cairo, noPrayers))
    }
}
