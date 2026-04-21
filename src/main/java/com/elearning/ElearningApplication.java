package com.elearning;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main entry point for the E-Learning Platform Application.
 * Enables async processing (@Async) and scheduling (@Scheduled) for multithreading features.
 */
@SpringBootApplication
@EnableAsync        // Enables @Async annotation for asynchronous methods
@EnableScheduling   // Enables @Scheduled annotation for scheduled tasks
public class ElearningApplication {

    public static void main(String[] args) {
        SpringApplication.run(ElearningApplication.class, args);
        System.out.println("======================================");
        System.out.println(" E-Learning Platform Started!");
        System.out.println(" URL: http://localhost:8080");
        System.out.println("======================================");
    }
}
