
package com.alikassem.tasktracker.controller;

import com.alikassem.tasktracker.exception.GlobalExceptionHandler;
import com.alikassem.tasktracker.exception.TaskNotFoundException;
import com.alikassem.tasktracker.service.TaskService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TaskController.class)
@Import(GlobalExceptionHandler.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    @Test
    void createTask_shouldReturn400_whenTitleIsBlank() throws Exception {
        mockMvc.perform(post("/api/tasks")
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
    void getTaskById_shouldReturn404_whenTaskNotFound() throws Exception {
        when(taskService.getTaskById(999L))
                .thenThrow(new TaskNotFoundException(999L));

        mockMvc.perform(get("/api/tasks/999"))
                .andExpect(status().isNotFound());
    }


@Test
void createTask_shouldReturn400_whenJsonIsMalformed() throws Exception {
    mockMvc.perform(post("/api/tasks")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{ invalid json"))
            .andExpect(status().isBadRequest());
}

@Test
void getTaskById_shouldReturn500_whenUnexpectedErrorOccurs() throws Exception {
    when(taskService.getTaskById(1L))
            .thenThrow(new IllegalStateException("Internal test error"));

    mockMvc.perform(get("/api/tasks/1"))
            .andExpect(status().isInternalServerError());
}

}
