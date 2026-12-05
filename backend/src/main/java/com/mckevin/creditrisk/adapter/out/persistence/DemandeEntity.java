package com.mckevin.creditrisk.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Modèle de persistance JPA (Jakarta EE), distinct du modèle de domaine. */
@Entity
@Table(name = "demande_credit")
public class DemandeEntity {

    @Id
    private UUID id;

    @Version
    private Long version;

    @NotBlank
    @Column(name = "nom_emprunteur", nullable = false, length = 120)
    private String nomEmprunteur;

    @NotNull @DecimalMin("0.01")
    @Column(name = "revenus_mensuels", nullable = false, precision = 12, scale = 2)
    private BigDecimal revenusMensuels;

    @NotNull @DecimalMin("0")
    @Column(name = "charges_mensuelles", nullable = false, precision = 12, scale = 2)
    private BigDecimal chargesMensuelles;

    @NotNull
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal montant;

    @Min(12) @Max(300)
    @Column(name = "duree_mois", nullable = false)
    private int dureeMois;

    @NotNull
    @Column(name = "deposee_le", nullable = false)
    private Instant deposeeLe;

    @NotBlank
    @Column(nullable = false, length = 20)
    private String statut;

    @Column(name = "taux_annuel", precision = 5, scale = 2)
    private BigDecimal tauxAnnuel;

    @Column(precision = 12, scale = 2)
    private BigDecimal mensualite;

    @Column(name = "taux_endettement", precision = 6, scale = 2)
    private BigDecimal tauxEndettement;

    @Column(length = 30)
    private String recommandation;

    @Column(name = "decision_accordee")
    private Boolean decisionAccordee;

    @Column(name = "decision_analyste", length = 120)
    private String decisionAnalyste;

    @Column(name = "decision_motif", length = 500)
    private String decisionMotif;

    @Column(name = "decision_le")
    private Instant decisionLe;

    @Column(name = "probabilite_defaut", precision = 6, scale = 4)
    private BigDecimal probabiliteDefaut;

    @Column(name = "classe_score", length = 1)
    private String classeScore;

    protected DemandeEntity() { }

    // Accesseurs utilisés par le mapper (même paquet).
    UUID getId() { return id; }
    void setId(UUID id) { this.id = id; }
    String getNomEmprunteur() { return nomEmprunteur; }
    void setNomEmprunteur(String v) { this.nomEmprunteur = v; }
    BigDecimal getRevenusMensuels() { return revenusMensuels; }
    void setRevenusMensuels(BigDecimal v) { this.revenusMensuels = v; }
    BigDecimal getChargesMensuelles() { return chargesMensuelles; }
    void setChargesMensuelles(BigDecimal v) { this.chargesMensuelles = v; }
    BigDecimal getMontant() { return montant; }
    void setMontant(BigDecimal v) { this.montant = v; }
    int getDureeMois() { return dureeMois; }
    void setDureeMois(int v) { this.dureeMois = v; }
    Instant getDeposeeLe() { return deposeeLe; }
    void setDeposeeLe(Instant v) { this.deposeeLe = v; }
    String getStatut() { return statut; }
    void setStatut(String v) { this.statut = v; }
    BigDecimal getTauxAnnuel() { return tauxAnnuel; }
    void setTauxAnnuel(BigDecimal v) { this.tauxAnnuel = v; }
    BigDecimal getMensualite() { return mensualite; }
    void setMensualite(BigDecimal v) { this.mensualite = v; }
    BigDecimal getTauxEndettement() { return tauxEndettement; }
    void setTauxEndettement(BigDecimal v) { this.tauxEndettement = v; }
    String getRecommandation() { return recommandation; }
    void setRecommandation(String v) { this.recommandation = v; }
    Boolean getDecisionAccordee() { return decisionAccordee; }
    void setDecisionAccordee(Boolean v) { this.decisionAccordee = v; }
    String getDecisionAnalyste() { return decisionAnalyste; }
    void setDecisionAnalyste(String v) { this.decisionAnalyste = v; }
    String getDecisionMotif() { return decisionMotif; }
    void setDecisionMotif(String v) { this.decisionMotif = v; }
    Instant getDecisionLe() { return decisionLe; }
    void setDecisionLe(Instant v) { this.decisionLe = v; }
    BigDecimal getProbabiliteDefaut() { return probabiliteDefaut; }
    void setProbabiliteDefaut(BigDecimal v) { this.probabiliteDefaut = v; }
    String getClasseScore() { return classeScore; }
    void setClasseScore(String v) { this.classeScore = v; }
}
