package com.ader.crm.system.application.service;

import com.ader.crm.system.application.dto.ChangePasswordRequest;
import com.ader.crm.system.application.dto.CreateUserRequest;
import com.ader.crm.system.application.dto.SysUserDTO;
import com.ader.crm.system.application.dto.UserPageResponse;
import com.ader.crm.system.domain.entity.SysRole;
import com.ader.crm.system.domain.entity.SysUser;
import com.ader.crm.system.infrastructure.repository.SysRoleRepository;
import com.ader.crm.system.infrastructure.repository.SysUserRepository;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SysUserService {

    private final SysUserRepository userRepository;
    private final SysRoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public SysUserDTO getCurrentUser(Long userId) {
        SysUser user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return toDTO(user);
    }

    public UserPageResponse getUsers(Pageable pageable, String search, Boolean status, String roleCode) {
        Specification<SysUser> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(search)) {
                String likePattern = "%" + search.toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("username")), likePattern),
                        cb.like(cb.lower(root.get("email")), likePattern),
                        cb.like(cb.lower(root.get("fullName")), likePattern)
                ));
            }

            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }

            if (StringUtils.hasText(roleCode)) {
                Join<SysUser, SysRole> roleJoin = root.join("roles");
                predicates.add(cb.equal(roleJoin.get("code"), roleCode));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<SysUser> pageResult = userRepository.findAll(spec, pageable);

        List<SysUserDTO> content = pageResult.getContent().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());

        return new UserPageResponse(content, pageResult.getNumber(), pageResult.getSize(), pageResult.getTotalElements());
    }

    public SysUserDTO getUserById(Long id) {
        SysUser user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return toDTO(user);
    }

    @Transactional
    public SysUserDTO createUser(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        SysUser user = new SysUser();
        user.setUsername(request.getEmail()); // Use email as username
        user.setFullName(request.getName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setTimezone(request.getTimezone());
        user.setLanguage(request.getLanguage());
        user.setStatus(request.getStatus());

        // Generate password
        String rawPassword = generateRandomPassword();
        user.setPassword(passwordEncoder.encode(rawPassword));

        // Assign Role
        if (StringUtils.hasText(request.getRole())) {
            SysRole role = roleRepository.findByCode(request.getRole())
                    .orElseThrow(() -> new RuntimeException("Role not found: " + request.getRole()));
            user.getRoles().add(role);
        }

        // Log password (placeholder)
        System.out.println("Generated password for " + user.getEmail() + ": " + rawPassword);

        userRepository.save(user);
        return toDTO(user);
    }

    @Transactional
    public SysUserDTO updateUser(Long id, Map<String, Object> updates) {
        SysUser user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        updates.forEach((k, v) -> {
            if (v == null) return;
            switch (k) {
                case "name": user.setFullName((String) v); break;
                case "phone": user.setPhone((String) v); break;
                case "timezone": user.setTimezone((String) v); break;
                case "language": user.setLanguage((String) v); break;
                case "status": user.setStatus((Boolean) v); break;
                case "role":
                    String roleCode = (String) v;
                    SysRole role = roleRepository.findByCode(roleCode)
                            .orElseThrow(() -> new RuntimeException("Role not found"));
                    user.getRoles().clear();
                    user.getRoles().add(role);
                    break;
                case "email":
                    throw new RuntimeException("Email cannot be modified");
            }
        });

        userRepository.save(user);
        return toDTO(user);
    }

    @Transactional
    public void deleteUser(Long id) {
        SysUser user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setStatus(false); // Logical delete
        userRepository.save(user);
    }

    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest request) {
        SysUser user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Secondary Verification: Check old password
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new BadCredentialsException("Old password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    private SysUserDTO toDTO(SysUser user) {
        SysUserDTO dto = new SysUserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setTimezone(user.getTimezone());
        dto.setLanguage(user.getLanguage());
        dto.setStatus(user.getStatus());
        dto.setLastLoginTime(user.getLastLoginTime());
        dto.setRoles(user.getRoles().stream().map(SysRole::getCode).collect(Collectors.toSet()));
        return dto;
    }

    private String generateRandomPassword() {
        return "Temp@1234";
    }

    @Transactional
    public SysUserDTO updateUserRoles(Long id, java.util.Set<String> roleCodes) {
        SysUser user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.getRoles().clear();
        if (roleCodes != null) {
            for (String code : roleCodes) {
                SysRole role = roleRepository.findByCode(code)
                        .orElseThrow(() -> new RuntimeException("Role not found: " + code));
                user.getRoles().add(role);
            }
        }
        userRepository.save(user);
        return toDTO(user);
    }
}
