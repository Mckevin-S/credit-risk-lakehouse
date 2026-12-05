from scoring import modele as m
from scoring.donnees import generer


def test_donnees_reproductibles():
    x1, y1 = generer(n=500, graine=3)
    x2, y2 = generer(n=500, graine=3)
    assert (x1 == x2).all() and (y1 == y2).all()
    assert 0.02 < y1.mean() < 0.4


def test_entrainement_discriminant_et_suivi(tmp_path, monkeypatch):
    import mlflow

    uri = f"file:{tmp_path / 'mlruns'}"
    monkeypatch.setenv("MLFLOW_TRACKING_URI", uri)
    monkeypatch.chdir(tmp_path)
    r = m.entrainer(tmp_path / "modele.joblib", suivre=True)
    assert r.auc > 0.75
    assert r.brier < 0.2
    client = mlflow.MlflowClient(tracking_uri=uri)
    exp = client.get_experiment_by_name("probabilite-defaut")
    runs = client.search_runs([exp.experiment_id])
    assert len(runs) == 1
    assert runs[0].data.metrics["auc"] == r.auc


def test_endettement_augmente_le_risque(tmp_path):
    mod = m.charger(tmp_path / "modele.joblib")
    faible = m.predire(mod, [0.15, 2.0, 20, 0.0])
    fort = m.predire(mod, [0.45, 2.0, 20, 0.1])
    assert fort > faible


def test_classes_aux_bornes():
    assert m.classe(0.0199) == "A"
    assert m.classe(0.02) == "B"
    assert m.classe(0.0999) == "C"
    assert m.classe(0.10) == "D"
    assert m.classe(0.20) == "E"
