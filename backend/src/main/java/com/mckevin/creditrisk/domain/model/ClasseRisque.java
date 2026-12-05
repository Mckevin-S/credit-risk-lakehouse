package com.mckevin.creditrisk.domain.model;

/** Classement du contrat selon l'ancienneté de l'impayé (défaut à 90 jours, définition prudentielle). */
public enum ClasseRisque { SAIN, RETARD, DEFAUT, SOLDE }
