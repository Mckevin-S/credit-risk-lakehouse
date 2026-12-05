package com.mckevin.creditrisk.domain;

import com.mckevin.creditrisk.domain.model.ClasseRisque;
import com.mckevin.creditrisk.domain.model.ContratPret;
import com.mckevin.creditrisk.domain.model.Decision;
import com.mckevin.creditrisk.domain.model.DemandeCredit;
import com.mckevin.creditrisk.domain.model.Echeance;
import com.mckevin.creditrisk.domain.model.Echeancier;
import com.mckevin.creditrisk.domain.model.RegleMetierException;
import com.mckevin.creditrisk.domain.model.Situation;
import com.mckevin.creditrisk.domain.service.PolitiqueOctroi;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ContratPretTest {

    private static final LocalDate PREMIERE = LocalDate.of(2027, 4, 1);

    private ContratPret contrat() {
        return new ContratPret(UUID.randomUUID(), "Awa", new BigDecimal("10000"),
                Echeancier.generer(new BigDecimal("10000"), new BigDecimal("4.50"), 12, PREMIERE));
    }

    @Test
    @DisplayName("échéancier : le capital remboursé égale le capital emprunté, dernière ligne à zéro")
    void echeancierEquilibre() {
        List<Echeance> plan = Echeancier.generer(new BigDecimal("200000"), new BigDecimal("3.80"), 240, PREMIERE);
        assertThat(plan).hasSize(240);
        assertThat(plan.stream().map(Echeance::capital).reduce(BigDecimal.ZERO, BigDecimal::add))
                .isEqualByComparingTo("200000");
        assertThat(plan.get(0).montantDu()).isEqualByComparingTo("1190.99");
        assertThat(plan.get(0).interets()).isEqualByComparingTo("633.33");
        assertThat(plan.get(239).capitalRestantDu()).isEqualByComparingTo("0");
        assertThat(plan.get(239).dateEcheance()).isEqualTo(LocalDate.of(2047, 3, 1));
    }

    @ParameterizedTest(name = "arrêté au {0} sans paiement → {1}, {2} jours")
    @CsvSource({"2027-03-31, SAIN, 0", "2027-04-01, SAIN, 0", "2027-04-02, RETARD, 1",
            "2027-06-29, RETARD, 89", "2027-06-30, DEFAUT, 90"})
    @DisplayName("classement aux bornes : défaut à 90 jours de retard")
    void classementAuxBornes(LocalDate arrete, ClasseRisque classe, long jours) {
        Situation s = contrat().situation(arrete);
        assertThat(s.classe()).isEqualTo(classe);
        assertThat(s.joursDeRetard()).isEqualTo(jours);
    }

    @Test
    @DisplayName("un paiement s'impute sur la plus ancienne échéance, les paiements partiels sont cumulés")
    void imputation() {
        ContratPret c = contrat();
        c.encaisser(new BigDecimal("500.00"));
        c.encaisser(new BigDecimal("353.79"));
        assertThat(c.echeances().get(0).soldee()).isTrue();
        assertThat(c.situation(LocalDate.of(2027, 4, 20)).classe()).isEqualTo(ClasseRisque.SAIN);
        Situation mai = c.situation(LocalDate.of(2027, 5, 10));
        assertThat(mai.classe()).isEqualTo(ClasseRisque.RETARD);
        assertThat(mai.joursDeRetard()).isEqualTo(9);
        assertThat(mai.montantImpaye()).isEqualByComparingTo("853.79");
    }

    @Test
    @DisplayName("remboursement total : contrat soldé ; tout trop-perçu est refusé")
    void solde() {
        ContratPret c = contrat();
        BigDecimal total = c.echeances().stream().map(Echeance::montantDu).reduce(BigDecimal.ZERO, BigDecimal::add);
        assertThatThrownBy(() -> c.encaisser(total.add(new BigDecimal("0.01")))).isInstanceOf(RegleMetierException.class);
        c.encaisser(total);
        assertThat(c.situation(LocalDate.of(2030, 1, 1)).classe()).isEqualTo(ClasseRisque.SOLDE);
    }

    @Test
    void paiementInvalide() {
        assertThatThrownBy(() -> contrat().encaisser(BigDecimal.ZERO)).isInstanceOf(RegleMetierException.class);
        assertThatThrownBy(() -> contrat().encaisser(new BigDecimal("1.001"))).isInstanceOf(RegleMetierException.class);
    }

    @Test
    @DisplayName("seule une demande accordée ouvre un contrat")
    void ouvertureReservéeAuxAccords() {
        DemandeCredit d = Fixtures.demande("6000", "0", "10000", 12);
        d.enregistrerEvaluation(new PolitiqueOctroi().evaluer(d));
        assertThatThrownBy(() -> ContratPret.ouvrir(d, LocalDate.of(2027, 3, 1))).isInstanceOf(RegleMetierException.class);
        d.statuer(new Decision(true, "a", "ok", Fixtures.T0));
        ContratPret c = ContratPret.ouvrir(d, LocalDate.of(2027, 3, 1));
        assertThat(c.id()).isEqualTo(d.id());
        assertThat(c.echeances().get(0).dateEcheance()).isEqualTo(LocalDate.of(2027, 4, 1));
    }
}
