# Rubriky: za čo opravujúci strhávajú body

Celé riešenie príkladu sa píše na papier, odfotí raz a Pytagoras ho obodová ako opravujúci (Teo, 1. 12.;
`tutor/CeleRiesenie.kt`, `screens/CeleRiesenie.kt`, docs/TUTOR.md „Celé riešenie“). Čo smie strhnúť, je naše dáta:
`shared/src/commonMain/composeResources/files/rubriky/<kurz>.json`, načíta ich `data/Rubriky.kt`. Model pomenúva
strhnutia len z tohto katalógu; body počíta appka.

## Formát

- `zdroje`: id → `nazov` (ako sa cituje: „Dombek, prednáška 23. 11. 2026“), `rec` (id nahrávky, z ktorej je citát)
  alebo `pisomka` (id písomky v appke). `hlavicka` je hlavička zadania (`Course.paperHeader`), `skripta` skriptá.
- `strhy`: id → strhnutie. `co`: čo je zle, pár slov (ukáže sa študentovi); `body`: koľko stojí (odhad appky,
  písomky dávajú body za celý príklad) alebo `cela: true` (celý riadok bodovania); `druh`: `vysledok`, `vypocet`,
  `krok`, `zdovodnenie`, `zaver`, `chyba`, `forma`, `nezmysel`; `zdroje`: aspoň jeden. Citát z nahrávky má `t`
  (`h:mm:ss`) a `citat` (doslovne z titulkov, aj s chybami prepisu); citát zo zadania má len `citat` (musí byť doslova
  v texte niektorej písomky kurzu alebo v hlavičke); veta skrípt `veta` (id vety v appke). Šesť všeobecných
  (`vysledok`, `vypocet`, `krok`, `zdovodnenie`, `zaver`, `chyba`) platí pre každý príklad.
- `typy`: id generátora → `body` (koľko ten typ mal na písomke; `body_z` písomky, inak `odhad: true`), `riadky`
  (bodovanie: `text`, `body`, `vysledok: true` pri riadku s výsledkom, ktorý appka kontroluje; bez `riadky` sa berie
  bodovaný zoznam dôkazu na papier z generátora), `strhy` (id z katalógu), `uzna` (čo opravujúci výslovne uznávajú,
  so zdrojom; aby model netrestal napr. uhádnutú Bézoutovu rovnosť).
- `temy`: id témy → `strhy` pre typy témy bez vlastnej rubriky.

Príklad písomky (`PaperProblem`) sa boduje riadkami svojho `checklist`; katalóg strhnutí berie z typu `drill`.

## Ako sa hodnotí (kto čo rozhoduje)

1. Čítanie naslepo (len zadanie a čo hľadať, nikdy riešenie): prepis po riadkoch, hodnoty, ktoré študent napísal pre
   to, čo appka vie vypočítať (`Hladane` z častí generátora: `Answer.Numbers`, závery áno/nie), a čistú aritmetiku.
2. Appka porovná hodnoty so svojím výpočtom (trieda `x ≡ x₀ (mod M)` ako trieda, `Answer.Numbers.ok` pri úlohách
   s viac správnymi výsledkami) a prepočíta aritmetiku (`Pocty`).
3. Sudca (model) dá pri každom riadku bodovania strhnutia z katalógu s miestom na papieri a dôvodom.
4. Pravidlá appky (`vyhodnot`): neznámy kód sa zahodí; výsledok, ktorý appka potvrdila, nikto nenazve zlým; zlý
   výsledok podľa appky nikdy nemá plné body; nečitateľné alebo iný príklad sa neboduje. `CeleRiesenieTest` to
   overuje na každom type DML a každej písomke.

## Ako rubriku rozšíriť

1. Nájdi, čo vyučujúci hovoria: titulky z `/api/captions/<id>` servera appky (docs/CONTENT.md), hľadaj výroky
   o písomke a bodoch („strhávám“, „nedostanete body“, „musíte napsat“, „nestačí“, „častá chyba v písemkách“).
   Citát skopíruj doslova s časom; nič nevymýšľaj. Kde zdroj nič nehovorí, rubrika obsahuje len to, čo plynie zo
   zadania a zo skrípt.
2. Doplň strhnutie do `strhy` a jeho id k typom; nový typ do `typy` s bodmi z písomky.
3. `./gradlew :shared:jvmTest --tests '*.RubrikyTest' --tests '*.CeleRiesenieTest'`; potom harness
   (`scripts/tutor.sh cele …`, docs/TUTOR.md) na vzorkách typu.
