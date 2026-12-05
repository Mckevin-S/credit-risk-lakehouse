package com.mckevin.creditrisk.application;

import com.mckevin.creditrisk.domain.model.ContratPret;
import com.mckevin.creditrisk.domain.model.Decision;
import com.mckevin.creditrisk.domain.model.DemandeCredit;
import com.mckevin.creditrisk.domain.model.DemandeIntrouvableException;
import com.mckevin.creditrisk.domain.model.Emprunteur;
import com.mckevin.creditrisk.domain.model.EvenementAudit;
import com.mckevin.creditrisk.domain.model.StatutDemande;
import com.mckevin.creditrisk.domain.port.in.GererDemandesUseCase;
import com.mckevin.creditrisk.domain.port.out.ContratRepository;
import com.mckevin.creditrisk.domain.port.out.DemandeRepository;
import com.mckevin.creditrisk.domain.port.out.JournalAudit;
import com.mckevin.creditrisk.domain.port.out.ServiceScoring;
import com.mckevin.creditrisk.domain.port.out.Horloge;
import com.mckevin.creditrisk.domain.service.PolitiqueOctroi;

import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Orchestration des cas d'usage ; aucune annotation de framework (assemblé dans config). */
public class ServiceDemandes implements GererDemandesUseCase {

    static final ZoneId PARIS = ZoneId.of("Europe/Paris");

    private final DemandeRepository repository;
    private final PolitiqueOctroi politique;
    private final Horloge horloge;
    private final ContratRepository contrats;
    private final JournalAudit journal;
    private final ServiceScoring scoring;

    public ServiceDemandes(DemandeRepository repository, PolitiqueOctroi politique, Horloge horloge,
                           ContratRepository contrats, JournalAudit journal, ServiceScoring scoring) {
        this.repository = repository;
        this.politique = politique;
        this.horloge = horloge;
        this.contrats = contrats;
        this.journal = journal;
        this.scoring = scoring;
    }

    @Override
    public DemandeCredit deposer(DeposerCommande c) {
        Emprunteur emprunteur = new Emprunteur(c.nom(), c.revenusMensuels(), c.chargesMensuelles());
        DemandeCredit demande = DemandeCredit.deposer(emprunteur, c.montant(), c.dureeMois(), horloge.maintenant());
        demande.enregistrerEvaluation(politique.evaluer(demande));
        scoring.scorer(demande).ifPresent(demande::attribuerScore);
        DemandeCredit enregistree = repository.enregistrer(demande);
        journal.consigner(new EvenementAudit(enregistree.id(), "DEMANDE_DEPOSEE", "conseiller", horloge.maintenant(),
                Map.of("montant", c.montant().toPlainString(),
                        "recommandation", enregistree.evaluation().recommandation().name())));
        return enregistree;
    }

    @Override
    public DemandeCredit statuer(StatuerCommande c) {
        DemandeCredit demande = consulter(c.demandeId());
        demande.statuer(new Decision(c.accordee(), c.analyste(), c.motif(), horloge.maintenant()));
        DemandeCredit enregistree = repository.enregistrer(demande);
        if (c.accordee()) {
            contrats.enregistrer(ContratPret.ouvrir(enregistree, horloge.maintenant().atZone(PARIS).toLocalDate()));
        }
        journal.consigner(new EvenementAudit(enregistree.id(), c.accordee() ? "CREDIT_ACCORDE" : "CREDIT_REFUSE",
                c.analyste(), horloge.maintenant(), Map.of("motif", c.motif())));
        return enregistree;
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
