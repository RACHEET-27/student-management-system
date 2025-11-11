package com.example.sms.service;

import com.example.sms.domain.Grade;

import java.util.UUID;

/**
 * Contract for services dealing with scores and GPA calculations.
 */
public interface Gradeable {

    Grade toLetterGrade(int score);

    double computeGPA(UUID studentId);
}
