package com.mckevin.creditrisk.adapter.out.persistence;

import com.mckevin.creditrisk.domain.model.Decision;
import com.mckevin.creditrisk.domain.model.DemandeCredit;
import com.mckevin.creditrisk.domain.model.Emprunteur;
import com.mckevin.creditrisk.domain.model.Evaluation;
import com.mckevin.creditrisk.domain.model.Recommandation;
import com.mckevin.creditrisk.domain.model.ScoreRisque;
import com.mckevin.creditrisk.domain.model.StatutDemande;

final class DemandeMapper {
    private DemandeMapper() { }

    static void copierVers(DemandeCredit d, DemandeEntity e) {
        e.setId(d.id());
        e.setNomEmprunteur(d.emprunteur().nom());
        e.setRevenusMensuels(d.emprunteur().revenusMensuels());
        e.setChargesMensuelles(d.emprunteur().chargesMensuelles());
        e.setMontant(d.montant());
        e.setDureeMois(d.dureeMois());
        e.setDeposeeLe(d.deposeeLe());
        e.setStatut(d.statut().name());
        Evaluation ev = d.evaluation();
        if (ev != null) {
            e.setTauxAnnuel(ev.tauxAnnuelPourcent());
            e.setMensualite(ev.mensualite());
            e.setTauxEndettement(ev.tauxEndettementPourcent());
            e.setRecommandation(ev.recommandation().name());
        }
        if (d.score() != null) {
            e.setProbabiliteDefaut(d.score().probabiliteDefaut());
            e.setClasseScore(d.score().classe());
        }
        Decision dec = d.decision();
        if (dec != null) {
            e.setDecisionAccordee(dec.accordee());
            e.setDecisionAnalyste(dec.analyste());
            e.setDecisionMotif(dec.motif());
            e.setDecisionLe(dec.prisLe());
        }
    }

    static DemandeCredit versDomaine(DemandeEntity e) {
        Evaluation ev = e.getRecommandation() == null ? null : new Evaluation(e.getTauxAnnuel(), e.getMensualite(),
                e.getTauxEndettement(), Recommandation.valueOf(e.getRecommandation()));
        Decision dec = e.getDecisionAccordee() == null ? null : new Decision(e.getDecisionAccordee(),
                e.getDecisionAnalyste(), e.getDecisionMotif(), e.getDecisionLe());
        return DemandeCredit.reconstituer(e.getId(),
                new Emprunteur(e.getNomEmprunteur(), e.getRevenusMensuels(), e.getChargesMensuelles()),
                e.getMontant(), e.getDureeMois(), e.getDeposeeLe(), StatutDemande.valueOf(e.getStatut()), ev, dec,
                e.getClasseScore() == null ? null : new ScoreRisque(e.getProbabiliteDefaut(), e.getClasseScore()));
    }
}
