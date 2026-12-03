# Tútor cez ChatGPT

Pre používateľa sa pomocník volá **Pytagoras** (v appke, v README aj na stránke; Teo, 20. 11.). `tutor` a „tútor“
ostávajú technický názov v kóde a v tomto dokumente.

**Všeobecný tútor (Teo, 18. 11.).** Tútor nie je funkcia pre GEM, ale jedna slučka pre ľubovoľné miesto appky:
vstup = kde študent je (krok lekcie, karta vety či definície, príklad, písomkový príklad; `tutor/Miesto.kt` ich
serializuje z modelu appky), voliteľné fotky papiera a voliteľná otázka (bez nej „skontroluj mi to“). Model odpovedá
z miesta a z balíkov kurzu; čo vie appka vypočítať alebo overiť, je **nástroj** (`tutor/Agent.kt`, zoznam `Nastroje`)
a kde nástroj existuje, model ho musí použiť a jeho verdikt je záväzný. Nový nástroj = jedna položka v zozname, žiadna
nová obrazovka. Pôvodné reťazce sú nástroje: `over_postup_gem` (slepé čítanie GEM + `OverPostup` + fakty), `posud_papier`
(slepé čítanie textu + posúdenie bodov kontrolného zoznamu s citátom), ďalej `gem`, `la` (báza, LN, obal, súradnice
v ľubovoľnej, aj študentovej báze), `cisla` (Euklid, REA, inverzia, mocnina, kongruencie, ČVZ), `tvrdenie` (znenie zo
skrípt), `kurz` (balíky `kurz/**/*.md` pribalené pri builde do `files/kontext`). Úlohy s viac správnymi výsledkami sa
neposudzujú zhodou so vzorom, ale overením vlastnosti (`la`). Strop: 4 kolá, 10 volaní nástrojov na otázku.

V UI je jeden vstup: „Opýtať sa“ v hlavičke každého kroku, príkladu a písomkového príkladu (`LocalTutorMiesto`) a
„Odfoť riešenie“ pri každom kontrolnom zozname „na papier“ a v spätnej väzbe po zlej odpovedi; oboje otvorí ten istý
panel (`screens/TutorPanel.kt`), ktorý odpoveď kreslí komponentmi appky (verdikt GEM so študentovým krokovačom,
posúdené body zoznamu, karta vety `<veta cislo="…"/>`, krokovač nástroja `<krokovac ref="k1"/>`). Tútor vidí každý,
nie je za vývojárskym režimom ani za bránou; prvé použitie ukáže jednu obrazovku, čo sa posiela (fotka a text úlohy do
ChatGPT cez vlastný účet, tokeny len v telefóne), a prihlásenie. Čísla harnessu sa merajú a hlásia ďalej, podmienkou
viditeľnosti nie sú.

Pôvodný opis prípadu 1 (fotka GEM po zlej odpovedi) nižšie platí pre nástroj `over_postup_gem`.

## Pohyb a vstup (19. 11.)

Teo: „tútora chcem fakt veľmi poriadne zakomponovať“, „streaming a natívny feeling“. Odpoveď nie je prilepený chat:

- **Písanie** (`ui/Pisanie.kt`): text zo streamu ide na obrazovku po slovách stálym tempom, ktoré dobieha nárazy siete
  (aspoň 55 znakov/s, zvyšok sa zmenší na 1/e za 0,45 s); nikdy nie uprostred vzorca ani značky (`rez`), vzorec sa
  objaví celý vysádzaný, karta vety a krokovač celé na svojom mieste. Každé nové slovo nabehne za 260 ms (`Rich` kreslí
  cez hotový riadok, nič sa znova nerozkladá), riadky rastú len na konci. Posun drží koniec v zábere, kým študent sám
  neroluje hore; dole alebo novou otázkou sa znova pripojí. „Stop“ (tlačidlo odoslania počas písania) ukončí odpoveď
  tam, kde je, a ukáže všetko prijaté.
- **Čakanie** (`Cakanie`): tri bodky v zelenej appky a čo tútor robí („Čítam papier“, „Overujem výpočet“, „Hľadám
  vetu v skriptách“, `StavNastroja`); bez odhadu času. Prvý stav sa objaví v tom istom snímku ako ťuk. Počet za „ · “
  („Čítam papier · 7 riadkov“, strana sa číta ~12 s) sa mení sám, slová stoja (30. 11.: celý riadok predtým zablikal
  pri každom prečítanom riadku). Čakanie a prvé slová majú jedno miesto: riadok zmizne tam, kde začne odpoveď.
- **Posudok v kroku** (`PosudokKarta`, Teo 20. 11.): poradie ako pri opravenej písomke. Navrchu „Tvoj papier“, čo
  Pytagoras prečítal, bežným písmom (hneď po čítaní, ešte počas posudzovania; nad 10 riadkov prvé riadky a „Zobraziť
  celé“), potom verdikt, prvá veta ako dôvod a zvyšok pod obyčajným nadpisom „Čo opraviť“ (bez čiary a farby). Verdikt
  ide v schéme prvý, appka ho ukáže hneď, ako ho stream pomenuje (`verdiktVPrude`, len zobrazenie; platí posudok
  rozobraný na konci), na mieste čakania; karta sa zafarbí (zelená uznal, terakota neuznal), farbu má len verdikt.
  Žiadny riadok, ktorý len hovorí, kto hovorí: v paneli to povie hlavička, v kroku verdikt („Pytagoras by to
  neuznal“). Kontrola GEM má to isté poradie; že chybu našiel výpočet appky, hovorí pod verdiktom „Každú úpravu
  prepočítala appka.“
- **Vstup**: fotky z foťáka čakajú pod poľom (odobrať, pridať), Enter alebo kláves odoslania pošle. Tiché čipy podľa
  miesta (`navrhy`: pri zlej odpovedi „Kde mám chybu?“, pri príklade „Ako začať?“, „Vysvetli mi riešenie“, kde je papier
  „Odfotiť riešenie“) len v prázdnom paneli, pod otázkou „Na čo sa chceš opýtať?“; s prvou otázkou zmiznú a pole sa
  nikdy nepohne (30. 11.: rad pri poli sa po každej odpovedi objavil a posunul ho). Druhá otázka počas písania čaká na
  prvú (jedna história).
- **Prechody** (30. 11.): okno Pytagora príde a odíde krátkym zjavením s malým zdvihom (240/140 ms), prihlásenie
  a panel sa prelínajú, v kroku tlačidlo „Odfoť riešenie“ prejde do karty posudku v tom istom mieste, karta rastie
  do toho, čo príde („Tvoj papier“, verdikt, riadky), a cesty ďalej sa po verdikte zjavia. Systémové „obmedziť pohyb“
  (Android: mierka animácií 0, web: `prefers-reduced-motion`, `calm()`) vypne zjavenia, posuny aj nábeh slov.
- **Skutočné streamy**: `scripts/tutor.sh tutor … --zaznam FILE` zapíše udalosti streamu tak, ako ich dostane
  obrazovka (kúsky textu, stavy, resety, skorý verdikt, s časom, bez tokenov), `--stop-po N` zastaví po N znakoch ako
  „Stop“. 11 záznamov z 19. 11. (otázky s nástrojmi `la`, `tvrdenie`, `cisla`, `gem`, značky `<veta/>` a
  `<krokovac/>`, `$$…$$`, posudok papiera a GEM z Teových fotiek, dve zastavenia) je v
  `shared/src/jvmTest/resources/tutor/stream/`; `StreamZaznamyTest` ich prehrá cez písanie na virtuálnych hodinách:
  na obrazovke je vždy začiatok prijatého textu, nikdy otvorený vzorec ani značka, na konci celá odpoveď.
- **Prihlásenie** sa dá pri „Čakám na prihlásenie“ zrušiť (`zrusPrihlasenie`: telefón zavrie poslucháča na
  127.0.0.1, web zabudne rozbehnutý pokus). Keď prihlásenie vyprší uprostred (alebo chýba povolenie plánu), chyba
  ponúkne prihlásenie na mieste (v kroku jeho vlastná obrazovka, aby web dostal pole na vloženú adresu) a otázka alebo
  fotka, ktorá na ňom zlyhala, ide po návrate znova sama. Chyba má jednu cestu ďalej; pri limite plánu odkaz do
  ChatGPT, kde je vidieť, kedy sa obnoví (hneď „Skúsiť znova“ by len znova zlyhalo).
- **Meno**: pokyny hovoria, že sa volá Pytagoras, ale nepredstavuje sa (30. 11.: 4 z 8 odpovedí začínali „Som
  Pytagoras.“, hoci meno je v hlavičke; po zmene 0 z 8; slepý sudca na tých istých 8 otázkach: 0 matematických chýb na oboch stranách, nič prezradené,
  skóre 40 nové / 36 staré, rozdiely len v úvodnej vete).
- **Overenie pohybu**: `TutorPohybTest` (desktop, virtuálny čas, model s časovaním skutočných záznamov: strana čítaná
  riadok po riadku, kolo nástroja, nárazy tokenov) zapíše snímky každých 40 ms s `-Ppohyb.out=DIR` (`-Ppohyb.dark=true`
  tmavá) pre štyri cesty: otázka a ďalšia otázka, fotka dôkazu v kroku, prihlásenie a návrat, chyba siete; bez neho
  sa preskočí. Video: `ffmpeg -framerate 25 -pattern_type glob -i 'DIR/papier/*.png' …`.

## Celé riešenie (1. 12.)

Teo: „nechcem, aby to bolo navádzané… tlačidlo, kde odfotím riešenie celého príkladu a FITagoras ho ohodnotí“, ako
opravujúci písomky. Každý príklad typu s vlastnou rubrikou (okrem rozcvičky, tá je rýchly odhad) sa najprv ponúkne celý
na papier a jedna fotka („Odfotiť riešenie“); písanie častí („Zadať výsledky“) je druhá cesta. Typ bez rubriky sa píše
po častiach (docs/RUBRIKY.md). To isté v príklade na čas (po napísaní) a v celej
písomke na čas: pod každým príkladom fotka, hodnotí sa až po odovzdaní, všetky naraz; príklad bez fotky (alebo s
fotkou, ktorá sa nedala ohodnotiť) ide do sebakontroly ako predtým. Body idú tam, kam body z písania: `onScore`
podiel, `ok` len pri plných bodoch, nikdy „s pomocou“; v písomke body po riadkoch jej rubriky.

- **Kto čo rozhoduje** (`tutor/CeleRiesenie.kt`): čítanie naslepo (prepis, hodnoty pre to, čo appka vie vypočítať, čistá
  aritmetika v prísnom zápise) → appka porovná hodnoty so svojím výpočtom a prepočíta aritmetiku (`Pocty`) → sudca
  (model) dá strhnutia len z katalógu rubriky ([RUBRIKY.md](RUBRIKY.md)) s miestom na papieri a dôvodom → pravidlá
  appky (`vyhodnot`): zlý výsledok podľa appky nikdy nemá plné body, potvrdený výsledok nikto nenazve zlým,
  nečitateľné alebo iný príklad sa neboduje. Body počíta appka z rubriky. Úloha s viac správnymi výsledkami
  (Bézoutova dvojica, partikulárne riešenie LDR) má `Answer.Numbers.ok`, trieda `x ≡ x₀ (mod M)` sa porovnáva ako trieda.
- **Obrazovka** (`screens/CeleRiesenie.kt`, `screens/VerdiktNaFotke.kt`, od 2. 12.): verdikt je študentova vlastná
  fotka, označená ako opravená písomka. Teo: „nechcem, aby to bolo statické… nech ti tam LLM-ko načíta riadky“, „viac
  AI-native“. Body a jedna-dve vety Pytagora o tomto papieri (`zhrnutie`, sudca ho píše posledné; keď appka sudcovi
  strhnutie zobrala alebo pridala, veta sa nezobrazí, lebo by mohla body popierať); fotky so značkami (pero
  opravujúceho: podfarbenie a podčiarknutie riadku, číslo strhnutia; potvrdená hodnota tichá fajka), ťuk na fotku ju
  zväčší (1–5×, posun, dvojťuk), ťuk na značku otvorí to strhnutie (body, prečo, oprava appky, „Pytagoras tam
  prečítal“, „Odkiaľ je pravidlo“, „Spýtať sa Pytagora“; pri opakovanom „Tretíkrát to isté“, `Store.strhy`); body
  po riadkoch rubriky, veta len pri strate; čo appka prepočítala; „Čo Pytagoras prečítal“ zbalené, s „Odfotiť
  znova“; riešenie. Strhnutie bez miesta (niečo chýba) alebo na riadku bez dôveryhodnej oblasti je len v zozname,
  bez značky. Kým sa hodnotí, fotka je hore a strhnutia na nej pribúdajú, ako ich sudca píše (fázy `STRHY` → `BODY`
  → `HOTOVO`); body sa ukážu, až keď sú konečné.
- **Značky na fotke**: čítač dá pri každom riadku fotku a obdĺžnik v zlomkoch fotky, ako bola poslaná (`Oblast`);
  starší model bez oblastí dá plný verdikt bez značiek. Značka sa kreslí len na dôveryhodnú oblasť
  (`doveryhodneOblasti`): v rámci fotky a veľká ako riadok, v najdlhšom rade riadkov, ktoré idú po strane dole
  (s toleranciou pol riadku), dva riadky s tou istou oblasťou ani jeden, a strana s viac ako pätinou pokazených
  riadkov žiadnu. Zlá červená značka je horšia než žiadna. Harness meria (`Lokalizacia`, riadky prečítané priradí
  k napísaným podľa textu, oblasť k riadku, ktorý najviac prekrýva) a `CeleRiesenieTest` drží, že strhnutie
  ukázané počas hodnotenia vo verdikte zostane.
- **Text modelu na obrazovke** (`tutor/TextModelu.kt`, 3. 12.): čítač aj sudca píšu TeX vnútri JSON a spätná lomka
  v ňom nie vždy prežije (prvý skutočný papier: „19²⁴equiv1":"pmod52“). V 6 586 odpovediach z 1.–2. 12. ju
  2,6 % odpovedí sudcu stratilo: riadiaci znak („\u0000gcd“, tabulátor zo `\times`), JSON interpunkcia
  (`\":\"pmod`), zdvojená (`\\in`) alebo nalepené písmená (`\badcdot`). Každý text modelu ide cez `opravTex`
  (vráti príkaz, ktorý sadzba pozná) a `jeVysaditelny`; veta sudcu, ktorá ani potom nie je matematika a slová, sa
  nezobrazí (na cache 37 z 5 214, inak 282 opravených, 0 pokazených; 37 480 riadkov čítača sa vysadí všetky).
  Parser JSON necháva neznámu escape sekvenciu ako TeX (`\equiv`, `\underline`). `TextModeluTest` na skutočných
  odpovediach.
- **Skutočná fotka nie je sken** (3.–4. 12., prvé Teove papiere: „Časť papiera sa nedala prečítať“, 6/10 bez
  značiek; papier na tretine záberu, klávesnica, podložka, pero, papier bokom, nad čiarou iný príklad). Čo čítač
  naozaj dostane (sonda `scripts/tutor.sh sonda --rozlisenie`, terra low): `detail: high` stiahne obrázok na ~1 830 px
  dlhšej strany (2 942 tokenov pri 2 048, 3 072 aj 4 096 px), takže papier na tretine fotky má pre čítača ~1 100 px.
  - **Výrez strany** (`tutor/Strana.kt`, `vyrezStrany`): na kópii 384 px nájde papier (svetlá sivá plocha, ktorá
    rastie po malých krokoch jasu a leží celá v zábere; čistý štvoruholník sa narovná o svoj uhol), fotka sa pred
    zmenšením na 2 048 px oreže na papier s okrajom 3 % (`Vyrez.rez`, Android `TutorFotak.naStranu`, web `cutPhoto`).
    Výrez je to, čo ide čítaču aj čo študent vidí, takže oblasti riadkov netreba prepočítavať. Neistota (papier
    dotýka okraja záberu, papier na bielom stole, výrez by nechal viac ako 80 %) nechá fotku celú.
  - **Otočený papier**: čítač hlási `otocenie` každej fotky; keď je fotka otočená, appka ju otočí (`otocJpeg`:
    Android Bitmap, web a JVM Skia) a prečíta znova, najviac dvakrát (`ohodnotCele`). Študent vidí narovnanú fotku a
    značky na nej. Lokálny odhad smeru písma (profily atramentu) zlyhal na prvej skutočnej fotke, preto rozhoduje čítač.
  - **Iný príklad na papieri**: čítač prácu iného príkladu vynechá (riadky, hodnoty, výpočty), sudca za ňu nestrháva.
  - **Neprečítaná časť** (`HodnotenieCele.castNeprecitana`, `necitaneRiadky`, `neprecitane`): pod číslom „Zatiaľ len
    z prečítanej časti papiera“, číslo nie je zelené; panel „Časť papiera Pytagoras neprečítal“ s „Odfotiť znova“;
    neprečítané riadky sú na fotke prerušovaným rámikom s otáznikom (susedné jedným); strhnutie, ktoré môže stáť na
    neprečítanom, je sivé („Stojí na neprečítanom mieste, nemusí to byť chyba.“). Body sa nemenia.
  - **Harness**: `cele hodnot|kresli --zdaleka` (rám 12 MP, papier 25–40 %, ±18°, perspektíva, stôl s vecami,
    nerovné svetlo, menšie písmo), `--vyrez` (cesta appky: výrez, narovnanie), `--otoc`, `--ine`, `--odrez`;
    `cele skutocna --foto F --ciel C` (skutočná fotka cestou appky), `cele najdi --typ T --text S`.
  - **Meranie** (3. 12., terra low + sol medium, pred → po): 90 papierov z diaľky: zle prečítané čísla na 19 → 10
    papieroch, výška strany u čítača 1145 → 1401 px, značky nakreslené 38 → 40 a zadržané 22 → 15 (zlé 0 → 0),
    zhoda 79 → 77, správny papier stratil body 1 → 2 (dml-tc-slovna-1 číta „≡“ ako „=“ aj na čistom výreze),
    zlý výsledok za plné body 0 → 0. Otočené (33): narovnané všetky čitateľné fotky, značky 0 → 14. Iný príklad (30):
    jeho riadky v prepise 112 → 0. Odrezaná strana (27): odrezané písmo označené 11/13 → 10/13, celé písmo omylom
    označené 7/14 → 2/14. Hľadanie strany offline: z diaľky 285/457 orezaných, strana vždy celá; skeny 2/552.
- **Fotky v teste na čas prežijú proces** (`FotkyNacviku`, `state/Odkladisko.kt`): s bežiacim testom sú mimo pamäte,
  na Androide súbory v `noBackupFilesDir`, na webe IndexedDB stránky (localStorage drží len pár MB textu). Záznam behu
  (koniec na hodinách steny, odovzdaný) je pri nich, takže Android po zabití procesu vráti test aj s oznámením a web po
  obnovení stránky fotky; odovzdaný a ešte neohodnotený test otvorí hodnotenie znova (`AppState.resumeMock`). Zmažú sa
  po uložení alebo opustení hodnotenia, pri novom teste a 12 h po konci. Web neudrží: súkromné okno po zatvorení,
  vymazanie dát stránky (Safari po 7 dňoch bez návštevy, ak appka nie je na ploche), plné úložisko; vtedy appka pod
  fotkou povie, že sa neuložila. `CeleFlowUiTest` (fotka pred smrťou procesu ohodnotená po reštarte),
  `scripts/web-check.py` (obnovenie stránky). Strom prístupnosti Compose na webe (1.12) sa po prvom dialógu (foťák,
  potvrdenie odovzdania) prestane dopĺňať až do obnovenia stránky; v appke sa to bez náhrady každého dialógu opraviť nedá.
- **Bez siete**: `UkazkovyTutor` odpovedá na obe volania (`UkazkaCele`), web s `?tutor=ukazka` (kontrola
  `scripts/web-check.py`), `CeleFlowUiTest`, `CeleShots`.
- **Harness**: `scripts/tutor.sh cele export --out F.json [--typy a,b | --kurz la1]` (typy s úlohou, rubrikou, vzorom
  a časťami), `cele hodnot --sada F.jsonl --out DIR` (vzorky ako fotky rukopisu `Rukopis.nakresliText`, tou istou
  cestou ako telefón; správa po typoch: zhoda, správne bez straty, zlý výsledok s plnými bodmi), `cele kresli` (len
  fotky). Cache drží, čo povedali modely, zvlášť čítanie a sudcu podľa ich vstupu; pravidlá appky sa prerátajú pri
  každej správe.
- **Merané 1. 12.** (terra low číta, sol medium hodnotí, cez ChatGPT prihlásenie): 15 typov 2. písomky DML × 6 papierov
  ako fotky rukopisu (správne; forma; zlý postup so správnym výsledkom; chyba vo výpočte; chýba zdôvodnenie;
  nečitateľné alebo iný príklad), 90 spolu. Zhoda pomenovaných strhnutí 85/90, každý typ aspoň 5/6; správny papier
  so stratou bodov 0/15; papier so zlým výsledkom s plnými bodmi 0 (aj `CeleRiesenieTest` na každom type a písomke);
  medián 20 s. Nezhody: sudca miernejší než autor vzorky (inverzia „$\gcd>1$, teda neexistuje“, čo Legerský
  výslovne uznáva; dosadenie bez úpravy prvej kongruencie, ktoré je matematicky správne) alebo iný kód pre tú istú
  chybu. Cestou opravené: vynechaný modul len tam, kde sa mení (inak 4 správne papiere stratili bod), „chýba“ len pri
  úplne chýbajúcom riadku, nesúdeliteľné moduly podľa ČVOZ, text modelu, ktorý sa zacyklil, sa nezobrazí.
- **Všetky typy DML a LA1 (1. 12., druhé kolo).** Každý typ, ktorý DML generuje, má vlastnú rubriku (21 nových: zvyšok
  indukcie, množín a teórie čísel; relácie a logiku appka negeneruje); LA1 má rubriku pre 27 typov písomky a skúšky
  (GEM a množina riešení, hodnosť, inverzia, podpriestory, bázy a súradnice, parametre, Frobeniova veta, variety,
  determinanty) a fotka je pri nich prvá. Appka okrem čísel a záverov kontroluje aj množiny (`Answer.Pick`) a vlastné
  vektory študenta (`Answer.Vectors`, podľa vlastnosti); GEM na papieri súbežne prečíta čítač GEM a prepočíta engine
  (`OverPostup`), ten je sudcom aritmetiky (pri determinantoch nie: smú stĺpcové úpravy). Harness: 6 papierov na typ
  (správne; forma; zlý postup so správnym výsledkom; chyba vo výpočte; chýba zdôvodnenie alebo záver; nečitateľné
  alebo iný príklad), matice ako skutočný reťazec GEM (riadok `M:`, determinant `D:`), cache zvlášť pre čítanie
  a sudcu. Merané 1. 12.: DML 126 papierov, zhoda 121/126, každý typ aspoň 5/6; LA1 162 papierov, zhoda 153/162,
  každý typ aspoň 5/6; správny papier so stratou 0, zlý výsledok s plnými bodmi 0; medián 18 s (DML), 23 s (LA1).
  Nezhody: sudca miernejší pri chýbajúcom zdôvodnení alebo označení odpovede, alebo iný kód tej istej chyby.
  Cestou opravené: čítač písal počty v $\mathbb{Z}_p$ ako celočíselné rovnosti (appka hlásila nepravdivú chybu),
  sudca pri LA1 bral „=“ v $\mathbb{Z}_p$ ako chybu kongruencie, riadky rubriky zviazané s jednou variantou
  generátora, nepravdivé tvrdenie na papieri sudca prehliadol.
- **Značky merané 2. 12.** (tie isté sady, terra low číta aj oblasti, sol medium hodnotí): oblasť na riadku, ktorý
  čítač prečítal, DML 1327 z 1340 (99,0 %), LA1 2000 z 2053 (97,4 %); dôveryhodných 1332 a 2021. Strhnutí s miestom
  86 a 93, značka nakreslená pri všetkých, zadržaná 0, na inom riadku 0; nezávislá kontrola (model, ktorý značky
  nekreslil) našla 178 zo 179 značiek na riadku, o ktorom strhnutie hovorí, 1 čiastočne (zachytila aj susedný
  riadok), 0 inde. Zostáva: na 1 papieri z 288 čítač stlačil oblasti celej strany o 1–3 riadky vyššie, v poradí a
  veľké ako riadok; pravidlo to nespozná (12 dôveryhodných oblastí na inom riadku, žiadne strhnutie tam nepadlo).
  Zhoda strhnutí DML 119/126 (predtým 121), LA1 151/162 (153); správny papier so stratou 0, zlý výsledok s plnými
  bodmi 0; papiere, ktoré sa zmenili, sú pri opakovaní šum (3× starý aj nový pokyn sudcu na tom istom čítaní).
  Cestou opravené: harness priraďoval krátky riadok dlhšiemu susedovi a „−727 = (−47)·15 − 7“ riadku „727 = 47·15 + 7“
  (zlé značky, ktoré zlé neboli); body sa ukazovali skôr, keď v odpovedi prišlo zhrnutie pred strhnutiami.

## Kde je čo

| čo | kde |
|---|---|
| prihlásenie (PKCE, poslucháč na 127.0.0.1, vloženie callback URL, overenie ID tokenu, obnova s rotáciou, revokácia) | `shared/src/jvmCommonMain/.../tutor/siwc/Siwc.kt` |
| klient Responses (`stream:true`, `store:false`, SSE, chyby → `TutorChyba.Druh`) | `.../tutor/siwc/HttpResponses.kt` |
| trezor: telefón Keystore AES-GCM v `noBackupFilesDir`, harness súbor 0600 v `~/.fitagoras` | `androidMain/.../tutor/KeystoreTrezor.kt`, `jvmMain/.../tutor/harness/SuborovyTrezor.kt` |
| čítanie (pokyn, schéma `Prepis`, slepé: len zadanie, nie riešenie) | `commonMain/.../tutor/Prepis.kt`, `Retazec.kt` |
| kontrola enginom | `commonMain/.../tutor/OverPostup.kt`, zápis buniek a úprav `Zapis.kt` |
| ktoré GEM úloha chce (z jej vlastného riešenia, `GemWalk.pole`) | `commonMain/.../tutor/Ulohy.kt` |
| nadpis (píše appka), vstup a pokyn vysvetlenia | `commonMain/.../tutor/Retazec.kt` |
| krokovače verdiktu (študentov postup, správny krok) | `commonMain/.../screens/Tutor.kt`; karta v `screens/Settings.kt` |
| foťák (CameraX v appke), služba v popredí, pripojenie | `androidMain/.../tutor/TutorFotak.kt`, `AndroidTutor.kt` |
| web: prihlásenie vložením adresy, klient cez `fetch`, výber fotky | `wasmJsMain/.../tutor/WebSiwc.kt`, `WebResponses.kt`, `WebTutor.kt`, `resources/web.js` |
| harness | `jvmMain/.../tutor/harness/`, spúšťa `scripts/tutor.sh` (`tutor --miesto <route> [--otazka …] [FOTKA…]`, `papier posud`) |
| všeobecná slučka, nástroje, značky | `commonMain/.../tutor/Agent.kt`; miesto `Miesto.kt`; papier `Posudok.kt`, `NaPapier.kt` |
| panel a vstup | `commonMain/.../screens/TutorPanel.kt`, prvé prihlásenie a bloky `screens/NaPapier.kt` |
| celé riešenie z fotky (čítanie s oblasťami, kontroly appky, sudca, pravidlá; obrazovky, značky na fotke; meranie značiek) | `commonMain/.../tutor/CeleRiesenie.kt`, `screens/CeleRiesenie.kt`, `screens/VerdiktNaFotke.kt`, `jvmMain/.../tutor/harness/Lokalizacia.kt`, rubriky `data/Rubriky.kt` a `files/rubriky/{dml,la1}.json` |
| fotky testu na čas mimo procesu | `commonMain/.../state/Odkladisko.kt`, `jvmCommonMain/.../state/SuboroveOdkladisko.kt`, `wasmJsMain/.../web/WebOdkladisko.kt` |

## Web (18. 11.)

Teo: tútor aj „z webu pre iPhone“, hoci webovú cestu dokumentácia OpenAI nepopisuje. Na webe beží tá istá slučka,
inak len prihlásenie, sieť a foťák (`shared/src/wasmJsMain/.../tutor/`):

- **Prihlásenie** (`WebSiwc.kt`): ten istý verejný klient, PKCE a presmerovanie na `http://127.0.0.1:1455/auth/callback`
  ako na telefóne. Na 127.0.0.1 v prehliadači nič nepočúva, prihlásenie skončí na stránke „nedá sa pripojiť“ a študent
  jej adresu skopíruje späť do appky (záchranná cesta telefónu; tlačidlo „Vložiť skopírovanú adresu“ číta schránku, pole
  pod ním je pre prehliadač, ktorý schránku nedá). Nové okno sa otvára ešte v ťuknutí a adresu dostane po výpočte PKCE.
- **Tokeny** sú v `localStorage` tohto prehliadača (kľúč `fitagoras.tutor`), nešifrované; idú len na `auth.openai.com`
  a `api.openai.com` priamo zo stránky (obe odpovedajú CORS `*`, overené 18. 11. aj na skutočný POST). Náš server ich
  nevidí. Dokumentácia pre plánové prihlásenie odporúča tokeny mimo úložiska prehliadača: to je vedomá odchýlka.
- **ID token** sa neoveruje podpisom: JWKS (`/.well-known/jwks.json`) nemá CORS, stránka ho neprečíta. Prišiel priamo
  z token endpointu cez TLS, čo OpenID Connect Core 3.1.3.7 (6) pripúšťa namiesto podpisu; iss, aud, exp, nonce a sub
  sa kontrolujú.
- **Foťák**: výber súboru prehliadača (iOS ponúkne fotoaparát aj knižnicu), JPEG najviac 2048 px bez EXIF (canvas).
- **Riziko**: OpenAI môže túto cestu kedykoľvek zatvoriť (CORS, presmerovanie, kontrola klienta). Každé zlyhanie je
  `TutorChyba` a obrazovky padnú späť na cestu bez AI („Mám to / Nemám“), ako pri vyčerpanom limite.

## Ako kontroluje engine

Krok $M_k \sim M_{k+1}$ je správny práve vtedy, keď majú obe matice rovnaký riadkový priestor (riadkové úpravy sú
invertovateľné). Preto prejde ľubovoľné poradie a mix úprav aj nenapísané úpravy. Zlý riadok je riadok mimo
predošlého riadkového priestoru. Bunku engine menuje:

- **isto**, keď ju určujú študentove napísané úpravy, alebo keď každá kombinácia jedného či dvoch starých riadkov,
  ktorá sedí so zvyškom riadku, ukazuje na tú istú bunku s tou istou hodnotou;
- **pravdepodobne** („najskôr má byť…“), keď úpravy napísané nie sú a bunku určí úprava, na ktorú ukazujú ostatné
  riadky toho istého ∼ (riadok sám ostáva, odčíta sa ten istý riadok ako v ostatných). Takto to číta človek, ale
  nie je to dôkaz;
- inak len riadok.

Či je zlá hodnota chyba študenta, alebo zlé prečítanie, rozhodne ďalší krok: chyba sa šíri, zlé prečítanie nie.
Keď ďalší krok sedí s opravenou hodnotou, appka sa opýta („Neviem rozlíšiť jedno číslo“) a odpoveď prepočíta engine bez modelu. Chyba
v poslednej matici nemá ďalší krok, preto je značka sivá a vedľa nej „Prečítal som zle, je tam …“.

**Súdržnosť.** Krok, ktorý zachová riadkový priestor, no posunie prvý nenulový prvok niektorého riadku doľava (po
zoradení riadkov), nie je krok GEM: takmer vždy ide o riadky susedných matíc prečítané do seba. Engine vtedy vráti
`NESUDRZNE` a appka povie „Neviem spoľahlivo prečítať, ktorá matica je ktorá“ a nič neoznačí. Radšej „neviem
prečítať“ než nepravdivá veta. Nedokončený postup je podmienka, nie tvrdenie: „Posledná matica na fotke ešte nie je
hotová; ak máš na papieri ďalšiu, odfoť celý postup.“

**Foťák** radí len „Odfoť svoje riešenie, celý papier ostro“; orezanie ani „jedna úloha na fotku“ nie je. Strana môže
mať viac úloh (Teove pracovné strany z 18. 11.): čítač celý prepíše len reťazec zadanej úlohy, z ostatných dá prvú
maticu a engine ich podľa nej odloží (`INE_ZADANIE`). Reťazec, ktorý pokračuje na ďalšom riadku a čítač ho rozdelil,
engine spojí (`spojPokracovania`). Na 17 skutočných fotkách (12 strán s viacerými úlohami) bola vybraná správna
úloha 17/17.

## Harness

Beží tým istým kódom ako telefón, na počítači cez ChatGPT prihlásenie (nie platené API). Zostavenie raz:
`./gradlew :shared:tutorHarness`, potom bez Gradle:

| príkaz | čo |
|---|---|
| `scripts/tutor.sh login` | vypíše URL a čaká na callback na 127.0.0.1:1455 (z iného počítača cez `ssh -N -L 1455:127.0.0.1:1455 <stroj>`); `login --url '<adresa>'` dokončí s vloženou adresou |
| `stav`, `modely`, `obnov`, `odhlas` | pripojenie, modely účtu, vynútená obnova s rotáciou, revokácia |
| `data k --n 12000` | **K**: engine bez modelu na vygenerovaných postupoch (simulátor študenta `Student.kt`, chyby E1–E6, E9) |
| `data fotky --out DIR [--realne]` | syntetický „rukopis“ (`Rukopis.kt`): písma OFL alebo skutočné ťahy ľudí (MathWriting `symbols`), papier, tieň, perspektíva, otočenie, JPEG |
| `citanie --sada DIR …` | **Č**: fotky so známym obsahom cez čítanie a engine; cache v `DIR/beh-<konfigurácia>`; `--beh <konfigurácia>` preráta starší beh bez volania modelu; `zavadzajuce_vety` = vety, ktoré by študent čítal a nie sú pravdivé |
| `vysvetlenie --n 120` | **V**: vysvetlenia vygenerovaných verdiktov; strojové kontroly a export pre sudcu z inej rodiny |
| `sonda` | čo route prijme (úsilie, `json_schema` s obrázkom, tokeny strany) |
| `data brana …` | z výsledkov zapíše `composeResources/files/tutor/brana.json` |

Pravda fotky je to, čo je na nej naozaj nakreslené. Staršie sady mali listy, na ktorých generátor pri spodnom okraji
prestal kresliť a pravda obsahovala aj nenakreslené matice (10 zo 177 fotiek); harness ich porovnáva len s
nakreslenými a generátor taký list už zahodí. Práve tieto listy boli „zavádzajúce vety na hustých listoch“ z 2. kola.

Dáta harnessu (písma, MathWriting, sady, behy) sú mimo repozitára: `$FITAGORAS_TUTOR_DATA`, inak
`~/.fitagoras/tutor-data` (`harness/DataDir.kt`). Malá vzorka
K (1 500 prípadov) je aj v `jvmTest` (`OverPostupTest`), ťuky obrazovky v `TutorFlowUiTest`.

## Brána

Od kola 4 je tútor viditeľný pre každého (Teo, 18. 11.: „zatiaľ tú appku nikto nemá“); `files/tutor/brana.json`
a vývojársky režim ho už neskrývajú. Hranice nižšie ostávajú meradlom: čísla sa uvádzajú, nie sú podmienkou.

## Skutočný rukopis

Sada `data/sady/teo-real` (mimo repozitára, súkromná; fotky rukopisu do repa nepatria): skutočné pracovné strany
z 18. 11. (22 fotiek, viac úloh na strane, škrty, pod uhlom) a 4 staré. Prepis každej strany spravil iný model, `scripts/tutor.sh realne over` ho prejde enginom; do tvrdých metrík ide len reťazec GEM, ktorý engine
uzná ako súdržný (4 z nich som overil aj okom na fotke), plus 5 starých fotiek s Teovou skutočnou chybou. Spolu 17
fotiek, 13 strán; strana s prepísanou chybnou bunkou a reťazce s parametrom ostali mimo. Definície, dôkazy a DML na
ostatných stranách sú mäkká sada `matica-realne-foto.jsonl` (6 otázok s fotkou, pravdu som overil na fotke).

## Stav po kole 4 (18. 11.)

| čo | na čom | hranica | výsledok |
|---|---|---|---|
| falošný poplach pri čítaní | skutočný rukopis, 29 správnych prechodov | ≤ 1 na ~300 | 0/29 (terra low) |
| chybná bunka prečítaná tak, ako je napísaná | skutočný 3, syntetické listy 9 | vždy | 3/3, 9/9; 0 „opravených“ |
| nájdená chyba | skutočný 3, syntetický 10 | ≥ 92,5 % | 3/3, 9/10 (1 „nečitateľné“, nie zlé miesto) |
| správna úloha na strane s viacerými | 12 strán s viacerými GEM | — | 17/17 |
| zavádzajúce vety | 17 skutočných fotiek | 0 | 0/17 (po spojení rozdeleného reťazca) |
| kvalita vysvetlení (1–5) | sada 2468, 160 textov, nikdy neladená | ≥ 4,3 | sudca 1: 4,49 (polovica, 80), sudca 2: 4,56 (160) |
| rozpor so slovami enginu | sada 2468 | 0 | sudca 1: 0/80, sudca 2: 2/160 (v116 domnienka, v157 súradnice pri prehodených riadkoch; obe opravené v pokyne a faktoch) |
| prezradenie | sada 2468 | 0 | sudca 1: 0/80, sudca 2: 1/160 (v157) |
| posudok papiera | 16 prepisov (8 inak formulovaných správnych, 8 chybných) | — | 15/16 (kongruencia cez zvyšky uznaná) |
| posudok dôkazu na papier v príklade (30. 11.) | 20 prepisov k indukcii, injektivite a množinovej rovnosti (7 správnych, 13 chybných: bez IK, IP pre všetky $n$, bez ZK, „indukcia naruby“, len injektivita, surjektivita z jedného bodu, jedna inklúzia, Venn) a 3 fotky | sol low | 20/20, fotky 3/3; bodovaný zoznam z fotiek 10/10, 4/10 a 3/6 b |
| otázky textom s nástrojmi | 8 otázok, sudca 2 | 0 omylov | 0 omylov, 4,88 |
| čas | čítanie skutočnej strany / otázka textom / posudok | ~15 s / ~5 s | 12 s / 8 s / 5 s |

Neoverené: prihlásený tútor v telefóne (emulátor bez prihlásenia ukáže len prihlásenie), foťák živo; nové modely len
cez harness (ten istý kód). Skutočného rukopisu so skutočnými chybami je stále málo (3 chyby).

## Vysvetlenie z faktov

Model nedostáva verdikt na interpretáciu, ale očíslované FAKTY enginu (čo sa stalo, kde, akou úpravou, odvodenie bunky,
správna matica alebo odporúčaný krok; pri správnom postupe hlavné stĺpce a nenulové riadky poslednej matice a pri
úlohe s jednou GEM aj veta vzorového riešenia, ak má rovnaké hlavné stĺpce) a smie ich len preformulovať.
Pri chybe na papieri, keď je posledná matica (aj s chybou) v HST, fakty opíšu aj ju (nenulové riadky, hlavné stĺpce,
pravá strana); model z nej dotiahne reťazec dôsledkov podľa kurzu a povie, či je chyba aj v závere (sudcovia v 2. kole:
v 18 zo 75 textov študentova vlastná matica dávala inú odpoveď, než zadal, a text to zamlčal). Pri správnom postupe
model dotiahne dôsledky z poslednej matice až k správnej odpovedi, ktorú appka už ukázala („vedľajší stĺpec → voľná
neznáma → … → LZ“). Fotka len s maticou zadania nie je „všetky úpravy správne“.
`kontrolaVysvetlenia` po vygenerovaní odmietne text s číslom mimo vstupu alebo s úpravou po chybnej (poslednú maticu
smie pomenovať „matica po n. úprave“, keď ju fakty opisujú); potom raz znova, inak sa ukážu fakty samé (v 2. osobe).

## Výsledky harnessu (18. 11., kolo 3)

| meranie | pred kolom 3 | po kole 3 |
|---|---|---|
| zavádzajúce vety na fotkách (177, z toho 70 hustých listov) | 12/177 (pravda s nenakreslenými maticami) | 0/177 (pôvodný pokyn čítania; s počítaním ∼ 1/177) |
| Č2 falošný poplach / Č4 nájdená chyba / Č5 pochválené zlé | 0/381 · 59/59 · 0/59 | 0/365 · 59/59 · 0/59 |
| K engine | 12 000/12 000 | 12 000/12 000 |
| V2 rozpor s enginom (sudcovia z inej rodiny modelov, čerstvá sada) | 1/120 | 0/150 (začiatok kola), 0/160 (záverečná, nikdy neladená) |
| V4 kvalita vysvetlení (1–5) | 3,96, najnižšia 3 | 4,02, najnižšia 3 (23× 5, 117× 4, 20× 3) |
| vysvetlenie: medián slov, medián času | 41 slov, 5,6 s | 45 slov, 5,0 s |

Kvalita ≥ 4,3 nie je splnená. Čo sudcovia ešte hodnotia trojkou: pri chybe na papieri text uvedie hodnosť chybnej
matice bez „po oprave sa zmení“; pri preklepe v appke (papier správne) hovorí o inej časti úlohy; vektory zapísané
do riadkov pri dopĺňaní na bázu; (A|E) pri inverzii dostane vetu o pravej strane; nedokončený postup, z ktorého už
riadok 0 = c rozhoduje. Rozpor s enginom 0 platí aj na sade, na ktorej sa nič neladilo.

## Modely (kolo 4, 18. 11.)

Účet ponúka gpt-6.2-sol, 6.2-astra, 6.1-terra, 6.1-sol, 6-astra, 6-sol, 6-luna a rad 5.6 (ten sa nemeral). Úsilie:
sol a astra berú low–max, terra a luna aj none; minimal nikto. Volania ide z ChatGPT plánu, nie z platených API.

| krok | sada | nastavenie | výsledok | čas (medián) |
|---|---|---|---|---|
| čítanie GEM | Teove skutočné strany, 17 fotiek (12 strán s viacerými úlohami, 3 skutočné chyby) | sol medium high (predtým) | 0/29 falošný poplach, 3/3 nájdené, bunky 95,1 %, úloha 17/17 | 31,7 s |
| | | sol low high | rovnako, bunky 95,4 % | 22,5 s |
| | | sol low auto | rovnako, bunky 100 % | 22,9 s |
| | | **terra low high + cielené čítanie** | 0/29, 3/3 ako napísané, bunky 100 %, úloha 17/17, 0 zavádzajúcich | **12,0 s** (p90 14,6) |
| | syntetické listy s chybami, 20 | terra low high | 9/9 chybných buniek ako napísané, 0 „opravených“, 0/39 poplach, 9/10 nájdené (1 „nečitateľné“) | 9,0 s |
| posudok papiera | 16 prepisov (8 správnych inak formulovaných, 8 chybných) | sol medium / sol low / astra low / 6.1-sol low / terra low | 15/16 každý (jediná nezhoda: kongruencia cez zvyšky) | 6,1 / 5,4 / 6,7 / 5,2 / 4,3 s |
| | | luna low | 12/16, štyri chybné uznal s výhradou | 3,5 s |
| otázky textom | 8 otázok s nástrojmi (iná báza, REA, inverzia, definícia) | sol low / sol medium | sudca 2: 0 omylov, skóre 4,88 | 8 s (prvý text 6,2 s) |
| | | astra low / 6.1-sol low | 0 omylov, 4,71 / 4,75 | 8 / 10 s |
| | | terra low / terra none | 0 omylov, 4,38 / 4,50 | 7 / 10 s |
| | | luna low | 1 omyl, 4,50 | 5 s |
| celý tútor na skutočných stranách | 6 otázok s fotkou (REA na DML strane, definícia LK, 3 GEM na stranách s viacerými úlohami) | sol low / terra low + čítanie sol low | 12/12 vecne správne (pri REA 84/50 obe odhalili Bézoutove koeficienty zo zlého riadku) | 26 / 21 s |

Zvolené (`Nastavenie.z`): čítanie **gpt-6.1-terra low** (bez terry gpt-6.2-sol medium, overený v kole 3), detail high;
vysvetlenie, rozhovor a posudok **gpt-6.2-sol low**. Dve úrovne teda vyšli naopak, než sa čakalo: rukopis zvláda
rýchly model, slová a úsudok ostávajú na silnejšom (rozdiel v skóre 4,88 a 4,38). Strop času: odpoveď na fotku je
čítanie (~12 s) plus posudok alebo vysvetlenie (~5 s); odpoveď na text s nástrojom sú dve kolá modelu (~6–8 s), cieľ 5 s
nesplnený, menej sa dá len bez nástroja.

### Celé riešenie: silnejší model? (2.–3. 12.)

Teo (2. 12.): „Môžeme dať väčší a spoľahlivejší model, ktorý to kontroluje… lacnejší tam bol kvôli krátkym rýchlym
príkladom, ale väčšinou už také nie sú.“ Merané cez ChatGPT prihlásenie harnessom `cele hodnot` (`--citanie`,
`--sudca model:úsilie`): krátke papiere 378 (DML 2. písomka 90, DML 126, LA1 162; 10–25 riadkov) a dlhé 36 (6 úloh
písomky a skúšky × správne, forma, zlý postup so šťastným výsledkom, chyba v polovici, chýba zdôvodnenie, nečitateľné;
30–47 riadkov na 2 stranách). Zhoda = pomenované strhnutia sedia so vzorkou; „zle prečítané“ = papiere, kde prepis
zmenil alebo vynechal číslo; čas = fotka → verdikt (medián / p90).

Sudca (čítač terra low, starší pokyn čítania, 2. 12.):

| sudca | krátke: zhoda | správny so stratou | zlý výsledok s plnými | čas | dlhé: zhoda | správny so stratou | čas |
|---|---|---|---|---|---|---|---|
| **sol medium** (doteraz) | 358/378 | 1 | 0 | 19 / 33 s | 33/36 | 1 | 34 / 66 s |
| sol low | 357 | 1 | 0 | 18 / 32 s | 35 | 0 | 32 / 67 s |
| sol high | 357 | 0 | 0 | 23 / 38 s | 35 | 1 | 40 / 74 s |
| astra medium | 354 | 0 | 0 | 19 / 32 s | 35 | 1 | 33 / 65 s |
| sol high, pokyn 1.7.6 (3. 12.) | 356 | 1 | 0 | 26 / 40 s | 35 | 0 | 50 / 88 s |
| sol medium, pokyn 1.7.6 (3. 12.) | 358 | 1 | 0 | 22 / 37 s | 34 | 0 | 46 / 83 s |

Čítač (pokyn čítania z 1.7.6 s oblasťami, sudca sol medium, 3. 12.):

| čítač | krátke: zhoda | správny so stratou | zle prečítané | oblasť na svojom riadku | značky (zlé) | čas | dlhé: zhoda | zle prečítané | oblasť | značky (zlé) | čas |
|---|---|---|---|---|---|---|---|---|---|---|---|
| **terra low** (doteraz) | 358/378 | 1 | 10 | 98,1 % | 240 (0) | 22 / 37 s | 34/36 | 2 | 99,4 % | 22 (1) | 46 / 83 s |
| sol low | 355 | 2 | 10 | 96,2 % | 246 (1) | 27 / 45 s | 35 | 2 | 99,8 % | 20 (0) | 52 / 106 s |
| sol medium | 355 | 1 | 15 | 94,7 % | 238 (0) | 29 / 52 s | 35 | 1 | 99,9 % | 25 (0) | 61 / 117 s |
| sol high | 351 | 3 | 14 | 94,3 % | 250 (0) | 37 / 70 s | 35 | 1 | 96,7 % | 22 (0) | 72 / 158 s |

Zlý výsledok s plnými bodmi 0 všade; odmietnutia len `server_is_overloaded` (najviac 8 v jednom behu, všetky prešli pri
opakovaní), žiadny limit. Rozdiely medzi sudcami sú v šume (ten istý sudca na tom istom čítaní sa líši o 2–3 papiere):
nikto nie je lepší vo všetkom a sol high stratil bod na správnom papieri tiež. Silnejší čítač na krátkych papieroch číta
čísla horšie a oblasti kladie ďalej od riadku, na dlhých je o 1 papier lepší; jediná zlá značka terry (dlhá inverzia, strhnutie
na dvoch riadkoch, druhý riadok o jeden vyššie) to nevyváži, keď sol medium zle prečíta o 5 krátkych papierov viac
a čaká sa dvakrát dlhšie.

Zvolené (`Nastavenie.cele`, `Nastavenie.pisomka`, poradie v `CeleCitanie`, `CeleSudca`): **ostáva terra low číta,
sol medium hodnotí**, pri cvičení aj po odovzdaní písomky na čas (tam čakanie vadí najmenej, ale ani silnejší sudca
nebol lepší). Strop čakania: krátky papier medián 22 s, p90 37 s; dlhý 46 s, p90 83 s (max 91 s). Krátke volania
(definícia, rýchla odpoveď, rozhovor) ostávajú na sol low podľa kola 4. Keď účet model nemá, odmietne ho alebo je preťažený aj po
opakovaní, ide ďalší v poradí: čítač sol medium (nenakreslil ani jednu zlú značku), sudca 6.1-sol medium; čítač
bez oblastí dá plný verdikt bez značiek (`CeleRiesenieTest.aRefusedModelHandsThePaperOn`). Odhlásenie alebo
výpadok siete ďalší model neskúša. Drobné písmo verdiktu model nemenuje, preto sa nemení.

Cestou opravené: jedna chyba vo výpočte, s ktorou študent ďalej správne počíta, stála dva body (strhnutie sudcu
a ďalšie „výpočet nesedí“ od appky na riadku, ktorý z nej len vychádzal). `Pocty.postupne`: riadok, ktorého jediný
porušený krok platí, keď sa doň dosadí správna hodnota zo skoršej chyby, je tá istá chyba, nie nová; druhá
nezávislá chyba sa strhne ďalej. „0 = 6“ odčítané z riadku matice je záver, nie počet. Na tých istých čítaniach:
4 riadky v 3 papieroch uznané ako nesená chyba; dlhá ČVZ 8 → 9 z 10, LA1 „patrí do obalu“ 6 → 7 z 8, „pravidlá
determinantu“ 4 → 5 z 6 (každý so zhodou ako predtým). `CeleRiesenieTest.aSlipCarriedForwardCostsOnce`.

### Celé riešenie: kalibrácia podľa opravených písomiek (3. 12.)

Teo (3. 12.): appka hodnotí o niečo prísnejšie než cvičiaci. Rubriky a pravidlá appky sú prerobené podľa opravených
písomiek z fit-wiki (dôkazy a tabuľka v `docs/RUBRIKY.md`, „Kalibrácia“). Merané harnessom `cele hodnot` na tých istých
papieroch (terra low číta, sol medium hodnotí); pred = 1.7.8, po = táto zmena. Priemer bodov ako podiel z maxima podľa
druhu papiera (krátke a dlhé, 69 papierov každého druhu):

| papier | pred | po |
|---|---|---|
| správny | 0,999 | 0,998 |
| správny, nedbalá forma | 0,817 | 0,850 |
| správny výsledok, chýba zdôvodnenie | 0,826 | 0,843 |
| zlý postup, šťastný výsledok | 0,640 | 0,699 |
| chyba vo výpočte | 0,781 | 0,779 |

Zlý výsledok s plnými bodmi 0, papier pod dnom 0; správny so stratou 1 (sudca kolíše: ten istý papier mal v starších
behoch 5 aj 6 zo 6). Zhoda so vzorkou 353/378 krátkych, 35/36 dlhých (vzorky prekvalifikované podľa dôkazov, preto
sa s tabuľkou vyššie priamo neporovnáva). „Krok“ na papieri bez zlého výsledku padol len na papieroch so zlým postupom.

Teove skutočné prípady (fotka v appke 1.7.8; harness pred a po na prepise jeho papiera):

| prípad | appka 1.7.8 | pred | po |
|---|---|---|---|
| dva zvyšky (mocniny modulo 52 a 53) | 6/10 | 3/10 | 8/10 (9 v skoršom behu) |
| lineárna kongruencia $260x\equiv 180 \pmod{215}$ | 4/6 | 4/6 | 6/6 (5/6 v jednom behu) |
| injektivita a surjektivita $f(m,n)=-m-n+3$ | 6/8 | 6/8 | 8/8 |
| možné veľkosti rozdielu, \|C×D\| = 48 | 0/3 | 1/3 | 3/3 |

Pridané vzorky: krátenie so zmenou modulu 5 → 6 zo 6; krátenie bez zmeny modulu 2 zo 6 pred aj po (riadok krátenia
stratený). Zostávajúce strhnutia pri dvoch zvyškoch: chýbajúce spojenie $\varphi(53)=52$ s časťou a) a nepodčiarknutá
odpoveď b), ktorú prepis nezachytí. Merané cez ChatGPT prihlásenie, bez platených API.

## Odchýlky od plánu

- Čítanie po maticiach (druhé čítanie výrezov) nie je postavené: s pravdou podľa nakreslených matíc mali husté listy
  0 zavádzajúcich viet, nebolo čo zlepšiť. Počítanie znakov ∼ v pokyne čítania bolo skúšané a vrátené (1/177 horšie).

- Kontext vysvetlenia sú zatiaľ údaje úlohy z modelu appky („Ako na to?“, správna odpoveď, spätná väzba appky),
  nie pribalené `kurz/*.md`: na vysvetlenie jedného kroku GEM stačia a nič sa nekopíruje. Pribalenie príde s chatom.
- Prepis má bunky ako reťazce a iné čítania v zozname `nejasne` (nie objekt na bunku): výstup je 3× kratší
  a čítanie 2,5× rýchlejšie, presnosť rovnaká.
- Pravdepodobná bunka (vyššie) je navyše: bez nej by sa pri nenapísaných úpravách nedala ukázať správna hodnota ani
  v Teovom vlastnom postupe.
- „Nerozumiem“ je zatiaľ druhé, pomalšie vysvetlenie toho istého verdiktu (najviac dvakrát), nie chat.
- Model čítania podľa porovnania na 35 a potom 177 fotkách: `gpt-6.2-sol` `medium` (59/59 chýb, 0 zlých miest,
  medián 13,9 s); `gpt-6.2-astra` `low` je o 1 s rýchlejší, ale raz označil zlé miesto; `gpt-6.2-sol` `low` raz
  „opravil“ zlú bunku; `gpt-6.1-sol` `low` našiel 14/17; `gpt-6-luna` mal falošné poplachy. Priebeh čítania
  („Prečítané matice: 2“) ide zo streamu prepisu.
- Konfigurácia podľa merania kola 3 (v kole 4 zmenená, pozri Modely): čítanie `gpt-6.2-sol`, úsilie `medium`, `detail: high`, 2048 px; vysvetlenie
  `gpt-6.2-sol`, úsilie `low`. Route prijme úsilie `low`–`max` (nie `none`, `minimal`); `json_schema` s fotkou v streame
  funguje; strana ≈ 4 000 tokenov vstupu a ≈ 500 výstupu, čítanie ≈ 15 s (p90 20 s), vysvetlenie ≈ 4,5 s; cache
  prefixu sa pri opakovaní neprejavila.
- Kde engine nevie, čo presne je zlé (len riadok, alebo správny postup a zlá odpoveď v appke), dostane model
  výslovne „nehádaj, čo študent spravil“: bez toho si sudcovia všimli vymyslené dôvody.
- Výrez fotky pri otázke je podľa obdĺžnika matice, ktorý vráti model, a mriežky buniek.
