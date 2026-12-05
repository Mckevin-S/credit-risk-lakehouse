package com.mckevin.creditrisk.domain.model;

import com.mckevin.creditrisk.domain.service.PolitiqueOctroi;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Tableau d'amortissement à annuités constantes ; la dernière échéance absorbe les arrondis. */
public final class Echeancier {
    private Echeancier() { }

    public static List<Echeance> generer(BigDecimal capital, BigDecimal tauxAnnuelPourcent, int dureeMois,
                                         LocalDate premiereEcheance) {
        BigDecimal mensualite = PolitiqueOctroi.mensualitePour(capital, tauxAnnuelPourcent, dureeMois);
        BigDecimal tauxMensuel = tauxAnnuelPourcent.divide(new BigDecimal("1200"), MathContext.DECIMAL64);
        List<Echeance> plan = new ArrayList<>(dureeMois);
        BigDecimal restant = capital;
        for (int n = 1; n <= dureeMois; n++) {
            BigDecimal interets = restant.multiply(tauxMensuel).setScale(2, RoundingMode.HALF_UP);
            BigDecimal partCapital = n == dureeMois ? restant : mensualite.subtract(interets).min(restant);
            BigDecimal du = partCapital.add(interets);
            restant = restant.subtract(partCapital);
            plan.add(new Echeance(n, premiereEcheance.plusMonths(n - 1L), du, interets, partCapital, restant,
                    BigDecimal.ZERO));
        }
        return plan;
    }
}
