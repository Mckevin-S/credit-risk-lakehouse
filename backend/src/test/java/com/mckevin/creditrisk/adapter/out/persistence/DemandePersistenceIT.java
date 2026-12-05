package com.mckevin.creditrisk.adapter.out.persistence;

import com.mckevin.creditrisk.domain.model.StatutDemande;
import com.mckevin.creditrisk.domain.port.in.GererDemandesUseCase;
import com.mckevin.creditrisk.domain.port.in.GererDemandesUseCase.DeposerCommande;
import com.mckevin.creditrisk.domain.port.in.GererDemandesUseCase.StatuerCommande;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Intégration réelle : Flyway + JPA + contraintes PostgreSQL. */
@SpringBootTest
@Testcontainers
class DemandePersistenceIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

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
