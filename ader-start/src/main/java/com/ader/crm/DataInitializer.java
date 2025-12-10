package com.ader.crm;

import com.ader.crm.system.domain.entity.SysRole;
import com.ader.crm.system.domain.entity.SysUser;
import com.ader.crm.system.infrastructure.repository.SysRoleRepository;
import com.ader.crm.system.infrastructure.repository.SysUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final SysUserRepository userRepository;
    private final SysRoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        log.info("Checking for initial data...");
        
        // Create Admin Role
        SysRole adminRole = roleRepository.findByCode("ADMIN").orElseGet(() -> {
            log.info("Creating ADMIN role...");
            SysRole role = new SysRole();
            role.setName("Administrator");
            role.setCode("ADMIN");
            role.setDescription("System Administrator");
            role.setStatus(true);
            return roleRepository.save(role);
        });

        // Create User Role
        SysRole userRole = roleRepository.findByCode("USER").orElseGet(() -> {
            log.info("Creating USER role...");
            SysRole role = new SysRole();
            role.setName("User");
            role.setCode("USER");
            role.setDescription("Regular User");
            role.setStatus(true);
            return roleRepository.save(role);
        });

        // Create Admin User
        if (userRepository.findByUsername("admin").isEmpty()) {
            log.info("Creating admin user...");
            SysUser admin = new SysUser();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("password123")); // Set to password123
            admin.setEmail("admin@example.com");
            admin.setStatus(true);
            admin.setTenantId("default");
            
            Set<SysRole> roles = new HashSet<>();
            roles.add(adminRole);
            admin.setRoles(roles);
            
            userRepository.save(admin);
            log.info("Admin user created: admin / password123");
        } else {
            // Ensure admin password matches expectations in dev
            SysUser admin = userRepository.findByUsername("admin").get();
            admin.setPassword(passwordEncoder.encode("password123"));
            userRepository.save(admin);
            log.info("Admin user password reset to: password123");
        }
        
        log.info("Initial data check completed.");
    }
}
