package com.mckevin.creditrisk.domain;

import com.mckevin.creditrisk.domain.model.Decision;
import com.mckevin.creditrisk.domain.model.DemandeCredit;
import com.mckevin.creditrisk.domain.model.RegleMetierException;
import com.mckevin.creditrisk.domain.model.StatutDemande;
import com.mckevin.creditrisk.domain.model.TransitionInterditeException;
import com.mckevin.creditrisk.domain.service.PolitiqueOctroi;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static com.mckevin.creditrisk.domain.Fixtures.T0;
import static com.mckevin.creditrisk.domain.Fixtures.demande;
import static com.mckevin.creditrisk.domain.Fixtures.emprunteur;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DemandeCreditTest {

    private final PolitiqueOctroi politique = new PolitiqueOctroi();

    private DemandeCredit evaluee(String revenus, String charges) {
        DemandeCredit d = demande(revenus, charges, "200000", 240);
        d.enregistrerEvaluation(politique.evaluer(d));
        return d;
    }

    @ParameterizedTest(name = "montant {0}, durée {1} : refusé")
    @CsvSource({"999.99, 120", "500000.01, 120", "10000, 11", "10000, 301"})
    @DisplayName("les bornes produit sont contrôlées au dépôt")
    void bornesProduit(String montant, int duree) {
        assertThatThrownBy(() -> DemandeCredit.deposer(emprunteur("3000", "0"), new BigDecimal(montant), duree, T0))
                .isInstanceOf(RegleMetierException.class);
    }

    @Test
    @DisplayName("bornes exactes acceptées")
    void bornesExactes() {
        assertThat(DemandeCredit.deposer(emprunteur("3000", "0"), new BigDecimal("1000"), 12, T0).statut())
                .isEqualTo(StatutDemande.DEPOSEE);
        assertThat(DemandeCredit.deposer(emprunteur("3000", "0"), new BigDecimal("500000"), 300, T0).statut())
                .isEqualTo(StatutDemande.DEPOSEE);
    }

    @Test
    @DisplayName("revenus nuls ou charges négatives refusés")
    void emprunteurInvalide() {
        assertThatThrownBy(() -> emprunteur("0", "0")).isInstanceOf(RegleMetierException.class);
        assertThatThrownBy(() -> emprunteur("2000", "-1")).isInstanceOf(RegleMetierException.class);
    }

    @Test
    @DisplayName("cycle nominal : déposée → évaluée → accordée")
    void cycleNominal() {
        DemandeCredit d = evaluee("6000", "0");
        d.statuer(new Decision(true, "analyste.risque", "Dossier solide", T0));
        assertThat(d.statut()).isEqualTo(StatutDemande.ACCORDEE);
        assertThat(d.decision().motif()).isEqualTo("Dossier solide");
    }

    @Test
    @DisplayName("on ne peut pas statuer sur une demande non évaluée")
    void statuerSansEvaluation() {
        DemandeCredit d = demande("6000", "0", "200000", 240);
        assertThatThrownBy(() -> d.statuer(new Decision(true, "a", "m", T0)))
                .isInstanceOf(TransitionInterditeException.class);
    }

    @Test
    @DisplayName("on ne peut pas statuer deux fois")
    void statuerDeuxFois() {
        DemandeCredit d = evaluee("6000", "0");
        d.statuer(new Decision(false, "a", "Projet non finançable", T0));
        assertThatThrownBy(() -> d.statuer(new Decision(true, "a", "Revirement", T0)))
                .isInstanceOf(TransitionInterditeException.class);
    }

    @Test
    @DisplayName("accord impossible au-delà du plafond d'endettement, refus possible")
    void plafondNonContournable() {
        DemandeCredit d = evaluee("3000", "300");
        assertThatThrownBy(() -> d.statuer(new Decision(true, "a", "Client VIP", T0)))
                .isInstanceOf(RegleMetierException.class)
                .hasMessageContaining("35 %");
        d.statuer(new Decision(false, "a", "Endettement excessif", T0));
        assertThat(d.statut()).isEqualTo(StatutDemande.REFUSEE);
    }

    @Test
    @DisplayName("une décision doit être motivée")
    void decisionMotivee() {
        assertThatThrownBy(() -> new Decision(true, "a", " ", T0)).isInstanceOf(RegleMetierException.class);
    }
}
