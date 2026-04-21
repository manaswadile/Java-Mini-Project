package com.elearning.service;

import com.elearning.entity.Quiz;
import com.elearning.entity.User;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * NotificationService - Demonstrates MULTITHREADING with Spring's @Async and @Scheduled.
 *
 * @Async: Methods run on a separate thread from the Spring thread pool.
 *         Used to send quiz result notifications without blocking the web request.
 *
 * @Scheduled: Runs automatically at a fixed interval.
 *             Used to generate periodic progress reports.
 */
@Service
public class NotificationService {

    /**
     * MULTITHREADING FEATURE 1: @Async
     * Sends a quiz result notification asynchronously after quiz submission.
     * This runs on a separate thread (from the async thread pool) so the student
     * doesn't have to wait for the notification to complete.
     *
     * In a production system, this would send an actual email/SMS.
     * Here we simulate it with a log message and a brief delay.
     */
    @Async("taskExecutor") // Runs on a thread from the configured thread pool
    public void sendQuizResultNotification(User student, Quiz quiz, int score, int totalMarks, boolean passed) {
        try {
            // Simulate email-sending delay (network I/O)
            Thread.sleep(1000);

            String status = passed ? "PASSED ✓" : "FAILED ✗";
            String message = String.format(
                "[ASYNC NOTIFICATION] [Thread: %s] Notification sent to '%s' - Quiz: '%s' | Score: %d/%d | Status: %s",
                Thread.currentThread().getName(),
                student.getEmail(),
                quiz.getTitle(),
                score,
                totalMarks,
                status
            );
            System.out.println(message);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Notification thread interrupted: " + e.getMessage());
        }
    }

    /**
     * MULTITHREADING FEATURE 2: @Scheduled
     * Automatically generates a progress report every day at midnight (cron).
     * Also demonstrates fixed-rate scheduling (every 6 hours = 21,600,000 ms).
     * This simulates a background job running on a scheduled thread.
     *
     * cron = "0 0 0 * * ?" = At midnight every day.
     */
    @Scheduled(cron = "0 0 0 * * ?") // Runs at midnight daily
    public void generateDailyProgressReport() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println(String.format(
            "[SCHEDULED TASK] [Thread: %s] Daily Progress Report generated at %s",
            Thread.currentThread().getName(), timestamp
        ));
        // In production: Query DB for progress stats, generate PDF/CSV, email to admin
    }

    /**
     * Runs every hour to check for any inactivities or reminders.
     * fixedRateInMs = 3,600,000 = 1 hour.
     */
    @Scheduled(fixedRate = 3600000) // Every 1 hour
    public void sendActivityReminders() {
        System.out.println(String.format(
            "[SCHEDULED TASK] [Thread: %s] Checking for inactive students at %s",
            Thread.currentThread().getName(),
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
        ));
        // In production: Check DB for students who haven't logged in for 7+ days
        // and send reminder emails
    }
}
