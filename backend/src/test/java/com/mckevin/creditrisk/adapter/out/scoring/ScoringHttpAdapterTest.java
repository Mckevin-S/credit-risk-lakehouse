package com.mckevin.creditrisk.adapter.out.scoring;

import com.mckevin.creditrisk.domain.Fixtures;
import com.mckevin.creditrisk.domain.model.DemandeCredit;
import com.mckevin.creditrisk.domain.service.PolitiqueOctroi;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

/** Serveur HTTP du JDK en guise de scoring-api : pas de dépendance réseau dans les tests. */
class ScoringHttpAdapterTest {

    private HttpServer serveur;

    private DemandeCredit demande() {
        DemandeCredit d = Fixtures.demande("6000", "0", "200000", 240);
        d.enregistrerEvaluation(new PolitiqueOctroi().evaluer(d));
        return d;
    }

    private String demarrer(int statut, String corps, long attenteMs) throws IOException {
        serveur = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        serveur.createContext("/scores", ex -> {
            try {
                Thread.sleep(attenteMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            byte[] b = corps.getBytes(StandardCharsets.UTF_8);
            ex.getResponseHeaders().add("Content-Type", "application/json");
            ex.sendResponseHeaders(statut, b.length);
            ex.getResponseBody().write(b);
            ex.close();
        });
        serveur.start();
        return "http://localhost:" + serveur.getAddress().getPort();
    }

    @AfterEach
    void arreter() {
        if (serveur != null) {
            serveur.stop(0);
        }
    }

    @Test
    void scoreRecu() throws IOException {
        String url = demarrer(200, "{\"reference\":\"x\",\"probabilite_defaut\":0.0312,\"classe\":\"B\"}", 0);
        var score = new ScoringHttpAdapter(url, 2000).scorer(demande());
        assertThat(score).hasValueSatisfying(s -> {
            assertThat(s.classe()).isEqualTo("B");
            assertThat(s.probabiliteDefaut()).isEqualByComparingTo("0.0312");
        });
    }

    @Test
    void erreurServeurSansEffetBloquant() throws IOException {
        assertThat(new ScoringHttpAdapter(demarrer(500, "{}", 0), 2000).scorer(demande())).isEmpty();
    }

    @Test
    void lenteurSansEffetBloquant() throws IOException {
        assertThat(new ScoringHttpAdapter(demarrer(200, "{}", 1500), 300).scorer(demande())).isEmpty();
    }

    @Test
    void desactiveSansUrl() {
        assertThat(new ScoringHttpAdapter("", 2000).scorer(demande())).isEmpty();
    }
}
