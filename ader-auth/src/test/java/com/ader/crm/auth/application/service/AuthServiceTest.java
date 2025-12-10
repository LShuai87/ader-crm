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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private SysUserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private SysLoginLogService loginLogService;

    @Mock
    private TransactionTemplate transactionTemplate;

    @InjectMocks
    private AuthService authService;

    private SysUser testUser;
    private LoginRequest loginRequest;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(authService, "refreshExpiration", 3600000L);
        ReflectionTestUtils.setField(authService, "jwtExpiration", 3600000L);

        testUser = new SysUser();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setPassword("encodedPassword");
        testUser.setStatus(true);
        testUser.setRoles(new HashSet<>());

        loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password");
        loginRequest.setDeviceInfo("test-device");
        loginRequest.setIpAddress("127.0.0.1");
        loginRequest.setUserAgent("JUnit");
        
        // Mock transaction template to just execute callback
        lenient().when(transactionTemplate.execute(any())).thenAnswer(invocation -> {
            TransactionCallback<?> callback = invocation.getArgument(0);
            return callback.doInTransaction(null);
        });
    }

    @Test
    void login_Success() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(new UsernamePasswordAuthenticationToken("testuser", "password"));
        when(jwtUtils.generateToken(any(), any())).thenReturn("access-token");
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenReturn(new RefreshToken());

        AuthResponse response = authService.login(loginRequest);

        assertNotNull(response);
        assertEquals("access-token", response.getAccessToken());
        verify(loginLogService).recordLoginLog(eq(1L), eq("testuser"), any(), any(), eq("SUCCESS"), any());
    }

    @Test
    void login_UserNotFound() {
        when(userRepository.findByUsername("unknown")).thenReturn(Optional.empty());
        
        LoginRequest badRequest = new LoginRequest();
        badRequest.setUsername("unknown");

        assertThrows(BadCredentialsException.class, () -> authService.login(badRequest));
        
        verify(loginLogService).recordLoginLog(isNull(), eq("unknown"), any(), any(), eq("FAIL"), contains("User not found"));
    }

    @Test
    void login_AccountLocked() {
        testUser.setStatus(false);
        testUser.setLockTime(LocalDateTime.now().plusMinutes(10));
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        assertThrows(LockedException.class, () -> authService.login(loginRequest));
        
        verify(loginLogService).recordLoginLog(eq(1L), eq("testuser"), any(), any(), eq("FAIL"), contains("Account locked"));
    }

    @Test
    void login_BadCredentials_IncrementsFailCount() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThrows(BadCredentialsException.class, () -> authService.login(loginRequest));

        // Verify handleFailedLogin called (via transaction template in actual code, but mocked here)
        // Since we mocked transactionTemplate to execute, the logic inside should run.
        // Wait, handleFailedLogin logic is inside the catch block's transactionTemplate execute
        
        // We need to verify that user.setFailedLoginAttempts was called with > 0
        // But since we are mocking transactionTemplate, we need to ensure the lambda is executed.
        // Our setup for transactionTemplate ensures this.
        
        // However, verify(userRepository).save(testUser) is the ultimate check
        verify(userRepository, atLeastOnce()).save(testUser);
        assertEquals(1, testUser.getFailedLoginAttempts());
    }
    
    @Test
    void login_MaxFailedAttempts_LocksAccount() {
        testUser.setFailedLoginAttempts(4);
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThrows(BadCredentialsException.class, () -> authService.login(loginRequest));

        assertFalse(testUser.getStatus());
        assertNotNull(testUser.getLockTime());
    }
}
