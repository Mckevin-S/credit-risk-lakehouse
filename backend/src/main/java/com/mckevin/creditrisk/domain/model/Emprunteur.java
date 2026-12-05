package com.mckevin.creditrisk.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Situation financière déclarée par l'emprunteur.
 *
 * @param nom             nom complet
 * @param revenusMensuels revenus nets mensuels (strictement positifs)
 * @param chargesMensuelles mensualités de crédits déjà en cours (positives ou nulles)
 */
public record Emprunteur(String nom, BigDecimal revenusMensuels, BigDecimal chargesMensuelles) {
    public Emprunteur {
        if (nom == null || nom.isBlank()) {
            throw new RegleMetierException("Le nom de l'emprunteur est obligatoire");
        }
        Objects.requireNonNull(revenusMensuels, "revenusMensuels");
        Objects.requireNonNull(chargesMensuelles, "chargesMensuelles");
        if (revenusMensuels.signum() <= 0) {
            throw new RegleMetierException("Les revenus mensuels doivent être strictement positifs");
        }
        if (chargesMensuelles.signum() < 0) {
            throw new RegleMetierException("Les charges mensuelles ne peuvent pas être négatives");
        }
    }
}
