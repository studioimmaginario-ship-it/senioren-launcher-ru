package com.seniorenlauncher.ui.screens

import com.seniorenlauncher.ui.screens.PinChange.Problem
import com.seniorenlauncher.ui.screens.PinChange.Step
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PinChangeTest {

    private fun afterCurrent(current: String = "2580") = PinChange.start().currentAccepted(current)

    @Test fun theCurrentPinIsAlwaysAskedFirst() {
        assertEquals(Step.CURRENT, PinChange.start().step)
    }

    @Test fun theNewPinTypedTwiceIsDone() {
        val done = afterCurrent().entered("5871").entered("5871")
        assertEquals(Step.DONE, done.step)
        assertEquals("5871", done.newPin)
    }

    @Test fun aDifferentRepeatStartsOverAtTheNewPin() {
        val again = afterCurrent().entered("5871").entered("5872")
        assertEquals(Step.NEW, again.step)
        assertEquals(Problem.MISMATCH, again.problem)
        assertEquals("", again.newPin)
        assertNull(again.entered("1739").problem)
    }

    @Test fun typingBeforeTheCurrentPinIsCheckedChangesNothing() {
        val start = PinChange.start()
        assertEquals(start, start.entered("5871"))
    }

    @Test fun theSamePinAsNowIsRefused() {
        val same = afterCurrent("2580").entered("2580")
        assertEquals(Step.NEW, same.step)
        assertEquals(Problem.SAME_AS_CURRENT, same.problem)
    }

    @Test fun easyPinsAreRefused() {
        for (pin in listOf("1234", "0000", "7777", "4321", "6789", "3210")) {
            val weak = afterCurrent().entered(pin)
            assertEquals(pin, Step.NEW, weak.step)
            assertEquals(pin, Problem.WEAK, weak.problem)
        }
        assertFalse(PinChange.isWeak("1357"))
        assertFalse(PinChange.isWeak("1243"))
        assertTrue(PinChange.isWeak("9876"))
    }

    @Test fun backFromTheRepeatAsksTheNewPinAgain() {
        val back = afterCurrent().entered("5871").back()
        assertEquals(Step.NEW, back.step)
        assertEquals("", back.newPin)
        assertEquals("2580", back.currentPin)
    }
}
