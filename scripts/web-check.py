# The web app's check before an upload (docs/KMP.md, "The web"): serves build/web/ from this machine and walks the
# basic path a student takes, in WebKit as an iPhone and in Chromium as an Android phone. Exit code 0 only when all of
# it holds:
#   - the splash shows while loading and goes once the first screen is drawn;
#   - the home offers the warm-up before the first estimate and Kartičky, and the test's name opens the page of its
#     format; Kartičky opens its start (today's round, a whole topic, the test's cards), a fill-in card fills its blanks
#     in, a typed value is judged; the warm-up opens a problem,
#     "Neviem" opens its solution and the next problem comes without the home;
#   - the address keeps the warm-up, a reload comes back into it, and the browser's back leaves it for the home; a link
#     to a problem of the test opens it, back leaves it and stays home;
#   - the progress survives the reload (localStorage);
#   - a problem offers the photo of the whole solution first (DML and, since 1. 12., LA1); with Pytagoras's offline
#     stand-in (?tutor=ukazka) the photo gets a verdict with points, its reading collapsed, a mark on the photo opens its
#     deduction, and "Zadať výsledky" opens the first part with its keypad; the photographed problem changes its part's
#     state on the test's problem ("Ešte si nepočítal" to "Ide ti", with its points), and a part ticked off there shows
#     as the student's own mark and stays after a reload;
#   - a photo taken during the timed test is kept in IndexedDB: a reload brings the run back with it, after the hand-in it
#     waits for its grading, a reload during the grading opens it again and grades it, leaving leaves nothing behind;
#   - offline, a second visit opens from the service worker;
#   - the console has no errors (beyond the known ones below) and nothing is fetched from another host;
#   - the whole test on time starts at its full time and counts down, keeps the time across a switch to another tab, a
#     reload and a closed tab (on a fake clock moved forward meanwhile), and is gone once handed in;
#   - a lecture clip plays in its frame: the <video> really plays (time runs, a frame decoded), lies exactly
#     on its frame in the canvas also after the captions scroll and the window changes size, the time under it runs
#     with it, fullscreen and back work, leaving the step hides and pauses it, and offline the captions stay with a
#     sentence over the frame instead of the picture (light and dark, and a wide window, where it sits in the column and
#     its fullscreen still fills the window);
#   - in a computer's window (1440 x 900, 1024 x 768) the app is a column at most COLUMN px wide in the middle
#     (ui/AppColumn.kt): the course tabs, the home's button and a problem's controls stay in it, and the wheel beside it
#     scrolls it.
#
#   scripts/web.sh && uvx --with playwright==1.64.0 python scripts/web-check.py [--shots DIR] [--app URL]
#
# The clips come from a stand-in server here (one test video for every clip, with byte ranges, only with the key the
# build carries), so the check needs no network. --app URL walks a running server instead (its /app/ and /api/clips).
#
# Playwright 1.64.0 matches browsers already in ~/Library/Caches/ms-playwright (otherwise: `playwright install webkit
# chromium` once). Nothing is installed globally; the server is started and stopped here.
import asyncio
import os
import re
import socket
import subprocess
import sys
import time

from playwright.async_api import async_playwright

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
WEB = os.path.join(ROOT, "build", "web")
SHOTS = sys.argv[sys.argv.index("--shots") + 1] if "--shots" in sys.argv else None
APP = sys.argv[sys.argv.index("--app") + 1] if "--app" in sys.argv else None
CLIP = "k3-hodnost-sucinu"  # an LA1 clip (files/clips-la1-k3.json); its route opens the clip's step on its own
# messages of the libraries themselves, not of the app: Kotlin/Wasm's notice and Skia asking WebGL for a debug extension
# (and WebKit's own media controls missing their icons in Playwright's build: "Button failed to load")
KNOWN = ("Accessing `memory` via `wasmExports` is deprecated", "WEBGL_debug_renderer_info", "WEBGL_polygon_mode", "Button failed to load")

CSP = ("default-src 'self'; script-src 'self' 'unsafe-inline' 'wasm-unsafe-eval'; style-src 'self' 'unsafe-inline'; img-src 'self' data: blob:; "
       "font-src 'self'; media-src 'self' blob:; worker-src 'self'; manifest-src 'self'; "
       "connect-src 'self' https://auth.openai.com https://api.openai.com; frame-ancestors 'none'; base-uri 'none'; form-action 'none'")
SERVER = f"""
import http.server, os, re, sys, urllib.parse
KEY, CLIP = sys.argv[3], sys.argv[4]
class H(http.server.SimpleHTTPRequestHandler):
    def end_headers(self):
        if not self.path.startswith("/api/"):
            self.send_header("Content-Security-Policy", {CSP!r}); self.send_header("Cache-Control", "no-cache")
        super().end_headers()
    def log_message(self, *a): pass
    def do_HEAD(self):
        return self.clip(False) if self.path.startswith("/api/clips/") else super().do_HEAD()
    def do_GET(self):
        return self.clip(True) if self.path.startswith("/api/clips/") else super().do_GET()
    def clip(self, body):
        # the app's clip address: /api/clips/<recording>.mp4?from=&to=&key= (the key in the address: a <video> sends no headers)
        q = urllib.parse.parse_qs(urllib.parse.urlsplit(self.path).query)
        if not KEY or q.get("key", [""])[0] != KEY or "from" not in q or "to" not in q:
            self.send_response(401); self.send_header("Content-Length", "0"); self.end_headers(); return
        data = open(CLIP, "rb").read()
        start, end = 0, len(data) - 1
        m = re.match(r"bytes=(\\d*)-(\\d*)", self.headers.get("Range", ""))
        if m:
            start = int(m.group(1)) if m.group(1) else len(data) - int(m.group(2))
            end = min(int(m.group(2)), len(data) - 1) if m.group(1) and m.group(2) else len(data) - 1
            self.send_response(206); self.send_header("Content-Range", f"bytes {{start}}-{{end}}/{{len(data)}}")
        else:
            self.send_response(200)
        self.send_header("Content-Type", "video/mp4"); self.send_header("Accept-Ranges", "bytes")
        self.send_header("Cache-Control", "private, no-cache"); self.send_header("Content-Length", str(end - start + 1)); self.end_headers()
        if body:
            try: self.wfile.write(data[start:end + 1])
            except (BrokenPipeError, ConnectionResetError): pass
H.extensions_map[".wasm"] = "application/wasm"
http.server.ThreadingHTTPServer(("127.0.0.1", int(sys.argv[1])), lambda *a, **k: H(*a, directory=sys.argv[2], **k)).serve_forever()
"""

# the app's widest (ui/AppColumn.kt, AppWidth): one dp is one CSS pixel in the browser
COLUMN = 480

problems: list[str] = []


def check(ok: bool, what: str) -> None:
    print(("  ok    " if ok else "  CHYBA ") + what)
    if not ok:
        problems.append(what)


def free_port() -> int:
    with socket.socket() as s:
        s.bind(("127.0.0.1", 0))
        return s.getsockname()[1]


async def settled_box(el, tries: int = 20):
    """The button's box once it stops moving: a screen that scrolls what is asked into view, or a list still gliding
    after the wheel, would otherwise take the tap on whatever slid under the old box (a software renderer is slow)."""
    b = await el.bounding_box()
    for _ in range(tries):
        await el.page.wait_for_timeout(150)
        now = await el.bounding_box()
        if now == b:
            return now
        b = now
    return b


async def tap(page, name, wait: int = 900, exact: bool = False) -> None:
    """A tap at the middle of the button the app exposes to accessibility (Compose draws on a canvas)."""
    el = page.get_by_role("button", name=name, exact=exact).first
    await el.wait_for(state="attached", timeout=15000)
    b = await settled_box(el)
    await page.mouse.click(b["x"] + b["width"] / 2, b["y"] + b["height"] / 2)
    await page.wait_for_timeout(wait)


async def tap_in_list(page, name: str, wait: int = 900) -> None:
    """A tap at a button that may sit below the fold of a scrolling list: the wheel brings it into the window first."""
    el = page.get_by_role("button", name=name).first
    await el.wait_for(state="attached", timeout=15000)
    height = page.viewport_size["height"]
    for _ in range(40):
        b = await el.bounding_box()
        # WebKit gives a button below the fold an empty box at 0,0: not on screen, further down
        hidden = not b or b["height"] == 0
        if not hidden and b["y"] >= 0 and b["y"] + b["height"] <= height - 8:
            break
        dy = 240 if hidden or b["y"] > 0 else -240
        x, y = page.viewport_size["width"] / 2, height / 2
        try:
            await page.mouse.move(x, y)
            await page.mouse.wheel(0, dy)
        except Exception:  # noqa: BLE001 - mobile WebKit has no wheel: the button pressed through accessibility, as VoiceOver would
            await el.dispatch_event("click")
            await page.wait_for_timeout(wait)
            return
        await page.wait_for_timeout(250)
    b = await settled_box(el)
    await page.mouse.click(b["x"] + b["width"] / 2, b["y"] + b["height"] / 2)
    await page.wait_for_timeout(wait)


async def has(page, name: str, wait: int = 0) -> bool:
    """Whether the screen offers that button, waiting up to [wait] ms for it (animations, a slow software renderer)."""
    end = time.time() + wait / 1000
    while True:
        if await page.get_by_role("button", name=name).count() > 0:
            return True
        if time.time() >= end:
            return False
        await page.wait_for_timeout(200)


async def says(page, pattern, wait: int = 0) -> bool:
    """Whether the page's accessibility tree (what a screen reader reads) has [pattern] anywhere, waiting up to [wait] ms."""
    end = time.time() + wait / 1000
    rx = pattern if isinstance(pattern, re.Pattern) else re.compile(re.escape(pattern))
    while True:
        if rx.search((await page.locator("body").aria_snapshot()).replace("\u00a0", " ")):
            return True
        if time.time() >= end:
            return False
        await page.wait_for_timeout(200)


async def not_yet_written(page) -> None:
    """On a day the test is written, the home first asks whether it was (screens/Uvod.kt, SittingAsk): "Ešte nie"."""
    if await says(page, "Písal si už", 1500):
        await tap(page, re.compile(r"^Ešte nie"), 1500)


async def on_problem(page, wait: int = 4000) -> bool:
    """A problem waits for its answer: its "Neviem" is there, alone or folded into "Pomoc" on a narrow phone."""
    return await has(page, "Neviem", wait) or await has(page, "Pomoc")


async def gone(page, name: str, wait: int = 4000) -> bool:
    end = time.time() + wait / 1000
    while await page.get_by_role("button", name=name).count() > 0:
        if time.time() >= end:
            return False
        await page.wait_for_timeout(200)
    return True


async def card_turn(page, wait: int = 4000) -> str | None:
    """The button that turns the card on screen: "Otočiť", or "Odkryť" on a fill-in card (the core comes first)."""
    end = time.time() + wait / 1000
    while True:
        for name in ("Odkryť", "Otočiť"):
            if await page.get_by_role("button", name=name, exact=True).count() > 0:
                return name
        if time.time() >= end:
            return None
        await page.wait_for_timeout(200)


async def ready(page) -> float:
    t = time.time()
    await page.get_by_role("button").first.wait_for(state="attached", timeout=60000)
    await page.locator("#splash").wait_for(state="detached", timeout=10000)
    return time.time() - t


async def shot(page, name: str) -> None:
    if SHOTS:
        await page.screenshot(path=os.path.join(SHOTS, name + ".png"))


async def walk(p, engine: str, device: str, url: str) -> None:
    print(f"{engine} ({device})")
    browser = await getattr(p, engine).launch()
    try:
        ctx = await browser.new_context(**p.devices[device])
        page = await ctx.new_page()
        log: list[str] = []
        page.on("console", lambda m: log.append(m.text) if m.type == "error" and not any(k in m.text for k in KNOWN) else None)
        page.on("pageerror", lambda e: log.append(f"pageerror: {e}"))
        page.on("request", lambda r: log.append(f"request to another host: {r.url}") if not r.url.startswith(url.split("/app/")[0]) and not r.url.startswith(("data:", "blob:")) else None)

        await page.goto(url, wait_until="commit")
        await page.locator("#splash").wait_for(state="attached", timeout=10000)
        check(True, "úvodná obrazovka sa ukáže hneď")
        took = await ready(page)
        check(True, f"prvá obrazovka nakreslená, úvodná zmizla ({took:.1f} s)")
        await shot(page, f"{engine}-1-dnes")
        await not_yet_written(page)
        check(await has(page, "Rozcvička", 4000), "úvod ponúka rozcvičku pred prvým odhadom")

        await tap(page, "Rozcvička", 1500)
        check(await on_problem(page), "rozcvička otvorí príklad")
        check("#rozcvicka" in page.url, f"adresa drží rozcvičku ({page.url.split('/app/')[-1]})")
        # "Neviem" beside "Skontrolovať" (numbers), else with the help on the question's line, folded into "Pomoc"
        if not await has(page, "Neviem", 1500):
            await tap(page, "Pomoc", 900)
        await tap(page, "Neviem", 1200)
        await shot(page, f"{engine}-2-neviem")
        # the verdict is text, not a button: its one button is the way on
        check(await has(page, "Ďalší príklad", 4000), "„Neviem“ otvorí riešenie a ponúkne ďalší príklad")
        await tap(page, "Ďalší príklad", 1500)
        check(await on_problem(page) and "#rozcvicka" in page.url, "ďalší príklad príde bez návratu na úvod")
        await shot(page, f"{engine}-2-priklad")
        state = await page.evaluate("() => localStorage.getItem('fitest.state') || ''")
        check('"attempts":[{' in state, f"odpoveď uložená ({len(state)} znakov)")

        await page.reload(wait_until="commit")
        await ready(page)
        check(await on_problem(page) and "#rozcvicka" in page.url, "po obnovení stránky je študent späť v rozcvičke")
        await shot(page, f"{engine}-3-po-obnoveni")
        await page.go_back()
        # the problem slides out over the home for a moment: its buttons are gone once it has
        check(await has(page, "Kartičky", 4000) and await gone(page, "Neviem") and await gone(page, "Pomoc"), "späť (gesto, tlačidlo) vráti na úvod")
        check("#" not in page.url, "adresa je zas bez príkladu")

        # a link straight into a problem of the test (a new tab): back leaves it, and a second back doesn't open it again
        link = await ctx.new_page()
        await link.goto(url + "#priklad:1", wait_until="commit")
        await ready(link)
        check(await has(link, "Všetky typy príkladov", 4000), "odkaz #priklad:1 otvorí príklad testu")
        await link.go_back()
        ok = await gone(link, "Všetky typy príkladov")
        await link.go_back()
        await link.wait_for_timeout(1500)
        check(ok and not await has(link, "Všetky typy príkladov") and await has(link, "Kartičky"), "z príkladu z odkazu späť na úvod a tam ostane")
        await link.close()

        # a problem of the DML test (screens/Test.kt): what it is made of, by points; "Definície" opens only this
        # problem's definitions (sets and maps), not the whole library; the test page shows the paper's problems with
        # their points (screens/TestTopics.kt)
        sets = await ctx.new_page()
        await sets.bring_to_front()  # a tab behind another gets no animation frames in Chromium: the tap would wait for one
        await sets.goto(url + "#course:dml", wait_until="commit")
        await ready(sets)
        await sets.evaluate("() => { location.hash = 'priklad:2' }")
        check(await says(sets, "Z čoho sa skladá", 8000) and await says(sets, re.compile(r"≈\s*\d"), 2000), "príklad písomky ukáže, z čoho sa skladá, s bodmi")
        await tap_in_list(sets, "Definície", 1500)  # below the fold on a shorter phone
        # a software renderer (chromium headless) draws a new screen slowly: the list is waited for, not raced
        check(await says(sets, "Injektívne, surjektívne, bijektívne", 15000) and not await says(sets, "Deliteľnosť") and not await says(sets, "Podiel a zvyšok"),
              "„Definície“ otvorí len definície tohto príkladu (množiny a zobrazenia), nie celú knižnicu")
        try:
            await sets.wait_for_function("() => location.hash.includes('teoria')", timeout=5000)
        except Exception:  # noqa: BLE001 - the check below reports it
            pass
        check("#teoria:2:definition" in sets.url, f"adresa drží zoznam definícií ({sets.url.split('/app/')[-1]})")
        await shot(sets, f"{engine}-6-definicie-prikladu")
        await sets.close()
        # the test's name on the home ("2. písomka z DML o 5 dní") opens the page of its format (screens/Uvod.kt)
        fmt = await ctx.new_page()
        await fmt.bring_to_front()
        await fmt.goto(url + "#course:dml", wait_until="commit")
        await ready(fmt)
        await tap(fmt, re.compile(r"písomka z DML"), 1500)
        check(await says(fmt, "Ako vyzerá písomka", 8000) and await says(fmt, "Množiny a zobrazenia", 2000) and await says(fmt, re.compile(r"\d+(–\d+)?\s*b\b"), 2000),
              "názov písomky na úvode otvorí stránku písomky s jej príkladmi a bodmi")
        await shot(fmt, f"{engine}-6-format")
        await fmt.close()

        # Kartičky (screens/Cards.kt): on the home of DML a tap opens the start, where the student picks: today's round
        # starts from it; a topic gone through whole opens from its row; the round before the test opens, a card turns
        # and "Viem" goes on and is kept; a fill-in card fills its blanks in; a typed value is judged, wrong and right
        import json as _json
        # the first topic of the list (the first lectured chapter that has cards), so it is on the first screen
        dml_cards = _json.load(open(os.path.join(ROOT, "shared/src/commonMain/composeResources/files/cards/dml-2.json")))
        topic = (dml_cards.get("topics") or {})["VL1"]
        cards = await ctx.new_page()
        await cards.goto(url + "#course:dml", wait_until="commit")
        await ready(cards)
        check(await has(cards, "Kartičky", 4000), "úvod ponúka kartičky")
        await tap(cards, "Kartičky", 1500)
        check(await has(cards, "Začať", 4000) and await has(cards, topic, 2000), "kartičky z úvodu otvoria začiatok s „Na dnes“ a témami")
        # the round before the test is offered only until the test is over (Store.testOver); after it the start has
        # today's round and the topics, so on a later day this walk checks that the group is gone, not that it is there
        before_test = await says(cards, re.compile(r"2\. príklad: Množiny"), 2000)
        check(before_test or not await says(cards, re.compile(r"Na písomku"), 500), "„Na písomku“ je po príkladoch písomky, po písomke sa neponúka")
        await shot(cards, f"{engine}-5-karticky-zaciatok")
        await tap(cards, "Začať", 1500)
        check(await has(cards, "Zavrieť kartičky", 4000), "„Začať“ otvorí kartičky na dnes")
        await tap(cards, "Zavrieť kartičky", 1200)
        await tap_in_list(cards, topic, 1500)  # with every lectured chapter listed, a topic can sit below the fold
        check(await has(cards, "Zavrieť kartičky", 4000) and await card_turn(cards) is not None, "téma sa otvorí celá")
        await tap(cards, "Zavrieť kartičky", 1200)
        if before_test:
            await tap_in_list(cards, "2. príklad: Množiny", 1500)
            check(await has(cards, "Zavrieť kartičky", 4000) and await card_turn(cards) is not None, "kartičky 2. príkladu sa otvoria")
            await tap(cards, "Zavrieť kartičky", 1200)
        await cards.evaluate("() => { location.hash = 'karticky:test' }")
        turn = await card_turn(cards, 6000)
        check(await has(cards, "Zavrieť kartičky", 6000) and turn is not None, "kartičky na písomku sa otvoria")
        await tap(cards, turn or "Otočiť", 1200, exact=True)
        check(await has(cards, "Viem", 4000) and await has(cards, "Neviem"), "ťuk otočí kartičku: Viem a Neviem")
        await shot(cards, f"{engine}-5-karticka")
        await tap(cards, "Viem", 1500)
        kept = await cards.evaluate("() => (localStorage.getItem('fitest.state') || '').includes('\"cards\"')")
        check(await card_turn(cards) is not None and kept, "„Viem“ ide na ďalšiu kartičku a odpoveď je uložená")
        await tap(cards, "Zavrieť kartičky", 1200)
        await cards.evaluate("() => { location.hash = 'karticky:karta:dml-6-delitelnost-dopln' }")
        check(await has(cards, "Odkryť", 6000), "kartička „Doplň“ sa otvorí s prázdnymi miestami")
        await tap(cards, "Odkryť", 1200)
        check(await has(cards, "Viem", 4000), "„Odkryť“ doplní prázdne miesta: Viem a Neviem")
        await shot(cards, f"{engine}-5-dopln")
        await tap(cards, "Zavrieť kartičky", 1200)
        await cards.evaluate("() => { location.hash = 'karticky:karta:dml-6-zbytek-zaporne' }")
        check(await has(cards, "Skontrolovať", 6000), "kartička s odpoveďou ponúkne klávesnicu")
        await tap(cards, "4", 400, exact=True)
        await tap(cards, "Skontrolovať", 1200)
        check(await has(cards, "Pokračovať", 4000) and not await has(cards, "Viem"), "zlá odpoveď ukáže správnu a počíta sa ako „Neviem“")
        await tap(cards, "Pokračovať", 1200)
        await tap(cards, "3", 400, exact=True)
        await tap(cards, "Skontrolovať", 1200)
        check(await has(cards, "Viem", 4000), "dobrá odpoveď otočí kartičku s „Viem“")
        await shot(cards, f"{engine}-5-odpoved")
        await cards.close()

        # offline: the service worker has the whole build once it is active
        await page.wait_for_timeout(1500)
        controlled = await page.evaluate("() => navigator.serviceWorker.ready.then(() => !!navigator.serviceWorker.controller)")
        check(controlled, "service worker beží")
        await ctx.set_offline(True)
        await page.reload(wait_until="commit")
        try:
            await ready(page)
            check(await has(page, "Kartičky", 4000), "bez siete sa appka otvorí")
        except Exception as e:  # noqa: BLE001 - the failure is the finding
            check(False, f"bez siete sa appka otvorí ({str(e).splitlines()[0]})")
        await shot(page, f"{engine}-4-offline")
        await ctx.set_offline(False)

        check(not log, "konzola bez chýb, nič z cudzích adries" + ("" if not log else ": " + " | ".join(log[:5])))
    finally:
        await browser.close()


async def photo_flow(p, engine: str, device: str, url: str) -> None:
    """The whole problem on paper (Teo, 1. 12.): a problem offers the photo first; with Pytagoras's offline stand-in
    (?tutor=ukazka: fixed answers, nothing sent) the photo gets a verdict with points, marked on the photo (a mark opens
    its deduction, the reading is collapsed); "Zadať výsledky" goes to the parts."""
    print(f"{engine} ({device}): celé riešenie z fotky")
    browser = await getattr(p, engine).launch()
    try:
        ctx = await browser.new_context(**p.devices[device])
        # the congruence system is a part of the test's 3rd problem: nothing solved yet
        test = await problem3(ctx, url)
        check(await says(test, PART3_OPEN, 8000), "časť príkladu písomky pred fotkou: „Ešte si nepočítal“")
        await test.close()
        page = await ctx.new_page()
        await page.goto(url + "?tutor=ukazka#gen:dml-tc-combo", wait_until="commit")
        await ready(page)
        check(await has(page, "Odfotiť riešenie", 8000) and await has(page, "Zadať výsledky"), "príklad ponúkne najprv fotku celého riešenia, písanie častí druhé")
        await shot(page, f"{engine}-cele-ponuka")
        await tap(page, "Odfotiť riešenie", 2500)
        # the stand-in has no camera window (a window would stop the page's accessibility tree): the verdict is read
        # there. It is the photo, marked; what Pytagoras read is collapsed under it
        check(await says(page, re.compile(r"9 z 10 b"), 10000), "odfotené riešenie dostane body (9 z 10 b)")
        check(await has(page, "Čo Pytagoras prečítal") and not await says(page, "Riešenie celého príkladu"), "prepis papiera je zbalený, papier je fotka")
        await shot(page, f"{engine}-cele-verdikt")
        await tap_in_list(page, "Ďalší príklad", 1500)
        state = await page.evaluate("localStorage.getItem('fitest.state') || ''")
        check('"k":"gen:dml-tc-combo"' in state and '"g":0.9' in state and '"v":"foto"' in state, "verdikt z fotky je zapísaný ako fotka (9 z 10 b)")
        # the photo counts for its part of the test's problem, and a part ticked off there is his and stays
        test = await problem3(ctx, url)
        check(await says(test, PART3_DONE, 8000), "po fotke je časť príkladu písomky „Ide ti“ s bodmi z fotky")
        # the tick box (screens/Pokrok.kt, TickBox): a checkbox on Android, a button in the web's accessibility tree
        await tap_in_list(test, re.compile(r"^Viem to sám: Dva zvyšky"), 1200)
        ticked = await test.evaluate("localStorage.getItem('fitest.state') || ''")
        check('"ticks":{"kind:' in ticked and await says(test, PART3_TICKED, 3000), "odškrtnutá časť je zapísaná a ukáže sa ako vlastná značka („Odškrtnuté“)")
        await shot(test, f"{engine}-pokrok-odskrtnute")
        await test.reload(wait_until="commit")
        await ready(test)
        check(await says(test, PART3_TICKED, 8000) and await says(test, PART3_DONE), "po obnovení stránky je odškrtnutie aj stav z fotky stále tam")
        await test.close()
        # a mark on the photo opens its deduction, on a fresh verdict and last there (the sheet is the page's first
        # window: its buttons are in the tree, nothing after it would be)
        await page.goto("about:blank")
        await page.goto(url + "?tutor=ukazka#gen:dml-tc-combo", wait_until="commit")
        await ready(page)
        await tap(page, "Odfotiť riešenie", 2500)
        await says(page, re.compile(r"9 z 10 b"), 10000)
        await tap_in_list(page, re.compile(r"^Strhnutie 1:"), 1500)
        check(await has(page, "Odkiaľ je pravidlo", 4000) and await has(page, "Spýtať sa Pytagora"), "značka na fotke otvorí svoje strhnutie")
        await shot(page, f"{engine}-cele-znacka")
        # LA1 since 1. 12.: a type with its rubric opens with the photo too, and the photo's points are recorded
        await page.goto("about:blank")
        await page.goto(url + "?tutor=ukazka#gen:la1-k3-rank", wait_until="commit")
        await ready(page)
        check(await has(page, "Odfotiť riešenie", 8000) and await has(page, "Zadať výsledky"), "príklad LA1 ponúkne najprv fotku celého riešenia")
        await tap(page, "Odfotiť riešenie", 2500)
        check(await says(page, re.compile(r"5 z 6 b"), 10000), "odfotené riešenie LA1 dostane body (5 z 6 b)")
        await shot(page, f"{engine}-cele-la1-verdikt")
        await tap_in_list(page, "Ďalší príklad", 1500)
        state = await page.evaluate("localStorage.getItem('fitest.state') || ''")
        check('"k":"gen:la1-k3-rank"' in state and '"g":0.83' in state, "odfotené riešenie LA1 dostane body a zapíšu sa (5 z 6 b)")
        # a sheet photographed sideways (4. 12.): the reader calls it turned, the browser turns the photo (Skia) and it is
        # read again upright; the stand-in says on the console which photo its second reading got
        said = []
        page.on("console", lambda m: said.append(m.text) if "ukazka:" in m.text else None)
        await page.goto("about:blank")
        await page.goto(url + "?tutor=ukazka-otocena#gen:dml-tc-combo", wait_until="commit")
        await ready(page)
        await tap(page, "Odfotiť riešenie", 2500)
        check(await says(page, re.compile(r"9 z 10 b"), 10000) and any("otočenej fotky" in t for t in said), f"otočená fotka sa v prehliadači otočí a prečíta znova ({said})")
        await shot(page, f"{engine}-cele-otocena")
        await page.goto("about:blank")
        await page.goto(url + "?tutor=ukazka#gen:dml-tc-combo", wait_until="commit")
        await ready(page)
        await tap(page, "Zadať výsledky", 1500)
        check(await has(page, "Skontrolovať", 6000) and not await has(page, "Odfotiť riešenie"), "„Zadať výsledky“ otvorí prvú časť s klávesnicou")
        await shot(page, f"{engine}-cele-typ")
        await ctx.close()
    finally:
        await browser.close()


PART3_OPEN = re.compile(r"Kongruencie a sústava naraz[\s\S]{0,240}?Ešte si nepočítal")
PART3_DONE = re.compile(r"Kongruencie a sústava naraz[\s\S]{0,240}?Ide ti · celý príklad 9 z 10 b, dnes")
PART3_TICKED = re.compile(r"Dva zvyšky, druhý z prvého[\s\S]{0,240}?Odškrtnuté")


async def problem3(ctx, url: str):
    """The DML test's 3rd problem (the theory of numbers) in a new tab: what it is made of, each part with its state."""
    page = await ctx.new_page()
    await page.bring_to_front()
    await page.goto(url + "#course:dml", wait_until="commit")
    await ready(page)
    await not_yet_written(page)
    await page.evaluate("() => { location.hash = 'priklad:3' }")
    await says(page, "Z čoho sa skladá", 8000)
    return page


IDB_KEYS = """() => new Promise((ok) => { const r = indexedDB.open("fitagoras"); r.onerror = () => ok(["!"]);
  r.onsuccess = () => { const d = r.result; if (!d.objectStoreNames.contains("odlozene")) { d.close(); ok([]); return; }
    const q = d.transaction("odlozene").objectStore("odlozene").getAllKeys(); q.onsuccess = () => { d.close(); ok(q.result); }; q.onerror = () => ok(["!"]); }; })"""


async def timed_photo(p, engine: str, device: str, url: str) -> None:
    """A photo taken during the timed test is kept with the run in this site's IndexedDB (Teo, 1. 12.; state/Odkladisko.kt):
    a reload brings the run back with its photo, after the hand-in Pytagoras's offline stand-in (?tutor=ukazka) grades it,
    a reload during the grading opens the grading again, and leaving the grading leaves nothing behind."""
    print(f"{engine} ({device}): fotka v teste na čas")
    browser = await getattr(p, engine).launch()
    try:
        ctx = await browser.new_context(**p.devices[device])
        page = await ctx.new_page()
        opened = False
        # the DML paper, with the course chosen first: which course a new student starts in depends on the day and
        # the hour (after a test's slot the other course comes first), and only the DML paper has photographed problems
        await page.goto(url + "?tutor=ukazka#course:dml", wait_until="commit")
        await ready(page)
        for paper in ("dml-2025-k", "slon-2024"):
            await page.goto("about:blank")
            await page.goto(url + f"?tutor=ukazka#mock:{paper}", wait_until="commit")
            await ready(page)
            opened = await has(page, re.compile(r"^Spustiť \d+ minút"), 4000)
            if opened:
                break
        check(opened, "úvod testu na čas sa otvorí")
        await tap(page, re.compile(r"^Spustiť \d+ minút"), 1500)
        check(await has(page, "Odfotiť riešenie tohto príkladu", 4000), "pod príkladom testu na čas je fotka")
        await tap(page, "Odfotiť riešenie tohto príkladu", 2500)
        # Compose on the web (1.12) stops adding nodes to the accessibility tree once a dialog has been open (the camera's
        # here, any AlertDialog): until the page loads again a screen reader keeps the screen from before. Known, not
        # fixable in the app without replacing every dialog; reported, not checked. The kept photo is checked in
        # IndexedDB and, after the reload below, on the screen.
        if await says(page, "Odfotené", 2000):
            print("  pozn. strom prístupnosti sa po dialógu už obnovuje: overiť a vrátiť kontrolu")
        keys = await page.evaluate(IDB_KEYS)
        check(any(k.endswith("/stav") for k in keys) and any(re.search(r"/\d+/0$", k) for k in keys), f"beh a fotka sú v IndexedDB ({keys})")
        await page.reload(wait_until="commit")
        await ready(page)
        check(await says(page, "Odfotené", 8000), "po obnovení stránky je test späť aj s fotkou")
        await shot(page, f"{engine}-nacvik-fotka-po-obnoveni")
        await tap(page, "Odovzdať", 1200)
        dialog = page.get_by_role("button", name="Odovzdať").last  # the dialog's, over the screen's
        b = await dialog.bounding_box()
        await page.mouse.click(b["x"] + b["width"] / 2, b["y"] + b["height"] / 2)
        await page.wait_for_timeout(4000)
        keys = await page.evaluate(IDB_KEYS)
        check(any(re.search(r"/\d+/0$", k) for k in keys), f"po odovzdaní fotka čaká na hodnotenie ({keys})")
        # the hand-in's dialog froze the accessibility tree (above): the grading is read after a reload
        await page.reload(wait_until="commit")
        await ready(page)
        check(await says(page, "odfotené príklady", 8000) and await says(page, re.compile(r"\d+ z \d+ b"), 10000),
              "obnovenie počas hodnotenia otvorí hodnotenie znova a Pytagoras odfotený príklad obodová")
        await shot(page, f"{engine}-nacvik-hodnotenie-po-obnoveni")
        await tap(page, "Späť", 1200)
        await shot(page, f"{engine}-nacvik-odchod")
        await tap(page, "Prestať", 1500)
        await page.wait_for_timeout(800)
        keys = await page.evaluate(IDB_KEYS)
        check(keys == [], f"po odchode z hodnotenia v IndexedDB nič neostane ({keys})")
        await ctx.close()
    finally:
        await browser.close()


async def minutes_left(page, wait: int = 8000) -> int | None:
    """The whole minutes the timed test's clock reads ("1:09:57", its heading "Zostáva 69 minút", screens/Papers.kt)."""
    el = page.get_by_role("heading", name=re.compile(r"^Zostáva")).first
    try:
        await el.wait_for(state="attached", timeout=wait)
    except Exception:  # noqa: BLE001 - no clock on the screen is the finding
        return None
    secs = 0
    for part in (await el.inner_text()).strip().split(":"):
        secs = secs * 60 + int(part)
    return secs // 60


async def timed_test(p, engine: str, device: str, url: str) -> None:
    """The whole test on time (the web showed 0:00 at once, 19. 11.), on Playwright's fake clock so time away can pass."""
    print(f"{engine} ({device}): test na čas")
    browser = await getattr(p, engine).launch()
    try:
        ctx = await browser.new_context(**p.devices[device])
        page = await ctx.new_page()
        await page.clock.install()
        # the intro of one paper by its route (the tab's "Celý test na čas" sits below the fold on a phone). A new
        # student starts in the course whose test comes first, and a paper of the other course doesn't open there:
        # so one paper of each course, and the one that opens is used.
        opened = False
        for paper in ("slon-2024", "dml-2025-k"):
            await page.goto("about:blank")  # a changed fragment alone wouldn't load the app again
            await page.goto(url + f"#mock:{paper}", wait_until="commit")
            await ready(page)
            opened = await has(page, re.compile(r"^Spustiť \d+ minút"), 4000)
            if opened:
                break
        check(opened, "úvod testu na čas sa otvorí")
        intro = await page.locator("body").aria_snapshot()
        check("oznámení" not in intro and "pokračuje" in intro, "úvod na webe nesľubuje oznámenie, sľubuje pokračovanie")
        full = int(re.search(r"Spustiť (\d+) minút", await page.locator("body").aria_snapshot()).group(1))
        await shot(page, f"{engine}-5-test-uvod")
        await tap(page, re.compile(r"^Spustiť \d+ minút"), 1500)
        left = await minutes_left(page)
        check(left in (full - 1, full), f"po spustení ukazuje celý čas ({left} z {full} min)")
        await shot(page, f"{engine}-6-test-zaciatok")
        await page.clock.fast_forward("03:00")
        await page.wait_for_timeout(1500)
        left = await minutes_left(page)
        check(left in (full - 4, full - 3), f"odpočítava (po 3 min: {left} min)")

        # another tab in front while 10 minutes pass
        other = await ctx.new_page()
        await other.bring_to_front()
        await page.clock.fast_forward("10:00")
        await page.bring_to_front()
        await page.wait_for_timeout(1500)
        left = await minutes_left(page)
        check(left in (full - 14, full - 13), f"po návrate na kartu čas sedí (o 10 min neskôr: {left} min)")
        await other.close()

        await page.reload(wait_until="commit")
        await ready(page)
        left = await minutes_left(page)
        check(left in (full - 14, full - 13), f"po obnovení stránky test pokračuje ({left} min)")

        # the tab closed, the app opened again from its plain address 20 minutes later (the new page's clock starts there)
        saved = await page.evaluate("() => localStorage.getItem('fitest.mock')")
        then = await page.evaluate("() => Date.now()")
        await page.close()
        page = await ctx.new_page()
        await page.clock.install(time=then / 1000 + 20 * 60)
        await page.goto(url, wait_until="commit")
        await ready(page)
        left = await minutes_left(page)
        check(saved is not None and left in (full - 34, full - 33), f"po zatvorení karty a novom otvorení o 20 min test pokračuje ({left} min)")
        await shot(page, f"{engine}-7-test-po-navrate")

        await tap(page, "Odovzdať", 1200)
        dialog = page.get_by_role("button", name="Odovzdať").last  # the dialog's, over the screen's
        b = await dialog.bounding_box()
        await page.mouse.click(b["x"] + b["width"] / 2, b["y"] + b["height"] / 2)
        await page.wait_for_timeout(1500)
        await page.reload(wait_until="commit")
        await ready(page)
        check(await minutes_left(page, 3000) is None and await page.evaluate("() => localStorage.getItem('fitest.mock')") is None, "po odovzdaní sa test po obnovení nevráti")
    finally:
        await browser.close()


VIDEO = """() => { const v = document.querySelector('#clip video'); if (!v) return null; const r = v.getBoundingClientRect();
  const l = document.getElementById('clip');
  return {t: v.currentTime, ready: v.readyState, paused: v.paused, w: v.videoWidth, h: v.videoHeight, shown: !!l && l.style.display !== 'none',
          x: r.left, y: r.top, width: r.width, height: r.height, error: v.error && v.error.code, full: !!document.fullscreenElement,
          src: (v.getAttribute('src') || '').replace(/key=[^&]*/, 'key=…')}; }"""
FRAME = "Video, dvojité ťuknutie na celú obrazovku"  # the picture's label in the app (screens/Clip.kt, ClipLayer)


async def frame_box(page):
    el = page.get_by_label(FRAME).first
    try:
        await el.wait_for(state="attached", timeout=8000)
    except Exception:  # noqa: BLE001 - no frame is the finding
        return None
    return await el.bounding_box()


def on_frame(v, b, tol=2.5) -> bool:
    """The video on its frame. The frame's box is what the step's body leaves visible of it: a frame taller than the
    room left (a wide window) is cut there, and the canvas covers the video beyond, so then it only has to lie inside."""
    if not (v and b):
        return False
    if all(abs(v[k] - b[k]) <= tol for k in ("x", "y", "width", "height")):
        return True
    return abs(v["x"] - b["x"]) <= tol and abs(v["width"] - b["width"]) <= tol and v["y"] <= b["y"] + tol and v["y"] + v["height"] >= b["y"] + b["height"] - tol


async def until(page, test, wait=15000):
    end = time.time() + wait / 1000
    while True:
        v = await page.evaluate(VIDEO)
        if test(v) or time.time() >= end:
            return v
        await page.wait_for_timeout(250)


async def label_text(page, pattern) -> str | None:
    el = page.get_by_text(pattern).first
    try:
        await el.wait_for(state="attached", timeout=3000)
        return (await el.inner_text()).strip()
    except Exception:  # noqa: BLE001
        return None


async def clips(p, engine: str, device: str, url: str, dark: bool = False, wide: bool = False) -> None:
    """A lecture clip in its step: plays, sits on its frame, follows the window, fullscreen and back, hides on leaving."""
    name = f"{engine}-klip" + ("-tmavy" if dark else "") + ("-siroke" if wide else "")
    print(f"{engine} ({'široké okno' if wide else device}{', tmavá' if dark else ''}): klip z prednášky")
    browser = await getattr(p, engine).launch()
    try:
        opts = {"viewport": {"width": 1440, "height": 900}} if wide else dict(p.devices[device])
        ctx = await browser.new_context(**opts, color_scheme="dark" if dark else "light")
        page = await ctx.new_page()
        log: list[str] = []
        page.on("console", lambda m: log.append(m.text) if m.type == "error" and not any(k in m.text for k in KNOWN) else None)
        page.on("pageerror", lambda e: log.append(f"pageerror: {e}"))
        await page.goto(url + "#clip:" + CLIP, wait_until="commit")
        await ready(page)
        check(await has(page, re.compile(r"^Pustiť klip"), 6000), "krok klipu ponúka „Pustiť klip“")
        await tap(page, re.compile(r"^Pustiť klip"), 300)
        v = await until(page, lambda v: v and v["ready"] >= 2 and v["t"] > 1.0 and not v["paused"], 30000)
        check(bool(v) and v["ready"] >= 2 and v["w"] > 0 and not v["paused"], f"video hrá (readyState {v and v['ready']}, {v and v['w']}×{v and v['h']}, {v and round(v['t'], 1)} s)")
        t0 = v["t"] if v else 0
        await page.wait_for_timeout(1500)
        v = await page.evaluate(VIDEO)
        check(bool(v) and v["t"] > t0 + 0.8, f"čas videa beží ({round(t0, 1)} → {v and round(v['t'], 1)} s)")
        check(bool(v) and "key=" in v["src"] and v["src"].startswith("/api/clips/"), f"adresa klipu z tohto servera s kľúčom ({v and v['src'][:60]})")
        b = await frame_box(page)
        check(on_frame(v, b), f"video leží presne na svojom mieste v kroku ({v and (round(v['x']), round(v['y']), round(v['width']), round(v['height']))} ~ {b and (round(b['x']), round(b['y']), round(b['width']), round(b['height']))})")
        stamp1 = await label_text(page, re.compile(r"^\d+:\d\d$"))
        await page.wait_for_timeout(2200)
        stamp2 = await label_text(page, re.compile(r"^\d+:\d\d$"))
        check(bool(stamp1 and stamp2 and stamp1 != stamp2), f"čas pod videom ide s ním, titulky idú za ním ({stamp1} → {stamp2})")
        await shot(page, f"{name}-1-hra")

        # the captions scroll under it: the video stays on its frame
        list_box = await page.get_by_role("button", name=re.compile("Prejsť sem")).first.bounding_box() if await page.get_by_role("button", name=re.compile("Prejsť sem")).count() else None
        if list_box:
            await page.mouse.move(list_box["x"] + list_box["width"] / 2, list_box["y"] + list_box["height"] / 2)
            await page.mouse.wheel(0, 300)
            await page.wait_for_timeout(800)
        v, b = await page.evaluate(VIDEO), await frame_box(page)
        check(on_frame(v, b), "po posune titulkov video ostane na mieste")
        # the window changes (a rotated phone, a resized window)
        size = page.viewport_size
        await page.set_viewport_size({"width": int(size["width"] * (0.8 if wide else 1.15)), "height": size["height"]})
        await page.wait_for_timeout(1200)
        v, b = await page.evaluate(VIDEO), await frame_box(page)
        check(on_frame(v, b), f"po zmene veľkosti okna video sedí na mieste ({v and round(v['x'])},{v and round(v['y'])} ~ {b and round(b['x'])},{b and round(b['y'])})")
        await page.set_viewport_size(size)
        await page.wait_for_timeout(1200)

        # fullscreen and back (an iPhone gets Safari's own player there, which a desktop WebKit doesn't have)
        fb = await page.get_by_role("button", name="Na celú obrazovku").first.bounding_box()
        # a wide window keeps the app in its phone-wide column (ui/AppColumn.kt), so the controls stay in the window there too
        reach = bool(fb and b) and fb["y"] + fb["height"] <= page.viewport_size["height"]
        check(reach, f"ovládanie klipu je v okne ({fb and round(fb['y'] + fb['height'])} z {page.viewport_size['height']} px)")
        if not reach:
            return
        await tap(page, "Na celú obrazovku", 900)
        v = await page.evaluate(VIDEO)
        vw = page.viewport_size["width"]
        check(bool(v) and (v["width"] >= vw * 0.95 or v["height"] >= page.viewport_size["height"] * 0.95), f"celá obrazovka: video cez celú šírku ({v and round(v['width'])} z {vw}, prehliadač na celej obrazovke: {v and v['full']})")
        # the lesson under the picture is out of reach, the fullscreen layer has its own controls
        check(await gone(page, "Na celú obrazovku", 2000), "na celej obrazovke je ovládanie appky nad videom")
        await shot(page, f"{name}-2-cela-obrazovka")
        # the controls hide after 3 s of playing and a tap on the picture brings them back, as on Android. Exact name:
        # the fullscreen layer's own button ("Zobraziť ovládanie") is named after all the text in it
        for _ in range(4):
            try:
                eb = await page.get_by_role("button", name="Zavrieť celú obrazovku", exact=True).first.bounding_box(timeout=800)
            except Exception:  # noqa: BLE001 - hidden controls
                eb = None
            if eb:
                await page.mouse.click(eb["x"] + eb["width"] / 2, eb["y"] + eb["height"] / 2)
            else:
                await page.mouse.click(vw / 2, page.viewport_size["height"] / 3)
            if await has(page, "Na celú obrazovku", 1200):
                break
        await page.wait_for_timeout(800)
        v, b = await page.evaluate(VIDEO), await frame_box(page)
        check(await has(page, "Na celú obrazovku") and on_frame(v, b) and not v["full"], "z celej obrazovky späť do kroku, video zas na svojom mieste")
        check(not log, "konzola bez chýb" + ("" if not log else ": " + " | ".join(log[:5])))

        # leaving the step: the picture goes and the clip stops
        await tap(page, "Pokračovať", 1200)
        v = await page.evaluate(VIDEO)
        check(bool(v) and not v["shown"] and v["paused"], "po odchode z kroku video zmizne a stojí")

        # offline: the frame says so, the captions stay
        if not wide and not dark:
            await ctx.set_offline(True)
            off = await ctx.new_page()
            await off.goto(url + "#clip:" + CLIP, wait_until="commit")
            try:
                await ready(off)
                await tap(off, re.compile(r"^Pustiť klip"), 2500)
                said = await label_text(off, re.compile("Server nedostupný"))
                check(said is not None, f"bez siete veta nad rámikom ({said})")
                check(await off.get_by_role("button", name=re.compile("Prejsť sem")).count() > 0 or await has(off, "Titulky pokračujú nižšie"), "bez siete titulky ostanú")
                await shot(off, f"{name}-3-bez-siete")
            except Exception as e:  # noqa: BLE001 - the failure is the finding
                check(False, f"bez siete ({str(e).splitlines()[0]})")
            await ctx.set_offline(False)
    finally:
        await browser.close()


async def spread(page) -> tuple[float, float]:
    """The leftmost and rightmost edge of every button and tab the screen exposes (Compose draws on a canvas)."""
    els = await page.get_by_role("button").all() + await page.get_by_role("tab").all()
    boxes = []
    for el in els:
        try:
            b = await el.bounding_box(timeout=1000)
        except Exception:  # noqa: BLE001 - a button gone mid-transition has no box to measure
            b = None
        if b and b["width"] > 0:
            boxes.append(b)
    return min(b["x"] for b in boxes), max(b["x"] + b["width"] for b in boxes)


async def wide(p, engine: str, url: str) -> None:
    """A computer's window: the app as a phone-wide column in the middle, nothing out at the window's edges."""
    print(f"{engine} (široké okno)")
    browser = await getattr(p, engine).launch()
    try:
        for w, h in ((1440, 900), (1024, 768)):
            ctx = await browser.new_context(viewport={"width": w, "height": h})
            page = await ctx.new_page()
            await page.goto(url, wait_until="commit")
            await ready(page)
            await not_yet_written(page)
            await has(page, "Rozcvička", 4000)
            left, right = await spread(page)
            check(right - left <= COLUMN and abs((left + right) / 2 - w / 2) <= 2,
                  f"{w}x{h}: úvod v strede, nie širší než {COLUMN} px ({left:.0f} až {right:.0f})")
            start = await page.get_by_role("button", name=re.compile("^Rozcvička")).first.bounding_box()
            check(start is not None and start["width"] <= COLUMN and abs(start["x"] + start["width"] / 2 - w / 2) <= 2,
                  f"{w}x{h}: tlačidlo úvodu v stĺpci ({start and round(start['width'])} px)")
            await shot(page, f"{engine}-{w}-dnes")

            # the wheel beside the column scrolls the column (web.js, "the column")
            # a new load (a changed #route alone stays in the page, mid-transition), then the same controls by name
            await page.goto(url + "#cvicenia", wait_until="commit")
            await page.reload(wait_until="commit")
            await ready(page)
            await page.wait_for_timeout(800)
            names = [n for n in [await el.get_attribute("aria-label") or await el.inner_text() for el in await page.get_by_role("button").all()] if n][:12]

            async def tops() -> list:
                out = []
                for n in names:
                    try:
                        b = await page.get_by_role("button", name=n, exact=True).first.bounding_box(timeout=1000)
                    except Exception:  # noqa: BLE001 - gone from the screen: no position to compare
                        b = None
                    out.append(b and b["y"])
                return out
            before = await tops()
            await page.mouse.move(60, h / 2)
            await page.mouse.wheel(0, 300)
            await page.wait_for_timeout(1200)
            after = await tops()
            moved = any(a is not None and b is not None and a < b - 50 for a, b in zip(after, before))
            check(moved, f"{w}x{h}: koliesko vedľa stĺpca posúva zoznam typov príkladov")

            await page.goto(url, wait_until="commit")
            await ready(page)
            await tap(page, "Rozcvička", 1500)
            check(await on_problem(page), f"{w}x{h}: príklad sa otvorí")
            left, right = await spread(page)
            check(right - left <= COLUMN and abs((left + right) / 2 - w / 2) <= 2,
                  f"{w}x{h}: príklad v strede, nie širší než {COLUMN} px ({left:.0f} až {right:.0f})")
            await shot(page, f"{engine}-{w}-priklad")
            await ctx.close()
    finally:
        await browser.close()


async def serving(port: int, wait: float = 20) -> bool:
    """Whether the local server answers within [wait] s (a loaded machine starts Python slowly)."""
    end = time.time() + wait
    while time.time() < end:
        try:
            with socket.create_connection(("127.0.0.1", port), timeout=1):
                return True
        except OSError:
            await asyncio.sleep(0.2)
    return False


async def main() -> int:
    if not os.path.isfile(os.path.join(WEB, "index.html")):
        print("Chýba build/web: najprv scripts/web.sh", file=sys.stderr)
        return 2
    if SHOTS:
        os.makedirs(SHOTS, exist_ok=True)
    port = free_port()
    # the server serves build/web under /app/ like the real one (the service worker's scope is the folder)
    root = os.path.join(ROOT, "build", "web-check")
    os.makedirs(root, exist_ok=True)
    link = os.path.join(root, "app")
    if not os.path.islink(link):
        os.symlink(WEB, link)
    # the stand-in clip: one minute of a test picture with a tone, made once
    clip = os.path.join(root, "clip.mp4")
    if not os.path.isfile(clip):
        subprocess.run(["ffmpeg", "-v", "error", "-y", "-f", "lavfi", "-i", "testsrc=size=1280x720:rate=25", "-f", "lavfi", "-i", "sine=frequency=330:sample_rate=48000",
                        "-t", "60", "-c:v", "libx264", "-preset", "veryfast", "-g", "50", "-pix_fmt", "yuv420p", "-c:a", "aac", "-movflags", "+faststart", clip], check=True)  # fmt: skip
    key = (re.search(r'name="fitagoras-clips" content="([^"]*)"', open(os.path.join(WEB, "index.html")).read()) or [None, ""])[1]
    if not key:
        print("build/web nemá kľúč klipov (clipsWebToken v secrets.properties): klipy sa skontrolujú len ako titulky.", file=sys.stderr)
    # with the CSP the app's server sends with /app/, so what it would block shows up here as well
    server = None if APP else subprocess.Popen(["/usr/bin/python3", "-c", SERVER, str(port), root, key, clip], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    try:
        if not APP and not await serving(port):
            print("Lokálny server sa nespustil.", file=sys.stderr)
            return 2
        url = APP or f"http://127.0.0.1:{port}/app/"
        async with async_playwright() as p:
            if "--len-foto" in sys.argv:
                await photo_flow(p, "webkit", "iPhone 13", url)
                await photo_flow(p, "chromium", "Pixel 7", url)
                await timed_photo(p, "webkit", "iPhone 13", url)
                await timed_photo(p, "chromium", "Pixel 7", url)
            elif "--len-klipy" not in sys.argv:
                await walk(p, "webkit", "iPhone 13", url)
                await walk(p, "chromium", "Pixel 7", url)
                await timed_test(p, "webkit", "iPhone 13", url)
                await timed_test(p, "chromium", "Pixel 7", url)
                await photo_flow(p, "webkit", "iPhone 13", url)
                await photo_flow(p, "chromium", "Pixel 7", url)
                await timed_photo(p, "webkit", "iPhone 13", url)
                await timed_photo(p, "chromium", "Pixel 7", url)
                await wide(p, "webkit", url)
                await wide(p, "chromium", url)
            if (key or APP) and "--len-foto" not in sys.argv:
                await clips(p, "webkit", "iPhone 13", url)
                await clips(p, "webkit", "iPhone 13", url, dark=True)
                await clips(p, "chromium", "Pixel 7", url)
                await clips(p, "chromium", "Pixel 7", url, wide=True)
    finally:
        if server:
            server.terminate()
            server.wait(5)
    print("\nVšetko v poriadku." if not problems else f"\n{len(problems)} problém(y): " + "; ".join(problems))
    return 0 if not problems else 1


sys.exit(asyncio.run(main()))
