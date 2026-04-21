package com.elearning.controller;

import com.elearning.entity.User;
import com.elearning.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * AuthController - Handles user authentication and registration.
 * Maps to /login and /register endpoints.
 */
@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    /**
     * GET /login - Display the login page.
     * Spring Security handles form submission automatically at /login POST.
     */
    @GetMapping("/login")
    public String loginPage(@RequestParam(value = "error", required = false) String error,
                            @RequestParam(value = "logout", required = false) String logout,
                            Model model) {
        if (error != null) {
            model.addAttribute("errorMessage", "Invalid username or password. Please try again.");
        }
        if (logout != null) {
            model.addAttribute("successMessage", "You have been logged out successfully.");
        }
        return "auth/login"; // maps to templates/auth/login.html
    }

    /**
     * GET /register - Display the student registration form.
     */
    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new User());
        return "auth/register"; // maps to templates/auth/register.html
    }

    /**
     * POST /register - Process student registration form.
     * Validates input, checks for duplicates, saves user.
     */
    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("user") User user,
                               BindingResult result,
                               RedirectAttributes redirectAttributes,
                               Model model) {
        // Check for validation errors
        if (result.hasErrors()) {
            return "auth/register";
        }

        // Check if username is already taken
        if (userService.isUsernameTaken(user.getUsername())) {
            model.addAttribute("usernameError", "Username '" + user.getUsername() + "' is already taken.");
            return "auth/register";
        }

        // Check if email is already registered
        if (userService.isEmailTaken(user.getEmail())) {
            model.addAttribute("emailError", "Email '" + user.getEmail() + "' is already registered.");
            return "auth/register";
        }

        // Register as student
        userService.registerStudent(user);
        redirectAttributes.addFlashAttribute("successMessage",
                "Registration successful! Please login with your credentials.");

        return "redirect:/login";
    }

    /**
     * GET /access-denied - Display 403 Access Denied page.
     */
    @GetMapping("/access-denied")
    public String accessDenied() {
        return "error/access-denied";
    }
}
