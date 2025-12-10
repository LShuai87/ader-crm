package com.ader.crm.system.interfaces.web;

import com.ader.crm.common.api.Result;
import com.ader.crm.system.application.dto.CreateUserRequest;
import com.ader.crm.system.application.dto.SysUserDTO;
import com.ader.crm.system.application.dto.UserPageResponse;
import com.ader.crm.system.application.service.SysUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "Admin User Management", description = "Administrator management of system users")
public class SysUserAdminController {

    private final SysUserService userService;

    @GetMapping
    @Operation(summary = "List Users", description = "Get paginated list of users with search")
    public Result<UserPageResponse> listUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean status,
            @RequestParam(required = false) String role) {
        
        if (size > 100) size = 100;
        Pageable pageable = PageRequest.of(page, size);
        return Result.success(userService.getUsers(pageable, search, status, role));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get User", description = "Get user details by ID")
    public Result<SysUserDTO> getUser(@PathVariable Long id) {
        return Result.success(userService.getUserById(id));
    }

    @PostMapping
    @Operation(summary = "Create User", description = "Create a new user")
    public ResponseEntity<?> createUser(@Valid @RequestBody CreateUserRequest request) {
        try {
            SysUserDTO createdUser = userService.createUser(request);
            return ResponseEntity.ok(Result.success(createdUser));
        } catch (RuntimeException e) {
            if (e.getMessage() != null && e.getMessage().contains("Email already exists")) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Result.error(409, "Email already exists"));
            }
            throw e;
        }
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update User", description = "Partial update of user fields")
    public Result<SysUserDTO> updateUser(
            @PathVariable Long id,
            @RequestBody Map<String, Object> updates) {
        return Result.success(userService.updateUser(id, updates));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete User", description = "Logical delete user")
    public void deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
    }

    @PostMapping("/{id}/roles")
    @Operation(summary = "Assign Roles", description = "Assign roles to user by role codes")
    public Result<SysUserDTO> assignRoles(
            @PathVariable Long id,
            @RequestBody Set<String> roles) {
        return Result.success(userService.updateUserRoles(id, roles));
    }
}
