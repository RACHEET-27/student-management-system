package com.example.sms.report;

import java.text.DecimalFormat;

/**
 * Formats GPA values consistently for CLI output.
 */
public final class GPAReportBuilder {

    private static final DecimalFormat FORMAT = new DecimalFormat("0.00");

    private GPAReportBuilder() {
    }

    public static String format(double gpa) {
        return FORMAT.format(gpa);
    }
}
