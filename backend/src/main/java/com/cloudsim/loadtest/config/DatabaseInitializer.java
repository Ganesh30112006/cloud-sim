package com.cloudsim.loadtest.config;

import com.cloudsim.loadtest.entity.Role;
import com.cloudsim.loadtest.entity.User;
import com.cloudsim.loadtest.repository.RoleRepository;
import com.cloudsim.loadtest.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;
import java.util.Set;

/**
 * Database Initializer - Creates default roles and admin user
 * Runs on application startup
 */
@Configuration
@RequiredArgsConstructor
@Slf4j
public class DatabaseInitializer {
    
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Bean
    public CommandLineRunner initDatabase() {
        return args -> {
            // Create roles if they don't exist
            createRoleIfNotExists(Role.RoleName.ADMIN);
            createRoleIfNotExists(Role.RoleName.TESTER);
            createRoleIfNotExists(Role.RoleName.VIEWER);
            
            // Create default admin user if not exists
            if (!userRepository.existsByUsername("admin")) {
                Role adminRole = roleRepository.findByName(Role.RoleName.ADMIN)
                        .orElseThrow();
                Role testerRole = roleRepository.findByName(Role.RoleName.TESTER)
                        .orElseThrow();
                
                Set<Role> roles = new HashSet<>();
                roles.add(adminRole);
                roles.add(testerRole);
                
                User admin = User.builder()
                        .username("admin")
                        .email("admin@cloudsim.com")
                        .password(passwordEncoder.encode("admin123"))
                        .enabled(true)
                        .roles(roles)
                        .build();
                
                userRepository.save(admin);
                log.info("Default admin user created - username: admin, password: admin123");
            }
            
            // Create default tester user if not exists
            if (!userRepository.existsByUsername("tester")) {
                Role testerRole = roleRepository.findByName(Role.RoleName.TESTER)
                        .orElseThrow();
                
                Set<Role> roles = new HashSet<>();
                roles.add(testerRole);
                
                User tester = User.builder()
                        .username("tester")
                        .email("tester@cloudsim.com")
                        .password(passwordEncoder.encode("tester123"))
                        .enabled(true)
                        .roles(roles)
                        .build();
                
                userRepository.save(tester);
                log.info("Default tester user created - username: tester, password: tester123");
            }
            
            // Create default viewer user if not exists
            if (!userRepository.existsByUsername("viewer")) {
                Role viewerRole = roleRepository.findByName(Role.RoleName.VIEWER)
                        .orElseThrow();
                
                Set<Role> roles = new HashSet<>();
                roles.add(viewerRole);
                
                User viewer = User.builder()
                        .username("viewer")
                        .email("viewer@cloudsim.com")
                        .password(passwordEncoder.encode("viewer123"))
                        .enabled(true)
                        .roles(roles)
                        .build();
                
                userRepository.save(viewer);
                log.info("Default viewer user created - username: viewer, password: viewer123");
            }
            
            log.info("Database initialization completed");
        };
    }
    
    private void createRoleIfNotExists(Role.RoleName roleName) {
        if (!roleRepository.existsByName(roleName)) {
            Role role = Role.builder()
                    .name(roleName)
                    .description(roleName.getDescription())
                    .build();
            roleRepository.save(role);
            log.info("Role created: {}", roleName);
        }
    }
}
