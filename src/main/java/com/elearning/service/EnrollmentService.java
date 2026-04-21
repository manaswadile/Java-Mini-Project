package com.elearning.service;

import com.elearning.entity.*;
import com.elearning.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * EnrollmentService - Manages student enrollment in courses.
 * Also handles lesson progress tracking and course completion.
 */
@Service
@Transactional
public class EnrollmentService {

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private LessonProgressRepository lessonProgressRepository;

    @Autowired
    private LessonRepository lessonRepository;

    /**
     * Enroll a student in a course.
     * Checks for duplicate enrollment before saving.
     */
    public Enrollment enrollStudent(User student, Course course) {
        // Prevent duplicate enrollment
        if (enrollmentRepository.existsByUserAndCourse(student, course)) {
            throw new IllegalStateException("Student is already enrolled in this course.");
        }
        Enrollment enrollment = new Enrollment();
        enrollment.setUser(student);
        enrollment.setCourse(course);
        return enrollmentRepository.save(enrollment);
    }

    /**
     * Get all enrollments for a student.
     */
    @Transactional(readOnly = true)
    public List<Enrollment> getEnrollmentsByStudent(User student) {
        return enrollmentRepository.findByUser(student);
    }

    /**
     * Check if student is enrolled in a course.
     */
    @Transactional(readOnly = true)
    public boolean isEnrolled(User student, Course course) {
        return enrollmentRepository.existsByUserAndCourse(student, course);
    }

    /**
     * Mark a lesson as completed by a student.
     * Updates course progress percentage afterwards.
     */
    public void markLessonCompleted(User student, Lesson lesson) {
        // Only mark if not already completed
        if (!lessonProgressRepository.existsByUserAndLesson(student, lesson)) {
            LessonProgress progress = new LessonProgress();
            progress.setUser(student);
            progress.setLesson(lesson);
            lessonProgressRepository.save(progress);

            // Update enrollment progress percentage
            updateCourseProgress(student, lesson.getCourse());
        }
    }

    /**
     * Recalculate and update the enrollment progress percentage for a student.
     */
    private void updateCourseProgress(User student, Course course) {
        long totalLessons = lessonRepository.countByCourse(course);
        if (totalLessons == 0) return;

        List<Lesson> courseLessons = lessonRepository.findByCourseOrderByLessonOrderAsc(course);
        long completedLessons = lessonProgressRepository.countByUserAndLessonIn(student, courseLessons);

        int progressPercentage = (int) ((completedLessons * 100) / totalLessons);

        Optional<Enrollment> enrollmentOpt = enrollmentRepository.findByUserAndCourse(student, course);
        enrollmentOpt.ifPresent(enrollment -> {
            enrollment.setProgressPercentage(progressPercentage);
            enrollment.setCompleted(progressPercentage == 100);
            enrollmentRepository.save(enrollment);
        });
    }

    /**
     * Get enrollment record for a specific student + course.
     */
    @Transactional(readOnly = true)
    public Optional<Enrollment> getEnrollment(User student, Course course) {
        return enrollmentRepository.findByUserAndCourse(student, course);
    }

    /**
     * Get count of all enrollments (for admin dashboard).
     */
    @Transactional(readOnly = true)
    public long countEnrollments() {
        return enrollmentRepository.count();
    }

    /**
     * Check if a lesson is completed by the student.
     */
    @Transactional(readOnly = true)
    public boolean isLessonCompleted(User student, Lesson lesson) {
        return lessonProgressRepository.existsByUserAndLesson(student, lesson);
    }

    /**
     * Get all completed lessons for a student.
     */
    @Transactional(readOnly = true)
    public List<LessonProgress> getCompletedLessons(User student) {
        return lessonProgressRepository.findByUser(student);
    }
}
