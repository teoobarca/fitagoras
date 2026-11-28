#!/usr/bin/env python3
"""Builds shared/src/commonMain/composeResources/files/clips-la1-k5.json: the determinant clips of BI-LA1, Kleprlík
(paralelka 1, 9. prednáška, 24. 11. 2026), Klouda (paralelka 2, 9. prednáška, 25. 11. 2026; the recording has gaps,
these cuts are whole) and Krásenský (paralelka 3, 10. prednáška, 27. 11. 2026).

The moments were picked from the captions and checked word by word against them; each quote must lie inside its cut.
The words and their times are Whisper's, cut to the clip and shifted so that 0 is the clip's start.
CAPTIONS_API (required) is the captions endpoint of the app's server, the URL that ends in /api/captions/; the
script appends the recording's id to it.

    CAPTIONS_API=<server>/api/captions/ python3 scripts/clips_la1_k5.py
"""

import json
import os
import sys
import urllib.parse
import urllib.request
from pathlib import Path

API = os.environ.get("CAPTIONS_API", "").rstrip("/") + "/"
if API == "/":
    sys.exit("Set CAPTIONS_API to the captions endpoint of the app's server (the URL that ends in /api/captions/).")

KLEPRLIK = ("3675636165@sirius.fit.cvut.cz", "9. prednáška", "Kleprlík")
KLOUDA = ("3675636333@sirius.fit.cvut.cz", "9. prednáška", "Klouda")
KRASENSKY = ("3675636467@sirius.fit.cvut.cz", "10. prednáška", "Krásenský")

# lesson: the lesson's number in the path order of the LA1 topics (k3 1 to 5, k4 6 to 8): 9 definícia, 10 GEM,
# 11 regularita.
CLIPS = [
    dict(id="k5-kleprlik-predbieha", lesson=9, src=KLEPRLIK, t0=5062.5, t1=5179.0, warning=False,
         quote="pětka předběhla třikrát",
         why="Inverzia je dvojica, v ktorej väčšie číslo predbehne menšie. Kleprlík ich v §(2,5,4,3,1)§ spočíta po číslach: §1+3+2+1=7§.",
         before="Ako Kleprlík počíta inverzie v §(2,5,4,3,1)\\in S_5§?",
         task=dict(q="Koľko inverzií má permutácia §(2,5,4,3,1)\\in S_5§?", options=["§7§", "§4§", "§10§"], correct=0,
                   why="Dvojka predbehne jedno číslo, päťka tri, štvorka dve a trojka jedno: §1+3+2+1=7§.",
                   wrong={1: "§4§ je počet čísel, ktoré niečo predbehli. Inverzia je každá dvojica: päťka predbehla tri čísla, to sú tri inverzie.",
                          2: "§10§ sú všetky dvojice z piatich čísel. Inverzie sú len tie, kde väčšie číslo stojí pred menším."})),
    dict(id="k5-krasensky-definujte", lesson=9, src=KRASENSKY, t0=2504.2, t1=2559.9, warning=False,
         quote="Definujte determinant, se v písemkách objevuje",
         why="Úloha „Definujte determinant“ chce okrem vzorca aj §S_n§, permutáciu, znamienko a inverziu: asi päť definícií.",
         before="Čo všetko podľa Krásenského patrí k úlohe „Definujte determinant“?",
         task=dict(q="Na písomke máš definovať determinant a vysvetliť použité pojmy. Čo napíšeš okrem vzorca?",
                   options=["§S_n§, permutáciu, inverziu v permutácii a znamienko", "Križové a Sarrusovo pravidlo", "Nič, vzorec stačí"], correct=0,
                   why="Vzorec používa §S_n§ a §\\sgn§: §S_n§ je množina permutácií a znamienko stojí na inverziách (Definice 5.1 a 5.6).",
                   wrong={1: "Pravidlá sú len rozpis definície pre §n=2§ a §n=3§. Definícia platí pre každé §n§ a stojí na permutáciách a znamienku.",
                          2: "Krásenský: treba napísať aj, čo je §S_n§, permutácia, znamienko a inverzia, „asi pět definic“."})),
    dict(id="k5-krasensky-sarrus", lesson=9, src=KRASENSKY, t0=3558.6, t1=3639.2, warning=True,
         quote="pro matice 4x4 a větší žádné takovéhle pravidlo neexistuje",
         why="Pre §4\\times 4§ a väčšie žiadne pravidlo s diagonálami neexistuje: dá len §8§ z §24§ sčítancov a za pokus sú body dole.",
         before="Čo hovorí Krásenský o Sarrusovom pravidle pre matice §4\\times 4§?",
         task=dict(q="Prečo nemožno determinant matice z §\\mathbb{R}^{4,4}§ počítať „Sarrusom“?",
                   options=["Diagonály dajú len §8§ z §24§ sčítancov, aj to nie všetky so správnym znamienkom", "Ide to, len treba pod maticu dopísať tri riadky", "Ide to len nad §\\mathbb{Z}_p§"], correct=0,
                   why="§|S_4|=4!=24§, diagonál a ich posunutí je len §4+4=8§ (Varování 5.15).",
                   wrong={1: "Dopísané riadky stále dajú len diagonály, teda §8§ sčítancov z §24§. Krásenský: „žádné takovéhle pravidlo neexistuje“.",
                          2: "Teleso na tom nič nemení: chýbajúce sčítance chýbajú nad každým telesom, aj nad §\\mathbb{Z}_p§."})),
    dict(id="k5-klouda-g3", lesson=10, src=KLOUDA, t0=4858.7, t1=4946.3, warning=False,
         quote="on se vůbec nezmění",
         why="Pripočítanie násobku iného riadku determinant nemení: rozdelí sa na pôvodný a na determinant s dvoma rovnakými riadkami, ktorý je nula.",
         before="Prečo podľa Kloudu krok (G3) determinant nezmení?",
         task=dict(q="§\\mathbf{B}§ vznikne z §\\mathbf{A}\\in T^{n,n}§ pripočítaním §\\alpha§-násobku riadku §j§ k riadku §i\\neq j§. Na aké dva determinanty sa §\\det\\mathbf{B}§ rozdelí?",
                   options=["§\\det\\mathbf{A}§ a determinant matice s dvoma riadkami úmernými, ten je §0§", "§\\det\\mathbf{A}§ a §\\alpha\\det\\mathbf{A}§", "§\\alpha\\det\\mathbf{A}§ a §0§"], correct=0,
                   why="Riadok §i§ je súčet, preto §\\det\\mathbf{B}§ je súčet dvoch determinantov (Věta 5.19, bod 3). V druhom je v riadku §i§ §\\alpha§-násobok riadku §j§, po vytknutí §\\alpha§ dva rovnaké riadky, teda nula.",
                   wrong={1: "§\\alpha§ sa vytkne len z matice, ktorej riadok je §\\alpha\\mathbf{A}_{j:}§. Tá má po vytknutí dva rovnaké riadky, takže je to §\\alpha\\cdot 0=0§, nie §\\alpha\\det\\mathbf{A}§.",
                          2: "Prvý determinant je §\\det\\mathbf{A}§ bez násobku: riadok §\\mathbf{A}_{i:}§ ostal, ako bol. Násobok §\\alpha§ patrí len pripočítanému riadku."})),
    dict(id="k5-klouda-zhrnutie", lesson=10, src=KLOUDA, t0=4979.6, t1=5028.0, warning=False,
         quote="Když prohazuji řádky, měním znamínko",
         why="Prehodenie riadkov zmení znamienko, vynásobenie riadku číslom treba vyrovnať jeho inverziou a pripočítanie násobku iného riadku nemení nič.",
         before="Ako Klouda zhrnie, čo robí GEM s determinantom?",
         task=dict(q="Pri GEM nad §\\mathbb{R}§ si riadok vynásobil číslom §5§. Čo urobíš s determinantom, aby rovnosť platila?",
                   options=["Vynásobím ho §5^{-1}=\\tfrac{1}{5}§", "Vynásobím ho §5§", "Nič, GEM determinant nemení"], correct=0,
                   why="Vynásobenie riadku číslom §5§ vynásobí determinant §5§ (Věta 5.19, bod 2), preto pred determinant novej matice píšeš §\\tfrac{1}{5}§.",
                   wrong={1: "Nová matica už má determinant §5§-krát väčší. Aby sa rovnal pôvodnému, treba ho vynásobiť §\\tfrac{1}{5}§, nie §5§.",
                          2: "Nemení ho len (G3). Vynásobenie riadku (G2) ho vynásobí, prehodenie riadkov (G1) mu zmení znamienko."})),
    dict(id="k5-krasensky-zaznamenaj", lesson=10, src=KRASENSKY, t0=5191.6, t1=5249.5, warning=False,
         quote="vždycky je potřeba si zaznamenat",
         why="Pri výpočte determinantu GEM-om si každý krok, ktorý determinant mení, zapíš: pri prehodení mínus, pri násobku riadku jeho prevrátenú hodnotu.",
         before="Čo si podľa Krásenského treba zapisovať, keď počítaš determinant GEM-om?",
         task=dict(q="Pri výpočte si prehodil dva riadky a raz pripočítal násobok iného riadku. Čím vynásobíš determinant výslednej matice?",
                   options=["§-1§", "§1§", "§-2§"], correct=0,
                   why="Prehodenie mení znamienko, pripočítanie násobku iného riadku nemení nič: spolu §-1§ (Důsledek 5.21).",
                   wrong={1: "Prehodenie riadkov (G1) znamienko zmení, Krásenský: „nesmíte zapomenout před ten determinant napsat minus“.",
                          2: "Pripočítanie násobku iného riadku (G3) determinant nenásobí ničím. Ostane len §-1§ za prehodenie."})),
    dict(id="k5-klouda-regularita", lesson=11, src=KLOUDA, t0=5044.1, t1=5144.4, warning=False,
         quote="matice je regulární právě tehdy, když determinant není nula",
         why="Kroky GEM nenulovosť determinantu zachovávajú a §\\det\\mathbf{E}=1§; preto je matica regulárna práve vtedy, keď jej determinant nie je nula.",
         before="Ako Klouda z GEM odvodí, kedy je matica regulárna?",
         task=dict(q="§\\mathbf{A}\\in\\mathbb{R}^{3,3}§ a GEM z nej dá maticu s nulovým riadkom. Čo platí?",
                   options=["§\\det\\mathbf{A}=0§ a §\\mathbf{A}§ nie je regulárna", "§\\det\\mathbf{A}§ nevieme, GEM ho zmenil", "§\\det\\mathbf{A}\\neq 0§, nulový riadok vznikol až GEM-om"], correct=0,
                   why="Nulový riadok dá nulový determinant (Věta 5.17) a GEM nulu zachová (Důsledek 5.21, bod 3). Taká matica nie je regulárna (Věta 5.24).",
                   wrong={1: "Hodnotu GEM zmeniť môže, nulovosť nie: z nuly urobí len nulu (Důsledek 5.21, bod 3). Preto §\\det\\mathbf{A}=0§.",
                          2: "Kroky GEM nenulový determinant na nulový nezmenia. Keď je na konci nula, bola nula už na začiatku."})),
    dict(id="k5-klouda-nie-definicia", lesson=11, src=KLOUDA, t0=5148.5, t1=5198.7, warning=True,
         quote="To není definice, to je prostě ekvivalentní vlastnost",
         why="Nenulový determinant je ekvivalentná vlastnosť regulárnej matice, nie jej definícia. Regulárna je matica, ku ktorej existuje inverzná.",
         before="Čo Klouda hovorí o definícii regulárnej matice?",
         task=dict(q="Na písomke máš napísať definíciu regulárnej matice §\\mathbf{A}\\in T^{n,n}§. Čo napíšeš?",
                   options=["Existuje k nej inverzná matica (Definice 3.23)", "Jej determinant nie je nula", "Žiadny jej riadok nie je nulový"], correct=0,
                   why="Definícia je cez inverznú maticu (Definice 3.23). Nenulový determinant je s ňou ekvivalentný (Věta 5.24), definícia to však nie je.",
                   wrong={1: "Klouda: „To není definice, to je prostě ekvivalentní vlastnost.“ Definícia je cez inverznú maticu (Definice 3.23).",
                          2: "Nie je to ani definícia, ani ekvivalentná vlastnosť: §\\begin{pmatrix}1&1\\\\1&1\\end{pmatrix}\\in T^{2,2}§ nemá nulový riadok a regulárna nie je."})),
    dict(id="k5-krasensky-sucet", lesson=11, src=KRASENSKY, t0=3748.8, t1=3826.8, warning=True,
         quote="není to alfa krát determinant té matice A",
         why="Determinant súčtu matíc vzorec nemá a determinant násobku matice nie je násobok determinantu: §\\det(\\alpha\\mathbf{A})=\\alpha^n\\det\\mathbf{A}§.",
         before="Ktoré „pekné vlastnosti“ podľa Krásenského determinant nemá?",
         task=dict(q="§\\mathbf{A}\\in\\mathbb{R}^{3,3}§ a §\\det\\mathbf{A}=2§. §\\det(2\\mathbf{A})=§",
                   options=["§16§", "§4§", "§8§"], correct=0,
                   why="§2\\mathbf{A}§ má každý z troch riadkov vynásobený §2§, preto §\\det(2\\mathbf{A})=2^3\\cdot 2=16§ (Věta 5.19, bod 2).",
                   wrong={1: "To je §2\\det\\mathbf{A}§, Krásenského chyba „alfa krát determinant“. Násobí sa každý z §3§ riadkov: §2^3\\cdot 2=16§.",
                          2: "§8=2^3§ je len to, čo pribudne z riadkov. Ešte sa násobí pôvodným §\\det\\mathbf{A}=2§: §16§."})),
]


def norm(s: str) -> str:
    return " ".join("".join(ch for ch in s.lower() if ch.isalnum() or ch.isspace()).split())


def main() -> None:
    cache: dict = {}
    out = []
    for c in CLIPS:
        rec, lecture, teacher = c["src"]
        if rec not in cache:
            with urllib.request.urlopen(API + urllib.parse.quote(rec), timeout=60) as r:
                cache[rec] = json.load(r)["cues"]
        t0, t1 = c["t0"], c["t1"]
        cues = []
        for cue in cache[rec]:
            words = cue[3] or []
            if isinstance(words, str):
                words = json.loads(words)
            inside = [w for w in words if t0 - 0.05 <= w[0] < t1 and w[1] <= t1 + 0.6]
            if not inside:
                continue
            ws = [{"t0": round(max(0.0, w[0] - t0), 2), "t1": round(w[1] - t0, 2), "w": w[2]} for w in inside]
            cues.append({"t0": ws[0]["t0"], "t1": ws[-1]["t1"], "words": ws})
        said = norm(" ".join(w["w"] for q in cues for w in q["words"]))
        assert norm(c["quote"]) in said, f"{c['id']}: quote not inside the cut"
        assert 40 <= t1 - t0 <= 125, f"{c['id']}: {t1 - t0} s"
        task = dict(c["task"])
        task["wrong"] = {str(k): v for k, v in task["wrong"].items()}
        out.append({"id": c["id"], "course": "la1", "lesson": c["lesson"], "rec": rec, "lecture": lecture, "teacher": teacher, "from": t0, "to": t1,
                    "why": c["why"], "before": c["before"], "warning": c["warning"], "task": task, "cues": cues})
    dest = Path(__file__).resolve().parent.parent / "shared/src/commonMain/composeResources/files/clips-la1-k5.json"
    dest.write_text(json.dumps(out, ensure_ascii=False, indent=1))
    print(f"{len(out)} clips -> {dest}")
    for o in out:
        text = " ".join(w["w"] for cue in o["cues"] for w in cue["words"])
        print(o["id"], round(o["to"] - o["from"], 1), "s:", text[:90], "...", text[-60:])


if __name__ == "__main__":
    main()
