package com.rafiq.app.core.domain.schedule

import java.time.LocalTime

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
