package com.mckevin.creditrisk.adapter.out.persistence;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "contrat_pret")
class ContratEntity {
    @Id
    UUID id;

    @Version
    Long version;

    @Column(nullable = false, length = 120)
    String emprunteur;

    @Column(nullable = false, precision = 12, scale = 2)
    BigDecimal montant;

    @OneToMany(mappedBy = "contrat", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("id.numero ASC")
    List<EcheanceEntity> echeances = new ArrayList<>();

    protected ContratEntity() { }

    ContratEntity(UUID id) {
        this.id = id;
    }
}
