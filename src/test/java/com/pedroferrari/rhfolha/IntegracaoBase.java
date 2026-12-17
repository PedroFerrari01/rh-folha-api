package com.pedroferrari.rhfolha;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeAll;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.mysql.MySQLContainer;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/**
 * Base dos testes de integração: MySQL 8.4 real num container (um só para todas as classes)
 * e a aplicação inteira no ar, com as migrações do Flyway. Cada teste roda numa transação
 * que é desfeita no fim, então um não enxerga os dados do outro.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
abstract class IntegracaoBase {

    @ServiceConnection
    static final MySQLContainer MYSQL = new MySQLContainer("mysql:8.4");

    @BeforeAll
    static void subirBanco() {
        if (!MYSQL.isRunning()) {
            MYSQL.start();
        }
    }

    @Autowired
    protected MockMvc mvc;

    protected String tokenDeRh() throws Exception {
        return login("rh-teste", "senha-rh-teste");
    }

    protected String tokenDeConsulta() throws Exception {
        return login("consulta-teste", "senha-consulta-teste");
    }

    private String login(String usuario, String senha) throws Exception {
        String corpo = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"%s\",\"senha\":\"%s\"}".formatted(usuario, senha)))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(corpo, "$.token");
    }

    protected static String bearer(String token) {
        return "Bearer " + token;
    }
}
