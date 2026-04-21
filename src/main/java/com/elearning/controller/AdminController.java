package com.elearning.controller;

import com.elearning.entity.*;
import com.elearning.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * AdminController - All admin-only CRUD operations.
 * Access restricted to ROLE_ADMIN by SecurityConfig.
 * Handles: courses, lessons, quizzes, questions, users, reports.
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private LessonService lessonService;

    @Autowired
    private QuizService quizService;

    @Autowired
    private EnrollmentService enrollmentService;

    @Autowired
    private JdbcReportService jdbcReportService;

    // ===== DASHBOARD =====

    /**
     * GET /admin/dashboard - Admin overview with stats.
     */
    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {
        // Stats for dashboard cards
        model.addAttribute("totalStudents", userService.countStudents());
        model.addAttribute("totalCourses", courseService.countCourses());
        model.addAttribute("totalEnrollments", enrollmentService.countEnrollments());
        model.addAttribute("recentCourses", courseService.getAllCourses());
        model.addAttribute("allUsers", userService.getAllUsers());
        return "admin/dashboard"; // templates/admin/dashboard.html
    }

    // ===== COURSE MANAGEMENT =====

    /**
     * GET /admin/courses - List all courses.
     */
    @GetMapping("/courses")
    public String listCourses(Model model) {
        model.addAttribute("courses", courseService.getAllCourses());
        return "admin/courses/list";
    }

    /**
     * GET /admin/courses/new - Show create course form.
     */
    @GetMapping("/courses/new")
    public String newCourseForm(Model model) {
        model.addAttribute("course", new Course());
        return "admin/courses/form";
    }

    /**
     * POST /admin/courses/save - Save a new or updated course.
     */
    @PostMapping("/courses/save")
    public String saveCourse(@ModelAttribute Course course,
                             Authentication auth,
                             RedirectAttributes redirectAttributes) {
        User admin = userService.findByUsername(auth.getName()).orElseThrow();

        if (course.getId() == null) {
            courseService.createCourse(course, admin);
            redirectAttributes.addFlashAttribute("success", "Course created successfully!");
        } else {
            // For update - load existing entity and update only editable fields
            Course existing = courseService.getCourseById(course.getId()).orElseThrow();
            existing.setTitle(course.getTitle());
            existing.setDescription(course.getDescription());
            existing.setCategory(course.getCategory());
            existing.setLevel(course.getLevel());
            existing.setThumbnailUrl(course.getThumbnailUrl());
            existing.setActive(course.isActive());
            courseService.updateCourse(existing);
            redirectAttributes.addFlashAttribute("success", "Course updated successfully!");
        }
        return "redirect:/admin/courses";
    }

    /**
     * GET /admin/courses/{id}/edit - Show edit course form.
     */
    @GetMapping("/courses/{id}/edit")
    public String editCourse(@PathVariable Long id, Model model) {
        Course course = courseService.getCourseById(id)
                .orElseThrow(() -> new RuntimeException("Course not found"));
        model.addAttribute("course", course);
        return "admin/courses/form";
    }

    /**
     * GET /admin/courses/{id}/delete - Delete a course.
     */
    @GetMapping("/courses/{id}/delete")
    public String deleteCourse(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        courseService.deleteCourse(id);
        redirectAttributes.addFlashAttribute("success", "Course deleted successfully!");
        return "redirect:/admin/courses";
    }

    /**
     * GET /admin/courses/{id}/view - View course details with lessons and quizzes.
     */
    @GetMapping("/courses/{id}/view")
    public String viewCourse(@PathVariable Long id, Model model) {
        Course course = courseService.getCourseById(id)
                .orElseThrow(() -> new RuntimeException("Course not found"));
        model.addAttribute("course", course);
        model.addAttribute("lessons", lessonService.getLessonsByCourse(course));
        model.addAttribute("quizzes", quizService.getQuizzesByCourse(course));
        return "admin/courses/view";
    }

    // ===== LESSON MANAGEMENT =====

    /**
     * GET /admin/lessons/new?courseId= - Show add lesson form.
     */
    @GetMapping("/lessons/new")
    public String newLessonForm(@RequestParam Long courseId, Model model) {
        Course course = courseService.getCourseById(courseId).orElseThrow();
        model.addAttribute("lesson", new Lesson());
        model.addAttribute("course", course);
        return "admin/lessons/form";
    }

    /**
     * POST /admin/lessons/save - Save lesson.
     */
    @PostMapping("/lessons/save")
    public String saveLesson(@ModelAttribute Lesson lesson,
                             @RequestParam Long courseId,
                             RedirectAttributes redirectAttributes) {
        Course course = courseService.getCourseById(courseId).orElseThrow();
        lessonService.addLesson(lesson, course);
        redirectAttributes.addFlashAttribute("success", "Lesson added successfully!");
        return "redirect:/admin/courses/" + courseId + "/view";
    }

    /**
     * GET /admin/lessons/{id}/delete - Delete a lesson.
     */
    @GetMapping("/lessons/{id}/delete")
    public String deleteLesson(@PathVariable Long id, @RequestParam Long courseId,
                               RedirectAttributes redirectAttributes) {
        lessonService.deleteLesson(id);
        redirectAttributes.addFlashAttribute("success", "Lesson deleted.");
        return "redirect:/admin/courses/" + courseId + "/view";
    }

    // ===== QUIZ MANAGEMENT =====

    /**
     * GET /admin/quizzes/new?courseId= - Show create quiz form.
     */
    @GetMapping("/quizzes/new")
    public String newQuizForm(@RequestParam Long courseId, Model model) {
        Course course = courseService.getCourseById(courseId).orElseThrow();
        model.addAttribute("quiz", new Quiz());
        model.addAttribute("course", course);
        return "admin/quizzes/form";
    }

    /**
     * POST /admin/quizzes/save - Save quiz.
     */
    @PostMapping("/quizzes/save")
    public String saveQuiz(@ModelAttribute Quiz quiz,
                           @RequestParam Long courseId,
                           RedirectAttributes redirectAttributes) {
        Course course = courseService.getCourseById(courseId).orElseThrow();
        quizService.createQuiz(quiz, course);
        redirectAttributes.addFlashAttribute("success", "Quiz created successfully!");
        return "redirect:/admin/courses/" + courseId + "/view";
    }

    /**
     * GET /admin/quizzes/{id}/view - View quiz with all questions.
     */
    @GetMapping("/quizzes/{id}/view")
    public String viewQuiz(@PathVariable Long id, Model model) {
        Quiz quiz = quizService.getQuizById(id).orElseThrow();
        model.addAttribute("quiz", quiz);
        model.addAttribute("questions", quizService.getQuestionsByQuiz(quiz));
        model.addAttribute("newQuestion", new Question());
        return "admin/quizzes/view";
    }

    /**
     * POST /admin/quizzes/{id}/add-question - Add a question to a quiz.
     */
    @PostMapping("/quizzes/{quizId}/add-question")
    public String addQuestion(@PathVariable Long quizId,
                              @ModelAttribute Question question,
                              RedirectAttributes redirectAttributes) {
        Quiz quiz = quizService.getQuizById(quizId).orElseThrow();
        quizService.addQuestion(question, quiz);
        redirectAttributes.addFlashAttribute("success", "Question added!");
        return "redirect:/admin/quizzes/" + quizId + "/view";
    }

    /**
     * GET /admin/questions/{id}/delete - Delete a question.
     */
    @GetMapping("/questions/{id}/delete")
    public String deleteQuestion(@PathVariable Long id,
                                 @RequestParam Long quizId,
                                 RedirectAttributes redirectAttributes) {
        quizService.deleteQuestion(id);
        redirectAttributes.addFlashAttribute("success", "Question deleted.");
        return "redirect:/admin/quizzes/" + quizId + "/view";
    }

    // ===== REPORTS (JDBC PreparedStatement) =====

    /**
     * GET /admin/reports - View JDBC-generated reports.
     */
    @GetMapping("/reports")
    public String reports(Model model) {
        // These queries use raw JDBC PreparedStatement
        model.addAttribute("enrollmentReport", jdbcReportService.getCourseEnrollmentReport());
        model.addAttribute("performanceReport", jdbcReportService.getStudentPerformanceReport());
        return "admin/reports";
    }

    // ===== USER MANAGEMENT =====

    /**
     * GET /admin/users - List all users.
     */
    @GetMapping("/users")
    public String listUsers(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        return "admin/users/list";
    }

    /**
     * GET /admin/users/{id}/delete - Delete a user.
     */
    @GetMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        userService.deleteUser(id);
        redirectAttributes.addFlashAttribute("success", "User deleted.");
        return "redirect:/admin/users";
    }
}
