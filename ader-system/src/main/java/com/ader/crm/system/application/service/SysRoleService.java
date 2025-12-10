package com.ader.crm.system.application.service;

import com.ader.crm.system.application.dto.SysRoleDTO;
import com.ader.crm.system.domain.entity.SysMenu;
import com.ader.crm.system.domain.entity.SysRole;
import com.ader.crm.system.infrastructure.repository.SysRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SysRoleService {

    private final SysRoleRepository roleRepository;
    private final SysMenuService menuService;

    public List<SysRoleDTO> getAllRoles() {
        return roleRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional
    public SysRoleDTO createRole(SysRoleDTO dto) {
        SysRole role = new SysRole();
        BeanUtils.copyProperties(dto, role);
        role = roleRepository.save(role);
        return toDTO(role);
    }

    @Transactional
    public SysRoleDTO updateRole(Long id, SysRoleDTO dto) {
        SysRole role = roleRepository.findById(id).orElseThrow(() -> new RuntimeException("Role not found"));
        BeanUtils.copyProperties(dto, role, "id", "menus", "permissions");
        role = roleRepository.save(role);
        return toDTO(role);
    }

    @Transactional
    public void deleteRole(Long id) {
        roleRepository.deleteById(id);
    }

    @Transactional
    public void updateRolePermissions(Long id, Set<String> permissions) {
        SysRole role = roleRepository.findById(id).orElseThrow(() -> new RuntimeException("Role not found"));
        role.setPermissions(permissions);
        roleRepository.save(role);
    }

    @Transactional
    public void updateRoleMenus(Long id, Set<Long> menuIds) {
        SysRole role = roleRepository.findById(id).orElseThrow(() -> new RuntimeException("Role not found"));
        List<SysMenu> menus = menuService.findAllByIds(menuIds);
        role.setMenus(new HashSet<>(menus));
        roleRepository.save(role);
    }

    private SysRoleDTO toDTO(SysRole role) {
        SysRoleDTO dto = new SysRoleDTO();
        BeanUtils.copyProperties(role, dto);
        dto.setMenuIds(role.getMenus().stream().map(SysMenu::getId).collect(Collectors.toSet()));
        dto.setPermissions(role.getPermissions());
        return dto;
    }
}
