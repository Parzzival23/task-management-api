package com.task_management.task_api.service;

import com.task_management.task_api.dto.TaskDto;
import com.task_management.task_api.entity.Task;
import com.task_management.task_api.entity.User;
import com.task_management.task_api.repository.TaskRepository;
import com.task_management.task_api.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TaskServiceTest {

    // 1. Fake Task Database
    @Mock
    private TaskRepository taskRepository;

    // 2. Fake User Database
    @Mock
    private UserRepository userRepository;

    // 3. Inject BOTH fakes into the real TaskService
    @InjectMocks
    private TaskService taskService;

    @Test
    public void testCreateTask_HappyPath() {
        // ==========================================
        // ARRANGE: Set up our fake data and rules
        // ==========================================
        String username = "developer1";

        // The mock user that exists in our "database"
        User mockOwner = new User();
        mockOwner.setId(1L);
        mockOwner.setUsername(username);

        // The task the client is trying to create
        Task inputTask = new Task();
        inputTask.setTitle("Master Mockito");
        inputTask.setStatus("PENDING");
        inputTask.setPriority(1);

        // The task after it has been "saved" to the database (it now has an ID and an Owner)
        Task savedTask = new Task();
        savedTask.setId(100L); // Simulating the database generating an ID
        savedTask.setTitle("Master Mockito");
        savedTask.setStatus("PENDING");
        savedTask.setPriority(1);
        savedTask.setUser(mockOwner);

        // Rule 1: If the service searches for "developer1", return our mockOwner
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(mockOwner));

        // Rule 2: If the service tries to save ANY task, return our savedTask
        when(taskRepository.save(any(Task.class))).thenReturn(savedTask);

        // ==========================================
        // ACT: Call the method we are testing
        // ==========================================
        TaskDto result = taskService.createTask(inputTask, username);

        // ==========================================
        // ASSERT: Verify the results
        // ==========================================
        assertNotNull(result, "The returned TaskDto should not be null");

        // Note: If your TaskDto is a Class, use result.getId(), result.getTitle(), etc.
        // If your TaskDto is a Record, use result.id(), result.title(), etc.
        assertEquals(100L, result.id(), "The ID should match the database-generated ID");
        assertEquals("Master Mockito", result.title(), "The title should match");
        assertEquals(1L, result.userId(), "The owner ID should match the user's ID");

        // THE MOCKITO SUPERPOWER: Verify that the service actually called the repositories!
        // This proves your logic didn't skip the database checks.
        verify(userRepository, times(1)).findByUsername(username);
        verify(taskRepository, times(1)).save(inputTask);
    }
}