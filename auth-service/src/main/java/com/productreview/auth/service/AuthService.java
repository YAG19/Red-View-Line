package com.productreview.auth.service;

import com.productreview.auth.dto.AuthResponse;
import com.productreview.auth.dto.LoginRequest;
import com.productreview.auth.dto.RegisterRequest;
import com.productreview.auth.exception.AuthException;
import com.productreview.auth.model.AuthProvider;
import com.productreview.auth.model.User;
import com.productreview.auth.repository.UserRepository;
import com.productreview.auth.security.JwtTokenProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenProvider tokenProvider;

    /**
     * Register a new user with email and password
     */
    public AuthResponse registerUser(RegisterRequest registerRequest) {
        logger.info("Registering new user with username: {}", registerRequest.getUsername());

        // Check if username already exists
        if (userRepository.existsByUsername(registerRequest.getUsername())) {
            throw new AuthException("Username is already taken!");
        }

        // Check if email already exists
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new AuthException("Email address is already in use!");
        }

        // Create new user
        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setEmail(registerRequest.getEmail());
        user.setPasswordHash(passwordEncoder.encode(registerRequest.getPassword()));
        user.setAuthProvider(AuthProvider.LOCAL);
        user.setIsActive(true);
        user.setIsEmailVerified(true); // In real app, send verification email

        User savedUser = userRepository.save(user);
        logger.info("User registered successfully with ID: {}", savedUser.getId());

        // Generate JWT token
        String jwt = tokenProvider.generateTokenFromUsername(savedUser.getUsername());

        return new AuthResponse(jwt, savedUser.getId(), savedUser.getUsername(), savedUser.getEmail());
    }

    /**
     * Authenticate user with username/email and password
     */
    public AuthResponse authenticateUser(LoginRequest loginRequest) {
        logger.info("Authenticating user: {}", loginRequest.getUsernameOrEmail());

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsernameOrEmail(),
                            loginRequest.getPassword()));

            User user = (User) authentication.getPrincipal();
            String jwt = tokenProvider.generateToken(authentication);

            logger.info("User authenticated successfully: {}", user.getUsername());

            return new AuthResponse(jwt, user.getId(), user.getUsername(), user.getEmail());

        } catch (AuthenticationException ex) {
            logger.error("Authentication failed for user: {}", loginRequest.getUsernameOrEmail());
            throw new AuthException("Invalid username/email or password");
        }
    }

    /**
     * Validate password strength
     */
    public boolean isValidPassword(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }

        boolean hasUpper = password.chars().anyMatch(Character::isUpperCase);
        boolean hasLower = password.chars().anyMatch(Character::isLowerCase);
        boolean hasDigit = password.chars().anyMatch(Character::isDigit);
        boolean hasSpecial = password.chars().anyMatch(ch -> "!@#$%^&*()_+-=[]{}|;:,.<>?".indexOf(ch) >= 0);

        return hasUpper && hasLower && hasDigit && hasSpecial;
    }

    /**
     * Find user by username or email
     */
    public User findUserByUsernameOrEmail(String usernameOrEmail) {
        return userRepository.findByUsernameOrEmail(usernameOrEmail)
                .orElseThrow(() -> new AuthException("User not found: " + usernameOrEmail));
    }

    /**
     * Update user's Reddit credentials
     */
    public void updateRedditCredentials(String userId, String redditUsername,
            String accessToken, String refreshToken) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AuthException("User not found: " + userId));

        user.setRedditUsername(redditUsername);
        user.setRedditAccessToken(accessToken);
        user.setRedditRefreshToken(refreshToken);

        userRepository.save(user);
        logger.info("Updated Reddit credentials for user: {}", user.getUsername());
    }
}