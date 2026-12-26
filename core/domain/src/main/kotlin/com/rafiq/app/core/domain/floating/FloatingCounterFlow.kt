package com.rafiq.app.core.domain.floating

/** Where the first run stands. Kept across activity recreation, so it is a plain enum. */
enum class FloatingStep { IDLE, EXPLAINING, AWAITING_GRANT }

enum class FloatingEffect { NONE, OPEN_OVERLAY_SETTINGS, START_COUNTER }

data class FloatingTransition(val step: FloatingStep, val effect: FloatingEffect = FloatingEffect.NONE)

/**
 * From the user's tap to a counter on screen (docs/DECISIONS/0017). Every way out without the grant ends in
 * [FloatingStep.IDLE] with no effect: a refusal is never followed up, and only the user's next tap asks again.
 */
object FloatingCounterFlow {
    fun request(overlayGranted: Boolean): FloatingTransition =
        if (overlayGranted) start() else FloatingTransition(FloatingStep.EXPLAINING)

    fun accept(step: FloatingStep): FloatingTransition =
        if (step == FloatingStep.EXPLAINING) {
            FloatingTransition(FloatingStep.AWAITING_GRANT, FloatingEffect.OPEN_OVERLAY_SETTINGS)
        } else {
            FloatingTransition(step)
        }

    fun decline(): FloatingTransition = FloatingTransition(FloatingStep.IDLE)

    /** The app is in front again. Android reports nothing back from the settings screen, so this is the check. */
    fun resume(step: FloatingStep, overlayGranted: Boolean): FloatingTransition = when {
        step != FloatingStep.AWAITING_GRANT -> FloatingTransition(step)
        overlayGranted -> start()
        else -> FloatingTransition(FloatingStep.IDLE)
    }

    private fun start() = FloatingTransition(FloatingStep.IDLE, FloatingEffect.START_COUNTER)
}
