package com.elearning.service;

import com.elearning.entity.Course;
import com.elearning.entity.Lesson;
import com.elearning.repository.LessonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * LessonService - Business logic for lesson management.
 * Admin can add/edit/delete lessons; students can view them.
 */
@Service
@Transactional
public class LessonService {

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private com.elearning.repository.LessonProgressRepository lessonProgressRepository;

    /**
     * Add a lesson to a course.
     */
    public Lesson addLesson(Lesson lesson, Course course) {
        formatYouTubeUrl(lesson);
        lesson.setCourse(course);
        return lessonRepository.save(lesson);
    }

    /**
     * Update a lesson.
     */
    public Lesson updateLesson(Lesson lesson) {
        formatYouTubeUrl(lesson);
        return lessonRepository.save(lesson);
    }

    /**
     * Delete a lesson by ID.
     * First removes all student progress records referencing this lesson
     * to avoid foreign key constraint violations.
     */
    public void deleteLesson(Long id) {
        lessonRepository.findById(id).ifPresent(lesson -> {
            lessonProgressRepository.deleteByLesson(lesson);
            lessonRepository.delete(lesson);
        });
    }

    /**
     * Get all lessons for a course (ordered by lesson number).
     */
    @Transactional(readOnly = true)
    public List<Lesson> getLessonsByCourse(Course course) {
        return lessonRepository.findByCourseOrderByLessonOrderAsc(course);
    }

    /**
     * Get a lesson by its ID.
     */
    @Transactional(readOnly = true)
    public Optional<Lesson> getLessonById(Long id) {
        return lessonRepository.findById(id);
    }

    /**
     * Count total lessons in a course.
     */
    @Transactional(readOnly = true)
    public long countLessonsInCourse(Course course) {
        return lessonRepository.countByCourse(course);
    }

    /**
     * Helper method to convert standard YouTube URLs to embed URLs.
     */
    private void formatYouTubeUrl(Lesson lesson) {
        if (lesson.getVideoUrl() != null) {
            String url = lesson.getVideoUrl().trim();
            if (url.contains("youtube.com/watch?v=")) {
                url = url.replace("watch?v=", "embed/");
                int ampersandIndex = url.indexOf('&');
                if (ampersandIndex != -1) {
                    url = url.substring(0, ampersandIndex);
                }
                lesson.setVideoUrl(url);
            } else if (url.contains("youtu.be/")) {
                url = url.replace("youtu.be/", "youtube.com/embed/");
                int questionMarkIndex = url.indexOf('?');
                if (questionMarkIndex != -1) {
                    url = url.substring(0, questionMarkIndex);
                }
                lesson.setVideoUrl(url);
            }
        }
    }
}
