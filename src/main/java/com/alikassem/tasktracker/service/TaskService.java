package com.alikassem.tasktracker.service;

import com.alikassem.tasktracker.entity.TaskItem;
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

    public List<TaskItem> getAllTasks() {
        return taskRepository.findAll();
    }

    public TaskItem getTaskById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
    }

    public TaskItem createTask(TaskItem task) {
        return taskRepository.save(task);
    }

    @Transactional
    public void completeTask(Long id) {
    TaskItem task = getTaskById(id);
    task.complete();
}

    public void deleteTask(Long id) {
        TaskItem task = getTaskById(id);
        taskRepository.delete(task);
    }
}
