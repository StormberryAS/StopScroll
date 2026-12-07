# Changelog

StopScroll for Android, newest first. The release text of each version, which GitHub Releases and Zapstore show, is in `fastlane/metadata/android/en-US/changelogs/<versionCode>.txt`.

## 0.0.5 (versionCode 5)

StopScroll 0.0.5 brings fixes only and adds nothing new. It watches the same four apps, now listed as YouTube, YouTube Music, Instagram and X.

- YouTube, at start-up: on 1 November 2026, YouTube opened from the launcher showed StopScroll's message on its loading screen with no Shorts in view; on 31 October 2026 one close was counted in the same way when YouTube opened from the launcher, with no record of the screen. Now, at the start of a visit to YouTube (its first screen change after 30 seconds with none, or after the screen was off: it has just come back to the front, or nothing on its screen has moved), StopScroll waits 1.2 seconds after it first sees Shorts in the visit's first 2 seconds and looks again before it presses anything. A screen that YouTube shows only for a moment while it opens is left alone; a Shorts screen that stays is closed as before, with the same message and count. If that second look comes within the first 2 seconds and finds nothing, StopScroll looks once more just after them. So a real Shorts screen is closed at the latest about 3.2 seconds into the visit, even if YouTube sends no further change. The cause is not proven; this is a guard. The rule says this with `"confirmOnArrival": true` on YouTube's Shorts surface; YouTube Music, Instagram and X do not wait.
- YouTube Music, the message: the 2-second message now sits 84 dp higher in YouTube Music, above the mini player, so the song title and the artist stay readable. The rule says this with `"noticeLiftDp": 84`. In YouTube, Instagram and X the message stays where it was.
- YouTube Music, the texts: on YouTube Music 9.47, checked on 7 December 2026, there was no Samples tab and the Samples link opened Home; Samples opened from the Samples button on album and artist pages, and StopScroll closes it there as before. The rules for the Samples tab and the link stay, for the versions that still have them, and the texts no longer say that every version has them. The texts also no longer promise that you always stay in YouTube Music: if you opened Samples from a link, Back can take you to the app the link came from.
- The rules file is schema 4 (the two new keys above, both optional and read strictly), and it records the phone check of 7 December 2026 (YouTube 21.47, YouTube Music 9.47, Instagram 457, X 12.49).
- The disclosure lists the apps and their feeds in the new order, and its YouTube Music sentence now says "on a Samples tab, in the versions that have one". What StopScroll reads, presses and keeps is unchanged, so the disclosure's version stays 2: an agreement you gave before still counts, and after the update from 0.0.4 there is nothing new to agree to. After the update from 0.0.3, YouTube Music waits until you agree, as in 0.0.4; from 0.0.2, YouTube Music and X wait; an agreement from 0.0.1 still does not count.
- The store description, the screenshots and this release's note are the same on Zapstore and Google Play.
- Google Play edition: versionName 0.0.5, versionCode 1005.

## 0.0.4 (versionCode 4)

StopScroll now closes YouTube Music's Samples too, the feed of short video clips of songs, and leaves the rest of YouTube Music working: Home, Explore, the library, search, albums, artists, playlists, songs, music videos and the player.

- YouTube Music joins the list as a normal row: Off or Always block. Facebook and Snapchat stay coming soon.
- Closed: Samples on the Samples tab, from the Samples button on an album or artist page, and from a link. The full player stays open, also when you open it from a Sample.
- How: Samples uses the same kind of player as YouTube Shorts (its view IDs start with `reel_`), so the rule looks for three of those view IDs (`reel_recycler`, `reel_watch_player` or `reel_player_page_container`, at least 60% of the screen high), and the full player (`player_page`, at least 90% high) always wins.
- Leaving Samples: on the Samples tab, Back closes YouTube Music and leaves your music paused. So in YouTube Music StopScroll presses the app's Home tab first, and YouTube Music carries on with the music you were playing. When the Home tab is already selected (Samples opened from an album or artist page you reached from Home), it presses Back first, which takes you back to that page. Back, the tab again and Home follow only if needed, with the same loop guard. A surface in the rules can now say `"leave": "otherTabFirst"`, and a tab can be `"child": "first"` (the first tab, and none while it is the selected one), so the rules file is schema 3. YouTube, Instagram and X leave as before.
- After the update from 0.0.3, YouTube, Instagram and X keep working as you set them, and YouTube Music waits until you open StopScroll and agree; until then StopScroll's code receives nothing from YouTube Music. From 0.0.2, X and YouTube Music wait. An agreement from 0.0.1 still does not count.
- The service's app list, the package query list, the rules and the release workflow's pinned list cover exactly YouTube, Instagram, X and YouTube Music.
- 41 sanitised YouTube Music captures (YouTube Music 9.43.51, Android 17) join the others in `tests/fixtures/`, and the Kotlin tests run the rules over every one of them.
- The store description, the screenshots and this release's note are the same on Zapstore and Google Play.
- Google Play edition: versionName 0.0.4, versionCode 1004. 1003 is never uploaded: the next Play upload is 1004.

## 0.0.3 (versionCode 3)

StopScroll now closes X's full-screen video viewer too, the endless video feed X opens when you tap a video, and leaves the rest of X working: the timeline, posts, search, notifications, messages and profiles.

- X moves from "Coming soon" to a normal row: Off or Always block. Facebook, Snapchat and LinkedIn stay coming soon.
- Closed: the viewer opened from the timeline, a post, search or a profile's Videos tab. Videos still play in the timeline, in posts and in search, and a video in a post with several photos or videos opens in X's gallery, which stays open.
- How: X names its screens with Jetpack Compose test tags. A new rule selector, `tag`, matches such a name, found by a short walk down the screen's tree (no prefetching, at most 14 levels and 64 nodes, stopping at the first level that holds a tag). It reads the same facts as the view-ID lookups and no text. The rules file is schema 2.
- Leaving X's viewer: Back, twice if needed, then Home, with the same loop guard.
- An agreement now counts per app. After the update from 0.0.2, YouTube and Instagram keep working as you set them, and X waits until you open StopScroll and agree; until then StopScroll's code receives nothing from X. An agreement from 0.0.1 still does not count.
- The short message after a close now sits higher, so it no longer covers the apps' tab bar icons.
- The service's app list, the package query list, the rules and the release workflow's pinned list cover exactly YouTube, Instagram and X.
- 22 sanitised X captures (X 12.38.1, Android 17) join the YouTube and Instagram ones in `tests/fixtures/`, and the Kotlin tests run the rules over every one of them.
- The store description, the screenshots and this release's note are the same on Zapstore and Google Play.
- Google Play edition: versionName 0.0.3, versionCode 1003. 1002 was built but never uploaded.

## 0.0.2 (versionCode 2)

StopScroll now closes Instagram Reels too, and leaves the rest of Instagram working: Stories, the home feed, messages, profiles, Explore and search.

- Instagram moves from "Coming soon" to a normal row: Off or Always block, Always block until you choose. Facebook, Snapchat, LinkedIn and X stay coming soon.
- Closed: the Reels tab, and a Reel opened from the home feed, from Explore, from a profile's Reels tab or from a message (a Reel someone sends you is closed too; a switch to allow it may come later). A photo or carousel post opened from Explore stays open, although Instagram shows it in the same viewer.
- Stories are never matched: in Instagram's own code "reel" means a Story, so the rule names no `reel_` view, and the Stories viewer and the chat screens are exclusions that always win. Leaving the feed: Back, twice if needed, then Instagram's home feed tab (where the tab bar shows; elsewhere Home), then Home, with the same loop guard as YouTube.
- The disclosure names YouTube and Instagram (disclosure version 2), so after the update StopScroll does nothing until you open it and agree again. The Accessibility description, the privacy page, the disclaimer and the report email (which now lists the installed Instagram version too) say the same.
- The service's app list, the package query list and the rules cover exactly YouTube and Instagram; the release workflow refuses an APK that watches anything else.
- 18 sanitised Instagram captures (Instagram 453, Android 17) join the 8 YouTube ones in `tests/fixtures/`, and the Kotlin tests run the rules over every one of them.
- Google Play edition: versionName 0.0.2, versionCode 1002.

## 0.0.1 (versionCode 1)

First release. StopScroll closes YouTube's Shorts player as soon as it opens, from the Shorts tab, Home, search or a channel, and leaves the rest of YouTube working: search, subscriptions and normal videos.

- Per app: Off or Always block. Instagram, Facebook, Snapchat, LinkedIn and X are listed as coming soon; StopScroll does not watch them yet (they are not in the service's app list).
- The disclosure comes before Android's Accessibility settings, and a service turned on without agreement does nothing.
- Leaving the feed: Back, twice if needed, then one tab in the app, then Home; a loop guard pauses for 30 seconds after two failed attempts within 10 seconds.
- No permission at all, no internet, no ads, no account; settings and a few counts stay on the phone, left out of backups.
- A Google Play edition is built from the same source with `-PplayBuild=true`, as the package `no.stormberry.stopscroll.play` (versionName 0.0.1, versionCode 1001), with the same features.
