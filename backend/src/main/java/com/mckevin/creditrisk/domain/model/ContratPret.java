package com.mckevin.creditrisk.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Contrat né d'une demande accordée : échéancier et encaissements.
 * Un paiement s'impute sur les échéances les plus anciennes non soldées.
 */
public final class ContratPret {

    public static final int SEUIL_DEFAUT_JOURS = 90;

    private final UUID id;
    private final String emprunteur;
    private final BigDecimal montant;
    private final List<Echeance> echeances;

    public ContratPret(UUID id, String emprunteur, BigDecimal montant, List<Echeance> echeances) {
        this.id = Objects.requireNonNull(id);
        this.emprunteur = emprunteur;
        this.montant = montant;
        if (echeances == null || echeances.isEmpty()) {
            throw new RegleMetierException("Un contrat doit avoir au moins une échéance");
        }
        this.echeances = List.copyOf(echeances);
    }

    /** Ouvre le contrat d'une demande accordée ; première échéance un mois après la date d'accord. */
    public static ContratPret ouvrir(DemandeCredit demande, LocalDate dateAccord) {
        if (demande.statut() != StatutDemande.ACCORDEE) {
            throw new RegleMetierException("Seule une demande accordée ouvre un contrat");
        }
        List<Echeance> plan = Echeancier.generer(demande.montant(), demande.evaluation().tauxAnnuelPourcent(),
                demande.dureeMois(), dateAccord.plusMonths(1));
        return new ContratPret(demande.id(), demande.emprunteur().nom(), demande.montant(), plan);
    }

    /** Impute un paiement ; refuse un montant nul, négatif ou supérieur au total restant dû. */
    public void encaisser(BigDecimal montant) {
        if (montant == null || montant.signum() <= 0 || montant.scale() > 2) {
            throw new RegleMetierException("Le paiement doit être positif et exprimé au centime près");
        }
        if (montant.compareTo(resteTotal()) > 0) {
            throw new RegleMetierException("Le paiement dépasse le montant restant dû (" + resteTotal() + " €)");
        }
        BigDecimal reste = montant;
        for (Echeance e : echeances) {
            if (reste.signum() == 0) {
                break;
            }
            BigDecimal impute = reste.min(e.resteAPayer());
            if (impute.signum() > 0) {
                e.encaisser(impute);
                reste = reste.subtract(impute);
            }
        }
    }

    public Situation situation(LocalDate dateArrete) {
        if (resteTotal().signum() == 0) {
            return new Situation(dateArrete, ClasseRisque.SOLDE, 0, BigDecimal.ZERO, 0, BigDecimal.ZERO);
        }
        List<Echeance> echuesImpayees = echeances.stream()
                .filter(e -> !e.dateEcheance().isAfter(dateArrete) && !e.soldee()).toList();
        BigDecimal impaye = echuesImpayees.stream().map(Echeance::resteAPayer).reduce(BigDecimal.ZERO, BigDecimal::add);
        long jours = echuesImpayees.isEmpty() ? 0
                : ChronoUnit.DAYS.between(echuesImpayees.get(0).dateEcheance(), dateArrete);
        BigDecimal crd = echeances.stream().filter(e -> !e.dateEcheance().isAfter(dateArrete))
                .reduce((a, b) -> b).map(Echeance::capitalRestantDu).orElse(montant);
        ClasseRisque classe = jours == 0 ? ClasseRisque.SAIN
                : jours >= SEUIL_DEFAUT_JOURS ? ClasseRisque.DEFAUT : ClasseRisque.RETARD;
        return new Situation(dateArrete, classe, jours, impaye, echuesImpayees.size(), crd);
    }

    private BigDecimal resteTotal() {
        return echeances.stream().map(Echeance::resteAPayer).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public UUID id() { return id; }
    public String emprunteur() { return emprunteur; }
    public BigDecimal montant() { return montant; }
    public List<Echeance> echeances() { return echeances; }
}
