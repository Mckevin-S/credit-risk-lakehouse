package com.mckevin.creditrisk.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Ligne d'échéancier. {@code montantPaye} cumule les paiements reçus (paiements partiels admis).
 */
public final class Echeance {
    private final int numero;
    private final LocalDate dateEcheance;
    private final BigDecimal montantDu;
    private final BigDecimal interets;
    private final BigDecimal capital;
    private final BigDecimal capitalRestantDu;
    private BigDecimal montantPaye;

    public Echeance(int numero, LocalDate dateEcheance, BigDecimal montantDu, BigDecimal interets, BigDecimal capital,
                    BigDecimal capitalRestantDu, BigDecimal montantPaye) {
        this.numero = numero;
        this.dateEcheance = Objects.requireNonNull(dateEcheance);
        this.montantDu = montantDu;
        this.interets = interets;
        this.capital = capital;
        this.capitalRestantDu = capitalRestantDu;
        this.montantPaye = montantPaye == null ? BigDecimal.ZERO : montantPaye;
    }

    void encaisser(BigDecimal montant) {
        montantPaye = montantPaye.add(montant);
    }

    public BigDecimal resteAPayer() {
        return montantDu.subtract(montantPaye).max(BigDecimal.ZERO);
    }

    public boolean soldee() {
        return resteAPayer().signum() == 0;
    }

    public int numero() { return numero; }
    public LocalDate dateEcheance() { return dateEcheance; }
    public BigDecimal montantDu() { return montantDu; }
    public BigDecimal interets() { return interets; }
    public BigDecimal capital() { return capital; }
    public BigDecimal capitalRestantDu() { return capitalRestantDu; }
    public BigDecimal montantPaye() { return montantPaye; }
}
