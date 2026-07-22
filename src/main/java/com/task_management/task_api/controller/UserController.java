package com.task_management.task_api.controller;

import com.task_management.task_api.dto.UserDto;
import com.task_management.task_api.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // This endpoint is now protected!
    // You can only access it if you have a valid JWT wristband.
    @GetMapping
    public List<UserDto> getAllUsers() {
        return userService.getAllUsers();
    }
}