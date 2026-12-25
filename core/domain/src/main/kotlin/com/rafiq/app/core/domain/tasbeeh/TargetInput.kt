package com.rafiq.app.core.domain.tasbeeh

import com.rafiq.app.core.domain.localizeDigits

/** What the user typed into the target field. The app proposes no numbers of its own. */
sealed interface TargetInput {
    data class Value(val target: Int?) : TargetInput
    data object Invalid : TargetInput

    companion object {
        val RANGE = 1..100_000

        fun parse(text: String): TargetInput {
            val digits = localizeDigits(text.trim(), "en")
            if (digits.isEmpty()) return Value(null)
            val number = digits.toIntOrNull()
            return if (number != null && number in RANGE) Value(number) else Invalid
        }
    }
}
