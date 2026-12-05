select
    id_contrat,
    cast(date_arrete as date)              as date_arrete,
    cast(capital_restant_du as decimal(14, 2)) as capital_restant_du,
    cast(montant_impaye as decimal(14, 2)) as montant_impaye,
    cast(jours_de_retard as integer)       as jours_de_retard,
    classe
from {{ source_parquet('marts/situation_contrats') }}
