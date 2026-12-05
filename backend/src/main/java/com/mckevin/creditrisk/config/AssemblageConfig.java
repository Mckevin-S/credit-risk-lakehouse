package com.mckevin.creditrisk.config;

import com.mckevin.creditrisk.application.ServiceContrats;
import com.mckevin.creditrisk.application.ServiceDemandes;
import com.mckevin.creditrisk.domain.port.in.GererDemandesUseCase;
import com.mckevin.creditrisk.domain.port.in.SuivreContratsUseCase;
import com.mckevin.creditrisk.domain.port.out.ContratRepository;
import com.mckevin.creditrisk.domain.port.out.JournalAudit;
import com.mckevin.creditrisk.domain.port.out.ServiceScoring;
import com.mckevin.creditrisk.domain.port.out.DemandeRepository;
import com.mckevin.creditrisk.domain.port.out.Horloge;
import com.mckevin.creditrisk.domain.service.PolitiqueOctroi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import java.time.Instant;

@Configuration
@EnableTransactionManagement
public class AssemblageConfig {

    @Bean
    Horloge horloge() {
        return Instant::now;
    }

    @Bean
    PolitiqueOctroi politiqueOctroi() {
        return new PolitiqueOctroi();
    }

    @Bean
    GererDemandesUseCase gererDemandesUseCase(DemandeRepository repository, PolitiqueOctroi politique, Horloge horloge,
                                              ContratRepository contrats, JournalAudit journal,
                                              ServiceScoring scoring) {
        return new ServiceDemandes(repository, politique, horloge, contrats, journal, scoring);
    }

    @Bean
    SuivreContratsUseCase suivreContratsUseCase(ContratRepository contrats, JournalAudit journal, Horloge horloge) {
        return new ServiceContrats(contrats, journal, horloge);
    }
}
