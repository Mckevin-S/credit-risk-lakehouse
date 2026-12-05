package com.mckevin.creditrisk.adapter.out.scoring;

import com.mckevin.creditrisk.domain.model.DemandeCredit;
import com.mckevin.creditrisk.domain.model.ScoreRisque;
import com.mckevin.creditrisk.domain.port.out.ServiceScoring;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.util.Optional;

/** Appel du service scoring-api ; en cas d'indisponibilité, la demande est déposée sans score. */
@Component
class ScoringHttpAdapter implements ServiceScoring {

    private static final Logger LOG = LoggerFactory.getLogger(ScoringHttpAdapter.class);

    record Requete(String reference, BigDecimal revenus_mensuels, BigDecimal charges_mensuelles, BigDecimal montant,
                   int duree_mois, BigDecimal mensualite) { }

    record Reponse(String reference, BigDecimal probabilite_defaut, String classe) { }

    private final RestClient client;
    private final boolean actif;

    ScoringHttpAdapter(@Value("${app.scoring.url:}") String url,
                       @Value("${app.scoring.delai-ms:2000}") int delaiMs) {
        this.actif = url != null && !url.isBlank();
        SimpleClientHttpRequestFactory f = new SimpleClientHttpRequestFactory();
        f.setConnectTimeout(delaiMs);
        f.setReadTimeout(delaiMs);
        this.client = RestClient.builder().baseUrl(actif ? url : "http://localhost").requestFactory(f).build();
    }

    @Override
    public Optional<ScoreRisque> scorer(DemandeCredit d) {
        if (!actif || d.evaluation() == null) {
            return Optional.empty();
        }
        try {
            Reponse r = client.post().uri("/scores")
                    .body(new Requete(d.id().toString(), d.emprunteur().revenusMensuels(),
                            d.emprunteur().chargesMensuelles(), d.montant(), d.dureeMois(), d.evaluation().mensualite()))
                    .retrieve().body(Reponse.class);
            return r == null ? Optional.empty() : Optional.of(new ScoreRisque(r.probabilite_defaut(), r.classe()));
        } catch (RestClientException e) {
            LOG.warn("Service de scoring indisponible, dépôt sans score : {}", e.getMessage());
            return Optional.empty();
        }
    }
}
