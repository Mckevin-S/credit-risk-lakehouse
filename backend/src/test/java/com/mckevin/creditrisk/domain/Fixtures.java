package com.mckevin.creditrisk.domain;

import com.mckevin.creditrisk.domain.model.DemandeCredit;
import com.mckevin.creditrisk.domain.model.Emprunteur;

import java.math.BigDecimal;
import java.time.Instant;

public final class Fixtures {
    public static final Instant T0 = Instant.parse("2027-03-01T09:00:00Z");

    private Fixtures() { }

    public static Emprunteur emprunteur(String revenus, String charges) {
        return new Emprunteur("Awa Diallo", new BigDecimal(revenus), new BigDecimal(charges));
    }

    public static DemandeCredit demande(String revenus, String charges, String montant, int duree) {
        return DemandeCredit.deposer(emprunteur(revenus, charges), new BigDecimal(montant), duree, T0);
    }
}
