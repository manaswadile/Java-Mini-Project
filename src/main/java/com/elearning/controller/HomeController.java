package com.elearning.controller;

import com.elearning.entity.*;
import com.elearning.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * HomeController - Handles the home page and dashboard routing.
 * Redirects to role-specific dashboards after login.
 */
@Controller
public class HomeController {

    @Autowired
    private UserService userService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private EnrollmentService enrollmentService;

    @Autowired
    private ResultService resultService;

    /**
     * GET / - Landing page (public).
     */
    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("courses", courseService.getAllActiveCourses());
        return "home"; // templates/home.html
    }

    /**
     * GET /dashboard - Smart redirect based on user role.
     * Admins go to /admin/dashboard, students to /student/dashboard.
     */
    @GetMapping("/dashboard")
    public String dashboard(Authentication auth) {
        if (auth == null) return "redirect:/login";

        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        return isAdmin ? "redirect:/admin/dashboard" : "redirect:/student/dashboard";
    }
}
