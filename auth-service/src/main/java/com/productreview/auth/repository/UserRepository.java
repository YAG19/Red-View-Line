package com.productreview.auth.repository;

import com.productreview.auth.model.AuthProvider;
import com.productreview.auth.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String> {

    /**
     * Find user by username
     */
    Optional<User> findByUsername(String username);

    /**
     * Find user by email
     */
    Optional<User> findByEmail(String email);

    /**
     * Find user by Reddit username
     */
    Optional<User> findByRedditUsername(String redditUsername);

    /**
     * Find user by username or email
     */
    @Query("SELECT u FROM User u WHERE u.username = :usernameOrEmail OR u.email = :usernameOrEmail")
    Optional<User> findByUsernameOrEmail(@Param("usernameOrEmail") String usernameOrEmail);

    /**
     * Check if username exists
     */
    boolean existsByUsername(String username);

    /**
     * Check if email exists
     */
    boolean existsByEmail(String email);

    /**
     * Check if Reddit username exists
     */
    boolean existsByRedditUsername(String redditUsername);

    /**
     * Find active users by auth provider
     */
    @Query("SELECT u FROM User u WHERE u.authProvider = :provider AND u.isActive = true")
    Optional<User> findActiveUserByAuthProvider(@Param("provider") AuthProvider provider);

    /**
     * Find user by Reddit username and auth provider
     */
    Optional<User> findByRedditUsernameAndAuthProvider(String redditUsername, AuthProvider authProvider);
}