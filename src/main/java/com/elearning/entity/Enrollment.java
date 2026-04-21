package com.elearning.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * Enrollment Entity - Tracks student enrollment in courses.
 * Junction table between User (student) and Course.
 * ManyToOne to both User and Course.
 * Mapped to 'enrollments' table.
 */
@Entity
@Table(name = "enrollments",
    uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "course_id"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Enrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ManyToOne: Student who enrolled
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // ManyToOne: The course enrolled in
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    // When the student enrolled
    @Column(nullable = false, updatable = false)
    private LocalDateTime enrolledAt;

    // Completion percentage (0–100)
    @Column(nullable = false)
    private Integer progressPercentage = 0;

    // Whether the course is completed
    @Column(nullable = false)
    private boolean completed = false;

    @PrePersist
    protected void onCreate() {
        this.enrolledAt = LocalDateTime.now();
    }
}
