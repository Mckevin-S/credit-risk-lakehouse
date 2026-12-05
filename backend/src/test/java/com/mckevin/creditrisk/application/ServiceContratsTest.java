package com.mckevin.creditrisk.application;

import com.mckevin.creditrisk.domain.model.ClasseRisque;
import com.mckevin.creditrisk.domain.model.ContratIntrouvableException;
import com.mckevin.creditrisk.domain.model.ContratPret;
import com.mckevin.creditrisk.domain.model.Echeancier;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ServiceContratsTest {

    private final ServiceDemandesTest.ContratsEnMemoire contrats = new ServiceDemandesTest.ContratsEnMemoire();
    private final ServiceDemandesTest.JournalEnMemoire journal = new ServiceDemandesTest.JournalEnMemoire();
    private final ServiceContrats service = new ServiceContrats(contrats, journal,
            () -> Instant.parse("2027-07-15T10:00:00Z"));

    private ContratPret ouvrir() {
        return contrats.enregistrer(new ContratPret(UUID.randomUUID(), "Awa", new BigDecimal("10000"),
                Echeancier.generer(new BigDecimal("10000"), new BigDecimal("4.50"), 12, LocalDate.of(2027, 4, 1))));
    }

    @Test
    void portefeuilleFiltreParClasseALaDateDuJour() {
        ContratPret enDefaut = ouvrir();
        ContratPret aJour = ouvrir();
        service.encaisser(aJour.id(), new BigDecimal("3415.16"), "guichet");
        assertThat(service.portefeuille(null, ClasseRisque.DEFAUT)).extracting(cs -> cs.contrat().id())
                .containsExactly(enDefaut.id());
        assertThat(service.portefeuille(LocalDate.of(2027, 7, 15), null)).hasSize(2);
        assertThat(journal.historique(aJour.id())).singleElement()
                .satisfies(e -> assertThat(e.type()).isEqualTo("PAIEMENT_ENCAISSE"));
    }

    @Test
    void contratInconnu() {
        assertThatThrownBy(() -> service.consulter(UUID.randomUUID(), null))
                .isInstanceOf(ContratIntrouvableException.class);
    }
}
