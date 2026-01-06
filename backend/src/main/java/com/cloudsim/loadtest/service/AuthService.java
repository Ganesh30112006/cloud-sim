package com.cloudsim.loadtest.service;

import com.cloudsim.loadtest.dto.AuthDTO;
import com.cloudsim.loadtest.entity.Role;
import com.cloudsim.loadtest.entity.User;
import com.cloudsim.loadtest.repository.RoleRepository;
import com.cloudsim.loadtest.repository.UserRepository;
import com.cloudsim.loadtest.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Authentication Service - Handles user login and registration
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {
    
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    
    /**
     * Authenticate user and generate JWT token
     */
    @Transactional
    public AuthDTO.AuthResponse login(AuthDTO.LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );
        
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = tokenProvider.generateToken(authentication);
        
        // Update last login time
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);
        
        log.info("User logged in: {}", request.getUsername());
        
        return AuthDTO.AuthResponse.builder()
                .token(jwt)
                .type("Bearer")
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .roles(user.getRoles().stream()
                        .map(role -> role.getName().name())
                        .toArray(String[]::new))
                .build();
    }
    
    /**
     * Register new user
     */
    @Transactional
    public AuthDTO.AuthResponse register(AuthDTO.RegisterRequest request) {
        // Validate username and email not already taken
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        
        // Determine role
        Role.RoleName roleName = switch (request.getRole().toUpperCase()) {
            case "ADMIN" -> Role.RoleName.ADMIN;
            case "TESTER" -> Role.RoleName.TESTER;
            default -> Role.RoleName.VIEWER;
        };
        
        // Get role or create if not exists
        Role role = roleRepository.findByName(roleName)
                .orElseGet(() -> {
                    Role newRole = Role.builder()
                            .name(roleName)
                            .description(roleName.getDescription())
                            .build();
                    return roleRepository.save(newRole);
                });
        
        // Create user
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .enabled(true)
                .roles(roles)
                .build();
        
        userRepository.save(user);
        
        log.info("User registered: {}", request.getUsername());
        
        // Auto-login after registration
        return login(new AuthDTO.LoginRequest(request.getUsername(), request.getPassword()));
    }
}
