"""Entraînement, suivi MLflow et chargement du modèle de probabilité de défaut."""
from __future__ import annotations

import os
from dataclasses import dataclass
from pathlib import Path

import joblib
import numpy as np
from sklearn.linear_model import LogisticRegression
from sklearn.metrics import brier_score_loss, roc_auc_score
from sklearn.model_selection import train_test_split
from sklearn.pipeline import Pipeline
from sklearn.preprocessing import StandardScaler

from scoring.donnees import COLONNES, generer

CHEMIN_MODELE = Path(os.environ.get("SCORING_MODELE", Path(__file__).parent / "modele.joblib"))
# Bornes de classes (probabilité de défaut) : A < 2 % ≤ B < 5 % ≤ C < 10 % ≤ D < 20 % ≤ E
BORNES = [(0.02, "A"), (0.05, "B"), (0.10, "C"), (0.20, "D")]


@dataclass(frozen=True)
class Resultat:
    auc: float
    brier: float
    chemin: Path


def classe(probabilite: float) -> str:
    for borne, lettre in BORNES:
        if probabilite < borne:
            return lettre
    return "E"


def entrainer(chemin: Path = CHEMIN_MODELE, suivre: bool = True, graine: int = 7) -> Resultat:
    x, y = generer(graine=graine)
    x_app, x_test, y_app, y_test = train_test_split(x, y, test_size=0.25, random_state=graine, stratify=y)
    modele = Pipeline([("normalisation", StandardScaler()), ("logit", LogisticRegression(max_iter=500))])
    modele.fit(x_app, y_app)
    proba = modele.predict_proba(x_test)[:, 1]
    resultat = Resultat(float(roc_auc_score(y_test, proba)), float(brier_score_loss(y_test, proba)), chemin)
    chemin.parent.mkdir(parents=True, exist_ok=True)
    joblib.dump(modele, chemin)
    if suivre:
        _suivre_mlflow(modele, resultat)
    return resultat


def _suivre_mlflow(modele: Pipeline, r: Resultat) -> None:
    import mlflow

    # Stockage fichier (léger, sans serveur) ; un serveur MLflow peut être visé via MLFLOW_TRACKING_URI.
    os.environ.setdefault("MLFLOW_ALLOW_FILE_STORE", "true")
    mlflow.set_tracking_uri(os.environ.get("MLFLOW_TRACKING_URI", "file:./mlruns"))
    mlflow.set_experiment("probabilite-defaut")
    with mlflow.start_run(run_name="regression-logistique"):
        mlflow.log_params({"modele": "LogisticRegression", "variables": ",".join(COLONNES)})
        mlflow.log_metrics({"auc": r.auc, "brier": r.brier})
        coefs = modele.named_steps["logit"].coef_[0]
        mlflow.log_metrics({f"coef_{c}": float(v) for c, v in zip(COLONNES, coefs)})
        mlflow.log_artifact(str(r.chemin))


def charger(chemin: Path = CHEMIN_MODELE) -> Pipeline:
    if not chemin.exists():
        entrainer(chemin, suivre=False)
    return joblib.load(chemin)


def predire(modele: Pipeline, variables: list[float]) -> float:
    return float(modele.predict_proba(np.array([variables]))[0, 1])


if __name__ == "__main__":
    res = entrainer()
    print(f"AUC={res.auc:.3f} Brier={res.brier:.4f} modèle={res.chemin}")
