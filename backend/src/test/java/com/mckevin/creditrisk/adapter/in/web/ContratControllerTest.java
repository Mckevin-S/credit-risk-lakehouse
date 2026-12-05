package com.mckevin.creditrisk.adapter.in.web;

import com.mckevin.creditrisk.domain.model.ClasseRisque;
import com.mckevin.creditrisk.domain.model.ContratPret;
import com.mckevin.creditrisk.domain.model.Echeancier;
import com.mckevin.creditrisk.domain.port.in.SuivreContratsUseCase;
import com.mckevin.creditrisk.domain.port.in.SuivreContratsUseCase.ContratEtSituation;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ContratController.class)
class ContratControllerTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    SuivreContratsUseCase useCase;

    private ContratEtSituation exemple(LocalDate arrete) {
        ContratPret c = new ContratPret(UUID.randomUUID(), "Awa", new BigDecimal("10000"),
                Echeancier.generer(new BigDecimal("10000"), new BigDecimal("4.50"), 12, LocalDate.of(2027, 4, 1)));
        return new ContratEtSituation(c, c.situation(arrete));
    }

    @Test
    void consulterAvecDateArrete() throws Exception {
        LocalDate arrete = LocalDate.of(2027, 6, 30);
        given(useCase.consulter(any(), eq(arrete))).willReturn(exemple(arrete));
        mvc.perform(get("/api/contrats/{id}", UUID.randomUUID()).param("arrete", "2027-06-30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.situation.classe").value("DEFAUT"))
                .andExpect(jsonPath("$.echeances.length()").value(12));
    }

    @Test
    void portefeuilleFiltre() throws Exception {
        given(useCase.portefeuille(any(), eq(ClasseRisque.DEFAUT))).willReturn(List.of(exemple(LocalDate.of(2027, 7, 1))));
        mvc.perform(get("/api/contrats").param("classe", "DEFAUT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].echeances.length()").value(0));
    }

    @Test
    void paiementInvalideRenvoie400() throws Exception {
        mvc.perform(post("/api/contrats/{id}/paiements", UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"montant\":0,\"acteur\":\"\"}"))
                .andExpect(status().isBadRequest());
    }
}
