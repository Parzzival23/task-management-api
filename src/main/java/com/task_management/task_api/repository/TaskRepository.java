package com.task_management.task_api.repository;

import com.task_management.task_api.entity.Task;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    // Magic Method 1: Find tasks containing a specific word (Case Insensitive)
    Page<Task> findByTitleContainingIgnoreCase(String keyword, Pageable pageable);

    // Magic Method 2: Find tasks by their exact status
    Page<Task> findByStatus(String status, Pageable pageable);

    // Magic Method 3: Find tasks by their priority number
    Page<Task> findByPriority(Integer priority, Pageable pageable);
}