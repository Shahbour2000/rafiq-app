package com.rafiq.app.core.domain.schedule

import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId

/**
 * What the log says about delivery for one priority class (plan 19.1, T13). [median] and [worst] are how long
 * after their time reminders were shown; null when none could be measured.
 */
data class Delivery(
    val shown: Int,
    val tooLate: Int,
    val notDelivered: Int,
    val median: Duration?,
    val worst: Duration?,
)

/** The log from [since] on, by class. A class with nothing to report is absent (0036). */
fun deliveryReport(
    entries: List<ReminderEntry>,
    since: LocalDate,
    quiet: QuietHours?,
    zone: ZoneId,
): Map<PriorityClass, Delivery> = entries
    .filter { it.date >= since }
    // The other reasons are the rules working, not a failure to deliver.
    .filter { it.shownAt != null || it.suppressed == DropReason.LATE || it.suppressed == DropReason.NOT_DELIVERED }
    .groupBy { it.priority }
    .mapValues { (_, rows) ->
        val lateness = rows.mapNotNull { row ->
            val shownAt = row.shownAt ?: return@mapNotNull null
            // Held by quiet hours on purpose, so its wait says nothing about the phone.
            if (quiet != null && row.plannedAt.atZone(zone).toLocalTime() in quiet) return@mapNotNull null
            // Merged into an earlier title, an item is shown before its own time.
            maxOf(Duration.between(row.plannedAt, shownAt), Duration.ZERO)
        }.sorted()
        Delivery(
            shown = rows.count { it.shownAt != null },
            tooLate = rows.count { it.suppressed == DropReason.LATE },
            notDelivered = rows.count { it.suppressed == DropReason.NOT_DELIVERED },
            // The lower of the two middle values, so it is one that happened.
            median = lateness.getOrNull((lateness.size - 1) / 2),
            worst = lateness.lastOrNull(),
        )
    }

/** The period the owner's figures cover (plan 19.1). */
private const val DAYS = 14

/** The first day [deliveryLines] needs from the log. */
fun deliverySince(today: LocalDate): LocalDate = today.minusDays(DAYS - 1L)

/** [deliveryReport] of the last 14 days as the text a debug build writes for the owner (0049). Never shown. */
fun deliveryLines(entries: List<ReminderEntry>, today: LocalDate, quiet: QuietHours?, zone: ZoneId): List<String> {
    val since = deliverySince(today)
    val classes = deliveryReport(entries, since, quiet, zone).toSortedMap().map { (priority, delivery) ->
        fun seconds(late: Duration?) = late?.let { "${it.seconds} s" } ?: "-"
        "$priority: shown ${delivery.shown}, too late ${delivery.tooLate}, " +
            "not delivered ${delivery.notDelivered}, " +
            "late median ${seconds(delivery.median)}, worst ${seconds(delivery.worst)}"
    }
    return listOf("$DAYS days from $since") + classes.ifEmpty { listOf("nothing shown or missed") }
}
