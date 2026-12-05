-- Échoue si une ligne viole la règle des 90 jours
select * from {{ ref('stg_situation_contrats') }}
where (classe = 'DEFAUT' and jours_de_retard < 90)
   or (classe = 'RETARD' and (jours_de_retard = 0 or jours_de_retard >= 90))
   or (classe = 'SAIN' and jours_de_retard > 0)
