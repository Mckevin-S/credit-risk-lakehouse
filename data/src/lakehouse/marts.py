"""Data marts risque : situation des contrats à une date d'arrêté (défaut à 90 jours) et encours par segment."""
from __future__ import annotations

from pyspark.sql import DataFrame
from pyspark.sql import functions as F

SEUIL_DEFAUT_JOURS = 90


def situation_contrats(echeances: DataFrame, date_arrete: str) -> DataFrame:
    arrete = F.lit(date_arrete).cast("date")
    echues = echeances.where(F.col("date_echeance") <= arrete)
    impayees = echues.where(F.col("montant_paye") < F.col("montant_du"))
    retard = (impayees.groupBy("id_contrat")
              .agg(F.min("date_echeance").alias("plus_ancienne_impayee"),
                   F.sum(F.col("montant_du") - F.col("montant_paye")).alias("montant_impaye")))
    crd = (echues.groupBy("id_contrat").agg(F.max("numero").alias("derniere"))
           .join(echues, "id_contrat").where(F.col("numero") == F.col("derniere"))
           .select("id_contrat", "capital_restant_du"))
    jours = F.coalesce(F.datediff(arrete, F.col("plus_ancienne_impayee")), F.lit(0))
    return (crd.join(retard, "id_contrat", "left")
            .withColumn("jours_de_retard", jours)
            .withColumn("montant_impaye", F.coalesce("montant_impaye", F.lit(0)).cast("decimal(12,2)"))
            .withColumn("classe", F.when(jours >= SEUIL_DEFAUT_JOURS, "DEFAUT")
                        .when(jours > 0, "RETARD").otherwise("SAIN"))
            .withColumn("date_arrete", arrete)
            .drop("plus_ancienne_impayee"))


def mart_risque(situation: DataFrame, contrats: DataFrame, clients: DataFrame) -> DataFrame:
    base = situation.join(contrats.select("id_contrat", "id_client"), "id_contrat", how="inner").join(
        clients.select("id_client", "segment"), "id_client", how="inner")
    return (base.groupBy("date_arrete", "segment")
            .agg(F.count("*").alias("nb_contrats"),
                 F.sum("capital_restant_du").cast("decimal(14,2)").alias("encours"),
                 F.sum(F.when(F.col("classe") == "DEFAUT", 1).otherwise(0)).alias("nb_defauts"),
                 F.sum(F.when(F.col("classe") == "DEFAUT", F.col("capital_restant_du")).otherwise(0))
                 .cast("decimal(14,2)").alias("encours_en_defaut"),
                 F.sum("montant_impaye").cast("decimal(14,2)").alias("montant_impaye"))
            .withColumn("taux_defaut", F.round(F.col("nb_defauts") / F.col("nb_contrats"), 4))
            .orderBy("segment"))
