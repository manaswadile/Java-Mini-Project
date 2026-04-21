package com.elearning.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * JdbcReportService - Demonstrates raw JDBC with PreparedStatement.
 *
 * JDBC REQUIREMENT: This service uses raw JDBC PreparedStatement for
 * report generation (not Spring Data JPA). This is required by the project specification.
 *
 * Use case: Generate admin statistics report directly via SQL queries
 * using PreparedStatement for parameterized, safe queries.
 */
@Service
public class JdbcReportService {

    @Autowired
    private DataSource dataSource; // Injected from Spring's connection pool

    /**
     * JDBC PreparedStatement: Get enrollment count per course for admin reports.
     * Uses raw JDBC to demonstrate PreparedStatement usage.
     *
     * @return List of maps with course title and enrollment count
     */
    public List<Map<String, Object>> getCourseEnrollmentReport() {
        List<Map<String, Object>> report = new ArrayList<>();

        // SQL query using JOIN across courses and enrollments tables
        String sql = "SELECT c.title, c.category, c.level, COUNT(e.id) AS enrollment_count " +
                     "FROM courses c LEFT JOIN enrollments e ON c.id = e.course_id " +
                     "WHERE c.active = ? " +
                     "GROUP BY c.id, c.title, c.category, c.level " +
                     "ORDER BY enrollment_count DESC";

        // Using try-with-resources to automatically close Connection, PreparedStatement, ResultSet
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Set parameter: active = true (1 in MySQL)
            ps.setBoolean(1, true);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("title", rs.getString("title"));
                    row.put("category", rs.getString("category"));
                    row.put("level", rs.getString("level"));
                    row.put("enrollmentCount", rs.getLong("enrollment_count"));
                    report.add(row);
                }
            }
        } catch (SQLException e) {
            System.err.println("JDBC Error in getCourseEnrollmentReport: " + e.getMessage());
        }

        return report;
    }

    /**
     * JDBC PreparedStatement: Get student performance summary report.
     * Returns each student's average quiz score using raw JDBC PreparedStatement.
     */
    public List<Map<String, Object>> getStudentPerformanceReport() {
        List<Map<String, Object>> report = new ArrayList<>();

        String sql = "SELECT u.full_name, u.email, u.location, " +
                     "COUNT(r.id) AS quizzes_taken, " +
                     "COALESCE(AVG(r.percentage), 0) AS avg_percentage, " +
                     "SUM(CASE WHEN r.passed = ? THEN 1 ELSE 0 END) AS passed_count " +
                     "FROM users u " +
                     "JOIN user_roles ur ON u.id = ur.user_id " +
                     "JOIN roles ro ON ur.role_id = ro.id " +
                     "LEFT JOIN results r ON u.id = r.user_id " +
                     "WHERE ro.name = ? " +
                     "GROUP BY u.id, u.full_name, u.email, u.location " +
                     "ORDER BY avg_percentage DESC";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Parameter 1: passed = true
            ps.setBoolean(1, true);
            // Parameter 2: role name
            ps.setString(2, "ROLE_STUDENT");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("fullName", rs.getString("full_name"));
                    row.put("email", rs.getString("email"));
                    row.put("location", rs.getString("location"));
                    row.put("quizzesTaken", rs.getInt("quizzes_taken"));
                    row.put("avgPercentage", String.format("%.1f", rs.getDouble("avg_percentage")));
                    row.put("passedCount", rs.getInt("passed_count"));
                    report.add(row);
                }
            }
        } catch (SQLException e) {
            System.err.println("JDBC Error in getStudentPerformanceReport: " + e.getMessage());
        }

        return report;
    }

    /**
     * JDBC PreparedStatement: Bulk insert sample course data.
     * Demonstrates batch PreparedStatement execution.
     *
     * @param courseData List of [title, description, category, level, userId] arrays
     */
    public int bulkInsertCourses(List<Object[]> courseData) {
        String sql = "INSERT INTO courses (title, description, category, level, active, created_at, created_by_id) " +
                     "VALUES (?, ?, ?, ?, ?, NOW(), ?)";

        int insertedCount = 0;

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Disable auto-commit for batch operation
            conn.setAutoCommit(false);

            for (Object[] data : courseData) {
                ps.setString(1, (String) data[0]);  // title
                ps.setString(2, (String) data[1]);  // description
                ps.setString(3, (String) data[2]);  // category
                ps.setString(4, (String) data[3]);  // level
                ps.setBoolean(5, true);              // active
                ps.setLong(6, (Long) data[4]);       // created_by_id

                ps.addBatch(); // Add to batch
            }

            int[] results = ps.executeBatch(); // Execute all at once
            conn.commit(); // Commit transaction

            for (int result : results) {
                if (result > 0) insertedCount++;
            }

        } catch (SQLException e) {
            System.err.println("JDBC Batch Insert Error: " + e.getMessage());
        }

        return insertedCount;
    }
}
