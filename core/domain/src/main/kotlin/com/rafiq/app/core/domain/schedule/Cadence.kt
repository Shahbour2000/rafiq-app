package com.rafiq.app.core.domain.schedule

import java.time.LocalDate

enum class ReminderAction { SHOWN, DONE, SNOOZED, DISMISSED, IGNORED }

/** One thing that happened to one reminder. The daily question has no event here: it is not a signal (0013). */
data class ReminderEvent(val date: LocalDate, val action: ReminderAction, val priority: PriorityClass)

/**
 * The stored state of the cadence rule. [since] is the day this [level] began, the install day at first; [eased]
 * when it was reached by easing off. None of it is ever shown to the user.
 */
data class Cadence(val level: Int, val since: LocalDate, val eased: Boolean = false)

private val OCCASIONS = listOf(3, 5, 8)

// The numbers are proposed defaults to tune, not the owner's decisions (0013).
private const val WINDOW_DAYS = 14L
private const val WINDOW_AFTER_EASING_DAYS = 28L
private const val SILENCE_DAYS = 21L
private const val MIN_SHOWN = 10
private const val RAISE_COMPLETION = 70
private const val RAISE_DISMISSAL = 15
private const val EASE_COMPLETION = 35
private const val EASE_DISMISSAL = 40

/**
 * How many essential occasions a day [level] stands for; the top one is "up to" this many. The level is read from
 * the database, so one out of range counts as the nearest: throwing would stop every reminder.
 */
fun essentialOccasions(level: Int): Int = OCCASIONS[level.coerceIn(0, OCCASIONS.lastIndex)]

private class Evidence(events: List<ReminderEvent>) {
    val shown = events.count { it.action == ReminderAction.SHOWN }
    private val done = events.count { it.action == ReminderAction.DONE }
    private val dropped = events.count {
        it.action == ReminderAction.DISMISSED || it.action == ReminderAction.IGNORED
    }

    fun completionAtLeast(percent: Int) = done * 100 >= shown * percent

    fun dismissalAbove(percent: Int) = dropped * 100 > shown * percent
}

/**
 * The cadence as of [today] (decision 0013): at most one level up or down, judged on the smart reminders of
 * the days before today. [current] comes back unchanged when there is too little to judge by.
 */
fun cadenceOn(today: LocalDate, current: Cadence, events: List<ReminderEvent>): Cadence {
    // The smart reminders only: the essential ones are P1 and never move the level (0066).
    val judged = events.filter {
        it.date < today && (it.priority == PriorityClass.P2 || it.priority == PriorityClass.P3)
    }
    val lastShown = judged.filter { it.action == ReminderAction.SHOWN }.maxOfOrNull { it.date } ?: return current
    if (lastShown < today.minusDays(SILENCE_DAYS)) return current

    // Null until the level has lasted the whole window, or when the window holds too little.
    fun evidence(days: Long): Evidence? {
        val start = today.minusDays(days)
        if (current.since > start) return null
        return Evidence(judged.filter { it.date >= start }).takeIf { it.shown >= MIN_SHOWN }
    }

    val recent = evidence(WINDOW_DAYS)
    if (current.level > 0 && recent != null &&
        (!recent.completionAtLeast(EASE_COMPLETION) || recent.dismissalAbove(EASE_DISMISSAL))
    ) {
        return Cadence(current.level - 1, today, eased = true)
    }

    val forRaise = evidence(if (current.eased) WINDOW_AFTER_EASING_DAYS else WINDOW_DAYS)
    if (current.level < OCCASIONS.lastIndex && forRaise != null &&
        forRaise.completionAtLeast(RAISE_COMPLETION) && !forRaise.dismissalAbove(RAISE_DISMISSAL)
    ) {
        return Cadence(current.level + 1, today)
    }
    return current
}

/**
 * Runs the rule over the log and stores what it says. Until something moves, the first level counts from
 * [installDay] (0027). Run it after a wake, which is what records the ignored ones.
 */
fun runCadence(today: LocalDate, installDay: LocalDate, settings: ReminderSettingsStore, log: ReminderLog): Cadence {
    val stored = settings.cadence()
    val current = stored ?: Cadence(0, installDay)
    val events = reminderEvents(log.since(today.minusDays(WINDOW_AFTER_EASING_DAYS)))
    val next = cadenceOn(today, current, events)
    if (next != stored) settings.saveCadence(next)
    return next
}
