package com.alikassem.tasktracker.controller;

import com.alikassem.tasktracker.PostgresIntegrationTest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TaskControllerTest extends PostgresIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private String uniqueEmail() {
        return UUID.randomUUID() + "@example.com";
    }

    private String registerAndLogin(String email) throws Exception {
        String registerBody = """
                {
                    "email": "%s",
                    "password": "Password123!"
                }
                """.formatted(email);

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registerBody))
                .andExpect(status().isCreated());

        String loginBody = """
                {
                    "email": "%s",
                    "password": "Password123!"
                }
                """.formatted(email);

        String response = mockMvc.perform(post("/api/auth/login")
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

    @Test
    void getTasks_shouldReturn401_whenTokenIsMissing() throws Exception {
        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createTask_shouldReturn400_whenTitleIsBlank() throws Exception {
        String token = registerAndLogin(uniqueEmail());

        mockMvc.perform(post("/api/tasks")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "title": "",
                        "priority": "HIGH"
                    }
                    """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createTask_shouldReturn400_whenJsonIsMalformed() throws Exception {
        String token = registerAndLogin(uniqueEmail());

        mockMvc.perform(post("/api/tasks")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{ invalid json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getTask_shouldReturn404_whenTaskBelongsToAnotherUser()
            throws Exception {

        String tokenA = registerAndLogin(uniqueEmail());
        String tokenB = registerAndLogin(uniqueEmail());

        String taskResponse = mockMvc.perform(post("/api/tasks")
                .header("Authorization", "Bearer " + tokenA)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "title": "Private task",
                        "priority": "HIGH"
                    }
                    """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        long taskId = com.fasterxml.jackson.databind.json.JsonMapper
                .builder()
                .build()
                .readTree(taskResponse)
                .get("id")
                .asLong();

        mockMvc.perform(get("/api/tasks/" + taskId)
                .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());
    }

    @Test
void getTaskById_shouldReturn404_whenTaskNotFound() throws Exception {
    String token = registerAndLogin(uniqueEmail());

    mockMvc.perform(get("/api/tasks/99999999")
            .header("Authorization", "Bearer " + token))
            .andExpect(status().isNotFound());
}

    @Test
    void register_shouldReturn409_whenEmailAlreadyExists() throws Exception {
        String email = uniqueEmail();

        String body = """
                {
                    "email": "%s",
                    "password": "Password123!"
                }
                """.formatted(email);

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void login_shouldReturnSame401Message_forWrongAndUnknownCredentials()
            throws Exception {

        String email = uniqueEmail();

        String registerBody = """
                {
                    "email": "%s",
                    "password": "Password123!"
                }
                """.formatted(email);

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registerBody))
                .andExpect(status().isCreated());

        String wrongPasswordBody = """
                {
                    "email": "%s",
                    "password": "WrongPassword123!"
                }
                """.formatted(email);

        String unknownEmailBody = """
                {
                    "email": "unknown-%s@example.com",
                    "password": "WrongPassword123!"
                }
                """.formatted(UUID.randomUUID());

        String wrongPasswordResponse = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(wrongPasswordBody))
                .andExpect(status().isUnauthorized())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String unknownEmailResponse = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(unknownEmailBody))
                .andExpect(status().isUnauthorized())
                .andReturn()
                .getResponse()
                .getContentAsString();

        org.junit.jupiter.api.Assertions.assertTrue(
                wrongPasswordResponse.contains("Invalid email or password.")
        );

        org.junit.jupiter.api.Assertions.assertTrue(
                unknownEmailResponse.contains("Invalid email or password.")
        );
    }
}