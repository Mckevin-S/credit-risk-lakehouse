"""Exécution complète : génération (option), brut, Data Vault, marts, contrôles. Utilisé par Airflow et Databricks."""
from __future__ import annotations

import argparse
import sys
from pathlib import Path

from lakehouse import ingestion, marts, qualite, vault
from lakehouse.generation import generer
from lakehouse.session import racine, spark


def executer(date_chargement: str, date_arrete: str, entree: str | None = None) -> list[qualite.Ecart]:
    s = spark("pipeline-credit")
    r = racine()
    if entree is None:
        entree = str(Path(r) / "extraits")
        generer(Path(entree))
    for source in ingestion.SCHEMAS:
        ingestion.charger(s, source, f"{entree}/{source}.csv", r, date_chargement)
    brut = {k: s.read.parquet(f"{r}/brut/{k}").where(f"date_chargement = '{date_chargement}'")
            for k in ingestion.SCHEMAS}
    hub_client = vault.hub(brut["clients"], "id_client", "hk_client")
    sat_client = vault.satellite(brut["clients"], ["id_client"], ["segment"], "hk_client")
    lien = vault.lien(brut["contrats"], "id_client", "id_contrat", "lk_client_contrat")
    for nom, df in {"hub_client": hub_client, "sat_client": sat_client, "lien_client_contrat": lien}.items():
        df.write.mode("overwrite").parquet(f"{r}/vault/{nom}")
    clients = brut["clients"].dropDuplicates(["id_client"])
    situation = marts.situation_contrats(brut["echeances"], date_arrete)
    mart = marts.mart_risque(situation, brut["contrats"], clients)
    situation.write.mode("overwrite").parquet(f"{r}/marts/situation_contrats")
    mart.write.mode("overwrite").parquet(f"{r}/marts/risque_par_segment")
    return (qualite.cles_non_nulles(brut["contrats"], ["id_contrat", "id_client"], "contrats")
            + qualite.unicite(hub_client, ["hk_client"], "hub_client")
            + qualite.rapprochement_encours(mart, situation))


def main() -> None:
    a = argparse.ArgumentParser()
    a.add_argument("--date-chargement", required=True)
    a.add_argument("--date-arrete", required=True)
    a.add_argument("--entree")
    args = a.parse_args()
    ecarts = executer(args.date_chargement, args.date_arrete, args.entree)
    for e in ecarts:
        print(f"[{e.regle}] {e.detail}", file=sys.stderr)
    sys.exit(1 if ecarts else 0)


if __name__ == "__main__":
    main()
