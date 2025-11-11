package com.example.sms.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Formats tabular data for console output with aligned columns.
 */
public final class TableFormatter {

    private TableFormatter() {
    }

    public static String format(List<String> headers, List<List<String>> rows) {
        List<Integer> widths = new ArrayList<>();
        for (int i = 0; i < headers.size(); i++) {
            widths.add(headers.get(i).length());
        }
        for (List<String> row : rows) {
            for (int i = 0; i < row.size(); i++) {
                String value = truncate(row.get(i));
                row.set(i, value);
                widths.set(i, Math.max(widths.get(i), value.length()));
            }
        }
        StringBuilder builder = new StringBuilder();
        builder.append(renderRow(headers, widths)).append('\n');
        builder.append(renderSeparator(widths)).append('\n');
        for (List<String> row : rows) {
            builder.append(renderRow(row, widths)).append('\n');
        }
        return builder.toString();
    }

    private static String renderRow(List<String> values, List<Integer> widths) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < values.size(); i++) {
            builder.append(pad(values.get(i), widths.get(i))).append(' ');
        }
        return builder.toString().stripTrailing();
    }

    private static String renderSeparator(List<Integer> widths) {
        char[] chars = new char[widths.stream().mapToInt(Integer::intValue).sum() + widths.size() - 1];
        Arrays.fill(chars, '-');
        return new String(chars);
    }

    private static String pad(String value, int width) {
        String text = value == null ? "" : value;
        if (text.length() >= width) {
            return text;
        }
        StringBuilder builder = new StringBuilder(text);
        while (builder.length() < width) {
            builder.append(' ');
        }
        return builder.toString();
    }

    private static String truncate(String value) {
        if (value == null) {
            return "";
        }
        if (value.length() <= 30) {
            return value;
        }
        return value.substring(0, 27) + "...";
    }
}
