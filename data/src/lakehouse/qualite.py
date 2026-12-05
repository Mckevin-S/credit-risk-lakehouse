"""Contrôles de qualité bloquants ; chaque écart est expliqué (clé, règle, valeur)."""
from __future__ import annotations

from dataclasses import dataclass

from pyspark.sql import DataFrame
from pyspark.sql import functions as F


@dataclass(frozen=True)
class Ecart:
    regle: str
    detail: str


def cles_non_nulles(df: DataFrame, colonnes: list[str], nom: str) -> list[Ecart]:
    return [Ecart("cle_non_nulle", f"{nom}.{c} : {n} valeur(s) nulle(s)")
            for c in colonnes if (n := df.where(F.col(c).isNull()).count()) > 0]


def unicite(df: DataFrame, colonnes: list[str], nom: str) -> list[Ecart]:
    doublons = df.groupBy(*colonnes).count().where("count > 1").count()
    return [Ecart("unicite", f"{nom} : {doublons} clé(s) en double sur {colonnes}")] if doublons else []


def rapprochement_encours(mart: DataFrame, situation: DataFrame, tolerance: float = 0.01) -> list[Ecart]:
    total_mart = float(mart.agg(F.sum("encours")).first()[0] or 0)
    total_source = float(situation.agg(F.sum("capital_restant_du")).first()[0] or 0)
    ecart = abs(total_mart - total_source)
    return [Ecart("rapprochement", f"encours mart {total_mart:.2f} ≠ source {total_source:.2f}")] \
        if ecart > tolerance else []
