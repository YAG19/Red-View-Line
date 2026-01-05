package com.productreview.auth.service;

import com.productreview.auth.dto.AuthResponse;
import com.productreview.auth.dto.RedditUserInfo;
import com.productreview.auth.exception.AuthException;
import com.productreview.auth.model.AuthProvider;
import com.productreview.auth.model.User;
import com.productreview.auth.repository.UserRepository;
import com.productreview.auth.security.JwtTokenProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.Base64;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class RedditOAuthService {

    private static final Logger logger = LoggerFactory.getLogger(RedditOAuthService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Value("${spring.security.oauth2.client.registration.reddit.client-id}")
    private String redditClientId;

    @Value("${spring.security.oauth2.client.registration.reddit.client-secret}")
    private String redditClientSecret;

    @Value("${spring.security.oauth2.client.registration.reddit.redirect-uri}")
    private String redirectUri;

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Generate Reddit OAuth authorization URL
     */
    public String getRedditAuthorizationUrl(String state) {
        String baseUrl = "https://www.reddit.com/api/v1/authorize";
        String scope = "identity read";

        return String.format("%s?client_id=%s&response_type=code&state=%s&redirect_uri=%s&duration=permanent&scope=%s",
                baseUrl, redditClientId, state, redirectUri, scope.replace(" ", "%20"));
    }

    /**
     * Handle Reddit OAuth callback and create/update user
     */
    public AuthResponse processRedditCallback(String code, String state) {
        logger.info("Processing Reddit OAuth callback with code: {}",
                code.substring(0, Math.min(code.length(), 10)) + "...");

        try {
            // Exchange authorization code for access token
            OAuth2AccessToken accessToken = exchangeCodeForToken(code);

            // Get user info from Reddit
            RedditUserInfo redditUserInfo = getRedditUserInfo(accessToken.getTokenValue());

            // Find or create user
            User user = findOrCreateRedditUser(redditUserInfo, accessToken);

            // Generate JWT token
            String jwt = tokenProvider.generateTokenFromUsername(user.getUsername());

            logger.info("Reddit OAuth process completed successfully for user: {}", user.getUsername());

            return new AuthResponse(jwt, user.getId(), user.getUsername(), user.getEmail());

        } catch (Exception ex) {
            logger.error("Reddit OAuth process failed", ex);
            throw new AuthException("Reddit authentication failed: " + ex.getMessage());
        }
    }

    /**
     * Exchange authorization code for access token
     */
    private OAuth2AccessToken exchangeCodeForToken(String code) {
        String tokenUrl = "https://www.reddit.com/api/v1/access_token";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        // Reddit requires Basic Auth with client credentials
        String auth = redditClientId + ":" + redditClientSecret;
        String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());
        headers.set("Authorization", "Basic " + encodedAuth);

        // Set User-Agent (required by Reddit API)
        headers.set("User-Agent", "ProductReviewTimeline/1.0 by YourUsername");

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "authorization_code");
        body.add("code", code);
        body.add("redirect_uri", redirectUri);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

        try {
            ParameterizedTypeReference<Map<String, Object>> typeRef = new ParameterizedTypeReference<>() {
            };
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(tokenUrl, HttpMethod.POST, request,
                    typeRef);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> tokenResponse = response.getBody();
                String accessTokenValue = (String) tokenResponse.get("access_token");
                // String refreshToken = (String) tokenResponse.get("refresh_token");
                Integer expiresIn = (Integer) tokenResponse.get("expires_in");

                logger.info("Successfully exchanged code for Reddit access token");

                return new OAuth2AccessToken(
                        OAuth2AccessToken.TokenType.BEARER,
                        accessTokenValue,
                        null,
                        expiresIn != null ? java.time.Instant.now().plusSeconds(expiresIn) : null);
            } else {
                throw new AuthException("Failed to exchange code for token: " + response.getStatusCode());
            }
        } catch (Exception ex) {
            logger.error("Error exchanging code for token", ex);
            throw new AuthException("Failed to exchange authorization code for access token");
        }
    }

    /**
     * Get Reddit user information using access token
     */
    public RedditUserInfo getRedditUserInfo(String accessToken) {
        String userInfoUrl = "https://oauth.reddit.com/api/v1/me";

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + accessToken);
        headers.set("User-Agent", "ProductReviewTimeline/1.0 by YourUsername");

        HttpEntity<String> request = new HttpEntity<>(headers);

        try {
            ParameterizedTypeReference<Map<String, Object>> typeRef = new ParameterizedTypeReference<>() {
            };
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    userInfoUrl, HttpMethod.GET, request, typeRef);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> userInfo = response.getBody();

                String redditUsername = (String) userInfo.get("name");
                String redditId = (String) userInfo.get("id");
                Boolean verified = (Boolean) userInfo.get("verified");
                Integer karma = (Integer) userInfo.get("total_karma");
                String iconImg = (String) userInfo.get("icon_img");

                logger.info("Retrieved Reddit user info for: {}", redditUsername);

                RedditUserInfo info = new RedditUserInfo(redditId, redditUsername, verified != null ? verified : false);
                info.setTotalKarma(karma != null ? karma : 0);
                info.setIconImg(iconImg);
                return info;
            } else {
                throw new AuthException("Failed to get user info: " + response.getStatusCode());
            }
        } catch (Exception ex) {
            logger.error("Error getting Reddit user info", ex);
            throw new AuthException("Failed to retrieve Reddit user information");
        }
    }

    /**
     * Get User subreddits
     */
    public Map<String, Object> getSubreddits(String accessToken) {
        String subredditsUrl = "https://oauth.reddit.com/subreddits/mine/subscriber";

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + accessToken);
        headers.set("User-Agent", "ProductReviewTimeline/1.0 by YourUsername");

        HttpEntity<String> request = new HttpEntity<>(headers);

        try {
            ParameterizedTypeReference<Map<String, Object>> typeRef = new ParameterizedTypeReference<>() {
            };
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    subredditsUrl, HttpMethod.GET, request, typeRef);
            return response.getBody();
        } catch (Exception ex) {
            logger.error("Error getting Reddit subreddits", ex);
            return null;
        }
    }

    /**
     * Get User's latest posts
     */
    public Map<String, Object> getUserPosts(String accessToken) {
        // Fetch posts from the user's profile
        String postsUrl = "https://oauth.reddit.com/user/me/submitted?limit=5";

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + accessToken);
        headers.set("User-Agent", "ProductReviewTimeline/1.0 by YourUsername");

        HttpEntity<String> request = new HttpEntity<>(headers);

        try {
            ParameterizedTypeReference<Map<String, Object>> typeRef = new ParameterizedTypeReference<>() {
            };
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    postsUrl, HttpMethod.GET, request, typeRef);
            return response.getBody();
        } catch (Exception ex) {
            logger.error("Error getting Reddit posts", ex);
            return null;
        }
    }

    /**
     * Find existing user or create new user from Reddit OAuth
     */
    private User findOrCreateRedditUser(RedditUserInfo redditUserInfo, OAuth2AccessToken accessToken) {
        // First, try to find user by Reddit username
        Optional<User> existingUser = userRepository.findByRedditUsernameAndAuthProvider(
                redditUserInfo.getUsername(), AuthProvider.REDDIT);

        if (existingUser.isPresent()) {
            // Update existing user's tokens
            User user = existingUser.get();
            user.setRedditAccessToken(accessToken.getTokenValue());
            // Note: Reddit refresh tokens are not always provided
            user.setIsActive(true);

            logger.info("Updated existing Reddit user: {}", user.getUsername());
            return userRepository.save(user);
        } else {
            // Create new user
            User newUser = new User();
            newUser.setUsername(redditUserInfo.getUsername());
            newUser.setEmail(redditUserInfo.getUsername() + "@reddit.local"); // Placeholder email
            newUser.setRedditUsername(redditUserInfo.getUsername());
            newUser.setAuthProvider(AuthProvider.REDDIT);
            newUser.setRedditAccessToken(accessToken.getTokenValue());
            newUser.setIsActive(true);
            newUser.setIsEmailVerified(redditUserInfo.isVerified());

            logger.info("Created new Reddit user: {}", newUser.getUsername());
            return userRepository.save(newUser);
        }
    }

    /**
     * Refresh Reddit access token
     */
    public String refreshRedditToken(String refreshToken) {
        String tokenUrl = "https://www.reddit.com/api/v1/access_token";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        String auth = redditClientId + ":" + redditClientSecret;
        String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());
        headers.set("Authorization", "Basic " + encodedAuth);
        headers.set("User-Agent", "ProductReviewTimeline/1.0 by YourUsername");

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "refresh_token");
        body.add("refresh_token", refreshToken);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

        try {
            ParameterizedTypeReference<Map<String, Object>> typeRef = new ParameterizedTypeReference<>() {
            };
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(tokenUrl, HttpMethod.POST, request,
                    typeRef);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> tokenResponse = response.getBody();
                return (String) tokenResponse.get("access_token");
            } else {
                throw new AuthException("Failed to refresh token: " + response.getStatusCode());
            }
        } catch (Exception ex) {
            logger.error("Error refreshing Reddit token", ex);
            throw new AuthException("Failed to refresh Reddit access token");
        }
    }
}