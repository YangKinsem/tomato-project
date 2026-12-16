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
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static String token;
    private static Long taskId;
    private static Long otherTaskId;

    @BeforeAll
    void setup(@Autowired MockMvc mockMvc, @Autowired ObjectMapper objectMapper) throws Exception {
        // register user
        String body = "{\"username\":\"task_tester\",\"password\":\"123456\"}";
        MvcResult result = mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        token = node.get("data").get("token").asText();

        // create a tag
        String tagBody = "{\"name\":\"task_tag\",\"color\":\"#FF9800\"}";
        mockMvc.perform(post("/tags").header("token", token)
                        .contentType(MediaType.APPLICATION_JSON).content(tagBody))
                .andExpect(status().isOk());

        // pre-create a task for update/archive/delete tests
        String taskBody = "{\"title\":\"pre_task\",\"description\":\"pre\",\"tagId\":7,\"targetDuration\":30}";
        MvcResult taskResult = mockMvc.perform(post("/tasks").header("token", token)
                        .contentType(MediaType.APPLICATION_JSON).content(taskBody))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode taskNode = objectMapper.readTree(taskResult.getResponse().getContentAsString());
        taskId = taskNode.get("data").get("id").asLong();

        // pre-create another task, then update its status to completed
        String otherBody = "{\"title\":\"other_task\",\"description\":\"other\",\"tagId\":7,\"targetDuration\":25}";
        MvcResult otherResult = mockMvc.perform(post("/tasks").header("token", token)
                        .contentType(MediaType.APPLICATION_JSON).content(otherBody))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode otherNode = objectMapper.readTree(otherResult.getResponse().getContentAsString());
        otherTaskId = otherNode.get("data").get("id").asLong();
        // update to completed status
        String updBody = "{\"status\":\"completed\"}";
        mockMvc.perform(put("/tasks/" + otherTaskId).header("token", token)
                        .contentType(MediaType.APPLICATION_JSON).content(updBody))
                .andExpect(status().isOk());
    }

    @Test
    @Order(1)
    void listTasks_shouldReturnUserTasks() throws Exception {
        mockMvc.perform(get("/tasks").header("token", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.content", hasSize(greaterThanOrEqualTo(2))));
    }

    @Test
    @Order(2)
    void listTasks_filterByStatus() throws Exception {
        mockMvc.perform(get("/tasks?status=completed").header("token", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.content", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    @Order(3)
    void createTask_shouldSucceed() throws Exception {
        String body = "{\"title\":\"dynamic_task\",\"description\":\"test\",\"tagId\":7,\"targetDuration\":50,\"dueDate\":\"2026-07-15\"}";
        mockMvc.perform(post("/tasks").header("token", token)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.title").value("dynamic_task"))
                .andExpect(jsonPath("$.data.status").value("pending"));
    }

    @Test
    @Order(4)
    void updateTask_shouldSucceed() throws Exception {
        assertNotNull(taskId);
        String body = "{\"title\":\"updated_task\",\"targetDuration\":60,\"status\":\"in_progress\"}";
        mockMvc.perform(put("/tasks/" + taskId).header("token", token)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.title").value("updated_task"));
    }

    @Test
    @Order(5)
    void archiveTask_shouldSucceed() throws Exception {
        assertNotNull(otherTaskId);
        mockMvc.perform(put("/tasks/" + otherTaskId + "/archive").header("token", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @Order(6)
    void deleteTask_shouldSucceed() throws Exception {
        assertNotNull(otherTaskId);
        mockMvc.perform(delete("/tasks/" + otherTaskId).header("token", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @Order(7)
    void deleteTask_nonexistent_shouldFail() throws Exception {
        mockMvc.perform(delete("/tasks/99999").header("token", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }
}
