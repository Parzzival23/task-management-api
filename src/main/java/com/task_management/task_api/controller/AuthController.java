package com.task_management.task_api.controller;

import com.task_management.task_api.dto.AuthRequest;
import com.task_management.task_api.dto.AuthResponse;
import com.task_management.task_api.dto.RegisterRequest;
import com.task_management.task_api.entity.User;
import com.task_management.task_api.repository.UserRepository;
import com.task_management.task_api.security.JwtService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder,
                          JwtService jwtService, AuthenticationManager authenticationManager,
                          UserDetailsService userDetailsService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        // 1. Create a new user entity
        User user = new User();
        user.setUsername(request.username());
        user.setEmail(request.email());

        // IMPORTANT: Never save raw passwords! Hash it first.
        user.setPassword(passwordEncoder.encode(request.password()));

        // 2. Save to database
        userRepository.save(user);

        // 3. Generate a token for them so they are instantly logged in
        String jwtToken = jwtService.generateToken(user);
        return ResponseEntity.ok(new AuthResponse(jwtToken));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        // 1. Verify the credentials. If the password is wrong, this will throw an exception!
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.username(),
                        request.password()
                )
        );

        // 2. If we reach here, the password was correct. Fetch the user.
        UserDetails user = userDetailsService.loadUserByUsername(request.username());

        // 3. Generate the token and send it back
        String jwtToken = jwtService.generateToken(user);
        return ResponseEntity.ok(new AuthResponse(jwtToken));
    }
}