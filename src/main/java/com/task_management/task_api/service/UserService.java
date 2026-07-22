package com.task_management.task_api.service;

import com.task_management.task_api.dto.UserDto;
import com.task_management.task_api.dto.UserRequest;
import com.task_management.task_api.entity.User;
import com.task_management.task_api.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Verify if the user actually exists in PostgreSQL before logging them in
    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Access Denied: User not found in the database!"));
    }

    // The Ultimate Login Checker
    public void verifyLogin(String username, String rawPassword) {
        // 1. Find the user in the database
        User foundUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Access Denied: User not found!"));

        // 2. Use the BCrypt machine to see if the raw password matches the scrambled one
        boolean passwordMatches = passwordEncoder.matches(rawPassword, foundUser.getPassword());

        // 3. If it doesn't match, trigger the trapdoor!
        if (!passwordMatches) {
            throw new RuntimeException("Access Denied: Incorrect password!");
        }
    }

    // The Translator Machine: Converts a raw User Entity into a safe DTO
    // The Translator Machine optimized for Java Records
    private UserDto convertToDto(User user) {
        return new UserDto(user.getId(), user.getUsername(), user.getEmail());
    }

    // Business Logic: Save a new user
    public UserDto createUser(UserRequest request) {

        // 1. Create a brand new, empty database entity
        User user = new User();
        user.setUsername(request.username());
        user.setEmail(request.email());

        // 2. Scramble the password from the request
        String scrambledPassword = passwordEncoder.encode(request.password());
        user.setPassword(scrambledPassword);

        // 3. Save to database
        User savedUser = userRepository.save(user);

        // 4. Return clean DTO
        return convertToDto(savedUser);
    }

    // Business Logic: Get all users
    public List<UserDto> getAllUsers() {
        List<User> users = userRepository.findAll();

        // Convert the list of Entities into a list of safe DTOs using Java Streams
        return users.stream()
                .map(this::convertToDto)
                .toList();
    }

} // <-- Exactly one final closing brace at the very bottom of the file