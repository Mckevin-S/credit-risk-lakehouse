package com.mckevin.creditrisk.domain.model;

import java.math.BigDecimal;

/** Probabilité de défaut estimée par le service de scoring, et sa classe (A à E). */
public record ScoreRisque(BigDecimal probabiliteDefaut, String classe) { }
