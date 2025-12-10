package com.ader.crm.system.interfaces.web;

import com.ader.crm.common.api.Result;
import com.ader.crm.framework.security.LoginUser;
import com.ader.crm.system.application.dto.ChangePasswordRequest;
import com.ader.crm.system.application.dto.SysUserDTO;
import com.ader.crm.system.application.service.SysUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "User Profile and Password Management")
public class SysUserController {

    private final SysUserService userService;

    @GetMapping("/me")
    @Operation(summary = "Get Current User Profile", description = "Retrieve profile of currently logged in user")
    public Result<SysUserDTO> getCurrentUser() {
        Long userId = getUserId();
        return Result.success(userService.getCurrentUser(userId));
    }

    @PostMapping("/password")
    @Operation(summary = "Change Password", description = "Change user password (requires old password verification)")
    public Result<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        Long userId = getUserId();
        userService.changePassword(userId, request);
        return Result.success(null);
    }

    private Long getUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof LoginUser) {
            return ((LoginUser) auth.getPrincipal()).getId();
        }
        throw new RuntimeException("User not authenticated");
    }
}
