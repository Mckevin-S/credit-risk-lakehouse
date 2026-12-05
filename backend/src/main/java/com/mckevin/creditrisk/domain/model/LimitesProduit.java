package com.mckevin.creditrisk.domain.model;

import java.math.BigDecimal;

import static com.mckevin.creditrisk.domain.model.PolitiqueOctroiConstantes.*;

final class LimitesProduit {
    private LimitesProduit() { }

    static void verifier(BigDecimal montant, int dureeMois) {
        if (montant == null || montant.compareTo(MONTANT_MIN) < 0 || montant.compareTo(MONTANT_MAX) > 0) {
            throw new RegleMetierException("Le montant doit être compris entre " + MONTANT_MIN + " et " + MONTANT_MAX + " €");
        }
        if (dureeMois < DUREE_MIN_MOIS || dureeMois > DUREE_MAX_MOIS) {
            throw new RegleMetierException("La durée doit être comprise entre " + DUREE_MIN_MOIS + " et " + DUREE_MAX_MOIS + " mois");
        }
    }
}
