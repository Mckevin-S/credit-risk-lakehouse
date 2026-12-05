"""Arrêté quotidien du risque crédit : lakehouse → dbt (+ tests) → Elementary → BigQuery.

Les chemins et commandes sont paramétrés par variables d'environnement pour tourner à l'identique
dans le conteneur Airflow local et sur un worker de production.
"""
from __future__ import annotations

import os
from datetime import datetime, timedelta

from airflow import DAG
from airflow.operators.bash import BashOperator

RACINE = os.environ.get("CREDIT_REPO", "/opt/credit-risk-lakehouse")
LAKE = os.environ.get("LAKE_ROOT", f"{RACINE}/data/lake")
ENV = {"LAKE_ROOT": LAKE, "PYTHONPATH": f"{RACINE}/data/src", "DBT_PROFILES_DIR": f"{RACINE}/dbt"}

with DAG(
    dag_id="credit_risque_quotidien",
    description="Arrêté quotidien : zone brute, Data Vault, marts, dbt, qualité, publication",
    start_date=datetime(2027, 3, 1),
    schedule="0 6 * * *",
    catchup=False,
    max_active_runs=1,
    default_args={"retries": 2, "retry_delay": timedelta(minutes=10)},
    tags=["credit", "risque", "lakehouse"],
) as dag:
    lakehouse = BashOperator(
        task_id="lakehouse_pyspark",
        bash_command="python -m lakehouse.pipeline --date-chargement {{ ds }} --date-arrete {{ ds }}",
        env=ENV, append_env=True,
    )
    dedoublonnage = BashOperator(
        task_id="dedoublonnage_scala",
        bash_command=(f"spark-submit --class lakehouse.DedoublonnageClients "
                      f"{RACINE}/data/scala/target/scala-2.12/dedoublonnage-clients_2.12-0.4.0.jar "
                      f"{LAKE}/brut/clients {LAKE}/cure/clients"),
        env=ENV, append_env=True,
    )
    dbt_build = BashOperator(
        task_id="dbt_build",
        bash_command=f'cd {RACINE}/dbt && dbt build --vars "lake_root: {LAKE}"',
        env=ENV, append_env=True,
    )
    elementary = BashOperator(
        task_id="rapport_elementary",
        bash_command=f"cd {RACINE}/dbt && edr report --file-path {RACINE}/dbt/target/elementary.html",
        env=ENV, append_env=True,
    )
    bigquery = BashOperator(
        task_id="publication_bigquery",
        bash_command="python -m publication.bigquery --date-arrete {{ ds }}",
        env={**ENV, "PYTHONPATH": f"{RACINE}/orchestration"}, append_env=True,
    )

    lakehouse >> dedoublonnage >> dbt_build >> [elementary, bigquery]
