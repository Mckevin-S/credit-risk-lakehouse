from datetime import date
from decimal import Decimal

from lakehouse import marts, qualite

SCHEMA = ("id_contrat STRING, numero INT, date_echeance DATE, montant_du DECIMAL(12,2), "
          "capital_restant_du DECIMAL(12,2), montant_paye DECIMAL(12,2)")


def _echeances(spark):
    d = Decimal
    return spark.createDataFrame([
        ("SAIN", 1, date(2027, 1, 1), d("100"), d("900"), d("100")),
        ("SAIN", 2, date(2027, 2, 1), d("100"), d("800"), d("100")),
        ("RETARD", 1, date(2027, 1, 1), d("100"), d("900"), d("100")),
        ("RETARD", 2, date(2027, 2, 1), d("100"), d("800"), d("40")),
        ("DEFAUT", 1, date(2026, 11, 1), d("100"), d("900"), d("0")),
        ("DEFAUT", 2, date(2026, 12, 1), d("100"), d("800"), d("0")),
        ("FUTUR", 1, date(2027, 6, 1), d("100"), d("900"), d("0")),
    ], SCHEMA)


def test_situation_aux_bornes_de_classe(spark):
    s = {r.id_contrat: r for r in marts.situation_contrats(_echeances(spark), "2027-02-15").collect()}
    assert s["SAIN"].classe == "SAIN" and s["SAIN"].jours_de_retard == 0
    assert s["RETARD"].classe == "RETARD" and s["RETARD"].jours_de_retard == 14
    assert s["RETARD"].montant_impaye == Decimal("60.00")
    assert s["DEFAUT"].classe == "DEFAUT" and s["DEFAUT"].jours_de_retard == 106
    assert "FUTUR" not in s  # aucune échéance échue : pas encore dans l'encours suivi
    assert s["DEFAUT"].capital_restant_du == Decimal("800.00")


def test_defaut_exactement_a_90_jours(spark):
    s = {r.id_contrat: r for r in marts.situation_contrats(_echeances(spark), "2027-01-30").collect()}
    assert s["DEFAUT"].jours_de_retard == 90 and s["DEFAUT"].classe == "DEFAUT"


def test_mart_par_segment_et_rapprochement(spark):
    situation = marts.situation_contrats(_echeances(spark), "2027-02-15")
    contrats = spark.createDataFrame([("SAIN", "C1"), ("RETARD", "C2"), ("DEFAUT", "C3")], "id_contrat STRING, id_client STRING")
    clients = spark.createDataFrame([("C1", "PARTICULIER"), ("C2", "PARTICULIER"), ("C3", "PROFESSIONNEL")],
                                    "id_client STRING, segment STRING")
    m = {r.segment: r for r in marts.mart_risque(situation, contrats, clients).collect()}
    assert m["PARTICULIER"].nb_contrats == 2 and m["PARTICULIER"].nb_defauts == 0
    assert m["PROFESSIONNEL"].taux_defaut == 1.0
    assert m["PROFESSIONNEL"].encours_en_defaut == Decimal("800.00")
    mart = marts.mart_risque(situation, contrats, clients)
    assert qualite.rapprochement_encours(mart, situation) == []
