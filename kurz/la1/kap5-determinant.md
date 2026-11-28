# BI-LA1 kap. 5: Determinant matice

Balík kapitoly: skriptá `chap-06.woo`, slajdy 5, kód rozvrhu S5; v appke téma `la1-k5` (`data/la1/Chapter5*.kt`,
výpočty `la/Det.kt`).

Stav k 28. 11. 2026: titulky 9. prednášky Kleprlíka (24. 11.), 9. prednášky Kloudu (25. 11.) a 10. prednášky
Krásenského (27. 11.) prečítané celé v častiach o determinante; časy citácií sú časy v nahrávke (tie isté, aké
používajú klipy). Čísla tvrdení z [cisla.tsv](cisla.tsv) (kapitola 5 vypočítaná 28. 11. tým istým pravidlom ako
kapitoly 2 až 4: jedno počítadlo pre všetky číslované bloky okrem obrázkov, otázok, dôkazov a riešení).

Nad týmto súborom: [ZASADY](../../docs/ZASADY.md) → [predmet](README.md). Citácie a surové zdroje: [kurz/README.md](../README.md).

## 1. Rozsah a zdroje

- „Permutace“: Definice 5.1 až Lemma 5.11, `chap-06.woo:185–464`; dodatok k permutáciám (Věta 5.47, Důsledek 5.49), `:2213–2330`.
- „Definice determinantu matice“, 2×2, 3×3, väčšie matice: Definice 5.12 až Poznámka 5.16, `:465–762`.
- „Determinant jednoduchých matic“: Věta 5.17, Příklad 5.18, `:764–852`.
- „Vlastnosti determinantu matice a GEM“: Věta 5.19 až Příklad 5.23, `:854–1296`.
- „Determinant a regularita“: Věta 5.24 až Věta 5.28, `:1298–1519`.
- „Výpočet determinantu pomocí GEM“: Postup 5.29 až Příklad 5.31, `:1521–1640`.
- Neodprednášané k 28. 11.: rozvoj podľa stĺpca a riadku (Poznámka 5.32 až Příklad 5.38), adjungovaná matica a
  Cramerovo pravidlo (Definice 5.39 až Věta 5.45).

**Paralelka 1, Kleprlík:** `la1-P9-par1-kleprlik` (24. 11., uid 3675636165), varieties do 1:05:32, potom determinant:
motivácia (GEM na 2×2 dá ad − cb, „determinuje, určuje tuhle soustavu“ 1:07:20), použitie pri vlastných číslach a
substitúcii, geometria (kosodĺžnik, záporné znamienko a orientácia) 1:10:41–1:13:16, permutácia ako bijekcia 1:13:29–1:16:42,
zápis (2,5,4,3,1) „není prvek R⁴“ 1:17:00–1:18:30, skladanie a inverzia 1:18:35–1:21:27, grupa ako zaujímavosť,
inverzia v permutácii ako „předbíhání“ a sgn (2,5,4,3,1) = −1 (7 inverzií) 1:22:47–1:28:01, transpozícia a jej
znamienko „kašlete na to“ 1:29:31–1:31:43, definícia a „definujte determinant a použité pojmy“ 1:31:51–1:33:59, 2×2 z
definície a det((1,2),(3,4)) = −2 1:33:59–1:37:26. Ďalej „příště si dokopíme ten determinant“ (1:37:26).

**Paralelka 2, Klouda:** `la1-P9-par2-klouda` (25. 11., uid 3675636333, nahrávka „partial“: má medzery, klipy z nej idú).
Od 7:13 celý determinant okrem rozvoja: definícia na tabuli a permutácie 8:05–20:34, motivácia 2×2 a 3×3 21:15–24:16,
geometria 24:35–25:47, permutácie podľa slajdov 25:47–45:17 (skladanie 28:05, inverzia 30:15, inverzie v permutácii
a sgn 33:19–36:46, sudé a liché 36:17, transpozícia a jej znamienko s argumentom 37:58–40:11, rozklad na transpozície
40:24–42:23, Lemma 5.11 42:36–44:10, Věta 5.47 a Důsledek 5.49 44:19–45:17), definícia 45:25, 2×2 det((3,1),(−1,2)) = 7
46:47–49:04, 3×3 Sarrus 49:07–56:08 (súčiny −18, 64, 35, −84, −120, −(−4); matica ((3,4,7),(1,6,8),(2,5,−1)) je nimi
určená, výsledok −119 nechal na doma), „Sarusovo pravidlo funguje jen pro matice 3 x 3“ 56:15–57:03, horná
trojuholníková 57:15–1:01:42, kroky GEM 1:03:46–1:23:42, regularita 1:23:49–1:25:47, „to není definice“ 1:25:48–1:27:24,
Postup 5.29 na príklade zo slajdov (det = 10) 1:27:24–1:32:52, det(AB) a myšlienka dôkazu 1:33:38–1:36:49, det A⁻¹ a
det Aᵀ 1:36:56–1:37:58; rozvoj „necháme na příště“.

**Paralelka 3, Krásenský:** `la1-P10-par3-krasensky` (27. 11., uid 3675636467), varieties do 14:33, potom značenie
súčtu cez množinu 15:03–17:35, motivácia 2×2 a 3×3 17:40–21:51, definícia na tabuli 21:51–24:16, geometria 24:16–27:57,
permutácie 27:57–47:22 (tabuľka permutácie (4,2,1,5,3), grupa, inverzie (4,2,1,5,3) a sgn = −1 37:43–43:54, „Definujte determinant“
na písomkách 41:43–42:36), definícia znova a 5×5 so „sudoku“ 47:26–56:04, 2×2 a Sarrus 56:20–58:50, varovanie pre 4×4
59:18–1:00:39, varovanie pre súčet a násobok 1:02:28–1:03:47, Věta 5.17 s dôkazom 1:03:48–1:08:50, nulový riadok 1:09:28,
dva rovnaké riadky 1:11:27–1:13:26, det Aᵀ bez dôkazu 1:13:28, násobok riadku 1:15:06, Věta 5.19 bod 3 1:16:08–1:19:43,
(G3) 1:19:55–1:22:58, (G1) trikom 1:23:00–1:26:28, „zaznamenat“ 1:26:28–1:27:29, Věta 5.24 s dôkazom 1:28:23–1:32:50,
stĺpcové úpravy 1:33:20–1:33:57, det(AB), det A⁻¹, det Aᵀ bez dôkazu 1:33:57–1:35:35, rozvoj len spomenutý 1:35:35–1:36:53.

Predošlé prednášky (Klouda 18. 11. `3675636332`, Krásenský 20. 11. `3675636466`) determinant len avizujú na konci.

## 2. Príbeh kapitoly, ako ho rozprávajú prednášky

1. **Problém.** Kedy má sústava so štvorcovou maticou práve jedno riešenie, bez opakovaného GEM? GEM na
   ((a,b),(c,d)) dá v rohu ad − cb; pri 3×3 šesť sčítancov (Kleprlík 1:06:42, Klouda 21:15, Krásenský 17:40).
2. **Nástroj.** Na zápis všeobecného vzorca treba permutácie a znamienko (všetci traja).
3. **Definícia.** Súčet cez S_n; z každého riadku aj stĺpca jeden prvok (Klouda 18:08, Krásenský „sudoku“ 54:09).
4. **Počítanie.** Pre 2×2 a 3×3 pravidlá, pre 4×4 nie (Klouda 56:15, Krásenský 59:18). Horná trojuholníková matica:
   súčin diagonály. GEM determinant mení, ale kontrolovane (Věta 5.19, Důsledek 5.21), z toho Postup 5.29.
5. **Čo z toho máme.** Regulárna ⇔ det ≠ 0 (Věta 5.24), det(AB), det A⁻¹, det Aᵀ; stĺpcové úpravy.
6. **Ďalej.** Rozvoj, potom vlastné čísla (kvôli nim „v podstatě ten determinant děláme“, Klouda 7:31).

## 3. Pojmy a tvrdenia (stav dôkazu)

| číslo | čo | dôkaz v appke |
|---|---|---|
| Definice 5.1 | permutácia, S_n | definícia (z pamäti) |
| Definice 5.5 | transpozícia | v lekcii slovom, karta (RefName) nie je potrebná |
| Definice 5.6 | inverzia v permutácii, znamienko | definícia (z pamäti) |
| Lemma 5.11 | sgn(π∘τ) = −sgn π | text (RefName), dôkaz „kašlete na to“ (Kleprlík), Klouda ho naznačil |
| Definice 5.12 | determinant | definícia (z pamäti), Varování 5.15 ako poznámka |
| Věta 5.17 | nulový riadok/stĺpec, horná trojuholníková | krátky zo skrípt; Krásenský ho dokázal slovom |
| Věta 5.19 | dva rovnaké riadky, násobok riadku, riadok ako súčet | krátky (zhrnutý zo skrípt); Klouda aj Krásenský myšlienku ukázali |
| Důsledek 5.21 | (G3) nemení, (G1) mení znamienko, GEM zachová nenulovosť | krátky zo skrípt |
| Věta 5.24 | regulárna ⇔ det ≠ 0 | **po riadkoch** (skúšky 2024 až 2026, 6 až 7 b) |
| Věta 5.25, Lemma 5.26 | det(AB) | krátky zo skrípt; Klouda myšlienku, Krásenský bez dôkazu |
| Důsledek 5.27 | det A⁻¹ = (det A)⁻¹ | **po riadkoch** (skúšky 2025, 2026, 4 až 6 b) |
| Věta 5.28 | det Aᵀ = det A | „nepreberá sa“: Klouda „nebudu ho dělat“, Krásenský bez dôkazu |
| Postup 5.29 | výpočet GEM-om | zdôvodnenie slovom |
| Věta 5.47, Důsledek 5.49 | sgn(π∘σ), sgn π⁻¹ | 5.47 „nebudeme po vás rozhodně chtít“ (Krásenský); 5.49 krátky zo skrípt, „byste měli umět dokázat“ |

Pozor na skriptá: text pred Postupom 5.29 odkazuje na „2. bod Věty 5.19“ (má byť Věta 5.17, bod 2) a riešenie Příkladu
5.31 pri prehodení riadkov na „Větu 5.19 bod 1“ (má byť Důsledek 5.21, bod 2). Appka tieto odkazy necituje.

## 4. Postupy

- **Inverzie a znamienko:** pri každom čísle zápisu spočítať menšie čísla za ním (Kleprlík „předbíhání“ 1:24:28,
  Krásenský 38:05, Klouda 33:49). Znamienko (−1)^I; párne = sudá permutácia (Klouda 36:17).
- **Skladanie:** (π∘σ)(k) = π(σ(k)), najprv vnútorná (Klouda 28:44, Kleprlík 1:19:10). **Inverzná:** π⁻¹(k) je poradie
  čísla k v zápise π (Klouda 31:27).
- **Sčítanec:** z riadku k prvok zo stĺpca π(k); súčin a znamienko (Krásenský 51:25–55:54).
- **2×2 a 3×3:** križové a Sarrusovo pravidlo; pre 4×4 nie (8 z 24 sčítancov; za Sarrus na 4×4 podľa Krásenského nula bodov,
  „někdy dokonce záporné body“).
- **Postup 5.29:** GEM do hornej trojuholníkovej, zaznamenávať (G1) mínus, (G2) 1/α, (G3) nič (Klouda 1:22:59,
  Krásenský 1:26:28), súčin diagonály. Klouda na príklade zo slajdov: ½·ř1, (G3), ř2 ↔ ř3, det = 10. Stĺpcové úpravy
  povolené, označiť ich a nemiešať v jednom kroku s riadkovými (Krásenský 1:33:25).

## 5. Značenie a terminológia

det A aj |A| („neplést s absolutní hodnotou“, skriptá; Klouda 45:41); S_n, n̂ = {1,…,n}; sgn π; I_π počet inverzií
(Kleprlík: „klidně to napište slovy“); e identita (Krásenský aj „id“). **Inverzia v permutácii ≠ inverzná permutácia**
(Varování 5.7; Krásenský „inverze permutace říká opravdu jenom blbec … normální je tomu říkat inverzní permutace“).
Permutácia nie je vektor z Tⁿ (slajdy; Kleprlík 1:17:30).

## 6. Čo kto zdôrazňuje, chce a zakazuje

- „Definujte determinant“ je na písomkách a chce aj S_n, permutáciu, znamienko a inverziu, „asi pět definic“
  (Krásenský 41:57–42:28; Kleprlík 1:33:26).
- Sarrus pre 4×4: body dole, „někdy dokonce záporné body“ (Krásenský 59:18).
- Nenulový determinant nie je definícia regulárnej matice (Klouda 1:25:48).
- det(αA) ≠ α det A, determinant súčtu vzorec nemá (Krásenský 1:02:28).
- Geometrická interpretácia nie je dôkaz (Krásenský po prednáške 1:42:20).
- Rozvoj: Krásenský „nebudeme po vás chtít ani to, abyste ji uměli formulovat“, ale hodí sa pri počítaní (1:35:44).

## 7. Typické úlohy (skúšky 2024 až 2026, MARAST)

Definícia determinantu so všetkými pojmami (6 b); permutácia súčinu písmen a jej znamienko, sčítanec s opačným
znamienkom; nenulový sčítanec so záporným znamienkom; najmenší rozmer pri počte sčítancov; determinant z definície
riedkej matice (nad ℤ₇); determinant s parametrom a regularita; det(αA⁻¹), det(αAᵀA) nad ℤₚ; vzťah det A a det A⁻¹
s dôkazom; determinant singulárnej matice s dôkazom; podobné matice (kapitola 6).

## 8. Časté chyby

Sarrus na 4×4; det(αA) = α det A; zabudnuté znamienko pri prehodení riadkov; krok a·ř2 − c·ř1 považovaný za (G3)
(Příklad 5.23); inverzia v permutácii zamenená s inverznou permutáciou; zlé poradie skladania.

## 9. Rozdiely medzi paralelkami

Kleprlík je o lekciu pozadu (k 24. 11. len definícia a 2×2). Klouda a Krásenský došli rovnako ďaleko; Krásenský
dokázal Vetu 5.24 aj 5.17 a zdôraznil stĺpcové úpravy, Klouda ukázal myšlienky dôkazov Viet 5.19 a 5.25 a počítal
príklad zo slajdov.

## 10. Nejasné a chýbajúce

- Tabuľu titulky nezachytia: Kloudova matica 3×3 je zrekonštruovaná zo šiestich súčinov, ktoré nahlas prečítal (všetkých
  šesť do seba zapadá); Krásenského matica 5×5 je a_ij = 10i + j podľa jeho slov.
- Stránka predmetu („Kam jsme na přednášce dle prezentací došli“) je za prihlásením; `reached` v rozvrhu preto nie je
  doplnený za 24. až 27. 11.
- Rozvoj, adjungovaná matica a Cramer: po prednáškach 1., 2. a 4. 12.

## 11. Surové zdroje

Titulky z endpointu titulkov servera appky (`/api/captions/<uid>`), prevedené do `kontext/txt/` ako
`la1-P9-par1-kleprlik.txt`, `la1-P9-par2-klouda.txt`, `la1-P10-par3-krasensky.txt`; skriptá `chap-06.woo`, slajdy
`bi-la1-prezentace-05.tex`; testy `testy-la1-zkouska.md`, MARAST.
