package com.elearning.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * Question Entity - Represents a multiple-choice question in a quiz.
 * Each question belongs to one quiz (ManyToOne).
 * Options A, B, C, D with a correct answer stored.
 * Mapped to 'questions' table.
 */
@Entity
@Table(name = "questions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Question text is required")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String questionText;

    // Multiple choice options
    @Column(nullable = false, length = 300)
    private String optionA;

    @Column(nullable = false, length = 300)
    private String optionB;

    @Column(length = 300)
    private String optionC;

    @Column(length = 300)
    private String optionD;

    // Correct answer: "A", "B", "C", or "D"
    @Column(nullable = false, length = 1)
    private String correctAnswer;

    // Marks awarded for correct answer
    @Column(nullable = false)
    private Integer marks = 1;

    // ManyToOne: Each question belongs to one quiz
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quiz_id", nullable = false)
    private Quiz quiz;
}
