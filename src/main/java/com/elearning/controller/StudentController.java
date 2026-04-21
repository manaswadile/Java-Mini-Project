package com.elearning.controller;

import com.elearning.entity.*;
import com.elearning.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * StudentController - Handles all student-facing operations.
 * Access restricted to ROLE_STUDENT by SecurityConfig.
 * Handles: dashboard, course browsing, enrollment, lesson viewing,
 *          quiz taking, and progress tracking.
 */
@Controller
@RequestMapping("/student")
public class StudentController {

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
    private ResultService resultService;

    /**
     * Helper method to get the current logged-in user entity.
     */
    private User getCurrentUser(Authentication auth) {
        return userService.findByUsername(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // ===== STUDENT DASHBOARD =====

    /**
     * GET /student/dashboard - Student's personalized dashboard.
     */
    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        User student = getCurrentUser(auth);
        List<Enrollment> enrollments = enrollmentService.getEnrollmentsByStudent(student);
        List<Result> results = resultService.getResultsByStudent(student);

        // Pre-calculate counts in Java (Thymeleaf cannot use Stream API)
        long completedCourses = enrollments.stream().filter(Enrollment::isCompleted).count();
        long passedQuizCount  = results.stream().filter(Result::isPassed).count();

        model.addAttribute("student", student);
        model.addAttribute("enrollments", enrollments);
        model.addAttribute("results", results);
        model.addAttribute("enrollmentCount", enrollments.size());
        model.addAttribute("completedCourses", completedCourses);
        model.addAttribute("passedQuizCount",  passedQuizCount);   // used in dashboard.html stat card

        return "student/dashboard";
    }

    // ===== COURSE BROWSING =====

    /**
     * GET /student/courses - Browse all available courses.
     */
    @GetMapping("/courses")
    public String browseCourses(Authentication auth,
                                @RequestParam(required = false) String search,
                                @RequestParam(required = false) String category,
                                Model model) {
        User student = getCurrentUser(auth);
        List<Course> courses;

        // Apply filter
        if (search != null && !search.isEmpty()) {
            courses = courseService.searchCourses(search);
        } else if (category != null && !category.isEmpty()) {
            courses = courseService.getCoursesByCategory(category);
        } else {
            courses = courseService.getAllActiveCourses();
        }

        // Track which courses the student is enrolled in
        Map<Long, Boolean> enrolledMap = new HashMap<>();
        for (Course c : courses) {
            enrolledMap.put(c.getId(), enrollmentService.isEnrolled(student, c));
        }

        model.addAttribute("courses", courses);
        model.addAttribute("enrolledMap", enrolledMap);
        model.addAttribute("search", search);
        model.addAttribute("category", category);
        return "student/courses/list"; // templates/student/courses/list.html
    }

    /**
     * GET /student/courses/{id} - View course detail page.
     */
    @GetMapping("/courses/{id}")
    public String viewCourse(@PathVariable Long id, Authentication auth, Model model) {
        User student = getCurrentUser(auth);
        Course course = courseService.getCourseById(id).orElseThrow();
        List<Lesson> lessons = lessonService.getLessonsByCourse(course);
        List<Quiz> quizzes = quizService.getQuizzesByCourse(course);
        boolean isEnrolled = enrollmentService.isEnrolled(student, course);

        // Track completed lessons for the student
        Map<Long, Boolean> completedLessons = new HashMap<>();
        for (Lesson l : lessons) {
            completedLessons.put(l.getId(), enrollmentService.isLessonCompleted(student, l));
        }

        // Enrollment progress
        enrollmentService.getEnrollment(student, course).ifPresent(e ->
                model.addAttribute("enrollment", e));

        model.addAttribute("course", course);
        model.addAttribute("lessons", lessons);
        model.addAttribute("quizzes", quizzes);
        model.addAttribute("isEnrolled", isEnrolled);
        model.addAttribute("completedLessons", completedLessons);
        return "student/courses/view";
    }

    // ===== ENROLLMENT =====

    /**
     * POST /student/courses/{id}/enroll - Enroll student in a course.
     */
    @PostMapping("/courses/{id}/enroll")
    public String enrollCourse(@PathVariable Long id,
                               Authentication auth,
                               RedirectAttributes redirectAttributes) {
        User student = getCurrentUser(auth);
        Course course = courseService.getCourseById(id).orElseThrow();

        try {
            enrollmentService.enrollStudent(student, course);
            redirectAttributes.addFlashAttribute("success",
                    "Successfully enrolled in '" + course.getTitle() + "'!");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/student/courses/" + id;
    }

    // ===== LESSON VIEWING =====

    /**
     * GET /student/lessons/{id} - Watch a video lesson.
     */
    @GetMapping("/lessons/{id}")
    public String viewLesson(@PathVariable Long id, Authentication auth, Model model) {
        User student = getCurrentUser(auth);
        Lesson lesson = lessonService.getLessonById(id).orElseThrow();

        // Mark lesson as completed
        enrollmentService.markLessonCompleted(student, lesson);

        model.addAttribute("lesson", lesson);
        model.addAttribute("course", lesson.getCourse());
        return "student/lessons/view"; // templates/student/lessons/view.html
    }

    // ===== QUIZ TAKING =====

    /**
     * GET /student/quizzes/{id} - Show quiz to student.
     */
    @GetMapping("/quizzes/{id}")
    public String viewQuiz(@PathVariable Long id, Authentication auth, Model model) {
        User student = getCurrentUser(auth);
        Quiz quiz = quizService.getQuizById(id).orElseThrow();

        // Check if already attempted
        if (quizService.hasStudentAttempted(student, quiz)) {
            Result result = quizService.getResult(student, quiz).orElseThrow();
            model.addAttribute("result", result);
            model.addAttribute("quiz", quiz);
            return "student/quizzes/result"; // Already attempted -> show result
        }

        List<Question> questions = quizService.getQuestionsByQuiz(quiz);
        model.addAttribute("quiz", quiz);
        model.addAttribute("questions", questions);
        return "student/quizzes/take"; // templates/student/quizzes/take.html
    }

    /**
     * POST /student/quizzes/{id}/submit - Submit quiz answers for auto-evaluation.
     */
    @PostMapping("/quizzes/{id}/submit")
    public String submitQuiz(@PathVariable Long id,
                             @RequestParam Map<String, String> allParams,
                             Authentication auth,
                             Model model) {
        User student = getCurrentUser(auth);
        Quiz quiz = quizService.getQuizById(id).orElseThrow();

        // Parse answer parameters: "answer_101" -> questionId=101, answer=A/B/C/D
        Map<Long, String> answers = new HashMap<>();
        for (Map.Entry<String, String> entry : allParams.entrySet()) {
            if (entry.getKey().startsWith("answer_")) {
                Long questionId = Long.parseLong(entry.getKey().replace("answer_", ""));
                answers.put(questionId, entry.getValue());
            }
        }

        // Submit and get result (triggers async notification)
        Result result = quizService.submitQuiz(student, quiz, answers);

        model.addAttribute("result", result);
        model.addAttribute("quiz", quiz);
        return "student/quizzes/result"; // templates/student/quizzes/result.html
    }

    /**
     * POST /student/quizzes/{id}/retake - Reset quiz so student can attempt again.
     */
    @PostMapping("/quizzes/{id}/retake")
    public String retakeQuiz(@PathVariable Long id, Authentication auth) {
        User student = getCurrentUser(auth);
        Quiz quiz = quizService.getQuizById(id).orElseThrow();
        
        quizService.resetQuiz(student, quiz);
        
        return "redirect:/student/quizzes/" + id;
    }

    // ===== PROGRESS DASHBOARD =====

    /**
     * GET /student/progress - View detailed progress dashboard.
     */
    @GetMapping("/progress")
    public String progressDashboard(Authentication auth, Model model) {
        User student = getCurrentUser(auth);
        List<Enrollment> enrollments = enrollmentService.getEnrollmentsByStudent(student);
        List<Result> results = resultService.getResultsByStudent(student);

        // Pre-calculate all counts in Java (Thymeleaf cannot use Stream API)
        double avgScore             = results.stream()
                                            .mapToDouble(Result::getPercentage)
                                            .average().orElse(0.0);
        long passedCount           = results.stream().filter(Result::isPassed).count();
        long completedCoursesCount = enrollments.stream().filter(Enrollment::isCompleted).count();

        model.addAttribute("student", student);
        model.addAttribute("enrollments", enrollments);
        model.addAttribute("results", results);
        model.addAttribute("avgScore",             String.format("%.1f", avgScore));
        model.addAttribute("passedCount",           passedCount);           // used in progress.html quiz table
        model.addAttribute("completedCoursesCount", completedCoursesCount); // used in progress.html stat card
        return "student/progress";
    }
}
