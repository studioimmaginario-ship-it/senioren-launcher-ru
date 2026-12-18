package com.seniorenlauncher.ui.screens

/**
 * Changing the PIN in Settings: the current PIN (the factory PIN 1234 while none was chosen), then the new PIN
 * twice. A new PIN that is easy to guess or the same as the current one is refused on the NEW step.
 */
data class PinChange(
    val step: Step,
    val currentPin: String = "",
    val newPin: String = "",
    val problem: Problem? = null
) {
    enum class Step { CURRENT, NEW, CONFIRM, DONE }
    enum class Problem { MISMATCH, WEAK, SAME_AS_CURRENT }

    /** The current PIN [pin] was checked (with the usual lockout after wrong tries). */
    fun currentAccepted(pin: String) = if (step == Step.CURRENT) PinChange(Step.NEW, currentPin = pin) else this

    /** A complete PIN typed on the NEW or CONFIRM step; a different repeat starts over at NEW. */
    fun entered(pin: String): PinChange = when (step) {
        Step.NEW -> when {
            pin == currentPin -> copy(problem = Problem.SAME_AS_CURRENT)
            isWeak(pin) -> copy(problem = Problem.WEAK)
            else -> copy(step = Step.CONFIRM, newPin = pin, problem = null)
        }
        Step.CONFIRM ->
            if (pin == newPin) copy(step = Step.DONE, problem = null)
            else copy(step = Step.NEW, newPin = "", problem = Problem.MISMATCH)
        else -> this
    }

    /** Back from "repeat the new PIN" to "new PIN". */
    fun back() = if (step == Step.CONFIRM) copy(step = Step.NEW, newPin = "", problem = null) else this

    companion object {
        fun start() = PinChange(Step.CURRENT)

        /** Easy to guess: one digit four times (0000) or a run up or down (1234, 4321). 1234 is the factory PIN. */
        fun isWeak(pin: String): Boolean {
            if (pin.length < 2 || !pin.all { it.isDigit() }) return false
            val steps = pin.zipWithNext { a, b -> b - a }.toSet()
            return steps == setOf(0) || steps == setOf(1) || steps == setOf(-1)
        }
    }
}
