package com.pedroferrari.rhfolha;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CadastrosApiTest extends IntegracaoBase {

    @Test
    void departamentoComNomeRepetidoDa409() throws Exception {
        mvc.perform(post("/api/departamentos").header("Authorization", bearer(tokenDeRh()))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nome\":\"tecnologia\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void departamentoComFuncionariosNaoPodeSerExcluido() throws Exception {
        mvc.perform(delete("/api/departamentos/1").header("Authorization", bearer(tokenDeRh())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("O departamento tem funcionários e não pode ser excluído."));
    }

    @Test
    void departamentoSemFuncionariosPodeSerCriadoAtualizadoEExcluido() throws Exception {
        String token = tokenDeRh();
        String criado = mvc.perform(post("/api/departamentos").header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nome\":\"Jurídico\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(criado, "$.id");

        mvc.perform(put("/api/departamentos/" + id).header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nome\":\"Jurídico e Compliance\"}"))
                .andExpect(jsonPath("$.nome").value("Jurídico e Compliance"));
        mvc.perform(delete("/api/departamentos/" + id).header("Authorization", bearer(token)))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/departamentos/" + id).header("Authorization", bearer(token)))
                .andExpect(status().isNotFound());
    }

    @Test
    void cargoComSalarioInvalidoDa400() throws Exception {
        mvc.perform(post("/api/cargos").header("Authorization", bearer(tokenDeRh()))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nome\":\"Estagiário\",\"salarioBase\":-5}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.salarioBase").exists());
    }

    @Test
    void ausenciaCalculaOsDiasContandoPrimeiroEUltimo() throws Exception {
        mvc.perform(post("/api/ausencias").header("Authorization", bearer(tokenDeRh()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"funcionarioId\":1,\"tipo\":\"FERIAS\",\"dataInicio\":\"2026-07-01\",\"dataFim\":\"2026-07-30\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.dias").value(30))
                .andExpect(jsonPath("$.funcionario").value("Camila Torres"));
    }

    @Test
    void ausenciaComFimAntesDoInicioDa422() throws Exception {
        mvc.perform(post("/api/ausencias").header("Authorization", bearer(tokenDeRh()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"funcionarioId\":1,\"tipo\":\"FALTA\",\"dataInicio\":\"2026-07-10\",\"dataFim\":\"2026-07-09\"}"))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.title").value("Regra de negócio violada"));
    }

    @Test
    void tipoDeAusenciaDesconhecidoDa400() throws Exception {
        mvc.perform(post("/api/ausencias").header("Authorization", bearer(tokenDeRh()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"funcionarioId\":1,\"tipo\":\"LICENCA\",\"dataInicio\":\"2026-07-01\",\"dataFim\":\"2026-07-02\"}"))
                .andExpect(status().isBadRequest());
    }
}
