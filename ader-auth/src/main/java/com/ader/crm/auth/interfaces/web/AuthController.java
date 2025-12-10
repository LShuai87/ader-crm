package com.ader.crm.auth.interfaces.web;

import com.ader.crm.auth.application.dto.AuthResponse;
import com.ader.crm.auth.application.dto.LoginRequest;
import com.ader.crm.auth.application.dto.RefreshRequest;
import com.ader.crm.auth.application.service.AuthService;
import com.ader.crm.common.api.Result;
import com.ader.crm.framework.security.LoginUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Login, Refresh Token, Logout")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "User Login", description = "Authenticate user and return tokens")
    public Result<AuthResponse> login(@Valid @RequestBody LoginRequest request, HttpServletRequest servletRequest) {
        request.setIpAddress(servletRequest.getRemoteAddr());
        request.setUserAgent(servletRequest.getHeader("User-Agent"));
        return Result.success(authService.login(request));
    }

    @GetMapping("/me")
    @Operation(summary = "Get Current User Info", description = "Get currently logged in user information")
    public Result<AuthResponse.UserInfo> me() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof LoginUser) {
            Long userId = ((LoginUser) auth.getPrincipal()).getId();
            return Result.success(authService.getUserInfo(userId));
        }
        return Result.failure("User not authenticated");
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh Token", description = "Get new access token using refresh token")
    public Result<AuthResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        return Result.success(authService.refreshToken(request.getRefreshToken()));
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout", description = "Revoke refresh token")
    public Result<Void> logout(@RequestBody Map<String, String> payload) {
        String refreshToken = payload.get("refreshToken");
        if (refreshToken != null) {
            authService.logout(refreshToken);
        }
        return Result.success(null);
    }

    @PostMapping("/logout-all")
    @Operation(summary = "Logout All Devices", description = "Revoke all sessions for current user")
    public Result<Map<String, Object>> logoutAll() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof LoginUser) {
            Long userId = ((LoginUser) auth.getPrincipal()).getId();
            int count = authService.logoutAll(userId);
            return Result.success(Map.of("success", true, "sessionsTerminated", count));
        }
        return Result.failure("User not authenticated");
    }
}
