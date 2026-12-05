package com.mckevin.creditrisk.adapter.out.audit;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Map;

@Document("journal_audit")
class EvenementDocument {
    @Id
    String id;
    @Indexed
    String dossierId;
    String type;
    String acteur;
    Instant horodatage;
    Map<String, String> details;
}
