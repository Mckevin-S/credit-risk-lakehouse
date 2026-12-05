package com.mckevin.creditrisk.adapter.out.persistence;

import com.mckevin.creditrisk.domain.model.StatutDemande;
import com.mckevin.creditrisk.domain.port.in.GererDemandesUseCase;
import com.mckevin.creditrisk.domain.port.in.GererDemandesUseCase.DeposerCommande;
import com.mckevin.creditrisk.domain.port.in.GererDemandesUseCase.StatuerCommande;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import com.mckevin.creditrisk.ConteneursIT;
import com.mckevin.creditrisk.domain.model.ClasseRisque;
import com.mckevin.creditrisk.domain.port.in.SuivreContratsUseCase;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Intégration réelle : Flyway + JPA + contraintes PostgreSQL + journal MongoDB. */
class DemandePersistenceIT extends ConteneursIT {

    @Autowired
    SuivreContratsUseCase contrats;

    @Autowired
    GererDemandesUseCase useCase;

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void cycleCompletPersiste() {
        var d = useCase.deposer(new DeposerCommande("Awa Diallo", new BigDecimal("6000"), BigDecimal.ZERO,
                new BigDecimal("200000"), 240));
        useCase.statuer(new StatuerCommande(d.id(), true, "analyste", "Dossier solide"));

        var relue = useCase.consulter(d.id());
        assertThat(relue.statut()).isEqualTo(StatutDemande.ACCORDEE);
        assertThat(relue.evaluation().mensualite()).isEqualByComparingTo("1190.99");
        assertThat(useCase.lister(StatutDemande.ACCORDEE)).isNotEmpty();

        // lot 2 : contrat ouvert, paiement persisté, journal d'audit dans MongoDB
        var cs = contrats.encaisser(d.id(), new java.math.BigDecimal("1190.99"), "guichet");
        assertThat(cs.contrat().echeances()).hasSize(240);
        assertThat(cs.contrat().echeances().get(0).soldee()).isTrue();
        assertThat(contrats.consulter(d.id(), cs.contrat().echeances().get(1).dateEcheance().plusDays(90))
                .situation().classe()).isEqualTo(ClasseRisque.DEFAUT);
        assertThat(contrats.historique(d.id())).extracting(e -> e.type())
                .containsExactly("DEMANDE_DEPOSEE", "CREDIT_ACCORDE", "PAIEMENT_ENCAISSE");
    }

    @Test
    void laBaseRefuseUnTropPercuSurUneEcheance() {
        var d = useCase.deposer(new DeposerCommande("Ben", new BigDecimal("5000"), BigDecimal.ZERO,
                new BigDecimal("5000"), 12));
        useCase.statuer(new StatuerCommande(d.id(), true, "analyste", "OK"));
        assertThatThrownBy(() -> jdbc.update("UPDATE echeance SET montant_paye = montant_du + 1 WHERE contrat_id = ?",
                d.id())).hasMessageContaining("echeance");
    }

    @Test
    void laBaseRefuseUneDemandeStatueeSansDecision() {
        assertThatThrownBy(() -> jdbc.update("""
                INSERT INTO demande_credit (id, nom_emprunteur, revenus_mensuels, charges_mensuelles, montant,
                  duree_mois, deposee_le, statut)
                VALUES (gen_random_uuid(), 'X', 1000, 0, 5000, 24, now(), 'ACCORDEE')"""))
                .hasMessageContaining("decision_coherente");
    }
}
