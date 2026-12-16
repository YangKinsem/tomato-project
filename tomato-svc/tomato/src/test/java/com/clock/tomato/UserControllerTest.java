package com.clock.tomato;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static String userToken;
    private static String aliceToken;

    @Test
    @Order(1)
    void register_shouldSucceed() throws Exception {
        String body = "{\"username\":\"freshuser\",\"password\":\"123456\"}";
        MvcResult result = mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.username").value("freshuser"))
                .andExpect(jsonPath("$.data.token").isNotEmpty())
                .andReturn();
        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        userToken = node.get("data").get("token").asText();
        assertNotNull(userToken);
    }

    @Test
    @Order(2)
    void register_duplicateUsername_shouldFail() throws Exception {
        String body = "{\"username\":\"freshuser\",\"password\":\"123456\"}";
        mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @Order(3)
    void login_correctCredentials_shouldReturnToken() throws Exception {
        String body = "{\"username\":\"freshuser\",\"password\":\"123456\"}";
        mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.token").isNotEmpty());
    }

    @Test
    @Order(4)
    void login_wrongPassword_shouldFail() throws Exception {
        String body = "{\"username\":\"freshuser\",\"password\":\"wrong\"}";
        mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(401));
    }

    @Test
    @Order(5)
    void login_nonexistentUser_shouldFail() throws Exception {
        String body = "{\"username\":\"nonexistent\",\"password\":\"123456\"}";
        mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(401));
    }

    @Test
    @Order(6)
    void getProfile_withToken_shouldSucceed() throws Exception {
        assertNotNull(userToken, "Token from registration must not be null");
        mockMvc.perform(get("/users/profile").header("token", userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.username").value("freshuser"))
                .andExpect(jsonPath("$.data.id").isNumber());
    }

    @Test
    @Order(7)
    void getProfile_withoutToken_shouldBeDenied() throws Exception {
        mockMvc.perform(get("/users/profile"))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(8)
    void getProfile_withInvalidToken_shouldBeDenied() throws Exception {
        mockMvc.perform(get("/users/profile").header("token", "invalid-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(9)
    void updateProfile_shouldSucceed() throws Exception {
        assertNotNull(userToken);
        String body = "{\"avatar\":\"/new/avatar.png\"}";
        mockMvc.perform(put("/users/profile").header("token", userToken)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.avatar").value("/new/avatar.png"));
    }

    @Test
    @Order(10)
    void register_alice_andLogin() throws Exception {
        String body = "{\"username\":\"alice_test\",\"password\":\"123456\"}";
        MvcResult result = mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andReturn();
        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        aliceToken = node.get("data").get("token").asText();
        assertNotNull(aliceToken);
    }

    @Test
    @Order(11)
    void getSettings_shouldReturnSettings() throws Exception {
        assertNotNull(aliceToken);
        mockMvc.perform(get("/users/settings").header("token", aliceToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @Order(12)
    void updateSettings_shouldSucceed() throws Exception {
        assertNotNull(aliceToken);
        String body = "{\"theme\":\"dark\",\"darkMode\":true}";
        mockMvc.perform(put("/users/settings").header("token", aliceToken)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
