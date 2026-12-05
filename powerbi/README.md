# Rapport Power BI « Risque crédit »

Power BI Desktop ne fonctionne que sous Windows et le fichier `.pbix` est binaire : il n'est pas généré par la CI.
Ce dossier contient tout ce qu'il faut pour le construire en quelques minutes, de façon reproductible.

1. Produire les données : `dbt build` (voir `dbt/`), puis `python powerbi/export_powerbi.py dbt/credit.duckdb`.
2. Dans Power BI Desktop : *Obtenir les données → Texte/CSV*, importer les trois fichiers de `powerbi/donnees/` (séparateur `;`).
3. Relations : `fct_encours_classe[classe]` → `dim_classe_risque[classe]` (plusieurs à un).
4. Mesures DAX :

```DAX
Encours total = SUM(fct_encours_classe[encours])
Encours en défaut = CALCULATE([Encours total], dim_classe_risque[classe] = "DEFAUT")
Taux d'encours en défaut = DIVIDE([Encours en défaut], [Encours total])
Impayés = SUM(fct_encours_classe[montant_impaye])
Variation encours défaut (M-1) =
    VAR courant = [Encours en défaut]
    VAR precedent = CALCULATE([Encours en défaut], DATEADD(fct_encours_classe[date_arrete], -1, MONTH))
    RETURN DIVIDE(courant - precedent, precedent)
```

5. Pages : *Synthèse* (cartes : encours, taux de défaut, impayés), *Répartition* (histogramme empilé de l'encours par classe,
   trié sur `dim_classe_risque[ordre]`), *Évolution* (courbe du taux d'encours en défaut par date d'arrêté).

En production, la source serait la table BigQuery `credit_risque.risque_par_segment` (connecteur Google BigQuery de Power BI)
ou l'entrepôt Databricks (connecteur Azure Databricks), à la place des CSV.
