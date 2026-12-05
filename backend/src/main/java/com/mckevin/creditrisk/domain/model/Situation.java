package com.mckevin.creditrisk.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Photographie du contrat à une date d'arrêté.
 *
 * @param joursDeRetard   âge de la plus ancienne échéance échue non soldée (0 si aucune)
 * @param montantImpaye   somme des restes à payer des échéances échues
 * @param capitalRestantDu capital restant dû après la dernière échéance échue
 */
public record Situation(LocalDate dateArrete, ClasseRisque classe, long joursDeRetard, BigDecimal montantImpaye,
                        int echeancesImpayees, BigDecimal capitalRestantDu) { }
