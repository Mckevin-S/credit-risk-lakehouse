"""Extraits simulés du système de gestion des crédits (aucune donnée réelle), avec doublons volontaires."""
from __future__ import annotations

import csv
import random
from datetime import date, timedelta
from pathlib import Path

SEGMENTS = ["PARTICULIER", "PROFESSIONNEL", "PATRIMONIAL"]


def generer(dossier: Path, n_clients: int = 200, graine: int = 11) -> dict[str, Path]:
    rnd = random.Random(graine)
    dossier.mkdir(parents=True, exist_ok=True)
    fichiers = {k: dossier / f"{k}.csv" for k in ("clients", "contrats", "echeances")}
    with open(fichiers["clients"], "w", newline="", encoding="utf-8") as f:
        w = csv.writer(f)
        w.writerow(["id_client", "nom", "email", "segment", "date_maj"])
        for i in range(n_clients):
            nom = f"Client {i:04d}"
            w.writerow([f"C{i:04d}", nom, f"client{i}@exemple.fr", rnd.choice(SEGMENTS), "2027-01-01"])
            if i % 25 == 0:  # doublon applicatif : même personne, casse et espaces différents
                w.writerow([f"C{i:04d}", f"  {nom.upper()} ", f"CLIENT{i}@EXEMPLE.FR", "PARTICULIER", "2027-02-01"])
    with open(fichiers["contrats"], "w", newline="", encoding="utf-8") as fc, \
            open(fichiers["echeances"], "w", newline="", encoding="utf-8") as fe:
        wc, we = csv.writer(fc), csv.writer(fe)
        wc.writerow(["id_contrat", "id_client", "montant", "taux_annuel", "duree_mois", "date_debut"])
        we.writerow(["id_contrat", "numero", "date_echeance", "montant_du", "capital_restant_du", "montant_paye"])
        for i in range(n_clients):
            id_contrat, montant, duree = f"K{i:04d}", rnd.choice([5000, 15000, 30000, 120000]), 12
            debut = date(2026, 6, 1) + timedelta(days=rnd.randint(0, 120))
            wc.writerow([id_contrat, f"C{i:04d}", montant, 4.5, duree, debut.isoformat()])
            mensualite = round(montant / duree * 1.02, 2)
            profil = rnd.random()  # 80 % bons payeurs, 12 % retard, 8 % défaut
            for n in range(1, duree + 1):
                ech = debut + timedelta(days=30 * n)
                crd = round(montant - montant / duree * n, 2)
                if profil < 0.80:
                    paye = mensualite
                elif profil < 0.92:
                    paye = 0 if n == 6 else mensualite
                else:
                    paye = mensualite if n < 3 else 0
                we.writerow([id_contrat, n, ech.isoformat(), mensualite, max(crd, 0), paye])
    return fichiers
