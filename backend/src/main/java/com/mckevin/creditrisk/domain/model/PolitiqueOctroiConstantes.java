package com.mckevin.creditrisk.domain.model;

import java.math.BigDecimal;

/** Paramètres de la politique d'octroi (inspirés de la recommandation HCSF : 35 % d'endettement). */
public final class PolitiqueOctroiConstantes {
    public static final int PLAFOND_ENDETTEMENT_POURCENT = 35;
    public static final int SEUIL_ETUDE_POURCENT = 33;
    public static final BigDecimal MONTANT_MIN = new BigDecimal("1000");
    public static final BigDecimal MONTANT_MAX = new BigDecimal("500000");
    public static final int DUREE_MIN_MOIS = 12;
    public static final int DUREE_MAX_MOIS = 300;

    private PolitiqueOctroiConstantes() { }
}
