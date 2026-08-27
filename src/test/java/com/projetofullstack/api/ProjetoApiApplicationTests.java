package com.projetofullstack.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.projetofullstack.api.dto.request.LoginRequest;
import com.projetofullstack.api.dto.request.RegistroUsuarioRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes de fumaça (smoke tests): garantem que o contexto Spring sobe
 * corretamente e que o fluxo básico de autenticação funciona de ponta a
 * ponta, usando um banco H2 em memória (perfil "test").
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProjetoApiApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void contextLoads() {
        // Se o contexto do Spring subir sem erros, este teste já passa.
    }

    @Test
    void deveNegarAcessoSemToken() throws Exception {
        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveRegistrarLogarEAcessarRotaProtegida() throws Exception {
        RegistroUsuarioRequest registro = new RegistroUsuarioRequest(
                "Maria Silva", "11122233344", "maria.teste@example.com",
                "senhaForte123", LocalDate.of(1995, 4, 12)
        );

        mockMvc.perform(post("/api/auth/registrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registro)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("maria.teste@example.com"));

        LoginRequest login = new LoginRequest("maria.teste@example.com", "senhaForte123");

        String respostaLogin = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andReturn().getResponse().getContentAsString();

        String accessToken = objectMapper.readTree(respostaLogin).get("accessToken").asText();

        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("maria.teste@example.com"));
    }
}
