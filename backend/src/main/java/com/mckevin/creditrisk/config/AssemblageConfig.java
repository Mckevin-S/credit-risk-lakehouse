package com.mckevin.creditrisk.config;

import com.mckevin.creditrisk.application.ServiceDemandes;
import com.mckevin.creditrisk.domain.port.in.GererDemandesUseCase;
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
    GererDemandesUseCase gererDemandesUseCase(DemandeRepository repository, PolitiqueOctroi politique, Horloge horloge) {
        return new ServiceDemandes(repository, politique, horloge);
    }
}
