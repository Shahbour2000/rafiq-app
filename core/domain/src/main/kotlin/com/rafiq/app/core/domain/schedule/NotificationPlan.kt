package com.rafiq.app.core.domain.schedule

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

/** Items due this close to the first of them share its notification (plan 19). */
private val SLOT = Duration.ofMinutes(10)
private val HOUR = Duration.ofHours(1)

/**
 * The ceiling counts notifications; the contextual allowance counts items (decision 0013). The essential
 * occasions are never charged to the allowance.
 */
data class Limits(val perDay: Int, val perHour: Int, val contextualPerDay: Int, val contextualPerHour: Int) {
    companion object {
        fun defaults(essentialOccasions: Int) =
            Limits(perDay = essentialOccasions + 3, perHour = 2, contextualPerDay = 3, contextualPerHour = 1)
    }
}

/** From [start] up to, not including, [end]; may pass midnight. */
data class QuietHours(val start: LocalTime, val end: LocalTime) {
    operator fun contains(time: LocalTime): Boolean =
        if (start <= end) time >= start && time < end else time >= start || time < end

    /** The first [end] after [instant]. */
    fun endsAfter(instant: Instant, zone: ZoneId): Instant {
        val local = instant.atZone(zone)
        val date = if (local.toLocalTime() < end) local.toLocalDate() else local.toLocalDate().plusDays(1)
        val at = date.atTime(end)
        val first = at.instantIn(zone)
        if (first > instant) return first
        // [instant] is in the second run of a repeated hour: the end that comes again is the one ahead.
        return ZonedDateTime.of(at, zone).withLaterOffsetAtOverlap().toInstant()
    }
}

/** One notification: the first item gives the title, the rest are listed inside. */
data class Notification(val at: Instant, val items: List<Occurrence>, val canSnooze: Boolean = true)

/** What the notification names: its items' occasions, in their order, each once (plan 19). */
fun Notification.occasions(): List<String> = items.map { it.schedule.occasionKey }.distinct()

enum class DropReason { ALREADY_SHOWN, QUIET_HOURS, ALLOWANCE, DAY_LIMIT, HOUR_LIMIT, LATE, NOT_DELIVERED }

data class Dropped(val occurrence: Occurrence, val reason: DropReason)

data class NotificationPlan(val notifications: List<Notification>, val dropped: List<Dropped>)

internal val byClass = compareBy<Occurrence>({ it.schedule.priority }, { it.at })

private val Occurrence.isContextual get() = schedule.priority >= PriorityClass.P4

private val Occurrence.oncePerDay get() = Triple(schedule.collectionKey, schedule.occasionKey, date)

/**
 * What [due] becomes under the quiet hours and limits of plan 19. [shown] is what was already shown, for the
 * counts and for what must not repeat. The higher class takes its place first, so a ceiling drops the lowest.
 * The user's own reminders (P1) are counted but never dropped by a ceiling.
 */
fun planNotifications(
    due: List<Occurrence>,
    limits: Limits,
    quiet: QuietHours?,
    zone: ZoneId,
    shown: List<Notification>,
): NotificationPlan {
    val dropped = mutableListOf<Dropped>()

    val awake = due.mapNotNull { item ->
        when {
            quiet == null || item.at.atZone(zone).toLocalTime() !in quiet -> item
            item.waitsForQuiet ->
                item.copy(at = quiet.endsAfter(item.at, zone), heldForQuiet = item.movedByHand)
            else -> null.also { dropped += Dropped(item, DropReason.QUIET_HOURS) }
        }
    }

    val seen = shown.flatMap { it.items }.mapTo(mutableSetOf()) { it.oncePerDay }
    val fresh = awake.sortedWith(byClass).filter { item ->
        seen.add(item.oncePerDay).also { if (!it) dropped += Dropped(item, DropReason.ALREADY_SHOWN) }
    }

    val slots = mutableListOf<MutableList<Occurrence>>()
    for (item in fresh.sortedBy { it.at }) {
        val open = slots.lastOrNull()
        if (open != null && item.at <= open.first().at + SLOT) open += item else slots += mutableListOf(item)
    }

    val accepted = mutableListOf<Notification>()
    for (slot in slots.map { it.sortedWith(byClass) }.sortedWith { a, b -> byClass.compare(a.first(), b.first()) }) {
        val at = slot.first().at
        val date = at.atZone(zone).toLocalDate()
        val before = shown + accepted
        val contextual = before.flatMap { n -> n.items.filter { it.isContextual }.map { n.at } }.toMutableList()
        val items = slot.filter { item ->
            if (!item.isContextual) return@filter true
            val fits = fits(contextual, at, date, zone, limits.contextualPerDay, limits.contextualPerHour)
            if (fits == null) contextual += at else dropped += Dropped(item, DropReason.ALLOWANCE)
            fits == null
        }
        if (items.isEmpty()) continue
        val own = items.first().schedule.priority == PriorityClass.P1
        val over = if (own) null else fits(before.map { it.at }, at, date, zone, limits.perDay, limits.perHour)
        if (over == null) accepted += Notification(at, items) else dropped += items.map { Dropped(it, over) }
    }
    return NotificationPlan(accepted.sortedBy { it.at }, dropped)
}

/** Null when one more at [at] stays within both limits; otherwise the limit it would break. */
private fun fits(
    taken: List<Instant>,
    at: Instant,
    date: LocalDate,
    zone: ZoneId,
    perDay: Int,
    perHour: Int,
): DropReason? {
    if (taken.count { it.atZone(zone).toLocalDate() == date } >= perDay) return DropReason.DAY_LIMIT
    val all = taken + at
    val crowded = all.filter { it > at - HOUR && it <= at }
        .any { start -> all.count { it >= start && it < start + HOUR } > perHour }
    return if (crowded) DropReason.HOUR_LIMIT else null
}
