package com.mckevin.creditrisk.domain.port.out;

import com.mckevin.creditrisk.domain.model.DemandeCredit;
import com.mckevin.creditrisk.domain.model.StatutDemande;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DemandeRepository {
    DemandeCredit enregistrer(DemandeCredit demande);

    Optional<DemandeCredit> trouver(UUID id);

    /** @param statut filtre facultatif (null = toutes), tri du plus récent au plus ancien */
    List<DemandeCredit> lister(StatutDemande statut);
}
