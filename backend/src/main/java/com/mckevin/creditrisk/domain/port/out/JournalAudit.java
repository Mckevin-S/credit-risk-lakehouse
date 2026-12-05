package com.mckevin.creditrisk.domain.port.out;

import com.mckevin.creditrisk.domain.model.EvenementAudit;

import java.util.List;
import java.util.UUID;

public interface JournalAudit {
    void consigner(EvenementAudit evenement);

    List<EvenementAudit> historique(UUID dossierId);
}
