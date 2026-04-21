package com.elearning.repository;

import com.elearning.entity.Course;
import com.elearning.entity.Enrollment;
import com.elearning.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * EnrollmentRepository - Spring Data JPA repository for Enrollment entity.
 */
@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    // Find all enrollments for a student
    List<Enrollment> findByUser(User user);

    // Find all enrollments for a course
    List<Enrollment> findByCourse(Course course);

    // Find specific enrollment (student + course)
    Optional<Enrollment> findByUserAndCourse(User user, Course course);

    // Check if student is already enrolled
    boolean existsByUserAndCourse(User user, Course course);

    // Count total enrollments across all courses
    long countByCourse(Course course);

    // Count all enrollments
    long count();

    // Delete all enrollments for a specific course (needed before deleting a course)
    void deleteByCourse(Course course);

    // Delete all enrollments for a specific user (needed before deleting a user)
    void deleteByUser(User user);
}
