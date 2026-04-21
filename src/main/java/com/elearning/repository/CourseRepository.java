package com.elearning.repository;

import com.elearning.entity.Course;
import com.elearning.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * CourseRepository - Spring Data JPA repository for Course entity.
 */
@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    // Find all active courses
    List<Course> findByActiveTrue();

    // Find courses by category
    List<Course> findByCategoryAndActiveTrue(String category);

    // Find courses created by a specific admin
    List<Course> findByCreatedBy(User user);

    // Search courses by title (case-insensitive)
    List<Course> findByTitleContainingIgnoreCaseAndActiveTrue(String keyword);
}
