package com.mckevin.creditrisk.adapter.out.persistence;

import com.mckevin.creditrisk.domain.model.DemandeCredit;
import com.mckevin.creditrisk.domain.model.StatutDemande;
import com.mckevin.creditrisk.domain.port.out.DemandeRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@Transactional
class DemandePersistenceAdapter implements DemandeRepository {

    private final DemandeJpaRepository jpa;

    DemandePersistenceAdapter(DemandeJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public DemandeCredit enregistrer(DemandeCredit demande) {
        DemandeEntity entity = jpa.findById(demande.id()).orElseGet(DemandeEntity::new);
        DemandeMapper.copierVers(demande, entity);
        return DemandeMapper.versDomaine(jpa.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DemandeCredit> trouver(UUID id) {
        return jpa.findById(id).map(DemandeMapper::versDomaine);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DemandeCredit> lister(StatutDemande statut) {
        List<DemandeEntity> entites = statut == null
                ? jpa.findAllByOrderByDeposeeLeDesc()
                : jpa.findByStatutOrderByDeposeeLeDesc(statut.name());
        return entites.stream().map(DemandeMapper::versDomaine).toList();
    }
}
