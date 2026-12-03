package dev.hamper.tabula.screens

import dev.hamper.tabula.system.Telemetry
import dev.hamper.tabula.compat.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import dev.hamper.tabula.ui.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.hamper.tabula.res.Res
import dev.hamper.tabula.data.*
import dev.hamper.tabula.math.Rich
import dev.hamper.tabula.state.Mistake
import dev.hamper.tabula.state.Store
import dev.hamper.tabula.ui.*
import kotlinx.coroutines.delay
import kotlin.random.Random
import dev.hamper.tabula.compat.currentTimeMillis
import dev.hamper.tabula.res.*

/** Options in a stable shuffled order per item, so the right one isn't always first. Two-option pairs keep their order. */
fun order(id: String, n: Int): List<Int> = if (n < 3) (0 until n).toList() else (0 until n).shuffled(Random(id.hashCode()))

/**
 * One problem on screen is one answer in the record (data/Pokrok.kt): written the moment it has a result (every part
 * answered, "Neviem", a graded photo), whichever way the screen is left after, and said again in place when the result
 * changes (a retake, a deduction taken back, the parts typed after the photo), never added twice.
 */
class JednaOdpoved(private val store: Store?, private val key: String, private val mistake: () -> Mistake?) {
    private var a: dev.hamper.tabula.state.Attempt? = null
    val zapisana get() = a != null

    fun zapis(ok: Boolean, aided: Boolean, got: Double?, via: String, max: Int? = null, fixed: Int = 0, chyba: () -> Mistake? = mistake) {
        val s = store ?: return
        val old = a
        a = if (old == null) s.record(key, ok, aided, chyba(), got, via, max, fixed) else s.amend(old, ok, aided, got, via, max, fixed) ?: old
    }

    /** A graded photo of the whole problem: its points, the ones the student took back, a retake as with help. */
    fun zapis(h: dev.hamper.tabula.tutor.HodnotenieCele, retake: Boolean, chyba: () -> Mistake? = mistake) {
        if (h.necitatelne) return
        zapis(h.plne, retake, h.body.toDouble() / h.max.coerceAtLeast(1), dev.hamper.tabula.state.Via.Photo, h.max, h.vratene, chyba)
    }
}

/** The answer of one generated problem ([JednaOdpoved]), kept for as long as the problem is on screen. */
@Composable
fun rememberOdpoved(ex: Exercise): JednaOdpoved {
    val store = dev.hamper.tabula.state.LocalStore.current
    return remember(ex, store) { JednaOdpoved(store, "gen:${ex.template}") { Mistake("gen:${ex.template}", ex.label, "Chyba v príklade: ${ex.src}", "gen:${ex.template}", currentTimeMillis()) } }
}

/* ---- Definition in three layers, then from memory ------------------------------------------------------------- */

@Composable
fun ConceptFlow(k: Concept, store: Store, frame: Frame, onDone: () -> Unit, write: Boolean = false) {
    CompositionLocalProvider(LocalHue provides T.c.mem, LocalGlossary provides glossaryFor(k.id), LocalRefs provides refsFor(k.id), LocalReadingSelf provides setOf(k.id)) {
        val c = T.c
        val hx = rememberHaptics()
        // each screen is one in the lesson's history: phase × 100 + the example on screen
        // (phases: 0 text, 1 why, 2 examples, 3 trap, 4 write, 5 compare)
        // [write]: opened to write it on paper (a problem's list of definitions), the text comes after
        var screen by keptSub(start = if (write) 400 else 0)
        fun go(p: Int, example: Int = 0) { screen = p * 100 + example }
        // opened on paper: back from comparing goes to writing again, the grade said there kept, not lost with the screen
        BackHandler(write && LocalStepNav.current == null && screen >= 500) { go(4) }
        var trapPick by keptPick("trap", k.id).fit(null) { it == null || it in 0..1 }
        // the paper's one value (Hodnotenie): kept, so a step left and resumed records what was said
        var papier by keptInts("concept.papier", k.id).fit(emptyList()) { it.size <= 1 }
        var recorded by keptBool("recorded", false, k.id)
        val report = { frame.onReport("concept:${k.id}") }
        val nav = LocalStepNav.current
        AnimatedContent(screen, label = "concept", transitionSpec = { StepSwap }) { sc -> StepMotionOf(nav?.forward ?: true) {
            // a screen the definition no longer has (its trap or examples gone in a new version) is the next one it has
            val p = (sc / 100).let { if (it == 3 && k.trap == null) 4 else if (it == 2 && k.judge.isEmpty()) (if (k.trap != null) 3 else 4) else it.coerceIn(0, 5) }
            val j = (sc % 100).coerceIn(0, (k.judge.size - 1).coerceAtLeast(0))
            when (p) {
                0 -> StepFrame(frame.step, frame.total, frame.onClose, closeLabel = frame.closeLabel, trailing = { ReportButton(report) }, footer = { Cta("Prečo je tam každá časť", { go(1) }) }) {
                    Spacer(Modifier.height(4.dp))
                    Kicker("Definícia, presné znenie")
                    Spacer(Modifier.height(2.dp))
                    H1(k.name)
                    Spacer(Modifier.height(12.dp))
                    SourceCard(k.src, statement = true) { SourceLines(k.czech) }
                    ConceptRemarks(k)
                    SymbolHint(store, k.czech)
                    Spacer(Modifier.height(10.dp))
                    Sub("Na ${courseOfRoute("concept:${k.id}")?.test?.word?.loc ?: "teste"} ju treba napísať celú: so všetkými predpokladmi a kvantifikátormi, ako vetu.")
                    Spacer(Modifier.height(12.dp))
                }
                1 -> StepFrame(frame.step, frame.total, frame.onClose, closeLabel = frame.closeLabel, trailing = { ReportButton(report) }, footer = { Cta("Príklady a protipríklady", { go(2) }) }) {
                    Spacer(Modifier.height(4.dp))
                    Label(k.name)
                    Spacer(Modifier.height(2.dp))
                    H1("Prečo je tam každá časť.")
                    Spacer(Modifier.height(12.dp))
                    k.why.forEach { w ->
                        Column(Modifier.fillMaxWidth().padding(bottom = 10.dp).panel(18.dp, fill = c.lesson.tint2).padding(horizontal = 14.dp, vertical = 12.dp)) {
                            Rich(w.part, style = MaterialTheme.typography.titleMedium, color = c.lesson.text)
                            Spacer(Modifier.height(4.dp))
                            Rich(w.because, style = MaterialTheme.typography.bodyLarge, color = c.ink)
                        }
                    }
                }
                2 -> {
                    val jd = k.judge[j]
                    var jPick by kept<Boolean?>("judge$j", null, { it?.let { b -> if (b) "1" else "0" } }, { it == "1" }, k.id, j)
                    val right = jPick == jd.yes
                    StepFrame(frame.step, frame.total, frame.onClose, closeLabel = frame.closeLabel, trailing = { ReportButton(report) },
                        footerTint = if (jPick != null) (if (right) c.goodTint else c.badTint) else null,
                        footer = {
                            AnswerBar(listOf("Áno", "Nie"), if (jd.yes) 0 else 1, jPick?.let { if (it) 0 else 1 }, { o ->
                                jPick = o == 0
                                val ok = (o == 0) == jd.yes
                                if (ok) hx.right() else hx.wrong()
                                store.record("judge:${k.id}:$j", ok, false, Mistake("concept:${k.id}", k.name, "Príklad alebo protipríklad", "concept:${k.id}", currentTimeMillis()))
                            })
                            if (jPick != null) {
                                Verdict(if (right) "Správne." else "Nie celkom.", if (right) jd.because else "${jd.wrong} ${jd.because}", right)
                                Cta(if (j + 1 < k.judge.size) "Ďalší" else "Pokračovať", {
                                    if (j + 1 < k.judge.size) go(2, j + 1) else go(if (k.trap != null) 3 else 4)
                                })
                            }
                        }) {
                        Spacer(Modifier.height(4.dp))
                        Label("${k.name} · ${j + 1} z ${k.judge.size}")
                        Spacer(Modifier.height(4.dp))
                        H1(k.question.ifBlank { "Platí to?" })
                        Spacer(Modifier.height(12.dp))
                        Column(Modifier.fillMaxWidth().panel(22.dp).padding(18.dp)) {
                            Rich(jd.tex, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold), color = c.ink)
                        }
                    }
                }
                3 -> {
                    val tr = k.trap!!
                    StepFrame(frame.step, frame.total, frame.onClose, closeLabel = frame.closeLabel, trailing = { ReportButton(report) },
                        footerTint = if (trapPick != null) (if (trapPick == 1) c.goodTint else c.badTint) else null,
                        footer = {
                            AnswerBar(listOf("Áno", "Nie"), 1, trapPick, { o -> trapPick = o; if (o == 1) hx.right() else hx.wrong() })
                            if (trapPick != null) {
                                Verdict(if (trapPick == 1) "Presne, toto je pasca." else "Toto je pasca.", tr.because, trapPick == 1)
                                Cta("Napísať z pamäti", { go(4) })
                            }
                        }) {
                        Spacer(Modifier.height(4.dp))
                        H1("Stačila by táto veta ako definícia?")
                        Spacer(Modifier.height(14.dp))
                        Column(Modifier.fillMaxWidth().panel(24.dp, fill = c.lesson.tint2).padding(20.dp)) {
                            Rich("„${tr.sentence}“", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold), color = c.ink)
                            Spacer(Modifier.height(8.dp))
                            Label(tr.src)
                        }
                    }
                }
                4 -> StepFrame(frame.step, frame.total, frame.onClose, closeLabel = frame.closeLabel, trailing = { ReportButton(report) },
                    footer = {
                        Cta("Mám napísané", { go(5) }, icon = Res.drawable.ic_write)
                        // no paper at hand: the lesson goes on, review asks for it on paper later (no mistake)
                        // only before it is written: gone back to after "Hotovo", it is already on paper
                        if (!recorded) Quiet("Teraz nie", { store.putOff("concept:${k.id}"); onDone() }, color = T.hue.text)
                    }) {
                    Spacer(Modifier.height(4.dp))
                    Label("Z pamäti, najprv na papier")
                    Spacer(Modifier.height(4.dp))
                    H1(k.ask)
                    Spacer(Modifier.height(6.dp))
                    Sub("Presne, s predpokladmi, ako vetu. Až potom pokračuj.")
                    Spacer(Modifier.height(16.dp))
                    Box(Modifier.fillMaxWidth().weight(1f).heightIn(min = 200.dp), contentAlignment = Alignment.Center) { PaperArt(Modifier.fillMaxWidth().height(240.dp)) }
                }
                else -> StepFrame(frame.step, frame.total, frame.onClose, closeLabel = frame.closeLabel, trailing = { ReportButton(report) }, footer = {
                    Cta("Hotovo", {
                        if (!recorded) {
                            // the teacher's verdict, else what the student said; nothing said: back on paper later, no mistake
                            val ok = Hodnotenie.ok(papier.firstOrNull())
                            // nothing said: back on paper later, no mistake, and the step stays open to say it on return
                            if (ok == null) store.putOff("concept:${k.id}")
                            else { store.record("concept:${k.id}", ok, false, Mistake("concept:${k.id}", k.name, "Definícia z pamäti", "concept:${k.id}", currentTimeMillis())); recorded = true }
                        }
                        onDone()
                    })
                }) {
                    Spacer(Modifier.height(4.dp))
                    H1("Porovnaj so skriptami.")
                    Spacer(Modifier.height(10.dp))
                    SourceCard(k.src, statement = true) { SourceLines(k.czech) }
                    ConceptRemarks(k)
                    Spacer(Modifier.height(14.dp))
                    // one way after the sample: the photo and a teacher's verdict, or one tap without it (NaPapier.kt)
                    if (!recorded) key("papier:concept:${k.id}") {
                        PorovnanieSPapierom({ dev.hamper.tabula.tutor.miesto(k) }, k.units, papier.firstOrNull(), { h, _ -> papier = listOfNotNull(h) }, k.extra)
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
        } }
    }
}

/**
 * Under a statement whose formulas have tappable symbols: one quiet line that says so, with one of them set as in the
 * formula ("Symboly vo vzorci, napríklad ≡, sa dajú ťuknúť: …"). The symbols themselves carry no mark (a patch or
 * dots on | and ≡ read as a cursor or a typesetting error). It is said once: it counts as said only when the line
 * stood whole on the screen, above the step's panel, for a moment (at a large font it starts under the fold, and a
 * student who never scrolled to it never read it; inspector, 18. 11.), and it stays on the screen where it was read.
 * After the first symbol opened, anywhere it is shown, it is gone for good.
 */
@Composable
private fun SymbolHint(store: Store, lines: List<dev.hamper.tabula.data.Line>) {
    val gloss = dev.hamper.tabula.math.LocalGloss.current ?: return
    LaunchedEffect(gloss.open) { if (gloss.open is dev.hamper.tabula.math.Sheet.Sym && !store.symbolTapped) { store.symbolTapped = true; store.save() } }
    val seenBefore = remember { store.symbolHintSeen }
    if (store.symbolTapped || seenBefore) return
    val until = LocalSeenUntil.current
    var inView by remember { mutableStateOf(false) }
    LaunchedEffect(inView) { if (inView && !store.symbolHintSeen) { delay(1500); store.symbolHintSeen = true; store.save() } }
    val tex = remember(lines) { lines.joinToString(" ") { l -> when (l) { is dev.hamper.tabula.data.Para -> l.tex; is dev.hamper.tabula.data.Item -> l.tex; is dev.hamper.tabula.data.Block -> l.tex } } }
    // one example, a bare sign rather than one with its letters ("≡", not "a | b": "a | b a ≡" read as a sentence)
    val example = remember(tex, gloss.symbols) {
        gloss.symbols.mapNotNull { sy -> sy.regex.find(tex)?.let { it.range.first to sy } }.sortedBy { it.first }.map { it.second }
            .sortedBy { sy -> if (sy.tex.replace(Regex("""\\[a-zA-Z]+"""), "").any { it.isLetter() }) 1 else 0 }.firstOrNull()
    } ?: return
    Spacer(Modifier.height(8.dp))
    Sub("Symboly vo vzorci, napríklad §${example.tex}§, sa dajú ťuknúť: ukážu, ako sa čítajú a čo znamenajú.", Modifier.onGloballyPositioned { co ->
        val b = co.boundsInWindow()
        inView = co.size.height > 0 && b.height >= co.size.height - 1f && (until <= 0f || co.positionInRoot().y + co.size.height <= until)
    })
}

/* ---- Theorem and proof ------------------------------------------------------------------------------------------ */

private fun steps(n: Int) = "$n " + slovakPlural(n, "krok", "kroky", "krokov")

@Composable
fun TheoremFlow(t: Theorem, store: Store, frame: Frame, onDone: () -> Unit, also: List<String> = emptyList(), drill: Proof? = null) {
    // screen 0 the theorem, from 1 on its proof (ProofFlow's own screens follow)
    var screen by keptSub()
    val inLesson = LocalStepNav.current != null
    val proof = drill ?: t.proof
    CompositionLocalProvider(LocalGlossary provides glossaryFor(t.id), LocalRefs provides refsFor(t.id), LocalReadingSelf provides setOfNotNull(t.id, proof?.id) + also) {
        if (screen > 0 && proof != null) {
            // in a lesson the lesson's one back handles this (back to the theorem); elsewhere the proof closes here
            BackHandler(!inLesson) { screen = 0 }
            // a drilled proof of a statement on an "also" card (Věta 3.27 under 3.26) shows its own theorem
            ProofFlow(proof, store, frame, onDone, theorem = drill?.let(::theoremOf) ?: t, base = 1)
            return@CompositionLocalProvider
        }
        CompositionLocalProvider(LocalHue provides T.c.mem) {
            val c = T.c
            StepFrame(frame.step, frame.total, frame.onClose, closeLabel = frame.closeLabel, trailing = { ReportButton { frame.onReport("theorem:${t.id}") } }, footer = {
                // one way on: prove it; skipping is possible but quieter
                if (proof != null) {
                    Cta("Dokázať · ${steps(proof.rounds.size)}", { screen = 1 }, icon = Res.drawable.ic_proof)
                    Quiet("Preskočiť dôkaz", onDone, color = quietInk(T.hue.text))
                } else Cta("Pokračovať", onDone)
            }) {
                Spacer(Modifier.height(4.dp))
                Kicker("Veta")
                Spacer(Modifier.height(2.dp))
                H1(t.name)
                Spacer(Modifier.height(12.dp))
                TheoremCard(t, named = false)
                SymbolHint(store, t.czech)
                // the idea right under the theorem it explains, before the further cards of the step: a long card
                // after it would push it below the first screen (the audit, 17. 11.)
                // in a lesson the comment is plain text: room enough that the source line above stays its block's
                Spacer(Modifier.height(if (lekcia()) 18.dp else 12.dp))
                if (lekcia()) Comment(t.idea) else Bubble(t.idea, Modifier.fillMaxWidth(), fill = c.lesson.tint2, line = c.lesson.tint)
                t.note?.let { Spacer(Modifier.height(10.dp)); Rich(it, style = MaterialTheme.typography.bodyMedium, color = c.ink2) }
                // a step about several numbered statements: each its own card with its own number and name
                if (also.isNotEmpty()) { Spacer(Modifier.height(12.dp)); ItemCards(also) }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

/**
 * A proof inside its step: the step counter stays, the step's segment splits into the proof's goals. What is being
 * proved stays on top ("Dokazuješ"); the goals are listed from the start, the current one open with its question,
 * the done ones checked with the line that settled them. Then on paper, against the same goals.
 */
@Composable
fun ProofFlow(pr: Proof, store: Store, frame: Frame, onDone: () -> Unit, theorem: Theorem? = null, base: Int = 0, write: Boolean = false) {
    CompositionLocalProvider(
        LocalHue provides T.c.mem, LocalGlossary provides (LocalGlossary.current ?: glossaryFor(pr.id)), LocalRefs provides refsFor(pr.id),
        LocalReadingSelf provides setOfNotNull(pr.id, theorem?.id, theoremOf(pr)?.id),
    ) {
        val c = T.c; val h = T.hue
        val hx = rememberHaptics()
        // kept: a full card opened from the sheet and back again, the lesson gone back to or opened again, all find
        // the proof where it was
        var round by keptInt("proof.round", 0, pr.id).fit(0) { it in 0..pr.rounds.size }
        var wrong by keptPick("proof.wrong", pr.id).fit(null) { w -> w == null || (round < pr.rounds.size && w in pr.rounds[round].options.indices) }
        var anyWrong by keptBool("proof.anyWrong", false, pr.id)
        // 0 the proof, 1 write it on paper, 2 compare; screens of the lesson's history; [write]: opened on paper
        var paper by keptSub(base, start = if (write) 1 else 0)
        var papier by keptInts("proof.papier", pr.id).fit(emptyList()) { it.size <= 1 }
        var recorded by keptBool("proof.recorded", false, pr.id)
        val inLesson = LocalStepNav.current != null
        val rounds = pr.rounds
        val n = rounds.size
        val done = round >= n
        val report = { frame.onReport("proof:${pr.id}") }
        val goal = { i: Int -> pr.goals.getOrNull(i) ?: "Krok ${i + 1}" }
        // the theorem it proves even when the proof is opened on its own (a lesson, the review)
        val th = remember(pr.id, theorem?.id) { theorem ?: theoremOf(pr) }
        // named, not numbered: "Prienik a zjednotenie podpriestorov · dôkaz, 2 z 3"
        val head = th?.name ?: pr.title
        // what this proof proves: its theorem's statement or the test's task, drawn from their parts
        // a proof of one part (Frobenius: the necessary condition) has the theorem's wording but not its parts' rounds
        // a test's proof of one point says what it proves itself (p-nula under Pozorování 2.25)
        val what = pr.wording ?: th?.wording?.let { w -> if (th.proof?.id == pr.id) w else w.copy(parts = emptyList()) }
        // opened on paper: back from it leaves, it does not show the proof's lines
        BackHandler(!inLesson && paper > (if (write) 1 else 0)) { paper-- }
        @Composable
        fun pinned() {
            // the part being proved names the bar while the rounds run; on paper it is the whole claim again
            if (what != null) Dokazujes(what, if (round < n && paper == 0) round else -1) else SourceCard(pr.src, statement = true) { Rich(pr.title, style = MaterialTheme.typography.bodyLarge, color = c.ink) }
            pr.foot?.let { Spacer(Modifier.height(4.dp)); Rich(it, style = MaterialTheme.typography.bodyMedium, color = c.ink2) }
        }
        // writing and comparing stay inside the same step: the segment stays split, all parts filled
        if (paper == 1) {
            // as with a definition: from memory first, nothing of the proof on screen
            StepFrame(frame.step, frame.total, frame.onClose, closeLabel = frame.closeLabel, trailing = { ReportButton(report) }, part = StepPart(n, n),
                footer = {
                    Cta("Mám napísané", { paper = 2 }, icon = Res.drawable.ic_write)
                    // no paper at hand: the lesson goes on, review asks for it on paper later (no mistake)
                    if (!recorded) Quiet("Teraz nie", { store.putOff("proof:${pr.id}"); onDone() }, color = quietInk(T.hue.text))
                }) {
                Spacer(Modifier.height(4.dp))
                Kicker("$head · na papier")
                Spacer(Modifier.height(8.dp))
                pinned()
                Spacer(Modifier.height(14.dp))
                H1("Napíš celý dôkaz sám na\u00A0papier")
                Spacer(Modifier.height(6.dp))
                Sub("Bez pozerania, rukou ako na ${courseOfRoute("proof:${pr.id}")?.test?.word?.loc ?: "teste"}.")
                Spacer(Modifier.height(16.dp))
                Box(Modifier.fillMaxWidth().weight(1f).heightIn(min = 200.dp), contentAlignment = Alignment.Center) { PaperArt(Modifier.fillMaxWidth().height(240.dp)) }
            }
            return@CompositionLocalProvider
        }
        if (paper == 2) {
            // the same goals as the proof, and its conclusion: what the paper must have
            // one list, as on paper: each goal with the line that settles it, neutral until ticked
            val items = remember(pr.id) { dev.hamper.tabula.tutor.polozkyDokazu(pr) }
            StepFrame(frame.step, frame.total, frame.onClose, closeLabel = frame.closeLabel, trailing = { ReportButton(report) }, part = StepPart(n, n), footer = {
                Cta("Hotovo", {
                    if (!recorded) {
                        val naPapieri = Hodnotenie.ok(papier.firstOrNull())
                        // nothing said about the paper: the rounds alone decide only a mistake made in them
                        if (naPapieri == null && !anyWrong) store.putOff("proof:${pr.id}")
                        else { store.record("proof:${pr.id}", !anyWrong && naPapieri == true, false, Mistake("proof:${pr.id}", pr.title, "Dôkaz: ${pr.src}", "proof:${pr.id}", currentTimeMillis())); recorded = true }
                    }
                    onDone()
                })
            }) {
                Spacer(Modifier.height(4.dp))
                Kicker("$head · na papier")
                Spacer(Modifier.height(8.dp))
                pinned()
                Spacer(Modifier.height(14.dp))
                H1("Porovnaj so svojím papierom")
                Spacer(Modifier.height(14.dp))
                // one way after the proof: the photo and a teacher's verdict, or one tap without it (NaPapier.kt)
                if (!recorded) key("papier:proof:${pr.id}") {
                    PorovnanieSPapierom({ dev.hamper.tabula.tutor.miesto(pr, items) }, items, papier.firstOrNull(), { h, _ -> papier = listOfNotNull(h) })
                }
                Spacer(Modifier.height(12.dp))
            }
            return@CompositionLocalProvider
        }
        StepFrame(frame.step, frame.total, frame.onClose, closeLabel = frame.closeLabel, trailing = { ReportButton(report) },
            footerTint = if (wrong != null) c.badTint else null, part = StepPart((round + 1).coerceAtMost(n), n), footer = when {
                done -> { { Cta("Ďalej", { paper = 1 }) } }
                wrong != null -> { {
                    Verdict("Prečo nie", rounds[round].options[wrong!!].why, false)
                    Cta("Skúsiť znova", { wrong = null })
                } }
                else -> null
            }) {
            Spacer(Modifier.height(4.dp))
            Kicker(if (done) "$head · dôkaz hotový" else "$head · dôkaz, ${round + 1} z $n")
            Spacer(Modifier.height(8.dp))
            pinned()
            Spacer(Modifier.height(12.dp))
            if (!done) { Rich(pr.given, style = MaterialTheme.typography.bodyMedium, color = c.ink2); Spacer(Modifier.height(10.dp)) }
            Column(Modifier.fillMaxWidth().animateContentSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (i in 0 until n) {
                    val r = rounds[i]
                    when {
                        i < round -> GoalDone(goal(i), r.line)
                        i == round -> GoalOpen(i + 1, goal(i), flat = true) {
                            // the question is what the eye lands on: set as a task's statement, the goal's name a label
                            // over it; a prompt that only repeats the goal's title ("Neprázdnosť.") says it once, big
                            val repeats = r.prompt.trimEnd('.', ' ').lowercase() == goal(i).trimEnd('.', ' ').lowercase()
                            Rich(if (repeats) goal(i) else r.prompt, style = MaterialTheme.typography.titleLarge, color = c.ink)
                            Spacer(Modifier.height(14.dp))
                            val ord = remember(pr.id, round) { order("${pr.id}-$round", r.options.size) }
                            ord.forEach { k ->
                                val o = r.options[k]
                                Choice(o.tex, {
                                    if (wrong == null) { if (k == r.correct) { hx.right(); round++ } else { hx.wrong(); wrong = k; anyWrong = true } }
                                }, Modifier.fillMaxWidth().padding(bottom = 8.dp), state = if (wrong == k) Pick.Wrong else Pick.Idle, style = MaterialTheme.typography.bodyMedium, enabled = wrong == null || wrong == k,
                                    // the wrong pick stays above "Prečo nie" (QA on the emulator, 19. 11.: a long option
                                    // low in the part stood under the panel, only its red edge in sight)
                                    tag = if (k == r.correct && wrong == null) "correct" else null, reveal = wrong == k)
                            }
                        }
                        else -> GoalLater(i + 1, goal(i))
                    }
                }
                if (done) {
                    Conclusion(pr.end)
                    pr.warn?.let { w ->
                        Spacer(Modifier.height(4.dp))
                        Column(Modifier.fillMaxWidth().panel(16.dp, fill = h.tint2).padding(horizontal = 14.dp, vertical = 12.dp)) {
                            Rich(w, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = c.ink)
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

/** The proof's conclusion, settled: green, with a check. */
@Composable
private fun Conclusion(end: String) {
    val c = T.c
    Row(Modifier.fillMaxWidth().background(c.goodTint, RoundedCornerShape(16.dp)).padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon24(Res.drawable.ic_check, tint = c.good, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Rich(end, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold), color = c.good)
    }
}

@Composable
fun ProofBubble(tex: String, fill: androidx.compose.ui.graphics.Color, line: androidx.compose.ui.graphics.Color, color: androidx.compose.ui.graphics.Color) {
    Bubble(tex, fill = fill, line = line, color = color, style = MaterialTheme.typography.bodyLarge)
}
