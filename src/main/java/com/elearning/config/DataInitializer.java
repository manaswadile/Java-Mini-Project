package com.elearning.config;

import com.elearning.entity.Role;
import com.elearning.entity.User;
import com.elearning.repository.RoleRepository;
import com.elearning.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

/**
 * DataInitializer - Seeds the database with initial roles and admin user.
 * Implements CommandLineRunner so it runs once at application startup.
 *
 * Creates:
 *   - ROLE_ADMIN and ROLE_STUDENT roles
 *   - Default admin user (admin / admin123)
 */
@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Create roles if they don't exist
        Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_ADMIN")));

        Role studentRole = roleRepository.findByName("ROLE_STUDENT")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_STUDENT")));

        // Create default admin user if not already present
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setFullName("System Administrator");
            admin.setUsername("admin");
            admin.setEmail("admin@elearning.com");
            admin.setPassword(passwordEncoder.encode("admin123")); // BCrypt encoded
            admin.setLocation("Central Office");
            admin.setEnabled(true);

            Set<Role> roles = new HashSet<>();
            roles.add(adminRole);
            admin.setRoles(roles);

            userRepository.save(admin);
            System.out.println("✓ Default admin user created: admin / admin123");
        }

        System.out.println("✓ Roles initialized: ROLE_ADMIN, ROLE_STUDENT");
    }
}
