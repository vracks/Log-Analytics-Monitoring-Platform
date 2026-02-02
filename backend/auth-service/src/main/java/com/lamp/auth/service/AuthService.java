package com.lamp.auth.service;

import com.lamp.auth.dto.*;
import com.lamp.auth.entity.RefreshToken;
import com.lamp.auth.entity.Role;
import com.lamp.auth.entity.User;
import com.lamp.auth.repository.RefreshTokenRepository;
import com.lamp.auth.repository.RoleRepository;
import com.lamp.auth.repository.UserRepository;
import com.lamp.common.exception.AuthenticationException;
import com.lamp.common.exception.ErrorCode;
import com.lamp.common.exception.ValidationException;
import com.lamp.common.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    /**
     * Register a new user.
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        log.info("Registering new user with email: {}", request.getEmail());

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ValidationException("email", "Email already exists");
        }

        // Get default viewer role
        Role viewerRole = roleRepository.findByName("viewer")
                .orElseThrow(() -> new RuntimeException("Default role 'viewer' not found"));

        // Create user
        User user = User.builder()
                .email(request.getEmail().toLowerCase())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .status(User.UserStatus.ACTIVE)
                .roles(Set.of(viewerRole))
                .build();

        user = userRepository.save(user);
        log.info("User registered successfully: {}", user.getId());

        return generateAuthResponse(user, null, null);
    }

    /**
     * Authenticate user and generate tokens.
     */
    @Transactional
    public AuthResponse login(LoginRequest request, String ipAddress, String deviceInfo) {
        log.info("Login attempt for email: {}", request.getEmail());

        User user = userRepository.findByEmailWithRoles(request.getEmail().toLowerCase())
                .orElseThrow(() -> new AuthenticationException(ErrorCode.INVALID_CREDENTIALS));

        // Check if account is locked
        if (user.isLocked()) {
            log.warn("Login attempt for locked account: {}", user.getEmail());
            throw new AuthenticationException(ErrorCode.ACCOUNT_LOCKED);
        }

        // Check if account is active
        if (!user.isActive()) {
            log.warn("Login attempt for inactive account: {}", user.getEmail());
            throw new AuthenticationException(ErrorCode.ACCOUNT_DISABLED);
        }

        // Verify password
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            user.incrementFailedLoginAttempts();
            userRepository.save(user);
            log.warn("Invalid password for user: {}", user.getEmail());
            throw new AuthenticationException(ErrorCode.INVALID_CREDENTIALS);
        }

        // Record successful login
        user.recordSuccessfulLogin();
        userRepository.save(user);

        log.info("User logged in successfully: {}", user.getId());
        return generateAuthResponse(user, ipAddress, deviceInfo);
    }

    /**
     * Refresh access token using refresh token.
     */
    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request, String ipAddress, String deviceInfo) {
        String tokenHash = hashToken(request.getRefreshToken());

        RefreshToken refreshToken = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new AuthenticationException(ErrorCode.REFRESH_TOKEN_INVALID));

        // Validate refresh token
        if (refreshToken.isRevoked()) {
            log.warn("Attempt to use revoked refresh token for user: {}", refreshToken.getUser().getId());
            // Revoke all tokens for this user (potential token theft)
            refreshTokenRepository.revokeAllByUser(refreshToken.getUser(), Instant.now());
            throw new AuthenticationException(ErrorCode.REFRESH_TOKEN_INVALID);
        }

        if (refreshToken.isExpired()) {
            log.warn("Attempt to use expired refresh token");
            throw new AuthenticationException(ErrorCode.REFRESH_TOKEN_EXPIRED);
        }

        // Revoke old refresh token (rotate tokens)
        refreshToken.revoke();
        refreshTokenRepository.save(refreshToken);

        // Load user with roles
        User user = userRepository.findByIdWithRoles(refreshToken.getUser().getId())
                .orElseThrow(() -> new AuthenticationException(ErrorCode.USER_NOT_FOUND));

        log.info("Token refreshed for user: {}", user.getId());
        return generateAuthResponse(user, ipAddress, deviceInfo);
    }

    /**
     * Logout user by revoking refresh token.
     */
    @Transactional
    public void logout(String refreshToken) {
        String tokenHash = hashToken(refreshToken);

        refreshTokenRepository.findByTokenHash(tokenHash)
                .ifPresent(token -> {
                    token.revoke();
                    refreshTokenRepository.save(token);
                    log.info("User logged out: {}", token.getUser().getId());
                });
    }

    /**
     * Logout from all devices by revoking all refresh tokens.
     */
    @Transactional
    public void logoutAll(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AuthenticationException(ErrorCode.USER_NOT_FOUND));

        int revokedCount = refreshTokenRepository.revokeAllByUser(user, Instant.now());
        log.info("Logged out from {} devices for user: {}", revokedCount, userId);
    }

    private AuthResponse generateAuthResponse(User user, String ipAddress, String deviceInfo) {
        // Collect permissions from all roles
        List<String> permissions = user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .distinct()
                .collect(Collectors.toList());

        List<String> roleNames = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toList());

        // Generate access token with claims
        Map<String, Object> claims = new HashMap<>();
        claims.put("roles", roleNames);
        claims.put("permissions", permissions);

        String accessToken = jwtTokenProvider.generateAccessToken(
                user.getId().toString(),
                user.getEmail(),
                claims
        );

        // Generate and store refresh token
        String refreshTokenValue = jwtTokenProvider.generateRefreshToken(
                user.getId().toString(),
                user.getEmail()
        );

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .tokenHash(hashToken(refreshTokenValue))
                .ipAddress(ipAddress)
                .deviceInfo(deviceInfo)
                .expiresAt(Instant.now().plusMillis(jwtTokenProvider.getRefreshTokenExpiration()))
                .build();

        refreshTokenRepository.save(refreshToken);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshTokenValue)
                .tokenType("Bearer")
                .expiresIn(jwtTokenProvider.getAccessTokenExpiration() / 1000)
                .user(AuthResponse.UserDto.builder()
                        .id(user.getId().toString())
                        .email(user.getEmail())
                        .firstName(user.getFirstName())
                        .lastName(user.getLastName())
                        .roles(roleNames)
                        .permissions(permissions)
                        .build())
                .build();
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes());
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Failed to hash token", e);
        }
    }
}
