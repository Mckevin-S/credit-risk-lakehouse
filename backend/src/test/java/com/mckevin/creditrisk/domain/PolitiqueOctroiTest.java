package com.mckevin.creditrisk.domain;

import com.mckevin.creditrisk.domain.model.Evaluation;
import com.mckevin.creditrisk.domain.model.Recommandation;
import com.mckevin.creditrisk.domain.service.PolitiqueOctroi;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static com.mckevin.creditrisk.domain.Fixtures.demande;
import static org.assertj.core.api.Assertions.assertThat;

class PolitiqueOctroiTest {

    private final PolitiqueOctroi politique = new PolitiqueOctroi();

    @Test
    @DisplayName("mensualité à annuités constantes : 200 000 € sur 240 mois à 3,80 % = 1 190,99 €")
    void mensualiteReference() {
        Evaluation e = politique.evaluer(demande("6000", "0", "200000", 240));
        assertThat(e.tauxAnnuelPourcent()).isEqualByComparingTo("3.80");
        assertThat(e.mensualite()).isEqualByComparingTo("1190.99");
    }

    @ParameterizedTest(name = "{0} mois → {1} %")
    @CsvSource({"12, 4.50", "84, 4.50", "85, 4.00", "180, 4.00", "181, 3.80", "300, 3.80"})
    @DisplayName("barème de taux aux bornes de durée")
    void baremeAuxBornes(int duree, String taux) {
        assertThat(politique.evaluer(demande("5000", "0", "10000", duree)).tauxAnnuelPourcent())
                .isEqualByComparingTo(taux);
    }

    @Test
    @DisplayName("endettement = (charges + mensualité) / revenus")
    void tauxEndettement() {
        Evaluation e = politique.evaluer(demande("4000", "200", "200000", 240));
        // (200 + 1190,99) / 4000 = 34,77 %
        assertThat(e.tauxEndettementPourcent()).isEqualByComparingTo("34.77");
        assertThat(e.recommandation()).isEqualTo(Recommandation.ETUDE_APPROFONDIE);
    }

    @Test
    @DisplayName("au-delà de 35 % : refus automatique")
    void refusAuDelaDuPlafond() {
        assertThat(politique.evaluer(demande("3000", "300", "200000", 240)).recommandation())
                .isEqualTo(Recommandation.REFUS_AUTOMATIQUE);
    }

    @Test
    @DisplayName("sous 33 % : avis favorable")
    void favorableSousLeSeuil() {
        Evaluation e = politique.evaluer(demande("5000", "0", "100000", 240));
        assertThat(e.tauxEndettementPourcent()).isLessThan(new BigDecimal("33"));
        assertThat(e.recommandation()).isEqualTo(Recommandation.ACCORD_FAVORABLE);
    }
}
