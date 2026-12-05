package com.mckevin.creditrisk.domain.service;

import com.mckevin.creditrisk.domain.model.DemandeCredit;
import com.mckevin.creditrisk.domain.model.Evaluation;
import com.mckevin.creditrisk.domain.model.Recommandation;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

import static com.mckevin.creditrisk.domain.model.PolitiqueOctroiConstantes.PLAFOND_ENDETTEMENT_POURCENT;
import static com.mckevin.creditrisk.domain.model.PolitiqueOctroiConstantes.SEUIL_ETUDE_POURCENT;

/**
 * Politique d'octroi : barème de taux par durée, mensualité à annuités constantes,
 * taux d'endettement et recommandation. Sans dépendance technique.
 */
public final class PolitiqueOctroi {

    private static final MathContext MC = MathContext.DECIMAL64;
    private static final BigDecimal CENT = new BigDecimal("100");
    private static final BigDecimal DOUZE = new BigDecimal("12");

    public Evaluation evaluer(DemandeCredit demande) {
        BigDecimal taux = tauxAnnuel(demande.dureeMois());
        BigDecimal mensualite = mensualite(demande.montant(), taux, demande.dureeMois());
        BigDecimal endettement = demande.emprunteur().chargesMensuelles().add(mensualite)
                .multiply(CENT)
                .divide(demande.emprunteur().revenusMensuels(), 2, RoundingMode.HALF_UP);
        return new Evaluation(taux, mensualite, endettement, recommander(endettement));
    }

    /** Barème : ≤ 84 mois 4,50 % ; ≤ 180 mois 4,00 % ; au-delà 3,80 %. */
    static BigDecimal tauxAnnuel(int dureeMois) {
        if (dureeMois <= 84) {
            return new BigDecimal("4.50");
        }
        if (dureeMois <= 180) {
            return new BigDecimal("4.00");
        }
        return new BigDecimal("3.80");
    }

    /** M = C × t / (1 − (1 + t)^−n), t = taux mensuel. Arrondi au centime supérieur. */
    /** Point d'accès public utilisé par l'échéancier. */
    public static BigDecimal mensualitePour(BigDecimal capital, BigDecimal tauxAnnuelPourcent, int dureeMois) {
        return mensualite(capital, tauxAnnuelPourcent, dureeMois);
    }

    static BigDecimal mensualite(BigDecimal capital, BigDecimal tauxAnnuelPourcent, int dureeMois) {
        BigDecimal t = tauxAnnuelPourcent.divide(CENT, MC).divide(DOUZE, MC);
        BigDecimal facteur = BigDecimal.ONE.add(t).pow(dureeMois, MC);
        BigDecimal m = capital.multiply(t, MC).multiply(facteur, MC).divide(facteur.subtract(BigDecimal.ONE), MC);
        return m.setScale(2, RoundingMode.CEILING);
    }

    static Recommandation recommander(BigDecimal endettementPourcent) {
        if (endettementPourcent.compareTo(BigDecimal.valueOf(PLAFOND_ENDETTEMENT_POURCENT)) > 0) {
            return Recommandation.REFUS_AUTOMATIQUE;
        }
        if (endettementPourcent.compareTo(BigDecimal.valueOf(SEUIL_ETUDE_POURCENT)) > 0) {
            return Recommandation.ETUDE_APPROFONDIE;
        }
        return Recommandation.ACCORD_FAVORABLE;
    }
}
