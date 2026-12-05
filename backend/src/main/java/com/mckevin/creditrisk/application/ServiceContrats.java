package com.mckevin.creditrisk.application;

import com.mckevin.creditrisk.domain.model.ClasseRisque;
import com.mckevin.creditrisk.domain.model.ContratIntrouvableException;
import com.mckevin.creditrisk.domain.model.ContratPret;
import com.mckevin.creditrisk.domain.model.EvenementAudit;
import com.mckevin.creditrisk.domain.port.in.SuivreContratsUseCase;
import com.mckevin.creditrisk.domain.port.out.ContratRepository;
import com.mckevin.creditrisk.domain.port.out.Horloge;
import com.mckevin.creditrisk.domain.port.out.JournalAudit;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ServiceContrats implements SuivreContratsUseCase {

    private final ContratRepository contrats;
    private final JournalAudit journal;
    private final Horloge horloge;

    public ServiceContrats(ContratRepository contrats, JournalAudit journal, Horloge horloge) {
        this.contrats = contrats;
        this.journal = journal;
        this.horloge = horloge;
    }

    @Override
    public ContratEtSituation consulter(UUID id, LocalDate dateArrete) {
        ContratPret c = charger(id);
        return new ContratEtSituation(c, c.situation(arrete(dateArrete)));
    }

    @Override
    public ContratEtSituation encaisser(UUID id, BigDecimal montant, String acteur) {
        ContratPret c = charger(id);
        c.encaisser(montant);
        ContratPret enregistre = contrats.enregistrer(c);
        journal.consigner(new EvenementAudit(id, "PAIEMENT_ENCAISSE", acteur, horloge.maintenant(),
                Map.of("montant", montant.toPlainString())));
        return new ContratEtSituation(enregistre, enregistre.situation(arrete(null)));
    }

    @Override
    public List<ContratEtSituation> portefeuille(LocalDate dateArrete, ClasseRisque classe) {
        LocalDate d = arrete(dateArrete);
        return contrats.tous().stream()
                .map(c -> new ContratEtSituation(c, c.situation(d)))
                .filter(cs -> classe == null || cs.situation().classe() == classe)
                .toList();
    }

    @Override
    public List<EvenementAudit> historique(UUID dossierId) {
        return journal.historique(dossierId);
    }

    private ContratPret charger(UUID id) {
        return contrats.trouver(id).orElseThrow(() -> new ContratIntrouvableException(id));
    }

    private LocalDate arrete(LocalDate demandee) {
        return demandee != null ? demandee : horloge.maintenant().atZone(ServiceDemandes.PARIS).toLocalDate();
    }
}
