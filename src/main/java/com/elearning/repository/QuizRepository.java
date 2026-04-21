package com.elearning.repository;

import com.elearning.entity.Course;
import com.elearning.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * QuizRepository - Spring Data JPA repository for Quiz entity.
 */
@Repository
public interface QuizRepository extends JpaRepository<Quiz, Long> {

    // Find all quizzes for a specific course
    List<Quiz> findByCourse(Course course);
}
