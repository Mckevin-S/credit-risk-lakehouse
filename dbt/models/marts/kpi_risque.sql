-- Indicateurs synthétiques par date d'arrêté (source des tableaux Power BI et Grafana)
select
    date_arrete,
    sum(nb_contrats)                                            as nb_contrats,
    sum(encours)                                                as encours_total,
    sum(case when classe = 'DEFAUT' then encours else 0 end)    as encours_defaut,
    round(sum(case when classe = 'DEFAUT' then encours else 0 end) / nullif(sum(encours), 0), 4) as taux_encours_defaut
from {{ ref('fct_encours_classe') }}
group by date_arrete
