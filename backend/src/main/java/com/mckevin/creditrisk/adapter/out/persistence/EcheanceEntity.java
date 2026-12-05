package com.mckevin.creditrisk.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "echeance")
class EcheanceEntity {

    @Embeddable
    static class Cle implements Serializable {
        @Column(name = "contrat_id")
        UUID contratId;
        @Column(name = "numero")
        int numero;

        protected Cle() { }

        Cle(UUID contratId, int numero) {
            this.contratId = contratId;
            this.numero = numero;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Cle c && c.numero == numero && Objects.equals(c.contratId, contratId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(contratId, numero);
        }
    }

    @EmbeddedId
    Cle id;

    @MapsId("contratId")
    @ManyToOne
    @JoinColumn(name = "contrat_id")
    ContratEntity contrat;

    @Column(name = "date_echeance", nullable = false)
    LocalDate dateEcheance;
    @Column(name = "montant_du", nullable = false, precision = 12, scale = 2)
    BigDecimal montantDu;
    @Column(nullable = false, precision = 12, scale = 2)
    BigDecimal interets;
    @Column(nullable = false, precision = 12, scale = 2)
    BigDecimal capital;
    @Column(name = "capital_restant_du", nullable = false, precision = 12, scale = 2)
    BigDecimal capitalRestantDu;
    @Column(name = "montant_paye", nullable = false, precision = 12, scale = 2)
    BigDecimal montantPaye;

    protected EcheanceEntity() { }
}
