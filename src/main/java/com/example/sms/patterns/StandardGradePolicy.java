package com.example.sms.patterns;

import com.example.sms.domain.Grade;

/**
 * Default grade policy using conventional academic boundaries.
 */
public class StandardGradePolicy implements GradePolicy {

    @Override
    public Grade gradeForScore(int score) {
        if (score >= 90) {
            return Grade.A;
        } else if (score >= 80) {
            return Grade.B;
        } else if (score >= 70) {
            return Grade.C;
        } else if (score >= 60) {
            return Grade.D;
        }
        return Grade.F;
    }
}
