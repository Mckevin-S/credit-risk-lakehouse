from datetime import date

from chispa import assert_df_equality

from lakehouse import vault


def _clients(spark, lignes):
    return spark.createDataFrame([(*ln, "clients", date(2027, 1, 1)) for ln in lignes],
                                 "id_client STRING, segment STRING, source STRING, date_chargement DATE")


def test_cle_normalisee_et_deterministe(spark):
    a = _clients(spark, [(" c1 ", "PARTICULIER")]).select(vault.cle("id_client").alias("hk")).first()[0]
    b = _clients(spark, [("C1", "PARTICULIER")]).select(vault.cle("id_client").alias("hk")).first()[0]
    assert a == b and len(a) == 32


def test_hub_idempotent(spark):
    df = _clients(spark, [("C1", "PARTICULIER"), ("c1", "PARTICULIER"), ("C2", "PATRIMONIAL")])
    h1 = vault.hub(df, "id_client", "hk_client")
    assert h1.count() == 2
    h2 = vault.hub(df, "id_client", "hk_client", existant=h1)
    assert_df_equality(h1, h2, ignore_row_order=True)


def test_satellite_historise_uniquement_les_changements(spark):
    v1 = vault.satellite(_clients(spark, [("C1", "PARTICULIER")]), ["id_client"], ["segment"], "hk_client")
    meme = vault.satellite(_clients(spark, [("C1", "PARTICULIER")]), ["id_client"], ["segment"], "hk_client",
                           existant=v1)
    assert meme.count() == 1
    change = vault.satellite(_clients(spark, [("C1", "PATRIMONIAL")]), ["id_client"], ["segment"], "hk_client",
                             existant=v1)
    assert sorted(r.segment for r in change.collect()) == ["PARTICULIER", "PATRIMONIAL"]
