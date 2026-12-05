"""Zone brute : CSV → Parquet, typé, horodaté, partitionné par date de chargement (rejouable)."""
from __future__ import annotations

from pyspark.sql import DataFrame, SparkSession
from pyspark.sql import functions as F

SCHEMAS = {
    "clients": "id_client STRING, nom STRING, email STRING, segment STRING, date_maj DATE",
    "contrats": "id_contrat STRING, id_client STRING, montant DECIMAL(12,2), taux_annuel DECIMAL(5,2), "
                "duree_mois INT, date_debut DATE",
    "echeances": "id_contrat STRING, numero INT, date_echeance DATE, montant_du DECIMAL(12,2), "
                 "capital_restant_du DECIMAL(12,2), montant_paye DECIMAL(12,2)",
}


def lire(spark: SparkSession, source: str, chemin: str) -> DataFrame:
    return (spark.read.option("header", True).option("mode", "FAILFAST").schema(SCHEMAS[source]).csv(chemin)
            .withColumn("source", F.lit(source)))


def charger(spark: SparkSession, source: str, chemin_csv: str, racine: str, date_chargement: str) -> int:
    df = lire(spark, source, chemin_csv).withColumn("date_chargement", F.lit(date_chargement).cast("date"))
    (df.write.mode("overwrite").option("partitionOverwriteMode", "dynamic")
     .partitionBy("date_chargement").parquet(f"{racine}/brut/{source}"))
    return df.count()
