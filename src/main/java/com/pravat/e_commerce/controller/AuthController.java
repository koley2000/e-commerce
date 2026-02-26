package com.pravat.e_commerce.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import jakarta.validation.Valid;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pravat.e_commerce.dto.LoginRequest;
import com.pravat.e_commerce.dto.UserDto;
import com.pravat.e_commerce.model.User;
import com.pravat.e_commerce.security.JwtUtils;
import com.pravat.e_commerce.service.UserService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    UserService userService;
    
    @Autowired
    AuthenticationManager authenticationManager;
    
    @Autowired
    JwtUtils jwtUtils;
    
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody UserDto user) {
        try {
            userService.registerUser(user);
            return ResponseEntity.ok("User registered successfully!");
        } catch (RuntimeException e) {
            return ResponseEntity.status(400).body("Registration failed: " + e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword())
            );
            // Fetch user to get role
            User user = userService.getUserByEmail(loginRequest.getEmail());
            String token = jwtUtils.generateToken(loginRequest.getEmail(), user.getRole().toString());
            
            Map<String, Object> response = new HashMap<>();
            response.put("userId", user.getId());
            response.put("token", "Bearer " + token);
            response.put("role", user.getRole());
            return ResponseEntity.ok(response);
        } catch (org.springframework.security.core.AuthenticationException | IllegalArgumentException e) {
            return ResponseEntity.status(401).body("Login failed: " + e.getMessage());
        }   
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        // In a stateless JWT-based authentication, logout can be handled on the client side by simply deleting the token.
        // Optionally, you can implement token blacklisting on the server side if needed.
        return ResponseEntity.ok("Logout successful!");
    }
}


