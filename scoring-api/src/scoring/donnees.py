"""Jeu de données synthétique et reproductible (aucune donnée client réelle).

Le défaut est tiré selon une loi logistique dont les coefficients sont connus :
le modèle entraîné doit retrouver l'effet de l'endettement, du poids du crédit et de la durée.
"""
from __future__ import annotations

import numpy as np

COLONNES = ["taux_endettement", "ratio_montant_revenu_annuel", "duree_annees", "part_charges"]


def caracteristiques(revenus: float, charges: float, montant: float, duree_mois: int, mensualite: float) -> list[float]:
    return [
        (charges + mensualite) / revenus,
        montant / (12 * revenus),
        duree_mois / 12,
        charges / revenus,
    ]


def generer(n: int = 20_000, graine: int = 7) -> tuple[np.ndarray, np.ndarray]:
    rng = np.random.default_rng(graine)
    revenus = rng.lognormal(mean=8.0, sigma=0.4, size=n)  # ~3 000 € médian
    charges = revenus * rng.beta(1.2, 8, size=n)
    duree = rng.choice([60, 84, 120, 180, 240, 300], size=n)
    montant = np.minimum(500_000, revenus * 12 * rng.uniform(0.2, 3.5, size=n))
    taux = np.where(duree <= 84, 0.045, np.where(duree <= 180, 0.04, 0.038)) / 12
    mensualite = montant * taux / (1 - (1 + taux) ** (-duree))
    x = np.column_stack([
        (charges + mensualite) / revenus,
        montant / (12 * revenus),
        duree / 12,
        charges / revenus,
    ])
    logit = -6.8 + 9.0 * x[:, 0] + 0.15 * x[:, 1] + 0.03 * x[:, 2] + 1.5 * x[:, 3]
    p = 1 / (1 + np.exp(-logit))
    y = (rng.uniform(size=n) < p).astype(int)
    return x, y
