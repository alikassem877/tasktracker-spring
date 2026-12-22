
package com.alikassem.tasktracker.repository;

import com.alikassem.tasktracker.entity.TaskItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<TaskItem, Long> {
}
