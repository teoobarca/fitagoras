package dev.hamper.tabula.data.la1

import dev.hamper.tabula.data.*
import dev.hamper.tabula.data.dsl.*
import dev.hamper.tabula.la.*

/*
 * The three lessons of kapitola 5 (slajdy 5), in the order all three lecturers went (Kleprlík 24. 11., Klouda 25. 11.,
 * Krásenský 27. 11. 2026): GEM on a 2×2 matrix gives ad − cb, permutations and their sign, the definition, the 2×2 and
 * 3×3 rules and the warning for 4×4; what GEM does to the determinant and Postup 5.29; regularity, product, inverse,
 * transpose. Examples are the lecturers' own (Klouda's 3×3 read off the six products he said, the slides' 4×4 with his
 * steps), every number computed by la/Det.kt.
 */

private val S5 = listOf("S5")
private fun row(vararg xs: Int) = xs.toList()

/** Klouda, 9. prednáška (49:07–56:08): the six Sarrus products he read out, -18, 64, 35 and -84, -120, -(-4), fix the matrix. */
internal val KloudaSarrus = Field.R.mat(listOf(row(3, 4, 7), row(1, 6, 8), row(2, 5, -1)))

/** The slides' 4×4 example (bi-la1-prezentace-05) as Klouda computed it on 25. 11. (1:29–1:32): ½·ř1, (G3), ř2 ↔ ř3. */
internal val SlideDet = Field.R.mat(listOf(row(2, 4, 0, 0), row(2, 4, 1, 4), row(4, 3, 1, 2), row(3, 6, 0, 1)))
internal val KloudaWalk: DetWalk = Field.R.detWalkOf(SlideDet, listOf(rowTimes(1, Frac.of(1, 2))), listOf(rowSub(2, 2, 1), rowSub(3, 4, 1), rowSub(4, 3, 1)), listOf(rowSwap(2, 3)))

internal val k5lDefinicia = lesson("la1-k5-definicia", "Permutácie a definícia determinantu", 16, "Permutácia, inverzie a znamienko, definícia determinantu, križové a Sarrusovo pravidlo a prečo pre §4\\times 4§ žiadne také nie je.", 8, S5) {
    ask("""Matica §\begin{pmatrix}a&b\\c&d\end{pmatrix}\in\mathbb{R}^{2,2}§ má §a\neq 0§. Úprava §a\cdot\text{ř}2-c\cdot\text{ř}1§ dá v pravom dolnom rohu""", """§ad-cb§""", """§ad+cb§""", """§d-b§""", correct = 0,
        after = """§a\cdot d-c\cdot b§. Matica je regulárna práve vtedy, keď toto číslo nie je §0§; tak determinant motivujú všetci traja prednášajúci.""", sub = "Ešte bez výkladu. Stačí odhad.",
        wrong = mapOf(1 to """Od §a§-násobku druhého riadku sa §c§-násobok prvého odčíta: §a\cdot d-c\cdot b§.""",
            2 to """Druhý riadok sa najprv vynásobí §a§: §a\cdot d-c\cdot b§, nie §d-b§."""))
    explore("""Krokuj GEM nad §\mathbb{R}§""", "Vznikne nulový riadok?", Pic.Gem(listOf(row(2, 3), row(4, 6)), 0, caption = """§ad-cb=2\cdot 6-4\cdot 3§"""),
        """Áno: §2\cdot 6-4\cdot 3=0§ a matica nie je regulárna.""", """Pri §\begin{pmatrix}2&3\\4&5\end{pmatrix}§ by vyšlo §10-12=-2\neq 0§ a regulárna by bola. Toto číslo sústavu „determinuje“, určuje, odtiaľ meno (Kleprlík). Pre väčšie matice ho definujeme cez permutácie.""")
    def("la1-k5-permutacia")
    explain("Zápis, skladanie a inverzia", """Permutáciu §\pi\in S_n§ píšeme skrátene ako §n§-ticu hodnôt §\pi=(\pi(1),\dots,\pi(n))§: §(4,2,1,3)§ zobrazí §1\mapsto 4§, §2\mapsto 2§, §3\mapsto 1§, §4\mapsto 3§. Skladá sa ako zobrazenie, §(\pi\circ\sigma)(k)=\pi(\sigma(k))§, najprv §\sigma§. Inverzná permutácia §\pi^{-1}§ vracia: §\pi^{-1}(k)§ je poradie, na ktorom v zápise §\pi§ stojí §k§.""",
        src = "Skriptá, text za Definicí 5.1 a podkapitola Skládání permutací; Klouda, 9. prednáška (12:56–14:21, 28:05–32:19)")
    check("""§\pi=(3,1,5,2,4)\in S_5§ a §\sigma=(1,5,4,3,2)\in S_5§. §(\pi\circ\sigma)(2)=§""", "§4§", "§5§", "§1§", correct = 0,
        why = """§\sigma(2)=5§ a §\pi(5)=4§: najprv §\sigma§, potom §\pi§.""",
        wrong = mapOf(1 to """§5=\sigma(2)§ je len prvý krok. Potom sa použije §\pi§: §\pi(5)=4§.""",
            2 to """§1=\pi(2)§: použil si len §\pi§. Pri §\pi\circ\sigma§ sa najprv použije §\sigma§: §\pi(\sigma(2))=\pi(5)=4§."""))
    def("la1-k5-znamienko")
    clip("k5-kleprlik-predbieha")
    check("""Permutácia §(2,4,1,3)\in S_4§. §\sgn(2,4,1,3)=§""", "§-1§", "§1§", correct = 0,
        why = """Inverzie §(2,1),(4,1),(4,3)§ sú tri, nepárny počet.""",
        wrong = mapOf(1 to """Inverzie sú §(2,1),(4,1),(4,3)§, teda tri. §(-1)^3=-1§."""))
    explain("Prehodenie dvoch čísel otočí znamienko", """Transpozícia prehodí dve čísla a ostatné nechá na mieste; jej znamienko je vždy §-1§. Preto prehodenie dvoch čísel v zápise znamienko otočí. Znamienko zloženia je súčin znamienok a inverzná permutácia má rovnaké znamienko ako §\pi§. Dôkaz Vety 5.47 prednášajúci nechcú; Důsledek 5.49 z nej podľa Krásenského odvodiť vedieť máte.""",
        cards = listOf("la1-k5-t-slozenie", "la1-k5-t-inverzna-permutacia"))
    def("la1-k5-determinant")
    clip("k5-krasensky-definujte")
    check("""Pre §\mathbf{A}\in T^{4,4}§: ktorej permutácii patrí súčin §a_{12}a_{24}a_{31}a_{43}§ a s akým znamienkom ide do §\det\mathbf{A}§?""", """§(2,4,1,3)§, s mínusom""", """§(2,4,1,3)§, s plusom""", """§(3,1,4,2)§, s mínusom""", correct = 0,
        why = """Z riadkov §1,2,3,4§ sú stĺpce §2,4,1,3§. Tri inverzie dajú §\sgn=-1§.""",
        wrong = mapOf(1 to """Inverzie §(2,1),(4,1),(4,3)§ sú tri, nepárny počet: §\sgn(2,4,1,3)=-1§, sčítanec ide s mínusom.""",
            2 to """§(3,1,4,2)§ je §\pi^{-1}§: prečítal si riadky podľa stĺpcov. Na mieste §k§ je stĺpec prvku z §k§-teho riadku: §(2,4,1,3)§."""))
    explain("Matice §2\\times 2§ a §3\\times 3§", """Pre §n=2§ sú len §(1,2)§ so znamienkom §1§ a §(2,1)§ so znamienkom §-1§, preto §\det\mathbf{A}=a_{11}a_{22}-a_{12}a_{21}§: križové pravidlo. Pre §n=3§ dá šesť permutácií šesť sčítancov; s plusom sú diagonála a jej dve posunutia, s mínusom antidiagonála a jej posunutia (Sarrusovo pravidlo). Obe sú len rozpis definície.""",
        src = "Skriptá, podkapitoly Determinant matice 2×2 a 3×3; Kleprlík, 9. prednáška (1:33:23–1:37:26)")
    worked("Kloudova matica §3\\times 3§ z definície", """Spočítejte determinant matice §\begin{pmatrix}3&4&7\\1&6&8\\2&5&-1\end{pmatrix}\in\mathbb{R}^{3,3}§.""", "Klouda, 9. prednáška (49:07–56:08): Sarrusovým pravidlom, výsledok nechal na doma",
        ZDefinicePostup.solve { val (pick, signs, sum) = ZDefinicePostup; definitionSteps(Field.R, KloudaSarrus, pick, signs, sum) })
    clip("k5-krasensky-sarrus")
    check("""§\det\begin{pmatrix}2&3\\-1&1\end{pmatrix}§ nad §\mathbb{R}§ je""", "§5§", "§-1§", "§-5§", correct = 0,
        why = """§2\cdot 1-3\cdot(-1)=2+3=5§ (Příklad 5.13).""",
        wrong = mapOf(1 to """Prvok §-1§ treba vziať aj so znamienkom: §2\cdot 1-3\cdot(-1)=2+3=5§.""",
            2 to """S plusom ide hlavná diagonála §2\cdot 1§, s mínusom §3\cdot(-1)§. Prehodil si ich."""))
    practice("la1-k5-znamienko", solo = false)
    practice("la1-k5-scitanec", solo = true)
}

internal val k5lGem = lesson("la1-k5-gem", "Determinant a GEM", 15, "Determinant hornej trojuholníkovej matice, čo s ním robia úpravy GEM a výpočet podľa Postupu 5.29.", 5, S5) {
    ask("""§\mathbf{A}\in\mathbb{R}^{4,4}§ je horná trojuholníková: pod diagonálou nuly, na diagonále §1,2,3,4§, nad ňou ľubovoľné čísla. §\det\mathbf{A}=§""", "§24§", "§10§", "Bez čísel nad diagonálou sa nedá určiť", correct = 0,
        after = """§1\cdot 2\cdot 3\cdot 4=24§: zo §4!=24§ sčítancov je nenulový len sčítanec identity.""", sub = "Ešte bez výkladu. Stačí odhad.",
        wrong = mapOf(1 to """§10§ je súčet diagonály. Sčítanec je súčin, a nenulový je len ten s celou diagonálou: §1\cdot 2\cdot 3\cdot 4§.""",
            2 to """Čísla nad diagonálou sa do nenulového sčítanca nedostanú. Kto v prvom riadku vezme prvok vpravo od diagonály, musí v niektorom ďalšom riadku siahnuť pod ňu, na nulu."""))
    explore("""Krokuj GEM nad §\mathbb{R}§""", "Matica zo slajdov. Ktoré kroky menia determinant?", Pic.Gem(listOf(row(2, 4, 0, 0), row(2, 4, 1, 4), row(4, 3, 1, 2), row(3, 6, 0, 1)), 0, caption = "Slajdy 5; Klouda ju počítal 25. 11."),
        "Na konci horná trojuholníková matica: determinant je súčin diagonály.", """Prehodenie riadkov (G1) mení znamienko, vynásobenie riadku (G2) determinant vynásobí, pripočítanie násobku iného riadku (G3) ho nemení. Kroky stačí zapisovať.""")
    thm("la1-k5-t-jednoduche")
    check("""§\det\begin{pmatrix}1&2&3&4\\0&2&723&-1\\0&0&7&8\\0&0&0&-1\end{pmatrix}§ nad §\mathbb{R}§ je""", "§-14§", "§0§", "§10§", correct = 0,
        why = """Matica je horná trojuholníková: §1\cdot 2\cdot 7\cdot(-1)=-14§ (Příklad 5.18).""",
        wrong = mapOf(1 to """Nulový riadok ani stĺpec tu nie je; nuly pod diagonálou dávajú súčin diagonály, §-14§.""",
            2 to """Determinant je súčin diagonály, nie súčet: §1\cdot 2\cdot 7\cdot(-1)=-14§."""))
    thm("la1-k5-t-zakladne")
    clip("k5-klouda-g3")
    thm("la1-k5-t-gem")
    clip("k5-klouda-zhrnutie")
    check("""§\mathbf{B}§ vznikla z §\mathbf{A}\in\mathbb{R}^{3,3}§ prehodením dvoch riadkov a potom pripočítaním §2§-násobku prvého riadku k tretiemu. Ak §\det\mathbf{A}=6§, čomu sa rovná §\det\mathbf{B}§?""", "§-6§", "§6§", "§-12§", correct = 0,
        why = """Prehodenie mení znamienko, (G3) determinant nemení: §-6§.""",
        wrong = mapOf(1 to """Prehodenie riadkov (G1) mení znamienko (Důsledek 5.21, bod 2): §-6§.""",
            2 to """Pripočítanie násobku iného riadku (G3) determinant nenásobí, nemení ho vôbec (Důsledek 5.21, bod 1)."""))
    check("""Krok §2\cdot\text{ř}2-3\cdot\text{ř}1§ urobí z §\mathbf{A}=\begin{pmatrix}2&1\\3&2\end{pmatrix}\in\mathbb{R}^{2,2}§ maticu §\begin{pmatrix}2&1\\0&1\end{pmatrix}§. Majú rovnaký determinant?""", "Nie, krok vynásobil §\\text{ř}2§ dvoma", "Áno, GEM determinant nemení", correct = 0,
        why = """§\det\mathbf{A}=4-3=1§, ale nová matica má §2§. Násobenie upravovaného riadku je (G2) (Příklad 5.23).""",
        wrong = mapOf(1 to """Nemení ho len (G3). Krok §2\cdot\text{ř}2-3\cdot\text{ř}1§ najprv vynásobí §\text{ř}2§ dvoma, a to determinant zdvojnásobí: §1§ sa zmení na §2§."""))
    explain("Výpočet: GEM a zápis zmien", """Determinant počítaš GEM-om ako hodnosť, len si pri každom kroku zapíšeš, čo urobil s determinantom: pri prehodení riadkov mínus, pri vynásobení riadku číslom §\alpha§ činiteľ §\alpha^{-1}§, pri pripočítaní násobku iného riadku nič. Na konci vynásobíš diagonálu hornej trojuholníkovej matice a zapísané činitele.""",
        cards = listOf("la1-k5-t-postup"))
    clip("k5-krasensky-zaznamenaj")
    explain("Nula ostane nulou", """Kroky GEM menia determinant len o nenulový násobok, takže nulový ostane nulovým a nenulový nenulovým. Regulárna matica sa dá GEM-om upraviť na §\mathbf{E}§ s §\det\mathbf{E}=1§, preto je matica §\mathbf{A}\in T^{n,n}§ regulárna práve vtedy, keď §\det\mathbf{A}\neq 0§ (Věta 5.24, s dôkazom v ďalšej lekcii). Pri výpočte determinantu tak hneď vieš aj to, či je matica regulárna.""",
        src = "Klouda, 9. prednáška (1:23:49–1:25:47); Skriptá, Věta 5.24")
    worked("Príklad zo slajdov Kloudovými krokmi", """Spočítejte determinant matice §\mathbf{A}=\begin{pmatrix}2&4&0&0\\2&4&1&4\\4&3&1&2\\3&6&0&1\end{pmatrix}\in\mathbb{R}^{4,4}§.""", "Slajdy 5; Klouda, 9. prednáška (1:29:07–1:32:52)",
        detSolution(KloudaWalk))
    practice("la1-k5-det", solo = false)
    practice("la1-k5-parameter", solo = false)
    practice("la1-k5-det", solo = true)
}

internal val k5lRegularita = lesson("la1-k5-regularita", "Determinant a regularita", 16, "Regulárna práve vtedy, keď má nenulový determinant, s dôkazom; determinant súčinu, inverznej a transponovanej matice.", 2, S5) {
    ask("""Matica §\mathbf{A}\in\mathbb{R}^{3,3}§ má dva rovnaké riadky. Je regulárna?""", "Nie", "Áno", "Záleží na treťom riadku", correct = 0,
        after = """Nie: jej determinant je §0§ (Věta 5.19, bod 1), a regulárne matice majú determinant nenulový.""", sub = "Ešte bez výkladu. Stačí odhad.",
        wrong = mapOf(1 to """Odčítaním jedného z rovnakých riadkov od druhého vznikne nulový riadok, hodnosť je menšia než §3§.""",
            2 to """Tretí riadok nepomôže: rovnaké riadky dajú po GEM nulový riadok, nech je tretí akýkoľvek."""))
    explore("""Krokuj GEM nad §\mathbb{R}§""", "Tretí riadok je súčet prvých dvoch. Vznikne nulový riadok?", Pic.Gem(listOf(row(1, 2, 3), row(2, 1, 0), row(3, 3, 3)), 0),
        "Áno: nulový riadok dá nulový determinant.", """GEM determinant mení len o nenulový násobok, nulu teda zachová; preto aj pôvodná matica má determinant §0§.""")
    thm("la1-k5-t-regularita")
    clip("k5-klouda-regularita")
    check("""§\mathbf{A}\in\mathbb{Z}_5^{3,3}§ a §\det\mathbf{A}=0§. Čo platí o hodnosti §\mathbf{A}§?""", "§h(\\mathbf{A})<3§", "§h(\\mathbf{A})=3§", "Z determinantu sa to určiť nedá", correct = 0,
        why = """Nulový determinant znamená, že matica nie je regulárna (Věta 5.24), a regulárna je práve pri §h(\mathbf{A})=3§ (Věta 3.35).""",
        wrong = mapOf(1 to """Pri §h(\mathbf{A})=3§ by bola regulárna a mala by nenulový determinant (Věta 5.24).""",
            2 to """Dá: §\det\mathbf{A}=0§ práve vtedy, keď matica nie je regulárna, teda §h(\mathbf{A})<3§ (Věta 5.24 a Věta 3.35)."""))
    clip("k5-klouda-nie-definicia")
    explain("Súčin áno, súčet nie", """Determinant súčinu je súčin determinantov. Klouda ukázal, prečo: každý krok GEM je násobenie maticou s determinantom §-1§, §\alpha§ alebo §1§, a regulárna matica je súčin takých matíc. Pre súčet matíc nič také neplatí a pozor na násobok: §\det(\alpha\mathbf{A})=\alpha^n\det\mathbf{A}§ pre §\mathbf{A}\in T^{n,n}§, nie §\alpha\det\mathbf{A}§.""",
        cards = listOf("la1-k5-t-sucin"))
    clip("k5-krasensky-sucet")
    thm("la1-k5-t-inverzia")
    check("""§\mathbf{A}\in\mathbb{R}^{3,3}§ je regulárna a §\det\mathbf{A}=4§. §\det\mathbf{A}^{-1}=§""", "§\\tfrac{1}{4}§", "§-4§", "§4§", correct = 0,
        why = """§\det\mathbf{A}\cdot\det\mathbf{A}^{-1}=\det\mathbf{E}=1§, preto §\det\mathbf{A}^{-1}=\tfrac{1}{4}§ (Důsledek 5.27).""",
        wrong = mapOf(1 to """Inverzia matice nedá opačné číslo, ale prevrátené: §4\cdot\tfrac{1}{4}=1=\det\mathbf{E}§.""",
            2 to """Súčin §\det\mathbf{A}\cdot\det\mathbf{A}^{-1}§ musí byť §\det\mathbf{E}=1§, a §4\cdot 4=16§."""))
    thm("la1-k5-t-transpozicia")
    check("Smieš pri výpočte determinantu použiť aj stĺpcové úpravy?", "Áno, len ich označ a nemiešaj ich v jednom kroku s riadkovými", "Nie, determinant sa počíta len riadkami", "Áno, stĺpcové úpravy determinant nemenia vôbec", correct = 0,
        why = """Transpozícia determinant nemení (Věta 5.28), preto pre stĺpce platí to isté ako pre riadky. Krásenský: „akorát tam prosím možná napište, tohle byla sloupcová úprava“.""",
        wrong = mapOf(1 to """Stĺpcové úpravy sú povolené: §\det\mathbf{A}=\det\mathbf{A}^T§ (Věta 5.28), takže všetko o riadkoch platí aj o stĺpcoch.""",
            2 to """Menia ho rovnako ako riadkové: prehodenie stĺpcov mení znamienko, násobok stĺpca násobí determinant."""))
    worked("Skúška 2. 2. 2026, príklad 3D", """Mějme §\mathbf{A}\in\mathbb{Z}_7^{2,2}§ splňující §\det\mathbf{A}=3§. Spočtěte, jakému číslu se rovná §\det(5\mathbf{A}^{-1})§.""", "Skúška 2. 2. 2026 (variant Bolzano), príklad 3D, 2 b", PravidlaPostup) {
        val f = Field.Zp(7)
        val (split, factor, compute) = PravidlaPostup
        val five2 = f.mul(5.q(), 5.q()); val inv3 = f.inv(3.q()); val v = f.mul(five2, inv3)
        split("""Výraz rozložím, lebo inverzná matica má prevrátený determinant (Důsledek 5.27). Násobok sa vytkne z každého riadku, preto vznikne mocnina (Věta 5.19, bod 2).""", """\det(5\mathbf{A}^{-1})=5^2\det\mathbf{A}^{-1}=5^2(\det\mathbf{A})^{-1}""")
        factor("""Matica je §2\times 2§ a §5§ sa vytkne z oboch riadkov, preto §5^2=25\equiv ${five2.tex(true)}§ v §\mathbb{Z}_7§.""", """5^2=25\equiv ${five2.tex(true)}\pmod{7}""")
        compute("""Inverzný prvok k §3§ je §${inv3.tex(true)}§, lebo §3\cdot ${inv3.tex(true)}=15\equiv 1\pmod 7§.""", """\det(5\mathbf{A}^{-1})=${five2.tex(true)}\cdot ${inv3.tex(true)}=${(five2 * inv3).tex(true)}\equiv ${v.tex(true)}\pmod{7}""")
    }
    practice("la1-k5-pravidla", solo = false)
    check("""§\mathbf{A},\mathbf{B}\in\mathbb{Z}_7^{n,n}§, §\det\mathbf{A}=2§ a §\det\mathbf{B}=5§. §\det(\mathbf{A}^2\mathbf{B}^{-1})=§""", "§5§", "§6§", "§4§", correct = 0,
        why = """§2^2\cdot 5^{-1}=4\cdot 3=12\equiv 5§ v §\mathbb{Z}_7§, lebo §5\cdot 3=15\equiv 1§.""",
        wrong = mapOf(1 to """§4\cdot 5=20\equiv 6§: vynásobil si §\det\mathbf{B}§. Inverzná matica má determinant §(\det\mathbf{B})^{-1}=5^{-1}=3§.""",
            2 to """§4=(\det\mathbf{A})^2§, chýba činiteľ §\det\mathbf{B}^{-1}=5^{-1}=3§: §4\cdot 3\equiv 5§."""))
    practice("la1-k5-pravidla", solo = true)
}

internal val K5Lessons = listOf(k5lDefinicia, k5lGem, k5lRegularita)
