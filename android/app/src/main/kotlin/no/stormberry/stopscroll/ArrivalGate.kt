package no.stormberry.stopscroll

/*
 * The arrival gate (0.0.5, O2). On 2026-11-01 YouTube, opened from the launcher, showed StopScroll's
 * "closed YouTube Shorts" on its loading screen with no Shorts in view (on video); on 2026-10-31 one
 * close was counted the same way, with no record of the screen. The credible cause, not proven:
 * after Android has ended YouTube's process in the background, YouTube rebuilds its last screen for
 * a moment while it opens, and the Shorts player's view IDs are there, full height, before Home is
 * drawn over them. This is a guard, not a proven fix.
 *
 * So, for a surface whose rule says `"confirmOnArrival": true` (YouTube's Shorts only), a feed seen
 * at the start of a VISIT is not acted on at once:
 *   - a visit starts with the first event from the app after [QUIET_MS] with no event from it, or
 *     after [clear] (screen off, a plan that is not active, the service stopping). The service gets
 *     events only from the apps it watches, so a visit start is "the app has just come to the front,
 *     or nothing on its screen has moved for a while";
 *   - in the first [ARRIVAL_MS] of a visit, the first sighting starts a CONFIRMING look [CONFIRM_MS]
 *     later, through the same rules, view IDs and window check as every look. A feed still there is
 *     closed by the normal ladder, with the same message and count; a feed that has gone needed no
 *     close, and nothing is pressed, shown or counted;
 *   - when the confirming look finds nothing and the window is still open, one CLOSING look runs
 *     just after the window ends ([afterConfirm]). By then no look waits, so a real feed still
 *     there is closed at once. A sighting from [ARRIVAL_MS] - [CONFIRM_MS] on gets its confirming
 *     look after the window, so it gets no closing look.
 * So a real feed that a look can read is closed [CONFIRM_MS] after the first sighting, or, when the
 * confirming look comes inside the window and finds nothing, just after the window: at the latest
 * [ARRIVAL_MS] + [CONFIRM_MS] (3.2 s) into a visit, whether or not the app sends another event. An
 * event from the app after the window closes it sooner (the check then acts at once). If both timed
 * looks find nothing (a dialog in front, say) and the app sends no event, the feed stays until the
 * next event: a missed close, never an extra press.
 * After the window no look waits. Nothing here presses, reads or asks for anything: it only says
 * when to look.
 *
 * FeedService keeps one pending confirming look and one pending closing look for all apps. So
 * `"confirmOnArrival"` must stay on one app's surfaces (YouTube's Shorts, pinned by ScreenRulesTest
 * and tests/release.test.ts) until those two looks are kept per app.
 *
 * Pure: the clock is injected (as in CheckThrottle), and ArrivalGateTest runs the decision itself.
 */
class ArrivalGate(private val now: () -> Long) {
    /** What to do with a feed a check has just seen. */
    enum class FirstLook {
        /** Start (or leave to) the ladder now, as every version before 0.0.5 did. */
        ACT,

        /** Look again [CONFIRM_MS] later before anything is pressed. */
        CONFIRM,
    }

    private val lastEvent = HashMap<String, Long>()
    private val visitStart = HashMap<String, Long>()

    /** An event from [pkg] passed the service's filter. Call it before [firstLook] for that event. */
    fun onEvent(pkg: String) {
        val t = now()
        val last = lastEvent[pkg]
        if (last == null || t - last > QUIET_MS) visitStart[pkg] = t
        lastEvent[pkg] = t
    }

    /** True while [pkg] is in the first [ARRIVAL_MS] of a visit, or no visit is known yet. */
    fun inWindow(pkg: String): Boolean {
        val start = visitStart[pkg] ?: return true
        return now() - start < ARRIVAL_MS
    }

    /** The milliseconds left in [pkg]'s window, at least 0; 0 when no visit is known. */
    fun msLeft(pkg: String): Long {
        val start = visitStart[pkg] ?: return 0
        return maxOf(0L, start + ARRIVAL_MS - now())
    }

    /**
     * The decision for a feed a check has just seen in [pkg]. [confirmOnArrival]: the surface's rule;
     * [ladderRunning]: a run is under way for that app (the ladder then ignores the sighting, as before).
     */
    fun firstLook(confirmOnArrival: Boolean, ladderRunning: Boolean, pkg: String): FirstLook =
        if (confirmOnArrival && !ladderRunning && inWindow(pkg)) FirstLook.CONFIRM else FirstLook.ACT

    /** When the closing look runs, counted from now: just after the window ends. */
    fun closingLookInMs(pkg: String): Long = msLeft(pkg) + CLOSING_MARGIN_MS

    /**
     * The decision after a confirming look in [pkg]: the delay of the closing look, or null for none.
     * None when the look [found] the feed (the ladder has it now), and none when the window is over
     * or no visit is known (a later event's check acts at once).
     */
    fun afterConfirm(found: Boolean, pkg: String): Long? =
        if (!found && msLeft(pkg) > 0) closingLookInMs(pkg) else null

    /** Forgets every app: the next event from any app starts a visit. */
    fun clear() {
        lastEvent.clear()
        visitStart.clear()
    }

    companion object {
        /** No event from the app for this long, then an event: a new visit. */
        const val QUIET_MS = 30_000L

        /** How long a visit's start lasts: sightings in it are confirmed first. */
        const val ARRIVAL_MS = 2_000L

        /**
         * The wait before the confirming look. Must stay below [ARRIVAL_MS], so an early sighting's
         * confirming look comes inside the window and its closing look after it. Never shorten it to
         * meet a close time: only the transient measured in the phone pass sets it. 1,200 ms: on the 2026-11-01 video, YouTube's loading screen lasted about 1.0 s from
         * the moment StopScroll pressed Back to the first frame of Home, plus 200 ms. The phone pass
         * (DESIGN-005 section 8, arm A0) measures the transient and sets this value.
         */
        const val CONFIRM_MS = 1_200L

        /** The closing look runs this long after the window has ended, so the window is surely over. */
        const val CLOSING_MARGIN_MS = 50L
    }
}
