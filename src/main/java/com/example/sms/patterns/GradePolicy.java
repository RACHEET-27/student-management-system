package com.example.sms.patterns;

import com.example.sms.domain.Grade;

/**
 * Strategy that determines how numeric scores are mapped to letter grades.
 */
public interface GradePolicy {

    /**
     * Converts a score to a grade according to the strategy implementation.
     *
     * @param score numeric score between 0 and 100
     * @return grade representation
     */
    Grade gradeForScore(int score);
}
