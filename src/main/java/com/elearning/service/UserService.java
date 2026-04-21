package com.elearning.service;

import com.elearning.entity.Role;
import com.elearning.entity.User;
import com.elearning.repository.RoleRepository;
import com.elearning.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * UserService - Business logic layer for user management.
 * Handles registration, role assignment, and user retrieval.
 * @Transactional ensures database operations are atomic.
 */
@Service
@Transactional
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder; // BCrypt encoder from SecurityConfig

    /**
     * Register a new student user.
     * Encodes password and assigns ROLE_STUDENT.
     */
    public User registerStudent(User user) {
        // Encode the plain-text password using BCrypt
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Find or create ROLE_STUDENT
        Role studentRole = roleRepository.findByName("ROLE_STUDENT")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_STUDENT")));

        Set<Role> roles = new HashSet<>();
        roles.add(studentRole);
        user.setRoles(roles);

        return userRepository.save(user);
    }

    /**
     * Register a new admin user.
     * Encodes password and assigns ROLE_ADMIN.
     */
    public User registerAdmin(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_ADMIN")));

        Set<Role> roles = new HashSet<>();
        roles.add(adminRole);
        user.setRoles(roles);

        return userRepository.save(user);
    }

    /**
     * Find a user by their username.
     */
    @Transactional(readOnly = true)
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    /**
     * Get all users (for admin dashboard).
     */
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Get user by ID.
     */
    @Transactional(readOnly = true)
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    /**
     * Check if username is already taken.
     */
    @Transactional(readOnly = true)
    public boolean isUsernameTaken(String username) {
        return userRepository.existsByUsername(username);
    }

    /**
     * Check if email is already registered.
     */
    @Transactional(readOnly = true)
    public boolean isEmailTaken(String email) {
        return userRepository.existsByEmail(email);
    }

    /**
     * Count total number of students.
     */
    @Transactional(readOnly = true)
    public long countStudents() {
        return userRepository.countStudents();
    }

    @Autowired
    private com.elearning.repository.EnrollmentRepository enrollmentRepository;

    @Autowired
    private com.elearning.repository.ResultRepository resultRepository;

    @Autowired
    private com.elearning.repository.LessonProgressRepository lessonProgressRepository;

    /**
     * Delete a user by ID.
     * Cleans up all dependent records (lesson progress, results, enrollments)
     * before deleting the user to avoid foreign key constraint violations.
     */
    public void deleteUser(Long id) {
        userRepository.findById(id).ifPresent(user -> {
            lessonProgressRepository.deleteByUser(user);
            resultRepository.deleteByUser(user);
            enrollmentRepository.deleteByUser(user);
            userRepository.delete(user);
        });
    }
}
