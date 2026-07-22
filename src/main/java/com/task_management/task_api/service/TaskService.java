package com.task_management.task_api.service;

import com.task_management.task_api.dto.TaskDto;
import com.task_management.task_api.entity.Task;
import com.task_management.task_api.entity.User;
import com.task_management.task_api.repository.TaskRepository;
import com.task_management.task_api.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class TaskService {

    // 1. The Logger
    private static final Logger log = LoggerFactory.getLogger(TaskService.class);

    // 2. The Repositories (Only declared ONCE)
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    // 3. The Constructor (Only ONE constructor needed)
    public TaskService(TaskRepository taskRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    public Page<TaskDto> getAllTasks(int page, int size, String sortBy, String direction,
                                     String keyword, String status, Integer priority) {

        // 4. The missing log statement to track incoming searches
        log.info("Fetching tasks - Page: {}, Size: {}, Keyword: {}, Status: {}, Priority: {}",
                page, size, keyword, status, priority);

        Sort sort = direction.equalsIgnoreCase(Sort.Direction.ASC.name())
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        if (keyword != null && !keyword.isEmpty()) {
            return taskRepository.findByTitleContainingIgnoreCase(keyword, pageable)
                    .map(this::convertToDto);
        }

        if (status != null && !status.isEmpty()) {
            return taskRepository.findByStatus(status, pageable)
                    .map(this::convertToDto);
        }

        if (priority != null) {
            return taskRepository.findByPriority(priority, pageable)
                    .map(this::convertToDto);
        }

        return taskRepository.findAll(pageable)
                .map(this::convertToDto);
    }

    public TaskDto createTask(Task task, String loggedInUsername) {
        User owner = userRepository.findByUsername(loggedInUsername)
                .orElseThrow(() -> new RuntimeException("User not found!"));

        task.setUser(owner);
        Task savedTask = taskRepository.save(task);

        log.info("Task created successfully with ID: {}", savedTask.getId());
        return convertToDto(savedTask);
    }

    public Task getTaskById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new IllegalStateException(id + " not found"));
    }

    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            log.warn("Failed to delete task. Task with ID {} was not found in the database.", id);
            throw new IllegalStateException("Task with ID " + id + " not found");
        }

        taskRepository.deleteById(id);
        log.info("Successfully deleted task with ID: {}", id);
    }

    public Task updateTask(Long id, Task updatedTask) {
        Task existingTask = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found with id: " + id));

        existingTask.setTitle(updatedTask.getTitle());
        existingTask.setStatus(updatedTask.getStatus());
        existingTask.setPriority(updatedTask.getPriority());

        log.info("Task updated successfully with ID: {}", id);
        return taskRepository.save(existingTask);
    }

    // The Translator
    private TaskDto convertToDto(Task task) {
        Long ownerId = null;

        if (task.getUser() != null) {
            ownerId = task.getUser().getId();
        }

        return new TaskDto(
                task.getId(),
                task.getTitle(),
                task.getStatus(),
                task.getPriority(),
                ownerId
        );
    }
}