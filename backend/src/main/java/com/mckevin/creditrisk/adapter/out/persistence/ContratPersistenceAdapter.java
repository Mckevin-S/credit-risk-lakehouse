package com.mckevin.creditrisk.adapter.out.persistence;

import com.mckevin.creditrisk.domain.model.ContratPret;
import com.mckevin.creditrisk.domain.model.Echeance;
import com.mckevin.creditrisk.domain.port.out.ContratRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Component
@Transactional
class ContratPersistenceAdapter implements ContratRepository {

    private final ContratJpaRepository jpa;

    ContratPersistenceAdapter(ContratJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public ContratPret enregistrer(ContratPret c) {
        ContratEntity e = jpa.findById(c.id()).orElseGet(() -> new ContratEntity(c.id()));
        e.emprunteur = c.emprunteur();
        e.montant = c.montant();
        Map<Integer, EcheanceEntity> existantes = new HashMap<>();
        e.echeances.forEach(x -> existantes.put(x.id.numero, x));
        for (Echeance ech : c.echeances()) {
            EcheanceEntity x = existantes.get(ech.numero());
            if (x == null) {
                x = new EcheanceEntity();
                x.id = new EcheanceEntity.Cle(c.id(), ech.numero());
                x.contrat = e;
                e.echeances.add(x);
            }
            x.dateEcheance = ech.dateEcheance();
            x.montantDu = ech.montantDu();
            x.interets = ech.interets();
            x.capital = ech.capital();
            x.capitalRestantDu = ech.capitalRestantDu();
            x.montantPaye = ech.montantPaye();
        }
        return versDomaine(jpa.save(e));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ContratPret> trouver(UUID id) {
        return jpa.findById(id).map(ContratPersistenceAdapter::versDomaine);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContratPret> tous() {
        return jpa.findAll().stream().map(ContratPersistenceAdapter::versDomaine).toList();
    }

    private static ContratPret versDomaine(ContratEntity e) {
        List<Echeance> echeances = e.echeances.stream()
                .sorted((a, b) -> Integer.compare(a.id.numero, b.id.numero))
                .map(x -> new Echeance(x.id.numero, x.dateEcheance, x.montantDu, x.interets, x.capital,
                        x.capitalRestantDu, x.montantPaye))
                .toList();
        return new ContratPret(e.id, e.emprunteur, e.montant, echeances);
    }
}
