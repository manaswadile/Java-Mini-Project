package com.elearning.repository;

import com.elearning.entity.Result;
import com.elearning.entity.Quiz;
import com.elearning.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * ResultRepository - Spring Data JPA repository for Result entity.
 */
@Repository
public interface ResultRepository extends JpaRepository<Result, Long> {

    // Find all results for a student
    List<Result> findByUser(User user);

    // Find all results for a specific quiz
    List<Result> findByQuiz(Quiz quiz);

    // Find specific result (student + quiz)
    Optional<Result> findByUserAndQuiz(User user, Quiz quiz);

    // Check if student already attempted this quiz
    boolean existsByUserAndQuiz(User user, Quiz quiz);

    // Delete all results for a specific quiz (needed before deleting a quiz/course)
    void deleteByQuiz(Quiz quiz);

    // Delete all results for a specific user (needed before deleting a user)
    void deleteByUser(User user);
}
