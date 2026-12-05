package com.mckevin.creditrisk.application;

import com.mckevin.creditrisk.domain.model.DemandeCredit;
import com.mckevin.creditrisk.domain.model.DemandeIntrouvableException;
import com.mckevin.creditrisk.domain.model.Recommandation;
import com.mckevin.creditrisk.domain.model.StatutDemande;
import com.mckevin.creditrisk.domain.port.in.GererDemandesUseCase.DeposerCommande;
import com.mckevin.creditrisk.domain.port.in.GererDemandesUseCase.StatuerCommande;
import com.mckevin.creditrisk.domain.port.out.DemandeRepository;
import com.mckevin.creditrisk.domain.service.PolitiqueOctroi;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ServiceDemandesTest {

    /** Adaptateur en mémoire : teste l'application sans base ni Spring. */
    static class RepositoryEnMemoire implements DemandeRepository {
        final Map<UUID, DemandeCredit> stock = new LinkedHashMap<>();

        public DemandeCredit enregistrer(DemandeCredit d) { stock.put(d.id(), d); return d; }
        public Optional<DemandeCredit> trouver(UUID id) { return Optional.ofNullable(stock.get(id)); }
        public List<DemandeCredit> lister(StatutDemande s) {
            List<DemandeCredit> r = new ArrayList<>(stock.values().stream()
                    .filter(d -> s == null || d.statut() == s).toList());
            r.sort(Comparator.comparing(DemandeCredit::deposeeLe).reversed());
            return r;
        }
    }

    private final RepositoryEnMemoire repo = new RepositoryEnMemoire();
    private final ServiceDemandes service = new ServiceDemandes(repo, new PolitiqueOctroi(),
            () -> Instant.parse("2027-03-01T09:00:00Z"));

    private DeposerCommande commande(String revenus) {
        return new DeposerCommande("Awa Diallo", new BigDecimal(revenus), BigDecimal.ZERO,
                new BigDecimal("200000"), 240);
    }

    @Test
    void deposerEvalueEtEnregistre() {
        DemandeCredit d = service.deposer(commande("6000"));
        assertThat(d.statut()).isEqualTo(StatutDemande.EVALUEE);
        assertThat(d.evaluation().recommandation()).isEqualTo(Recommandation.ACCORD_FAVORABLE);
        assertThat(repo.stock).containsKey(d.id());
    }

    @Test
    void statuerPuisFiltrer() {
        DemandeCredit d = service.deposer(commande("6000"));
        service.deposer(commande("6000"));
        service.statuer(new StatuerCommande(d.id(), true, "analyste", "OK"));
        assertThat(service.lister(StatutDemande.ACCORDEE)).extracting(DemandeCredit::id).containsExactly(d.id());
        assertThat(service.lister(null)).hasSize(2);
    }

    @Test
    void demandeInconnue() {
        assertThatThrownBy(() -> service.consulter(UUID.randomUUID()))
                .isInstanceOf(DemandeIntrouvableException.class);
    }
}
