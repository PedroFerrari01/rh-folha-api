package com.pedroferrari.rhfolha;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AutenticacaoApiTest extends IntegracaoBase {

    @Test
    void loginComCredenciaisCertasDevolveToken() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"rh-teste\",\"senha\":\"senha-rh-teste\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.tipo").value("Bearer"))
                .andExpect(jsonPath("$.expiraEmSegundos").value(300));
    }

    @Test
    void senhaErradaDa401SemRevelarSeOUsuarioExiste() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"rh-teste\",\"senha\":\"errada\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Usuário ou senha inválidos."));
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"naoexiste\",\"senha\":\"errada\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Usuário ou senha inválidos."));
    }

    @Test
    void semTokenAApiRecusa() throws Exception {
        mvc.perform(get("/api/funcionarios")).andExpect(status().isUnauthorized());
    }

    @Test
    void tokenInventadoEhRecusado() throws Exception {
        mvc.perform(get("/api/funcionarios").header("Authorization", "Bearer abc.def.ghi"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void consultaLeMasNaoEscreve() throws Exception {
        String token = tokenDeConsulta();
        mvc.perform(get("/api/departamentos").header("Authorization", bearer(token)))
                .andExpect(status().isOk());
        mvc.perform(post("/api/departamentos").header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nome\":\"Jurídico\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void rhLeEEscreve() throws Exception {
        String token = tokenDeRh();
        mvc.perform(post("/api/departamentos").header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nome\":\"Jurídico\"}"))
                .andExpect(status().isCreated());
    }
}
