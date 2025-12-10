package com.ader.crm.system.interfaces.web;

import com.ader.crm.common.api.Result;
import com.ader.crm.system.application.dto.SysRoleDTO;
import com.ader.crm.system.application.service.SysRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/roles")
@RequiredArgsConstructor
@Tag(name = "Role Management", description = "Role CRUD and Permission Assignment")
public class SysRoleController {

    private final SysRoleService roleService;

    @GetMapping
    @PreAuthorize("hasAuthority('ROLE:READ')")
    @Operation(summary = "Get Role List", description = "Retrieve all system roles")
    public Result<List<SysRoleDTO>> list() {
        return Result.success(roleService.getAllRoles());
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE:WRITE')")
    @Operation(summary = "Create Role", description = "Create a new role")
    public Result<SysRoleDTO> create(@RequestBody SysRoleDTO dto) {
        return Result.success(roleService.createRole(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE:WRITE')")
    @Operation(summary = "Update Role", description = "Update an existing role")
    public Result<SysRoleDTO> update(
            @Parameter(description = "Role ID") @PathVariable Long id,
            @RequestBody SysRoleDTO dto) {
        return Result.success(roleService.updateRole(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE:WRITE')")
    @Operation(summary = "Delete Role", description = "Delete a role by ID")
    public Result<Void> delete(@Parameter(description = "Role ID") @PathVariable Long id) {
        roleService.deleteRole(id);
        return Result.success(null);
    }

    @PutMapping("/{id}/permissions")
    @PreAuthorize("hasAuthority('ROLE:WRITE')")
    @Operation(summary = "Update Role Permissions", description = "Assign API permissions to a role")
    public Result<Void> updatePermissions(
            @Parameter(description = "Role ID") @PathVariable Long id,
            @RequestBody Set<String> permissions) {
        roleService.updateRolePermissions(id, permissions);
        return Result.success(null);
    }

    @PutMapping("/{id}/menus")
    @PreAuthorize("hasAuthority('ROLE:WRITE')")
    @Operation(summary = "Update Role Menus", description = "Assign menus to a role")
    public Result<Void> updateMenus(
            @Parameter(description = "Role ID") @PathVariable Long id,
            @RequestBody Set<Long> menuIds) {
        roleService.updateRoleMenus(id, menuIds);
        return Result.success(null);
    }
}
