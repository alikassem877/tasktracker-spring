
package com.alikassem.tasktracker.service;

import com.alikassem.tasktracker.entity.TaskItem;
import com.alikassem.tasktracker.entity.TaskPriority;
import com.alikassem.tasktracker.exception.TaskNotFoundException;
import com.alikassem.tasktracker.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    @Test
    void completeTask_shouldMarkTaskAsDone() {
        TaskItem task = new TaskItem("Learn Spring Boot", TaskPriority.HIGH);

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        taskService.completeTask(1L);

        assertTrue(task.isDone());
        verify(taskRepository).findById(1L);
        verify(taskRepository, never()).save(any());
    }

    @Test
    void completeTask_shouldThrowException_whenTaskNotFound() {
        when(taskRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(
                TaskNotFoundException.class,
                () -> taskService.completeTask(999L)
        );
    }
}
