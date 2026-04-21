package com.elearning.repository;

import com.elearning.entity.Lesson;
import com.elearning.entity.LessonProgress;
import com.elearning.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * LessonProgressRepository - Spring Data JPA repository for LessonProgress entity.
 */
@Repository
public interface LessonProgressRepository extends JpaRepository<LessonProgress, Long> {

    // Find all completed lessons for a student
    List<LessonProgress> findByUser(User user);

    // Find specific lesson progress (student + lesson)
    Optional<LessonProgress> findByUserAndLesson(User user, Lesson lesson);

    // Check if lesson is completed by student
    boolean existsByUserAndLesson(User user, Lesson lesson);

    // Count completed lessons for a student within a list of lesson IDs
    long countByUserAndLessonIn(User user, List<Lesson> lessons);

    // Delete all progress records for a specific lesson (needed before deleting a lesson)
    void deleteByLesson(Lesson lesson);

    // Delete all progress records for a specific user (needed before deleting a user)
    void deleteByUser(User user);
}
