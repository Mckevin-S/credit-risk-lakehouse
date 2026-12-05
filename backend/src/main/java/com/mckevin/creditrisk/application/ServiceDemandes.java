package com.mckevin.creditrisk.application;

import com.mckevin.creditrisk.domain.model.Decision;
import com.mckevin.creditrisk.domain.model.DemandeCredit;
import com.mckevin.creditrisk.domain.model.DemandeIntrouvableException;
import com.mckevin.creditrisk.domain.model.Emprunteur;
import com.mckevin.creditrisk.domain.model.StatutDemande;
import com.mckevin.creditrisk.domain.port.in.GererDemandesUseCase;
import com.mckevin.creditrisk.domain.port.out.DemandeRepository;
import com.mckevin.creditrisk.domain.port.out.Horloge;
import com.mckevin.creditrisk.domain.service.PolitiqueOctroi;

import java.util.List;
import java.util.UUID;

/** Orchestration des cas d'usage ; aucune annotation de framework (assemblé dans config). */
public class ServiceDemandes implements GererDemandesUseCase {

    private final DemandeRepository repository;
    private final PolitiqueOctroi politique;
    private final Horloge horloge;

    public ServiceDemandes(DemandeRepository repository, PolitiqueOctroi politique, Horloge horloge) {
        this.repository = repository;
        this.politique = politique;
        this.horloge = horloge;
    }

    @Override
    public DemandeCredit deposer(DeposerCommande c) {
        Emprunteur emprunteur = new Emprunteur(c.nom(), c.revenusMensuels(), c.chargesMensuelles());
        DemandeCredit demande = DemandeCredit.deposer(emprunteur, c.montant(), c.dureeMois(), horloge.maintenant());
        demande.enregistrerEvaluation(politique.evaluer(demande));
        return repository.enregistrer(demande);
    }

    @Override
    public DemandeCredit statuer(StatuerCommande c) {
        DemandeCredit demande = consulter(c.demandeId());
        demande.statuer(new Decision(c.accordee(), c.analyste(), c.motif(), horloge.maintenant()));
        return repository.enregistrer(demande);
    }

    @Override
    public DemandeCredit consulter(UUID id) {
        return repository.trouver(id).orElseThrow(() -> new DemandeIntrouvableException(id));
    }

    @Override
    public List<DemandeCredit> lister(StatutDemande filtre) {
        return repository.lister(filtre);
    }
}
