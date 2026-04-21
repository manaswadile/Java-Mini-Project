package com.elearning.service;

import com.elearning.entity.Course;
import com.elearning.entity.User;
import com.elearning.repository.CourseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * CourseService - Business logic for course management.
 * Handles CRUD operations for courses (Admin functionality).
 */
@Service
@Transactional
public class CourseService {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private com.elearning.repository.EnrollmentRepository enrollmentRepository;

    @Autowired
    private com.elearning.repository.ResultRepository resultRepository;

    @Autowired
    private com.elearning.repository.LessonProgressRepository lessonProgressRepository;

    @Autowired
    private com.elearning.repository.LessonRepository lessonRepository;

    @Autowired
    private com.elearning.repository.QuizRepository quizRepository;

    /**
     * Create a new course (Admin only).
     */
    public Course createCourse(Course course, User admin) {
        course.setCreatedBy(admin);
        return courseRepository.save(course);
    }

    /**
     * Update an existing course.
     */
    public Course updateCourse(Course course) {
        return courseRepository.save(course);
    }

    /**
     * Delete a course by ID.
     * Cleans up all dependent records (lesson progress, quiz results,
     * enrollments) before deleting the course itself.
     */
    public void deleteCourse(Long id) {
        courseRepository.findById(id).ifPresent(course -> {
            // 1. Delete all lesson progress records for lessons in this course
            List<com.elearning.entity.Lesson> lessons = lessonRepository.findByCourseOrderByLessonOrderAsc(course);
            for (com.elearning.entity.Lesson lesson : lessons) {
                lessonProgressRepository.deleteByLesson(lesson);
            }

            // 2. Delete all quiz results for quizzes in this course
            List<com.elearning.entity.Quiz> quizzes = quizRepository.findByCourse(course);
            for (com.elearning.entity.Quiz quiz : quizzes) {
                resultRepository.deleteByQuiz(quiz);
            }

            // 3. Delete all enrollments for this course
            enrollmentRepository.deleteByCourse(course);

            // 4. Delete the course (cascades to lessons and quizzes)
            courseRepository.delete(course);
        });
    }

    /**
     * Get all active courses (visible to students).
     */
    @Transactional(readOnly = true)
    public List<Course> getAllActiveCourses() {
        return courseRepository.findByActiveTrue();
    }

    /**
     * Get ALL courses including inactive (Admin view).
     */
    @Transactional(readOnly = true)
    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    /**
     * Get a course by its ID.
     */
    @Transactional(readOnly = true)
    public Optional<Course> getCourseById(Long id) {
        return courseRepository.findById(id);
    }

    /**
     * Search courses by keyword in title.
     */
    @Transactional(readOnly = true)
    public List<Course> searchCourses(String keyword) {
        return courseRepository.findByTitleContainingIgnoreCaseAndActiveTrue(keyword);
    }

    /**
     * Filter courses by category.
     */
    @Transactional(readOnly = true)
    public List<Course> getCoursesByCategory(String category) {
        return courseRepository.findByCategoryAndActiveTrue(category);
    }

    /**
     * Get total count of courses.
     */
    @Transactional(readOnly = true)
    public long countCourses() {
        return courseRepository.count();
    }
}
