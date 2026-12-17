package com.pedroferrari.rhfolha;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** A migração V2 traz 5 funcionários ativos (3200, 5500, 3800, 4200 e 2600) e 1 inativo. */
class FolhaApiTest extends IntegracaoBase {

    private static String pedido(String mes, String va) {
        return "{\"mes\":\"%s\"%s}".formatted(mes, va == null ? "" : ",\"valeAlimentacao\":" + va);
    }

    @Test
    void geraAFolhaDeTodosOsAtivosComOsDescontosCalculados() throws Exception {
        mvc.perform(post("/api/folhas").header("Authorization", bearer(tokenDeRh()))
                        .contentType(MediaType.APPLICATION_JSON).content(pedido("2026-12", "600.00")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.geradas").value(5))
                .andExpect(jsonPath("$.jaExistentes").value(0))
                // Camila (3200): INSS 282,82; IRRF 56,14; VT 192,00; líquido = 3200 - 282,82 - 56,14 - 192 + 600
                .andExpect(jsonPath("$.holerites[?(@.funcionario=='Camila Torres')].descontoInss").value(282.82))
                .andExpect(jsonPath("$.holerites[?(@.funcionario=='Camila Torres')].descontoIrrf").value(56.14))
                .andExpect(jsonPath("$.holerites[?(@.funcionario=='Camila Torres')].descontoVt").value(192.00))
                .andExpect(jsonPath("$.holerites[?(@.funcionario=='Camila Torres')].salarioLiquido").value(3269.04));
    }

    @Test
    void naoGeraDuasVezesAFolhaDoMesmoFuncionarioNoMesmoMes() throws Exception {
        String token = tokenDeRh();
        mvc.perform(post("/api/folhas").header("Authorization", bearer(token))
                .contentType(MediaType.APPLICATION_JSON).content(pedido("2026-11", null)));
        mvc.perform(post("/api/folhas").header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON).content(pedido("2026-11", null)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.geradas").value(0))
                .andExpect(jsonPath("$.jaExistentes").value(5));
    }

    @Test
    void valeAlimentacaoOpcionalComecaEmZero() throws Exception {
        mvc.perform(post("/api/folhas").header("Authorization", bearer(tokenDeRh()))
                        .contentType(MediaType.APPLICATION_JSON).content(pedido("2026-10", null)))
                .andExpect(jsonPath("$.holerites[?(@.funcionario=='Camila Torres')].beneficioVa").value(0.00))
                .andExpect(jsonPath("$.holerites[?(@.funcionario=='Camila Torres')].salarioLiquido").value(2669.04));
    }

    @Test
    void quemFoiAdmitidoDepoisDoMesNaoEntraNaFolha() throws Exception {
        // todos os ativos foram admitidos depois de jan/2020
        mvc.perform(post("/api/folhas").header("Authorization", bearer(tokenDeRh()))
                        .contentType(MediaType.APPLICATION_JSON).content(pedido("2020-01", null)))
                .andExpect(jsonPath("$.geradas").value(0))
                .andExpect(jsonPath("$.admitidosDepoisDoMes").value(5));
    }

    @Test
    void mesForaDoFormatoDa400() throws Exception {
        mvc.perform(post("/api/folhas").header("Authorization", bearer(tokenDeRh()))
                        .contentType(MediaType.APPLICATION_JSON).content(pedido("12/2026", null)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.mes").value("deve estar no formato AAAA-MM"));
    }

    @Test
    void holeriteDetalhadoEListagemDoMes() throws Exception {
        String token = tokenDeRh();
        mvc.perform(post("/api/folhas").header("Authorization", bearer(token))
                .contentType(MediaType.APPLICATION_JSON).content(pedido("2026-09", "600")));
        mvc.perform(get("/api/folhas?mes=2026-09").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5));
        mvc.perform(get("/api/folhas/999999").header("Authorization", bearer(token)))
                .andExpect(status().isNotFound());
    }

    @Test
    void relatoriosPorDepartamento() throws Exception {
        String token = tokenDeRh();
        mvc.perform(post("/api/folhas").header("Authorization", bearer(token))
                .contentType(MediaType.APPLICATION_JSON).content(pedido("2026-08", null)));

        mvc.perform(get("/api/relatorios/funcionarios-por-departamento").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].departamento").value("Tecnologia"))
                .andExpect(jsonPath("$[0].ativos").value(2));

        mvc.perform(get("/api/relatorios/custo-por-departamento?mes=2026-08").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[?(@.departamento=='Recursos Humanos')].totalLiquido").isNotEmpty());

        // mês sem folha: todos os departamentos aparecem com total zero
        mvc.perform(get("/api/relatorios/custo-por-departamento?mes=2019-01").header("Authorization", bearer(token)))
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[0].totalLiquido").value(0));
    }
}
