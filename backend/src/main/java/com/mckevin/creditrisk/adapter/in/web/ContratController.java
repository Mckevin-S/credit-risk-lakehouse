package com.mckevin.creditrisk.adapter.in.web;

import com.mckevin.creditrisk.domain.model.ClasseRisque;
import com.mckevin.creditrisk.domain.model.Echeance;
import com.mckevin.creditrisk.domain.model.EvenementAudit;
import com.mckevin.creditrisk.domain.model.Situation;
import com.mckevin.creditrisk.domain.port.in.SuivreContratsUseCase;
import com.mckevin.creditrisk.domain.port.in.SuivreContratsUseCase.ContratEtSituation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
class ContratController {

    record PaiementRequete(@NotNull @DecimalMin("0.01") BigDecimal montant, @NotBlank String acteur) { }

    record EcheanceReponse(int numero, LocalDate dateEcheance, BigDecimal montantDu, BigDecimal interets,
                           BigDecimal capital, BigDecimal capitalRestantDu, BigDecimal montantPaye) {
        static EcheanceReponse de(Echeance e) {
            return new EcheanceReponse(e.numero(), e.dateEcheance(), e.montantDu(), e.interets(), e.capital(),
                    e.capitalRestantDu(), e.montantPaye());
        }
    }

    record ContratReponse(UUID id, String emprunteur, BigDecimal montant, Situation situation,
                          List<EcheanceReponse> echeances) {
        static ContratReponse de(ContratEtSituation cs, boolean avecEcheances) {
            return new ContratReponse(cs.contrat().id(), cs.contrat().emprunteur(), cs.contrat().montant(),
                    cs.situation(), avecEcheances ? cs.contrat().echeances().stream().map(EcheanceReponse::de).toList()
                    : List.of());
        }
    }

    private final SuivreContratsUseCase useCase;

    ContratController(SuivreContratsUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping("/contrats/{id}")
    ContratReponse consulter(@PathVariable UUID id,
                             @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate arrete) {
        return ContratReponse.de(useCase.consulter(id, arrete), true);
    }

    @PostMapping("/contrats/{id}/paiements")
    ContratReponse encaisser(@PathVariable UUID id, @Valid @RequestBody PaiementRequete r) {
        return ContratReponse.de(useCase.encaisser(id, r.montant(), r.acteur()), true);
    }

    @GetMapping("/contrats")
    List<ContratReponse> portefeuille(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate arrete,
            @RequestParam(required = false) ClasseRisque classe) {
        return useCase.portefeuille(arrete, classe).stream().map(cs -> ContratReponse.de(cs, false)).toList();
    }

    @GetMapping("/audit/{dossierId}")
    List<EvenementAudit> historique(@PathVariable UUID dossierId) {
        return useCase.historique(dossierId);
    }
}
