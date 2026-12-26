package com.rafiq.app.core.domain.floating

import org.junit.Assert.assertEquals
import org.junit.Test

class FloatingCounterFlowTest {

    private fun to(step: FloatingStep, effect: FloatingEffect = FloatingEffect.NONE) = FloatingTransition(step, effect)

    @Test
    fun withTheOverlayAlreadyAllowedARequestStartsAtOnce() {
        assertEquals(to(FloatingStep.IDLE, FloatingEffect.START_COUNTER), FloatingCounterFlow.request(overlayGranted = true))
    }

    @Test
    fun withoutItTheStepsAreExplainedBeforeSettingsOpen() {
        assertEquals(to(FloatingStep.EXPLAINING), FloatingCounterFlow.request(overlayGranted = false))
        assertEquals(
            to(FloatingStep.AWAITING_GRANT, FloatingEffect.OPEN_OVERLAY_SETTINGS),
            FloatingCounterFlow.accept(FloatingStep.EXPLAINING),
        )
    }

    @Test
    fun decliningTheExplanationLeavesNothingPending() {
        assertEquals(to(FloatingStep.IDLE), FloatingCounterFlow.decline())
    }

    @Test
    fun comingBackWithTheGrantStartsTheCounter() {
        assertEquals(
            to(FloatingStep.IDLE, FloatingEffect.START_COUNTER),
            FloatingCounterFlow.resume(FloatingStep.AWAITING_GRANT, overlayGranted = true),
        )
    }

    @Test
    fun comingBackWithoutItIsDroppedSilentlyAndNotAskedAgain() {
        val back = FloatingCounterFlow.resume(FloatingStep.AWAITING_GRANT, overlayGranted = false)
        assertEquals(to(FloatingStep.IDLE), back)
        assertEquals(to(FloatingStep.IDLE), FloatingCounterFlow.resume(back.step, overlayGranted = true))
    }

    @Test
    fun aGrantNobodyAskedForDoesNotStartAnything() {
        assertEquals(to(FloatingStep.IDLE), FloatingCounterFlow.resume(FloatingStep.IDLE, overlayGranted = true))
        assertEquals(to(FloatingStep.EXPLAINING), FloatingCounterFlow.resume(FloatingStep.EXPLAINING, overlayGranted = true))
    }

    @Test
    fun acceptOutsideTheExplanationDoesNothing() {
        assertEquals(to(FloatingStep.IDLE), FloatingCounterFlow.accept(FloatingStep.IDLE))
    }
}
