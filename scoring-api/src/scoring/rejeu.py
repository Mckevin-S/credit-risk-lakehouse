"""CLI de rejeu : score un fichier CSV de demandes et écrit les résultats dans une base SQLite.

    python -m scoring.rejeu demandes.csv --base rejeu.db
Colonnes attendues : reference,revenus_mensuels,charges_mensuelles,montant,duree_mois,mensualite
"""
from __future__ import annotations

import argparse
import csv
from collections import Counter
from pathlib import Path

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


def chemin_sur(chemin: str, extensions: tuple[str, ...], racine: Path | None = None) -> Path:
    """Refuse tout chemin qui sort du répertoire de travail ou n'a pas l'extension attendue."""
    base = (racine or Path.cwd()).resolve()
    cible = (base / chemin).resolve()
    if not cible.is_relative_to(base) or cible.suffix.lower() not in extensions:
        raise SystemExit(f"Chemin refusé : {chemin} (attendu : fichier {'/'.join(extensions)} sous {base})")
    return cible


def main() -> None:
    a = argparse.ArgumentParser(description=__doc__)
    a.add_argument("csv")
    a.add_argument("--base", default="rejeu.db")
    args = a.parse_args()
    rep = rejouer(str(chemin_sur(args.csv, (".csv",))), f"sqlite:///{chemin_sur(args.base, ('.db', '.sqlite'))}")
    print(" ".join(f"{k}={rep[k]}" for k in sorted(rep)))


if __name__ == "__main__":
    main()
