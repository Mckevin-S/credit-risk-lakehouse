select
    cast(date_arrete as date) as date_arrete,
    segment,
    nb_contrats,
    cast(encours as decimal(14, 2))           as encours,
    nb_defauts,
    cast(encours_en_defaut as decimal(14, 2)) as encours_en_defaut,
    cast(taux_defaut as numeric(8, 4))        as taux_defaut
from {{ source_parquet('marts/risque_par_segment') }}
