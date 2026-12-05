package com.mckevin.creditrisk.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Agrégat « demande de crédit » : porte le cycle de vie
 * DEPOSEE → EVALUEE → ACCORDEE | REFUSEE et garantit ses invariants.
 */
public final class DemandeCredit {

    private final UUID id;
    private final Emprunteur emprunteur;
    private final BigDecimal montant;
    private final int dureeMois;
    private final Instant deposeeLe;
    private StatutDemande statut;
    private Evaluation evaluation;
    private Decision decision;
    private ScoreRisque score;

    private DemandeCredit(UUID id, Emprunteur emprunteur, BigDecimal montant, int dureeMois, Instant deposeeLe,
                          StatutDemande statut, Evaluation evaluation, Decision decision) {
        this.id = Objects.requireNonNull(id, "id");
        this.emprunteur = Objects.requireNonNull(emprunteur, "emprunteur");
        this.montant = Objects.requireNonNull(montant, "montant");
        this.dureeMois = dureeMois;
        this.deposeeLe = Objects.requireNonNull(deposeeLe, "deposeeLe");
        this.statut = Objects.requireNonNull(statut, "statut");
        this.evaluation = evaluation;
        this.decision = decision;
    }

    /** Dépose une nouvelle demande après contrôle des bornes produit. */
    public static DemandeCredit deposer(Emprunteur emprunteur, BigDecimal montant, int dureeMois, Instant maintenant) {
        LimitesProduit.verifier(montant, dureeMois);
        return new DemandeCredit(UUID.randomUUID(), emprunteur, montant, dureeMois, maintenant,
                StatutDemande.DEPOSEE, null, null);
    }

    /** Reconstitue une demande depuis le stockage, sans rejouer les règles de dépôt. */
    public static DemandeCredit reconstituer(UUID id, Emprunteur emprunteur, BigDecimal montant, int dureeMois,
                                             Instant deposeeLe, StatutDemande statut, Evaluation evaluation,
                                             Decision decision, ScoreRisque score) {
        DemandeCredit d = new DemandeCredit(id, emprunteur, montant, dureeMois, deposeeLe, statut, evaluation, decision);
        d.score = score;
        return d;
    }

    public void attribuerScore(ScoreRisque nouveauScore) {
        this.score = nouveauScore;
    }

    public void enregistrerEvaluation(Evaluation nouvelleEvaluation) {
        if (statut != StatutDemande.DEPOSEE) {
            throw new TransitionInterditeException(statut, StatutDemande.EVALUEE);
        }
        this.evaluation = Objects.requireNonNull(nouvelleEvaluation, "evaluation");
        this.statut = StatutDemande.EVALUEE;
    }

    /**
     * L'analyste statue. Un accord est impossible si l'évaluation dépasse le plafond
     * d'endettement (règle prudentielle non contournable).
     */
    public void statuer(Decision nouvelleDecision) {
        Objects.requireNonNull(nouvelleDecision, "decision");
        StatutDemande cible = nouvelleDecision.accordee() ? StatutDemande.ACCORDEE : StatutDemande.REFUSEE;
        if (statut != StatutDemande.EVALUEE) {
            throw new TransitionInterditeException(statut, cible);
        }
        if (nouvelleDecision.accordee() && evaluation.recommandation() == Recommandation.REFUS_AUTOMATIQUE) {
            throw new RegleMetierException(
                    "Accord impossible : le taux d'endettement dépasse le plafond de "
                            + PolitiqueOctroiConstantes.PLAFOND_ENDETTEMENT_POURCENT + " %");
        }
        this.decision = nouvelleDecision;
        this.statut = cible;
    }

    public UUID id() { return id; }
    public Emprunteur emprunteur() { return emprunteur; }
    public BigDecimal montant() { return montant; }
    public int dureeMois() { return dureeMois; }
    public Instant deposeeLe() { return deposeeLe; }
    public StatutDemande statut() { return statut; }
    public Evaluation evaluation() { return evaluation; }
    public Decision decision() { return decision; }
    public ScoreRisque score() { return score; }
}
