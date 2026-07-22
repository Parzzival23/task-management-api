package com.task_management.task_api.service;

import com.task_management.task_api.dto.UserDto;
import com.task_management.task_api.entity.User;
import com.task_management.task_api.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class) // Tells JUnit to activate Mockito
public class UserServiceTest {

    // 1. Create a "fake" database
    @Mock
    private UserRepository userRepository;

    // 2. Inject the fake database into the real UserService
    @InjectMocks
    private UserService userService;

    @Test
    public void testGetAllUsers() {
        // ==========================================
        // ARRANGE: Set up our fake data
        // ==========================================
        User mockUser = new User();
        mockUser.setId(1L);
        mockUser.setUsername("testUser");
        mockUser.setEmail("test@example.com");

        // We tell our fake database: "When someone calls findAll(), return a list with this mockUser"
        when(userRepository.findAll()).thenReturn(List.of(mockUser));

        // ==========================================
        // ACT: Call the actual method we are testing
        // ==========================================
        List<UserDto> result = userService.getAllUsers();

        // ==========================================
        // ASSERT: Check if the method did its job correctly
        // ==========================================
        assertEquals(1, result.size(), "The list should contain exactly 1 user");

        // Note: If your UserDto is a Record, use result.get(0).username()
        // If it is a normal Class, use result.get(0).getUsername()
        assertEquals("testUser", result.get(0).username(), "The username should match our mock data");

    }
}