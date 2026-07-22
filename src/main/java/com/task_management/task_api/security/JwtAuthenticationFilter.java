package com.task_management.task_api.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    // We inject BOTH the ID Card Machine (JwtService) and the Database Checker (UserDetailsService)
    public JwtAuthenticationFilter(JwtService jwtService, UserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        // 1. Check the user's pockets (Look for the "Authorization" header)
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String username;

        // 2. If no token, let the main Bouncer handle them
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 3. Extract the token
        jwt = authHeader.substring(7);

        // 4. Extract the username using the JwtService
        username = jwtService.extractUsername(jwt);

        // 5. If we found a name, and they aren't logged in yet...
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            // Fetch the user from the database to ensure they still exist and are active
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);

            // 6. Ask the ID Machine if this token is actually valid for this specific user
            if (jwtService.isTokenValid(jwt, userDetails)) {

                // Create the official "allowed inside" token
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );

                authToken.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                // Open the velvet rope!
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        // 7. Move on to the next filter in the chain
        filterChain.doFilter(request, response);
    }
}