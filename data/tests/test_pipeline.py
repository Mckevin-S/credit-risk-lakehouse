from lakehouse import pipeline


def test_pipeline_bout_en_bout(tmp_path, monkeypatch, spark):
    monkeypatch.setenv("LAKE_ROOT", str(tmp_path / "lake"))
    ecarts = pipeline.executer("2027-03-01", "2027-03-01")
    assert ecarts == []
    mart = spark.read.parquet(str(tmp_path / "lake/marts/risque_par_segment"))
    assert mart.count() == 3
    total = sum(r.nb_contrats for r in mart.collect())
    assert total == 200
    hub = spark.read.parquet(str(tmp_path / "lake/vault/hub_client"))
    assert hub.count() == 200  # doublons applicatifs absorbés par la clé normalisée
    assert sum(r.nb_defauts for r in mart.collect()) > 0
