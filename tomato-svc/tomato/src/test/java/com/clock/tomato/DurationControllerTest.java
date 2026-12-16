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
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class DurationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static String token;
    private static Long createdId;

    @BeforeAll
    void setup(@Autowired MockMvc mockMvc, @Autowired ObjectMapper objectMapper) throws Exception {
        // register user
        String body = "{\"username\":\"dur_tester\",\"password\":\"123456\"}";
        MvcResult result = mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        token = node.get("data").get("token").asText();

        // pre-create a custom duration for update/delete tests
        String durBody = "{\"duration\":90,\"isFrequent\":0}";
        MvcResult durResult = mockMvc.perform(post("/durations").header("token", token)
                        .contentType(MediaType.APPLICATION_JSON).content(durBody))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode durNode = objectMapper.readTree(durResult.getResponse().getContentAsString());
        createdId = durNode.get("data").get("id").asLong();
    }

    @Test
    @Order(1)
    void listDurations_shouldReturnAll() throws Exception {
        mockMvc.perform(get("/durations").header("token", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(4))));
    }

    @Test
    @Order(2)
    void listDurations_filterByFrequent() throws Exception {
        mockMvc.perform(get("/durations?isFrequent=1").header("token", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    @Order(3)
    void createDuration_shouldSucceed() throws Exception {
        String body = "{\"duration\":120,\"isFrequent\":0}";
        mockMvc.perform(post("/durations").header("token", token)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.duration").value(120));
    }

    @Test
    @Order(4)
    void createDuration_outOfRange_shouldFail() throws Exception {
        String body = "{\"duration\":3,\"isFrequent\":0}";
        mockMvc.perform(post("/durations").header("token", token)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @Order(5)
    void createDuration_overMax_shouldFail() throws Exception {
        String body = "{\"duration\":200,\"isFrequent\":0}";
        mockMvc.perform(post("/durations").header("token", token)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @Order(6)
    void updateDuration_shouldSucceed() throws Exception {
        assertNotNull(createdId);
        String body = "{\"isFrequent\":1}";
        mockMvc.perform(put("/durations/" + createdId).header("token", token)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @Order(7)
    void updateDuration_systemDefault_shouldFail() throws Exception {
        String body = "{\"isFrequent\":1}";
        mockMvc.perform(put("/durations/1").header("token", token)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @Order(8)
    void deleteDuration_shouldSucceed() throws Exception {
        assertNotNull(createdId);
        mockMvc.perform(delete("/durations/" + createdId).header("token", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @Order(9)
    void deleteDuration_systemDefault_shouldFail() throws Exception {
        mockMvc.perform(delete("/durations/1").header("token", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }
}
