package com.example.sms.util;

import java.util.List;
import java.util.StringJoiner;

/**
 * Minimal CSV helper used in reports.
 */
public final class CsvUtils {

    private CsvUtils() {
    }

    public static String toCsv(List<String[]> rows) {
        StringBuilder builder = new StringBuilder();
        for (String[] row : rows) {
            StringJoiner joiner = new StringJoiner(",");
            for (String value : row) {
                joiner.add(escape(value));
            }
            builder.append(joiner).append('\n');
        }
        return builder.toString();
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        boolean needsQuotes = value.contains(",") || value.contains("\"") || value.contains("\n");
        String escaped = value.replace("\"", "\"\"");
        return needsQuotes ? '"' + escaped + '"' : escaped;
    }
}
