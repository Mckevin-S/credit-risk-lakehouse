package com.mckevin.creditrisk.domain.port.in;

import com.mckevin.creditrisk.domain.model.DemandeCredit;
import com.mckevin.creditrisk.domain.model.StatutDemande;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/** Port d'entrée : cas d'usage exposés aux adaptateurs (REST, batch…). */
public interface GererDemandesUseCase {

    record DeposerCommande(String nom, BigDecimal revenusMensuels, BigDecimal chargesMensuelles,
                           BigDecimal montant, int dureeMois) { }

    record StatuerCommande(UUID demandeId, boolean accordee, String analyste, String motif) { }

    /** Dépose la demande et l'évalue immédiatement. */
    DemandeCredit deposer(DeposerCommande commande);

    DemandeCredit statuer(StatuerCommande commande);

    DemandeCredit consulter(UUID id);

    List<DemandeCredit> lister(StatutDemande filtre);
}
