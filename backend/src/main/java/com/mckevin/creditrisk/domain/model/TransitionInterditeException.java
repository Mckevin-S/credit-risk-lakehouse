package com.mckevin.creditrisk.domain.model;

public class TransitionInterditeException extends RegleMetierException {
    public TransitionInterditeException(StatutDemande depuis, StatutDemande vers) {
        super("Transition interdite : " + depuis + " → " + vers);
    }
}
