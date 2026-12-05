# ADR 0002 – Data Vault entre la zone brute et les marts

**Statut** : accepté

## Contexte
Les sources bancaires changent (nouveaux attributs, corrections a posteriori) et l'audit exige l'historique.

## Décision
Zone brute Parquet partitionnée par date de chargement, puis Data Vault 2.0 (hubs, liens, satellites historisés par hashdiff, clés normalisées), puis marts en étoile calculés par PySpark et dbt.

## Conséquences
Chargements rejouables et idempotents, historique complet ; davantage de tables à maintenir. La même fonction de clé est utilisée côté PySpark et côté dbt.
