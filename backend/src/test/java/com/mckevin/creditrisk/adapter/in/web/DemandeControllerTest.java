package com.mckevin.creditrisk.adapter.in.web;

import com.mckevin.creditrisk.domain.Fixtures;
import com.mckevin.creditrisk.domain.model.DemandeCredit;
import com.mckevin.creditrisk.domain.model.DemandeIntrouvableException;
import com.mckevin.creditrisk.domain.model.RegleMetierException;
import com.mckevin.creditrisk.domain.port.in.GererDemandesUseCase;
import com.mckevin.creditrisk.domain.service.PolitiqueOctroi;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DemandeController.class)
class DemandeControllerTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    GererDemandesUseCase useCase;

    @Test
    void deposerRenvoie201EtLEvaluation() throws Exception {
        DemandeCredit d = Fixtures.demande("6000", "0", "200000", 240);
        d.enregistrerEvaluation(new PolitiqueOctroi().evaluer(d));
        given(useCase.deposer(any())).willReturn(d);

        mvc.perform(post("/api/demandes").contentType(MediaType.APPLICATION_JSON).content("""
                        {"nom":"Awa Diallo","revenusMensuels":6000,"chargesMensuelles":0,"montant":200000,"dureeMois":240}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("EVALUEE"))
                .andExpect(jsonPath("$.mensualite").value(1190.99))
                .andExpect(jsonPath("$.recommandation").value("ACCORD_FAVORABLE"));
    }

    @Test
    void requeteInvalideRenvoie400() throws Exception {
        mvc.perform(post("/api/demandes").contentType(MediaType.APPLICATION_JSON).content("""
                        {"nom":"","revenusMensuels":0,"chargesMensuelles":0,"montant":500,"dureeMois":5}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").exists());
    }

    @Test
    void regleMetierRenvoie422() throws Exception {
        given(useCase.statuer(any())).willThrow(new RegleMetierException("Accord impossible"));
        mvc.perform(post("/api/demandes/{id}/decision", UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"accordee":true,"analyste":"a","motif":"m"}"""))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail").value("Accord impossible"));
    }

    @Test
    void demandeInconnueRenvoie404() throws Exception {
        UUID id = UUID.randomUUID();
        given(useCase.consulter(id)).willThrow(new DemandeIntrouvableException(id));
        mvc.perform(get("/api/demandes/{id}", id)).andExpect(status().isNotFound());
    }
}
