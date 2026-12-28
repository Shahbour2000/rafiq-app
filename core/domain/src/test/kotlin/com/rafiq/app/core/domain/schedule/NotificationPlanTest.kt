package com.rafiq.app.core.domain.schedule

import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class NotificationPlanTest {

    private val cairo = ZoneId.of("Africa/Cairo")
    private val roomy = Limits(perDay = 20, perHour = 20, contextualPerDay = 20, contextualPerHour = 20)
    private val night = QuietHours(LocalTime.parse("22:00"), LocalTime.parse("06:00"))

    private fun at(text: String) = LocalDateTime.parse(text).atZone(cairo).toInstant()

    private fun due(
        id: String,
        time: String,
        priority: PriorityClass = PriorityClass.P3,
        collection: String = id,
        occasion: String = "fixture_occasion",
        catchUp: Boolean = false,
    ): Occurrence {
        val moment = LocalDateTime.parse(time)
        val schedule = Schedule(id, collection, TimeRule.Fixed(moment.toLocalTime()), priority, EVERY_DAY, true,
            occasion, catchUp)
        return Occurrence(schedule, moment.toLocalDate(), moment.atZone(cairo).toInstant())
    }

    private fun plan(
        vararg items: Occurrence,
        limits: Limits = roomy,
        quiet: QuietHours? = null,
        shown: List<Notification> = emptyList(),
    ) = planNotifications(items.toList(), limits, quiet, cairo, shown)

    private fun NotificationPlan.ids() = notifications.map { n -> n.items.map { it.schedule.id } }

    private fun NotificationPlan.reasons() = dropped.associate { it.occurrence.schedule.id to it.reason }

    @Test
    fun itemsInTheSameTenMinutesMakeOneNotification() {
        val plan = plan(due("a", "2026-12-28T07:00"), due("b", "2026-12-28T07:10"), due("c", "2026-12-28T07:11"))
        assertEquals(listOf(listOf("a", "b"), listOf("c")), plan.ids())
    }

    @Test
    fun theHighestClassGivesTheTitleAndTheTime() {
        val plan = plan(due("occasion", "2026-12-28T07:00"), due("own", "2026-12-28T07:05", PriorityClass.P1))
        assertEquals(listOf(listOf("own", "occasion")), plan.ids())
        assertEquals(at("2026-12-28T07:05"), plan.notifications.single().at)
    }

    @Test
    fun theDailyCeilingDropsTheLowestClassFirstWhateverTheHour() {
        val plan = plan(
            due("suggested", "2026-12-28T07:00", PriorityClass.P5),
            due("evening", "2026-12-28T17:00"),
            limits = roomy.copy(perDay = 1),
        )
        assertEquals(listOf(listOf("evening")), plan.ids())
        assertEquals(mapOf("suggested" to DropReason.DAY_LIMIT), plan.reasons())
    }

    @Test
    fun theCeilingIsPerCalendarDayAndCountsWhatWasShown() {
        val earlier = plan(due("morning", "2026-12-28T07:00")).notifications
        val plan = plan(
            due("evening", "2026-12-28T17:00"),
            due("next", "2026-12-29T07:00"),
            limits = roomy.copy(perDay = 1),
            shown = earlier,
        )
        assertEquals(listOf(listOf("next")), plan.ids())
    }

    @Test
    fun anyHourHoldsNoMoreThanTheHourlyCeiling() {
        val plan = plan(
            due("a", "2026-12-28T07:00"), due("b", "2026-12-28T07:20"), due("c", "2026-12-28T07:40"),
            due("d", "2026-12-28T08:00"),
            limits = roomy.copy(perHour = 2),
        )
        assertEquals(listOf(listOf("a"), listOf("b"), listOf("d")), plan.ids())
        assertEquals(mapOf("c" to DropReason.HOUR_LIMIT), plan.reasons())
    }

    @Test
    fun theUsersOwnRemindersAreNeverDroppedByACeiling() {
        val plan = plan(
            due("one", "2026-12-28T07:00", PriorityClass.P1), due("two", "2026-12-28T07:30", PriorityClass.P1),
            limits = roomy.copy(perDay = 1, perHour = 1),
        )
        assertEquals(listOf(listOf("one"), listOf("two")), plan.ids())
    }

    @Test
    fun withNoContextualAllowanceTheEssentialOccasionsStillAppear() {
        val plan = plan(
            due("morning", "2026-12-28T07:00"), due("context", "2026-12-28T07:00", PriorityClass.P4),
            limits = Limits.defaults(essentialOccasions = 3).copy(contextualPerDay = 0),
        )
        assertEquals(listOf(listOf("morning")), plan.ids())
        assertEquals(mapOf("context" to DropReason.ALLOWANCE), plan.reasons())
    }

    @Test
    fun theDefaultsAreTheThreeEssentialsAndThreeContextualItems() {
        assertEquals(Limits(perDay = 6, perHour = 2, contextualPerDay = 3, contextualPerHour = 1),
            Limits.defaults(essentialOccasions = 3))
    }

    @Test
    fun contextualItemsAreOneAnHourEvenWhenMerged() {
        val plan = plan(
            due("x", "2026-12-28T12:00", PriorityClass.P4), due("y", "2026-12-28T12:01", PriorityClass.P5),
            limits = Limits.defaults(essentialOccasions = 3),
        )
        assertEquals(listOf(listOf("x")), plan.ids())
        assertEquals(mapOf("y" to DropReason.ALLOWANCE), plan.reasons())
    }

    @Test
    fun aCollectionIsShownOncePerOccasionPerDay() {
        val plan = plan(
            due("first", "2026-12-28T07:00", collection = "c"),
            due("again", "2026-12-28T09:00", collection = "c"),
            due("other", "2026-12-28T17:00", collection = "c", occasion = "another_occasion"),
            due("tomorrow", "2026-12-29T07:00", collection = "c"),
        )
        assertEquals(listOf(listOf("first"), listOf("other"), listOf("tomorrow")), plan.ids())
        assertEquals(mapOf("again" to DropReason.ALREADY_SHOWN), plan.reasons())
    }

    @Test
    fun nothingIsShownInQuietHours() {
        val plan = plan(due("late", "2026-12-28T23:00"), due("early", "2026-12-29T05:59"), quiet = night)
        assertEquals(emptyList<List<String>>(), plan.ids())
        assertEquals(setOf(DropReason.QUIET_HOURS), plan.reasons().values.toSet())
    }

    @Test
    fun quietHoursStartAtTheirFirstMinuteAndEndBeforeTheirLast() {
        val plan = plan(due("start", "2026-12-28T22:00"), due("end", "2026-12-29T06:00"), quiet = night)
        assertEquals(listOf(listOf("end")), plan.ids())
    }

    @Test
    fun catchUpItemsArriveTogetherWhenQuietHoursEnd() {
        val plan = plan(
            due("late", "2026-12-28T23:00", catchUp = true), due("early", "2026-12-29T03:00", catchUp = true),
            quiet = night,
        )
        assertEquals(listOf(listOf("late", "early")), plan.ids())
        assertEquals(at("2026-12-29T06:00"), plan.notifications.single().at)
    }
}
