package com.elearning.repository;

import com.elearning.entity.Course;
import com.elearning.entity.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * LessonRepository - Spring Data JPA repository for Lesson entity.
 */
@Repository
public interface LessonRepository extends JpaRepository<Lesson, Long> {

    // Find all lessons for a course, ordered by their sequence
    List<Lesson> findByCourseOrderByLessonOrderAsc(Course course);

    // Count lessons in a course
    long countByCourse(Course course);
}
