-- Tables externes Hive sur la zone brute et les marts (Parquet sur HDFS).
-- Exécution : beeline -u jdbc:hive2://hiveserver2:10000 -f hive/01_tables_externes.sql
CREATE DATABASE IF NOT EXISTS credit_brut LOCATION 'hdfs://namenode:8020/lake/brut';
CREATE DATABASE IF NOT EXISTS credit_marts LOCATION 'hdfs://namenode:8020/lake/marts';

CREATE EXTERNAL TABLE IF NOT EXISTS credit_brut.echeances (
    id_contrat STRING, numero INT, date_echeance DATE, montant_du DECIMAL(12,2),
    capital_restant_du DECIMAL(12,2), montant_paye DECIMAL(12,2), source STRING
)
PARTITIONED BY (date_chargement DATE)
STORED AS PARQUET
LOCATION 'hdfs://namenode:8020/lake/brut/echeances';
MSCK REPAIR TABLE credit_brut.echeances;

CREATE EXTERNAL TABLE IF NOT EXISTS credit_marts.risque_par_segment (
    date_arrete DATE, segment STRING, nb_contrats BIGINT, encours DECIMAL(14,2), nb_defauts BIGINT,
    encours_en_defaut DECIMAL(14,2), montant_impaye DECIMAL(14,2), taux_defaut DOUBLE
)
STORED AS PARQUET
LOCATION 'hdfs://namenode:8020/lake/marts/risque_par_segment';

CREATE EXTERNAL TABLE IF NOT EXISTS credit_marts.situation_contrats (
    id_contrat STRING, capital_restant_du DECIMAL(12,2), montant_impaye DECIMAL(12,2),
    jours_de_retard INT, classe STRING, date_arrete DATE
)
STORED AS PARQUET
LOCATION 'hdfs://namenode:8020/lake/marts/situation_contrats';
