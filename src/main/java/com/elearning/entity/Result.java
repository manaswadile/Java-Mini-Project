package com.elearning.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * Result Entity - Stores quiz attempt results for students.
 * ManyToOne to User (student) and Quiz.
 * Stores score, total marks, and pass/fail status.
 * Mapped to 'results' table.
 */
@Entity
@Table(name = "results")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ManyToOne: The student who took the quiz
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // ManyToOne: The quiz that was taken
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quiz_id", nullable = false)
    private Quiz quiz;

    // Score obtained by the student
    @Column(nullable = false)
    private Integer score;

    // Total marks of the quiz
    @Column(nullable = false)
    private Integer totalMarks;

    // Percentage obtained
    @Column(nullable = false)
    private Double percentage;

    // Pass or Fail
    @Column(nullable = false)
    private boolean passed;

    // When the quiz was submitted
    @Column(nullable = false, updatable = false)
    private LocalDateTime submittedAt;

    @PrePersist
    protected void onCreate() {
        this.submittedAt = LocalDateTime.now();
    }
}
