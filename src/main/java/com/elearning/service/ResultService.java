package com.elearning.service;

import com.elearning.entity.Result;
import com.elearning.entity.User;
import com.elearning.repository.ResultRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * ResultService - Retrieves quiz result data for progress tracking.
 */
@Service
@Transactional(readOnly = true)
public class ResultService {

    @Autowired
    private ResultRepository resultRepository;

    /**
     * Get all quiz results for a student (for progress dashboard).
     */
    public List<Result> getResultsByStudent(User student) {
        return resultRepository.findByUser(student);
    }

    /**
     * Get all results for a quiz (for admin to review performance).
     */
    public List<Result> getAllResults() {
        return resultRepository.findAll();
    }
}
