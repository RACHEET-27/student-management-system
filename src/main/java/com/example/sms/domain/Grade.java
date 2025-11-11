package com.example.sms.domain;

/**
 * Academic letter grades used for enrollments and GPA calculations.
 */
public enum Grade {
    A(4.0),
    B(3.0),
    C(2.0),
    D(1.0),
    F(0.0);

    private final double points;

    Grade(double points) {
        this.points = points;
    }

    /**
     * @return grade point value used for GPA computation.
     */
    public double getPoints() {
        return points;
    }
}
