
package com.alikassem.tasktracker.controller;

import com.alikassem.tasktracker.dto.CreateTaskRequest;
import com.alikassem.tasktracker.dto.TaskResponse;
import com.alikassem.tasktracker.entity.TaskItem;
import com.alikassem.tasktracker.entity.User;
import com.alikassem.tasktracker.exception.TaskNotFoundException;
import com.alikassem.tasktracker.repository.UserRepository;
import com.alikassem.tasktracker.service.TaskService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;
    private final UserRepository userRepository;

    public TaskController(
            TaskService taskService,
            UserRepository userRepository) {
        this.taskService = taskService;
        this.userRepository = userRepository;
    }

    private Long getUserId(JwtAuthenticationToken authentication) {
        return Long.valueOf(authentication.getToken().getSubject());
    }

    @GetMapping
    public List<TaskResponse> getAllTasks(
            JwtAuthenticationToken authentication) {

        Long userId = getUserId(authentication);

        return taskService.getAllTasks(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public TaskResponse getTaskById(
            @PathVariable Long id,
            JwtAuthenticationToken authentication) {

        Long userId = getUserId(authentication);

        return toResponse(taskService.getTaskById(id, userId));
    }

    @PostMapping
    public ResponseEntity<TaskResponse> createTask(
            @Valid @RequestBody CreateTaskRequest request,
            JwtAuthenticationToken authentication) {

        Long userId = getUserId(authentication);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED
                ));

        TaskItem savedTask = taskService.createTask(
                request.title(),
                request.priority(),
                user
        );

        return ResponseEntity
                .created(URI.create("/api/tasks/" + savedTask.getId()))
                .body(toResponse(savedTask));
    }

    @PutMapping("/{id}/complete")
    public ResponseEntity<Void> completeTask(
            @PathVariable Long id,
            JwtAuthenticationToken authentication) {

        Long userId = getUserId(authentication);
        taskService.completeTask(id, userId);

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(
            @PathVariable Long id,
            JwtAuthenticationToken authentication) {

        Long userId = getUserId(authentication);
        taskService.deleteTask(id, userId);

        return ResponseEntity.noContent().build();
    }

    private TaskResponse toResponse(TaskItem task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getPriority(),
                task.isDone()
        );
    }
}
