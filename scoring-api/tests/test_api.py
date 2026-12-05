from fastapi.testclient import TestClient

from scoring.api import app

DEMANDE = {"reference": "D-1", "revenus_mensuels": 6000, "charges_mensuelles": 0, "montant": 200000,
           "duree_mois": 240, "mensualite": 1190.99}


def test_score_puis_historique():
    with TestClient(app) as c:
        r = c.post("/scores", json=DEMANDE)
        assert r.status_code == 200
        corps = r.json()
        assert 0 <= corps["probabilite_defaut"] <= 1
        assert corps["classe"] in "ABCDE"
        assert len(c.get("/scores/D-1").json()) == 1
        assert c.get("/sante").json()["modele_charge"] is True


def test_dossier_risque_moins_bien_classe():
    with TestClient(app) as c:
        sain = c.post("/scores", json=DEMANDE).json()["probabilite_defaut"]
        risque = c.post("/scores", json={**DEMANDE, "reference": "D-2", "revenus_mensuels": 3000,
                                         "charges_mensuelles": 300}).json()["probabilite_defaut"]
        assert risque > sain


def test_validation():
    with TestClient(app) as c:
        assert c.post("/scores", json={**DEMANDE, "revenus_mensuels": 0}).status_code == 422
        assert c.post("/scores", json={**DEMANDE, "mensualite": 300000}).status_code == 422
