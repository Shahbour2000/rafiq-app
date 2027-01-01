package com.rafiq.app.core.domain.schedule

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/**
 * The three essential occasions (0013) as the user can switch them on. [suggested] is only where the time picker
 * starts; nothing is stored until the user turns one on or picks a time (0040).
 */
enum class EssentialOccasion(val key: String, val suggested: LocalTime) {
    MORNING("morning", LocalTime.of(7, 0)),
    EVENING("evening", LocalTime.of(17, 0)),
    BEFORE_SLEEP("before_sleep", LocalTime.of(22, 0)),
}

data class ReminderChoice(val occasion: EssentialOccasion, val time: LocalTime, val on: Boolean)

/** A reminder that never reached the user (plan 19.1). */
data class MissedReminder(val occasion: EssentialOccasion, val time: LocalTime, val yesterday: Boolean)

/** The reminder screen's view of the stored schedules. Blocking calls; keep them off the main thread. */
class EssentialReminders(private val store: ScheduleStore) {
    fun choices(): List<ReminderChoice> {
        val stored = store.schedules().associateBy { it.id }
        return EssentialOccasion.values().map { occasion ->
            val schedule = stored[id(occasion)]
            val time = (schedule?.rule as? TimeRule.Fixed)?.time ?: occasion.suggested
            ReminderChoice(occasion, time, schedule?.enabled == true)
        }
    }


    /**
     * Those of today and yesterday that were too late or could not be shown, newest first. Older ones are let go:
     * the list is not a record of what was missed (0012).
     */
    fun missed(log: ReminderLog, today: LocalDate, zone: ZoneId): List<MissedReminder> {
        val occasions = EssentialOccasion.values().associateBy(::id)
        // A day more: a time moved past midnight belongs to the schedule's day before.
        return log.since(today.minusDays(2))
            .filter { it.suppressed == DropReason.LATE || it.suppressed == DropReason.NOT_DELIVERED }
            .sortedByDescending { it.plannedAt }
            .mapNotNull { row ->
                val occasion = occasions[row.scheduleId] ?: return@mapNotNull null
                val planned = row.plannedAt.atZone(zone)
                val date = planned.toLocalDate()
                if (date !in today.minusDays(1)..today) return@mapNotNull null
                MissedReminder(occasion, planned.toLocalTime(), yesterday = date < today)
            }
    }

    /** A time the user chose is his own reminder, so class P1 (plan 19). */
    fun set(choice: ReminderChoice) = store.save(
        Schedule(
            id = id(choice.occasion),
            collectionKey = choice.occasion.key,
            rule = TimeRule.Fixed(choice.time),
            priority = PriorityClass.P1,
            days = EVERY_DAY,
            enabled = choice.on,
            occasionKey = choice.occasion.key,
        ),
    )

    private fun id(occasion: EssentialOccasion) = "essential:${occasion.key}"
}
