-- Le total du fait doit égaler l'agrégat PySpark par segment (à un centime près)
with f as (select date_arrete, sum(encours) as total from {{ ref('fct_encours_classe') }} group by 1),
     s as (select date_arrete, sum(encours) as total from {{ ref('stg_risque_segment') }} group by 1)
select f.date_arrete, f.total, s.total
from f join s using (date_arrete)
where abs(f.total - s.total) > 0.01
