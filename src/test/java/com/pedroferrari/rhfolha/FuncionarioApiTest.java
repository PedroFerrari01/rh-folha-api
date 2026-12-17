package com.pedroferrari.rhfolha;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class FuncionarioApiTest extends IntegracaoBase {

    private static String corpo(String nome, String cpf, String extra) {
        // cargo 1 = Desenvolvedor Jr (3200,00) e departamento 1 = Tecnologia, vindos da migração V2
        return """
                {"nome":"%s","cpf":"%s","dataAdmissao":"2025-01-10","cargoId":1,"departamentoId":1%s}
                """.formatted(nome, cpf, extra);
    }

    @Test
    void criaFuncionarioEUsaOSalarioBaseDoCargoQuandoNaoInformado() throws Exception {
        mvc.perform(post("/api/funcionarios").header("Authorization", bearer(tokenDeRh()))
                        .contentType(MediaType.APPLICATION_JSON).content(corpo("Teste Um", "900.200.001-01", "")))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.salario").value(3200.00))
                .andExpect(jsonPath("$.cargo").value("Desenvolvedor Jr"))
                .andExpect(jsonPath("$.departamento").value("Tecnologia"))
                .andExpect(jsonPath("$.ativo").value(true));
    }

    @Test
    void salarioInformadoPrevaleceSobreODoCargo() throws Exception {
        mvc.perform(post("/api/funcionarios").header("Authorization", bearer(tokenDeRh()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("Teste Dois", "900.200.002-02", ",\"salario\":4100.50")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.salario").value(4100.50));
    }

    @Test
    void dadosInvalidosVoltamComOCampoQueFalhou() throws Exception {
        mvc.perform(post("/api/funcionarios").header("Authorization", bearer(tokenDeRh()))
                        .contentType(MediaType.APPLICATION_JSON).content(corpo("", "123", "")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Dados inválidos"))
                .andExpect(jsonPath("$.campos.nome").exists())
                .andExpect(jsonPath("$.campos.cpf").value("deve estar no formato 000.000.000-00"));
    }

    @Test
    void cpfRepetidoDa409() throws Exception {
        String token = tokenDeRh();
        mvc.perform(post("/api/funcionarios").header("Authorization", bearer(token))
                .contentType(MediaType.APPLICATION_JSON).content(corpo("Teste Tres", "900.200.003-03", "")));
        mvc.perform(post("/api/funcionarios").header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON).content(corpo("Outro Nome", "900.200.003-03", "")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Já existe um funcionário com esse CPF."));
    }

    @Test
    void cargoInexistenteDa404() throws Exception {
        mvc.perform(post("/api/funcionarios").header("Authorization", bearer(tokenDeRh()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"X\",\"cpf\":\"900.200.004-04\",\"dataAdmissao\":\"2025-01-10\",\"cargoId\":999,\"departamentoId\":1}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void desativarNaoApagaEOFiltroEscondeOInativo() throws Exception {
        String token = tokenDeRh();
        String criado = mvc.perform(post("/api/funcionarios").header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON).content(corpo("Teste Cinco", "900.200.005-05", "")))
                .andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(criado, "$.id");

        mvc.perform(patch("/api/funcionarios/" + id + "/desativar").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativo").value(false));

        mvc.perform(get("/api/funcionarios/" + id).header("Authorization", bearer(token)))
                .andExpect(status().isOk());

        mvc.perform(get("/api/funcionarios?somenteAtivos=true&tamanho=100").header("Authorization", bearer(token)))
                .andExpect(jsonPath("$.content[?(@.id==%d)]".formatted(id)).isEmpty());
        mvc.perform(get("/api/funcionarios?somenteAtivos=false&tamanho=100").header("Authorization", bearer(token)))
                .andExpect(jsonPath("$.content[?(@.id==%d)]".formatted(id)).isNotEmpty());
    }

    @Test
    void listagemEhPaginadaEFiltraPorDepartamento() throws Exception {
        // a migração V2 tem 3 funcionários em Tecnologia (1 inativo) e 1 em cada um dos outros
        mvc.perform(get("/api/funcionarios?departamentoId=1&tamanho=2").header("Authorization", bearer(tokenDeRh())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.page.totalElements").value(3))
                .andExpect(jsonPath("$.page.totalPages").value(2));
    }
}
