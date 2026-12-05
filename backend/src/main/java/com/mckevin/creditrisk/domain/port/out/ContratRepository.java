package com.mckevin.creditrisk.domain.port.out;

import com.mckevin.creditrisk.domain.model.ContratPret;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ContratRepository {
    ContratPret enregistrer(ContratPret contrat);

    Optional<ContratPret> trouver(UUID id);

    List<ContratPret> tous();
}
