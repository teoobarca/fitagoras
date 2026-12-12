# Rubriky: za čo opravujúci strhávajú body

Celé riešenie príkladu sa píše na papier, odfotí raz a Pytagoras ho obodová ako opravujúci (Teo, 1. 12.;
`tutor/CeleRiesenie.kt`, `screens/CeleRiesenie.kt`, docs/TUTOR.md „Celé riešenie“). Čo smie strhnúť, je naše dáta:
`shared/src/commonMain/composeResources/files/rubriky/<kurz>.json`, načíta ich `data/Rubriky.kt`. Model pomenúva
strhnutia len z tohto katalógu; body počíta appka.

## Formát

- `zdroje`: id → `nazov` (ako sa cituje: „Dombek, prednáška 23. 11. 2026“), `rec` (id nahrávky, z ktorej je citát)
  alebo `pisomka` (id písomky v appke), alebo `wiki` (stránka študentskej wiki s naskenovanou opravenou písomkou).
  `hlavicka` je hlavička zadania (`Course.paperHeader`), `skripta` skriptá.
- `strhy`: id → strhnutie. `co`: čo je zle, pár slov (ukáže sa študentovi); `body`: koľko stojí (odhad appky,
  písomky dávajú body za celý príklad) alebo `cela: true` (celý riadok bodovania); `druh`: `vysledok`, `vypocet`,
  `krok`, `zdovodnenie`, `zaver`, `chyba`, `forma`, `nezmysel`; `zdroje`: aspoň jeden. Citát z nahrávky má `t`
  (`h:mm:ss`) a `citat` (doslovne z titulkov, aj s chybami prepisu); citát zo zadania má len `citat` (musí byť doslova
  v texte niektorej písomky kurzu alebo v hlavičke); veta alebo definícia skrípt `veta` (id vety či pojmu v appke);
  opravená písomka zo zdroja `wiki` má `opravene` (čo na nej bolo a čo s tým opravujúci urobil, s bodmi, ak sú
  čitateľné; mená študentov nikdy, skeny sa do repa nedávajú). `body: 0` je poznámka (len so zdrojom `opravene`, ktorý
  ukazuje, že sa za to body nestrhávajú): študent ju vidí bez bodov s vetou „Na písomke sa za to body zvyčajne
  nestrhávajú, ale píš to správne.“ `neoverene: true`: na opravenej písomke sme nevideli, koľko to stojí; cena je slovo
  vyučujúcich (nižšie „Kalibrácia“). Sedem všeobecných (`vysledok`, `vypocet`, `krok`, `zdovodnenie`, `zaver`, `chyba`
  a poznámka `veta`) platí pre každý príklad.
- `typy`: id generátora → `body` (koľko ten typ mal na písomke; `body_z` písomky, inak `odhad: true`), `riadky`
  (bodovanie: `text`, `body`, `vysledok: true` pri riadku s výsledkom, ktorý appka kontroluje; bez `riadky` sa berie
  bodovaný zoznam dôkazu na papier z generátora), `strhy` (id z katalógu), `uzna` (čo opravujúci výslovne uznávajú,
  so zdrojom; aby model netrestal napr. uhádnutú Bézoutovu rovnosť), `zavery: true` (každá voľba typu je výsledok,
  ktorý appka na papieri kontroluje, aj voľba medzi vzorcami, napr. „$h=2$ pre $a=1$“; voľby z pár slov ako „Áno“
  appka kontroluje vždy), `bez` (slová z otázky častí, ktoré appka na papieri nehľadá, lebo ich správna hodnota závisí
  od študentovej voľby, napr. súradnice „v tvojej báze“). Téma `papier` dáva katalóg príkladom písomky bez typu
  (definícia, dôkaz).
- `temy`: id témy → `strhy` pre typy témy bez vlastnej rubriky.

Príklad písomky (`PaperProblem`) sa boduje riadkami svojho `checklist`; katalóg strhnutí berie z typu `drill`.

## Ako sa hodnotí (kto čo rozhoduje)

1. Čítanie naslepo (len zadanie a čo hľadať, nikdy riešenie): prepis po riadkoch, hodnoty, ktoré študent napísal pre
   to, čo appka vie vypočítať (`Hladane` z častí generátora: `Answer.Numbers`, závery, množiny `Answer.Pick`, vlastné
   vektory študenta `Answer.Vectors`), a čistú aritmetiku. Príklad s GEM sa súbežne číta ešte raz čítačom GEM
   (matica po matici, ten istý ako pri fotke GEM po zlej odpovedi).
2. Appka porovná hodnoty so svojím výpočtom (trieda `x ≡ x₀ (mod M)` ako trieda, `Answer.Numbers.ok` pri úlohách
   s viac správnymi výsledkami, množina a vektory podľa pravidla časti, nie podľa jednej vzorky), prepočíta aritmetiku
   (`Pocty`) a každý krok GEM (`OverPostup`): GEM je sudcom aritmetiky, „chyba vo výpočte“ od modelu, keď appka
   prepočítala GEM aj ostatnú aritmetiku ako správne, neplatí; chybný krok GEM bez strhnutia appka strhne sama.
3. Sudca (model) dá pri každom riadku bodovania strhnutia z katalógu s miestom na papieri a dôvodom.
4. Pravidlá appky (`vyhodnot`): neznámy kód sa zahodí; výsledok, ktorý appka potvrdila, nikto nenazve zlým; zlý
   výsledok podľa appky nikdy nemá plné body (ani keď sudca dal len poznámku alebo strhnutie, ktoré dno zrušilo, ani po
   „zle prečítané“); riadok, ktorého každý výsledok je na papieri a appka ho potvrdila, si nechá aspoň polovicu svojich
   bodov (zaokrúhlené nahor), nech sudca strhne čokoľvek za formu, zdôvodnenie či krok (dno, `RiadokHodnotenia.dno`,
   súčet `HodnotenieCele.dno`), takže papier so všetkými výsledkami správne nikdy nemá 0; chýbajúci, neprečítaný alebo
   zlý výsledok na riadku dno ruší. Vrátené strhnutie („zle prečítané“) riadok preráta z cien rubriky: ostatné strhnutia
   vezmú, čo stoja, po dno. Chyba zápisu (druh `forma`) stojí body raz na papier: ten istý kód na ďalšom riadku sa
   ukáže, ale nestojí nič (`StrhNaPapieri.opakuje`). Nečitateľné alebo iný príklad sa neboduje. Koľkokrát sa to isté strhnutie opakovalo, appka len ukáže („Štvrtýkrát to isté.“): do bodov nevstupuje. `CeleRiesenieTest` to
   overuje na každom type a každej písomke oboch kurzov.

Fotka celého riešenia sa ponúka len typu s vlastnou rubrikou (`celeRiesenieV`); typ bez nej sa píše po častiach,
lebo bez rubriky a bez hodnôt, ktoré appka prepočíta, by fotka mohla dostať plné body so zlým výsledkom. V DML je bez
rubriky len otázky rozstřelu: ktoré uzávery relácie sú ekvivalencia či usporiadanie (odklikáva sa) a kombinatorika
(`dml-kom-*`, jedno číslo, ako ho rozstřel chce „jednoduše číslem“; od 2023/24 sa nepíše, ústna časť sa pýta len
teóriu). Ani jedna sa nepíše. V LA1 bez
rubriky (1. 12.) ostávajú krátke drily (počítanie po zložkách, počty a výpisy prvkov a podpriestorov v
$\mathbb{Z}_p^n$, štandardná báza, súčin ako kombinácia stĺpcov, počet regulárnych matíc, body priamky, ako vyzerá
obal) a šesť typov, ktoré rubriku ešte len dostanú: iná báza, báza zo súradníc, súradnice kombinácie, súbor so
zadanými bázami, sústava so zadanými riešeniami, ten istý zápis riešenia.

## Kalibrácia podľa opravených písomiek (3. 12.)

Teo: appka hodnotí o niečo prísnejšie než cvičiaci; má predpovedať skutočné bodovanie. Prešli sme naskenované opravené
písomky na študentskej wiki (DML a LA1 aj predchodcov ZDM a LIN): 1486 naskenovaných strán, 200 so značkami opravujúceho
alebo bodmi, 94 papierov prečítaných celých, 159 pozorovaní (chyba na papieri → čo opravujúci urobil). Body z písomiek staršieho kurzu sú slabší dôkaz
než z dnešného; kde body na skene nie sú, ráta sa len „bez poznámky“.

| strhnutie | pozorovania | rozhodnutie |
|---|---|---|
| „=“ namiesto „≡“, modul bez zátvoriek (`tc.rovnost`) | ZDM 2015: 2 papiere bez poznámky; LIN 2019: Z₅ bez „mod“, 8/8 | poznámka, 0 b |
| modul chýba alebo nie je jasný, kde sa mení (`tc.modul-zmena`) | žiadne strhnutie; ZDM 2015: „=“ pri označených moduloch 13 a 17 bez poznámky | 1 b, neoverené (Dombek 16. 11.), len pri nejasnom module |
| nepomenovaná veta, podmienky napísané (`veta`) | ZDM 2015 Euler bez mena; LA1 2023, BIE-LA1 2024: plné body | poznámka, 0 b |
| chýba záver indukcie (`mi.zaver`) | DML 2024 „cbd.“ 9/9; DML 2021 7/7 | poznámka, 0 b |
| riešenie a množina riešení zamenené (`la.mnozina`) | LIN 2019 vektor namiesto množiny 8/8; LA1 2023 opačne, len komentár, 6/6 | poznámka, 0 b |
| podmienka riešiteľnosti len citovaná (`tc.podmienka`, `zdovodnenie`) | ZDM 2015 „A DĚLÍ?“ −0,5 | 1 b ostáva |
| riešiteľnosť sústavy bez HST/hodností (`la.hst`) | LA1 2026: „nestačí“ −1, „vedlejší sloupec!“ −0,5 | 1 b ostáva |
| chýbajúca časť (`chyba`) | LA1 2026 −1 (celá časť) | celý riadok ostáva |
| chyba vo výpočte nesená ďalej (`vypocet`) | LA1 2026: 0 (2 papiere); DML 2021 logická chyba 5/10 | 1 b ostáva: zlý výsledok nikdy plné body |
| šípka či „⇒“ medzi pravdivými tvrdeniami, zvláštny zápis (`zapis`) | DML 2024 matice v zvislých čiarach 9/9; ZDM 2015 šípky medzi kongruenciami; BIE-LA1 2024 šípky v GEM 3/3 | poznámka, 0 b |
| krok, ktorý neplynie (`krok`) | DML 2021 zlý prepis vedúci k zlému záveru 5/10; LIN medzery v dôkaze −3 | celý riadok, keď dôvod, na ktorom krok stojí, neplatí (chyba vo výpočte je `vypocet`); šípka, na ktorej nič nestojí, je `zapis` |
| správny výsledok, ktorému chýba zdôvodnenie | 8 papierov so správnym výsledkom a bodmi: −0,5 (ZDM 26. 1. 2015), −0,5 (LA1 20. 10. 2026), inak 0 (z 6–7 b); „nestačí“ −1 (LA1 26. 10. 2026) bolo pri zlých riešeniach | dno: riadok s potvrdeným výsledkom si nechá aspoň polovicu |

Polbody: DML dáva len celé body (stránka kurzu), LA1 aj polovice; appka počíta v celých bodoch, takže −0,5 z LA1 sa
zaokrúhli na 1 b len pri `la.hst` a `zdovodnenie`, kde je aj −1. Riadky bodovania hovoria, čo treba zdôvodniť, nie
ktorou vetou: riešiteľnosť kongruencie zdôvodní aj krátenie so zmenou modulu a nesúdeliteľný koeficient (Věta 6.13),
existenciu inverzie aj nájdená a overená inverzia, zmenšenie exponentu aj priamo nájdená mocnina $\equiv 1$.

## Ako rubriku rozšíriť

1. Nájdi, čo vyučujúci hovoria: titulky z `/api/captions/<id>` servera appky (docs/CONTENT.md), hľadaj výroky
   o písomke a bodoch („strhávám“, „nedostanete body“, „musíte napsat“, „nestačí“, „častá chyba v písemkách“).
   Citát skopíruj doslova s časom; nič nevymýšľaj. Kde zdroj nič nehovorí, rubrika obsahuje len to, čo plynie zo
   zadania a zo skrípt.
2. Doplň strhnutie do `strhy` a jeho id k typom; nový typ do `typy` s bodmi z písomky.
3. `./gradlew :shared:jvmTest --tests '*.RubrikyTest' --tests '*.CeleRiesenieTest'`; potom harness
   (`scripts/tutor.sh cele …`, docs/TUTOR.md) na vzorkách typu.
