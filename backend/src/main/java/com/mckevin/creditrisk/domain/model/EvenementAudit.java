package com.mckevin.creditrisk.domain.model;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/** Trace immuable d'une action métier (qui, quoi, quand, sur quel dossier). */
public record EvenementAudit(UUID dossierId, String type, String acteur, Instant horodatage, Map<String, String> details) {
    public EvenementAudit {
        details = details == null ? Map.of() : Map.copyOf(details);
    }
}
