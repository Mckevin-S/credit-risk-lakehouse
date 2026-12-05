package com.mckevin.creditrisk.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

interface ContratJpaRepository extends JpaRepository<ContratEntity, UUID> { }
