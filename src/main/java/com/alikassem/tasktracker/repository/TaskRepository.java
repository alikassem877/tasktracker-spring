package com.alikassem.tasktracker.repository;

import com.alikassem.tasktracker.entity.TaskItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<TaskItem, Long> {

    List<TaskItem> findAllByUserId(Long userId);

    Optional<TaskItem> findByIdAndUserId(Long id, Long userId);
}