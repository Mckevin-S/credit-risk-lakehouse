# Lakehouse crédit (lot 4)

Chaîne de données du système de gestion des crédits jusqu'aux data marts risque.

| Étape | Code | Rôle |
|---|---|---|
| Zone brute | `src/lakehouse/ingestion.py` | CSV → Parquet typé, partitionné par date de chargement, rejouable |
| Data Vault | `src/lakehouse/vault.py` | hubs, liens, satellites (hashdiff), chargement idempotent |
| Dédoublonnage | `scala/` (Spark, Scala 2.12) | une version par client, nom et e-mail normalisés |
| Marts | `src/lakehouse/marts.py` | situation des contrats (défaut à 90 jours), risque par segment |
| Qualité | `src/lakehouse/qualite.py`, `impala/controles_qualite.sql` | clés, unicité, rapprochement des encours |
| Catalogue | `hive/01_tables_externes.sql` | tables externes Hive sur HDFS |

```bash
pip install -r requirements.txt
pytest -q                                            # Spark local
LAKE_ROOT=lake python -m lakehouse.pipeline --date-chargement 2027-03-01 --date-arrete 2027-03-01
cd scala && sbt test                                 # job Scala (Java 17)
```

`LAKE_ROOT` vise un dossier local, `hdfs://namenode:8020/lake` (pile `docker-compose.data.yml`) ou un volume Databricks.

**Limite honnête** : Cloudera CDP n'est pas disponible gratuitement. La pile `docker-compose.data.yml` reproduit ses briques
open source (HDFS, Hive Metastore, HiveServer2, Impala). Elle est fournie pour un usage local et n'est pas exécutée en CI ;
les scripts Hive et Impala n'y sont donc pas testés automatiquement, contrairement aux jobs PySpark et Scala.
