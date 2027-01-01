# Changelog

What changed in each ArrCtrl release. Every release on the [Releases page](https://github.com/VoidedKN0X/ArrCtrl/releases) also lists the exact changes in that build.

To publish a new version: bump `versionCode` and `versionName` in `app/build.gradle.kts`, add a section here, and push to `main`. Pushes without a version bump only build; they don't make a release.

## v1.20.11 (2027-01-01)

Checked before this release was published, with made-up servers on a computer, with builds shrunk like the released one, and without a crash of ArrCtrl. **On a Samsung Galaxy S9:** updated from 1.20.10 with the app lock on, where a wrong PIN was refused and the right one opened the app. **On an Android emulator:** the list of torrents, and a magnet link without its data yet with its trackers. Not tried: a magnet link in a real qBittorrent, and a real fingerprint.

### Fixed
- **Numbers that qBittorrent doesn't know yet are left out.** It writes -1 for them, and ArrCtrl showed that as a number: "-1 B free" when qBittorrent can't read the disk, and "0 / -1 × 0 B" pieces and a size of 0 B for a magnet link whose data isn't there yet.
- A tracker that hasn't answered no longer shows 0 seeds, leeches and peers. What it hasn't said is a dash.

## v1.20.10 (2027-01-01)

Checked before this release was published, with qBittorrent's and Prowlarr's own programs (qBittorrent 4.6.7, 5.1.4 and 5.3.2) and with made-up servers on a computer, with builds shrunk like the released one, and without a crash of ArrCtrl. **On an Android emulator,** each time compared with what qBittorrent or Prowlarr had afterwards: a torrent's share limits saved without a change and with another seeding time, where its own action, its own rule and its ratio stayed; a folder that qBittorrent can't make; a torrent it already has, added again; an indexer turned on that Prowlarr refuses; and the window for the speed limits, in six text sizes on its side and in three upright: opened, a field tapped, scrolled to its last line and closed with Back. **On a Samsung Galaxy S9:** updated from 1.20.9 with the app lock on, where a wrong PIN was refused and the right one opened the app. Not tried: servers that someone really uses, and a real fingerprint.

### Fixed
- **Changing a torrent's share limits no longer resets what should happen when a limit is reached.** In qBittorrent 5.2 and newer a torrent can have its own action, such as being removed, and from 5.3 its own rule whether one or all of its limits must be reached. ArrCtrl set both back to the default without showing it. Please look at torrents whose limits you changed in ArrCtrl. A ratio you don't touch also keeps all of its decimals.
- **When a server refuses a change, ArrCtrl says why, in the server's own words,** for example when Prowlarr can't reach an indexer you turn on. Before, it only gave a number such as HTTP 400.
- When you add a torrent that qBittorrent already has, ArrCtrl says so. It spoke of something that isn't a torrent, or of the queue.
- "Queueing is turned off in qBittorrent" only shows when you move a torrent in the queue.
- In the light theme, a switch that is on is easier to see: it has a darker colour.
- **A panel that fills almost the whole screen reacts to taps.** In two of the Ctrl apps, such a panel took no tap and didn't close with Back, with the phone on its side or with large text. ArrCtrl has the same kind of panel; a narrow strip above it stays free now.

## v1.20.9 (2026-12-31)

Checked before this release was published, with made-up servers on a computer, with builds shrunk like the released one that could reach nothing else, and without a crash of ArrCtrl. **On a Samsung Galaxy S9:** updated from 1.20.8 with the app lock on, where the PIN and the server were kept; a film's page, also after a new start; Activity and Calendar; the app lock turned off and on again, with a restart after each. **On an Android emulator:** a word typed in the search under "Movies" and under "Series" with the phone on its side, in English and in German with the largest text: it stayed in sight, and it was still there under the title when the keyboard closed; a tag ticked by its word and saved, which the made-up Radarr received; "Hearing impaired" and "Forced" ticked by their words, where one turns the other off, and the search the made-up Bazarr received. In 1.20.8 the typed word was behind the keyboard. **Not tried:** real servers, and a real finger.

### Fixed
- **With the phone on its side, what you type in the search field under "Movies" and "Series" stays in sight.** It stood behind the keyboard. The title makes room for it while the keyboard is open.
- In the question for tags and in the one for a subtitle's language, a tap on the words ticks the box too.

## v1.20.8 (2026-12-31)

Checked before this release was published, with made-up servers on a computer, with builds shrunk like the released one that could reach nothing else, and without a crash of ArrCtrl. **On a Samsung Galaxy S9:** updated from 1.20.7 with the app lock on, where the PIN and the server were kept; a film's page, also after a new start; Activity and Calendar; the app lock turned off and on again, with a restart after each. **On an Android emulator:** the list of episodes for a manual import on its side, in English and in German with the largest text: the button was reached and used, and the file then had both episodes (in 1.20.7 it could not be reached); a priority that qBittorrent refused: ArrCtrl said so; the names and values of a torrent's details, in English and in German with the largest text; the tags of a torrent, typed with the keyboard open with normal and with the largest text, on its side and upright, also when the phone was turned: the text stayed in sight, was kept, and "Save" sent it; the question about a damaged list of servers, upright and on its side, with normal and with the largest text; the lowest field of the speed limits, upright and on its side. Also there, changed, saved and read again after a new start: a server's name and address, the settings, a film's monitoring, quality, availability and tags, the speed limits; and a torrent and a film, with a tag, were added. **Not tried:** real servers, a real finger, and choosing a .torrent file.

### Fixed
- **With the phone on its side, episodes picked for a manual import can be used.** The list pushed the button below it off the screen.
- **When qBittorrent refuses another priority for a file, ArrCtrl says so.** Before, the old one stayed and nothing was said.
- With large text, the names of a torrent's details no longer break in the middle of a word. The value stands under the name then.
- **While you type in a question, the field stays in sight and the buttons come right after it.** Before, they were behind the keyboard, with large text and with the phone on its side.
- The question about a damaged list of servers looks like the other questions, and with large text or on its side it scrolls as a whole.
- In the panel for the speed limits, the field you type in stays above the keyboard.

## v1.20.7 (2026-12-30)

Checked before this release was published, with made-up servers on a computer and without a crash of ArrCtrl. **On a Samsung Galaxy S9,** with a test copy shrunk like the released one that can only reach the made-up Radarr: updated from 1.20.6 with the app lock on, where the PIN and the server were kept; a film's page, Activity and Calendar; the app lock turned off and on again. **On an Android emulator,** with a copy that measures the pages: both rows named below to their last word at the largest text, in German upright and on its side and in French upright. **Not tried:** the button that opens ntfy's page, and a real certificate.

### Fixed
- With large text, the row under Notifications that says that ntfy isn't installed can be read. Its button took the room, so that the words stood three letters to a line and the explanation was cut off. The button now stands under the words. The same for "Forget" at a server's trusted certificate.

## v1.20.6 (2026-12-30)

Checked before this release was published, with made-up servers on a computer and without a crash of ArrCtrl. On a Samsung Galaxy S9, with test copies shrunk like the released one that can only reach the made-up Radarr: updated from 1.20.5 with the app lock on, the PIN and the server were kept; a film's page, also after a new start; the lock was turned off and on again, each with a restart; a film, Activity and Calendar at the largest text upright, and on its side at the largest and at the normal text. On an Android emulator, with such copies: the made-up Radarr was added and a film opened, also after a new start. On an Android emulator, with copies that measure every page and eight made-up servers: German and French at the largest text upright, German on its side at the largest and at the normal text, with questions, menus and the sheets of the queue and of Bazarr open. **Not tried:** real servers, a real finger, and the page of a single torrent.

### Fixed
- A film's subtitles no longer show an error when the page loads again before the first load is done. Found by reading the code.
- **With large text or the phone on its side, menus and lists at the bottom of the screen scroll to their last row.**
- In the calendar, with the phone on its side, the filters scroll with the list. They stood above it and left only a strip of the calendar. On the autobrr page, the four numbers do the same.
- With large text, titles, names, settings and buttons get more lines instead of ending in dots.
- In a quality profile, with large text, the names of the two scores no longer lie over the lines above them. In Activity, the state and the time left stand below the quality and can be read to their end.
- With the phone on its side, or with large text, a question uses more of the screen and scrolls as a whole, so that a long one can be read to its end. Buttons that don't fit beside each other stand under each other.
- The bars at the top and bottom of the screen keep readable icons while a list or menu is open.

## v1.20.5 (2026-12-27)

Checked before this release was published, with made-up servers on a computer and test builds of this version.

On a Samsung Galaxy S9: the update from 1.20.4 with the app lock on, where the PIN and the servers were kept, also after a restart; a wrong PIN, the PIN page on its side, Cancel and Back while the lock is saved, and the lock off and on again. A refused API key and a refused qBittorrent password while ArrCtrl was closed: one sign-in and one notification each, then three more checks without a request; Retry asked once; with the right key the checks went on and the notification was gone; a proxy's sign-in page in between stopped nothing. The message about a refused key on Series, Calendar, Bazarr and Prowlarr, and Bazarr's history switched while the first list was loading. Changes on a connection the server had already ended: each arrived once. The words under the round buttons of a film, a series and an artist. The backup: written whole; with ArrCtrl ended behind the file page there was a message and no file; an earlier file stayed as it was. A server of a kind this version doesn't know: it stays saved, and the backup said that one is missing. Both pages that stay where you were after Android ended ArrCtrl. The settings in large text, in English and German.

On an Android emulator: background checks without internet, and none behind a Wi-Fi's sign-in page, where "Check now" said so; the notes about earlier messages, encrypted at the start; and the dot on the You button.

Not tried: real servers, a real fingerprint, and a phone whose storage is really full.

### Fixed
- **Background checks also run while the internet is down.** They waited for a network that reaches the internet, so your servers at home weren't checked just then. The other side of it: on a Wi-Fi without internet, a server you reach through the internet can now be reported as not reachable. On a Wi-Fi with a sign-in page, such as in a hotel, no check runs until you have signed in there, and "Check now" says so.
- **A change no longer gets lost on a connection the server has already ended.** Many servers end an unused connection after a few seconds. In 1.20.4, a change right after that could fail, also several times in a row, although the server could be reached and never got it. Now every change gets a new connection. It still goes out only once.
- **Notes about what ArrCtrl already told you are encrypted at the start of the app.** An earlier version kept them readable on the phone, and with notifications off they stayed that way.
- **The backup says when it isn't complete.** Servers of a kind this version doesn't know can't be in the file, and ArrCtrl now says how many are missing. A backup that can't be made leaves no empty file, and never deletes one that was there before with something in it.
- **"Backups, updates and logs" and "Profiles and custom formats" stay where you were** after Android ended the app in the background.
- On a film, series or artist page, the words under the round buttons react to a tap too, not only the circles.
- The message for a change that got no answer fits on the screen: it isn't known whether it was done, so check on the server first.
- **A key or password the server refused isn't sent again by itself.** ArrCtrl's pages and background checks kept sending it, and qBittorrent, for example, bans your phone after a few wrong tries. Now ArrCtrl stops, says why, and offers "Sign in again" and "Retry". Retry or pulling a page down asks once more, and so does opening the app. When a background check finds it, one notification says that the checks have stopped. A sign-in page of a proxy or VPN in between doesn't count as the server's answer, so after that everything goes on by itself.
- **Turning on fingerprint unlock asks for your app PIN first.** Before, somebody who got hold of the unlocked phone and could add a fingerprint to it could keep a way into ArrCtrl.
- **A key or password can't stay locked when you turn the app lock off.** They were read twice; if the phone's secure storage failed just at the second reading, one could stay encrypted with the lock that was going. So did those of servers of a kind this version doesn't know. Found by reading the code, not seen on a phone.
- A setting that can't be saved, for example on a full phone, says so. The switch only jumped back.
- On the PIN page, the keys no longer lose their background after a wrong PIN, and a long message that goes away doesn't move them. While a PIN is being saved the page says so, and Cancel and Back wait for it.
- A long name of a setting isn't cut off after two lines any more with large text.
- The dot on the You button comes back after you opened ArrCtrl without a connection. It stayed away until you opened the Servers page.
- The card that says a server can't be reached or refused the key could come in above the part of a list you see, for example on the Calendar. Now it shows when you are at the top of the list.
- A page that shows only such a card can be pulled down too.
- Bazarr: switching between movies and episodes while the first list is still loading no longer shows an error for a moment. Found by reading the code.
- When Android ends ArrCtrl behind its file page, the backup's password is gone. ArrCtrl now says so, and leaves no empty file.

## v1.20.4 (2026-12-25)

Checked before this release was published, on a Samsung Galaxy S9 with made-up Sonarr and qBittorrent servers: updating from 1.20.3 with a PIN, a wrong PIN, and the lock off and on again with a restart after each; the settings file damaged, and "Try again"; the list of servers damaged; the speed switch, a queue move, a search and a refresh whose answers never came: each went out once. **Only read in the code or covered by tests on a computer, not tried on a phone:** a damaged app lock file, a lock that can't be turned off because nothing can be saved, a full phone, the web page and the redirect instead of an answer, and the check behind the backup button (with a damaged list that button can't be reached). **Not tried at all:** real servers, a real fingerprint and a real screen lock.

### Fixed
- **A change is sent once.** When a server had taken a request and the connection broke before its answer, ArrCtrl's network library sent the request again by itself, so a search, a grab or another command could be started several times. Now every change goes out once.
- **No answer is no longer shown as "Can't reach the server".** When a change went out and no answer came, ArrCtrl says that it isn't known whether it was done, and to look on the server first.
- **A web page is no longer taken for "done".** When a proxy in front of a server answered a change with its sign-in page, ArrCtrl showed it as done, and a deleted item left the list. Now it says that a web page came back.
- **A change that the server sends on to another address is no longer taken for done.** After some redirects only the new address was read, and its "ok" counted for the change. Now ArrCtrl says that it wasn't carried out.
- **Alternative speed limits and queue moves in qBittorrent.** A second "switch" undoes the first, and a second "up" moves a torrent too far. After a lost answer ArrCtrl now reads the state or the place in the queue instead. The switch also looks at the state just before it changes it.
- **A damaged file can no longer turn the app lock off.** Android reads such a file as empty, and ArrCtrl then took it for "no PIN was ever set". The lock now has a second copy. If neither can be read, ArrCtrl stays locked and offers the reset with the phone's own screen lock.
- **Turning the app lock off only counts once that's saved.** If it can't be saved, for example on a full phone, the lock stays on with the same PIN and says so. Before, its keys could be gone while the lock was still there, and no PIN would have opened it.
- **Settings and servers that can't be read are no longer taken for the standard ones.** They are in one file. ArrCtrl says that it can't be read, keeps it, and lets you try again or start over. Until then "Hide in screenshots" and "Hide in recent apps" count as on, and notifications and background checks pause.
- A setting that can't be saved, for example because the phone is full, no longer closes the app.
- When saving a file fails, the last one that was saved stays.

## v1.20.3 (2026-12-24)

Checked before this release was published, on a Samsung Galaxy S9 with a made-up Radarr. A build like the released one, updated from 1.20.2 with the app lock on: the PIN, the server and its API key were kept, also after a restart; wrong tries were counted; the PIN could be changed. A test build with made-up failures of the secure keys and a made-up fingerprint: with every old key failing, the lock screen said the PIN isn't wrong, the fingerprint opened it and a new PIN was chosen; ten servers stayed listed, asked for their API key and got no calls without it, and worked again once the keys did. With the fingerprint failing too, nothing was deleted, and the reset kept the server, which worked after its key was typed again. This repair, as released in MemoCtrl 0.16.1, brought one phone with this fault back in. Not tried with ArrCtrl: a phone that really lost its key, a real fingerprint, the reset with a real screen lock, qBittorrent, and the new pages in Dutch, German and French.

### Fixed
- **A saved API key or password is never lost because the phone's secure storage failed for a moment.** ArrCtrl wrote back what it couldn't read as empty, at every start and unlock. Now the saved text stays exactly as it is until you type a new key or password for that server.
- **A server whose saved login can't be opened stays in the list and says so.** Nothing is sent to it until its login opens again or you enter it again. Before, it looked like a refused API key, and a qBittorrent server got sign-ins with an empty password.
- You can rename such a server without entering its key again. If you change its address to another host, ArrCtrl asks for the key or password, and the old one never goes there.
- **A damaged list of servers no longer looks like an empty one.** ArrCtrl says that the list can't be read and keeps it as it is; you choose whether to start a new one.
- **"Wrong PIN" for the right PIN after a phone update.** The PIN is checked with a key in the phone's secure hardware, and after a system update some phones can't use that key any more. ArrCtrl now asks the hardware itself. If the key is lost, the lock screen says so, your fingerprint opens it, and you choose a PIN again. Without a fingerprint, the phone's screen lock lets you reset the lock and keep your servers and settings. If the secure storage only didn't answer, it says that instead of counting a wrong try.
- After a fingerprint was added on the phone, fingerprint unlock turns itself off once the PIN has opened the app, instead of saying so at every lock. Turn it on again in Settings.
- With the phone on its side, the PIN digits are next to the dots instead of below the edge of the screen.

### Security
- New keys for the PIN, API keys and passwords are no longer made in the separate security chip but in the phone's ordinary secure hardware, and a key that still works moves over by itself. This gives up some protection against someone who takes the phone apart, for keys that survive a phone update.
- What the notification checks remember (names of downloads, for example) is no longer saved unencrypted when its key is lost. It gets a new key and starts afresh.
- The PIN's key is only replaced after the new copy was read back and opened, and nothing is deleted before that.

## v1.20.2 (2026-12-23)

Checked on a phone before this release was published: a test build of this version with a made-up Radarr and qBittorrent, not real ones. After the update from 1.20.1 with an app lock, the movies from Radarr were still there. "Forgot PIN?", with the app stopped right after confirming, left none of the app's files behind. Not tried on a phone: confirming the reset with the phone's screen lock, and giving up a real push address at ntfy.

### Changed
- **"Forgot PIN?" erases everything ArrCtrl keeps on the phone:** every server with its API key or password, saved pictures, what the notifications remembered, the push address and settings. Until now the push address and settings stayed behind. The page lists what goes and asks twice. The reset is written down first, and one that was cut off is finished at the next start. With push on, the push address is also given up at ntfy.

## v1.20.1 (2026-12-22)

### Fixed
- **The first filter in the Calendar reads "All"** instead of "Both": with Lidarr there are three kinds.

## v1.20.0 (2026-12-22)

Checked on a phone with a debug build before this release was published: updating from 1.19 keeps the servers, all tabs and the Prowlarr, Bazarr, Cleanuparr and torrent pages open without a crash, in four languages, light and dark, with large text and in landscape. The servers in this check were made-up ones.

### Added
- **Tap the tab you're on to go back to the top** of Movies, Series, Calendar, Activity (the list of the part you're on) or More. The side rail in landscape does the same.

### Changed
- **A new server on plain HTTP outside your own network is refused.** ArrCtrl connects without encryption only to an address on your own network or tailnet (home, VPN), so an API key or password never crosses the internet unencrypted. A server you saved earlier with such an address keeps working and keeps its warning. The same goes for servers brought in with **Import**: such an entry is left out and named. A name under your tailnet (`….ts.net`) counts as your own network, and the line under the address field now says the same as Test and Save do.
- **The blur behind the tab bar** is the app's own code now, drawn only when what's behind it changes, instead of a library's. It looks the same.
- **The glowing ring on Activity** no longer needs a blur in every frame, and stays round in landscape.

### Fixed
- **Turning the phone no longer resets the page you're on.** On phones wide enough for the side rail in landscape, turning the phone went back to Movies and lost the open page, the scroll position and anything typed.
- **Landscape:** the labels in the side rail keep a margin and never run into the edge.
- **Status labels on posters and times in the Calendar** get smaller before they are cut short: "Heruntergeladen" or "Téléchargé" on a narrow poster and "08:54" with large text used to end in "…".
- **Landscape with large text:** the tabs in the side rail scroll when they don't all fit, instead of being squeezed into each other.
- **Button labels on a movie's page, "Warteschlange", "Download-Geschwindigkeit"** and other long words get smaller instead of being cut or broken in the middle.
- **Cleanuparr:** "last ran" and the time after it read as one sentence in every language.

### Security and privacy
- **The keyboard is asked not to learn** from what you type in ArrCtrl (searches, addresses, names).
- **Releases are signed with APK Signature Scheme v3** as well as v2 (same key, so it installs as a normal update), and every build now checks the app's permission list, its libraries against known vulnerabilities, and that the app writes nothing to the system log.

### Documentation
- README: the outdated "ArrCtrl 1.0" note at the top is gone, and the address examples use a neutral example address.

## v1.19.2 (2026-12-16)

Checked on a phone with a debug build against a test Radarr server before this release was published: adding a server, movies, a movie's page, activity, the calendar, system health, Back, the app being closed by Android in the background, large text and display size, landscape, light theme and every language.

### Fixed
- **Large text and display size: the tab bar never squeezes a tab.** With a long tab name selected (Calendar, Kalender, Calendrier) the last tabs used to get narrower; now every tab keeps its full size and the selected tab shows only its icon when its name doesn't fit whole.
- **Switch explanations in Settings are never cut short.** With larger text or a longer translation (for example the app lock's explanation in French) they ended in "…" after three lines; they now show in full.

### Changed
- **Empty and error messages** keep clear of the tab bar and scroll when large text or a short window doesn't fit them.
- **Landscape:** screens keep clear of side navigation buttons and the camera cutout on phones that have them at the side.
- **Another app's autofill** (a password manager) no longer offers to save an API key or a backup password as a login. qBittorrent's username and password can still be saved and filled.

### Documentation
- README: screenshots.

## v1.19.1 (2026-12-15)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed
- **The floating tab bar sits lower.** It is now 12 dp above the navigation bar instead of 28 dp, so it sits closer to the bottom edge and covers less of the screen. Everything that floats above it (buttons and pop-up messages) and the room left at the end of lists move down with it, so the gaps stay the same.

### Documentation
- README: the Ctrl series table now lists DiagCtrl, the new offline phone test and report app. Docs only; the app itself is unchanged.
- README: the Ctrl series table now lists AuthCtrl, the new offline two-factor authenticator (TOTP, HOTP, Steam, Yandex and mOTP codes in an encrypted vault, with Aegis-compatible backups). Docs only; the app itself is unchanged.

## v1.19.0 (2026-12-04)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New
- **A hidden easter egg.** Hold your finger on a tab's title for a moment: "Arr, matey!" and a burst of confetti.

### Changed
- **System fonts only.** The app no longer bundles its own fonts: numbers, IDs and other fixed-width text now use your phone's built-in monospace font, and everything else uses the system font as before. The app is a little smaller too.

## v1.18.0 (2026-12-04)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed
- **New look: Ctrl Tonal.** The background glows are gone. Every screen is built from deep, dark tones in one colour family (soft light ones in light mode), with cards as solid rounded blocks one tone above the background instead of glass.
- **Colours follow your wallpaper.** With "Colour from wallpaper" on (the default), the background, cards, text tones and accent all come from your wallpaper. Turn it off in Settings and the same tones are worked out from the app's own colour instead.
- **Buttons and the selected tab** use the accent: main buttons are filled with it, and the selected tab sits on a soft pill of a deeper accent tone instead of a white (or black) pill.
- **Stronger blur** on the floating tab bar: what scrolls under it is blurred more, and the bar is more see-through. "Reduce transparency" in Settings still makes it solid.
- **Switches** are one solid accent colour when on (no more two-colour gradient).

## v1.17.0 (2026-12-03)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New
- **New look: Ctrl Island.** Cards and settings lists now sit in frosted-glass islands with rounded corners and a thin edge, over a true-black (or light) background with soft glows in two colours. Text inside cards keeps clear of the edges.
- **New app icon.** A drawn download button over a tray on a tile that follows your phone's theme: light in light mode, dark graphite in dark mode. With themed icons turned on, it takes your system colours like the other icons.
- **Reduce transparency** (Settings): turns the glass into solid panels and switches off the blur, if you find it easier to read or want to save a little battery.

### Changed
- **Colours from your wallpaper are now on by default.** The accent and the second glow colour come from your wallpaper (Material You). To keep the app's own indigo, turn off "Colour from wallpaper" in Settings; if you had turned it off before, it stays off.
- **Switches** run from the accent into the second colour when on, the knob is white and springs across, and the phone gives a light tick when you flip one.
- **Tab bar**: the floating tab bar is frosted glass that blurs whatever scrolls under it, and the selected tab is a soft tint of the accent instead of a solid white (or black) pill.

## v1.16.2 (2026-12-03)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **Text and icons are readable again.** The previous version made screen backgrounds see-through to show the glow, and on those screens text and icons without their own colour, such as screen titles, list names and top-bar icons, fell back to black on the dark background. They use the theme's text colour again.
- **No more bright blocks in lists.** Every row drew its glow past its own edges, so the rows stacked their glow on top of each other and the top of a list showed a bright, hard-edged block of colour. Each row now draws only its own part of the glow, so the glow looks the same as on the rest of the screen.
- **Labels above the big number are no longer cut off.** The first and last letters of the small labels at the top of the main card (for example the label on the left and the sort order on the right) were clipped by the card's rounded corners, left over from when the card had a box.

## v1.16.1 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **The status bar is no longer black.** The app asked Android to paint the status bar (and the navigation bar) a solid colour, which your phone draws over the app. Both are now see-through, so the accent glow carries on behind the clock and icons, and the gesture bar sits over the app instead of a black strip.
- **The glow on every screen.** Screens, top bars, tab rows and the lock screen used to paint a plain background over the accent glow, so it only showed on some screens, or only behind the status bar. They now draw the same glow, lined up with the rest of the app, so it looks the same everywhere and nothing shows through when a list scrolls under a top bar.
- **A softer status bar over pictures.** The layer behind the clock is now slightly see-through (92%), so over a backdrop or artwork it reads as a soft shade rather than a solid band, while text that scrolls under it stays hidden.

## v1.16.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **The Pulse ring on the main screen.** The Activity tab's download speed now sits inside a glowing ring, lit while something downloads, with the upload speed and free space under it. Tap it for the speed limits, as before.
- **The status bar follows the theme.** The strip behind the clock and icons now shows the app's soft accent glow over its background instead of plain black (or white), and lists scroll softly under it instead of stopping at a hard edge.

## v1.15.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **Your phone's own font.** All text now uses your phone's system font (Roboto, or the font your phone maker uses) instead of the bundled Instrument Sans, so the app matches the rest of your phone. Numbers and code keep JetBrains Mono. The app is a little smaller because it no longer carries its own font.
- **A floating tab bar.** The tab bar at the bottom is now a rounded pill only as wide as its tabs, centred, slightly see-through with a soft shadow and no outline. The selected tab is a round white pill (black in light mode) with its name; the others show just their icon.
- **A smaller tab title.** Each tab's title is now 24-point semibold instead of the big bold heading, and sits right under "ArrCtrl", so lists start higher on the screen.
- **Icons in small tiles.** Icons in lists and settings sit in small rounded grey tiles, and grey icons are drawn in the text colour so they're easier to see.

## v1.14.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **Colour from wallpaper.** A new switch in Settings → Appearance lets ArrCtrl use your wallpaper's colour (Material You) as its accent instead of its own, for the glow, switches, highlights and anything else in the accent colour. It's off by default; black, white and the rest of the look stay the same.

### Changed

- **No more boxes.** Lists, settings groups, cards and stat tiles no longer sit in grey boxes: everything is straight on the background, separated by spacing and thin lines, like AdCtrl.
- **The big card at the top is no longer a coloured box.** Its big number and text now sit straight on the background in white (black in light mode), with the accent kept for highlights.
- **A simpler header.** The top of each tab shows "ArrCtrl" small and grey instead of the capitalised wordmark.
- **Main buttons are white pills** (black in light mode), like in the other Ctrl apps.

## v1.13.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **A new look: Pulse.** ArrCtrl gets the calmer, more modern design that AdCtrl got first, replacing the violet "Signal" look. Dark mode is now pure black with deeper, borderless cards; light mode is a soft cool white. Dark or light still follows your phone.
- **A colour of its own.** ArrCtrl's accent is now indigo instead of violet, so each Ctrl app is easy to tell apart while they all share the same look.
- **A soft glow.** A faint indigo glow sits behind the top of the screen.
- **The selected tab is a white pill** (black in light mode) in the tab bar, instead of a violet one.
- **Selected chips are white pills** (black in light mode) instead of violet.
- **Rounder controls.** Switches, chips, small buttons and the profile picture are now fully round.
- **A new font.** Text uses Instrument Sans instead of Space Grotesk, and small labels use it too instead of a monospaced font, so the app reads more calmly. Section names are no longer in capitals.
- **Cards no longer have outlines**; they stand out from the background by their colour alone.

## v1.12.2 (2026-11-22)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

Built and checked by CI only: nothing here has been run on a phone yet.

### Fixed

- **"Hide in screenshots" and "Hide in recent apps" hold from the first moment.** Right after opening ArrCtrl, for the instant before your settings were read, the window could be screenshotted and the Recents card could show the app even with these switches on. Both now stay on until the settings are known, then follow your choice as before.

### Changed

- **Download times are formatted a bit faster.** The short-unit formatter for the time left on torrents and queue items (like "2h 5m") is now made once per language instead of for every row on every 2-second refresh. What you see is the same.

### Security

- **Your API key no longer appears in web addresses.** The live queue connection (the "live" badge on the Activity tab) put the Radarr, Sonarr or Lidarr API key in the address of the connection as well as in the request header. Reverse proxies such as Nginx Proxy Manager and the servers' own access logs keep full addresses, so the key ended up in those logs every time you opened the Activity tab and on every reconnect. The key is now only sent in the X-Api-Key header, which these logs don't record. Please check once that the Activity tab still shows "live" with your Radarr and Sonarr; if a server refused it, the queue falls back to refreshing every 5 seconds as before.
- **"Forgot PIN?" now asks for your phone's screen lock.** Before, anyone holding your unlocked phone could tap "Forgot PIN?" on ArrCtrl's lock screen and remove the servers and the app lock without knowing the PIN. Now the reset first asks for your phone's own PIN, pattern, password or fingerprint. If you cancel or it fails, nothing is reset. If your phone has no screen lock at all, the reset works as before, after the same confirmation. The "Forgot your PIN?" dialog says so, in all four languages.

## v1.12.1 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **Download times use your language's short units.** Time left for downloads and torrents, and a torrent's active and seeding time, were always written with English letters (like "1d 4h" or "2h 05m"). They now use the phone's own short units, so French shows "1j 4h", German its own abbreviations. In English the minutes and seconds are no longer padded with a zero ("2h 5m").
- **Missing labels in Dutch, French and German.** The torrent tabs (Info, Trackers, Peers), the Tags field and headings, "Audio" and "Album" had no entry in the translations; in Dutch also "Video", "Albums", the "TBA" date of an episode (now "Nog niet bekend") and the push test message. Most read the same as in English; French now says "Infos" and German "Tracker".

## v1.12.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **ArrCtrl in French and German, following the phone's language.** The whole app is now also translated into French (polite "vous" form) and German (informal "du" form), so it covers English, Dutch, French and German. Android picks the language from your phone's settings and falls back to English for any other language, and Android 13 and later now also offer French and German under Settings › Apps › ArrCtrl › Language. Service names (Radarr, Sonarr, Lidarr, Prowlarr, Bazarr, qBittorrent, autobrr, Cleanuparr, ntfy), short technical labels (ratings such as IMDb and TVDB, percentages, speed arrows, Info/Trackers/Peers tabs, Tags) and the menu paths inside each service's own web page stay as they are, the same as in Dutch, and so do texts that come from your servers.

## v1.11.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **Encrypted backup of ArrCtrl's configuration.** **Settings > Backup** has **Back up configuration** and **Restore from a backup**. A backup is one small file, encrypted with a password you choose (at least 8 characters; AES-256-GCM with a key made from the password by PBKDF2). It holds ArrCtrl's own configuration: theme and colours, the layout and sort order of Movies and Series, the calendar view, the disk space warning, and your list of servers with their service, name, address and (for a qBittorrent sign-in) user name. **It never holds API keys, passwords, trusted certificate fingerprints, the app lock or its PIN, the privacy switches or the notification and ntfy settings**, so the file can't sign in anywhere even if someone has the password. Restoring asks for the password (a wrong one or a damaged file is refused, never half-read), then shows when and with which version the backup was made, what it replaces and which servers aren't on this phone yet, and asks before changing anything. It replaces only those settings; servers already here keep their keys and stay untouched. **No server is added by the restore itself**: the ones that are missing appear under **Servers from your backup**, and each opens the normal Add server screen with its name, address and user name filled in, where you enter the key and the usual checks (unencrypted address, self-signed certificate by fingerprint) apply. That list lasts until ArrCtrl closes. The encryption has unit tests; nothing was run on a phone.
- **Backups, updates and logs of your servers.** A new page under **More > Backups, updates and logs**, for every Radarr, Sonarr, Lidarr and Prowlarr server (a chip per server). **Backups** lists the server's own backups with their kind (scheduled, manual, before an update), size and age; **Back up now** makes a new one on the server, and the bin deletes one after a confirmation (deleted for good). Restoring a backup replaces the server's whole database, so that stays on the server's own web page. **Updates** shows the running version and branch and the server's list of versions with what is new and fixed in each; when the server can update itself (not in Docker, and set to its built-in updater or a script, the same rule its own web page uses) **Install version …** starts the update after a confirmation that says the server restarts. For Docker and package installs the page says how that server is updated instead of offering a button. **Logs** shows the server's log, newest first, filtered to everything, info and worse, warnings and errors, or errors only; tap an entry for the full text and error details (selectable), and **Load more** for older entries. Checked against the four servers' OpenAPI specifications and source (`system/backup`, `update`, `log`, `system/status`, `config/host`, the `Backup` and `ApplicationUpdate` commands). Not offered for qBittorrent, Bazarr, autobrr or Cleanuparr, which have different or no such pages. Not yet run on a phone or against a server.
- **The queue updates live, without asking every few seconds.** While the **Queue** tab is open, ArrCtrl now keeps the same live connection to Radarr, Sonarr and Lidarr that their own web pages use (SignalR over a WebSocket at `/signalr/messages`, signed in with the server's API key, through the server's own secure client, so a trusted self-signed certificate keeps working). The servers say when their queue changed and ArrCtrl fetches it then, instead of fetching it every 5 seconds whether anything changed or not. A small **Live** line at the top of the queue shows when every server is connected. If a server can't be reached this way (an older version, or a reverse proxy that doesn't pass WebSockets), nothing is lost: the queue is fetched every 5 seconds as before, and the connection is tried again in the background. With everything live it is still fetched once every two minutes in case a message was missed. The connection only exists while the Queue tab is on screen; nothing new runs in the background, and notifications work as before. qBittorrent has no such signal, so torrents are still refreshed every few seconds. Note that the servers themselves only refresh a download's progress about once a minute, so the percentages move in those steps, as on the web pages. Checked against the servers' source (the hub, its `receiveMessage` messages named `queue`, `queue/details` and `queue/status`, and the `access_token` sign-in); the protocol reading has unit tests. Not yet run against a server.
- **Statistics.** A new page under **More > Statistics** with your libraries and downloads in numbers, per server: movies, downloaded, missing and size on disk for Radarr; series, episodes on disk, missing episodes and size for Sonarr; artists, albums, tracks on disk and size for Lidarr; number and size of torrents, all-time downloaded and uploaded and the all-time ratio for qBittorrent; and indexers, searches, grabs and failed searches for Prowlarr. With more than one library a line at the top adds up the space they take together. The numbers are counted from what each server already reports (its library list, qBittorrent's `sync/maindata`, Prowlarr's `indexerstats`); nothing is stored on the phone, and pulling down counts again. Not yet run on a phone.
- **Quality profiles and custom formats can be edited.** A new page under **More > Profiles and custom formats**, for Radarr, Sonarr and Lidarr (a chip per server). **Quality profiles**: tap a profile to rename it, switch upgrades on or off, allow or disallow each quality (groups of qualities count as one, as on the server), mark the quality to upgrade until, and set the minimum custom format score, the score to upgrade until, the minimum score increase for an upgrade (Radarr and Sonarr) and the score of every custom format in that profile. **Custom formats**: tap one to rename it, choose whether its name is used when renaming files, and edit its conditions: each condition's name, its value (text, number, a choice from the server's list or a switch, depending on the kind), **Required** and **Negate**; add a condition from the kinds the server offers, remove one, make a new custom format, or delete one after a confirmation (deleted for good, and gone from every profile's scores). Nothing is sent until you tap **Save**; closing the sheet drops your changes. ArrCtrl checks what the server would refuse before sending (no quality allowed, the upgrade-until quality switched off, an empty name), and when the server still refuses a change its own reason is shown. Every profile and format is sent back exactly as the server gave it apart from what you changed, so settings ArrCtrl doesn't show are kept. Making and deleting quality profiles stays on the server's web page. Checked against the three servers' OpenAPI specifications (`qualityprofile`, `customformat`, `customformat/schema`); the editing logic has unit tests. Not yet run against a server: check a profile on the server's web page after your first save.
- **ArrCtrl in Dutch.** The app now follows your phone's language: with the phone set to Dutch, every screen, message and notification of ArrCtrl is in Dutch (Belgian Dutch, informal); with any other language it stays English. There is no language switch in the app; Android decides (on Android 13 and newer you can also pick a language per app in Android's settings). Names of services and their menus (Radarr, Settings → General → API Key), technical words your servers use themselves (indexer, release, seeds, peers, custom format) and units are not translated. What the servers send (health warnings, log lines, quality names, update notes) stays in the language the server writes it in. The translation was written with this release and has not been read on a phone yet: tell me where a word is off.

### Project

- **Checksum list regenerated without the old entries.** `gradle/verification-metadata.xml` was regenerated on CI with the fixed workflow and committed exactly as printed (its SHA-256 matches the log). It now lists only the 463 components the build downloads today; the leftovers from earlier library and build-tool versions are gone.
- **The checksum list no longer collects old entries.** The hand-started workflow that regenerates `gradle/verification-metadata.xml` used to add the new checksums to the existing file, so entries for library versions that are no longer used stayed in it. It now clears the old entries first and writes only what the build uses, and prints the file's SHA-256 so the copy that gets committed can be checked against the log. Nothing in the app changes.
## v1.10.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published. It is the first release built with the new build tools (Android Gradle Plugin 9, stricter code shrinking), so update over your installed version and check that your data and settings are still there.

### Fixed

- **Fixed before release: the app would have crashed at start with the new build tools.** ArrCtrl uses WorkManager for its background work, and WorkManager stores its jobs in a small Room database that is created by name when the app starts. The shrinker (R8) in Android Gradle Plugin 9 is stricter than the old one and removed the constructor that needs, which makes the app stop right at launch (a known problem with Room 2.6.1 under Android Gradle Plugin 9). A keep rule for that constructor, the same one newer Room versions ship themselves, is now in `app/proguard-rules.pro`. No released version was affected: the new build tools have not been in any release. Built by CI only; not yet run on a phone.

### Changed

- **Coming straight back to Movies or Series no longer downloads the whole library again.** Every time one of these tabs came back into view (back from a movie's page, switching tabs, returning to the app), ArrCtrl fetched the complete library from Radarr or Sonarr, which is several megabytes for a few thousand titles. It now skips that when all of this is true: the same server's library, queue and profiles were loaded completely less than 30 seconds ago, the saved server hasn't been edited, and ArrCtrl hasn't sent that server anything that changes it since that load began (adding, editing, deleting, monitoring, starting a search or any other command, from any screen or notification). **Pull to refresh always reloads, and so does every change you make**, including the actions on a selection. What can be different: something that changed on the server without ArrCtrl (a download that finished, an edit made in the web interface) can take up to 30 seconds longer to show when you come back to the tab; pulling down shows it at once. Music is unchanged and still reloads every time.
- **Large libraries take less memory while loading.** The answer with your whole movie, series or artist library was first kept as one long text, then turned into a tree, then into the app's own list: three copies at once. The text copy is gone: the answer is now read into the tree as it arrives. Only these three library lists are read this way, and only when the answer is ordinary UTF-8 JSON; anything else is handled exactly as before, and a failed or interrupted download gives the same error as before.
- **The Music list redraws with less work.** Filtering your artists (search text, the filter chips, what is downloading) was redone on every redraw of the screen; it's now only redone when one of those, or the list itself, changes. Movies and Series already worked this way. Nothing looks different.
- **Newer build tools and libraries; nothing changes in how ArrCtrl looks or works.** ArrCtrl is now built with the current stable toolchain: Android Gradle Plugin 8.11.1 → 9.5.1, Gradle 8.14.3 → 9.9.2, Kotlin 2.2.0 → 2.4.21 (with its Compose and serialization compiler plugins) and Compose BOM 2025.07.00 → 2026.09.00 (Compose 1.12.1, Material 3 1.4.0). The libraries move to the versions the newest Ctrl apps use: activity-compose 1.10.1 → 1.13.0, core-ktx 1.16.0 → 1.18.0, lifecycle 2.9.1 → 2.10.0, navigation-compose 2.9.1 → 2.9.8, datastore 1.1.7 → 1.3.0, kotlinx-serialization 1.9.0 → 1.13.0 and kotlinx-coroutines 1.10.2 → 1.11.0. Every other library stays on the version it had. No library was added, and the app is still Google-free (CI checks it).
- **Compiled against the Android 17 SDK.** Compose 1.12 needs `compileSdk` 37, so that goes from 36 to 37. The Android versions ArrCtrl runs on and targets are unchanged (`minSdk` 35, `targetSdk` 36), so Android treats the app exactly as before.
- **The app is shrunk by a newer R8.** Android Gradle Plugin 9 compiles Kotlin itself (the separate Kotlin Android plugin is gone from the build files) and brings the R8 version that understands Kotlin 2.4. ArrCtrl's own keep rules are unchanged.
- The checksums Gradle verifies every download against (`gradle/verification-metadata.xml`) were regenerated on CI for the new versions. Built and checked by CI only; not yet run on a phone.

### Security

- **The signing key is no longer available to the build.** Until now the release key and its passwords were present in the same GitHub Actions job that runs Gradle, so any build plugin or library could in principle have read them. The build job now has no secrets at all and produces an unsigned APK. A separate job, which checks out no code and runs no Gradle, signs it with `apksigner`, and then refuses to hand it on unless it is signed by exactly the certificate published in SECURITY.md and README.md and its contents are identical to what the build job made. Releases are signed with the same key and the same signature scheme (v2) as before, so updates install as usual. The app itself is unchanged by this.
- **The build checks that the published fingerprint and the enforced one are the same.** If `build.yml`, SECURITY.md and README.md ever disagree about the signing certificate, the build fails.

### Project

- **Builds no longer use a saved Gradle cache.** Builds of Ctrl apps sometimes failed with "Dependency verification failed ... from repository Gradle Central Plugin Repository", and kept failing until the caches were deleted by hand. The cause (reproduced on DateCtrl): with a restored cache Gradle still fetches the plugin files from Maven Central on every build; when Maven Central can't be reached for a moment, Gradle takes the Kotlin plugin "marker" file from the Gradle plugin portal instead, the portal serves a different file under the same name, verification rightly refuses it, and the failed run then saved that state as the cache for every later run. Now every build and the weekly code scan start from a clean Gradle home, and the plugin portal is no longer a plugin source at all (`settings.gradle.kts`): everything the build needs is on Maven Central and Google's Maven. Dependency verification itself is unchanged and as strict as before. Builds take a minute or two longer.

## v1.9.0 (2026-11-20)

**This release encrypts some of what the app stores on the phone. An older version cannot read it afterwards, so export or back up anything you need before you update (details below).** Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Security

- **What the notification checks remember is now encrypted on the phone.** To know what's new, ArrCtrl remembers what it saw on each server at the last check: the hashes of torrents that were still downloading, the ids of downloads that needed attention, the health warnings it already told you about, the paths of disks that were low on space, and the number of the last history event. That used to sit in the app's `notify_state` preferences as readable text. It now lives in one file, `notify_seen.json`, encrypted with AES-256-GCM. The key is 32 random bytes kept in `data.key` in the app's private folder, itself encrypted by a key in the Android Keystore that can't be exported (in the StrongBox security chip when the phone has one). It needs no fingerprint or PIN and has nothing to do with the app lock, so background checks and instant notifications keep working with the screen locked. This protects the file when it's copied off the phone; it doesn't protect against something that can already run as ArrCtrl.
- **Moving over is automatic.** The first check after the update reads the old entries, writes the encrypted file (to a temporary file, saved to disk, then put in place in one step), reads it back, decrypts it and compares it with what it meant to write. Only then are the old readable entries deleted. If writing the file ever fails, the data is kept in the preferences as before and it's tried again at the next check. Notifications shouldn't repeat or go missing because of the move.
- **What is deliberately not encrypted, and why:**
  - *The server list in the settings* (each server's name, address and user name; API keys and passwords were already encrypted): every screen and every background check reads it through the settings store, together with the app lock's sealing, and moving it wasn't safe to do without being able to run the app.
  - *Recent "Set location" folders* for qBittorrent (up to 8 paths per server): the dialog reads them the moment it opens, on the screen's own thread, where asking the phone's secure hardware for a key isn't allowed.
  - *The poster and cover cache*: read constantly while scrolling, and downloaded again whenever needed.
  - *Settings and bookkeeping*: theme, sort orders, notification choices, your ntfy push address and registration, the times of the last check and push, and Android's own queue of scheduled checks (a SQLite database).
  - ArrCtrl doesn't keep your library, queue, history or calendar on the phone: those are fetched from your servers every time.
- **If the key can't be used** (for example the Keystore lost it): the encrypted file can't be opened, so it's deleted and every server gets a fresh starting point, exactly as when you first turn notifications on. You could miss notifications for things that happened since the last check; nothing else is affected and nothing is asked of you. From then on the file is written unencrypted, as the data was before this update.
- **Going back to an older version:** ArrCtrl 1.8.0 and earlier don't know the new file, so they also start from a fresh starting point (no flood of old notifications, but events since the last check aren't reported). There's nothing to export first.

## v1.8.0 (2026-11-20)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Removed

- **The home screen widgets are gone.** The Upcoming and Downloads widgets have been removed, together with their 30-minute background refresh. If you had one on your home screen, your launcher will show it as unavailable after the update and you can remove it. When the app next starts it cancels the refresh jobs the widgets had scheduled and deletes the list of titles and downloads they had saved on the phone.
- **The Alt. speed quick settings tile is gone.** qBittorrent's alternative speed limits are still switched with the button on the Torrents tab, exactly as before. If the tile was in your Quick Settings panel, Android removes it after the update.
- **The Glance widget library is no longer part of the app** (`androidx.glance`), since nothing uses it any more. That makes the app a little smaller.
- The app lock texts in Settings and on the "Forgot PIN?" screen no longer mention widgets or the tile.

### Changed

- **Faster and lighter talking to your servers.** ArrCtrl used to set up a brand-new connection handler for every single request and every poster. For a server with a trusted self-signed certificate that meant a full new secure connection each time, including for every poster in a grid and for the Torrents tab's refresh every two seconds. The handler for each server is now kept and reused, so connections stay open between requests: lists and posters load faster and the phone does less work. Nothing about sign-in changes: the kept handler is thrown away whenever a server is edited, removed or imported over, when its API key, password or trusted certificate changes, when ArrCtrl locks, and on "Forgot PIN?", and a fresh one is built from the new settings. Connection tests for a server you haven't saved yet still start from scratch every time.
- **Smoother Movies and Series tabs with large libraries.** The library was filtered and sorted again on every redraw of the screen (for example each time a selection or the refresh spinner changed). It is now only redone when the library, the search text, the filter, the downloading list or the sort order actually changes. The result on screen is the same.
- **Loading a big library no longer stutters the screen.** Turning Radarr's, Sonarr's and Lidarr's full library answers into the app's lists now happens on a background thread instead of the thread that draws the screen.

## Project updates (2026-11-19)

### Project

- **The weekly code scan no longer fails at random.** CodeQL has to watch the app being compiled, but its build could take the compiled code from Gradle's build cache instead, and then the scan stopped with "CodeQL detected code written in Java/Kotlin but this run didn't build any of it" (and GitHub mailed a failed run). The scan's build now runs with `--no-build-cache`, so the code is always compiled. No app changes, so no new version.

## v1.7.0 (2026-11-13)

### New

- **Calendar filter per server:** when you have more than one Radarr, Sonarr or Lidarr server, the Calendar shows a chip for each one under the type filter. Tap a server's chip to leave it out (say, your 4K Radarr, which has the same movies as your normal one) and tap it again to bring it back. ArrCtrl remembers your choice, and the server you leave out isn't asked at all, so the Calendar loads faster. The last server shown can't be switched off, so the Calendar never goes blank by accident.

### Changed

- **The Calendar's order is steadier:** entries at the same time are now sorted by title, then by server, so they no longer swap places between refreshes, and the same entry can't show up twice when two answers overlap.
## v1.6.9 (2026-11-13)

A security and privacy check-up. Nothing works differently, and you don't need to add your servers again.

### Security

- **A clear warning for plain HTTP over the internet:** when you type an `http://` address that isn't on your home network or tailnet (a public IP or domain), the server screen now shows a red warning that your API key or password would cross the internet unencrypted. Addresses on your own network keep the usual quiet note, and nothing is blocked.
- **API keys and passwords in the phone's security chip:** on phones with StrongBox (a separate security chip, such as Titan M on Pixels), the key that encrypts your saved API keys and passwords is now made inside that chip, and falls back to the normal Android Keystore on phones without one. This applies when the key is first made (a new install, or after clearing ArrCtrl's data); what you already saved stays encrypted with the key it has.
- **Reading a self-signed certificate is stricter:** when ArrCtrl reads a server's certificate to show you its fingerprint, it now stops the connection as soon as the certificate arrives instead of finishing it. Nothing was ever sent before, and trusting a certificate works exactly as before.
- **Checked build tools:** the build now also checks the SHA-256 of the Gradle build tool it downloads, as it already did for every library.

### Performance

- Reading a saved API key no longer opens the Android Keystore again each time.
- **Send a test notification** reuses ArrCtrl's existing connections instead of starting a new network client each time.
## v1.6.8 (2026-11-12)

### Changed

- **Slightly smaller download.** The bundled JetBrains Mono font (numbers, readouts and labels) no longer carries the Cyrillic, Vietnamese and maths-alphabet letters ArrCtrl never shows itself, which takes about 0.1 MB off the download and 0.2 MB off the installed app. Everything looks the same; if a name or a log line shown in that font uses one of those scripts, those letters are now drawn with your phone's own font.
- **One font file for Space Grotesk instead of four.** Regular, Medium, SemiBold and Bold now all come from one variable font file, which takes about another 0.15 MB off the download. Text should look the same as before.

## v1.6.7 (2026-11-05)

ArrCtrl now needs Android 15 or newer.

### Changed

- **Needs Android 15 or newer.** Android 13 no longer gets security updates and Android 14's end early 2027, so ArrCtrl now supports Android 15, 16 and 17 only. On older phones the version you have keeps working, but it won't get updates.

## v1.6.6 (2026-11-05)

More protection for the PIN screen and confirmations, and a way to check that a download really comes from this repo. Nothing works differently in day-to-day use.

### Security

- **No floating windows over the PIN screen:** while the lock screen, a PIN screen or a screen with an API key or password is open, and while a delete, remove or "Forgot PIN?" confirmation or the certificate check shows, other apps' floating windows (chat heads, overlays) are hidden, so they can't cover or imitate it. They come back as soon as it closes and keep working everywhere else in ArrCtrl. This uses Android's "hide overlay windows" permission, which is granted at install without a prompt.
- **PIN screens hidden from accessibility misuse (Android 14+):** the lock screen and PIN screens are hidden from apps that use accessibility access to read the screen. Real accessibility tools such as TalkBack keep working, and password managers can still fill the server sign-in fields.
- **Shared torrent files must belong to the sender (Android 15+):** when another app opens or shares a `.torrent` file with ArrCtrl, Android now checks that the app is allowed to read that file itself, so no app can use ArrCtrl to reach a file it has no access to. Opening and sharing torrents and magnet links works as before.
- **Stricter about other apps' requests (Android 16+):** ArrCtrl now only accepts requests from other apps that match what it declares, such as the launcher, magnet and torrent links, shares, links from JellyCtrl and SeerrCtrl, the Quick Settings tile and ntfy.
- **Every library checked:** the build now refuses any library or build plugin whose SHA-256 doesn't match the one recorded in the repo.

### Project

- **Check a download:** this is the first release with GitHub build provenance. The release notes end with the APK's SHA-256, and `gh attestation verify ArrCtrl-v1.6.6.apk -R VoidedKN0X/ArrCtrl` proves the APK was built by this repo's workflow from the tagged commit. The README explains both, next to the signing-certificate fingerprint.

## Project updates (2026-11-05)

No app changes in this push, so no new version.

### Project

- **Proof of where each APK comes from:** from the next release on, the build workflow attests every APK with GitHub's build provenance (signed through Sigstore), and the release notes end with the APK's SHA-256. `gh attestation verify ArrCtrl-vX.Y.Z.apk -R VoidedKN0X/ArrCtrl` then proves an APK was built by this repo's workflow from the tagged commit.
- **Workflow audit:** a new zizmor workflow checks the GitHub Actions workflows for security problems whenever they change. zizmor itself is installed pinned to one version with its SHA-256.
- **Least privilege in CI:** every workflow now starts with no permissions, and each job asks only for what it needs. Only the release job can write, and it alone gets the permissions to sign the build provenance.
- **CodeQL:** a new workflow scans the app's code for security problems every week and when the app changes. Results go to the repo's Security tab; it never blocks a release.
- **Dependency verification:** a new workflow writes `gradle/verification-metadata.xml`, the SHA-256 of every library and Gradle plugin the build downloads, so the build can refuse anything that doesn't match. CLAUDE.md explains how to update it when a dependency changes.

## v1.6.5 (2026-11-05)

Widgets and the Alt. speed tile now respect the app lock, and addresses typed without `http://` or `https://` only default to plain HTTP on your own network or Tailscale.

### Security

- **Widgets hidden while ArrCtrl is locked**: the Upcoming and Downloads widgets kept showing your upcoming movies and episodes and your downloads while ArrCtrl was locked. They now only say "Locked" while the app lock is locked; tapping one opens ArrCtrl to its lock screen, and they show your data again as soon as you unlock. Background refreshes still keep the data up to date in the meantime.
- **Alt. speed tile can't be used while ArrCtrl is locked**: with notifications on (which keep your logins unsealed so background checks can sign in), the tile still turned qBittorrent's alternative speed limits on and off while ArrCtrl was locked. It now says "ArrCtrl is locked" and a tap opens ArrCtrl to its lock screen, whatever the notification setting.
- **Lock timeout checked by the widgets and tile**: with the app lock set to lock after 1, 5 or 15 minutes or 1 hour away, ArrCtrl only noticed the time had run out when you opened it again. The widgets and the tile now check first and lock ArrCtrl straight away once the time is up.
- **Public addresses default to HTTPS**: an address typed without `http://` or `https://` got plain HTTP whenever it was an IP address, including public ones, which would send your API key unencrypted over the internet. Now only addresses on your own network or Tailscale get `http://` by default: private IPs like `192.168.x.x`, Tailscale IPs (`100.64.0.0` to `100.127.255.255` and `fd7a:115c:a1e0::` addresses) and names like `nas`, `nas.lan` or `nas.tailnet-name.ts.net`. Public IPs and other names get `https://`. Typing `http://` yourself still works, and servers you already added are unchanged. This also applies to addresses in an imported server list.
- **Widgets only take updates from Android**: the two widget components could be sent messages by other apps on the phone; they now only accept them from Android's widget system. The widgets work as before.
- **One less way in for other apps**: removed a component from AndroidX's profile installer that let other apps ask ArrCtrl to rewrite its app-start performance profile. ArrCtrl never needed it; start-up works as before.

### Project

- README: explains that plain HTTP works on local addresses and Tailscale, which addresses get `http://` by default, and that the widgets and tile only say ArrCtrl is locked while it's locked.

## v1.6.4 (2026-11-05)

A privacy and security check-up: no more following redirects away from your server, and one permission fewer.

### Security

- **No request follows a redirect away from your server**: when a server or reverse proxy answered a normal read (a list, a poster, a status check) with a redirect to another address, ArrCtrl followed it without your API key. It no longer goes there at all: the request stops with "The server redirected to another address, so nothing was sent there", so another host can't learn your IP address or what ArrCtrl asked for. Changes, sign-ins and uploads were already stopped this way. Redirects from http to https on the same server still work.

### Privacy

- **One permission fewer**: ArrCtrl no longer has the "run foreground service" permission. Android's background work library added it for long jobs that show a notification, but ArrCtrl's checks and widget refreshes are short jobs that never need it, so it's gone, together with the library's unused foreground service.
- **Fewer log messages**: release builds now strip debug and info log messages from the libraries ArrCtrl uses as well (ArrCtrl itself writes nothing to the system log).

### Project

- README: the permissions table lists every permission the app has with what it's for (including the ones Android's background work library adds), and the Privacy section lists everything ArrCtrl connects to.
- README: the Ctrl series list now shows all 28 apps, with CallCtrl, ClockCtrl, ContactCtrl, DateCtrl, LijnCtrl, MailCtrl, RecorderCtrl and TextCtrl added.
- The build now checks that the Gradle wrapper is an official Gradle release, that no Google Play services, Firebase, ML Kit, Play Core or Tink library ends up in the app, and that the APK is signed with ArrCtrl's release key before it's published. `.gitignore` also keeps `google-services.json` out of the repo.

## Project updates (2026-11-03)

### Project

- **README:** the Ctrl series list now links to ChatCtrl, the Matrix chat app in the series. No app changes, so no new version.
- **README:** the Ctrl series list now includes SumCtrl, the offline calculator, unit converter and work-tools app. No app changes, so no new version.

## Project updates (2026-11-02)

No new app version: these changes are to the repo and its documentation only.

- **New SECURITY.md** explaining how to report a security problem privately (through GitHub's **Report a vulnerability**), which versions get fixes, what counts as a security problem, and the release signing key's SHA-256 fingerprint.
- **Issue forms**: **New issue** now offers a **Bug report** form (what happened, steps, ArrCtrl, Android and server versions, where you installed it from, with a reminder to remove addresses, API keys and passwords) and a **Feature request** form. Blank issues are off, and there's a link for reporting security problems privately.
- **README**: the empty Screenshots section is gone; the Install steps now say exactly which file to tap on the Releases page (the `.apk` under **Assets**, not the "Source code" files); a new **Is it safe to install?** section covers open source, GitHub Actions builds, the signing key fingerprint and every permission in plain words; a new **How ArrCtrl is made** section; the Support section points to the issue forms and SECURITY.md; the Ctrl series table lists every current app; and the License section says ArrCtrl isn't affiliated with the projects it works with.

## v1.6.3 (2026-11-02)

### Fixed

- **Bottom sheets no longer show a stray grey box or outline.** The thin border around bottom sheets was drawn in the wrong place: a grey rectangle could cut across the open sheet (often right through the first row) and a loose rounded outline showed near the top of the screen. Sheets are now plain: the card colour (white in light mode, dark grey in dark mode) with 26dp rounded top corners and no outline, separated from the screen by the dimmed background. Their colour, drag handle and behaviour are unchanged. This fixes every bottom sheet in the app, including:
  - choice sheets in Settings and the You page (lock timeout, notification check interval and similar pickers, Add server);
  - the queue item sheet on Activity, the torrent actions and queue position sheets, and the speed limits sheet;
  - the add sheets for movies, series and artists (quality profile, root folder, monitor options);
  - the episode sheet on season pages, the manual import pickers, the artist page sheet;
  - the Prowlarr search result and Bazarr detail sheets.
- Dialogs keep their thin border (it was always drawn correctly there), and popup menus keep the look from 1.6.2.

## v1.6.2 (2026-11-02)

### Fixed

- **Popup menus no longer show a grey box.** The menus that open from a ⋮ button used Android's default shadow, which was drawn as a grey, square-edged box around the menu (most visible in light mode). They now use the flat Signal look: the card colour (white in light mode, dark grey in dark mode), 16dp rounded corners, a thin border and no shadow. Menu text uses the normal text colour, icons the grey secondary colour, and unavailable items are greyed out. This applies to:
  - the **⋮ menu on a season page** (Monitor/Unmonitor season, Monitor all episodes, Unmonitor all episodes);
  - the **⋮ menu in the selection bar** on Movies and Series while items are selected (Select all, Change quality profile).

  Nothing about what the menus do has changed.

## v1.6.1 (2026-10-25)

A clean-up and hardening release: fixes for crashes when leaving ArrCtrl, and stricter checks on what other apps can hand to it.

### Fixed

- **No more crash when you leave ArrCtrl with the app lock on.** With **Lock again** set to "As soon as you leave", pressing Back on the first screen or swiping ArrCtrl away from recent apps locked it while the screen was already closing, and the lock screen (or the fingerprint prompt) could then crash the app. ArrCtrl still locks straight away, but nothing new is drawn on a closing screen; the next time you open it, it starts on the lock screen as before.
- **The fingerprint prompt is no longer started while ArrCtrl is closing**, which some phones refused with a crash.
- **Tapping a notification or widget, or an arrctrl:// link, when ArrCtrl wasn't running** no longer shows "Server not found" or "No Radarr server" for a moment: ArrCtrl now waits until your servers are loaded before opening the movie, series, artist or link.
- **Saving, removing or importing servers** shows an error message instead of closing ArrCtrl when it can't be saved (for example because ArrCtrl locked itself at that moment).
- **Forgot PIN?** shows a message instead of closing ArrCtrl if removing your data fails.
- **Closing the QR code scanner** straight after opening it, before the camera was ready, no longer leaves the camera running in the background or crashes ArrCtrl.
- **Background checks, the ongoing download notification, the widgets and the Alt. speed tile** no longer crash ArrCtrl in the background when the phone's storage or Keystore briefly can't be read; they simply try again at the next check.

### Security

- **Stricter checks on what other apps send to ArrCtrl.** Requests to open a screen are only accepted for ArrCtrl's own targets (a tab, System health, or one movie, series or artist on one of your servers); anything else is ignored. Intents with extras that can't be read are ignored instead of crashing ArrCtrl.
- **arrctrl:// links** with anything after the host other than the documented parameters (such as an unreadable port) are now refused too.
- **Forgot PIN?** now also clears the posters, fanart and album covers cached on your phone, like removing a single server does.
- An unused WorkManager diagnostics component that Android lets other apps call is no longer included.

### Changed

- The privacy section of the README now also mentions Lidarr: album covers and artist pictures come from your own Lidarr server, never straight from MusicBrainz or fanart.tv.
- Internal clean-up: background jobs that can fail no longer stop the app.

## v1.6.0 (2026-10-25)

Lidarr support: your music library, next to your movies and series.

### New

- **Lidarr** is a new server type. Add it like the others (tap your profile picture → **Add a server** → Lidarr, default port 8686, API key from Settings → General → Security) or with `"type": "lidarr"` in a server import. The connection test checks that it really is Lidarr.
- **Music** (More → Library → **Music**): appears only once you have a Lidarr server, so nothing changes for anyone without one and the bottom bar stays the same. It lists your artists with their picture, number of albums, tracks you have out of the tracks Lidarr expects, size on disk and a progress bar, plus **Downloading** and **Unmonitored** badges. Search by name, filter by All / Monitored / Unmonitored / Missing / Downloading, pull down to refresh, and switch servers with the chips when you have more than one Lidarr.
- **Artist page**: artwork, type, genres, status and the next album with its release date. **Search monitored** (Lidarr's ArtistSearch), **Refresh** and **Delete** (optionally with the files and an import list exclusion). The **Albums** list shows each monitored album with its cover, year, type and tracks, newest first; **Show all albums** adds the rest. Tap the bookmark to monitor or stop monitoring an album; tap an album for its details, **Search** (AlbumSearch) and the monitored switch. **Settings** on the page change monitoring, **Monitor new albums** (all, only newer than the latest, none), quality profile, metadata profile and tags. The artist's history (grabbed, imported, failed, deleted, renamed) is at the bottom.
- **Add artist** (the + on Music): search by name or by MusicBrainz id (`lidarr:<id>` or `mbid:<id>`), then choose the quality profile, metadata profile, root folder (with free space), which albums to monitor (all, future, missing, existing, first, latest or none), whether to monitor new albums, tags, and whether to search for missing albums straight away. Artists already in Lidarr open their page instead.
- **Calendar**: album releases from Lidarr show up next to movies and episodes, with an album icon and the artist and album name, coloured by status (downloaded, missing, upcoming, unmonitored). A **Music** filter chip appears when you have a Lidarr server. Tapping an album opens its artist. The Upcoming widget includes albums too.
- **Activity**: Lidarr's downloads are in the **Queue** (artist and album, progress, status, remove with blocklist options) and its events in **History**. Only whole-album events are listed (grabbed, imported, failed, incomplete import, deleted, renamed, ignored), not every single imported track. Manual import isn't offered for Lidarr downloads; use Lidarr's web UI for those. The ongoing download notification includes Lidarr downloads.
- **Wanted** includes Lidarr: missing albums and albums below their cutoff, with search for one album, a selection (AlbumSearch) or everything (MissingAlbumSearch / CutoffUnmetAlbumSearch). Music has a Wanted button that opens it on that Lidarr server.
- **Notifications** for Lidarr: grabbed, imported and failed downloads, downloads that need attention, health warnings, low disk space and Lidarr going offline, through the same background checks and ntfy wake-ups as Radarr and Sonarr. Tapping one opens the artist. For instant notifications add ntfy in Lidarr under Settings → Connect, like Radarr and Sonarr.
- **System health** includes Lidarr's health checks and disks.

## v1.5.0 (2026-10-25)

Wanted lists for Radarr and Sonarr, more qBittorrent controls, and links from JellyCtrl and SeerrCtrl that open a movie or series in ArrCtrl.

### New

- **Wanted** (More → Library → **Wanted**, shown once you have a Radarr or Sonarr server): every monitored movie and episode that's **Missing**, or whose file is below its quality profile's cutoff (**Cutoff unmet**), 50 at a time with **Load more**. Episodes show the series, episode code, title and air date, newest first; cutoff-unmet items also show the quality they have now. With more than one Radarr or Sonarr server, chips at the top pick the server. Pull down to refresh.
  - Tap an item to open the movie, or the episode's season.
  - The **search** button on a row searches for just that movie or episode.
  - Long-press to select items (tap more to add them, or **Select all**), then **Search selected**.
  - **Search all** (top right) asks the server to search for everything on the list, after you confirm how many items that is. This is the same as Search All in the web UI (Radarr's MissingMoviesSearch / CutoffUnmetMoviesSearch, Sonarr's MissingEpisodeSearch / CutoffUnmetEpisodeSearch) and only covers monitored items.
- **Set location** for a torrent (torrent actions → **Set location**): type the folder on the qBittorrent machine to move its files to. The field starts with the current save path, and your last 8 folders per qBittorrent server are listed underneath to fill it in with one tap (tap ✕ to forget one). qBittorrent creates the folder if it doesn't exist and turns automatic torrent management off for that torrent; if it can't create the folder, ArrCtrl says so. The recent folders are kept on your phone only and are removed with the server, or with **Forgot PIN?**.
- **Share limits** for a torrent (torrent actions → **Share limits**): ratio, seeding time and inactive seeding time, each set to **Global** (qBittorrent's own share limits), **Unlimited** or a value you type (times in minutes, up to a year). What happens when a limit is reached stays as set in qBittorrent.
- **Global speed limits** editor: tap the download speed card on Activity, or the new sliders button at the top of Activity. It shows qBittorrent's **normal** and **alternative** download and upload limits in KB/s (empty or 0 is unlimited) and which set is in use now, and saves both. With more than one qBittorrent server, chips pick the server. The Alt. speed button, tile and per-torrent limits work as before.
- **arrctrl:// links** from other apps: `arrctrl://movie?tmdb=<id>` opens that movie in Radarr, and `arrctrl://series?tvdb=<id>&tmdb=<id>` opens that series in Sonarr (by its TVDB id, or by its TMDB id when there's no TVDB id). ArrCtrl looks on every Radarr or Sonarr server you have. When none of them has it, it opens **Add movie** or **Add series** already searched by that id, and opens the add sheet straight away when there's exactly one match; with more than one server you first pick which one to add it to. JellyCtrl and SeerrCtrl use these links for their "Open in ArrCtrl" buttons.

### Fixed

- Two of the new texts (the share limits help and the "couldn't create that folder" message) broke the build; fixed before release.

### Security

- **arrctrl:// links are checked strictly and never act on their own.** Only `movie` with exactly one `tmdb` parameter and `series` with a `tvdb` and/or `tmdb` parameter are accepted; ids must be plain positive numbers, and links with any other part (path, port, user info, fragment, unknown or repeated parameters) are ignored. Web pages can't open them (the link isn't marked as browsable). A link only opens a screen: it never adds, searches or changes anything without you tapping, and with the app lock on nothing opens until you've unlocked ArrCtrl.

## v1.4.0 (2026-10-25)

Light mode that follows the device theme: ArrCtrl is now light when your phone is in light mode and dark when it's in dark mode, switching by itself as soon as you change it (or when your phone's schedule does).

### New

- **Signal Light.** A new light version of the Ctrl / Signal look: a warm off-white background (#F5F5F1), white cards and sheets with a thin light grey border, near-black text (#0B0B0D) and grey secondary text. It's used automatically whenever your phone's dark theme is off. There is no setting for it in ArrCtrl, and wallpaper colours are still not used.
- **Readable accent in light mode.** Filled accent areas (the download speed card on Activity, main buttons, the selected tab, switches that are on, the PIN dots, the profile badge, "Downloading" badges) keep the same violet (#B48CFF) with dark content in both modes. Where the accent is used as text or an icon on a light background (the slash in ARR/CTRL, status words and percentages in the queue and torrent lists, "ON" in the More tab, checkmarks, the focused text field border and cursor, dialog icons, the outlined **Use fingerprint** button) it's a deeper violet (#6A3BDB) in light mode, because the pale violet is too faint on white. In dark mode it stays #B48CFF.

### Changed

- **Every screen works in both modes**: Movies, Series, Calendar, Activity (queue, torrents, history), More and every tool (Prowlarr, Bazarr, autobrr, Cleanuparr, System health), movie, series, season and torrent pages, add screens, servers, import, notifications, settings and the You page.
- **Lock screen in light mode**: white keypad keys with a thin border, empty PIN cells with a light grey outline (#C9C9C1), and violet filled cells as you type.
- **Switches in light mode**: a light grey track (#DCDCD5) with a grey knob when off; violet track with a dark knob when on.
- **Progress bars in light mode**: a light grey track (#E2E2DC) with a near-black fill, violet for the main metric (queue and health bars).
- **Bottom bar in light mode**: white at 92% with a thin grey border; the selected tab is still a violet block with dark icon and label.
- **Dialogs and bottom sheets** are white in light mode, with the same large rounded corners and thin border.
- **Errors** are a deeper red (#D93636) in light mode so they stay readable on white.
- **Status and navigation bars** use the background colour of the current mode, with light icons in dark mode and dark icons in light mode. The splash/start-up background matches the mode too.
- **Home screen widgets** (Upcoming, Downloads) follow your phone's theme as well: light in light mode, dark in dark mode.
- The **QR code scanner** stays black in both modes, so the camera view isn't framed in white. Artwork headers on movie and series pages fade into the current background colour.

## v1.3.0 (2026-10-25)

A new look: ArrCtrl now uses **Ctrl / Signal**, the design shared by every Ctrl app. Dark, high-contrast and built around one violet accent colour. Everything works exactly as before; only the look changed.

### Changed

- **New colours.** A near-black background (#08080A) with dark grey cards outlined by a thin border, off-white text, and one violet accent (#B48CFF) for whatever is active, selected or most important. Errors are a softer red. "Done" states (downloaded, complete, healthy) are now white instead of green, so the accent always means "active".
- **New fonts.** All text is now set in **Space Grotesk**, and numbers, sizes, speeds, ETAs, server addresses and section labels in **JetBrains Mono**. Both fonts are bundled in the app (no font downloads, nothing from Google). Manrope has been removed.
- **New top bar.** The main tabs show the **ARR/CTRL** wordmark (the slash in the accent colour) on the left and your profile picture on the right as a rounded square, followed by the tab's name as a big headline. The profile picture gets a small accent square in its corner once one of your servers answers. Tapping it still opens the You page with servers, settings and About.
- **New back button.** Pushed screens (a movie, a series, a torrent, settings, a tool) have a square back button next to the title instead of a plain arrow. On movie and series pages it floats over the artwork.
- **Download speed is the star of Activity.** With qBittorrent set up, the Activity tab now opens with a big accent card showing the combined download speed in large type, with upload speed and free space underneath, and "Alternative limits on" in its corner while they're on.
- **Queue and torrent lists.** Rows are separated by thin lines and each one now shows its progress as a percentage on the right with a small square status dot: violet while downloading, seeding or checking, grey when paused, queued or stopped, red when something needs attention. Sizes, ETAs, speeds and ratios are shown in the mono font. Progress bars are thicker (6dp) with a dark track.
- **Posters.** Movie and series posters have 14dp rounded corners and a thin border. Titles under posters are a little bigger; years and episode counts are in the mono font.
- **More tab.** Each tool (Prowlarr, Bazarr, autobrr, Cleanuparr) shows how many servers are set up ("1 ON") or "OFF" with a status dot.
- **New bottom bar.** The floating tab bar is now a dark rounded rectangle with a thin border, sitting a little higher. The selected tab is a violet block with its icon and name; the other tabs show only their icon. On tablets the side rail uses the same colours.
- **New switches.** Every switch is now a rounded rectangle with a square-ish knob: violet when on, grey when off. They still work with TalkBack as switches.
- **Buttons, fields, chips and tabs.** Main buttons are violet with dark text; other buttons are dark with a thin border. Text fields are dark with a thin border that turns violet while you type. Filter chips and segmented buttons (Queue / Torrents / History, Movies / Episodes) fill with violet when selected. Rounded pill shapes are replaced by rounded rectangles.
- **Dialogs and sheets.** Every dialog and bottom sheet is dark grey with larger rounded corners and a thin border.
- **New lock screen.** The app lock shows a violet rounded-square lock badge, "VKNXWORKS · CTRL" and **Locked** in large type. The PIN is shown as small squares that fill in violet as you type. The keypad keys are larger rounded rectangles with the digits in the mono font, the OK key turns violet once your PIN is long enough, and **Use fingerprint** is an outlined violet button. How the lock works (PIN, fingerprint, timeouts, Forgot PIN) hasn't changed.
- **New You page.** A violet profile badge with ArrCtrl's name and your first server's address in the mono font at the top. Sections (Servers, About, Privacy and security, Notifications) are labelled in small mono capitals and grouped in dark cards with thin dividers. **Support ArrCtrl** is now a violet button at the bottom, with "GOOGLE-FREE · TELEMETRY-FREE · ARM64" and the version underneath.
- **Status and navigation bars** now use the app's background colour with light icons, edge to edge.
- **Home screen widgets** use the new dark colours and the violet accent.
- **Empty and error states** use a rounded-square icon badge, and a server that can't be reached shows as a dark card with a red status dot instead of a red block.

### Removed

- **Light, Follow system and Pure black themes, and "Use wallpaper colours".** Ctrl / Signal is dark only, so the **Appearance** section in Settings is gone. Your old choices are kept on the phone but no longer change anything. The widgets no longer follow your wallpaper colours either.
- **The frosted-glass blur** behind the tab bar (and the Haze library it needed); the bar is now a solid, slightly see-through dark surface.

## v1.2.6 (2026-10-22)

### Fixed

- **ArrCtrl now really asks to show notifications**: on Android 13 and later an app can only show notifications after you allow it. If notifications were on in ArrCtrl but Android's question had been missed or answered with no, the checks kept running and every notification (grabbed, imported, failed, needs attention, torrent done, health, disk space, server offline, download progress) was silently dropped. With notifications on, ArrCtrl now asks once by itself as soon as it's unlocked, and never again after that, so it doesn't nag on every start.
- **Turning notifications on always works**: once you'd said no twice, Android stops showing its question, and the **Notifications** switch did nothing at all when you tried to turn it on. It now opens ArrCtrl's notification settings in Android instead, and notifications switch on by themselves as soon as you allow them there and come back. The same happens if ArrCtrl's notifications are turned off in Android's settings.
- **Allow notifications asks first**: the **Allow notifications** row now shows Android's question when it still can, and only opens Android's notification settings when it can't. Coming back from there doesn't trigger the app lock.

### Changed

- **The Notifications switch shows the truth**: while Android blocks ArrCtrl's notifications, the switch shows as off with "Turned on, but Android is blocking ArrCtrl's notifications" under it, and the check interval, ntfy, events, servers, download progress and battery options are hidden until notifications are allowed again. Your choices are kept and come back as soon as you allow notifications.
- **Settings shows when notifications are blocked**: the **Notifications** row in Settings reads "Blocked by Android: tap to allow" instead of your check interval while notifications are on but can't be shown.

## v1.2.5 (2026-10-21)

### Fixed

- **Fingerprint unlock works again after you leave the app**: once you'd left ArrCtrl with the back gesture or by swiping home, the lock screen no longer asked for your fingerprint when you came back, and tapping **Use fingerprint** did nothing either; only the PIN worked until the app was force-closed. The fingerprint prompt was asked for while ArrCtrl was still coming back on screen, and the phone dropped it without answering, which left ArrCtrl waiting for an answer that never came. Now the prompt only opens once ArrCtrl is fully back on screen, a prompt that never answered can't block the next one, and the lock screen offers your fingerprint again every time you come back to it, not just the first time after it locked.

## v1.2.4 (2026-10-21)

### Fixed

- **Fingerprint unlock works again**: ArrCtrl didn't ask Android for permission to use the fingerprint sensor, so the phone always answered that no fingerprint was available and **Unlock with fingerprint** in the app lock settings could never be turned on. ArrCtrl now has that permission, so you can turn fingerprint unlock on (strong biometrics only, as before). The PIN keeps working as it did.

### Security

- **The alternative speed tile asks you to unlock the phone first**: tapping the qBittorrent alternative speed limits tile in Quick Settings on the phone's lock screen used to switch the limits on your servers straight away, so anyone holding your locked phone could do it. Now Android asks you to unlock the phone first and the tile switches them after that, like the tiles in the other Ctrl apps.
- **Sharing a torrent file to ArrCtrl only accepts files from other apps**: a specially written address (with a user number in front of ArrCtrl's own name, like `content://0@…`) could get past the check that keeps ArrCtrl from reading its own private files when another app "shares" them. The check now looks past that number, so only files offered by another app are accepted.

## v1.2.3 (2026-10-21)

### Changed

- **Use wallpaper colours** is the new name of the Dynamic colour switch in Settings › Appearance, with "Replaces the default colours with ones from your wallpaper" underneath, the same wording as in every Ctrl app
- All text is now in one place, ready for translations: release ages (like "3h" or "5d"), the IMDb, TMDB and Rotten Tomatoes ratings, "Title (year)", download and upload speeds, counts on the filter chips and the ntfy test message moved there too
- Dates on the Upcoming widget follow your phone's language and date format (for example "Friday 24 Oct" or "Freitag, 24. Okt.") instead of always using the English word order

### Fixed

- **Clear error messages everywhere**: when an action failed (grabbing a release, adding a movie or series, a torrent action, searching, Bazarr and Prowlarr actions and more), the message could be a raw technical error, or empty. It now uses the same clear wording as the connection test, such as "The API key was refused", "Server not found" or "The server didn't answer in time"
- Trying to change something while ArrCtrl is locked with sealed logins now says "ArrCtrl is locked. Unlock it and try again." instead of a technical error
- A file or link qBittorrent refuses now says "qBittorrent didn't accept this as a torrent", and a change that the server redirected to another address says that nothing was sent there
- A failed fingerprint prompt could show a technical error message instead of "Couldn't unlock with your fingerprint"

## v1.2.2 (2026-10-21)

### Changed

- **Settings moved to your profile picture**, the same as in every Ctrl app: the round button at the top right of every tab is now a profile picture (the series' person placeholder, since ArrCtrl has no account of its own) instead of a sliders icon. It still opens the page with your servers, **Settings** and **About**, which is now called **You** (before: "Account and settings") and starts with a card showing ArrCtrl and how many servers you've added. Nothing else moved: there was already no other way into Settings, and the More tab keeps its tools.
- The **Add a server** buttons on the empty Activity and Calendar tabs open the You page, as before.
- **README**: Getting started, notifications, the app lock and Support now say "tap your profile picture › …" and name the **You** page.

## v1.2.1 (2026-10-21)

### Changed

- **Hide in screenshots** and **Hide in recent apps** are now two separate switches in Settings › Privacy and security, both off by default, the same in every Ctrl app. **Hide in screenshots** keeps ArrCtrl out of screenshots and screen recordings (and blanks its preview in recent apps); **Hide in recent apps** only shows a blank card in the recent apps view, so screenshots still work. Until now ArrCtrl's preview in recent apps was always blank: it now shows the app unless you turn on **Hide in recent apps** (or the app lock). If you turned on the single switch in 1.2.0, both new switches start on
- **Always protected, whatever the switches say:** the server and import screens (API keys, passwords and pasted server settings), the lock screen and the PIN screens are never in screenshots or screen recordings, and with the app lock on the recent apps view always shows a blank card
- **Notifications moved into Settings**, between Appearance and Privacy and security, the same order as in the other Ctrl apps. The Account page keeps the Settings row
- **README**: the App lock section uses the same wording as the other Ctrl apps and describes the two switches

## v1.2.0 (2026-10-21)

The app lock: the same one as in every other Ctrl app, with its own PIN, optional fingerprint unlock and your API keys and passwords sealed while ArrCtrl is locked.

### New

- **App lock** (**Account › Settings › Privacy and security › App lock**, off until you turn it on). ArrCtrl asks for its own app PIN when you open it. The PIN needs at least 6 digits and is separate from your phone's; very obvious ones like 111111 or 123456 are refused. You choose it twice when turning the lock on
- **Unlock with fingerprint** (optional): only strong biometrics such as your fingerprint, not face unlock that only uses the camera, which a photo can sometimes fool. The PIN is still needed after the phone restarts and at least every 72 hours, the same as Android does for your screen lock
- **Lock again**: as soon as you leave the app (the default), after 1, 5 or 15 minutes or 1 hour away, or only when the app restarts. Picking a `.torrent` file, opening JellyCtrl or SeerrCtrl, a help link, ntfy, the share sheet or Android's notification and battery settings from ArrCtrl doesn't count as leaving, unless you stay away longer than 5 minutes
- **Change app PIN** asks for your current PIN first, and turning the app lock off asks for the PIN too
- **Forgot PIN?** on the lock screen removes your servers with their API keys and passwords, and what the widgets and notifications remembered, so you can add them again. Nothing changes on your servers
- **Hide in screenshots and recent apps** (Settings › Privacy and security, off by default): blocks screenshots and screen recordings everywhere in ArrCtrl. The server and import screens still always block them, and ArrCtrl's preview in recent apps stays blank as before

### Changed

- **Settings** now has a **Privacy and security** group under Appearance, the same as in the other Ctrl apps, and the Settings row on the Account page says "Appearance, privacy and app lock"
- **"Use wallpaper colours" is now "Dynamic colour"** ("Use colours from your wallpaper"), and the Theme and Dynamic colour rows have icons, like in the other Ctrl apps
- **Notifications with the app lock on:** background checks and instant notifications need to sign in while ArrCtrl is locked, so with notifications on your API keys and passwords stay encrypted with the Android Keystore only, as without the app lock, and notifications, widgets and the Alt. speed tile keep working. The Privacy and security group says so while it applies. Turn notifications off to keep the keys sealed with your PIN too
- **Widgets and the tile while locked (notifications off):** the widgets keep showing what they last loaded, and the Alt. speed tile shows "ArrCtrl is locked" and opens ArrCtrl when tapped. Both refresh again once you unlock
- **README**: new App lock section, and AdCtrl and MemoCtrl added to the Ctrl series table

### Security

- **Your API keys and passwords are sealed while ArrCtrl is locked** (with notifications off). They're also encrypted with a key that only exists in memory while ArrCtrl is unlocked and is wiped the moment it locks, together with qBittorrent's sign-in sessions. A locked ArrCtrl, or a copy of its files, can't sign in to your servers. While locked, none of ArrCtrl's screens are kept, so nothing can be read from them
- **The PIN can't be guessed off the phone.** It's never stored. It's stretched with 600,000 rounds of PBKDF2 and mixed with a secret held in the phone's secure hardware (StrongBox where available), so copying ArrCtrl's files to a computer isn't enough to try PINs there
- **Wrong PINs lock the screen**: after 5 tries you wait 30 seconds, doubling with every further 5 wrong tries up to 15 minutes. Restarting the app or the phone, or changing the clock, doesn't reset the wait
- **Fingerprint unlock can't be faked**: the fingerprint has to unlock a key in the phone's secure hardware, so a tampered "success" on a rooted phone doesn't open the app. Adding a new fingerprint turns fingerprint unlock off until you turn it on again with your PIN

## v1.1.1 (2026-10-20)

### Changed

- **64-bit ARM phones only.** ArrCtrl now ships only the 64-bit ARM (arm64-v8a) build that nearly every phone from the last several years uses, like every Ctrl app, so the download is smaller. Old 32-bit phones and x86 devices (emulators, some Chromebooks) are no longer supported.
- **README**: Requirements say 64-bit ARM phones only

## v1.1.0 (2026-10-20)

### Changed

- **Push notifications through ntfy only.** Instant notifications now always come through the [ntfy app](https://f-droid.org/packages/io.heckel.ntfy/), and other push apps can no longer be used. If you already used ntfy, nothing changes: your push address stays the same, so your servers don't need new settings. If you used another push app, ArrCtrl removes its registration there and, if ntfy is installed, registers with ntfy instead; your servers then need the new push address shown under **Notifications** (the README explains where each service takes it). Without ntfy, instant notifications are off until you install it. Background checks keep running either way
- **"Instant with UnifiedPush" is now "Instant with ntfy"**, and the texts on the Notifications screen talk about ntfy instead of "distributors"
- **ntfy isn't installed?** The Notifications screen now says so, with an **Install ntfy** button that opens ntfy on F-Droid. It checks again whenever you come back to the screen, so it updates as soon as ntfy is installed
- **ntfy battery warning**: with instant notifications on, the Notifications screen warns when ntfy is battery-restricted (Android can then cut its connection while the phone sleeps), and tapping it opens ntfy's App info so you can set its battery usage to Unrestricted
- **ntfy temporarily unavailable**: when ntfy reports that your ntfy server is down, the Instant with ntfy row says so. Your push address stays the same and wake-ups resume by themselves once the server is back
- **Why push couldn't be turned on**: if ntfy refuses to register ArrCtrl, the row now shows ntfy's reason instead of turning off silently
- **New QR scanner for Import servers.** **Scan QR** now opens ArrCtrl's own full-screen camera view instead of a separate scanner screen. It asks for the camera when it opens, reads the code on the phone with the open-source zxing-cpp decoder, and closes as soon as it has read your settings

### Privacy

- **De-Googled.** The push library ArrCtrl used is gone, along with the Google crypto library (Tink) it brought along, its built-in check for Google Play services and its references to Firebase. ArrCtrl now talks to ntfy directly. The old QR scanner, which was built on Google's ZXing library, is replaced too (see above). ArrCtrl contains no Google libraries or services and never contacts Google, and the app's texts no longer mention Google
- **README**: the Google-free line now reads "Google-free and de-Googled", notifications are described as ntfy-only with background checks as a fallback, and the ntfy setup steps are updated

## v1.0.4 (2026-10-20)

### Privacy

- **No more usage stats: ArrCtrl is now telemetry-free.** The optional anonymous usage stats are gone completely, along with the Usage stats setting and the one-time question. The app no longer contacts VKNXWorks' stats server at all, and the settings it used are deleted from your phone when you update. ArrCtrl now only talks to the servers you add (and your own push distributor, if you use instant notifications)

### Changed

- **README**: a Screenshots section (screenshots are coming soon), and a link preview image (`.github/assets/social-preview.png`) with ArrCtrl's icon, name and summary, for when the repo is shared on Reddit, Discord or elsewhere. It also gets a "Telemetry-free" badge and tag, and a Privacy section that lists exactly what ArrCtrl connects to, in place of the old Usage stats section

## v1.0.3 (2026-10-19)

### Changed

- **One About section in every Ctrl app**: Support, Report a bug, Source code and Licence (GPL-3.0), with the version underneath, at the bottom of the Account and settings page (tap your profile picture). The rows are in the same order, with the same wording and icons, as in the other Ctrl apps. Report a bug now reads "Found a problem or have an idea? Open an issue on GitHub", Source code shows the repository address, and the new Licence row opens the full GNU General Public License v3.0

## v1.0.2 (2026-10-19)

### Changed

- **Support ArrCtrl** under About on the Account and settings page (tap your profile picture) opens VKNXWorks' GitHub Sponsors page. It replaces the old "Support development" row: it now has a heart icon and reads "ArrCtrl is free and open source. Sponsor development on GitHub", the same as in the other Ctrl apps

## v1.0.1 (2026-10-19)

### Fixed

- **Play in JellyCtrl opens the right movie or episode.** JellyCtrl kept saying the movie or series wasn't in your Jellyfin library. ArrCtrl now sends JellyCtrl the title, year and every id it knows (TMDB, IMDb and, for series, TVDB), so JellyCtrl can find it however Jellyfin has it catalogued. Update JellyCtrl to 0.1.21 or newer as well
- **The Play in JellyCtrl button shows for every downloaded movie and episode**, also when Radarr or Sonarr has no TMDB or TVDB id for it

## v1.0.0 (2026-10-19)

ArrCtrl 1.0: everything that was planned is in. Movies and Series from Radarr and Sonarr, the Calendar, the Activity tab with your queues, torrents and history, Prowlarr, Bazarr, autobrr and Cleanuparr, System health, subtitles in any language, notifications (with instant push through your own ntfy server), home screen widgets and the Alt. speed tile.

### Changed

- **Play in JellyCtrl opens the movie or episode.** With JellyCtrl 0.1.20 or newer, the Play in JellyCtrl button on a movie page or in an episode's sheet opens that movie or episode in JellyCtrl, ready to play, instead of only starting the app. If the episode isn't in Jellyfin yet you land on the series; if the movie or series isn't there, JellyCtrl tells you. Older JellyCtrl versions still just open
- **Open in SeerrCtrl opens the movie or series.** With SeerrCtrl 1.4.7 or newer, the Open in SeerrCtrl button on a movie or series page opens that movie or series in SeerrCtrl instead of only starting the app
- **README:** the "early development" note is gone; it now says ArrCtrl 1.0 is complete and where to report bugs

## v0.9.1 (2026-10-19)

ArrCtrl is now completely Google-free. Nothing changes in how you use it.

### Privacy

- **Emoji no longer make ArrCtrl ask Google for a font.** A standard Android library inside the app asked Google Play services for a downloadable emoji font every time ArrCtrl started, which could make Google Play services fetch that font from Google. This lookup is now switched off: emoji are drawn with your phone's own emoji font. On phones without Google Play services nothing changes; on other phones, emoji can look slightly different if the phone's built-in emoji font is older.
- **Checked: ArrCtrl is Google-free.** It contains no Google Play services, Firebase, ML Kit, Google Cast or Play Core, and it doesn't load fonts or anything else from Google's servers. It also never switches server addresses by itself: it always uses the address you set up, and only you can change it.

### Changed

- **README: new Google-free line** under Requirements: works without Google Play services, contains no Google libraries that contact Google, and draws emoji with your phone's own emoji font.
- **README brought up to date with 0.9.0.** The feature list now also mentions the Radarr and Sonarr history on the Activity tab, importing all your servers at once by paste or QR code, the Play in JellyCtrl and Open in SeerrCtrl buttons, the light, dark and pure black themes with wallpaper colours, and that API keys and passwords are encrypted on your phone and kept out of screenshots and recent apps. It now points to **Account and settings** (the button at the top right) for notifications and usage stats, the "Notifications arrive late?" tips sit under Notifications, and a new paragraph lists everything ArrCtrl connects to besides your own servers. No change to the app itself

## v0.9.0 (2026-10-19)

Home screen widgets and a Quick Settings tile.

### New

- **Upcoming widget**: movies and episodes from all your Radarr and Sonarr servers for the next two weeks, grouped under Today, Tomorrow and the date. Episodes show their number, title and air time; movies show whether it's the cinema, digital or physical release. A coloured dot shows the state: amber for upcoming, red for out but missing, grey for unmonitored. Only monitored items are shown, and downloaded ones drop off
- **Downloads widget**: what's downloading right now, with a progress bar, percentage and time left for each, and the total qBittorrent download speed in the title. It uses the Radarr and Sonarr queues (so you see movie and episode names), or your qBittorrent torrents when there's no queue
- Both widgets can be resized, refresh every 30 minutes, when you open ArrCtrl and with their refresh button, and show when they were last updated. While something downloads, the Downloads widget refreshes every couple of minutes. Tapping a row opens the movie, series, Calendar or Activity tab in ArrCtrl
- Widgets follow ArrCtrl's amber colours in light and dark mode, or your wallpaper colours when "Use wallpaper colours" is on
- **Alt. speed tile** in Quick Settings: turns qBittorrent's alternative speed limits on or off for all your qBittorrent servers at once, like the button on the Torrents tab. It shows On, Off, "On for some servers", or when a server can't be reached. With no qBittorrent server it opens ArrCtrl instead, and long-pressing it opens the Torrents tab
- The tile updates straight away when you toggle alternative speed limits inside the app

## v0.8.2 (2026-10-19)

A security and privacy update: safer handling of shared .torrent files, redirects and certificates, less on the lock screen and in screenshots, and a fix for qBittorrent API keys.

### Security

- **Shared and opened .torrent files are checked before they're read.** ArrCtrl now only accepts .torrent files handed over by another app through Android's normal file sharing. `file://` paths and links into ArrCtrl's own storage are refused, so another app can no longer get ArrCtrl to read one of its own private files and send it to your qBittorrent. The file is read in small pieces and stops at 10 MB instead of being loaded whole first, it must actually look like a .torrent file, and its name is cleaned up before it's sent to qBittorrent
- **Nothing follows a redirect away from your server.** If a server or reverse proxy answers with a redirect to another address (another site, another port, or from https down to plain http), ArrCtrl no longer re-sends your qBittorrent password, an uploaded .torrent file or any other change there; the request stops with an error instead. API keys already never followed such redirects
- **qBittorrent's sign-in cookie stays with that server.** The session cookie is only accepted from, and only sent back to, the exact address you saved (same host and port), never to other ports on the same machine
- **Trusted certificates stay with their server.** A self-signed certificate you trust belongs to that exact address. If you change a server's address to another host or port, the old trust no longer applies and ArrCtrl asks you to review the new server's certificate
- **Imports show the certificate they trust.** When imported server settings include a certificate fingerprint, the preview shows it before you add them. Importing settings for a server you already have keeps its trusted certificate unless the import names a different one
- **No screenshots of API keys.** The add/edit server screen and the Import screen now block screenshots and screen recording, and pasted import text (which holds keys and passwords) is no longer kept in Android's saved app state
- **Hidden in recent apps.** ArrCtrl's preview in the recent-apps screen is now blank, so your servers, downloads and keys don't show there
- **Less on the lock screen.** On a locked phone, notifications now show only the kind of event (for example "Downloaded" or "Health warnings") and the active-downloads notification only the count and speed, never movie, series, torrent or server names, unless you've allowed sensitive notification content on the lock screen in Android's settings
- **"Can't reach" notifications no longer show raw errors.** When qBittorrent can't be reached, the notification gives a plain reason (for example "Connection refused") instead of the technical error, which could include the server's address
- **Health links open only web pages.** Links in System health come from your servers; ArrCtrl now only opens them if they're normal http(s) web links
- **Push address copied privately.** Copying the push address, ntfy server or topic marks it as sensitive, so Android doesn't show it in the clipboard preview
- **Usage stats switched off means nothing more is sent.** Turning usage stats off now also throws away any event that was still waiting to be sent, and the next session after switching back on starts fresh
- **Images from a removed server are cleared.** Removing a server also clears ArrCtrl's cached posters and fanart

### Fixed

- **qBittorrent API keys now work.** ArrCtrl sent the API key in a header qBittorrent doesn't read, so signing in with an API key failed. It now uses the `Authorization: Bearer` header qBittorrent expects (qBittorrent 5.2 or newer); the help text under the field says which versions support keys

### Changed

- **"Not encrypted (HTTP)" in the server list.** Servers you reach over plain http now say so in Account → Servers and in the Import preview, not only on the edit screen
- **All Ctrl apps in the README.** The README's Ctrl series table now lists all 14 apps. New in the table: [PaperCtrl](https://github.com/VoidedKN0X/PaperCtrl) (scan and browse documents on Paperless-ngx), [PrintCtrl](https://github.com/VoidedKN0X/PrintCtrl) (Bambu Lab printers through Bambuddy, and Spoolman spools), [ProxCtrl](https://github.com/VoidedKN0X/ProxCtrl) (manage your Proxmox VE server) and [TrueCtrl](https://github.com/VoidedKN0X/TrueCtrl) (monitor and manage your TrueNAS server). Every app in the table is also in the [CtrlF-Droid repo](https://voidedkn0x.github.io/CtrlF-Droid/) for automatic updates. No change to the app itself.
- The README now says API keys need qBittorrent 5.2 or newer

## v0.8.1 (2026-10-19)

### New

- **Optional anonymous usage stats.** After you add your first server, ArrCtrl asks once whether you'd like to share anonymous usage stats. Nothing is sent unless you tap **Share stats**, and you can switch it on or off any time in **Account → Settings → Usage stats**
- **What's shared:** which screens you open (for example "Movies", "Movie", "Activity" or "Prowlarr", never which movie, series, torrent or server), when you add a movie, series or torrent, start a search or grab a release and which kind of service did it (Radarr, Sonarr, Prowlarr or qBittorrent), the app version, Android version, phone model, language, phone or tablet, your theme, and whether notifications are on
- **What's never shared:** your server addresses, API keys, usernames, passwords, which movies, series, releases or torrents, what you search for, or any ID that follows you between sessions. Each session gets a new random ID, and stats from before and after you switch them off and on again aren't linked
- **Where it goes:** to VKNXWorks' own self-hosted server (Aptabase), not to Google or any analytics company. Builds you make from source can't send stats at all, and the setting doesn't appear in them

### Changed

- The README has a new **Usage stats** section listing exactly what's collected

## v0.8.0 (2026-10-19)

Notifications, and subtitles in any language for every movie and episode.

### New

- **Notifications**, under Account (the profile button) → Notifications. They're off until you turn them on, and Android asks for permission the first time. ArrCtrl checks your servers itself; nothing goes through Google, Firebase or Play Services
- **Choose what you're told about**: downloaded and imported, download failed, needs attention (for example a download that can't be imported automatically), health warnings, low disk space (using the threshold from System health) and servers that stop answering are on by default; grabbed and torrent finished can be turned on. Each kind is also its own channel in Android's notification settings, so you can change its sound or silence it there
- **Choose which servers** notify you, one switch per server
- **Background checks** every 15 minutes, 30 minutes (the default), hour or 3 hours, or only when woken by push. **Check now** checks straight away and the screen shows when the last check ran
- **Instant notifications with UnifiedPush**: with a distributor app such as ntfy, your servers wake ArrCtrl the moment something happens and ArrCtrl checks and notifies you. The app shows the push address to give your servers, already split into the ntfy server and topic (tap to copy, or share it), and **Send a test wake-up** to try it. The message is only a wake-up call; its content is ignored. The README has step-by-step setup for Radarr, Sonarr, Prowlarr, Bazarr, autobrr, Cleanuparr and qBittorrent
- **Active downloads**: an optional quiet, ongoing notification with what's downloading, how far along it is and the total speed. Off by default; it updates about once a minute while something downloads and disappears when nothing does
- **Battery**: the Notifications screen shows whether Android is holding ArrCtrl back to save battery and lets you lift that, with a shortcut to the app settings for phones (such as OPPO/ColorOS, Xiaomi and Samsung) that also need background activity allowed there
- Tapping a notification opens the movie or series it's about, the Activity tab, or System health. When one check finds lots of one kind at once, they're bundled into a single notification
- The first check after turning notifications on only notes what's already there, so you aren't flooded with old events
- **Subtitles on movie pages**: when Bazarr has the movie, a Subtitles section shows which subtitle languages it has and which are missing. Tap it for the full subtitles screen
- **Subtitles for episodes**: a Subtitles button in an episode's sheet (for downloaded episodes) opens the same screen
- **The subtitles screen** lists every subtitle with its language, whether it's hearing impaired or forced, and whether it's a separate file (with name and size) or inside the video. From there you can:
  - **Search another language**: any language Bazarr knows, even one that isn't in the languages profile, optionally hearing impaired or forced. Your enabled languages are listed first, with all languages a tap away and a search box
  - Tap a missing language to search for just that one
  - **Search manually** to pick a subtitle yourself
  - **Change the languages profile** (for an episode, it applies to the whole series)
  - **Delete** a subtitle file you don't want (subtitles inside the video can't be deleted)
- **Subtitles on series pages**: the series' languages profile, with a button to change it, and a search for all its missing subtitles
- ArrCtrl finds the right Bazarr by itself when you have more than one, by checking the IMDb or TVDB id

## v0.7.1 (2026-10-19)

Bazarr fixes, and you can now choose which subtitle languages Bazarr gets.

### New

- **Change subtitle languages** for a movie or a series. Tap a wanted item in Bazarr and choose **Change languages**, or use the languages button at the top of a manual subtitle search. Pick any of the languages profiles you've set up in Bazarr (each shows the languages in it, and whether they're hearing impaired or forced), or None to stop downloading subtitles for it. For episodes, the profile applies to the whole series, as it does in Bazarr. Bazarr then works out again what's missing, and a manual search runs again in the new languages
- **Language filter** in manual subtitle search: when results come in more than one language, chips at the top show just one language at a time
- **Reset throttled providers** from the Providers tab, so Bazarr uses them again straight away instead of waiting for the retry time

### Fixed

- The Bazarr Providers tab showed every working provider as failing, with a warning sign and "Good · retry -". Working providers now show a tick and "Working", throttled ones show a warning with the reason and when Bazarr will retry, problems are listed first, and the top shows how many providers are working. Pull down to refresh

## v0.7.0 (2026-10-19)

The More tab comes alive: Prowlarr, Bazarr, autobrr and Cleanuparr each get their own screen, and System health shows every warning from every server in one place.

### New

- **Prowlarr: indexers.** Every indexer with its protocol, privacy (public, semi-private or private) and priority, plus a summary of how many are enabled and how many are failing. Failing indexers show since when, or until when Prowlarr has paused them after repeated failures
- **Prowlarr: enable, disable and test.** Switch an indexer on or off with its toggle, or test it from its menu; a failed test shows Prowlarr's reasons
- **Prowlarr: search.** Search all your indexers at once. Results show the indexer, size, age, seeders and peers, categories and grab count. Tap one to send it to the download client set up in Prowlarr (the app warns that Radarr and Sonarr won't import it automatically)
- **Prowlarr: stats.** Queries, grabs and failures for each indexer, with the average response time
- **Bazarr: wanted.** Missing subtitles for movies and episodes, with the languages that are missing. Search one automatically, search a whole series, or search everything that's wanted at once
- **Bazarr: manual subtitle search.** See every subtitle your providers offer, with its score, language, provider, whether it's hearing impaired or forced, and what does or doesn't match your file. Tap one to download it
- **Bazarr: history** of downloaded subtitles with their language, provider and score, and **providers** that are throttled or failing, with when Bazarr will retry them
- **autobrr: stats** for releases seen, pushed, rejected and failed
- **autobrr: releases.** The latest announced releases with their indexer, size, which filter caught them and what happened: approved or rejected by the filter, pushed, rejected by the download client, or failed to push. Load older ones at the bottom
- **autobrr: filters.** Turn each filter on or off with its toggle
- **autobrr: IRC.** Each network and channel, whether it's connected and being monitored, and when the last announce came in. autobrr's IRC passwords are never read or shown
- **Cleanuparr: stats** for the last 24 hours, 7 days or 30 days: downloads removed, strikes given, downloads that recovered and jobs that ran fine
- **Cleanuparr: connections** to your download clients and *arr apps, with any that can't be reached shown in red
- **Cleanuparr: jobs** with when each last ran and runs next. **Run now** starts a job once straight away (Seeker can't be started by hand, so it has no button)
- **Cleanuparr: recent strikes**, with strikes from dry runs marked, and the **event log**, with older events at the bottom
- **System health** (the Health row in More): warnings from Radarr, Sonarr and Prowlarr, Bazarr's health checks, autobrr IRC networks or channels that are down, Cleanuparr download clients it can't reach, and qBittorrent servers that don't respond. Servers that are fine say so; the count of problems is at the top
- **Disk space** for every Radarr and Sonarr root folder and drive, as a bar with free and total space. Drives below your warning threshold are flagged; set the threshold from 5% to 25% (10% by default)
- With more than one server of a kind, chips at the top of each tool switch between them
- Tools you haven't added a server for take you straight to adding one

### Changed

- The More tab no longer shows a "connected" line under each tool; tools without a server now offer to add one

## v0.6.0 (2026-10-19)

The Calendar tab, and a fix for the selection bar in Movies and Series.

### New

- **Calendar** with upcoming movies from Radarr and episodes from Sonarr, from all your servers, in one place
- **Agenda view** (the default): day by day from today, with "Today", "Tomorrow" and the date as headings. Load the next four weeks at a time, or go back a week at a time to see what aired recently
- **Month view**: a month grid with a dot for every movie or episode on that day (and "+n" when there are more than three). Tap a day to list it underneath; move between months with the arrows. The week starts on your phone's first day of the week
- **Colours** show at a glance what you have: downloaded, missing (aired or released and not downloaded yet), upcoming, or unmonitored. A legend at the top explains them
- **Episodes** show their air time in your time zone, the episode number and title, and whether it's a premiere or a finale
- **Movies** show which release falls on that day: cinema, digital or physical. A cinema date in the past doesn't count as missing, since the movie can't be downloaded yet
- **Filters** for movies, series or both, and for monitored items only (on by default). The view and filters are remembered
- **Today** button to jump back, and pull to refresh
- Tap an episode to open its season, or a movie to open its page
- One server that can't be reached shows a red card; the others still fill the calendar

### Fixed

- When you selected movies or series with a long-press, "1 selected" wrapped over three lines because the bar had too many buttons. The count now stays on one line: monitor, unmonitor, search and delete are buttons, and select all and change quality profile moved to the ⋮ menu

## v0.5.0 (2026-10-19)

The Series tab: your Sonarr library, down to every season and episode.

### New

- **Series library** with posters in a grid, or a list with network, number of seasons, size and quality profile. Grid or list is remembered
- **Episode progress** on every series, like 18/24, with a bar that shows complete series, series still missing episodes, ended series with gaps, and unmonitored series in different colours
- **Search, filter and sort**: filter by monitored, unmonitored, continuing, ended, missing episodes or downloading; sort by title, year, date added, next airing, last aired, size or how many episodes you have, in either direction (remembered too)
- **Several Sonarr servers** (an anime one, say): switch with the chips at the top
- **Series page** with backdrop, poster, year, network, runtime, certificate, genres, rating, status, progress and when the next episode airs
- **Seasons** with their own progress (downloaded of aired episodes) and size. Tap the bookmark to monitor or unmonitor a season; tap the season to open it
- **Season page** with every episode, its air date and whether it's downloaded, downloading, missing or not aired yet. Monitor or unmonitor single episodes, or every episode in the season at once. Search the whole season (Sonarr looks for a season pack first), or open **interactive season search** to see and grab season packs and single episodes yourself
- **Episode details**: overview, air date, runtime, absolute number, and the file's quality (and whether an upgrade is still wanted), size, video and audio, subtitles, release group and format score. Search for the episode, run an interactive search, monitor or unmonitor it, or delete its file
- **Series settings**: monitored, quality profile, series type (standard, daily or anime), season folders, root folder (choose whether the files move too) and tags
- **Search all monitored episodes**, **refresh**, and **rename** with a preview of every new file name
- **History** for the series, with the episode each event was for
- **Delete a series**, optionally with all its files and an import list exclusion
- **Add series**: search by title or `tvdb:` id, then pick the quality profile, root folder (with free space), which episodes to monitor (all, future, missing, existing, recent, pilot, first season, last season or none), series type, season folders and tags, and whether to start searching for missing episodes and for upgrades straight away. Series already in your library are marked and open their page
- **Select several series** (long-press) to monitor or unmonitor them, change their quality profile, search them or delete them
- **Play in JellyCtrl** on downloaded episodes and **Open in SeerrCtrl** on series, when those apps are installed (for now they open the app)
- Posters and backdrops come from your Sonarr server, through the same connection as everything else

## v0.4.0 (2026-10-19)

The Movies tab: your whole Radarr library, with everything you need to manage it from your phone.

### New

- **Movie library** with posters in a grid, or a compact list with size and quality profile. The choice is remembered
- **Status badges** on every movie: downloading, downloaded, missing, in cinemas or announced, plus a marker for unmonitored movies
- **Search, filter and sort** the library: filter by monitored, unmonitored, missing, downloaded or downloading; sort by title, year, date added, release date, size on disk or rating, in either direction (remembered too)
- **Several Radarr servers** (a 4K one, say): switch between them with the chips at the top
- **Movie page** with the backdrop, poster, year, runtime, rating certificate, genres, IMDb, TMDB and Rotten Tomatoes scores, and the overview
- **Change settings per movie**: monitored on or off, quality profile, minimum availability, root folder (choose whether the files move too) and tags
- **File details**: quality (and whether an upgrade is still wanted), size, video and audio codecs, resolution and HDR, audio languages, subtitles, release group, edition and format score. Delete just the file if you want
- **Release dates** (cinema, digital, physical) and the movie's own history (grabbed, imported, failed, deleted, renamed)
- **Automatic search**, **refresh** and **rename** (see the new file name before applying it) from the movie page
- **Interactive search**: every release your indexers find, with quality, format score and formats, indexer, size, age, seeders and leechers, languages and the reasons Radarr would reject it. Sort by best match, seeders, size, newest or format score, hide rejected releases, and tap one to send it to your download client. Grabbing a rejected release asks first
- **Delete a movie**, optionally with its files and an import list exclusion so it doesn't come back
- **Add movies**: search by title, `imdb:` id or `tmdb:` id, then pick the quality profile, root folder (with free space), what to monitor (the movie, the movie and its collection, or nothing), minimum availability and tags, and whether to start searching straight away. Movies already in your library are marked and open their page
- **Select several movies** (long-press) to monitor or unmonitor them, change their quality profile, search for them or delete them in one go
- **Play in JellyCtrl** for downloaded movies and **Open in SeerrCtrl**, shown when those apps are installed. For now they open the app; they'll jump straight to the movie once JellyCtrl and SeerrCtrl support ArrCtrl's links
- **Posters and backdrops come from your Radarr server** (its own resized copies), not from TMDB, and use the same connection as everything else, including a trusted self-signed certificate. Movies found in Add movie have no poster until they're in Radarr

## v0.3.0 (2026-10-19)

The Activity tab now works: your Radarr and Sonarr queue, your qBittorrent torrents and your download history, all in one place.

### New

- **Queue**: everything Radarr and Sonarr are downloading, from all your servers in one list. Each item shows the movie or episode, progress, size, time left, quality and status (downloading, queued, paused, waiting to import, import blocked, failed and more). Items with a problem are listed first, in red, with the reason from Radarr or Sonarr (for example "No files found are eligible for import")
- **Queue details**: tap an item for the release name, client, indexer, protocol, path and every message about it
- **Remove from the queue**, with the same choices as the web UI: also remove it from the download client, add the release to the blocklist, and (when blocklisting) don't search for a replacement
- **Manual import** for downloads stuck on "import blocked" or "waiting to import": see the files found, what Radarr or Sonarr matched them to, and why any were rejected. Tap a file's match to choose a different movie, or a different series and episodes. Files that are matched and have no problems are selected for you; importing files with problems asks first
- **Torrents**: every torrent from qBittorrent with progress, state, size, time left, download and upload speed, ratio, seeds and peers, category and tags. Filters for downloading, seeding, stopped and errored, with counts
- **Torrent actions**: long-press a torrent (or use the menu on its page) to start or stop it, force start, recheck, change its category or tags, move it in the queue, set its own download and upload limits, or delete it with or without its files
- **Torrent page**: tap a torrent for live progress and speeds, plus tabs for info (path, downloaded and uploaded, limits, times, pieces, hash), files (tap a file to set its priority, including "don't download"), trackers with their status and counts, and connected peers
- **Speeds at the top** of the Activity tab: the total download and upload speed of your qBittorrent servers, with a button to turn the alternative speed limits on or off
- **Add torrents** from a magnet link (or several at once) or a .torrent file, with a choice of category, which qBittorrent server (when you have more than one), and whether to add them stopped
- **Open magnet links and .torrent files with ArrCtrl**, from your browser, file manager or the share sheet. ArrCtrl can be the default app for magnet links
- **History**: grabbed, imported, failed, deleted, renamed and ignored events from all Radarr and Sonarr servers, newest first, with filters and "load more". Failed events show the reason
- **Pull to refresh** on every list. The torrents update every 2 seconds and the queue every 5 while you're looking at them; nothing is checked in the background
- **One server down doesn't stop the rest**: an unreachable server shows a red card with the reason at the top, and the other servers' items still show
- Works with qBittorrent 4.x (pause and resume) and 5.x (stop and start)

### Changed

- The Activity tab shows what's there instead of a placeholder, and switches between Queue, Torrents and History when you have both Radarr or Sonarr and qBittorrent

## v0.2.0 (2026-10-19)

You can now add your servers. Every service ArrCtrl supports can be set up and tested; the screens that use them arrive in the next updates, starting with Activity.

### New

- **Add servers** from the button at the top right of any tab → **Add a server**, then pick Radarr, Sonarr, qBittorrent, Prowlarr, Bazarr, autobrr or Cleanuparr. Each takes a name, an address and an API key. The form shows where to find the key in that service's web UI
- **qBittorrent** signs in with your Web UI username and password, or with an API key on recent qBittorrent versions (Web API 2.14.1 or newer)
- **More than one of each service**, e.g. a second Radarr for 4K. Give each its own name
- **Test before you save.** The test tells you exactly what's wrong: server not found, connection refused, no answer in time, API key refused, wrong username or password, qBittorrent blocking the phone after too many failed sign-ins, an untrusted or changed certificate, or the wrong service at that address (it names Radarr when you pointed Sonarr at Radarr's port). When it works, it shows the service's version. You can still save a server that doesn't pass, to fix it later
- **Self-signed certificates** are trusted per server: tap **Review certificate**, compare the SHA-256 fingerprint and tap **Trust**. ArrCtrl then accepts exactly that certificate from that server and nothing else, and warns you if it ever changes. A trusted certificate can be forgotten from the server's page. There is no setting to trust every certificate
- **Import all your servers at once** by pasting a JSON block or scanning it as a QR code, instead of typing every API key on your phone. You see what will be added before anything is saved. Servers that are already saved with the same address are updated, not duplicated. The format is in the README
- **Live status in the Servers list**: every server is checked when you open it, with a tick or a warning and the reason
- **Edit or remove** a server by tapping it. Removing only deletes it from the phone
- **Tabs offer to add the server they need**: Movies offers Radarr, Series offers Sonarr, and Calendar and Activity take you to the Servers list. Once a server is added, the tab says so and what comes next. The tools in More open the add form for their service
- Addresses are tidied up for you: a trailing slash is removed, and without `http://` or `https://`, IP addresses and local names (like `nas.lan`) get `http://` and anything else `https://`. Paths for servers behind a reverse proxy (`https://example.com/radarr`) are kept
- A note under the address when a server uses plain HTTP, since the API key is then sent unencrypted

### Security

- API keys and passwords are stored encrypted with a key held in the phone's secure hardware (Android Keystore), and are never included in backups or transfers to a new phone
- An API key is only ever sent to its own server: it never follows a redirect to another site, and never drops from https to plain http
- API keys and passwords typed into the form aren't kept in Android's saved app state
- The camera is only used for scanning a server QR code, and only asked for when you tap **Scan QR**

## v0.1.0 (2026-10-18)

The first build of ArrCtrl: the app's frame, ready for your servers. Nothing connects to a server yet; adding Radarr, Sonarr, qBittorrent and the rest comes in the next update.

### New

- **Five tabs** in a floating bar at the bottom: Movies, Series, Calendar, Activity and More. On tablets and unfolded foldables they move to a rail on the side
- **Movies, Series, Calendar and Activity** each explain what will show there once the matching server is added
- **More** lists the tools that will live there (Prowlarr, Bazarr, autobrr, Cleanuparr and system health), each greyed out until its server is set up
- **Account and settings** opens from the button at the top right of every tab (there is no separate tab for it). It lists the seven supported servers, links to settings, and has an About section with the version, the source code, the bug tracker and a link to support development on GitHub Sponsors
- **Appearance settings**: follow the system theme, or pick dark, light or pure black (for OLED screens)
- **Amber accent** by default, with a **Use wallpaper colours** switch that swaps it for Material You colours from your wallpaper
- **Same look as the other Ctrl apps**: Manrope type, the Graphite dark theme and a frosted-glass tab bar
- Needs Android 13 or newer
