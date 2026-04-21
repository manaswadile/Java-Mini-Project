package com.elearning.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Course Entity - Represents an online course.
 * One course has many lessons (OneToMany).
 * One course has many quizzes (OneToMany).
 * Many students can enroll (ManyToMany via Enrollment).
 * Mapped to 'courses' table.
 */
@Entity
@Table(name = "courses")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Course title is required")
    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    // Subject/category like Math, Science, Language
    @Column(length = 100)
    private String category;

    // Difficulty level: BEGINNER, INTERMEDIATE, ADVANCED
    @Column(length = 50)
    private String level;

    // Thumbnail URL or relative path
    @Column(length = 500)
    private String thumbnailUrl;

    // Admin who created the course
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_id", nullable = false)
    private User createdBy;

    // Date course was created
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Whether course is active/published
    @Column(nullable = false)
    private boolean active = true;

    // One course has many lessons
    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Lesson> lessons = new ArrayList<>();

    // One course has many quizzes
    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Quiz> quizzes = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
