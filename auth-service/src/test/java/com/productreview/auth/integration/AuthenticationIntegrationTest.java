package com.productreview.auth.integration;

import com.productreview.auth.dto.LoginRequest;
import com.productreview.auth.dto.RegisterRequest;
import com.productreview.auth.model.AuthProvider;
import com.productreview.auth.model.User;
import com.productreview.auth.repository.UserRepository;
import com.productreview.auth.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AuthenticationIntegrationTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    void testUserRegistrationAndLogin() {
        // Test user registration
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setUsername("testuser");
        registerRequest.setEmail("test@example.com");
        registerRequest.setPassword("password123");

        var authResponse = authService.registerUser(registerRequest);
        
        assertNotNull(authResponse);
        assertNotNull(authResponse.getAccessToken());
        assertEquals("testuser", authResponse.getUsername());

        // Verify user was saved to database
        var savedUser = userRepository.findByUsername("testuser");
        assertTrue(savedUser.isPresent());
        assertEquals("test@example.com", savedUser.get().getEmail());
        assertEquals(AuthProvider.LOCAL, savedUser.get().getAuthProvider());

        // Manually verify email for testing
        savedUser.get().setIsEmailVerified(true);
        userRepository.save(savedUser.get());

        // Test user login
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsernameOrEmail("testuser");
        loginRequest.setPassword("password123");

        var loginResponse = authService.authenticateUser(loginRequest);
        
        assertNotNull(loginResponse);
        assertNotNull(loginResponse.getAccessToken());
        assertEquals("testuser", loginResponse.getUsername());
    }

    @Test
    void testDuplicateUserRegistration() {
        // Register first user
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setUsername("testuser");
        registerRequest.setEmail("test@example.com");
        registerRequest.setPassword("password123");

        authService.registerUser(registerRequest);

        // Try to register with same username
        RegisterRequest duplicateRequest = new RegisterRequest();
        duplicateRequest.setUsername("testuser");
        duplicateRequest.setEmail("different@example.com");
        duplicateRequest.setPassword("password456");

        assertThrows(RuntimeException.class, () -> authService.registerUser(duplicateRequest));
    }

    @Test
    void testInvalidLogin() {
        // Register user
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setUsername("testuser");
        registerRequest.setEmail("test@example.com");
        registerRequest.setPassword("password123");

        authService.registerUser(registerRequest);

        // Try login with wrong password
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsernameOrEmail("testuser");
        loginRequest.setPassword("wrongpassword");

        assertThrows(RuntimeException.class, () -> authService.authenticateUser(loginRequest));
    }

    @Test
    void testDatabaseConnectivity() {
        // Test basic database operations
        User user = new User();
        user.setUsername("dbtest");
        user.setEmail("dbtest@example.com");
        user.setPasswordHash("hashedpassword");
        user.setAuthProvider(AuthProvider.LOCAL);
        user.setIsActive(true);
        user.setIsEmailVerified(false);

        User savedUser = userRepository.save(user);
        assertNotNull(savedUser.getId());

        var foundUser = userRepository.findById(savedUser.getId());
        assertTrue(foundUser.isPresent());
        assertEquals("dbtest", foundUser.get().getUsername());

        userRepository.delete(savedUser);
        var deletedUser = userRepository.findById(savedUser.getId());
        assertFalse(deletedUser.isPresent());
    }
}