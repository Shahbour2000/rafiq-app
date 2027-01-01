package com.rafiq.app.core.domain.schedule

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class CadenceTest {

    private val today = LocalDate.parse("2026-12-28")
    private val settled = Cadence(level = 1, since = today.minusDays(60))

    /** [shown] essential reminders, one a day going back from [endingDaysAgo], then what became of some of them. */
    private fun history(
        shown: Int,
        done: Int = 0,
        dismissed: Int = 0,
        ignored: Int = 0,
        endingDaysAgo: Long = 1,
        priority: PriorityClass = PriorityClass.P3,
    ): List<ReminderEvent> {
        fun events(count: Int, action: ReminderAction) =
            List(count) { ReminderEvent(today.minusDays(endingDaysAgo + it % 10), action, priority) }
        return events(shown, ReminderAction.SHOWN) + events(done, ReminderAction.DONE) +
            events(dismissed, ReminderAction.DISMISSED) + events(ignored, ReminderAction.IGNORED)
    }

    @Test
    fun theLevelsAreThreeFiveAndUpToEightOccasions() {
        assertEquals(listOf(3, 5, 8), (0..2).map { essentialOccasions(it) })
    }

    @Test
    fun aStoredLevelOutOfRangeStandsForTheNearestOne() {
        assertEquals(listOf(3, 8, 8), listOf(-1, 3, Int.MAX_VALUE).map { essentialOccasions(it) })
    }

    @Test
    fun aConsistentUserMovesUpOneLevel() {
        assertEquals(Cadence(2, today), cadenceOn(today, settled, history(shown = 20, done = 14, dismissed = 3)))
    }

    @Test
    fun aUserWhoFallsAwayIsEasedOneLevel() {
        assertEquals(Cadence(0, today, eased = true), cadenceOn(today, settled, history(shown = 20, done = 6)))
        assertEquals(Cadence(0, today, eased = true),
            cadenceOn(today, settled, history(shown = 20, done = 10, dismissed = 4, ignored = 5)))
    }

    @Test
    fun betweenTheThresholdsNothingMoves() {
        assertEquals(settled, cadenceOn(today, settled, history(shown = 20, done = 13)))
        assertEquals(settled, cadenceOn(today, settled, history(shown = 20, done = 16, ignored = 4)))
        assertEquals(settled, cadenceOn(today, settled, history(shown = 20, done = 7, dismissed = 8)))
    }

    @Test
    fun theLevelStaysWithinItsFloorAndCeiling() {
        val top = settled.copy(level = 2)
        val floor = settled.copy(level = 0)
        assertEquals(top, cadenceOn(today, top, history(shown = 20, done = 20)))
        assertEquals(floor, cadenceOn(today, floor, history(shown = 20)))
    }

    @Test
    fun fewerThanTenShownIsNoEvidence() {
        assertEquals(settled, cadenceOn(today, settled, history(shown = 9, done = 9)))
        assertEquals(settled, cadenceOn(today, settled, history(shown = 9)))
    }

    @Test
    fun aLevelIsKeptForTwoWeeksBeforeItCanMoveAgain() {
        val recent = Cadence(1, today.minusDays(13))
        assertEquals(recent, cadenceOn(today, recent, history(shown = 20, done = 20)))
        assertEquals(Cadence(2, today), cadenceOn(today, recent.copy(since = today.minusDays(14)),
            history(shown = 20, done = 20)))
    }

    @Test
    fun afterAnEasingRisingTakesFourWeeks() {
        val eased = Cadence(0, today.minusDays(27), eased = true)
        assertEquals(eased, cadenceOn(today, eased, history(shown = 20, done = 20)))
        assertEquals(Cadence(1, today), cadenceOn(today, eased.copy(since = today.minusDays(28)),
            history(shown = 20, done = 20)))
    }

    @Test
    fun theLongerWindowCountsTheWholeFourWeeks() {
        val eased = Cadence(0, today.minusDays(28), eased = true)
        assertEquals(Cadence(1, today),
            cadenceOn(today, eased, history(shown = 12, done = 12, endingDaysAgo = 15)))
    }

    @Test
    fun afterThreeWeeksOfSilenceNothingMoves() {
        val eased = Cadence(0, today.minusDays(28), eased = true)
        val longAgo = List(12) { ReminderEvent(today.minusDays(22), ReminderAction.SHOWN, PriorityClass.P3) } +
            List(12) { ReminderEvent(today.minusDays(22), ReminderAction.DONE, PriorityClass.P3) }
        assertEquals(eased, cadenceOn(today, eased, longAgo))
    }

    @Test
    fun todayIsNotCountedBecauseItIsNotOver() {
        val withToday = history(shown = 20, done = 14) +
            List(30) { ReminderEvent(today, ReminderAction.SHOWN, PriorityClass.P3) }
        assertEquals(Cadence(2, today), cadenceOn(today, settled, withToday))
    }

    @Test
    fun onlyTheEssentialOccasionsAreEvidence() {
        for (other in listOf(PriorityClass.P1, PriorityClass.P4, PriorityClass.P5)) {
            assertEquals(settled, cadenceOn(today, settled, history(shown = 20, done = 20, priority = other)))
        }
    }

    @Test
    fun snoozingIsNeitherCompletionNorDismissal() {
        val snoozes = List(30) { ReminderEvent(today.minusDays(1), ReminderAction.SNOOZED, PriorityClass.P3) }
        assertEquals(Cadence(2, today), cadenceOn(today, settled, history(shown = 20, done = 14) + snoozes))
    }
}
