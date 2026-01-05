package com.productreview.auth.controller;

import com.productreview.auth.dto.AuthResponse;
import com.productreview.auth.exception.AuthException;
import com.productreview.auth.service.RedditOAuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.productreview.auth.model.User;
import com.productreview.auth.dto.RedditUserInfo;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/auth/reddit")
@CrossOrigin(origins = "*", maxAge = 3600)
public class RedditOAuthController {

    private static final Logger logger = LoggerFactory.getLogger(RedditOAuthController.class);

    @Autowired
    private RedditOAuthService redditOAuthService;

    @Autowired
    private com.productreview.auth.repository.UserRepository userRepository;

    @GetMapping("/authorize")
    public ResponseEntity<?> redirectToReddit() {
        logger.info("Initiating Reddit OAuth authorization");

        try {
            // Generate a random state parameter for CSRF protection
            String state = UUID.randomUUID().toString();

            // Get Reddit authorization URL
            String authorizationUrl = redditOAuthService.getRedditAuthorizationUrl(state);

            Map<String, String> response = new HashMap<>();
            response.put("authorizationUrl", authorizationUrl);
            response.put("state", state);

            logger.info("Generated Reddit authorization URL");
            return ResponseEntity.ok(response);

        } catch (Exception ex) {
            logger.error("Error generating Reddit authorization URL", ex);
            Map<String, String> error = new HashMap<>();
            error.put("message", "Failed to generate Reddit authorization URL");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @PostMapping("/callback")
    public ResponseEntity<?> handleRedditCallback(@RequestParam String code,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String error) {
        logger.info("Received Reddit OAuth callback");

        // Check for OAuth error
        if (error != null) {
            logger.error("Reddit OAuth error: {}", error);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Reddit authorization failed: " + error);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }

        // Validate required parameters
        if (code == null || code.trim().isEmpty()) {
            logger.error("Missing authorization code in Reddit callback");
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Missing authorization code");
            return ResponseEntity.badRequest().body(errorResponse);
        }

        try {
            // Process the Reddit OAuth callback
            AuthResponse authResponse = redditOAuthService.processRedditCallback(code, state);

            logger.info("Reddit OAuth callback processed successfully");
            return ResponseEntity.ok(authResponse);

        } catch (AuthException ex) {
            logger.error("Reddit OAuth callback processing failed: {}", ex.getMessage());
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", ex.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
        } catch (Exception ex) {
            logger.error("Unexpected error during Reddit OAuth callback", ex);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Internal server error during Reddit authentication");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> getMe() {
        try {
            User user = userRepository.findAll().stream()
                    .filter(u -> u.getRedditAccessToken() != null)
                    .findFirst()
                    .orElse(null);

            if (user == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "No user with Reddit integration found"));
            }

            RedditUserInfo profile = redditOAuthService.getRedditUserInfo(user.getRedditAccessToken());
            return ResponseEntity.ok(profile);
        } catch (Exception ex) {
            logger.error("Error fetching Reddit profile", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Failed to fetch Reddit profile"));
        }
    }

    @GetMapping("/subreddits")
    public ResponseEntity<?> getSubreddits() {
        try {
            User user = userRepository.findAll().stream()
                    .filter(u -> u.getRedditAccessToken() != null)
                    .findFirst()
                    .orElse(null);

            if (user == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "No user with Reddit integration found"));
            }

            Map<String, Object> subreddits = redditOAuthService.getSubreddits(user.getRedditAccessToken());
            return ResponseEntity.ok(subreddits);
        } catch (Exception ex) {
            logger.error("Error fetching Reddit subreddits", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Failed to fetch Reddit subreddits"));
        }
    }

    @GetMapping("/posts")
    public ResponseEntity<?> getPosts() {
        try {
            User user = userRepository.findAll().stream()
                    .filter(u -> u.getRedditAccessToken() != null)
                    .findFirst()
                    .orElse(null);

            if (user == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "No user with Reddit integration found"));
            }

            Map<String, Object> posts = redditOAuthService.getUserPosts(user.getRedditAccessToken());
            return ResponseEntity.ok(posts);
        } catch (Exception ex) {
            logger.error("Error fetching Reddit posts", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Failed to fetch Reddit posts"));
        }
    }

    @GetMapping("/status")
    public ResponseEntity<?> getRedditAuthStatus() {
        // This endpoint can be used to check if the user has Reddit integration enabled
        // For now, just return a simple status
        Map<String, String> response = new HashMap<>();
        response.put("message", "Reddit OAuth service is available");
        return ResponseEntity.ok(response);
    }
}