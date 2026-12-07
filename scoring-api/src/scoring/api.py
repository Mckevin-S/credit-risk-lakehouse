"""API FastAPI : POST /scores calcule et historise la probabilité de défaut."""
from __future__ import annotations

from contextlib import asynccontextmanager

from fastapi import FastAPI
from pydantic import BaseModel, Field, model_validator

from scoring import modele as m
from scoring import stockage
from scoring.donnees import caracteristiques


class DemandeScore(BaseModel):
    reference: str = Field(min_length=1, max_length=64)
    revenus_mensuels: float = Field(gt=0)
    charges_mensuelles: float = Field(ge=0)
    montant: float = Field(ge=1000, le=500_000)
    duree_mois: int = Field(ge=12, le=300)
    mensualite: float = Field(gt=0)

    @model_validator(mode="after")
    def coherence(self) -> DemandeScore:
        if self.mensualite > self.montant:
            raise ValueError("la mensualité ne peut pas dépasser le montant emprunté")
        return self


class Score(BaseModel):
    reference: str
    probabilite_defaut: float
    classe: str


etat: dict = {}


@asynccontextmanager
async def cycle_de_vie(app: FastAPI):
    etat["modele"] = m.charger()
    etat["db"] = stockage.moteur()
    try:
        yield
    finally:
        etat.clear()


app = FastAPI(title="scoring-api", version="0.3.0", lifespan=cycle_de_vie)


@app.get("/sante")
def sante() -> dict:
    return {"statut": "OK", "modele_charge": "modele" in etat}


@app.post("/scores", response_model=Score)
def scorer(d: DemandeScore) -> Score:
    x = caracteristiques(d.revenus_mensuels, d.charges_mensuelles, d.montant, d.duree_mois, d.mensualite)
    p = round(m.predire(etat["modele"], x), 4)
    resultat = Score(reference=d.reference, probabilite_defaut=p, classe=m.classe(p))
    stockage.enregistrer(etat["db"], d.reference, p, resultat.classe)
    return resultat


@app.get("/scores/{reference}", response_model=list[Score])
def historique(reference: str) -> list[Score]:
    return [Score(reference=s.reference, probabilite_defaut=s.probabilite_defaut, classe=s.classe)
            for s in stockage.historique(etat["db"], reference)]
