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
class TagControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static String token;
    private static Long createdTagId;

    @BeforeAll
    void setup() throws Exception {
        String body = "{\"username\":\"tag_tester\",\"password\":\"123456\"}";
        MvcResult result = mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andReturn();
        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        token = node.get("data").get("token").asText();

        String tagBody = "{\"name\":\"pre_custom_tag\",\"color\":\"#9C27B0\"}";
        MvcResult tagResult = mockMvc.perform(post("/tags").header("token", token)
                        .contentType(MediaType.APPLICATION_JSON).content(tagBody))
                .andReturn();
        JsonNode tagNode = objectMapper.readTree(tagResult.getResponse().getContentAsString());
        createdTagId = tagNode.get("data").get("id").asLong();
    }

    @Test
    @Order(1)
    void listTags_shouldReturnAllTags() throws Exception {
        mockMvc.perform(get("/tags").header("token", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(5))));
    }

    @Test
    @Order(2)
    void listTags_filterBySystemDefault() throws Exception {
        mockMvc.perform(get("/tags?isDefault=1").header("token", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(4))));
    }

    @Test
    @Order(3)
    void listTags_filterByUserCustom() throws Exception {
        mockMvc.perform(get("/tags?isDefault=0").header("token", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    @Order(4)
    void createTag_shouldSucceed() throws Exception {
        String body = "{\"name\":\"ztag\",\"color\":\"#8BC34A\"}";
        mockMvc.perform(post("/tags").header("token", token)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value("ztag"));
    }

    @Test
    @Order(5)
    void createTag_duplicateName_shouldFail() throws Exception {
        String body = "{\"name\":\"ztag\",\"color\":\"#8BC34A\"}";
        mockMvc.perform(post("/tags").header("token", token)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @Order(6)
    void createTag_emptyName_shouldFail() throws Exception {
        String body = "{\"name\":\"\",\"color\":\"#8BC34A\"}";
        mockMvc.perform(post("/tags").header("token", token)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @Order(7)
    void updateTag_shouldSucceed() throws Exception {
        assertNotNull(createdTagId);
        String body = "{\"name\":\"ztag_v2\",\"color\":\"#CDDC39\"}";
        mockMvc.perform(put("/tags/" + createdTagId).header("token", token)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value("ztag_v2"));
    }

    @Test
    @Order(8)
    void updateTag_systemDefault_shouldFail() throws Exception {
        String body = "{\"name\":\"hack\",\"color\":\"#000\"}";
        mockMvc.perform(put("/tags/1").header("token", token)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @Order(9)
    void deleteTag_shouldSucceed() throws Exception {
        assertNotNull(createdTagId);
        mockMvc.perform(delete("/tags/" + createdTagId).header("token", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @Order(10)
    void deleteTag_systemDefault_shouldFail() throws Exception {
        mockMvc.perform(delete("/tags/1").header("token", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }
}
