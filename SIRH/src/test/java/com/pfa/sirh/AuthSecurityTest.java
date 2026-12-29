package com.pfa.sirh;

import com.pfa.sirh.config.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtUtil jwtUtil;

    @Test
    void meSansTokenEstRefuse() throws Exception {
        int code = mockMvc.perform(get("/api/auth/me"))
            .andReturn().getResponse().getStatus();
        assertTrue(code == 401 || code == 403, "Statut attendu 401/403 mais obtenu " + code);
    }

    @Test
    void meAvecTokenValideEstAccepte() throws Exception {
        String token = jwtUtil.generateToken("admin@sirh.com", "ADMIN_RH");
        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk());
    }

    @Test
    void meAvecJetonSigneAvecUnAutreSecretEstRefuse() throws Exception {
        int code = mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer faux.token.xyz"))
            .andReturn().getResponse().getStatus();
        assertTrue(code == 401 || code == 403, "Statut attendu 401/403 mais obtenu " + code);
    }

    @Test
    void registerSansTokenEstRefuse() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"hacker@test.com\",\"motDePasse\":\"admin123\",\"role\":\"ADMIN_RH\"}"))
            .andExpect(status().isForbidden());
    }

    @Test
    void registerAvecRoleCandidatEstRefuse() throws Exception {
        String token = jwtUtil.generateToken("candidat@gmail.com", "CANDIDAT");
        mockMvc.perform(post("/api/auth/register")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"hacker@test.com\",\"motDePasse\":\"admin123\",\"role\":\"ADMIN_RH\"}"))
            .andExpect(status().isForbidden());
    }

    @Test
    void chatbotAvecRoleCandidatEstAutorise() throws Exception {
        String token = jwtUtil.generateToken("candidat@gmail.com", "CANDIDAT");
        mockMvc.perform(post("/api/chatbot/demander")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"question\":\"Bonjour\"}"))
            .andExpect(status().isOk());
    }

    @Test
    void listeCandidatsAvecRoleCandidatEstInterdite() throws Exception {
        String token = jwtUtil.generateToken("candidat@gmail.com", "CANDIDAT");
        mockMvc.perform(get("/api/candidats")
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isForbidden());
    }
}
