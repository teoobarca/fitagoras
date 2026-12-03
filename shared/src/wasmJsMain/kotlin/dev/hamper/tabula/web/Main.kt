@file:OptIn(ExperimentalWasmJsInterop::class)

package dev.hamper.tabula.web

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.window.ComposeViewport
import dev.hamper.tabula.App
import dev.hamper.tabula.AppState
import dev.hamper.tabula.Env
import dev.hamper.tabula.Nav
import dev.hamper.tabula.Tabula
import dev.hamper.tabula.compat.SystemBack
import dev.hamper.tabula.platform.LocalPlatform
import dev.hamper.tabula.platform.LocalStorageStateFile
import dev.hamper.tabula.platform.WebPlatform
import dev.hamper.tabula.platform.preloadRest
import dev.hamper.tabula.platform.preloadWeb
import dev.hamper.tabula.screens.ClipHost
import dev.hamper.tabula.screens.ClipLibrary
import dev.hamper.tabula.tutor.LocalTutor
import dev.hamper.tabula.tutor.WebTutor
import dev.hamper.tabula.ui.SfxPlayer
import dev.hamper.tabula.ui.Sounds
import dev.hamper.tabula.ui.T
import dev.hamper.tabula.ui.TabulaTheme
import dev.hamper.tabula.ui.AppWidth
import dev.hamper.tabula.ui.around
import dev.hamper.tabula.ui.aroundLine
import kotlinx.browser.document
import kotlinx.browser.localStorage
import kotlinx.browser.window
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

private fun reducedMotion(): Boolean = js("window.matchMedia('(prefers-reduced-motion: reduce)').matches")

/** The version the build script writes into index.html's meta "fitagoras-version" (scripts/web.sh), else "web". */
private fun version(): String = document.querySelector("meta[name=fitagoras-version]")?.getAttribute("content") ?: "web"

/**
 * The web's own clip key, which scripts/web.sh writes into index.html's meta "fitagoras-clips" from secrets.properties
 * (clipsWebToken). Public by design, like the APK's: the server opens only lecture clips with it and can swap it on its
 * own. Without it (a development build) clips are read as captions.
 */
/**
 * `?tutor=ukazka`: Pytagoras without the network, answering from fixed texts (tutor/Ukazka.kt), for the browser check
 * of the photo flow (scripts/web-check.py); nothing is sent anywhere. `?tutor=ukazka-otocena`: its first reading calls the
 * photo turned, so the photo is turned in the browser and read again.
 */
private val webTutor: dev.hamper.tabula.tutor.TutorSluzba by lazy {
    // only on this machine's own server (the check's): on the public site the address cannot turn the real Pytagoras off
    if ("tutor=ukazka" in window.location.search && window.location.hostname in setOf("127.0.0.1", "localhost")) dev.hamper.tabula.tutor.UkazkovyTutor("", vyvojar = false, otocena = "tutor=ukazka-otocena" in window.location.search) else WebTutor
}

private fun clipKey(): String = document.querySelector("meta[name=fitagoras-clips]")?.getAttribute("content").orEmpty()

/**
 * FITagoras in the browser: the same screens and progress document as the phone (docs/KMP.md, "The web"). Lecture
 * clips play in a <video> under the canvas (WebClipPlayer); there are no statistics, reports, reminders, widget or
 * in-app updates; the tutor signs in by a pasted address (tutor/WebTutor).
 */
fun main() {
    // the system's "reduce motion" (iOS, Android, macOS settings reach the page as prefers-reduced-motion), as calm() reads it on Android
    dev.hamper.tabula.ui.SystemovyPohyb.obmedzeny = { runCatching { reducedMotion() }.getOrDefault(false) }
    MainScope().launch {
        try {
            start()
        } catch (e: Throwable) {
            // before the first frame the splash says it in words, with "Skúsiť znova" (resources/web.js)
            jsFailed(e.toString())
            throw e
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
private suspend fun start() {
    Env.install(debug = false, clipsGuestToken = clipKey(), versionName = version())
    preloadWeb()
    ClipLibrary.load()
    // the sounds play through Web Audio, from the app's own files next to index.html (zvuky/)
    Sounds.player = SfxPlayer { s -> jsPlay(s.file, s.gain.toDouble()) }
    val store = Tabula.store { LocalStorageStateFile() }
    // the photos of a timed test outlive a reload (state/Odkladisko.kt)
    dev.hamper.tabula.state.Odkladisko.aktualne = WebOdkladisko
    val app = AppState()
    // a timed test still running comes back on top of whatever the address says (a reload, a tab the browser dropped)
    // this tab's own run: handing it in removes only that one (another tab may have started one since)
    var myMock = if (restoreMock(app)) localStorage.getItem(MOCK) else null
    if (myMock != null) app.open("mockrun", store)
    else window.location.hash.removePrefix("#").takeIf { it.isNotEmpty() }?.let { app.open(jsDecodeRoute(it), store) }
    // the browser's back (the iOS edge swipe, Android's back) is the app's back: a lesson's own handler first,
    // then one screen down; on the home screen it does nothing rather than leave the app
    jsOnBack { if (!SystemBack.press()) app.pop() }
    jsOnRoute { app.open(it, store) }
    // one dp is one CSS pixel here (Compose takes the device pixel ratio as its density)
    jsColumn(AppWidth.value.toDouble())
    ComposeViewport(document.getElementById("app")!!) {
        val clips = remember {
            val player = WebClipPlayer()
            lateinit var host: ClipHost
            // fullscreen: the browser's (the iPhone's own player, with the captions as a text track), and the app's layer
            host = ClipHost(player, onPip = player::pip, onFull = { on -> if (on) player.captions(host.clip, host.captions); player.full(on) }, canPip = player.canPip, fullOnTurn = player.phone)
            player.onFullExit = { host.goFull(false) }
            host
        }
        TabulaTheme(store.theme) {
            // the page under the app and the browser's bars take the app's background, light or dark; a window wider
            // than the app's column the tone around it (ui/AppColumn.kt), as the splash had them (index.html)
            val c = T.c
            SideEffect { jsChrome(css(c.bg), css(c.around), css(c.aroundLine)) }
            CompositionLocalProvider(LocalPlatform provides WebPlatform, LocalTutor provides webTutor) {
                App(app, store, clips,
                    { myMock = app.mockPaper?.let { "$it ${app.mockEnd}" }?.also { localStorage.setItem(MOCK, it) } },
                    { if (localStorage.getItem(MOCK) == myMock) localStorage.removeItem(MOCK); myMock = null })
            }
            // the photos of the timed test that was on come back from IndexedDB; a test handed in but not graded yet
            // opens its grading (the clock of a running one came back from localStorage above)
            LaunchedEffect(Unit) { app.resumeMock(store, run = false) }
            // the screen on top stays in the address, so a reload or a later visit comes back to it (web.js route)
            LaunchedEffect(Unit) { snapshotFlow { routeOf(app.stack.lastOrNull()) }.collect { jsRoute(it) } }
            // the splash (index.html) fades out only once the first screen is drawn, so nothing blinks between them
            LaunchedEffect(Unit) { withFrameNanos {}; withFrameNanos {}; jsReady() }
        }
    }
    preloadRest()
    // ask the browser to keep this site's storage (Safari grants it to an app on the home screen)
    runCatching { jsPersist() }
}

/** A colour as CSS writes it, "#rrggbb". */
private fun css(c: androidx.compose.ui.graphics.Color): String = "#" + (c.toArgb() and 0xFFFFFF).toString(16).padStart(6, '0')

/** The timed test that is on: "<paper> <end>", written at its start, removed when it is handed in (App's mock hooks). */
private const val MOCK = "fitest.mock"

/**
 * The timed test left running before this page load, back in [app] with its end: the clock is the wall clock
 * (compat/SystemClock), so the time away counts. One left on for half a day is dropped rather than resumed at 0:00.
 */
private fun restoreMock(app: AppState): Boolean {
    val saved = localStorage.getItem(MOCK) ?: return false
    val paper = saved.substringBeforeLast(' ')
    val end = saved.substringAfterLast(' ').toLongOrNull()
    if (end == null || dev.hamper.tabula.compat.SystemClock.elapsedRealtime() > end + 12 * 3_600_000L || runCatching { dev.hamper.tabula.screens.paperById(paper) }.isFailure) {
        localStorage.removeItem(MOCK)
        return false
    }
    app.mockPaper = paper
    app.mockEnd = end
    return true
}

/**
 * The route ([AppState.open]) that opens [top] again: the screens worth coming back to after a reload. A screen without
 * a route of its own (a timed test, a round's end) gives the home.
 */
private fun routeOf(top: Nav?): String = when (top) {
    // the series picks its problem again: a reload does not bring back the same numbers
    is Nav.Series -> if (top.warm) "rozcvicka" else "seria"
    is Nav.Item -> top.route + if (top.write) ":papier" else ""
    is Nav.Template -> "gen:${top.gen}"
    is Nav.Paper -> "paper:${top.paper}:${top.n}"
    is Nav.TestProblem -> "priklad:${top.n}"
    is Nav.TestItems -> "teoria:${top.n}:${top.kind}"
    is Nav.Library -> "library:${top.section}"
    Nav.CardsStart -> "karticky"
    is Nav.Cards -> "karticky:${top.scope}"
    Nav.Practice -> "cvicenia"
    Nav.Topics -> "temy"
    Nav.Settings -> "settings"
    Nav.Gem -> "gem"
    Nav.Counter -> "counter"
    else -> ""
}
