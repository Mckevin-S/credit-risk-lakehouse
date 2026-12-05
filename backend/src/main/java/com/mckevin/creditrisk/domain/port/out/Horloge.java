package com.mckevin.creditrisk.domain.port.out;

import java.time.Instant;

@FunctionalInterface
public interface Horloge {
    Instant maintenant();
}
