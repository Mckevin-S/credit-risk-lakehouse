package com.mckevin.creditrisk.adapter.in.web;

import com.mckevin.creditrisk.adapter.in.web.DemandeDtos.DemandeReponse;
import com.mckevin.creditrisk.adapter.in.web.DemandeDtos.DeposerRequete;
import com.mckevin.creditrisk.adapter.in.web.DemandeDtos.StatuerRequete;
import com.mckevin.creditrisk.domain.model.StatutDemande;
import com.mckevin.creditrisk.domain.port.in.GererDemandesUseCase;
import com.mckevin.creditrisk.domain.port.in.GererDemandesUseCase.DeposerCommande;
import com.mckevin.creditrisk.domain.port.in.GererDemandesUseCase.StatuerCommande;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/demandes")
class DemandeController {

    private final GererDemandesUseCase useCase;

    DemandeController(GererDemandesUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    DemandeReponse deposer(@Valid @RequestBody DeposerRequete r) {
        return DemandeReponse.de(useCase.deposer(new DeposerCommande(r.nom(), r.revenusMensuels(),
                r.chargesMensuelles(), r.montant(), r.dureeMois())));
    }

    @PostMapping("/{id}/decision")
    DemandeReponse statuer(@PathVariable UUID id, @Valid @RequestBody StatuerRequete r) {
        return DemandeReponse.de(useCase.statuer(new StatuerCommande(id, r.accordee(), r.analyste(), r.motif())));
    }

    @GetMapping("/{id}")
    DemandeReponse consulter(@PathVariable UUID id) {
        return DemandeReponse.de(useCase.consulter(id));
    }

    @GetMapping
    List<DemandeReponse> lister(@RequestParam(required = false) StatutDemande statut) {
        return useCase.lister(statut).stream().map(DemandeReponse::de).toList();
    }
}
