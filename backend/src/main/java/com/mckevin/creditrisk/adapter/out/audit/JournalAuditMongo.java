package com.mckevin.creditrisk.adapter.out.audit;

import com.mckevin.creditrisk.domain.model.EvenementAudit;
import com.mckevin.creditrisk.domain.port.out.JournalAudit;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

/** Journal d'audit en append-only dans MongoDB (aucune mise à jour ni suppression exposée). */
@Component
class JournalAuditMongo implements JournalAudit {

    private final EvenementMongoRepository mongo;

    JournalAuditMongo(EvenementMongoRepository mongo) {
        this.mongo = mongo;
    }

    @Override
    public void consigner(EvenementAudit e) {
        EvenementDocument d = new EvenementDocument();
        d.dossierId = e.dossierId().toString();
        d.type = e.type();
        d.acteur = e.acteur();
        d.horodatage = e.horodatage();
        d.details = e.details();
        mongo.insert(d);
    }

    @Override
    public List<EvenementAudit> historique(UUID dossierId) {
        return mongo.findByDossierIdOrderByHorodatageAsc(dossierId.toString()).stream()
                .map(d -> new EvenementAudit(UUID.fromString(d.dossierId), d.type, d.acteur, d.horodatage, d.details))
                .toList();
    }
}
