package com.mckevin.creditrisk.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

interface DemandeJpaRepository extends JpaRepository<DemandeEntity, UUID> {
    List<DemandeEntity> findByStatutOrderByDeposeeLeDesc(String statut);

    List<DemandeEntity> findAllByOrderByDeposeeLeDesc();
}
