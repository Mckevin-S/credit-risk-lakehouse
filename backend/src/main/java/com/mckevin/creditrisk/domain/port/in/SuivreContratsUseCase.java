package com.mckevin.creditrisk.domain.port.in;

import com.mckevin.creditrisk.domain.model.ClasseRisque;
import com.mckevin.creditrisk.domain.model.ContratPret;
import com.mckevin.creditrisk.domain.model.EvenementAudit;
import com.mckevin.creditrisk.domain.model.Situation;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface SuivreContratsUseCase {

    record ContratEtSituation(ContratPret contrat, Situation situation) { }

    ContratEtSituation consulter(UUID id, LocalDate dateArrete);

    ContratEtSituation encaisser(UUID id, BigDecimal montant, String acteur);

    /** Portefeuille à une date d'arrêté, filtré par classe de risque (null = tout). */
    List<ContratEtSituation> portefeuille(LocalDate dateArrete, ClasseRisque classe);

    List<EvenementAudit> historique(UUID dossierId);
}
