package com.mckevin.creditrisk.adapter.in.web;

import com.mckevin.creditrisk.domain.model.DemandeCredit;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

final class DemandeDtos {
    private DemandeDtos() { }

    record DeposerRequete(
            @NotBlank @Size(max = 120) String nom,
            @NotNull @DecimalMin("0.01") BigDecimal revenusMensuels,
            @NotNull @DecimalMin("0") BigDecimal chargesMensuelles,
            @NotNull @DecimalMin("1000") BigDecimal montant,
            @Min(12) @Max(300) int dureeMois) { }

    record StatuerRequete(
            @NotNull Boolean accordee,
            @NotBlank @Size(max = 120) String analyste,
            @NotBlank @Size(max = 500) String motif) { }

    record DemandeReponse(UUID id, String nom, BigDecimal revenusMensuels, BigDecimal chargesMensuelles,
                          BigDecimal montant, int dureeMois, Instant deposeeLe, String statut,
                          BigDecimal tauxAnnuel, BigDecimal mensualite, BigDecimal tauxEndettement,
                          String recommandation, Boolean decisionAccordee, String decisionAnalyste,
                          String decisionMotif, BigDecimal probabiliteDefaut, String classeScore) {

        static DemandeReponse de(DemandeCredit d) {
            var ev = d.evaluation();
            var dec = d.decision();
            return new DemandeReponse(d.id(), d.emprunteur().nom(), d.emprunteur().revenusMensuels(),
                    d.emprunteur().chargesMensuelles(), d.montant(), d.dureeMois(), d.deposeeLe(),
                    d.statut().name(),
                    ev == null ? null : ev.tauxAnnuelPourcent(),
                    ev == null ? null : ev.mensualite(),
                    ev == null ? null : ev.tauxEndettementPourcent(),
                    ev == null ? null : ev.recommandation().name(),
                    dec == null ? null : dec.accordee(),
                    dec == null ? null : dec.analyste(),
                    dec == null ? null : dec.motif(),
                    d.score() == null ? null : d.score().probabiliteDefaut(),
                    d.score() == null ? null : d.score().classe());
        }
    }
}
