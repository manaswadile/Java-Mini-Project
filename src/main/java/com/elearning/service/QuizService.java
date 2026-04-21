package com.elearning.service;

import com.elearning.entity.*;
import com.elearning.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * QuizService - Business logic for quiz and question management.
 * Handles quiz creation, question management, and quiz submission + auto-evaluation.
 */
@Service
@Transactional
public class QuizService {

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private ResultRepository resultRepository;

    @Autowired
    private NotificationService notificationService; // For async notification on submission

    /**
     * Create a quiz for a course.
     */
    public Quiz createQuiz(Quiz quiz, Course course) {
        quiz.setCourse(course);
        return quizRepository.save(quiz);
    }

    /**
     * Update a quiz.
     */
    public Quiz updateQuiz(Quiz quiz) {
        return quizRepository.save(quiz);
    }

    /**
     * Delete a quiz.
     * Removes all student results for this quiz first to avoid FK violations.
     */
    public void deleteQuiz(Long id) {
        quizRepository.findById(id).ifPresent(quiz -> {
            resultRepository.deleteByQuiz(quiz);
            quizRepository.delete(quiz);
        });
    }

    /**
     * Get all quizzes for a course.
     */
    @Transactional(readOnly = true)
    public List<Quiz> getQuizzesByCourse(Course course) {
        return quizRepository.findByCourse(course);
    }

    /**
     * Get a quiz by ID.
     */
    @Transactional(readOnly = true)
    public Optional<Quiz> getQuizById(Long id) {
        return quizRepository.findById(id);
    }

    /**
     * Add a question to a quiz.
     */
    public Question addQuestion(Question question, Quiz quiz) {
        question.setQuiz(quiz);
        return questionRepository.save(question);
    }

    /**
     * Delete a question by ID.
     */
    public void deleteQuestion(Long id) {
        questionRepository.deleteById(id);
    }

    /**
     * Get all questions for a quiz.
     */
    @Transactional(readOnly = true)
    public List<Question> getQuestionsByQuiz(Quiz quiz) {
        return questionRepository.findByQuiz(quiz);
    }

    /**
     * Submit quiz and auto-evaluate the student's answers.
     * answers: Map of questionId -> student's chosen answer (A/B/C/D)
     * Triggers async notification after submission.
     */
    public Result submitQuiz(User student, Quiz quiz, Map<Long, String> answers) {
        List<Question> questions = questionRepository.findByQuiz(quiz);

        int score = 0;
        int totalMarks = 0;

        // Evaluate each answer against the correct answer
        for (Question q : questions) {
            totalMarks += q.getMarks();
            String studentAnswer = answers.get(q.getId());
            if (studentAnswer != null && studentAnswer.equalsIgnoreCase(q.getCorrectAnswer())) {
                score += q.getMarks(); // Award marks for correct answer
            }
        }

        // Calculate percentage
        double percentage = totalMarks > 0 ? ((double) score / totalMarks) * 100 : 0;

        // Determine pass/fail based on passing percentage
        boolean passed = percentage >= quiz.getPassingPercentage();

        // Save result to database
        Result result = new Result();
        result.setUser(student);
        result.setQuiz(quiz);
        result.setScore(score);
        result.setTotalMarks(totalMarks);
        result.setPercentage(percentage);
        result.setPassed(passed);

        Result savedResult = resultRepository.save(result);

        // Trigger ASYNC notification (multithreading feature)
        notificationService.sendQuizResultNotification(student, quiz, score, totalMarks, passed);

        return savedResult;
    }

    /**
     * Check if student already attempted a quiz.
     */
    @Transactional(readOnly = true)
    public boolean hasStudentAttempted(User student, Quiz quiz) {
        return resultRepository.existsByUserAndQuiz(student, quiz);
    }

    /**
     * Clear a student's result for a quiz to allow retaking.
     */
    public void resetQuiz(User student, Quiz quiz) {
        Optional<Result> result = resultRepository.findByUserAndQuiz(student, quiz);
        result.ifPresent(r -> resultRepository.delete(r));
    }

    /**
     * Get a student's result for a quiz.
     */
    @Transactional(readOnly = true)
    public Optional<Result> getResult(User student, Quiz quiz) {
        return resultRepository.findByUserAndQuiz(student, quiz);
    }
}
