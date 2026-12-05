package com.mckevin.creditrisk.domain.model;

import java.time.Instant;
import java.util.Objects;

/** Décision humaine de l'analyste, toujours motivée. */
public record Decision(boolean accordee, String analyste, String motif, Instant prisLe) {
    public Decision {
        if (analyste == null || analyste.isBlank()) {
            throw new RegleMetierException("L'analyste est obligatoire");
        }
        if (motif == null || motif.isBlank()) {
            throw new RegleMetierException("Une décision doit être motivée");
        }
        Objects.requireNonNull(prisLe, "prisLe");
    }
}
