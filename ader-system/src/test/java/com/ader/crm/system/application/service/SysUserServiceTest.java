package com.ader.crm.system.application.service;

import com.ader.crm.system.application.dto.ChangePasswordRequest;
import com.ader.crm.system.application.dto.CreateUserRequest;
import com.ader.crm.system.application.dto.SysUserDTO;
import com.ader.crm.system.domain.entity.SysRole;
import com.ader.crm.system.domain.entity.SysUser;
import com.ader.crm.system.infrastructure.repository.SysRoleRepository;
import com.ader.crm.system.infrastructure.repository.SysUserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SysUserServiceTest {

    @Mock
    private SysUserRepository userRepository;

    @Mock
    private SysRoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private SysUserService userService;

    @Test
    void changePassword_Success() {
        // Arrange
        Long userId = 1L;
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setOldPassword("oldPass");
        request.setNewPassword("newPass");

        SysUser user = new SysUser();
        user.setId(userId);
        user.setPassword("encodedOldPass");

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("oldPass", "encodedOldPass")).thenReturn(true);
        when(passwordEncoder.encode("newPass")).thenReturn("encodedNewPass");

        // Act
        userService.changePassword(userId, request);

        // Assert
        verify(userRepository).save(user);
        assertEquals("encodedNewPass", user.getPassword());
    }

    @Test
    void changePassword_WrongOldPassword() {
        // Arrange
        Long userId = 1L;
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setOldPassword("wrongPass");
        request.setNewPassword("newPass");

        SysUser user = new SysUser();
        user.setPassword("encodedOldPass");

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongPass", "encodedOldPass")).thenReturn(false);

        // Act & Assert
        assertThrows(BadCredentialsException.class, () -> userService.changePassword(userId, request));
        verify(userRepository, never()).save(any());
    }

    @Test
    void changePassword_UserNotFound() {
        // Arrange
        Long userId = 99L;
        ChangePasswordRequest request = new ChangePasswordRequest();

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> userService.changePassword(userId, request));
    }

    @Test
    void createUser_Success() {
        CreateUserRequest request = new CreateUserRequest();
        request.setEmail("test@example.com");
        request.setName("Test User");
        request.setRole("USER");

        SysRole role = new SysRole();
        role.setCode("USER");

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(roleRepository.findByCode("USER")).thenReturn(Optional.of(role));
        when(passwordEncoder.encode(any())).thenReturn("encodedPass");
        when(userRepository.save(any(SysUser.class))).thenAnswer(i -> {
            SysUser u = i.getArgument(0);
            u.setId(1L);
            return u;
        });

        SysUserDTO result = userService.createUser(request);

        assertNotNull(result);
        assertEquals("test@example.com", result.getEmail());
        assertEquals("Test User", result.getFullName());
        verify(userRepository).save(any(SysUser.class));
    }

    @Test
    void createUser_EmailExists() {
        CreateUserRequest request = new CreateUserRequest();
        request.setEmail("existing@example.com");

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(true);

        assertThrows(RuntimeException.class, () -> userService.createUser(request));
        verify(userRepository, never()).save(any());
    }
    
    @Test
    void deleteUser_Success() {
        Long userId = 1L;
        SysUser user = new SysUser();
        user.setId(userId);
        user.setStatus(true);
        
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        
        userService.deleteUser(userId);
        
        verify(userRepository).save(user);
        assertFalse(user.getStatus());
    }
}
