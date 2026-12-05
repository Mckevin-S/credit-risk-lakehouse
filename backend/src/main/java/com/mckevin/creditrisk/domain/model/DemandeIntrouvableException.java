package com.mckevin.creditrisk.domain.model;

import java.util.UUID;

public class DemandeIntrouvableException extends RuntimeException {
    public DemandeIntrouvableException(UUID id) {
        super("Demande introuvable : " + id);
    }
}
