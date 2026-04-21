package com.elearning.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * Lesson Entity - Represents a video lesson within a course.
 * Each lesson belongs to one course (ManyToOne).
 * Video lessons are stored as YouTube embed URLs.
 * Mapped to 'lessons' table.
 */
@Entity
@Table(name = "lessons")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Lesson {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Lesson title is required")
    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    // YouTube video URL (embed link)
    @Column(nullable = false, length = 500)
    private String videoUrl;

    // Duration in minutes
    @Column
    private Integer durationMinutes;

    // Order of lesson within the course
    @Column(name = "lesson_order")
    private Integer lessonOrder;

    // ManyToOne: Each lesson belongs to one course
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;
}
