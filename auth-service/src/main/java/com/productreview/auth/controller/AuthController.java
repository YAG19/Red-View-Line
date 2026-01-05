package com.productreview.auth.controller;

import com.productreview.auth.dto.AuthResponse;
import com.productreview.auth.dto.LoginRequest;
import com.productreview.auth.dto.RegisterRequest;
import com.productreview.auth.exception.AuthException;
import com.productreview.auth.service.AuthService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody RegisterRequest registerRequest,
            BindingResult bindingResult) {
        logger.info("Registration request received for username: {}", registerRequest.getUsername());

        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            bindingResult.getFieldErrors().forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
            return ResponseEntity.badRequest().body(errors);
        }

        // Validate password strength
        if (!authService.isValidPassword(registerRequest.getPassword())) {
            Map<String, String> error = new HashMap<>();
            error.put("password",
                    "Password must contain at least 8 characters with uppercase, lowercase, digit, and special character");
            return ResponseEntity.badRequest().body(error);
        }

        try {
            AuthResponse authResponse = authService.registerUser(registerRequest);
            logger.info("User registered successfully: {}", registerRequest.getUsername());
            return ResponseEntity.ok(authResponse);
        } catch (AuthException ex) {
            logger.error("Registration failed: {}", ex.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("message", ex.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest,
            BindingResult bindingResult) {
        logger.info("Login request received for: {}", loginRequest.getUsernameOrEmail());

        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            bindingResult.getFieldErrors().forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
            return ResponseEntity.badRequest().body(errors);
        }

        try {
            AuthResponse authResponse = authService.authenticateUser(loginRequest);
            logger.info("User authenticated successfully: {}", loginRequest.getUsernameOrEmail());
            return ResponseEntity.ok(authResponse);
        } catch (AuthException ex) {
            logger.error("Authentication failed: {}", ex.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("message", ex.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
    }

    @GetMapping("/validate")
    public ResponseEntity<?> validateToken() {
        // This endpoint is protected, so if we reach here, the token is valid
        Map<String, String> response = new HashMap<>();
        response.put("message", "Token is valid");
        return ResponseEntity.ok(response);
    }
}