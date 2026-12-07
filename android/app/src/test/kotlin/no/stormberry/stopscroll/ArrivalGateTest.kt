package no.stormberry.stopscroll

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The arrival gate (0.0.5, O2): when a feed seen in YouTube is looked at again before anything is
 * pressed. The decision itself runs here (review finding 12); tests/guards.test.ts pins only how
 * FeedService wires it.
 */
class ArrivalGateTest {
    private var t = 100_000L
    private val gate = ArrivalGate { t }
    private val yt = "com.google.android.youtube"
    private val ig = "com.instagram.android"

    @Test fun theFirstEventStartsAVisitAndASightingInItIsConfirmed() {
        gate.onEvent(yt)
        assertTrue(gate.inWindow(yt))
        assertEquals(ArrivalGate.FirstLook.CONFIRM, gate.firstLook(confirmOnArrival = true, ladderRunning = false, pkg = yt))
        assertEquals(ArrivalGate.ARRIVAL_MS, gate.msLeft(yt))
    }

    @Test fun theWindowEndsAfterTwoSeconds() {
        gate.onEvent(yt)
        t += ArrivalGate.ARRIVAL_MS - 1
        gate.onEvent(yt)
        assertTrue("1,999 ms in", gate.inWindow(yt))
        assertEquals(1L, gate.msLeft(yt))
        t += 1
        gate.onEvent(yt)
        assertFalse("2,000 ms in", gate.inWindow(yt))
        assertEquals(0L, gate.msLeft(yt))
        assertEquals(ArrivalGate.FirstLook.ACT, gate.firstLook(true, false, yt))
    }

    @Test fun eventsKeepOneVisitAndOnlyAQuietGapStartsANewOne() {
        gate.onEvent(yt)
        // An event every second for a minute: one visit, past its window.
        repeat(60) {
            t += 1_000
            gate.onEvent(yt)
        }
        assertEquals(ArrivalGate.FirstLook.ACT, gate.firstLook(true, false, yt))
        // A gap just under QUIET_MS (a still screen, or a short trip to another app): the same visit.
        t += ArrivalGate.QUIET_MS
        gate.onEvent(yt)
        assertEquals(ArrivalGate.FirstLook.ACT, gate.firstLook(true, false, yt))
        // A gap over it, then an event: a new visit (review finding 6: also inside the app, after a still screen).
        t += ArrivalGate.QUIET_MS + 1
        gate.onEvent(yt)
        assertEquals(ArrivalGate.FirstLook.CONFIRM, gate.firstLook(true, false, yt))
    }

    @Test fun onlyTheRulesFlagAndAnIdleLadderConfirm() {
        gate.onEvent(yt)
        assertEquals("the flag off acts at once, as before 0.0.5", ArrivalGate.FirstLook.ACT, gate.firstLook(confirmOnArrival = false, ladderRunning = false, pkg = yt))
        assertEquals("a running ladder acts (the ladder ignores the sighting, as before)", ArrivalGate.FirstLook.ACT, gate.firstLook(confirmOnArrival = true, ladderRunning = true, pkg = yt))
        assertEquals(ArrivalGate.FirstLook.CONFIRM, gate.firstLook(confirmOnArrival = true, ladderRunning = false, pkg = yt))
    }

    @Test fun appsHaveTheirOwnVisits() {
        gate.onEvent(yt)
        t += 5_000
        gate.onEvent(yt)
        gate.onEvent(ig)
        assertFalse(gate.inWindow(yt))
        assertTrue(gate.inWindow(ig))
    }

    @Test fun clearForgetsEveryVisit() {
        gate.onEvent(yt)
        t += 5_000
        gate.onEvent(yt)
        assertFalse(gate.inWindow(yt))
        gate.clear()
        assertEquals("no visit known: nothing to wait for", 0L, gate.msLeft(yt))
        assertTrue("no visit known: a sighting is confirmed", gate.inWindow(yt))
        gate.onEvent(yt) // screen on again, or the plan active again: a new visit
        assertEquals(ArrivalGate.FirstLook.CONFIRM, gate.firstLook(true, false, yt))
    }

    @Test fun theClosingLookComesAfterTheWindowAndAfterTheConfirmingLook() {
        gate.onEvent(yt)
        t += 300 // the first sighting, 300 ms into the visit
        assertEquals(ArrivalGate.FirstLook.CONFIRM, gate.firstLook(true, false, yt))
        t += ArrivalGate.CONFIRM_MS // the confirming look, which finds nothing
        assertTrue(gate.msLeft(yt) > 0)
        val closingIn = gate.closingLookInMs(yt)
        assertEquals(ArrivalGate.ARRIVAL_MS - 300 - ArrivalGate.CONFIRM_MS + ArrivalGate.CLOSING_MARGIN_MS, closingIn)
        t += closingIn
        assertFalse("by the closing look, no look waits", gate.inWindow(yt))
        assertEquals(ArrivalGate.FirstLook.ACT, gate.firstLook(true, false, yt))
    }

    // The full timeline after a sighting (review 0.0.5, finding 3): the decision after the confirming
    // look runs here, with the injected clock, not only as source text in tests/guards.test.ts.
    @Test fun anEarlySightingWhoseConfirmingLookFindsNothingGetsOneClosingLookJustAfterTheWindow() {
        gate.onEvent(yt) // the visit starts at 0
        t += 300 // the first sighting, 300 ms in
        assertEquals(ArrivalGate.FirstLook.CONFIRM, gate.firstLook(true, false, yt))
        t += ArrivalGate.CONFIRM_MS // the confirming look at 1,500 ms finds nothing
        val closingIn = gate.afterConfirm(found = false, pkg = yt)
        assertEquals(550L, closingIn)
        t += closingIn!! // the closing look at 2,050 ms: no look waits any more
        assertEquals(2_050L, t - 100_000L)
        assertEquals(ArrivalGate.FirstLook.ACT, gate.firstLook(true, false, yt))
    }

    @Test fun aConfirmingLookThatFindsTheFeedNeedsNoClosingLook() {
        gate.onEvent(yt)
        t += 300
        t += ArrivalGate.CONFIRM_MS
        assertNull(gate.afterConfirm(found = true, pkg = yt))
    }

    @Test fun aLateSightingIsClosedByItsConfirmingLookAloneAtMostThreePointTwoSecondsIn() {
        gate.onEvent(yt)
        t += 1_500 // the first sighting, 1,500 ms in
        assertEquals(ArrivalGate.FirstLook.CONFIRM, gate.firstLook(true, false, yt))
        t += ArrivalGate.CONFIRM_MS // the confirming look at 2,700 ms: the window is over
        assertEquals(0L, gate.msLeft(yt))
        assertNull("no closing look after a late sighting", gate.afterConfirm(found = false, pkg = yt))
        // The latest sighting in the window is at 1,999 ms; its confirming look, the latest close, at 3,199 ms.
        assertTrue(ArrivalGate.ARRIVAL_MS - 1 + ArrivalGate.CONFIRM_MS < 3_200L)
        // The latest closing look (after a sighting at 0 ms) comes before that.
        assertTrue(ArrivalGate.ARRIVAL_MS + ArrivalGate.CLOSING_MARGIN_MS < ArrivalGate.ARRIVAL_MS + ArrivalGate.CONFIRM_MS)
    }

    @Test fun withNoVisitKnownTheConfirmingLookGetsNoClosingLook() {
        assertEquals("no visit known: the closing look would wait only the margin", ArrivalGate.CLOSING_MARGIN_MS, gate.closingLookInMs(yt))
        assertNull(gate.afterConfirm(found = false, pkg = yt))
        assertNull(gate.afterConfirm(found = true, pkg = yt))
    }

    @Test fun theConstantsKeepTheirOrder() {
        // An early sighting's confirming look must be able to come inside the window, so its closing
        // look can follow it; a sighting from ARRIVAL_MS - CONFIRM_MS on is confirmed after the window.
        assertTrue(ArrivalGate.CONFIRM_MS < ArrivalGate.ARRIVAL_MS)
        assertTrue(ArrivalGate.ARRIVAL_MS < ArrivalGate.QUIET_MS)
        assertTrue(ArrivalGate.CLOSING_MARGIN_MS in 1..ArrivalGate.CONFIRM_MS)
        assertEquals(1_200L, ArrivalGate.CONFIRM_MS)
        assertEquals(2_000L, ArrivalGate.ARRIVAL_MS)
        assertEquals(30_000L, ArrivalGate.QUIET_MS)
    }
}
