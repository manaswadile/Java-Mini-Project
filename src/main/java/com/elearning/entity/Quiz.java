package com.elearning.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Quiz Entity - Represents a quiz for a course.
 * Each quiz belongs to one course (ManyToOne).
 * One quiz has many questions (OneToMany).
 * Mapped to 'quizzes' table.
 */
@Entity
@Table(name = "quizzes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Quiz {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Quiz title is required")
    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    // Time limit in minutes (0 = no limit)
    @Column(name = "time_limit_minutes")
    private Integer timeLimitMinutes;

    // Total marks for the quiz
    @Column
    private Integer totalMarks;

    // Passing percentage
    @Column
    private Integer passingPercentage = 50;

    // ManyToOne: Each quiz belongs to one course
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    // OneToMany: One quiz has many questions
    @OneToMany(mappedBy = "quiz", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Question> questions = new ArrayList<>();
}
