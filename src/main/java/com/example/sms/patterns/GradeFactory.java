package com.example.sms.patterns;

import com.example.sms.domain.Grade;

/**
 * Factory facade delegating grade conversion to a configured policy.
 */
public class GradeFactory {

    private final GradePolicy policy;

    public GradeFactory(GradePolicy policy) {
        this.policy = policy;
    }

    public Grade fromScore(int score) {
        return policy.gradeForScore(score);
    }
}
