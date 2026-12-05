"""CLI de rejeu : score un fichier CSV de demandes et écrit les résultats dans une base SQLite.

    python -m scoring.rejeu demandes.csv --base rejeu.db
Colonnes attendues : reference,revenus_mensuels,charges_mensuelles,montant,duree_mois,mensualite
"""
from __future__ import annotations

import argparse
import csv
from collections import Counter

from scoring import modele as m
from scoring import stockage
from scoring.donnees import caracteristiques


def rejouer(chemin_csv: str, url_base: str) -> Counter:
    mod = m.charger()
    eng = stockage.moteur(url_base)
    repartition: Counter = Counter()
    with open(chemin_csv, newline="", encoding="utf-8") as f:
        for ligne in csv.DictReader(f):
            x = caracteristiques(float(ligne["revenus_mensuels"]), float(ligne["charges_mensuelles"]),
                                 float(ligne["montant"]), int(ligne["duree_mois"]), float(ligne["mensualite"]))
            p = round(m.predire(mod, x), 4)
            c = m.classe(p)
            stockage.enregistrer(eng, ligne["reference"], p, c)
            repartition[c] += 1
    return repartition


def main() -> None:
    a = argparse.ArgumentParser(description=__doc__)
    a.add_argument("csv")
    a.add_argument("--base", default="rejeu.db")
    args = a.parse_args()
    rep = rejouer(args.csv, f"sqlite:///{args.base}")
    print(" ".join(f"{k}={rep[k]}" for k in sorted(rep)))


if __name__ == "__main__":
    main()
