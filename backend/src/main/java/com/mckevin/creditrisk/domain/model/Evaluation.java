package com.mckevin.creditrisk.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Résultat de la politique d'octroi.
 *
 * @param tauxAnnuelPourcent taux nominal appliqué
 * @param mensualite         mensualité du nouveau crédit
 * @param tauxEndettementPourcent (charges + mensualité) / revenus, en %
 * @param recommandation     avis automatique
 */
public record Evaluation(BigDecimal tauxAnnuelPourcent, BigDecimal mensualite,
                         BigDecimal tauxEndettementPourcent, Recommandation recommandation) {
    public Evaluation {
        Objects.requireNonNull(tauxAnnuelPourcent, "tauxAnnuelPourcent");
        Objects.requireNonNull(mensualite, "mensualite");
        Objects.requireNonNull(tauxEndettementPourcent, "tauxEndettementPourcent");
        Objects.requireNonNull(recommandation, "recommandation");
    }
}
