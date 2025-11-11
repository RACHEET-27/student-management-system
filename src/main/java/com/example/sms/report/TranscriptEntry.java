package com.example.sms.report;

import com.example.sms.domain.Grade;

/**
 * Immutable record representing a transcript line item.
 */
public class TranscriptEntry {

    private final String courseCode;
    private final String courseTitle;
    private final String term;
    private final int credits;
    private final Integer score;
    private final Grade letterGrade;

    public TranscriptEntry(String courseCode, String courseTitle, String term, int credits, Integer score,
                           Grade letterGrade) {
        this.courseCode = courseCode;
        this.courseTitle = courseTitle;
        this.term = term;
        this.credits = credits;
        this.score = score;
        this.letterGrade = letterGrade;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public String getTerm() {
        return term;
    }

    public int getCredits() {
        return credits;
    }

    public Integer getScore() {
        return score;
    }

    public Grade getLetterGrade() {
        return letterGrade;
    }
}
