from scoring import stockage
from scoring.rejeu import rejouer


def test_rejeu_csv_vers_sqlite(tmp_path):
    csv = tmp_path / "demandes.csv"
    csv.write_text("reference,revenus_mensuels,charges_mensuelles,montant,duree_mois,mensualite\n"
                   "A,6000,0,200000,240,1190.99\nB,3000,300,200000,240,1190.99\n", encoding="utf-8")
    url = f"sqlite:///{tmp_path / 'rejeu.db'}"
    rep = rejouer(str(csv), url)
    assert sum(rep.values()) == 2
    assert len(stockage.historique(stockage.moteur(url), "B")) == 1
