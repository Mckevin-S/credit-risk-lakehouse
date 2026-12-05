package com.mckevin.creditrisk.domain.model;

import java.util.UUID;

public class ContratIntrouvableException extends DemandeIntrouvableException {
    public ContratIntrouvableException(UUID id) {
        super(id);
    }
}
