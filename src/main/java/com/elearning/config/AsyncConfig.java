package com.elearning.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * AsyncConfig - Configures the thread pool for @Async methods.
 *
 * MULTITHREADING CONFIGURATION:
 * Defines a dedicated thread pool for async operations (notifications, background tasks).
 * The "taskExecutor" bean name is referenced in @Async("taskExecutor") annotations.
 */
@Configuration
public class AsyncConfig {

    /**
     * Custom thread pool executor for @Async methods.
     * - corePoolSize: minimum threads always ready
     * - maxPoolSize: maximum threads during peak load
     * - queueCapacity: queue for tasks when all threads are busy
     * - threadNamePrefix: identifies threads in logs as "Async-"
     */
    @Bean(name = "taskExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);          // Keep 5 threads alive
        executor.setMaxPoolSize(10);          // Allow up to 10 threads
        executor.setQueueCapacity(25);        // Queue up to 25 pending tasks
        executor.setThreadNamePrefix("ELearn-Async-"); // Thread name for easy identification
        executor.initialize();
        return executor;
    }
}
