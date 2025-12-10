package com.ader.crm.auth.application.service;

import com.ader.crm.auth.application.dto.AuthResponse;
import com.ader.crm.auth.application.dto.LoginRequest;
import com.ader.crm.auth.domain.entity.RefreshToken;
import com.ader.crm.auth.infrastructure.repository.RefreshTokenRepository;
import com.ader.crm.framework.security.JwtUtils;
import com.ader.crm.system.application.service.SysLoginLogService;
import com.ader.crm.system.domain.entity.SysRole;
import com.ader.crm.system.domain.entity.SysUser;
import com.ader.crm.system.infrastructure.repository.SysUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final RefreshTokenRepository refreshTokenRepository;
    private final SysUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SysLoginLogService loginLogService;
    private final TransactionTemplate transactionTemplate;

    @Value("${jwt.refresh-expiration:2592000000}") // 30 days
    private long refreshExpiration;

    @Value("${jwt.expiration:3600000}") // 1 hour
    private long jwtExpiration;

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final long LOCK_TIME_DURATION = 15; // 15 minutes
    private static final int MAX_SESSIONS = 3;

    // Not @Transactional here to allow partial updates (failures)
    public AuthResponse login(LoginRequest request) {
        SysUser user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> {
                    loginLogService.recordLoginLog(null, request.getUsername(), request.getIpAddress(), request.getUserAgent(), "FAIL", "User not found");
                    return new BadCredentialsException("Invalid username or password");
                });

        if (!user.isAccountNonLocked()) {
             if (user.getLockTime() != null && user.getLockTime().isAfter(LocalDateTime.now())) {
                 loginLogService.recordLoginLog(user.getId(), user.getUsername(), request.getIpAddress(), request.getUserAgent(), "FAIL", "Account locked");
                 throw new LockedException("Account is locked. Try again later.");
             } else {
                 // Unlock if time passed
                 transactionTemplate.execute(status -> {
                     user.setFailedLoginAttempts(0);
                     user.setLockTime(null);
                     user.setStatus(true);
                     return userRepository.save(user);
                 });
             }
        }

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );
            
            // Success transaction
            String refreshToken = transactionTemplate.execute(status -> {
                // Reset failed attempts on success
                user.setFailedLoginAttempts(0);
                user.setLockTime(null);
                user.setLastLoginTime(LocalDateTime.now());
                userRepository.save(user);

                // Session management
                manageSessions(user);
                
                // Create refresh token
                return createRefreshToken(user, request.getDeviceInfo(), request.getIpAddress());
            });

            // Generate tokens
            String accessToken = jwtUtils.generateToken(user, getExtraClaims(user));
            
            loginLogService.recordLoginLog(user.getId(), user.getUsername(), request.getIpAddress(), request.getUserAgent(), "SUCCESS", "Login successful");

            return buildAuthResponse(user, accessToken, refreshToken);

        } catch (BadCredentialsException e) {
            transactionTemplate.execute(status -> {
                handleFailedLogin(user);
                return null;
            });
            loginLogService.recordLoginLog(user.getId(), user.getUsername(), request.getIpAddress(), request.getUserAgent(), "FAIL", "Bad credentials");
            throw e;
        }
    }

    @Transactional
    public AuthResponse refreshToken(String requestRefreshToken) {
        return refreshTokenRepository.findByTokenHash(requestRefreshToken)
                .map(refreshToken -> {
                    verifyExpiration(refreshToken);
                    
                    // Rotation: Invalidate old, create new
                    SysUser user = refreshToken.getUser();
                    refreshTokenRepository.delete(refreshToken);
                    
                    String newAccessToken = jwtUtils.generateToken(user, getExtraClaims(user));
                    String newRefreshToken = createRefreshToken(user, refreshToken.getDeviceFingerprint(), refreshToken.getIpAddress());
                    
                    return buildAuthResponse(user, newAccessToken, newRefreshToken);
                })
                .orElseThrow(() -> new RuntimeException("Refresh token is not in database!"));
    }

    @Transactional
    public void logout(String refreshToken) {
        refreshTokenRepository.findByTokenHash(refreshToken).ifPresent(refreshTokenRepository::delete);
    }

    @Transactional
    public int logoutAll(Long userId) {
        SysUser user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        List<RefreshToken> tokens = refreshTokenRepository.findByUser(user);
        int count = tokens.size();
        refreshTokenRepository.deleteAll(tokens);
        return count;
    }

    private void handleFailedLogin(SysUser user) {
        int attempts = user.getFailedLoginAttempts() + 1;
        user.setFailedLoginAttempts(attempts);
        if (attempts >= MAX_FAILED_ATTEMPTS) {
            user.setLockTime(LocalDateTime.now().plusMinutes(LOCK_TIME_DURATION));
            user.setStatus(false); // Lock
        }
        userRepository.save(user);
    }

    private void manageSessions(SysUser user) {
        List<RefreshToken> tokens = refreshTokenRepository.findByUser(user);
        if (tokens.size() >= MAX_SESSIONS) {
            // Remove oldest
            tokens.sort(Comparator.comparing(RefreshToken::getCreatedAt));
            refreshTokenRepository.delete(tokens.get(0));
        }
    }

    private String createRefreshToken(SysUser user, String deviceInfo, String ipAddress) {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setExpiresAt(LocalDateTime.now().plusNanos(refreshExpiration * 1000000));
        refreshToken.setTokenHash(UUID.randomUUID().toString()); // Simple UUID as token
        refreshToken.setDeviceFingerprint(deviceInfo);
        refreshToken.setIpAddress(ipAddress);
        refreshToken.setCreatedAt(LocalDateTime.now());
        
        refreshTokenRepository.save(refreshToken);
        return refreshToken.getTokenHash();
    }

    private void verifyExpiration(RefreshToken token) {
        if (token.isExpired()) {
            refreshTokenRepository.delete(token);
            throw new RuntimeException("Refresh token was expired. Please make a new signin request");
        }
    }

    @Transactional(readOnly = true)
    public AuthResponse.UserInfo getUserInfo(Long userId) {
        SysUser user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Set<String> roles = user.getRoles().stream().map(SysRole::getCode).collect(Collectors.toSet());
        Set<String> permissions = user.getRoles().stream()
                .flatMap(r -> r.getPermissions().stream())
                .collect(Collectors.toSet());

        return AuthResponse.UserInfo.builder()
                .id(user.getId())
                .username(user.getUsername())
                .roles(roles)
                .permissions(permissions)
                .build();
    }

    private Map<String, Object> getExtraClaims(SysUser user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", user.getId());
        claims.put("tenantId", user.getTenantId());
        return claims;
    }

    private AuthResponse buildAuthResponse(SysUser user, String accessToken, String refreshToken) {
        Set<String> roles = user.getRoles().stream().map(SysRole::getCode).collect(Collectors.toSet());
        Set<String> permissions = user.getRoles().stream()
                .flatMap(r -> r.getPermissions().stream())
                .collect(Collectors.toSet());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(jwtExpiration)
                .user(AuthResponse.UserInfo.builder()
                        .id(user.getId())
                        .username(user.getUsername())
                        .roles(roles)
                        .permissions(permissions)
                        .build())
                .build();
    }
}
