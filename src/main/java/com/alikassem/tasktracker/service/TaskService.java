package com.alikassem.tasktracker.service;

import com.alikassem.tasktracker.entity.TaskItem;
import com.alikassem.tasktracker.entity.TaskPriority;
import com.alikassem.tasktracker.entity.User;
import com.alikassem.tasktracker.exception.TaskNotFoundException;
import com.alikassem.tasktracker.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public List<TaskItem> getAllTasks(Long userId) {
        return taskRepository.findAllByUserId(userId);
    }

    public TaskItem getTaskById(Long id, Long userId) {
        return taskRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new TaskNotFoundException(id));
    }

    public TaskItem createTask(String title, TaskPriority priority, User user) {
        TaskItem task = new TaskItem(title, priority, user);
        return taskRepository.save(task);
    }

    @Transactional
    public void completeTask(Long id, Long userId) {
        TaskItem task = getTaskById(id, userId);
        task.complete();
    }

    public void deleteTask(Long id, Long userId) {
        TaskItem task = getTaskById(id, userId);
        taskRepository.delete(task);
    }
}