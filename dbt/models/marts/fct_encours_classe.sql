-- Fait : encours et impayés par date d'arrêté et classe de risque (schéma en étoile)
select
    s.date_arrete,
    s.classe,
    d.ordre                         as ordre_classe,
    count(*)                        as nb_contrats,
    sum(s.capital_restant_du)       as encours,
    sum(s.montant_impaye)           as montant_impaye,
    max(s.jours_de_retard)          as retard_max_jours
from {{ ref('stg_situation_contrats') }} s
join {{ ref('dim_classe_risque') }} d using (classe)
group by s.date_arrete, s.classe, d.ordre
