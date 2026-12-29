
package com.alikassem.tasktracker.controller;

import com.alikassem.tasktracker.PostgresIntegrationTest;
import com.alikassem.tasktracker.service.TaskService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TaskControllerErrorTest extends PostgresIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    @Test
    void getTaskById_shouldReturn500_whenUnexpectedErrorOccurs()
            throws Exception {

        when(taskService.getTaskById(anyLong(), anyLong()))
                .thenThrow(new IllegalStateException("Simulated failure"));

        mockMvc.perform(get("/api/tasks/1")
                .header("Authorization", "Bearer " + createToken()))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.title")
                        .value("Internal Server Error"))
                .andExpect(jsonPath("$.detail")
                        .value("An unexpected error occurred."));
    }

    private String createToken() throws Exception {
        String email = java.util.UUID.randomUUID() + "@example.com";

        String registerBody = """
                {
                    "email": "%s",
                    "password": "Password123!"
                }
                """.formatted(email);

        mockMvc.perform(org.springframework.test.web.servlet.request
                .MockMvcRequestBuilders.post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registerBody))
                .andExpect(status().isCreated());

        String loginBody = """
                {
                    "email": "%s",
                    "password": "Password123!"
                }
                """.formatted(email);

        String response = mockMvc.perform(
                org.springframework.test.web.servlet.request
                        .MockMvcRequestBuilders.post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return com.fasterxml.jackson.databind.json.JsonMapper
                .builder()
                .build()
                .readTree(response)
                .get("accessToken")
                .asText();
    }
}
