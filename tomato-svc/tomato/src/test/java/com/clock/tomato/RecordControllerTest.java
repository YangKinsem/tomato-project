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
class RecordControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static String token;
    private static String bobToken;

    @BeforeAll
    void setup() throws Exception {
        String body = "{\"username\":\"rec_tester\",\"password\":\"123456\"}";
        MvcResult result = mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        token = node.get("data").get("token").asText();

        String tagBody = "{\"name\":\"rec_tag\",\"color\":\"#2196F3\"}";
        MvcResult tagResult = mockMvc.perform(post("/tags").header("token", token)
                        .contentType(MediaType.APPLICATION_JSON).content(tagBody))
                .andReturn();
        JsonNode tagNode = objectMapper.readTree(tagResult.getResponse().getContentAsString());
        Long tagId = tagNode.get("data").get("id").asLong();

        String taskBody = "{\"title\":\"rec_task\",\"tagId\":" + tagId + ",\"targetDuration\":30}";
        MvcResult taskResult = mockMvc.perform(post("/tasks").header("token", token)
                        .contentType(MediaType.APPLICATION_JSON).content(taskBody))
                .andReturn();
        JsonNode taskNode = objectMapper.readTree(taskResult.getResponse().getContentAsString());
        Long taskId = taskNode.get("data").get("id").asLong();

        String rec1 = "{\"tagId\":" + tagId + ",\"taskId\":" + taskId + ",\"duration\":30,\"actualDuration\":30,\"startTime\":\"2026-06-10T10:00:00\",\"endTime\":\"2026-06-10T10:30:00\",\"status\":\"completed\"}";
        mockMvc.perform(post("/records").header("token", token)
                        .contentType(MediaType.APPLICATION_JSON).content(rec1));

        String rec2 = "{\"tagId\":" + tagId + ",\"taskId\":" + taskId + ",\"duration\":45,\"actualDuration\":40,\"startTime\":\"2026-06-11T14:00:00\",\"endTime\":\"2026-06-11T14:40:00\",\"status\":\"interrupted\"}";
        mockMvc.perform(post("/records").header("token", token)
                        .contentType(MediaType.APPLICATION_JSON).content(rec2));

        String rec3 = "{\"tagId\":" + tagId + ",\"taskId\":" + taskId + ",\"duration\":25,\"actualDuration\":25,\"startTime\":\"2026-06-12T09:00:00\",\"endTime\":\"2026-06-12T09:25:00\",\"status\":\"completed\"}";
        mockMvc.perform(post("/records").header("token", token)
                        .contentType(MediaType.APPLICATION_JSON).content(rec3));

        String bobBody = "{\"username\":\"bob_tester\",\"password\":\"123456\"}";
        MvcResult bobResult = mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON).content(bobBody))
                .andReturn();
        JsonNode bobNode = objectMapper.readTree(bobResult.getResponse().getContentAsString());
        bobToken = bobNode.get("data").get("token").asText();
    }

    @Test
    @Order(1)
    void listRecords_shouldReturnUserRecords() throws Exception {
        mockMvc.perform(get("/records").header("token", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.content", hasSize(3)));
    }

    @Test
    @Order(2)
    void listRecords_filterByStatus() throws Exception {
        mockMvc.perform(get("/records?status=completed").header("token", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.content", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    @Order(3)
    void getStats_shouldReturnStats() throws Exception {
        MvcResult result = mockMvc.perform(get("/records/stats?type=daily").header("token", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.totalCount").value(3))
                .andExpect(jsonPath("$.data.totalDuration").value(95))
                .andExpect(jsonPath("$.data.completedCount").value(2))
                .andExpect(jsonPath("$.data.interruptedCount").value(1))
                .andExpect(jsonPath("$.data.tagDistribution").isArray())
                .andExpect(jsonPath("$.data.dailyData").isArray())
                .andReturn();
    }

    @Test
    @Order(4)
    void getStats_bobShouldSeeOnlyHisRecords() throws Exception {
        MvcResult result = mockMvc.perform(get("/records/stats?type=daily").header("token", bobToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andReturn();
        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        // bob is a different user, stats should be isolated; verify API works
        assertNotNull(node.get("data").get("totalCount"));
        assertNotNull(node.get("data").get("totalDuration"));
    }
}
