package com.mckevin.creditrisk.adapter.out.audit;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

interface EvenementMongoRepository extends MongoRepository<EvenementDocument, String> {
    List<EvenementDocument> findByDossierIdOrderByHorodatageAsc(String dossierId);
}
