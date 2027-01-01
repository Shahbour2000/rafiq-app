package com.rafiq.app.core.domain.schedule

import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DeliveryReportTest {

    private val cairo = ZoneId.of("Africa/Cairo")
    private val day = LocalDate.parse("2026-12-28")
    private val night = QuietHours(LocalTime.parse("22:00"), LocalTime.parse("06:00"))

    private fun row(
        time: String = "07:00",
        late: Long? = 0,
        reason: DropReason? = null,
        priority: PriorityClass = PriorityClass.P3,
        date: LocalDate = day,
    ): ReminderEntry {
        val planned = LocalDateTime.of(date, LocalTime.parse(time)).atZone(cairo).toInstant()
        val shown = if (reason == null) planned.plus(Duration.ofMinutes(late!!)) else null
        return ReminderEntry("$time$late$reason$priority$date", "s", priority, date, planned, shown, null, reason, 0)
    }

    private fun report(vararg rows: ReminderEntry) = deliveryReport(rows.toList(), day, night, cairo)

    private fun minutes(count: Long) = Duration.ofMinutes(count)

    @Test
    fun countsAndMeasuresEachClassApart() {
        val report = report(
            row(late = 1),
            row(late = 9),
            row(late = 3),
            row(late = 20),
            row(late = 2, priority = PriorityClass.P1),
        )
        assertEquals(Delivery(4, 0, 0, minutes(3), minutes(20)), report[PriorityClass.P3])
        assertEquals(Delivery(1, 0, 0, minutes(2), minutes(2)), report[PriorityClass.P1])
        assertNull(report[PriorityClass.P2])
    }

    @Test
    fun countsWhatNeverArrived() {
        val report = report(row(reason = DropReason.LATE), row(reason = DropReason.NOT_DELIVERED))
        assertEquals(Delivery(0, 1, 1, null, null), report[PriorityClass.P3])
    }

    @Test
    fun whatTheRulesHeldBackIsNoFailure() {
        assertEquals(emptyMap<PriorityClass, Delivery>(), report(row(reason = DropReason.DAY_LIMIT)))
    }

    @Test
    fun aWaitForQuietHoursIsNotLateness() {
        val report = report(row(time = "23:00", late = 420), row(late = 4))
        assertEquals(Delivery(2, 0, 0, minutes(4), minutes(4)), report[PriorityClass.P3])
    }

    @Test
    fun shownEarlyInAMergeCountsAsOnTime() {
        assertEquals(minutes(0), report(row(late = -5))[PriorityClass.P3]?.worst)
    }

    @Test
    fun olderRowsAreLeftOut() {
        assertEquals(emptyMap<PriorityClass, Delivery>(), report(row(date = day.minusDays(1))))
    }

    private fun lines(vararg rows: ReminderEntry) = deliveryLines(rows.toList(), day.plusDays(13), night, cairo)

    @Test
    fun theLinesSayThePeriodAndEachClassInOrder() {
        assertEquals(
            listOf(
                "14 days from 2026-12-28",
                "P1: shown 1, too late 0, not delivered 0, late median 120 s, worst 120 s",
                "P3: shown 0, too late 1, not delivered 1, late median -, worst -",
            ),
            lines(
                row(reason = DropReason.LATE),
                row(reason = DropReason.NOT_DELIVERED),
                row(late = 2, priority = PriorityClass.P1),
            ),
        )
    }

    @Test
    fun theLinesCoverTodayAndTheThirteenDaysBefore() {
        assertEquals(
            listOf("14 days from 2026-12-28", "nothing shown or missed"),
            lines(row(date = day.minusDays(1))),
        )
    }
}
