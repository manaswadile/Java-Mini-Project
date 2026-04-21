package com.elearning.repository;

import com.elearning.entity.Question;
import com.elearning.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * QuestionRepository - Spring Data JPA repository for Question entity.
 */
@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {

    // Find all questions for a specific quiz
    List<Question> findByQuiz(Quiz quiz);

    // Count questions in a quiz
    long countByQuiz(Quiz quiz);
}
