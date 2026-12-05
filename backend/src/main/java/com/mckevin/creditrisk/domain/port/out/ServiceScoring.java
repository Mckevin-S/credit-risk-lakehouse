package com.mckevin.creditrisk.domain.port.out;

import com.mckevin.creditrisk.domain.model.DemandeCredit;
import com.mckevin.creditrisk.domain.model.ScoreRisque;

import java.util.Optional;

/** Le score est un éclairage : son indisponibilité ne bloque jamais le dépôt d'une demande. */
@FunctionalInterface
public interface ServiceScoring {
    Optional<ScoreRisque> scorer(DemandeCredit demande);
}
